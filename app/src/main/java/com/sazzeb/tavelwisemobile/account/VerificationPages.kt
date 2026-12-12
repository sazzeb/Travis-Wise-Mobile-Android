package com.sazzeb.tavelwisemobile.account

import android.text.InputType
import com.sazzeb.tavelwisemobile.R
import org.json.JSONObject

internal fun AccountForm.emailSignIn() {
    intro(R.string.account_section_account, R.string.account_email_sign_in_title,
        context.getString(R.string.account_email_sign_in_description), centered = false)
    val email = emailField(R.string.account_email_sign_in_hint)
    space()
    primary(R.string.account_send_code) {
        if (acceptEmail(email)) submit("email/start", JSONObject().put("email", session.email)) {
            session.challengeId = it.optString("challenge_id").ifEmpty { null }
            navigate(AccountPage.CODE)
        }
    }
    link(R.string.account_use_a_password_instead) { navigate(AccountPage.PASSWORD) }
}

internal fun AccountForm.verification() {
    intro(R.string.account_section_verification, R.string.account_verification_title,
        context.getString(R.string.account_verification_description, session.email))
    val usesCode = session.challengeId != null
    val token = field(if (usesCode) "Verification code" else "Verification token",
        if (usesCode) "8-digit code from your email" else "Paste the token from your email",
        if (usesCode) InputType.TYPE_CLASS_NUMBER else
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)
    space()
    primary(R.string.account_verify_code) {
        val proof = token.text.toString().trim()
        val payload = session.challengeId?.let { JSONObject().put("challenge_id", it).put("code", proof) }
            ?: JSONObject().put("token", proof)
        if (proof.isEmpty()) token.error = "Enter the verification token"
        else if (session.challengeId != null && !Regex("[0-9]{8}").matches(proof))
            token.error = "Enter the 8-digit code from your email"
        else if (session.challengeId == null && !Regex("[A-Za-z0-9_-]{43}").matches(proof))
            token.error = "Paste the complete verification token from your email"
        else if (session.verifyingSignup) {
            submit("password/verify", payload) {
                if (it.getString("status") == "verified") navigate(AccountPage.PASSWORD)
            }
        } else submit("email/verify", payload, ::signedIn)
    }
    secondary(R.string.account_resend_verification_email) {
        val signup = session.verifyingSignup
        val fields = if (signup) session.pendingSignup else JSONObject().put("email", session.email)
        if (fields == null) {
            // After process death the original verification still works. Signup resend needs credentials.
            navigate(AccountPage.CREATE)
        } else submit(if (signup) "password/signup" else "email/start", fields) { reply ->
            session.challengeId = reply.optString("challenge_id").ifEmpty { null }
            token.text.clear()
            showFeedback(context.getString(R.string.account_verification_resent, session.email))
        }
    }
    link(R.string.account_back_to_sign_in) { navigate(AccountPage.OPTIONS) }
}
