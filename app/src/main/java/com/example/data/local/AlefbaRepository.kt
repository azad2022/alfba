package com.example.data.local

import com.example.data.curriculum.CurriculumCatalog
import kotlinx.coroutines.flow.Flow

class AlefbaRepository(
    private val dao: AlefbaDao,
    val preferences: UserPreferencesRepository
) {
    val letterProgressFlow: Flow<List<LetterProgressEntity>> = dao.observeLetterProgress()
    val wordProgressFlow: Flow<List<WordProgressEntity>> = dao.observeWordProgress()
    val sentenceProgressFlow: Flow<List<SentenceProgressEntity>> = dao.observeSentenceProgress()

    suspend fun recordLetterPractice(
        letterId: String,
        starsEarned: Int,
        traced: Boolean = false,
        recordedVoice: Boolean = false,
        answeredCorrectly: Boolean? = null
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getLetterProgress(letterId) ?: LetterProgressEntity(letterId = letterId)

        val nextMastery = when (answeredCorrectly) {
            true -> (existing.masteryLevel + 1).coerceAtMost(5)
            false -> (existing.masteryLevel - 1).coerceAtLeast(0)
            null -> if (existing.masteryLevel == 0 && (traced || starsEarned > 0)) 1 else existing.masteryLevel
        }

        // Spaced Repetition intervals: 6h, 1d, 3d, 7d, 14d, 30d
        val intervalHours = when (nextMastery) {
            0 -> 1L
            1 -> 6L
            2 -> 24L
            3 -> 72L
            4 -> 168L
            else -> 360L
        }

        val updated = existing.copy(
            stars = maxOf(existing.stars, starsEarned.coerceIn(0, 3)),
            isTraced = existing.isTraced || traced,
            hasRecordedVoice = existing.hasRecordedVoice || recordedVoice,
            masteryLevel = nextMastery,
            nextReviewAt = now + intervalHours * 3_600_000L,
            lastPracticedAt = now,
            attemptCount = existing.attemptCount + if (answeredCorrectly != null) 1 else 0,
            correctCount = existing.correctCount + if (answeredCorrectly == true) 1 else 0
        )
        dao.upsertLetterProgress(updated)
        if (traced && !existing.isTraced) {
            preferences.incrementTracingCount()
        }
        if (recordedVoice && !existing.hasRecordedVoice) {
            preferences.incrementVoiceCount()
        }
    }

    suspend fun markWordCompleted(wordId: String, stars: Int = 3) {
        dao.upsertWordProgress(
            WordProgressEntity(
                wordId = wordId,
                completed = true,
                stars = stars,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markSentenceCompleted(sentenceId: String) {
        dao.upsertSentenceProgress(
            SentenceProgressEntity(
                sentenceId = sentenceId,
                completed = true,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetAllProgress() {
        dao.clearLetters()
        dao.clearWords()
        dao.clearSentences()
        preferences.resetAllStats()
    }

    fun isChapterUnlocked(
        chapterIndex: Int,
        progressMap: Map<String, LetterProgressEntity>,
        fullUnlocked: Boolean
    ): Boolean {
        if (chapterIndex == 1 || fullUnlocked) return true
        val prevChapterLetters = CurriculumCatalog.letters.filter { it.chapterIndex == chapterIndex - 1 }
        val completedInPrev = prevChapterLetters.count { (progressMap[it.id]?.stars ?: 0) >= 1 }
        // Unlock next garden when child earns stars on at least 5 of 8 letters in previous garden
        return completedInPrev >= 5
    }
}
