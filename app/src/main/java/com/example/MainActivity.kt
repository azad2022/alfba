package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.ParentGateDialog
import com.example.ui.components.TeacherCompanionDock
import com.example.ui.screens.AlphabetMapScreen
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LetterDetailScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.SentenceBuilderScreen
import com.example.ui.screens.SpacedReviewScreen
import com.example.ui.screens.WordBuilderScreen
import com.example.ui.theme.BaghAlefbaTheme
import com.example.ui.theme.CreamSky
import com.example.ui.viewmodel.AlefbaViewModel

object AlefbaRoutes {
    const val HOME = "home"
    const val ALPHABET_MAP = "alphabet_map"
    const val LETTER_DETAIL = "letter_detail/{letterId}"
    const val WORD_BUILDER = "word_builder"
    const val SENTENCE_BUILDER = "sentence_builder"
    const val SPACED_REVIEW = "spaced_review"
    const val BADGES = "badges"
    const val PARENT_DASHBOARD = "parent_dashboard"

    fun letterDetail(letterId: String) = "letter_detail/$letterId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaghAlefbaTheme {
                BaghAlefbaApp()
            }
        }
    }
}

@Composable
fun BaghAlefbaApp(
    viewModel: AlefbaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val teacherSubtitle by viewModel.teacherSubtitle.collectAsStateWithLifecycle()
    val voicePackState by viewModel.voicePackState.collectAsStateWithLifecycle()

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    var showParentGate by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CreamSky,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = AlefbaRoutes.HOME
                    ) {
                        composable(AlefbaRoutes.HOME) {
                            LaunchedEffect(Unit) {
                                viewModel.speakTeacher(
                                    "سلام عزیزم! به باغ الفبا خوش اومدی. من خانم سارا هستم، بیا با هم بازی کنیم!",
                                    "welcome"
                                )
                            }
                            HomeScreen(
                                state = state,
                                isSpeaking = isSpeaking,
                                onTapMascot = {
                                    viewModel.speakTeacher(
                                        "سلام عزیزم! روی باغ نشانه‌ها بزن تا بازی رو شروع کنیم!",
                                        "welcome"
                                    )
                                },
                                onClaimGift = { viewModel.claimDailyGift() },
                                onOpenAlphabetMap = {
                                    viewModel.playTap()
                                    navController.navigate(AlefbaRoutes.ALPHABET_MAP)
                                },
                                onOpenWordBuilder = {
                                    viewModel.playTap()
                                    navController.navigate(AlefbaRoutes.WORD_BUILDER)
                                },
                                onOpenSentenceBuilder = {
                                    viewModel.playTap()
                                    navController.navigate(AlefbaRoutes.SENTENCE_BUILDER)
                                },
                                onOpenSpacedReview = {
                                    viewModel.playTap()
                                    navController.navigate(AlefbaRoutes.SPACED_REVIEW)
                                },
                                onOpenBadges = {
                                    viewModel.playTap()
                                    navController.navigate(AlefbaRoutes.BADGES)
                                },
                                onOpenParentGate = {
                                    viewModel.playTap()
                                    showParentGate = true
                                }
                            )
                        }

                        composable(AlefbaRoutes.ALPHABET_MAP) {
                            LaunchedEffect(Unit) {
                                viewModel.speakTeacher(
                                    "اینجا نقشه باغ نشانه‌هاست! روی نشانه روشن بزن تا با هم یاد بگیریم.",
                                    "map_intro"
                                )
                            }
                            AlphabetMapScreen(
                                state = state,
                                isChapterUnlocked = { viewModel.isChapterUnlocked(it) },
                                onLetterClick = { letter ->
                                    viewModel.playTap()
                                    navController.navigate(AlefbaRoutes.letterDetail(letter.id))
                                },
                                onLockedChapterTap = { _ ->
                                    viewModel.playRetry()
                                    viewModel.speakTeacher(
                                        "عزیزم، اول ۵ نشانه از باغ قبلی رو ستاره‌دار کن تا این باغ باز بشه!",
                                        "retry_gentle"
                                    )
                                    viewModel.triggerCelebration("اول ۵ نشانه از باغ قبلی رو ستاره‌دار کن تا این باغ باز بشه! 🌱⭐")
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = AlefbaRoutes.LETTER_DETAIL,
                            arguments = listOf(navArgument("letterId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val letterId = backStackEntry.arguments?.getString("letterId") ?: "alef"
                            val letter = remember(letterId) { CurriculumCatalog.findLetter(letterId) }

                            LaunchedEffect(letter.id) {
                                viewModel.speakTeacher(
                                    "این نشانه ${letter.name} هست. ${letter.phoneticCue}، مثل ${letter.exampleWord}!",
                                    "letter_${letter.id}"
                                )
                            }

                            LetterDetailScreen(
                                letter = letter,
                                totalStars = state.totalStars,
                                onTapChime = {
                                    viewModel.playTap()
                                    viewModel.speakTeacher(
                                        "نشانه ${letter.name}، مثل ${letter.exampleWord}!",
                                        "letter_${letter.id}"
                                    )
                                },
                                onBrushMove = { viewModel.playBrushSparkle() },
                                onCompleteTrace = { viewModel.completeTracing(letter) },
                                onBubblePop = { viewModel.playBubblePop() },
                                onWrongBubble = { viewModel.playRetry() },
                                onCompleteBubbleGame = { viewModel.completeBubbleGame(letter) },
                                onQuizAnswer = { correct ->
                                    viewModel.recordLetterQuizAnswer(letter, correct)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AlefbaRoutes.WORD_BUILDER) {
                            LaunchedEffect(Unit) {
                                viewModel.speakTeacher(
                                    "بیا با چیدن حروف رنگارنگ، کلمه‌های قشنگ بسازیم!",
                                    "word_intro"
                                )
                            }
                            WordBuilderScreen(
                                state = state,
                                onTapTile = { viewModel.playTap() },
                                onSnapCorrect = { viewModel.playWordSnap() },
                                onRetry = {
                                    viewModel.playRetry()
                                    viewModel.speakTeacher("اشکالی نداره عزیزم، یه نشانه دیگه رو امتحان کن!", "retry_gentle")
                                },
                                onWordCompleted = { id, word -> viewModel.completeWord(id, word) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AlefbaRoutes.SENTENCE_BUILDER) {
                            LaunchedEffect(Unit) {
                                viewModel.speakTeacher(
                                    "کارت‌های تصویر رو به ترتیب بچین تا جمله‌های زیبا بسازی!",
                                    "sentence_intro"
                                )
                            }
                            SentenceBuilderScreen(
                                state = state,
                                onTapWord = { viewModel.playTap() },
                                onSnapCorrect = { viewModel.playWordSnap() },
                                onRetry = {
                                    viewModel.playRetry()
                                    viewModel.speakTeacher("اشکالی نداره عزیزم، کارت درست رو پیدا کن!", "retry_gentle")
                                },
                                onSentenceCompleted = { id, sentence -> viewModel.completeSentence(id, sentence) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AlefbaRoutes.SPACED_REVIEW) {
                            LaunchedEffect(Unit) {
                                viewModel.speakTeacher(
                                    "وقت بازی مرور تصویری هست! نشانه گمشده رو پیدا کن.",
                                    "review_intro"
                                )
                            }
                            SpacedReviewScreen(
                                state = state,
                                onAnswer = { letter, correct ->
                                    viewModel.recordLetterQuizAnswer(letter, correct)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AlefbaRoutes.BADGES) {
                            BadgesScreen(
                                state = state,
                                onSpeakBadge = { msg ->
                                    viewModel.playSuccess()
                                    viewModel.speakTeacher(msg)
                                    viewModel.triggerCelebration(msg)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AlefbaRoutes.PARENT_DASHBOARD) {
                            ParentDashboardScreen(
                                state = state,
                                voicePackState = voicePackState,
                                teacherClips = viewModel.getTeacherClips(),
                                hasGeminiKey = viewModel.hasGeminiKey(),
                                onPreviewClip = { clip -> viewModel.speakTeacher(clip.text, clip.id) },
                                onImportClip = { clipId, uri -> viewModel.importPreRecordedClip(clipId, uri) },
                                onRemoveClip = { clipId -> viewModel.removeCustomClip(clipId) },
                                onDownloadTeacherVoices = { viewModel.downloadAllTeacherVoices() },
                                onToggleSoundEffects = { viewModel.setSoundEffects(it) },
                                onToggleBackgroundMusic = { viewModel.setBackgroundMusic(it) },
                                onSpeechSpeedChange = { viewModel.setSpeechSpeed(it) },
                                onToggleFullVersion = { viewModel.setFullVersionUnlocked(it) },
                                onResetProgress = { viewModel.resetAllProgress() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }

                // Persistent Female Teacher Companion ("خانم سارا") accompanying the child across all child sections
                if (currentRoute != AlefbaRoutes.PARENT_DASHBOARD) {
                    TeacherCompanionDock(
                        subtitle = teacherSubtitle,
                        isSpeaking = isSpeaking,
                        onTapTeacher = {
                            viewModel.repeatLastTeacherMessage()
                        }
                    )
                }
            }

            CelebrationOverlay(
                message = state.celebrationMessage,
                onDismiss = { viewModel.dismissCelebration() }
            )
        }
    }

    if (showParentGate) {
        ParentGateDialog(
            onDismiss = { showParentGate = false },
            onUnlocked = {
                showParentGate = false
                navController.navigate(AlefbaRoutes.PARENT_DASHBOARD)
            }
        )
    }
}
