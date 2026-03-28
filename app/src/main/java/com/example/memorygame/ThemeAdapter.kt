package com.example.memorygame

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memorygame.databinding.ItemThemeBinding

class ThemeAdapter(
    private val onThemeSelected: (CardTheme) -> Unit
) : RecyclerView.Adapter<ThemeAdapter.ThemeViewHolder>() {

    private val themes = CardTheme.values().toList()
    private var selectedTheme: CardTheme = CardTheme.ANIMALS

    fun setSelected(theme: CardTheme) {
        val old = themes.indexOf(selectedTheme)
        val new = themes.indexOf(theme)
        selectedTheme = theme
        notifyItemChanged(old)
        notifyItemChanged(new)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThemeViewHolder {
        val binding = ItemThemeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ThemeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ThemeViewHolder, position: Int) {
        holder.bind(themes[position], themes[position] == selectedTheme)
    }

    override fun getItemCount() = themes.size

    inner class ThemeViewHolder(private val binding: ItemThemeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(theme: CardTheme, isSelected: Boolean) {
            binding.tvThemeIcon.text = theme.icon
            binding.tvThemeName.text = theme.displayName
            binding.root.isSelected = isSelected
            binding.root.setOnClickListener {
                onThemeSelected(theme)
            }
        }
    }
}
