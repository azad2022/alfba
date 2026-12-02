package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.TeacherClip
import com.example.audio.VoicePackDownloadState
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.components.ClayButton
import com.example.ui.components.ClayCard
import com.example.ui.components.TopGardenBar
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.CoralPeachDark
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderDark
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SunnyContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.viewmodel.AlefbaUiState

@Composable
fun ParentDashboardScreen(
    state: AlefbaUiState,
    voicePackState: VoicePackDownloadState,
    teacherClips: List<TeacherClip>,
    hasGeminiKey: Boolean,
    onPreviewClip: (TeacherClip) -> Unit,
    onImportClip: (String, Uri) -> Unit,
    onRemoveClip: (String) -> Unit,
    onDownloadTeacherVoices: () -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onToggleBackgroundMusic: (Boolean) -> Unit,
    onSpeechSpeedChange: (Float) -> Unit,
    onToggleFullVersion: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }
    var showClipStudio by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("همه") }
    var pendingClipIdForImport by remember { mutableStateOf<String?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val targetId = pendingClipIdForImport
        if (uri != null && targetId != null) {
            onImportClip(targetId, uri)
        }
        pendingClipIdForImport = null
    }

    val totalAttempts = state.letterProgress.values.sumOf { it.attemptCount }
    val totalCorrect = state.letterProgress.values.sumOf { it.correctCount }
    val accuracyPercent = if (totalAttempts > 0) (totalCorrect * 100) / totalAttempts else 100

    val categories = listOf("همه", "عمومی", "نشانه‌ها", "کلمه‌ها", "جمله‌ها")
    val filteredClips = remember(teacherClips, selectedCategory) {
        if (selectedCategory == "همه") teacherClips
        else teacherClips.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "داشبورد والدین و تنظیمات",
            stars = state.totalStars,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Analytics Summary
            item {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SoftMintContainer.copy(alpha = 0.55f),
                    borderColor = SoftMint
                ) {
                    Text(
                        text = "گزارش پیشرفت یادگیری کودک",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox(
                            label = "نشانه‌های آموخته",
                            value = "${state.masteredLettersCount.toPersianDigits()} / ۳۲",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "کلمه‌های ساخته",
                            value = "${state.completedWordsCount.toPersianDigits()} / ${CurriculumCatalog.wordLessons.size.toPersianDigits()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox(
                            label = "جمله‌های کامل",
                            value = "${state.completedSentencesCount.toPersianDigits()} / ${CurriculumCatalog.sentenceLessons.size.toPersianDigits()}",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "دقت پاسخ‌ها",
                            value = "٪${accuracyPercent.toPersianDigits()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Free Offline Pre-Recorded Voice Studio & System Persian TTS
            item {
                val packProgress = if (voicePackState.totalCount > 0) {
                    voicePackState.cachedCount.toFloat() / voicePackState.totalCount.toFloat()
                } else 0f

                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = LavenderContainer.copy(alpha = 0.72f),
                    borderColor = LavenderBerry
                ) {
                    Text(
                        text = "🎙️ استودیوی صدای رایگان و آفلاین خانم سارا",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "کاملاً رایگان و بدون نیاز به پرداخت! می‌توانید فایل صدای ضبط‌شده خودتان یا معلم (MP3 / WAV / M4A) را به هر درس وصل کنید تا همیشه آفلاین پخش شود، یا از صدای فارسی رایگان گوشی استفاده کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Offline Android Persian TTS Status & 1-Tap Free Installer
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (voicePackState.persianTtsReady) SoftMintContainer.copy(alpha = 0.75f) else SkyBlueContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = if (voicePackState.persianTtsReady) LeafGreen else SkyBlue
                                )
                                Text(
                                    text = if (voicePackState.persianTtsReady) {
                                        "صدای فارسی آفلاین گوشی فعال است ✅"
                                    } else {
                                        "صدای فارسی آفلاین گوشی نصب نیست"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepInk
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                                    val settingsIntent = Intent("com.android.settings.TTS_SETTINGS")
                                    runCatching { context.startActivity(installIntent) }
                                        .onFailure { runCatching { context.startActivity(settingsIntent) } }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("install_persian_tts_button")
                            ) {
                                Text("فعال‌سازی رایگان صدای فارسی گوگل در گوشی")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "صداهای ضبط‌شده آماده آفلاین:",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepInk
                        )
                        Text(
                            text = "${voicePackState.cachedCount.toPersianDigits()} از ${voicePackState.totalCount.toPersianDigits()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (voicePackState.cachedCount == voicePackState.totalCount && voicePackState.totalCount > 0) LeafGreen else LavenderDark
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { packProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = LavenderBerry,
                        trackColor = Color.White
                    )

                    if (hasGeminiKey) {
                        Spacer(modifier = Modifier.height(12.dp))
                        ClayButton(
                            text = if (voicePackState.isDownloading) "در حال ساخت و ذخیره صداها..." else "ساخت خودکار با طرح رایگان جمنای",
                            icon = Icons.Rounded.CloudDownload,
                            enabled = !voicePackState.isDownloading,
                            onClick = onDownloadTeacherVoices,
                            containerColor = LavenderBerry,
                            shadowColor = LavenderDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("download_teacher_voices_button")
                        )
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "نکته: کلید Gemini API در سایت aistudio.google.com دارای سهمیه رایگان (بدون پرداخت) است، اما بدون آن هم می‌توانید با دکمه‌های زیر فایل صوتی خودتان را رایگان قرار دهید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk
                        )
                    }

                    if (voicePackState.lastError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = voicePackState.lastError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralPeach
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.75f))
                            .clickable { showClipStudio = !showClipStudio }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "افزودن صدای ضبط‌شده به هر درس (${filteredClips.size.toPersianDigits()} مورد)",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepInk
                        )
                        Icon(
                            imageVector = if (showClipStudio) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "باز یا بسته کردن لیست صداها",
                            tint = LavenderDark
                        )
                    }

                    if (showClipStudio) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LavenderBerry,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (showClipStudio) {
                items(filteredClips, key = { it.id }) { clip ->
                    val isReady = clip.id in voicePackState.readyClipIds
                    TeacherClipRowCard(
                        clip = clip,
                        isReady = isReady,
                        onPreview = { onPreviewClip(clip) },
                        onPickAudio = {
                            pendingClipIdForImport = clip.id
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        onRemove = { onRemoveClip(clip.id) }
                    )
                }
            }

            // Audio & Speech Speed Controls
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "تنظیمات صدا و گوینده",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingSwitchRow(
                        title = "افکت‌های صوتی تشویقی",
                        subtitle = "صدای ستاره، تشویق و ضربه‌ها",
                        checked = state.settings.soundEffectsEnabled,
                        onCheckedChange = onToggleSoundEffects
                    )

                    SettingSwitchRow(
                        title = "موسیقی ملایم پس‌زمینه",
                        subtitle = "ملودی آرام‌بخش هنگام بازی در باغ",
                        checked = state.settings.backgroundMusicEnabled,
                        onCheckedChange = onToggleBackgroundMusic
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "سرعت صحبت معلم: ${(state.settings.speechSpeed * 100).toInt().toPersianDigits()}٪",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Slider(
                        value = state.settings.speechSpeed,
                        onValueChange = onSpeechSpeedChange,
                        valueRange = 0.65f..1.15f,
                        colors = SliderDefaults.colors(
                            thumbColor = SoftMint,
                            activeTrackColor = SoftMint
                        )
                    )
                }
            }

            // Cafe Bazaar Freemium / Full Access Control
            item {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SunnyContainer.copy(alpha = 0.45f),
                    borderColor = SunnyMarigold
                ) {
                    Text(
                        text = "دسترسی فصل‌های پیشرفته (کافه‌بازار)",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "فصل اول (۸ نشانه اول) رایگان است و فصل‌های بعدی با پیشرفت کودک باز می‌شوند. برای باز کردن فوری تمام ۳۲ نشانه می‌توانید کلید زیر را فعال کنید:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "باز کردن کامل همه ۳۲ نشانه (حالت معلم/والدین)",
                        subtitle = "بدون نیاز به انتظار برای باز شدن مراحل",
                        checked = state.settings.fullVersionUnlocked,
                        onCheckedChange = onToggleFullVersion,
                        testTag = "full_unlock_switch"
                    )
                }
            }

            // Reset Progress
            item {
                ClayButton(
                    text = "بازنشانی پیشرفت و شروع از اول",
                    icon = Icons.Rounded.DeleteForever,
                    onClick = { confirmReset = true },
                    containerColor = CoralPeach,
                    shadowColor = CoralPeachDark,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("پاک کردن پیشرفت؟") },
            text = { Text("تمام ستاره‌ها، نشان‌ها و تمرین‌های ثبت‌شده پاک می‌شوند. مطمئن هستید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPeach)
                ) {
                    Text("بله، پاک شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun TeacherClipRowCard(
    clip: TeacherClip,
    isReady: Boolean,
    onPreview: () -> Unit,
    onPickAudio: () -> Unit,
    onRemove: () -> Unit
) {
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (isReady) SoftMintContainer.copy(alpha = 0.4f) else Color.White,
        borderColor = if (isReady) LeafGreen.copy(alpha = 0.5f) else LavenderContainer
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (isReady) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "آماده آفلاین",
                        tint = LeafGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = clip.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepInk
                )
            }
            Text(
                text = "voice_${clip.id}",
                style = MaterialTheme.typography.labelMedium,
                color = MutedInk
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "متن پیشنهادی: «${clip.text}»",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedInk
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPreview,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "پخش",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("پخش")
            }

            Button(
                onClick = onPickAudio,
                colors = ButtonDefaults.buttonColors(containerColor = LavenderBerry),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AudioFile,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isReady) "تغییر فایل صدا" else "انتخاب فایل صوتی")
            }

            if (isReady) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "حذف فایل صوتی",
                        tint = CoralPeach
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier,
        containerColor = Color.White
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = LavenderBerry
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedInk
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = DeepInk)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SoftMint),
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
