package com.example.nallanudi.ui.saved

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nallanudi.R
import com.example.nallanudi.data.repository.WordRepository
import com.example.nallanudi.databinding.ActivitySavedWordsBinding
import com.example.nallanudi.ui.detail.DetailActivity
import com.example.nallanudi.ui.flashcards.FlashcardActivity
import com.example.nallanudi.ui.home.HomeActivity
import com.example.nallanudi.ui.settings.SettingsActivity
import com.example.nallanudi.utils.Constants
import kotlinx.coroutines.launch

class SavedWordsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedWordsBinding
    private lateinit var repository: WordRepository
    private lateinit var adapter: SavedWordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedWordsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = WordRepository.getInstance(this)

        setupList()
        setupBottomNav()
        binding.btnBack.setOnClickListener { finish() }

        observeSavedWords()
    }

    private fun setupList() {
        adapter = SavedWordAdapter(
            onWordClicked = { word ->
                startActivity(Intent(this, DetailActivity::class.java).putExtra(Constants.EXTRA_WORD_ID, word.id))
            },
            onRemoveClicked = { word ->
                lifecycleScope.launch {
                    repository.setSaved(word.id, false)
                    Toast.makeText(this@SavedWordsActivity, getString(R.string.word_removed), Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.recyclerSavedWords.layoutManager = LinearLayoutManager(this)
        binding.recyclerSavedWords.adapter = adapter
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_saved
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_saved -> true

                R.id.nav_flashcards -> {
                    startActivity(Intent(this, FlashcardActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    finish()
                    true
                }

                else -> false
            }
        }
    }

    private fun observeSavedWords() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                repository.getSavedWords().collect { words ->
                    adapter.submitList(words)
                    binding.emptyState.root.visibility = if (words.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
