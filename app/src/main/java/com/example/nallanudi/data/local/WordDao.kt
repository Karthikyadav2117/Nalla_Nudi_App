package com.example.nallanudi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>)

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Query(
        """
        SELECT * FROM words
        WHERE (:subject = '' OR subject = :subject)
          AND englishWord LIKE '%' || :query || '%'
        ORDER BY englishWord COLLATE NOCASE ASC
        LIMIT :maxResults
        """
    )
    fun searchWords(query: String, subject: String, maxResults: Int): Flow<List<WordEntity>>

    @Query("SELECT * FROM words ORDER BY englishWord COLLATE NOCASE ASC LIMIT 400")
    fun getAllWords(): Flow<List<WordEntity>>

    @Query(
        """
        SELECT * FROM words
        WHERE (:subject = '' OR subject = :subject)
        ORDER BY RANDOM()
        LIMIT :maxResults
        """
    )
    suspend fun getRandomWordsBySubject(subject: String, maxResults: Int): List<WordEntity>

    @Query("SELECT * FROM words WHERE subject = :subject ORDER BY englishWord COLLATE NOCASE ASC")
    fun getWordsBySubject(subject: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE isSaved = 1 ORDER BY englishWord COLLATE NOCASE ASC")
    fun getSavedWords(): Flow<List<WordEntity>>

    @Query("UPDATE words SET isSaved = :isSaved WHERE id = :wordId")
    suspend fun updateSavedState(wordId: Int, isSaved: Boolean)

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    fun getWordById(wordId: Int): Flow<WordEntity?>

    @Query("SELECT * FROM words ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomWord(): WordEntity?

    @Query("SELECT * FROM words ORDER BY englishWord COLLATE NOCASE ASC LIMIT 1 OFFSET :offset")
    suspend fun getWordOfDay(offset: Int): WordEntity?
}
