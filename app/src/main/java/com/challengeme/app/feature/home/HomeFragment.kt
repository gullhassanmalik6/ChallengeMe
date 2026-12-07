package com.challengeme.app.feature.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentHomeBinding
import com.challengeme.app.domain.model.ChallengeStatus
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonOpenDaily.setOnClickListener { viewModel.openDailyDetails() }
        binding.buttonDiscovery.setOnClickListener { viewModel.openDiscovery() }
        binding.buttonMystery.setOnClickListener { viewModel.openMystery() }
        binding.buttonStats.setOnClickListener { viewModel.openStats() }
        binding.buttonAchievements.setOnClickListener { viewModel.openAchievements() }
        binding.buttonRefresh.setOnClickListener { viewModel.refreshDaily() }
        binding.buttonLogout.setOnClickListener { viewModel.onLogoutClicked() }
        binding.buttonDeleteAccount.setOnClickListener { confirmDeleteAccount() }

        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: HomeUiState) {
        val name = state.welcomeName.ifBlank { getString(R.string.home_guest_label) }
        binding.homeWelcome.text = getString(R.string.home_welcome_format, name)
        binding.homeSessionType.setText(state.sessionLabelRes)
        binding.progress.isVisible = state.isLoading || state.isBusy
        binding.errorText.isVisible = state.errorMessageRes != null
        state.errorMessageRes?.let { binding.errorText.setText(it) }

        val progress = state.progress
        if (progress != null) {
            binding.progressLevelText.text = getString(
                R.string.home_level_format,
                progress.level.level,
                progress.level.title,
            )
            binding.progressXpText.text = getString(
                R.string.home_xp_streak_format,
                progress.totalXp,
                progress.streak.current,
            )
            binding.homeXpProgress.max = progress.level.xpForNextLevel.coerceAtLeast(1)
            binding.homeXpProgress.progress =
                progress.level.xpIntoLevel.coerceAtMost(binding.homeXpProgress.max)
            binding.homeXpProgress.isVisible = progress.level.xpForNextLevel > 0
        }

        val daily = state.daily
        binding.dailyCard.isVisible = daily != null
        binding.emptyDaily.isVisible = !state.isLoading && daily == null && state.errorMessageRes == null
        if (daily != null) {
            binding.dailyTitle.text = daily.challenge.title
            binding.dailyMeta.text = getString(
                R.string.daily_meta_format,
                daily.category?.name ?: getString(R.string.label_category_unknown),
                daily.challenge.estimatedMinutes,
                daily.challenge.xpReward,
                daily.assignment.status.name.lowercase().replace('_', ' '),
            )
            binding.dailyDescription.text = daily.challenge.description
            binding.replacementsText.text = getString(
                R.string.replacements_remaining_format,
                daily.replacementsRemaining,
            )
            binding.buttonOpenDaily.isEnabled = daily.assignment.status != ChallengeStatus.SKIPPED
        }
    }

    private fun confirmDeleteAccount() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_account_title)
            .setMessage(R.string.delete_account_message)
            .setPositiveButton(R.string.action_delete) { _, _ -> viewModel.onDeleteAccountClicked() }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
