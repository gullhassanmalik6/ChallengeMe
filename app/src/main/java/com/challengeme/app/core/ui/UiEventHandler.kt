package com.challengeme.app.core.ui

import android.content.Intent
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

fun Fragment.handleUiEvent(event: UiEvent) {
    val navController = findNavController()
    when (event) {
        is UiEvent.Navigate -> navController.navigateForUiEvent(event)
        is UiEvent.NavigateToChallengeDetail ->
            navController.navigateToChallengeDetail(event.assignmentId)
        is UiEvent.NavigateToCompletion ->
            navController.navigateToCompletion(event.assignmentId)
        is UiEvent.NavigateToFeedback ->
            navController.navigateToFeedback(event.assignmentId)
        is UiEvent.Message ->
            Toast.makeText(requireContext(), event.messageResId, Toast.LENGTH_LONG).show()
        is UiEvent.MessageText ->
            Toast.makeText(requireContext(), event.message, Toast.LENGTH_LONG).show()
        is UiEvent.ShareText -> {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, event.fileName)
                putExtra(Intent.EXTRA_TEXT, event.content)
            }
            startActivity(Intent.createChooser(share, event.fileName))
        }
        UiEvent.NavigateUp -> navController.navigateUp()
    }
}
