package com.sazzeb.tavelwisemobile.account

import org.json.JSONObject
import com.sazzeb.tavelwisemobile.ui.components.*
import android.text.InputType
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R

internal fun AccountForm.signInOptions() {
    body.addView(context.label(context.getString(R.string.account_sign_in_options_description), 16, R.color.muted),
        context.row(16))
    body.flexibleSpace(32)
    action(R.string.account_continue_with_apple, android.R.color.black, android.R.color.white) {
        providerAvailability("Apple")
    }.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_apple, 0, 0, 0)
    secondary(R.string.account_continue_with_google) {
        providerAvailability("Google")
    }.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_google, 0, 0, 0)
    secondary(R.string.account_continue_with_a_passkey) { signInWithPasskey() }
    primary(R.string.account_continue_with_email) { navigate(AccountPage.EMAIL) }
    link(R.string.account_sign_in_with_a_password) { navigate(AccountPage.PASSWORD) }
    space()
    secondary(R.string.account_create_an_account) { navigate(AccountPage.CREATE) }
    link(R.string.account_need_help_signing_in) { navigate(AccountPage.HELP) }
}

private fun AccountForm.providerAvailability(provider: String) {
    androidx.appcompat.app.AlertDialog.Builder(context)
        .setTitle("Continue with $provider")
        .setMessage("$provider sign-in is unavailable in this build. You can continue with email.")
        .setPositiveButton(R.string.account_continue_with_email) { _, _ -> navigate(AccountPage.EMAIL) }
        .setNegativeButton(android.R.string.cancel, null).show()
}

internal fun AccountForm.signInHelp() {
    intro(R.string.account_section_account, R.string.account_help_title, "Choose how to access your account.")
    primary(R.string.account_continue_with_email) { navigate(AccountPage.EMAIL) }
    secondary(R.string.account_sign_in_with_a_password) { navigate(AccountPage.PASSWORD) }
}

internal fun AccountForm.createAccount() {
    intro(R.string.account_section_account, R.string.account_create_account_title,
        context.getString(R.string.account_create_account_description))
    val name = field(context.getString(R.string.account_name_label), context.getString(R.string.account_name_hint), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
    name.setText(session.nameDraft.orEmpty())
    name.doAfterTextChanged { session.nameDraft = it.toString() }
    val email = emailField(R.string.account_registration_email_hint)
    val password = passwordField(context.getString(R.string.account_password_label),
        context.getString(R.string.account_create_password_hint))
    val confirmation = passwordField(context.getString(R.string.account_confirm_password_label),
        context.getString(R.string.account_confirm_password_hint))
    space()
    primary(R.string.account_create_travel_wise_account) {
        val displayName = name.text.toString().trim()
        val value = password.text.toString()
        when {
            displayName.codePointCount(0, displayName.length) !in 1..100 || displayName.any(Char::isISOControl) -> name.error = "Enter a name of up to 100 characters"
            !acceptEmail(email) -> Unit
            value.codePointCount(0, value.length) !in 12..256 -> password.error = "Use 12 to 256 characters"
            value != confirmation.text.toString() -> confirmation.error = context.getString(R.string.account_password_match_error)
            else -> {
                val signup = JSONObject().put("email", session.email)
                    .put("display_name", displayName).put("password", value)
                submit("password/signup", signup) { reply ->
                    session.pendingSignup = signup
                    session.email = signup.getString("email")
                    session.challengeId = reply.optString("challenge_id").ifEmpty { null }
                    navigate(AccountPage.CODE)
                }
            }
        }
    }
    link(R.string.account_back_to_sign_in) { navigate(AccountPage.OPTIONS) }
}
