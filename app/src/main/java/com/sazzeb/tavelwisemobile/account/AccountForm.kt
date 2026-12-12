package com.sazzeb.tavelwisemobile.account

import android.content.Context
import com.sazzeb.tavelwisemobile.TravelWiseApi
import kotlinx.coroutines.*
import org.json.JSONObject
import android.text.InputType
import android.util.Patterns
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*

/** Common account layout. Feature-specific builders bind the controls to a single session. */
internal class AccountForm(
    context: Context,
    val session: AccountSession,
    val navigate: (AccountPage) -> Unit,
    val back: () -> Unit,
    val finishSignIn: () -> Unit
) : ScrollView(context) {
    val body = context.column()

    private var request: Job? = null
    private var feedback: TextView? = null

    fun submit(endpoint: String, fields: JSONObject, done: (JSONObject) -> Unit) {
        if (request?.isActive == true) return
        val status = feedback ?: notice("").also { feedback = it }
        status.visibility = View.GONE
        val loading = PostLoadingDialog(context)
        loading.show()
        request = CoroutineScope(Dispatchers.Main).launch {
            try {
                val started = android.os.SystemClock.uptimeMillis()
                val result = try {
                    withContext(Dispatchers.IO) { TravelWiseApi.auth(context, endpoint, fields) }
                } finally {
                    delay((5000L - (android.os.SystemClock.uptimeMillis() - started)).coerceAtLeast(0L))
                }
                loading.dismiss()
                if (isAttachedToWindow) done(result)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: TravelWiseApi.AuthError) { showFeedback(error.message ?: "Request failed") }
            catch (_: java.io.IOException) { showFeedback("Could not reach Travel Wise. Please try again.") }
            catch (_: org.json.JSONException) { showFeedback("Unexpected response from Travel Wise.") }
            finally { loading.dismiss() }
        }
    }

    fun showFeedback(message: String) {
        feedback?.apply { text = message; visibility = View.VISIBLE }
    }

    fun signedIn(response: JSONObject) {
        val token = response.getString("access_token")
        if (token.isBlank() || !response.getString("token_type").equals("bearer", true))
            throw org.json.JSONException("Missing session")
        TravelerSession.start(token, response.getLong("expires_in"))
        finishSignIn()
    }

    override fun onDetachedFromWindow() {
        request?.cancel()
        super.onDetachedFromWindow()
    }

    init {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        setBackgroundColor(context.getColor(R.color.surface))
        body.isFocusableInTouchMode = true
        body.setPadding(context.dp(24), context.dp(12), context.dp(24), context.dp(16))
        addView(body)
        buildHeader()
        when (requireNotNull(session.page)) {
            AccountPage.OPTIONS -> signInOptions()
            AccountPage.HELP -> signInHelp()
            AccountPage.EMAIL -> emailSignIn()
            AccountPage.CODE -> verification()
            AccountPage.PASSWORD -> passwordSignIn()
            AccountPage.CREATE -> createAccount()

        }
    }

    private fun buildHeader() = with(context) {
        val backButton = actionButton(getString(R.string.back_arrow), R.color.tint, R.color.link, onClick = back)
        backButton.contentDescription = getString(R.string.launch_back)
        backButton.textSize = 24f
        val header = FrameLayout(this)
        header.addView(backButton, FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START))
        if (session.page == AccountPage.EMAIL) {
            val mark = ImageView(this).apply {
                setImageResource(R.drawable.travel_mark)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            header.addView(mark, FrameLayout.LayoutParams(dp(40), dp(40), Gravity.END or Gravity.CENTER_VERTICAL).apply {
                marginEnd = dp(16)
            })
        }
        body.addView(header, row(height = 44))
    }

    fun intro(@StringRes section: Int, @StringRes title: Int, description: String, centered: Boolean = true) = with(context) {
        body.addView(label(getString(section), 11, R.color.link, true), row(32))
        val heading = label(getString(title), 34, R.color.ink, true)
        if (centered) heading.centerOnOneLine() else heading.gravity = Gravity.START
        ViewCompat.setAccessibilityHeading(heading, true)
        body.addView(heading, row(16))
        val subtitle = label(description, 15, R.color.muted)
        subtitle.gravity = if (centered) Gravity.CENTER_HORIZONTAL else Gravity.START
        body.addView(subtitle, row(10))
        body.addView(View(this), row(height = if (centered) 28 else 44))
    }

    fun space() = body.flexibleSpace(12)

    fun action(@StringRes label: Int, fill: Int, color: Int, onClick: () -> Unit): Button {
        val button = context.actionButton(context.getString(label), fill, color, outlined = fill == R.color.secondary, onClick = onClick)
        body.addView(button, context.row(12))
        return button
    }

    fun primary(@StringRes label: Int, onClick: () -> Unit) = action(label, R.color.accent, android.R.color.white, onClick)
    fun secondary(@StringRes label: Int, onClick: () -> Unit) = action(label, R.color.secondary, R.color.ink, onClick)
    fun link(@StringRes label: Int, onClick: () -> Unit) = action(label, R.color.surface, R.color.link, onClick)

    fun notice(message: String) = with(context) {
        label(message, 15, R.color.link).apply {
            setPadding(dp(14), dp(16), dp(14), dp(16))
            background = roundedSurface(R.color.tint, 16)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            body.addView(this, row(16))
        }
    }

    fun field(title: String, placeholder: String, type: Int): EditText = with(context) {
        val caption = label(title, 13, R.color.ink, true)
        body.addView(caption, row(12))
        EditText(this).apply {
            id = View.generateViewId()
            isSaveEnabled = false
            caption.labelFor = id
            setSingleLine(true)
            inputType = type
            doAfterTextChanged { if (error != null) error = null }
            hint = placeholder
            textSize = 16f
            setTextColor(context.getColor(R.color.ink))
            setHintTextColor(context.getColor(R.color.muted))
            setPadding(dp(14), 0, dp(14), 0)
            background = roundedSurface(R.color.secondary, 12, outlined = true)
            body.addView(this, row(8, 54))
        }
    }

    fun emailField(@StringRes hint: Int = R.string.account_email_hint) = field(
        context.getString(R.string.account_email_label), context.getString(hint),
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS).apply {
        setText(session.emailDraft ?: session.email)
        doAfterTextChanged { session.emailDraft = it.toString() }
    }

    fun acceptEmail(field: EditText): Boolean {
        val address = field.text.toString().trim()
        if (address.length <= 254 && address.substringBefore('@').length <= 64 && Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            session.email = address
            return true
        }
        field.requestFocus()
        field.error = context.getString(R.string.account_email_error)
        return false
    }

    fun passwordField(title: String, placeholder: String = "") =
        field(title, placeholder, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
}

/** Keep the preferred heading size when space allows, shrinking proportionally on narrow windows. */
private fun TextView.centerOnOneLine() {
    gravity = Gravity.CENTER
    maxLines = 1
    val preferredSize = textSize
    val preferredWidth = paint.measureText(text.toString())
    addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
        val available = right - left - compoundPaddingLeft - compoundPaddingRight
        if (available > 0 && preferredWidth > 0f) {
            val size = preferredSize * (available / preferredWidth).coerceAtMost(1f)
            if (textSize != size) setTextSize(TypedValue.COMPLEX_UNIT_PX, size)
        }
    }
}
