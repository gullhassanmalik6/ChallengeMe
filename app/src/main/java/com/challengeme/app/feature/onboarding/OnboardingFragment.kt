package com.challengeme.app.feature.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.challengeme.app.R
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.navigateForUiEvent
import com.challengeme.app.databinding.FragmentOnboardingBinding
import com.challengeme.app.domain.model.ActivityType
import com.challengeme.app.domain.model.AgeGroup
import com.challengeme.app.domain.model.DifficultyPreference
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: OnboardingViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onNotificationsChanged(granted)
        if (!granted) {
            binding.switchNotifications.isChecked = false
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupInterestChips()
        setupActivityChips()
        setupObjectiveChips()

        binding.inputDisplayName.doAfterTextChanged {
            viewModel.onDisplayNameChanged(it?.toString().orEmpty())
        }
        binding.ageGroupGroup.setOnCheckedChangeListener { _, checkedId ->
            viewModel.onAgeGroupSelected(ageGroupFromId(checkedId))
        }
        binding.difficultyGroup.setOnCheckedChangeListener { _, checkedId ->
            viewModel.onDifficultySelected(difficultyFromId(checkedId))
        }
        binding.dailyTimeGroup.setOnCheckedChangeListener { _, checkedId ->
            viewModel.onDailyMinutesSelected(minutesFromId(checkedId))
        }
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ensureNotificationPermission()
            } else {
                viewModel.onNotificationsChanged(false)
            }
        }
        binding.buttonSkip.setOnClickListener { viewModel.onSkipClicked() }
        binding.buttonContinue.setOnClickListener { viewModel.onContinueClicked() }

        collectLatestStarted(viewModel.uiState, ::renderState)
        collectLatestStarted(viewModel.events, ::handleEvent)
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            viewModel.onNotificationsChanged(true)
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.onNotificationsChanged(true)
        } else {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun setupInterestChips() {
        val interests = listOf(
            "personal_growth" to R.string.interest_personal_growth,
            "fitness" to R.string.interest_fitness,
            "creativity" to R.string.interest_creativity,
            "knowledge" to R.string.interest_knowledge,
            "social" to R.string.interest_social,
            "kindness" to R.string.interest_kindness,
            "mindfulness" to R.string.interest_mindfulness,
            "adventure" to R.string.interest_adventure,
        )
        interests.forEach { (id, labelRes) ->
            val chip = Chip(requireContext()).apply {
                text = getString(labelRes)
                isCheckable = true
                tag = id
                setOnCheckedChangeListener { _, isChecked ->
                    viewModel.onInterestToggled(id, isChecked)
                }
            }
            binding.interestChipGroup.addView(chip)
        }
    }

    private fun setupActivityChips() {
        ActivityType.entries.forEach { type ->
            val labelRes = when (type) {
                ActivityType.INDOOR -> R.string.activity_indoor
                ActivityType.OUTDOOR -> R.string.activity_outdoor
                ActivityType.INDIVIDUAL -> R.string.activity_individual
                ActivityType.SOCIAL -> R.string.activity_social
            }
            val chip = Chip(requireContext()).apply {
                text = getString(labelRes)
                isCheckable = true
                tag = type.name
                setOnCheckedChangeListener { _, isChecked ->
                    viewModel.onActivityTypeToggled(type, isChecked)
                }
            }
            binding.activityChipGroup.addView(chip)
        }
    }

    private fun setupObjectiveChips() {
        val objectives = listOf(
            "break_routine" to R.string.objective_break_routine,
            "grow_confidence" to R.string.objective_grow_confidence,
            "stay_active" to R.string.objective_stay_active,
            "learn_more" to R.string.objective_learn_more,
            "connect_people" to R.string.objective_connect_people,
        )
        objectives.forEach { (id, labelRes) ->
            val chip = Chip(requireContext()).apply {
                text = getString(labelRes)
                isCheckable = true
                tag = id
                setOnCheckedChangeListener { _, isChecked ->
                    viewModel.onObjectiveToggled(id, isChecked)
                }
            }
            binding.objectiveChipGroup.addView(chip)
        }
    }

    private fun renderState(state: OnboardingUiState) {
        if (binding.inputDisplayName.text?.toString() != state.displayName) {
            binding.inputDisplayName.setText(state.displayName)
            binding.inputDisplayName.setSelection(state.displayName.length)
        }
        binding.switchNotifications.isChecked = state.notificationsEnabled
        binding.progress.isVisible = state.isSaving
        binding.buttonContinue.isEnabled = !state.isSaving
        binding.buttonSkip.isEnabled = !state.isSaving

        syncChipGroup(binding.interestChipGroup, state.interests)
        syncChipGroup(
            binding.activityChipGroup,
            state.activityTypes.map { it.name }.toSet(),
        )
        syncChipGroup(binding.objectiveChipGroup, state.personalObjectives)

        checkRadio(binding.ageGroupGroup, radioIdForAge(state.ageGroup))
        checkRadio(binding.difficultyGroup, radioIdForDifficulty(state.preferredDifficulty))
        checkRadio(binding.dailyTimeGroup, radioIdForMinutes(state.availableDailyMinutes))
    }

    private fun syncChipGroup(group: com.google.android.material.chip.ChipGroup, selected: Set<String>) {
        for (i in 0 until group.childCount) {
            val chip = group.getChildAt(i) as? Chip ?: continue
            val id = chip.tag as? String ?: continue
            val shouldCheck = selected.contains(id)
            if (chip.isChecked != shouldCheck) {
                chip.isChecked = shouldCheck
            }
        }
    }

    private fun checkRadio(group: android.widget.RadioGroup, radioId: Int?) {
        if (radioId == null) {
            group.clearCheck()
            return
        }
        if (group.checkedRadioButtonId != radioId) {
            group.check(radioId)
        }
    }

    private fun handleEvent(event: UiEvent) {
        when (event) {
            is UiEvent.Navigate -> findNavController().navigateForUiEvent(event)
            else -> Unit
        }
    }

    private fun ageGroupFromId(id: Int): AgeGroup? = when (id) {
        R.id.age_13_17 -> AgeGroup.AGE_13_17
        R.id.age_18_24 -> AgeGroup.AGE_18_24
        R.id.age_25_34 -> AgeGroup.AGE_25_34
        R.id.age_35_44 -> AgeGroup.AGE_35_44
        R.id.age_45_plus -> AgeGroup.AGE_45_PLUS
        else -> null
    }

    private fun difficultyFromId(id: Int): DifficultyPreference = when (id) {
        R.id.difficulty_medium -> DifficultyPreference.MEDIUM
        R.id.difficulty_hard -> DifficultyPreference.HARD
        else -> DifficultyPreference.EASY
    }

    private fun minutesFromId(id: Int): Int = when (id) {
        R.id.time_5 -> 5
        R.id.time_30 -> 30
        R.id.time_60 -> 60
        else -> 15
    }

    private fun radioIdForAge(ageGroup: AgeGroup?): Int? = when (ageGroup) {
        AgeGroup.AGE_13_17 -> R.id.age_13_17
        AgeGroup.AGE_18_24 -> R.id.age_18_24
        AgeGroup.AGE_25_34 -> R.id.age_25_34
        AgeGroup.AGE_35_44 -> R.id.age_35_44
        AgeGroup.AGE_45_PLUS -> R.id.age_45_plus
        null -> null
    }

    private fun radioIdForDifficulty(difficulty: DifficultyPreference): Int = when (difficulty) {
        DifficultyPreference.EASY -> R.id.difficulty_easy
        DifficultyPreference.MEDIUM -> R.id.difficulty_medium
        DifficultyPreference.HARD -> R.id.difficulty_hard
    }

    private fun radioIdForMinutes(minutes: Int): Int = when (minutes) {
        5 -> R.id.time_5
        30 -> R.id.time_30
        60 -> R.id.time_60
        else -> R.id.time_15
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
