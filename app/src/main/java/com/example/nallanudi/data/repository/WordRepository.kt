package com.example.nallanudi.data.repository

import android.content.Context
import com.example.nallanudi.data.local.AppDatabase
import com.example.nallanudi.data.local.JsonParser
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.utils.Constants
import com.example.nallanudi.utils.SharedPrefManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.Calendar

class WordRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val wordDao = AppDatabase.getInstance(appContext).wordDao()
    private val jsonParser = JsonParser(appContext)
    private val prefs = SharedPrefManager(appContext)

    suspend fun seedWordsIfRequired() {
        val count = wordDao.getWordCount()
        if (count > 0 && prefs.isDbSeeded()) return

        val words = jsonParser.parseWordsFromAssets()
        if (words.isNotEmpty()) {
            wordDao.insertAll(words)
            prefs.setDbSeeded(true)
        }
    }

    fun searchWords(query: String, subject: String): Flow<List<WordEntity>> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < Constants.MIN_SEARCH_QUERY_LENGTH) {
            return flowOf(emptyList())
        }

        val normalizedSubject = if (subject == Constants.SUBJECT_ALL) "" else subject
        return wordDao.searchWords(
            query = normalizedQuery,
            subject = normalizedSubject,
            maxResults = Constants.MAX_SEARCH_RESULTS
        )
    }

    fun getSavedWords(): Flow<List<WordEntity>> = wordDao.getSavedWords()

    fun getAllWords(): Flow<List<WordEntity>> = wordDao.getAllWords()

    suspend fun getRandomWordsBySubject(subject: String, limit: Int): List<WordEntity> {
        val normalizedSubject = if (subject == Constants.SUBJECT_ALL) "" else subject
        return wordDao.getRandomWordsBySubject(normalizedSubject, limit)
    }

    fun getWordById(wordId: Int): Flow<WordEntity?> = wordDao.getWordById(wordId)

    suspend fun setSaved(wordId: Int, isSaved: Boolean) {
        wordDao.updateSavedState(wordId, isSaved)
    }

    suspend fun getWordOfDay(): WordEntity? {
        val count = wordDao.getWordCount()
        if (count <= 0) return null

        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val offset = daySeed % count
        return wordDao.getWordOfDay(offset) ?: wordDao.getRandomWord()
    }

    companion object {
        @Volatile
        private var INSTANCE: WordRepository? = null

        fun getInstance(context: Context): WordRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: WordRepository(context).also { INSTANCE = it }
            }
        }
    }
}
