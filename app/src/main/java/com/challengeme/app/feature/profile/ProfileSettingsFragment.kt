package com.challengeme.app.feature.profile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentProfileSettingsBinding
import com.challengeme.app.domain.model.DifficultyPreference
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileSettingsFragment : Fragment() {

    private var _binding: FragmentProfileSettingsBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: ProfileSettingsViewModel by viewModels()
    private var spinnersBound = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onNotificationsChanged(granted)
        if (!granted) {
            binding.notificationsSwitch.isChecked = false
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindSpinners()
        binding.inputDisplayName.doAfterTextChanged {
            viewModel.onDisplayNameChanged(it?.toString().orEmpty())
        }
        binding.notificationsSwitch.setOnCheckedChangeListener { _, checked ->
            if (checked) {
                ensureNotificationPermission()
            } else {
                viewModel.onNotificationsChanged(false)
            }
        }
        binding.buttonSaveSettings.setOnClickListener { viewModel.saveSettings() }
        binding.buttonSync.setOnClickListener { viewModel.requestSync() }
        binding.buttonExportData.setOnClickListener { viewModel.exportData() }
        binding.buttonLogout.setOnClickListener { viewModel.onLogoutClicked() }
        binding.buttonDeleteAccount.setOnClickListener { confirmDeleteAccount() }

        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun bindSpinners() {
        if (spinnersBound) return
        spinnersBound = true
        val difficulties = listOf(
            DifficultyPreference.EASY,
            DifficultyPreference.MEDIUM,
            DifficultyPreference.HARD,
        )
        val difficultyLabels = listOf(
            getString(R.string.difficulty_easy),
            getString(R.string.difficulty_medium),
            getString(R.string.difficulty_hard),
        )
        binding.difficultySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            difficultyLabels,
        )
        binding.difficultySpinner.setOnItemSelectedListener(
            SimpleSelectedListener { position ->
                viewModel.onDifficultySelected(difficulties[position])
            },
        )

        val minutes = listOf(5, 15, 30, 60)
        val minuteLabels = listOf(
            getString(R.string.daily_time_5),
            getString(R.string.daily_time_15),
            getString(R.string.daily_time_30),
            getString(R.string.daily_time_60),
        )
        binding.dailyTimeSpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            minuteLabels,
        )
        binding.dailyTimeSpinner.setOnItemSelectedListener(
            SimpleSelectedListener { position ->
                viewModel.onDailyMinutesSelected(minutes[position])
            },
        )
    }

    private fun render(state: ProfileSettingsUiState) {
        binding.progress.isVisible = state.isLoading || state.isBusy
        binding.profileSessionText.setText(state.sessionLabelRes)
        if (binding.inputDisplayName.text?.toString() != state.displayName) {
            binding.inputDisplayName.setText(state.displayName)
            binding.inputDisplayName.setSelection(state.displayName.length)
        }
        binding.notificationsSwitch.isChecked = state.notificationsEnabled
        binding.syncStatusText.text = getString(
            R.string.settings_sync_status_format,
            state.syncStatus.pendingProvisionalXpCount,
            state.syncStatus.detailMessage,
        )

        val difficultyIndex = when (state.difficulty) {
            DifficultyPreference.EASY -> 0
            DifficultyPreference.MEDIUM -> 1
            DifficultyPreference.HARD -> 2
        }
        if (binding.difficultySpinner.selectedItemPosition != difficultyIndex) {
            binding.difficultySpinner.setSelection(difficultyIndex)
        }
        val minutesIndex = when (state.availableDailyMinutes) {
            5 -> 0
            15 -> 1
            30 -> 2
            else -> 3
        }
        if (binding.dailyTimeSpinner.selectedItemPosition != minutesIndex) {
            binding.dailyTimeSpinner.setSelection(minutesIndex)
        }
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

    private fun confirmDeleteAccount() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_account_title)
            .setMessage(R.string.delete_account_message)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                viewModel.onDeleteAccountClicked()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        spinnersBound = false
        super.onDestroyView()
    }
}

private class SimpleSelectedListener(
    private val onSelected: (Int) -> Unit,
) : android.widget.AdapterView.OnItemSelectedListener {
    override fun onItemSelected(
        parent: android.widget.AdapterView<*>?,
        view: View?,
        position: Int,
        id: Long,
    ) {
        onSelected(position)
    }

    override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
}
