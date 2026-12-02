package com.example.domain.model

import androidx.compose.ui.graphics.Color

data class LetterForms(
    val isolated: String,
    val initial: String,
    val medial: String,
    val finalForm: String
)

data class PersianLetter(
    val id: String,
    val orderIndex: Int, // 1..32 in Iranian 1st-grade textbook order
    val chapterIndex: Int, // 1..4
    val glyph: String,
    val displayGlyph: String,
    val name: String,
    val phoneticCue: String,
    val forms: LetterForms,
    val characterTitle: String,
    val characterEmoji: String,
    val exampleWord: String,
    val exampleEmoji: String,
    val exampleSentence: String,
    val tracingHint: String,
    val accentColor: Color,
    val isFreeStarter: Boolean = false
)

data class GardenChapter(
    val index: Int,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentColor: Color
)

data class WordLesson(
    val id: String,
    val word: String,
    val syllables: List<String>,
    val letterTiles: List<String>,
    val emoji: String,
    val hintText: String,
    val requiredChapter: Int
)

data class SentenceLesson(
    val id: String,
    val words: List<String>,
    val fullSentence: String,
    val emojiScene: String,
    val hintText: String
)

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val accentColor: Color
)
