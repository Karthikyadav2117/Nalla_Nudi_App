package com.example.nallanudi.ui.flashcards

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.nallanudi.R
import com.example.nallanudi.data.repository.WordRepository
import com.example.nallanudi.databinding.ActivityFlashcardBinding
import com.example.nallanudi.ui.home.HomeActivity
import com.example.nallanudi.ui.saved.SavedWordsActivity
import com.example.nallanudi.ui.settings.SettingsActivity
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class FlashcardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFlashcardBinding
    private lateinit var repository: WordRepository
    private lateinit var adapter: FlashcardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlashcardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = WordRepository.getInstance(this)
        adapter = FlashcardAdapter()

        setupViewPager()
        setupBottomNav()

        binding.btnBack.setOnClickListener { finish() }

        observeFlashcards()
    }

    private fun setupViewPager() {
        binding.viewPager.adapter = adapter
        binding.viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateCounter(position)
            }
        })
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_flashcards
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_saved -> {
                    startActivity(Intent(this, SavedWordsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_flashcards -> true

                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    finish()
                    true
                }

                else -> false
            }
        }
    }

    private fun observeFlashcards() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                repository.getSavedWords()
                    .combine(repository.getAllWords()) { savedWords, allWords ->
                        if (savedWords.isNotEmpty()) savedWords else allWords
                    }
                    .collect { words ->
                        adapter.submitList(words)
                        binding.emptyState.root.visibility = if (words.isEmpty()) View.VISIBLE else View.GONE
                        binding.viewPager.visibility = if (words.isEmpty()) View.GONE else View.VISIBLE
                        updateCounter(binding.viewPager.currentItem)
                    }
            }
        }
    }

    private fun updateCounter(position: Int) {
        val count = adapter.itemCount
        if (count == 0) {
            binding.tvCounter.text = getString(R.string.no_flashcards)
        } else {
            binding.tvCounter.text = getString(R.string.flashcard_counter, position + 1, count)
        }
    }
}
