package com.example.nallanudi.ui.detail

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.nallanudi.R
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.data.repository.WordRepository
import com.example.nallanudi.databinding.ActivityDetailBinding
import com.example.nallanudi.utils.Constants
import com.example.nallanudi.utils.TTSHelper
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var repository: WordRepository
    private lateinit var ttsHelper: TTSHelper

    private var wordId: Int = -1
    private var currentWord: WordEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = WordRepository.getInstance(this)
        ttsHelper = TTSHelper(this)

        wordId = intent.getIntExtra(Constants.EXTRA_WORD_ID, -1)
        if (wordId == -1) {
            Toast.makeText(this, "Word not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnPronounce.setOnClickListener {
            currentWord?.let { word -> ttsHelper.speak(word.englishWord) }
        }
        binding.btnSaveWord.setOnClickListener {
            currentWord?.let { word -> toggleSaved(word) }
        }

        observeWord()
    }

    private fun observeWord() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                repository.getWordById(wordId).collect { word ->
                    if (word != null) {
                        currentWord = word
                        bindWord(word)
                    }
                }
            }
        }
    }

    private fun bindWord(word: WordEntity) {
        binding.tvEnglishWord.text = word.englishWord
        binding.tvKannadaWord.text = word.kannadaWord
        binding.tvExplanation.text = word.explanation
        binding.tvSubject.text = word.subject

        binding.btnSaveWord.text = if (word.isSaved) {
            getString(R.string.remove_from_list)
        } else {
            getString(R.string.save_word)
        }
    }

    private fun toggleSaved(word: WordEntity) {
        lifecycleScope.launch {
            repository.setSaved(word.id, !word.isSaved)
            val message = if (word.isSaved) {
                getString(R.string.word_removed)
            } else {
                getString(R.string.word_saved)
            }
            Toast.makeText(this@DetailActivity, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        ttsHelper.shutdown()
        super.onDestroy()
    }
}
