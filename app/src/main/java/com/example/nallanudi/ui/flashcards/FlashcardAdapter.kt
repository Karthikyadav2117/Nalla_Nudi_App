package com.example.nallanudi.ui.flashcards

import android.animation.AnimatorInflater
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.nallanudi.R
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.databinding.ItemFlashcardBinding

class FlashcardAdapter : RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder>() {

    private val words = mutableListOf<WordEntity>()
    private val flippedIds = mutableSetOf<Int>()

    fun submitList(newWords: List<WordEntity>) {
        words.clear()
        words.addAll(newWords)
        flippedIds.removeAll { id -> words.none { it.id == id } }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlashcardViewHolder {
        val binding = ItemFlashcardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FlashcardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FlashcardViewHolder, position: Int) {
        holder.bind(words[position])
    }

    override fun getItemCount(): Int = words.size

    inner class FlashcardViewHolder(
        private val binding: ItemFlashcardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            val scale = binding.root.context.resources.displayMetrics.density
            binding.frontCard.cameraDistance = 8000 * scale
            binding.backCard.cameraDistance = 8000 * scale
        }

        fun bind(item: WordEntity) {
            binding.tvFrontWord.text = item.englishWord
            binding.tvBackMeaning.text = item.kannadaWord
            binding.tvBackExplanation.text = item.explanation
            binding.tvBackSubject.text = item.subject

            val isFlipped = flippedIds.contains(item.id)
            binding.frontCard.visibility = if (isFlipped) View.GONE else View.VISIBLE
            binding.backCard.visibility = if (isFlipped) View.VISIBLE else View.GONE

            binding.cardTapArea.setOnClickListener {
                val nowFlipped = flippedIds.contains(item.id)
                if (nowFlipped) {
                    flipBack()
                    flippedIds.remove(item.id)
                } else {
                    flipFront()
                    flippedIds.add(item.id)
                }
            }
        }

        private fun flipFront() {
            val outAnimator = AnimatorInflater.loadAnimator(
                binding.root.context,
                R.animator.card_flip_out
            )
            val inAnimator = AnimatorInflater.loadAnimator(
                binding.root.context,
                R.animator.card_flip_in
            )

            outAnimator.setTarget(binding.frontCard)
            inAnimator.setTarget(binding.backCard)
            outAnimator.start()
            inAnimator.start()

            binding.frontCard.visibility = View.GONE
            binding.backCard.visibility = View.VISIBLE
        }

        private fun flipBack() {
            val outAnimator = AnimatorInflater.loadAnimator(
                binding.root.context,
                R.animator.card_flip_out
            )
            val inAnimator = AnimatorInflater.loadAnimator(
                binding.root.context,
                R.animator.card_flip_in
            )

            outAnimator.setTarget(binding.backCard)
            inAnimator.setTarget(binding.frontCard)
            outAnimator.start()
            inAnimator.start()

            binding.backCard.visibility = View.GONE
            binding.frontCard.visibility = View.VISIBLE
        }
    }
}
