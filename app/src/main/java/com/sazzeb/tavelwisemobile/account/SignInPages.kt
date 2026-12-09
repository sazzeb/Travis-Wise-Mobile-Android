package com.sazzeb.tavelwisemobile.account

import android.text.InputType
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R

internal fun AccountForm.signInOptions() {
    intro(R.string.account_section_welcome, R.string.account_sign_in_options_title,
        context.getString(R.string.account_sign_in_options_description))
    action(R.string.account_continue_with_apple, R.color.ink, R.color.surface) { navigate(AccountPage.APPLE) }
    secondary(R.string.account_continue_with_a_passkey) { navigate(AccountPage.PASSKEY) }
    primary(R.string.account_continue_with_email) { navigate(AccountPage.EMAIL) }
    link(R.string.account_sign_in_with_a_password) { navigate(AccountPage.PASSWORD) }
    space()
    secondary(R.string.account_create_an_account) { navigate(AccountPage.CREATE) }
    link(R.string.account_need_help_signing_in) { navigate(AccountPage.HELP) }
}

internal fun AccountForm.passkey() {
    intro(R.string.account_section_account, R.string.account_passkey_title,
        context.getString(R.string.account_passkey_description))
    notice(context.getString(R.string.account_passkey_notice))
    space()
    primary(R.string.account_confirm_sample_passkey, finishSignIn)
    link(R.string.account_use_email_instead) { navigate(AccountPage.EMAIL) }
}

internal fun AccountForm.appleSignIn() {
    intro(R.string.account_section_account, R.string.account_apple_sign_in_title,
        context.getString(R.string.account_apple_sign_in_description))
    fun choose(email: String) {
        session.email = email
        navigate(AccountPage.FOUND)
    }
    secondary(R.string.account_share_my_email) { choose(AccountSession.SAMPLE_EMAIL) }
    secondary(R.string.account_hide_my_email) { choose("relay@example.com") }
    space()
    link(R.string.account_cancel, back)
}

internal fun AccountForm.help() {
    intro(R.string.account_section_account, R.string.account_help_title,
        context.getString(R.string.account_help_description))
    secondary(R.string.account_get_a_new_email_code) { navigate(AccountPage.EMAIL) }
    secondary(R.string.account_use_a_passkey) { navigate(AccountPage.PASSKEY) }
    secondary(R.string.account_reset_my_password) { navigate(AccountPage.FORGOT) }
}

internal fun AccountForm.accountFound() {
    intro(R.string.account_section_account, R.string.account_account_found_title,
        context.getString(R.string.account_account_found_description))
    notice(context.getString(R.string.account_found_notice, session.traveler, session.email))
    space()
    primary(R.string.account_yes_continue, finishSignIn)
    link(R.string.account_use_another_email) { navigate(AccountPage.EMAIL) }
}

internal fun AccountForm.createAccount() {
    intro(R.string.account_section_account, R.string.account_create_account_title,
        context.getString(R.string.account_create_account_description))
    val name = field(context.getString(R.string.account_name_label), context.getString(R.string.account_name_hint), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
    name.setText(session.nameDraft.orEmpty())
    name.doAfterTextChanged { session.nameDraft = it.toString() }
    emailField(R.string.account_registration_email_hint)
    passwordField(context.getString(R.string.account_password_label),
        context.getString(R.string.account_create_password_hint))
    passwordField(context.getString(R.string.account_confirm_password_label),
        context.getString(R.string.account_confirm_password_hint))
    space()
    primary(R.string.account_create_travel_wise_account, finishSignIn)
    link(R.string.account_back_to_sign_in) { navigate(AccountPage.OPTIONS) }
}
