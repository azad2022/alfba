package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PersianAudioEngine
import com.example.audio.VoicePackDownloadState
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.AlefbaDatabase
import com.example.data.local.AlefbaRepository
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SentenceProgressEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.local.WordProgressEntity
import com.example.domain.model.PersianLetter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AlefbaUiState(
    val letterProgress: Map<String, LetterProgressEntity> = emptyMap(),
    val wordProgress: Map<String, WordProgressEntity> = emptyMap(),
    val sentenceProgress: Map<String, SentenceProgressEntity> = emptyMap(),
    val settings: UserSettings = UserSettings(),
    val totalStars: Int = 0,
    val masteredLettersCount: Int = 0,
    val completedWordsCount: Int = 0,
    val completedSentencesCount: Int = 0,
    val unlockedBadgeIds: Set<String> = emptySet(),
    val dueReviewLetters: List<PersianLetter> = emptyList(),
    val canClaimDailyGift: Boolean = false,
    val celebrationMessage: String? = null
)

class AlefbaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AlefbaDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val repository = AlefbaRepository(db.alefbaDao(), prefsRepo)
    val audioEngine = PersianAudioEngine(application)

    private val _celebrationMessage = MutableStateFlow<String?>(null)

    val isSpeaking: StateFlow<Boolean> = audioEngine.isSpeaking
    val teacherSubtitle: StateFlow<String> = audioEngine.teacherSubtitle
    val voicePackState: StateFlow<VoicePackDownloadState> = audioEngine.packState

    private val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val yesterdayKey: String
        get() {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

    init {
        viewModelScope.launch {
            prefsRepo.updateDailyVisit(todayKey, yesterdayKey)
        }
    }

    val uiState: StateFlow<AlefbaUiState> = combine(
        repository.letterProgressFlow,
        repository.wordProgressFlow,
        repository.sentenceProgressFlow,
        prefsRepo.settingsFlow,
        _celebrationMessage
    ) { lettersList, wordsList, sentencesList, settings, celebration ->

        audioEngine.updateSettings(
            soundEnabled = settings.soundEffectsEnabled,
            musicEnabled = settings.backgroundMusicEnabled,
            rate = settings.speechSpeed
        )

        val letterMap = lettersList.associateBy { it.letterId }
        val wordMap = wordsList.associateBy { it.wordId }
        val sentenceMap = sentencesList.associateBy { it.sentenceId }

        val letterStars = lettersList.sumOf { it.stars }
        val wordStars = wordsList.sumOf { it.stars }
        val sentenceStars = sentencesList.count { it.completed } * 3
        val totalStars = letterStars + wordStars + sentenceStars + settings.bonusStars

        val masteredLetters = lettersList.count { it.stars >= 1 }
        val completedWords = wordsList.count { it.completed }
        val completedSentences = sentencesList.count { it.completed }

        val unlockedBadges = buildSet {
            if (masteredLetters >= 1) add("b_first_letter")
            val chapter1Done = CurriculumCatalog.letters
                .filter { it.chapterIndex == 1 }
                .all { (letterMap[it.id]?.stars ?: 0) >= 1 }
            if (chapter1Done) add("b_garden_1")
            if (settings.tracingPracticeCount >= 5) add("b_writer")
            if (settings.voiceRecordingCount >= 1) add("b_speaker")
            if (completedWords >= 5) add("b_word_maker")
            if (completedSentences >= 3) add("b_story_teller")
            if (settings.streakDays >= 3) add("b_streak_3")
            if (masteredLetters >= 20) add("b_master_all")
        }

        val now = System.currentTimeMillis()
        val dueLetters = CurriculumCatalog.letters.filter { letter ->
            val prog = letterMap[letter.id]
            val unlocked = isLetterUnlocked(letter, letterMap, settings.fullVersionUnlocked)
            unlocked && (prog == null || prog.nextReviewAt <= now || prog.masteryLevel < 2)
        }.take(6)

        AlefbaUiState(
            letterProgress = letterMap,
            wordProgress = wordMap,
            sentenceProgress = sentenceMap,
            settings = settings,
            totalStars = totalStars,
            masteredLettersCount = masteredLetters,
            completedWordsCount = completedWords,
            completedSentencesCount = completedSentences,
            unlockedBadgeIds = unlockedBadges,
            dueReviewLetters = dueLetters,
            canClaimDailyGift = settings.lastDailyGiftDay != todayKey,
            celebrationMessage = celebration
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AlefbaUiState()
    )

    fun isChapterUnlocked(chapterIndex: Int): Boolean {
        val state = uiState.value
        return repository.isChapterUnlocked(
            chapterIndex = chapterIndex,
            progressMap = state.letterProgress,
            fullUnlocked = state.settings.fullVersionUnlocked
        )
    }

    fun isLetterUnlocked(
        letter: PersianLetter,
        progressMap: Map<String, LetterProgressEntity> = uiState.value.letterProgress,
        fullUnlocked: Boolean = uiState.value.settings.fullVersionUnlocked
    ): Boolean {
        return repository.isChapterUnlocked(letter.chapterIndex, progressMap, fullUnlocked)
    }

    fun speakTeacher(text: String, clipId: String? = null) {
        audioEngine.speakAsTeacher(text, clipId)
    }

    fun repeatLastTeacherMessage() {
        audioEngine.repeatLastTeacherMessage()
    }

    fun getTeacherClips() = audioEngine.teacherClips

    fun importPreRecordedClip(clipId: String, uri: android.net.Uri) {
        audioEngine.importPreRecordedClip(clipId, uri)
    }

    fun removeCustomClip(clipId: String) {
        audioEngine.removeCustomClip(clipId)
    }

    fun hasGeminiKey(): Boolean = audioEngine.hasGeminiApiKey()

    fun downloadAllTeacherVoices() = audioEngine.downloadAllTeacherVoices()

    fun playTap() = audioEngine.playTapPop()
    fun playBubblePop() = audioEngine.playBubblePop()
    fun playWordSnap() = audioEngine.playWordSnap()
    fun playBrushSparkle() = audioEngine.playBrushSparkle()
    fun playSuccess() = audioEngine.playSuccessChime()
    fun playRetry() = audioEngine.playGentleRetry()

    fun completeTracing(letter: PersianLetter) {
        viewModelScope.launch {
            repository.recordLetterPractice(
                letterId = letter.id,
                starsEarned = 2,
                traced = true
            )
            audioEngine.playSuccessChime()
            audioEngine.speakAsTeacher("آفرین عزیزم! نشانه ${letter.name} رو خیلی قشنگ نوشتی!", "praise_great")
            triggerCelebration("آفرین خوش‌خط! ۲ ستاره گرفتی 🌟")
        }
    }

    fun completeBubbleGame(letter: PersianLetter) {
        viewModelScope.launch {
            repository.recordLetterPractice(
                letterId = letter.id,
                starsEarned = 3,
                recordedVoice = true,
                answeredCorrectly = true
            )
            audioEngine.playStarSparkle()
            audioEngine.speakAsTeacher("هورا قهرمان! همه حباب‌های نشانه ${letter.name} رو ترکوندی!", "letter_${letter.id}")
            triggerCelebration("حباب‌بازی عالی! ۳ ستاره طلایی برای نشانه ${letter.displayGlyph} 🫧⭐")
        }
    }

    fun recordLetterQuizAnswer(letter: PersianLetter, isCorrect: Boolean) {
        viewModelScope.launch {
            if (isCorrect) {
                repository.recordLetterPractice(
                    letterId = letter.id,
                    starsEarned = 3,
                    answeredCorrectly = true
                )
                audioEngine.playStarSparkle()
                audioEngine.speakAsTeacher("آفرین قهرمان! این نشانه ${letter.name} مثل ${letter.exampleWord} هست!", "letter_${letter.id}")
                triggerCelebration("هورا! ۳ ستاره طلایی برای نشانه ${letter.displayGlyph} ⭐")
            } else {
                repository.recordLetterPractice(
                    letterId = letter.id,
                    starsEarned = 0,
                    answeredCorrectly = false
                )
                audioEngine.playGentleRetry()
                audioEngine.speakAsTeacher("اشکالی نداره عزیزم، دوباره با هم امتحان می‌کنیم!", "retry_gentle")
            }
        }
    }

    fun completeWord(wordId: String, wordText: String) {
        viewModelScope.launch {
            repository.markWordCompleted(wordId, stars = 3)
            audioEngine.playStarSparkle()
            audioEngine.speakAsTeacher("عالیه عزیزم! کلمه $wordText رو درست ساختی!", "word_$wordId")
            triggerCelebration("کلمه «$wordText» کامل شد! 🎉")
        }
    }

    fun completeSentence(sentenceId: String, fullSentence: String) {
        viewModelScope.launch {
            repository.markSentenceCompleted(sentenceId)
            audioEngine.playStarSparkle()
            audioEngine.speakAsTeacher(fullSentence, "sentence_$sentenceId")
            triggerCelebration("جمله کامل شد! آفرین نویسنده کوچک 📖✨")
        }
    }

    fun claimDailyGift() {
        viewModelScope.launch {
            prefsRepo.claimDailyGift(todayKey, rewardStars = 5)
            audioEngine.playStarSparkle()
            audioEngine.speakAsTeacher("جایزه امروزت ۵ تا ستاره طلایی هست! نوش جانت!", "praise_great")
            triggerCelebration("هدیه امروز: ۵ ستاره طلایی 🎁⭐")
        }
    }

    fun setSoundEffects(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEffects(enabled) }
    }

    fun setBackgroundMusic(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBackgroundMusic(enabled) }
    }

    fun setSpeechSpeed(speed: Float) {
        viewModelScope.launch { prefsRepo.setSpeechSpeed(speed) }
    }

    fun setFullVersionUnlocked(unlocked: Boolean) {
        viewModelScope.launch { prefsRepo.setFullVersionUnlocked(unlocked) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    fun triggerCelebration(message: String) {
        _celebrationMessage.value = message
    }

    fun dismissCelebration() {
        _celebrationMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
