package com.challengeme.app.feature.progress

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
import com.challengeme.app.databinding.FragmentStatsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: StatsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: StatsUiState) {
        binding.progress.isVisible = state.isLoading
        val stats = state.stats ?: return
        binding.levelText.text = getString(
            R.string.stats_level_format,
            stats.level.level,
            stats.level.title,
        )
        binding.xpText.text = getString(R.string.stats_xp_format, stats.totalXp)
        binding.completedText.text = getString(
            R.string.stats_completed_format,
            stats.completedChallenges,
        )
        binding.categoriesText.text = getString(
            R.string.stats_categories_format,
            stats.categoriesExplored,
        )
        binding.streakText.text = getString(
            R.string.stats_streak_format,
            stats.currentStreak,
            stats.longestStreak,
        )
        binding.achievementsText.text = getString(
            R.string.stats_achievements_format,
            stats.unlockedAchievements,
            stats.totalAchievements,
        )
        binding.xpProgress.max = stats.level.xpForNextLevel.coerceAtLeast(1)
        binding.xpProgress.progress = stats.level.xpIntoLevel.coerceAtMost(binding.xpProgress.max)
        binding.xpProgress.isVisible = stats.level.xpForNextLevel > 0
        binding.nextLevelText.text = if (stats.level.xpForNextLevel > 0) {
            getString(
                R.string.stats_next_level_format,
                stats.level.xpIntoLevel,
                stats.level.xpForNextLevel,
            )
        } else {
            getString(R.string.stats_max_level)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
