package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.BuildConfig
import com.example.data.curriculum.CurriculumCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "PersianAudioEngine"

data class TeacherClip(
    val id: String,
    val title: String,
    val category: String,
    val text: String
)

data class VoicePackDownloadState(
    val isDownloading: Boolean = false,
    val cachedCount: Int = 0,
    val totalCount: Int = 0,
    val readyClipIds: Set<String> = emptySet(),
    val persianTtsReady: Boolean = false,
    val lastError: String? = null
)

class PersianAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val voiceCacheDir = File(appContext.filesDir, "teacher_voices").apply { mkdirs() }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var persianTtsAvailable = false
    private var lastClipId: String? = "welcome"
    private var speakJob: kotlinx.coroutines.Job? = null

    private val voicePlayer: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED || playbackState == Player.STATE_IDLE) {
                    _isSpeaking.value = false
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e(TAG, "ExoPlayer playback error: ${error.message}", error)
                _isSpeaking.value = false
            }
        })
    }

    private val musicPlayer: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
        volume = 0.16f
    }

    private var soundEffectsEnabled = true
    private var speechRate = 0.88f

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _teacherSubtitle = MutableStateFlow("سلام عزیزم! من خانم سارا هستم، بیا با هم بازی کنیم!")
    val teacherSubtitle: StateFlow<String> = _teacherSubtitle.asStateFlow()

    val teacherClips: List<TeacherClip> by lazy { buildTeacherVoicePack() }

    private val _packState = MutableStateFlow(
        VoicePackDownloadState(
            cachedCount = countReadyClips(),
            totalCount = teacherClips.size,
            readyClipIds = collectReadyClipIds(),
            persianTtsReady = false
        )
    )
    val packState: StateFlow<VoicePackDownloadState> = _packState.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val faLocale = Locale("fa", "IR")
                val result = tts?.setLanguage(faLocale)
                ttsReady = true
                persianTtsAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                // Warm female teacher pitch
                tts?.setPitch(1.16f)
                tts?.setSpeechRate(speechRate)
                refreshPackCounts()
            } else {
                Log.w(TAG, "Offline TextToSpeech status: $status")
            }
        }
    }

    fun hasGeminiApiKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY"
    }

    fun updateSettings(soundEnabled: Boolean, musicEnabled: Boolean, rate: Float) {
        soundEffectsEnabled = soundEnabled
        speechRate = rate
        tts?.setSpeechRate(rate)
        if (musicEnabled) {
            startBackgroundMelody()
        } else {
            musicPlayer.pause()
        }
    }

    fun repeatLastTeacherMessage() {
        speakAsTeacher(_teacherSubtitle.value, lastClipId)
    }

    /**
     * Plays the female teacher's voice ("خانم سارا") for any prompt or lesson clip:
     * 1. Bundled res/raw/voice_<clipId> if present (0 internet, 0 cost)
     * 2. User-imported or locally cached audio file in filesDir/teacher_voices/
     * 3. Optional Direct Gemini REST TTS (if free-tier key configured) -> cached permanently offline
     * 4. Free Offline Android Persian TTS + soft melodic cue
     */
    fun speakAsTeacher(text: String, clipId: String? = null) {
        _teacherSubtitle.value = text
        if (clipId != null) {
            lastClipId = clipId
        }
        speakJob?.cancel()
        speakJob = scope.launch {
            _isSpeaking.value = true
            try {
                voicePlayer.stop()
                tts?.stop()

                // 1. Check bundled raw resource (e.g. res/raw/voice_alef.wav or .mp3)
                if (clipId != null) {
                    val rawResId = findBundledRawId(clipId)
                    if (rawResId != 0) {
                        val rawUri = Uri.parse("android.resource://${appContext.packageName}/$rawResId")
                        playUriWithExoPlayer(rawUri)
                        return@launch
                    }
                }

                // 2. Check custom imported file or permanent local WAV cache (100% offline & free)
                val cacheKey = clipId ?: "phrase_${text.hashCode().toUInt().toString(16)}"
                val existingLocalFile = findLocalClipFile(cacheKey)
                if (existingLocalFile != null) {
                    playUriWithExoPlayer(Uri.fromFile(existingLocalFile))
                    return@launch
                }

                // 3. Generate via direct Gemini TTS REST API (no Firebase) if key is configured
                val cachedWavFile = File(voiceCacheDir, "teacher_$cacheKey.wav")
                if (hasGeminiApiKey()) {
                    val generated = withContext(Dispatchers.IO) {
                        fetchAndCacheGeminiFemaleVoice(text, cachedWavFile)
                    }
                    if (generated != null && generated.exists()) {
                        refreshPackCounts()
                        playUriWithExoPlayer(Uri.fromFile(generated))
                        return@launch
                    }
                }

                // 4. Free offline fallback: Android Persian TTS + soft melodic cue
                if (ttsReady && persianTtsAvailable) {
                    tts?.setSpeechRate(speechRate)
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sara_${System.currentTimeMillis()}")
                    delay(1400L)
                } else {
                    if (soundEffectsEnabled) {
                        playNotes(listOf(523.25, 659.25), durationMs = 95)
                    }
                    if (ttsReady) {
                        tts?.setSpeechRate(speechRate)
                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sara_${System.currentTimeMillis()}")
                    }
                    delay(900L)
                }
                _isSpeaking.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teacher speech error", e)
                _isSpeaking.value = false
            }
        }
    }

    /**
     * Imports any pre-recorded audio file (MP3, WAV, M4A, OGG) selected by the parent/teacher
     * using Android's zero-permission picker and stores it permanently offline for the given clip.
     */
    fun importPreRecordedClip(clipId: String, sourceUri: Uri, onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                try {
                    val destFile = File(voiceCacheDir, "teacher_${clipId}.audio")
                    appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@withContext false
                    destFile.exists() && destFile.length() > 100
                } catch (e: Exception) {
                    Log.e(TAG, "Failed importing audio clip $clipId", e)
                    false
                }
            }
            refreshPackCounts()
            if (saved) {
                val clip = teacherClips.find { it.id == clipId }
                if (clip != null) {
                    speakAsTeacher(clip.text, clip.id)
                }
            }
            onComplete(saved)
        }
    }

    fun removeCustomClip(clipId: String) {
        scope.launch(Dispatchers.IO) {
            File(voiceCacheDir, "teacher_${clipId}.audio").delete()
            File(voiceCacheDir, "teacher_${clipId}.wav").delete()
            withContext(Dispatchers.Main.immediate) {
                refreshPackCounts()
            }
        }
    }

    /**
     * Generates and permanently caches all female teacher voices locally on device
     * via Gemini TTS REST API (Free Tier supported) so the curriculum plays 100% offline.
     */
    fun downloadAllTeacherVoices() {
        if (_packState.value.isDownloading) return
        if (!hasGeminiApiKey()) {
            _packState.value = _packState.value.copy(
                lastError = "کلید GEMINI_API_KEY در بخش Secrets تنظیم نشده است."
            )
            return
        }

        scope.launch {
            _packState.value = _packState.value.copy(
                isDownloading = true,
                lastError = null
            )
            var lastErr: String? = null
            withContext(Dispatchers.IO) {
                for (clip in teacherClips) {
                    if (findBundledRawId(clip.id) == 0 && findLocalClipFile(clip.id) == null) {
                        val targetFile = File(voiceCacheDir, "teacher_${clip.id}.wav")
                        val result = fetchAndCacheGeminiFemaleVoice(clip.text, targetFile)
                        if (result == null) {
                            lastErr = "برخی صداها دریافت نشدند؛ اتصال اینترنت و کلید را بررسی کنید."
                        }
                    }
                    _packState.value = _packState.value.copy(
                        cachedCount = countReadyClips(),
                        totalCount = teacherClips.size,
                        readyClipIds = collectReadyClipIds(),
                        persianTtsReady = persianTtsAvailable
                    )
                }
            }
            _packState.value = _packState.value.copy(
                isDownloading = false,
                cachedCount = countReadyClips(),
                totalCount = teacherClips.size,
                readyClipIds = collectReadyClipIds(),
                persianTtsReady = persianTtsAvailable,
                lastError = lastErr
            )
        }
    }

    private fun findBundledRawId(clipId: String): Int {
        return appContext.resources.getIdentifier(
            "voice_$clipId",
            "raw",
            appContext.packageName
        )
    }

    private fun findLocalClipFile(cacheKey: String): File? {
        val customAudio = File(voiceCacheDir, "teacher_${cacheKey}.audio")
        if (customAudio.exists() && customAudio.length() > 100) return customAudio
        val cachedWav = File(voiceCacheDir, "teacher_${cacheKey}.wav")
        if (cachedWav.exists() && cachedWav.length() > 100) return cachedWav
        return null
    }

    private fun collectReadyClipIds(): Set<String> {
        return teacherClips.mapNotNull { clip ->
            if (findBundledRawId(clip.id) != 0 || findLocalClipFile(clip.id) != null) {
                clip.id
            } else {
                null
            }
        }.toSet()
    }

    private fun countReadyClips(): Int = collectReadyClipIds().size

    private fun refreshPackCounts() {
        _packState.value = _packState.value.copy(
            cachedCount = countReadyClips(),
            totalCount = teacherClips.size,
            readyClipIds = collectReadyClipIds(),
            persianTtsReady = persianTtsAvailable
        )
    }

    private fun fetchAndCacheGeminiFemaleVoice(text: String, outputFile: File): File? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") return null

        val promptText = "با صدای گرم، مهربان، شاد و واضح یک معلم خانم مدرسه ابتدایی برای کودک ۶ ساله به فارسی بخوان: $text"
        val modelsToTry = listOf(
            "gemini-3.8-flash-tts",
            "gemini-3.8-flash-lite-tts",
            "gemini-2.5-flash-preview-tts"
        )

        val payload = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", promptText))
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("responseModalities", JSONArray().put("AUDIO"))
                    put(
                        "speechConfig",
                        JSONObject().put(
                            "voiceConfig",
                            JSONObject().put(
                                "prebuiltVoiceConfig",
                                JSONObject().put("voiceName", "Aoede")
                            )
                        )
                    )
                }
            )
        }.toString()

        for (modelId in modelsToTry) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.w(TAG, "Gemini TTS ($modelId) HTTP ${response.code}")
                        return@use
                    }
                    val bodyStr = response.body?.string() ?: return@use
                    val json = JSONObject(bodyStr)
                    val inlineData = json.optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optJSONObject("inlineData") ?: return@use

                    val base64Audio = inlineData.optString("data")
                    val mimeType = inlineData.optString("mimeType", "audio/L16;rate=24000")
                    if (base64Audio.isBlank()) return@use

                    val rawBytes = Base64.decode(base64Audio, Base64.DEFAULT)
                    val wavBytes = ensureWavFormat(rawBytes, mimeType)
                    FileOutputStream(outputFile).use { it.write(wavBytes) }
                    return outputFile
                }
            } catch (e: Exception) {
                Log.w(TAG, "Gemini TTS ($modelId) attempt failed: ${e.message}")
            }
        }
        return null
    }

    private fun ensureWavFormat(bytes: ByteArray, mimeType: String): ByteArray {
        val hasRiffHeader = bytes.size >= 4 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()

        if (hasRiffHeader || mimeType.contains("wav", ignoreCase = true) || mimeType.contains("mp3", ignoreCase = true)) {
            return bytes
        }

        // Parse sample rate from e.g. "audio/L16;codec=pcm;rate=24000"
        val rateMatch = Regex("rate=(\\d+)").find(mimeType)
        val sampleRate = rateMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000

        val out = ByteArrayOutputStream(44 + bytes.size)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + bytes.size)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1) // PCM
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(bytes.size)
        }
        out.write(header.array())
        out.write(bytes)
        return out.toByteArray()
    }

    private fun playUriWithExoPlayer(uri: Uri) {
        voicePlayer.stop()
        voicePlayer.setMediaItem(MediaItem.fromUri(uri))
        voicePlayer.prepare()
        voicePlayer.play()
    }

    @Volatile
    private var lastBrushSparkleMs = 0L

    fun playTapPop() {
        if (!soundEffectsEnabled) return
        scope.launch(Dispatchers.IO) {
            playSweep(startFreq = 520.0, endFreq = 780.0, durationMs = 55)
        }
    }

    fun playBubblePop() {
        if (!soundEffectsEnabled) return
        scope.launch(Dispatchers.IO) {
            playSweep(startFreq = 320.0, endFreq = 1040.0, durationMs = 85)
        }
    }

    fun playWordSnap() {
        if (!soundEffectsEnabled) return
        scope.launch(Dispatchers.IO) {
            playNotes(listOf(587.33, 880.00), durationMs = 60, harmonics = true)
        }
    }

    fun playBrushSparkle() {
        if (!soundEffectsEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastBrushSparkleMs < 180L) return
        lastBrushSparkleMs = now
        scope.launch(Dispatchers.IO) {
            playNotes(listOf(1046.50, 1318.51), durationMs = 42, harmonics = true)
        }
    }

    fun playSuccessChime() {
        if (!soundEffectsEnabled) return
        scope.launch(Dispatchers.IO) {
            playNotes(listOf(523.25, 659.25, 783.99, 1046.50), durationMs = 90, harmonics = true)
        }
    }

    fun playGentleRetry() {
        if (!soundEffectsEnabled) return
        scope.launch(Dispatchers.IO) {
            playSweep(startFreq = 440.0, endFreq = 250.0, durationMs = 175)
        }
    }

    fun playStarSparkle() {
        if (!soundEffectsEnabled) return
        scope.launch(Dispatchers.IO) {
            playNotes(listOf(587.33, 739.99, 880.00, 1174.66, 1479.98), durationMs = 78, harmonics = true)
        }
    }

    private fun startBackgroundMelody() {
        scope.launch {
            val bgFile = withContext(Dispatchers.IO) { ensureBackgroundLullabyWav() }
            if (bgFile.exists() && !musicPlayer.isPlaying) {
                if (musicPlayer.mediaItemCount == 0) {
                    musicPlayer.setMediaItem(MediaItem.fromUri(Uri.fromFile(bgFile)))
                    musicPlayer.prepare()
                }
                musicPlayer.play()
            }
        }
    }

    private fun ensureBackgroundLullabyWav(): File {
        File(appContext.cacheDir, "garden_lullaby.wav").delete()
        val file = File(appContext.cacheDir, "garden_lullaby_v2.wav")
        if (file.exists() && file.length() > 1000) return file

        val sampleRate = 22050
        // Gentle cheerful music-box melody + soft warm bass accompaniment
        val melodyWithBass = listOf(
            523.25 to 261.63, 659.25 to 261.63, 783.99 to 329.63, 659.25 to 261.63,
            587.33 to 293.66, 698.46 to 293.66, 659.25 to 261.63, 523.25 to 261.63,
            440.00 to 220.00, 523.25 to 220.00, 659.25 to 261.63, 587.33 to 196.00,
            523.25 to 261.63, 587.33 to 293.66, 659.25 to 261.63, 523.25 to 261.63
        )
        val noteSamples = (sampleRate * 0.42).toInt()
        val pcm = ShortArray(melodyWithBass.size * noteSamples)

        melodyWithBass.forEachIndexed { idx, (melodyFreq, bassFreq) ->
            val offset = idx * noteSamples
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-3.4 * t) * if (i < 260) i / 260.0 else 1.0
                val bellTone = sin(2.0 * PI * melodyFreq * t) * 0.48 +
                    sin(2.0 * PI * (melodyFreq * 2.0) * t) * 0.14
                val warmBass = sin(2.0 * PI * bassFreq * t) * 0.24
                val sample = ((bellTone + warmBass) * env * 8200.0).toInt().coerceIn(-32000, 32000)
                pcm[offset + i] = sample.toShort()
            }
        }
        val dataBytes = ByteArray(pcm.size * 2)
        ByteBuffer.wrap(dataBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm)
        val wav = ensureWavFormat(dataBytes, "audio/L16;rate=$sampleRate")
        FileOutputStream(file).use { it.write(wav) }
        return file
    }

    private fun playSweep(startFreq: Double, endFreq: Double, durationMs: Int) {
        val sampleRate = 22050
        val totalSamples = (sampleRate * durationMs) / 1000
        if (totalSamples <= 0) return
        val buffer = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val frac = i.toDouble() / totalSamples
            val freq = startFreq + (endFreq - startFreq) * frac
            phase += 2.0 * PI * freq / sampleRate
            val attack = if (i < 80) i / 80.0 else 1.0
            val decay = (1.0 - frac) * exp(-2.5 * frac)
            val wave = sin(phase) * 0.72 + sin(phase * 2.0) * 0.22
            buffer[i] = (wave * attack * decay * 14500.0).toInt().coerceIn(-32000, 32000).toShort()
        }
        writeAndPlayPcm(buffer, sampleRate, durationMs + 50)
    }

    private fun playNotes(frequencies: List<Double>, durationMs: Int, harmonics: Boolean = false) {
        val sampleRate = 22050
        val samplesPerNote = (sampleRate * durationMs) / 1000
        val totalSamples = samplesPerNote * frequencies.size
        if (totalSamples <= 0) return
        val buffer = ShortArray(totalSamples)

        frequencies.forEachIndexed { idx, freq ->
            val start = idx * samplesPerNote
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / sampleRate
                val attack = if (i < 110) i / 110.0 else 1.0
                val decay = exp(-5.8 * t)
                val wave = if (harmonics) {
                    sin(2.0 * PI * freq * t) * 0.68 +
                        sin(2.0 * PI * (freq * 2.0) * t) * 0.22 +
                        sin(2.0 * PI * (freq * 3.0) * t) * 0.08
                } else {
                    sin(2.0 * PI * freq * t)
                }
                buffer[start + i] = (wave * attack * decay * 14000.0).toInt().coerceIn(-32000, 32000).toShort()
            }
        }
        writeAndPlayPcm(buffer, sampleRate, frequencies.size * durationMs + 60)
    }

    private fun writeAndPlayPcm(buffer: ShortArray, sampleRate: Int, waitMs: Int) {
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val safeMinBuf = if (minBuf > 0) minBuf else 2048
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(safeMinBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(waitMs.toLong())
                track.stop()
            }
            track.release()
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack tone skipped: ${e.message}")
        }
    }

    private fun buildTeacherVoicePack(): List<TeacherClip> = buildList {
        add(TeacherClip("welcome", "خوش‌آمدگویی خانه", "عمومی", "سلام عزیزم! به باغ الفبا خوش اومدی. من خانم سارا هستم، بیا با هم بازی کنیم!"))
        add(TeacherClip("map_intro", "راهنمای نقشه باغ", "عمومی", "اینجا نقشه باغ نشانه‌هاست! روی نشانه روشن بزن تا با هم یاد بگیریم."))
        add(TeacherClip("word_intro", "راهنمای کلمه‌سازی", "عمومی", "بیا با چیدن حروف رنگارنگ، کلمه‌های قشنگ بسازیم!"))
        add(TeacherClip("sentence_intro", "راهنمای جمله‌سازی", "عمومی", "کارت‌های تصویر رو به ترتیب بچین تا جمله‌های زیبا بسازی!"))
        add(TeacherClip("review_intro", "راهنمای مرور تصویری", "عمومی", "وقت بازی مرور تصویری هست! نشانه گمشده رو پیدا کن."))
        add(TeacherClip("praise_great", "تشویق قهرمان", "عمومی", "آفرین قهرمان کوچک! خیلی قشنگ انجامش دادی!"))
        add(TeacherClip("retry_gentle", "دلگرمی برای تلاش دوباره", "عمومی", "اشکالی نداره عزیزم، دوباره با هم امتحان می‌کنیم!"))

        CurriculumCatalog.letters.forEach { letter ->
            add(
                TeacherClip(
                    id = "letter_${letter.id}",
                    title = "نشانه ${letter.displayGlyph} (${letter.name})",
                    category = "نشانه‌ها",
                    text = "این نشانه ${letter.name} هست. ${letter.phoneticCue}، مثل ${letter.exampleWord}!"
                )
            )
        }
        CurriculumCatalog.wordLessons.forEach { word ->
            add(
                TeacherClip(
                    id = "word_${word.id}",
                    title = "کلمه «${word.word}»",
                    category = "کلمه‌ها",
                    text = "کلمه ${word.word}! ${word.hintText}"
                )
            )
        }
        CurriculumCatalog.sentenceLessons.forEach { sentence ->
            add(
                TeacherClip(
                    id = "sentence_${sentence.id}",
                    title = "جمله «${sentence.fullSentence}»",
                    category = "جمله‌ها",
                    text = sentence.fullSentence
                )
            )
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        voicePlayer.release()
        musicPlayer.release()
        scope.cancel()
    }
}
