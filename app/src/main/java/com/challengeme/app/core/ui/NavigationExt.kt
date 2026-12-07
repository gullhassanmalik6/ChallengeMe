package com.challengeme.app.core.ui

import androidx.core.os.bundleOf
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.challengeme.app.R

fun NavController.navigateForUiEvent(event: UiEvent.Navigate) {
    if (event.clearBackStack) {
        val options = NavOptions.Builder()
            .setPopUpTo(R.id.nav_graph, inclusive = true)
            .build()
        navigate(event.destinationId, null, options)
    } else {
        navigate(event.destinationId)
    }
}

fun NavController.navigateToChallengeDetail(assignmentId: String) {
    navigate(
        R.id.challengeDetailFragment,
        bundleOf(ARG_ASSIGNMENT_ID to assignmentId),
    )
}

fun NavController.navigateToCompletion(assignmentId: String) {
    navigate(
        R.id.completionFragment,
        bundleOf(ARG_ASSIGNMENT_ID to assignmentId),
    )
}

fun NavController.navigateToFeedback(assignmentId: String) {
    navigate(
        R.id.feedbackFragment,
        bundleOf(ARG_ASSIGNMENT_ID to assignmentId),
    )
}

const val ARG_ASSIGNMENT_ID = "assignmentId"
