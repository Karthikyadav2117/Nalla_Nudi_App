package com.example.nallanudi.ui.home

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.animation.AnimationUtils
import com.example.nallanudi.R
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.databinding.ActivityHomeBinding
import com.example.nallanudi.ui.detail.DetailActivity
import com.example.nallanudi.ui.flashcards.FlashcardActivity
import com.example.nallanudi.ui.saved.SavedWordsActivity
import com.example.nallanudi.ui.settings.SettingsActivity
import com.example.nallanudi.utils.Constants
import com.example.nallanudi.utils.SharedPrefManager

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private var latestQuery: String = ""
    private var wordOfDayPulseAnimator: AnimatorSet? = null

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(application)
    }

    private lateinit var adapter: WordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHeader()
        setupRecyclerView()
        setupSearch()
        setupSubjectFilters()
        setupBottomNavigation()
        observeData()
        animateHomeEntry()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshWordOfDay()
    }

    private fun setupHeader() {
        val userName = SharedPrefManager(this).getUserName()
        binding.tvWelcome.text = getString(R.string.welcome_user, userName)
    }

    private fun setupRecyclerView() {
        adapter = WordAdapter(
            onWordClicked = { word -> openWordDetail(word) },
            onSaveClicked = { word -> viewModel.toggleSaved(word) }
        )
        binding.recyclerWords.layoutManager = LinearLayoutManager(this)
        binding.recyclerWords.adapter = adapter
        binding.recyclerWords.setHasFixedSize(true)
        (binding.recyclerWords.itemAnimator as? DefaultItemAnimator)?.apply {
            addDuration = 140
            removeDuration = 110
            moveDuration = 140
            changeDuration = 120
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { editable ->
            latestQuery = editable?.toString().orEmpty()
            viewModel.updateQuery(latestQuery)
        }
    }

    private fun setupSubjectFilters() {
        binding.chipGroupSubjects.setOnCheckedStateChangeListener { _, checkedIds ->
            val selected = when (checkedIds.firstOrNull()) {
                R.id.chipScience -> Constants.SUBJECT_SCIENCE
                R.id.chipMath -> Constants.SUBJECT_MATHEMATICS
                R.id.chipCommerce -> Constants.SUBJECT_COMMERCE
                R.id.chipComputerScience -> Constants.SUBJECT_COMPUTER_SCIENCE
                else -> Constants.SUBJECT_ALL
            }
            viewModel.updateSubject(selected)
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.selectedItemId = R.id.nav_home
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_saved -> {
                    startActivity(Intent(this, SavedWordsActivity::class.java))
                    true
                }

                R.id.nav_flashcards -> {
                    startActivity(Intent(this, FlashcardActivity::class.java))
                    true
                }

                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }

                else -> false
            }
        }
    }

    private fun observeData() {
        viewModel.words.observe(this) { words ->
            adapter.submitList(words)
            binding.emptyState.root.visibility = if (words.isEmpty()) View.VISIBLE else View.GONE
            updateSearchFeedback(words)

            if (words.isNotEmpty()) {
                binding.recyclerWords.scheduleLayoutAnimation()
            }
        }

        viewModel.wordOfDay.observe(this) { word ->
            if (word == null) {
                binding.cardWordOfDay.visibility = View.GONE
            } else {
                binding.cardWordOfDay.visibility = View.VISIBLE
                bindWordOfDay(word)
                startWordOfDayPulse()
            }
        }

        viewModel.loading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }
    }

    private fun bindWordOfDay(word: WordEntity) {
        binding.tvWodEnglish.text = word.englishWord
        binding.tvWodKannada.text = word.kannadaWord
        binding.tvWodSubject.text = getString(R.string.subject_prefix, word.subject)
        binding.cardWordOfDay.setOnClickListener { openWordDetail(word) }
    }

    private fun updateSearchFeedback(words: List<WordEntity>) {
        val query = latestQuery.trim()
        when {
            query.isBlank() -> {
                if (words.isEmpty()) {
                    binding.emptyState.tvEmptyTitle.text = getString(R.string.start_search_title)
                    binding.emptyState.tvEmptyMessage.text = getString(R.string.start_search_message)
                    binding.tvSearchResultHint.text =
                        getString(R.string.search_prompt_short, Constants.MIN_SEARCH_QUERY_LENGTH)
                } else {
                    binding.tvSearchResultHint.text = getString(
                        R.string.search_showing_random_section,
                        words.size
                    )
                }
            }

            query.length < Constants.MIN_SEARCH_QUERY_LENGTH -> {
                binding.emptyState.tvEmptyTitle.text = getString(R.string.start_search_title)
                binding.emptyState.tvEmptyMessage.text =
                    getString(R.string.search_prompt_short, Constants.MIN_SEARCH_QUERY_LENGTH)
                binding.tvSearchResultHint.text =
                    getString(R.string.search_prompt_short, Constants.MIN_SEARCH_QUERY_LENGTH)
            }

            words.isEmpty() -> {
                binding.emptyState.tvEmptyTitle.text = getString(R.string.empty_search_title)
                binding.emptyState.tvEmptyMessage.text = getString(R.string.search_no_result)
                binding.tvSearchResultHint.text = getString(R.string.search_no_result)
            }

            else -> {
                binding.tvSearchResultHint.text = getString(
                    R.string.search_showing_limited,
                    words.size,
                    Constants.MAX_SEARCH_RESULTS
                )
            }
        }
    }

    private fun animateHomeEntry() {
        val welcomeAnim = AnimationUtils.loadAnimation(this, R.anim.fade_up)
        binding.tvWelcome.startAnimation(welcomeAnim)

        val searchAnim = AnimationUtils.loadAnimation(this, R.anim.fade_up).apply {
            startOffset = 60
        }
        binding.tilSearch.startAnimation(searchAnim)

        val chipsAnim = AnimationUtils.loadAnimation(this, R.anim.fade_up).apply {
            startOffset = 120
        }
        binding.chipGroupSubjects.startAnimation(chipsAnim)

        val cardAnim = AnimationUtils.loadAnimation(this, R.anim.fade_up).apply {
            startOffset = 180
        }
        binding.cardWordOfDay.startAnimation(cardAnim)
    }

    private fun startWordOfDayPulse() {
        wordOfDayPulseAnimator?.cancel()

        val scaleX = ObjectAnimator.ofFloat(binding.cardWordOfDay, View.SCALE_X, 1f, 1.015f, 1f).apply {
            duration = 2400
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
        }
        val scaleY = ObjectAnimator.ofFloat(binding.cardWordOfDay, View.SCALE_Y, 1f, 1.015f, 1f).apply {
            duration = 2400
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
        }

        wordOfDayPulseAnimator = AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            start()
        }
    }

    private fun openWordDetail(word: WordEntity) {
        startActivity(
            Intent(this, DetailActivity::class.java)
                .putExtra(Constants.EXTRA_WORD_ID, word.id)
        )
    }

    override fun onDestroy() {
        wordOfDayPulseAnimator?.cancel()
        wordOfDayPulseAnimator = null
        super.onDestroy()
    }
}
