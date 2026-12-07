package com.challengeme.app.feature.challenges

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
import com.challengeme.app.databinding.FragmentChallengeDetailBinding
import com.challengeme.app.domain.model.ChallengeStatus
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChallengeDetailFragment : Fragment() {

    private var _binding: FragmentChallengeDetailBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: ChallengeDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentChallengeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonAccept.setOnClickListener { viewModel.accept() }
        binding.buttonStart.setOnClickListener { viewModel.start() }
        binding.buttonComplete.setOnClickListener { viewModel.openCompletion() }
        binding.buttonReplace.setOnClickListener { viewModel.skipOrReplace() }
        binding.buttonSave.setOnClickListener { viewModel.saveChallenge() }
        binding.buttonAbandon.setOnClickListener { viewModel.abandon() }

        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: ChallengeDetailUiState) {
        binding.progress.isVisible = state.isLoading || state.isBusy
        val challenge = state.challenge
        val assignment = state.assignment
        if (challenge == null || assignment == null) return

        binding.title.text = challenge.title
        binding.meta.text = getString(
            R.string.challenge_meta_format,
            challenge.difficulty.name.lowercase(),
            challenge.estimatedMinutes,
            challenge.xpReward,
        )
        binding.status.text = getString(
            R.string.challenge_status_format,
            assignment.status.name.lowercase().replace('_', ' '),
        )
        binding.description.text = challenge.description
        binding.instructions.text = challenge.instructions
        binding.safety.text = challenge.safetyInfo

        binding.buttonAccept.isVisible = assignment.status == ChallengeStatus.ASSIGNED
        binding.buttonStart.isVisible = assignment.status == ChallengeStatus.ACCEPTED
        binding.buttonComplete.isVisible = assignment.status == ChallengeStatus.ACCEPTED ||
            assignment.status == ChallengeStatus.IN_PROGRESS
        binding.buttonReplace.isVisible = assignment.isPrimaryDaily &&
            assignment.status in setOf(
                ChallengeStatus.ASSIGNED,
                ChallengeStatus.ACCEPTED,
            ) && state.replacementsRemaining > 0
        binding.buttonAbandon.isVisible = assignment.status in setOf(
            ChallengeStatus.ACCEPTED,
            ChallengeStatus.IN_PROGRESS,
        )
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
