package com.challengeme.app.feature.completion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentCompletionBinding
import com.challengeme.app.domain.model.CompletionMethod
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CompletionFragment : Fragment() {

    private var _binding: FragmentCompletionBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: CompletionViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentCompletionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.inputNote.doAfterTextChanged { viewModel.onNoteChanged(it?.toString().orEmpty()) }
        binding.buttonStartTimer.setOnClickListener { viewModel.startTimer() }
        binding.buttonSubmit.setOnClickListener { viewModel.submitCompletion() }

        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: CompletionUiState) {
        binding.progress.isVisible = state.isLoading || state.isBusy
        val challenge = state.challenge ?: return
        binding.title.text = challenge.title
        binding.methodHint.text = when (challenge.completionMethod) {
            CompletionMethod.SELF_CONFIRMATION -> getString(R.string.completion_self_confirm_hint)
            CompletionMethod.TEXT -> getString(R.string.completion_text_hint)
            CompletionMethod.TIMER -> getString(R.string.completion_timer_hint)
            CompletionMethod.CHECKLIST -> getString(R.string.completion_checklist_hint)
            CompletionMethod.PHOTO -> getString(R.string.completion_photo_hint)
        }

        binding.noteLayout.isVisible = challenge.completionMethod in setOf(
            CompletionMethod.TEXT,
            CompletionMethod.PHOTO,
            CompletionMethod.SELF_CONFIRMATION,
        )
        binding.timerGroup.isVisible = challenge.completionMethod == CompletionMethod.TIMER
        binding.checklistGroup.isVisible = challenge.completionMethod == CompletionMethod.CHECKLIST
        binding.timerText.text = formatTime(state.remainingSeconds)
        binding.buttonStartTimer.isEnabled = !state.timerRunning && state.remainingSeconds > 0

        if (challenge.completionMethod == CompletionMethod.CHECKLIST &&
            binding.checklistContainer.childCount == 0
        ) {
            challenge.checklistSteps.forEachIndexed { index, step ->
                val checkBox = CheckBox(requireContext()).apply {
                    text = step
                    minHeight = resources.getDimensionPixelSize(R.dimen.touch_target_min)
                    setOnCheckedChangeListener { _, isChecked ->
                        viewModel.onStepToggled(index, isChecked)
                    }
                }
                binding.checklistContainer.addView(checkBox)
            }
        }
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return getString(R.string.timer_format, minutes, seconds)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
