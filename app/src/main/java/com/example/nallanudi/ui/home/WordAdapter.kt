package com.example.nallanudi.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import android.view.animation.AnimationUtils
import com.example.nallanudi.R
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.databinding.ItemWordBinding

class WordAdapter(
    private val onWordClicked: (WordEntity) -> Unit,
    private val onSaveClicked: (WordEntity) -> Unit
) : ListAdapter<WordEntity, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    private var lastAnimatedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val binding = ItemWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class WordViewHolder(
        private val binding: ItemWordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WordEntity, position: Int) {
            binding.tvEnglishWord.text = item.englishWord
            binding.tvKannadaWord.text = item.kannadaWord
            binding.tvSubject.text = item.subject

            val iconRes = if (item.isSaved) {
                R.drawable.ic_bookmark_filled
            } else {
                R.drawable.ic_bookmark_outline
            }
            binding.ivSave.setImageResource(iconRes)

            binding.root.setOnClickListener { onWordClicked(item) }
            binding.ivSave.setOnClickListener { onSaveClicked(item) }

            if (position > lastAnimatedPosition) {
                val animation = AnimationUtils.loadAnimation(binding.root.context, R.anim.item_pop_in)
                binding.root.startAnimation(animation)
                lastAnimatedPosition = position
            }
        }
    }

    private class WordDiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem == newItem
        }
    }
}
