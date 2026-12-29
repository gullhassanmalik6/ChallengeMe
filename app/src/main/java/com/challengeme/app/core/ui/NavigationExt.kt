package com.challengeme.app.core.ui

import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.challengeme.app.R

private fun NavOptions.Builder.withChallengeMeTransitions(): NavOptions.Builder =
    setEnterAnim(R.anim.fade_slide_in)
        .setExitAnim(R.anim.fade_out)
        .setPopEnterAnim(R.anim.fade_slide_in)
        .setPopExitAnim(R.anim.fade_out)

fun NavController.navigateForUiEvent(event: UiEvent.Navigate) {
    val builder = NavOptions.Builder().withChallengeMeTransitions()
    if (event.clearBackStack) {
        builder.setPopUpTo(R.id.nav_graph, inclusive = true)
    }
    navigate(event.destinationId, null, builder.build())
}

fun NavController.navigateToChallengeDetail(assignmentId: String) {
    navigate(
        R.id.challengeDetailFragment,
        Bundle().apply { putString(ARG_ASSIGNMENT_ID, assignmentId) },
        NavOptions.Builder().withChallengeMeTransitions().build(),
    )
}

fun NavController.navigateToCompletion(assignmentId: String) {
    navigate(
        R.id.completionFragment,
        Bundle().apply { putString(ARG_ASSIGNMENT_ID, assignmentId) },
        NavOptions.Builder().withChallengeMeTransitions().build(),
    )
}

fun NavController.navigateToFeedback(assignmentId: String) {
    navigate(
        R.id.feedbackFragment,
        Bundle().apply { putString(ARG_ASSIGNMENT_ID, assignmentId) },
        NavOptions.Builder().withChallengeMeTransitions().build(),
    )
}

const val ARG_ASSIGNMENT_ID = "assignmentId"
