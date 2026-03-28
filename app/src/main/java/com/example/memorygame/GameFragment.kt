package com.example.memorygame

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memorygame.databinding.FragmentGameBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class GameFragment : Fragment() {

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!
    private val viewModel: GameViewModel by viewModels()

    private lateinit var cardAdapter: CardAdapter
    private lateinit var themeAdapter: ThemeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cardAdapter = CardAdapter { card -> viewModel.onCardFlipped(card) }
        binding.rvCards.apply {
            layoutManager = GridLayoutManager(requireContext(), 4)
            adapter = cardAdapter
            itemAnimator = null
        }

        themeAdapter = ThemeAdapter { theme -> viewModel.setTheme(theme) }
        binding.rvThemes.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = themeAdapter
        }

        viewModel.cards.observe(viewLifecycleOwner) { cards ->
            cardAdapter.submitList(cards.toList())
        }

        viewModel.currentTheme.observe(viewLifecycleOwner) { theme ->
            themeAdapter.setSelected(theme)
        }

        viewModel.moves.observe(viewLifecycleOwner) { moves ->
            binding.tvMoves.text = "Moves: $moves"
        }

        viewModel.matches.observe(viewLifecycleOwner) { matches ->
            binding.tvMatches.text = "Pairs: $matches/8"
        }

        viewModel.timer.observe(viewLifecycleOwner) { seconds ->
            val m = seconds / 60
            val s = seconds % 60
            binding.tvTimer.text = "%02d:%02d".format(m, s)
        }

        viewModel.isGameWon.observe(viewLifecycleOwner) { won ->
            if (won) showWinDialog()
        }

        binding.btnNewGame.setOnClickListener {
            viewModel.newGame()
        }
    }

    private fun showWinDialog() {
        val time = binding.tvTimer.text
        val moves = viewModel.moves.value ?: 0
        val theme = viewModel.currentTheme.value?.displayName ?: ""
        MaterialAlertDialogBuilder(requireContext(), R.style.WinDialogTheme)
            .setTitle("🎉 You Won!")
            .setMessage("Theme: $theme\nTime: $time\nMoves: $moves\n\nGreat memory!")
            .setPositiveButton("Play Again") { _, _ -> viewModel.newGame() }
            .setNegativeButton("Change Theme") { _, _ -> }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
