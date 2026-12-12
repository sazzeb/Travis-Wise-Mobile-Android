package com.sazzeb.tavelwisemobile.account

import com.sazzeb.tavelwisemobile.R
import org.json.JSONObject

internal fun AccountForm.passwordSignIn() {
    intro(R.string.account_section_account, R.string.account_password_sign_in_title,
        context.getString(R.string.account_password_sign_in_description))
    val email = emailField()
    val password = passwordField(context.getString(R.string.account_password_label))
    space()
    primary(R.string.account_sign_in) {
        if (!acceptEmail(email)) return@primary
        if (password.text.isEmpty()) password.error = "Enter your password"
        else if (password.text.toString().let { it.codePointCount(0, it.length) } > 256) password.error = "Use at most 256 characters"
        else submit("password/login", JSONObject().put("email", session.email)
            .put("password", password.text.toString()), ::signedIn)
    }
    link(R.string.account_use_email_instead) { navigate(AccountPage.EMAIL) }
}
