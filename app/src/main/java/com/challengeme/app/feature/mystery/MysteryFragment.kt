package com.challengeme.app.feature.mystery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentMysteryBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MysteryFragment : Fragment() {

    private var _binding: FragmentMysteryBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: MysteryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentMysteryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.timeGroup.setOnCheckedChangeListener { _, checkedId ->
            val minutes = when (checkedId) {
                R.id.time_5 -> 5
                R.id.time_30 -> 30
                else -> 15
            }
            viewModel.onMinutesSelected(minutes)
        }
        binding.buttonReveal.setOnClickListener { viewModel.reveal() }

        collectLatestStarted(viewModel.uiState) { state ->
            binding.progress.isVisible = state.isBusy
            binding.buttonReveal.isEnabled = !state.isBusy
        }
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
