package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "letter_progress")
data class LetterProgressEntity(
    @PrimaryKey val letterId: String,
    val stars: Int = 0, // 0..3
    val isTraced: Boolean = false,
    val hasRecordedVoice: Boolean = false,
    val masteryLevel: Int = 0, // 0..5 for Spaced Repetition
    val nextReviewAt: Long = 0L,
    val lastPracticedAt: Long = 0L,
    val attemptCount: Int = 0,
    val correctCount: Int = 0
)

@Entity(tableName = "word_progress")
data class WordProgressEntity(
    @PrimaryKey val wordId: String,
    val completed: Boolean = false,
    val stars: Int = 0,
    val completedAt: Long = 0L
)

@Entity(tableName = "sentence_progress")
data class SentenceProgressEntity(
    @PrimaryKey val sentenceId: String,
    val completed: Boolean = false,
    val completedAt: Long = 0L
)
