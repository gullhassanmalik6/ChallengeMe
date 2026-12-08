package com.challengeme.app.core.ui

sealed class UiEvent {
    data class Message(val messageResId: Int) : UiEvent()
    data class MessageText(val message: String) : UiEvent()
    data class ShareText(val fileName: String, val content: String) : UiEvent()
    data class Navigate(val destinationId: Int, val clearBackStack: Boolean = false) : UiEvent()
    data class NavigateToChallengeDetail(val assignmentId: String) : UiEvent()
    data class NavigateToCompletion(val assignmentId: String) : UiEvent()
    data class NavigateToFeedback(val assignmentId: String) : UiEvent()
    data object NavigateUp : UiEvent()
}
