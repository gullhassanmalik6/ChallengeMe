package com.challengeme.app.feature.authentication

import com.challengeme.app.R
import com.challengeme.app.core.common.AppError

fun AppError.toAuthMessageRes(): Int = when (this) {
    is AppError.Validation -> when (message) {
        "display_name_required" -> R.string.error_display_name_required
        "credentials_required" -> R.string.error_credentials_required
        "invalid_email" -> R.string.error_invalid_email
        "password_too_short" -> R.string.error_password_too_short
        "account_exists" -> R.string.error_account_exists
        "single_local_account" -> R.string.error_single_local_account
        "account_not_found" -> R.string.error_account_not_found
        "invalid_credentials" -> R.string.error_invalid_credentials
        "google_not_configured" -> R.string.error_google_not_configured
        "passwords_do_not_match" -> R.string.error_passwords_do_not_match
        else -> R.string.error_generic
    }
    AppError.Network -> R.string.error_network
    else -> R.string.error_generic
}
