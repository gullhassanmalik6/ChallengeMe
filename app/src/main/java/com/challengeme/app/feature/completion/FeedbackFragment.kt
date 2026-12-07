package com.challengeme.app.feature.completion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentFeedbackBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FeedbackFragment : Fragment() {

    private var _binding: FragmentFeedbackBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: FeedbackViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentFeedbackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.enjoymentSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) viewModel.onEnjoymentChanged(value.toInt())
        }
        binding.difficultySlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) viewModel.onDifficultyChanged(value.toInt())
        }
        binding.inputReflection.doAfterTextChanged {
            viewModel.onReflectionChanged(it?.toString().orEmpty())
        }
        binding.buttonSubmit.setOnClickListener { viewModel.submit() }
        binding.buttonSkip.setOnClickListener { viewModel.skip() }

        collectLatestStarted(viewModel.uiState) { state ->
            binding.progress.isVisible = state.isBusy
            binding.enjoymentValue.text = state.enjoyment.toString()
            binding.difficultyValue.text = state.difficulty.toString()
            val xp = state.xpAwarded
            binding.xpEarnedText.isVisible = xp != null && xp > 0
            if (xp != null && xp > 0) {
                binding.xpEarnedText.text = getString(R.string.feedback_xp_earned_format, xp)
            }
        }
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
