package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AlefbaDao {
    @Query("SELECT * FROM letter_progress")
    fun observeLetterProgress(): Flow<List<LetterProgressEntity>>

    @Query("SELECT * FROM letter_progress WHERE letterId = :letterId LIMIT 1")
    suspend fun getLetterProgress(letterId: String): LetterProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLetterProgress(entity: LetterProgressEntity)

    @Query("SELECT * FROM word_progress")
    fun observeWordProgress(): Flow<List<WordProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWordProgress(entity: WordProgressEntity)

    @Query("SELECT * FROM sentence_progress")
    fun observeSentenceProgress(): Flow<List<SentenceProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSentenceProgress(entity: SentenceProgressEntity)

    @Query("DELETE FROM letter_progress")
    suspend fun clearLetters()

    @Query("DELETE FROM word_progress")
    suspend fun clearWords()

    @Query("DELETE FROM sentence_progress")
    suspend fun clearSentences()
}
