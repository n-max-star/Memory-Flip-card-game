package com.example.memorygame

import android.animation.Animator
import android.animation.AnimatorInflater
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.memorygame.databinding.ItemCardBinding

class CardAdapter(
    private val onCardClick: (Card) -> Unit
) : ListAdapter<Card, CardAdapter.CardViewHolder>(CardDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val binding = ItemCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CardViewHolder(private val binding: ItemCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(card: Card) {
            binding.tvEmoji.text = card.emoji
            
            // Reset rotations and visibility for recycled views
            binding.cardBack.rotationY = 0f
            binding.cardFront.rotationY = 0f
            binding.root.alpha = if (card.isMatched) 0.5f else 1.0f
            binding.root.isEnabled = !card.isMatched && !card.isFaceUp

            if (card.isFaceUp || card.isMatched) {
                binding.cardFront.visibility = View.VISIBLE
                binding.cardBack.visibility = View.GONE
            } else {
                binding.cardFront.visibility = View.GONE
                binding.cardBack.visibility = View.VISIBLE
            }

            binding.root.setOnClickListener {
                if (!card.isFaceUp && !card.isMatched) {
                    animateFlip(card)
                }
            }
        }

        private fun animateFlip(card: Card) {
            val context = binding.root.context
            val flipOut = AnimatorInflater.loadAnimator(context, R.animator.card_flip_out) as AnimatorSet
            val flipIn = AnimatorInflater.loadAnimator(context, R.animator.card_flip_in) as AnimatorSet

            flipOut.setTarget(binding.cardBack)
            flipIn.setTarget(binding.cardFront)

            flipOut.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    binding.cardBack.visibility = View.GONE
                    binding.cardFront.visibility = View.VISIBLE
                    flipIn.start()
                }
            })

            flipIn.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onCardClick(card)
                }
            })

            flipOut.start()
        }
    }

    class CardDiffCallback : DiffUtil.ItemCallback<Card>() {
        override fun areItemsTheSame(oldItem: Card, newItem: Card) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Card, newItem: Card) = oldItem == newItem
    }
}