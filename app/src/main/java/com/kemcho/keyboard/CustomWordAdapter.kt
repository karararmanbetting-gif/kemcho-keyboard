package com.kemcho.keyboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kemcho.keyboard.databinding.ItemCustomWordBinding

data class CustomWordEntry(
    val gujarati: String,
    val roman: String
)

class CustomWordAdapter(
    private val onEdit: (CustomWordEntry) -> Unit,
    private val onDelete: (CustomWordEntry) -> Unit
) : RecyclerView.Adapter<CustomWordAdapter.WordViewHolder>() {

    private val items = mutableListOf<CustomWordEntry>()

    fun submitList(newItems: List<CustomWordEntry>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val binding = ItemCustomWordBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class WordViewHolder(
        private val binding: ItemCustomWordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: CustomWordEntry) {
            binding.tvGujaratiWord.text = entry.gujarati
            binding.tvRomanWord.text = entry.roman
            binding.btnEdit.setOnClickListener { onEdit(entry) }
            binding.btnDelete.setOnClickListener { onDelete(entry) }
        }
    }
}
