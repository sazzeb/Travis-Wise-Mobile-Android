package com.sazzeb.tavelwisemobile.account

import android.graphics.Color
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*

internal fun AccountForm.emailSignIn() {
    intro(R.string.account_section_account, R.string.account_email_sign_in_title,
        context.getString(R.string.account_email_sign_in_description), centered = false)
    val email = emailField(R.string.account_email_sign_in_hint)
    space()
    primary(R.string.account_send_code) {
        session.email = email.text.toString().trim().ifEmpty { AccountSession.SAMPLE_EMAIL }
        session.expiredCode = false
        navigate(AccountPage.CODE)
    }
    link(R.string.account_use_a_password_instead) { navigate(AccountPage.PASSWORD) }
}

internal fun AccountForm.verification() {
    intro(R.string.account_section_verification, R.string.account_verification_title,
        context.getString(R.string.account_verification_description, session.email))
    val code = codeInput()
    val error = notice(context.getString(R.string.account_expired_code_notice))
    space()
    lateinit var refresh: () -> Unit
    primary(R.string.account_verify_code, finishSignIn)
    val resend = link(R.string.account_try_another_code) {
        session.expiredCode = !session.expiredCode
        code.setText(if (session.expiredCode) "123456" else "")
        refresh()
    }
    refresh = {
        error.isVisible = session.expiredCode
        resend.setText(if (session.expiredCode) R.string.account_resend_code else R.string.account_try_another_code)
    }
    if (session.expiredCode) code.setText("123456")
    refresh()
}

/** A single accessible number field drives the six visual slots, including paste and deletion. */
private fun AccountForm.codeInput(): EditText = with(context) {
    val group = FrameLayout(this)
    val boxes = LinearLayout(this)
    boxes.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    val digits = List(6) { index ->
        label("·", 20, R.color.link, true).apply {
            gravity = Gravity.CENTER
            background = roundedSurface(R.color.tint, 12)
            boxes.addView(this, LinearLayout.LayoutParams(0, -1, 1f).apply {
                if (index > 0) marginStart = dp(6)
            })
        }
    }
    group.addView(boxes)
    body.addView(group, row(12, 60))
    EditText(this).apply {
        setSingleLine(true)
        inputType = InputType.TYPE_CLASS_NUMBER
        filters = arrayOf(InputFilter.LengthFilter(digits.size))
        contentDescription = context.getString(R.string.account_code_description)
        setTextColor(Color.TRANSPARENT)
        isCursorVisible = false
        setBackgroundColor(Color.TRANSPARENT)
        group.addView(this)
        doAfterTextChanged { value ->
            digits.forEachIndexed { index, digit -> digit.text = value?.getOrNull(index)?.toString() ?: "·" }
        }
    }
}
