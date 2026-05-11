package com.example.nallanudi.ui.saved

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.databinding.ItemSavedWordBinding

class SavedWordAdapter(
    private val onWordClicked: (WordEntity) -> Unit,
    private val onRemoveClicked: (WordEntity) -> Unit
) : ListAdapter<WordEntity, SavedWordAdapter.SavedWordViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedWordViewHolder {
        val binding = ItemSavedWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavedWordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavedWordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SavedWordViewHolder(
        private val binding: ItemSavedWordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WordEntity) {
            binding.tvEnglishWord.text = item.englishWord
            binding.tvKannadaWord.text = item.kannadaWord
            binding.tvSubject.text = item.subject

            binding.root.setOnClickListener { onWordClicked(item) }
            binding.btnRemove.setOnClickListener { onRemoveClicked(item) }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean =
            oldItem == newItem
    }
}
