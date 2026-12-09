package com.sazzeb.tavelwisemobile.account

import com.sazzeb.tavelwisemobile.R
import androidx.core.view.isVisible

internal fun AccountForm.passwordSignIn() {
    intro(R.string.account_section_account, R.string.account_password_sign_in_title,
        context.getString(R.string.account_password_sign_in_description))
    val email = emailField()
    val password = passwordField(context.getString(R.string.account_password_label))
    if (session.samplePassword == AccountSession.SAMPLE_PASSWORD) password.hint = context.getString(R.string.account_password_hint)
    val error = notice(context.getString(R.string.account_incorrect_password_notice))
    space()
    link(R.string.account_reset_password) { navigate(AccountPage.FORGOT) }
    lateinit var updateFeedback: () -> Unit
    fun reject() {
        session.incorrectPassword = true
        password.text.clear()
        updateFeedback()
    }
    primary(R.string.account_sign_in) {
        if (acceptEmail(email)) {
            if (password.text.toString() == session.samplePassword) {
                session.incorrectPassword = false
                finishSignIn()
            } else reject()
        }
    }
    val alternate = link(R.string.account_try_an_incorrect_password) {
        if (session.incorrectPassword) navigate(AccountPage.EMAIL) else reject()
    }
    updateFeedback = {
        error.isVisible = session.incorrectPassword
        alternate.setText(if (session.incorrectPassword) R.string.account_use_email_code else R.string.account_try_an_incorrect_password)
    }
    updateFeedback()
}

internal fun AccountForm.forgotPassword() {
    intro(R.string.account_section_account, R.string.account_forgot_password_title,
        context.getString(R.string.account_forgot_password_description))
    val email = emailField()
    space()
    primary(R.string.account_send_sample_reset_link) { if (acceptEmail(email)) navigate(AccountPage.SENT) }
}

internal fun AccountForm.resetSent() {
    intro(R.string.account_section_verification, R.string.account_reset_sent_title,
        context.getString(R.string.account_reset_sent_description))
    notice(context.getString(R.string.account_reset_sent_notice, session.email))
    space()
    primary(R.string.account_open_sample_reset_link) { navigate(AccountPage.NEW_PASSWORD) }
    link(R.string.account_use_another_address) { navigate(AccountPage.FORGOT) }
}

internal fun AccountForm.newPassword() {
    intro(R.string.account_section_account, R.string.account_new_password_title,
        context.getString(R.string.account_new_password_description))
    val password = passwordField(context.getString(R.string.account_new_password_label))
    val confirm = passwordField(context.getString(R.string.account_confirm_password_label))
    space()
    primary(R.string.account_save_sample_password) {
        if (acceptPassword(password, confirm)) navigate(AccountPage.UPDATED)
    }
}

internal fun AccountForm.passwordUpdated() {
    intro(R.string.account_section_account, R.string.account_password_updated_title,
        context.getString(R.string.account_password_updated_description))
    space()
    primary(R.string.account_back_to_sign_in) {
        session.incorrectPassword = false
        navigate(AccountPage.PASSWORD)
    }
}
