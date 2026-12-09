package com.sazzeb.tavelwisemobile.trips.friends

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*

/** Local draft shared between the invite form and its review page. */
internal class InviteDraft(val state: Bundle) {
    val people = state.getStringArrayList("people") ?: arrayListOf<String>().also { state.putStringArrayList("people", it) }
    var entry: String
        get() = state.getString("entry").orEmpty()
        set(value) = state.putString("entry", value)
    var role: String
        get() = state.getString("role") ?: "Can suggest"
        set(value) = state.putString("role", value)
}

internal class TripInviteView(
    context: Context,
    private val draft: InviteDraft,
    review: Boolean,
    private val open: (Int) -> Unit
) : LinearLayout(context) {
    companion object {
        const val FORM = 764
        const val REVIEW = 766
        private const val READY = 767
        private const val GROUP_BALANCES = 775
    }

    private val body = context.column()
    init {
        orientation = VERTICAL
        isFocusableInTouchMode = true
        setBackgroundColor(context.getColor(R.color.surface))
        setPadding(context.dp(24), context.dp(12), context.dp(24), context.dp(8))
        addView(ScrollView(context).apply { addView(body) }, LayoutParams(-1, 0, 1f))
        body.addView(context.label("FRIENDS", 11, R.color.link, true))
        body.addView(context.label(if (review) "Review a private invite" else "Invite to Barcelona", 30, R.color.ink, true), context.row(8))
        body.addView(context.label(if (review) "Barcelona · May 13–17" else "Choose what a companion can see.", 14, R.color.muted), context.row(8))
        if (review) buildReview() else buildForm()
    }

    private fun caption(text: String) = body.addView(context.label(text, 15, R.color.ink, true), context.row(20))
    private fun footer(text: String, action: () -> Unit) =
        addView(context.actionButton(text, R.color.accent, android.R.color.white, onClick = action), context.row(8))

    private fun buildForm() {
        caption("Person")
        val recipients = ChipGroup(context)
        body.addView(recipients)
        fun renderPeople() {
            recipients.removeAllViews()
            recipients.visibility = if (draft.people.isEmpty()) GONE else VISIBLE
            draft.people.forEach { name ->
                val chip = context.optionChip(name).apply {
                    isChecked = true
                    isCloseIconVisible = true
                    closeIconTint = android.content.res.ColorStateList.valueOf(context.getColor(android.R.color.white))
                    closeIconContentDescription = "Remove $name"
                    setOnCloseIconClickListener {
                        draft.people.remove(name)
                        renderPeople()
                    }
                    // The body is a label; the close icon handles removal.
                    isClickable = false
                }
                recipients.addView(chip)
            }
        }
        renderPeople()
        val input = EditText(context).apply {
            hint = "Invite email or username"
            setSingleLine()
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            imeOptions = EditorInfo.IME_ACTION_DONE
            setTextColor(context.getColor(R.color.ink))
            setHintTextColor(context.getColor(R.color.muted))
            setPadding(context.dp(12), 0, context.dp(12), 0)
            background = context.roundedSurface(R.color.secondary, 12, true)
            setText(draft.entry)
            setSelection(length())
            doAfterTextChanged { draft.entry = it.toString() }
        }
        fun addPerson() {
            val name = input.text.toString().trim()
            if (name.isEmpty()) return
            if (draft.people.none { it.equals(name, ignoreCase = true) }) draft.people.add(name)
            input.text.clear()
            renderPeople()
        }
        val inputRow = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        inputRow.addView(input, LayoutParams(0, context.dp(52), 1f))
        inputRow.addView(context.actionButton("Add", R.color.accent, android.R.color.white) { addPerson() },
            LayoutParams(-2, context.dp(52)).apply { marginStart = context.dp(8) })
        body.addView(inputRow, context.row(8))
        input.setOnEditorActionListener { _, action, event ->
            val enter = event?.keyCode == KeyEvent.KEYCODE_ENTER
            if (action == EditorInfo.IME_ACTION_DONE || enter) {
                if (event == null || event.action == KeyEvent.ACTION_DOWN) addPerson()
                true
            } else false
        }
        caption("Role")
        val roles = ChipGroup(context).apply { isSingleSelection = true; isSelectionRequired = true }
        listOf("Can view", "Can suggest", "Owner role").forEach { name ->
            val chip = context.optionChip(name).apply { id = View.generateViewId() }
            roles.addView(chip)
            if (name == draft.role) roles.check(chip.id)
        }
        roles.setOnCheckedStateChangeListener { group, ids ->
            ids.firstOrNull()?.let { draft.role = group.findViewById<Chip>(it).text.toString() }
        }
        body.addView(roles, context.row(4))
        footer("Continue") {
            addPerson()
            context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(input.windowToken, 0)
            open(GROUP_BALANCES)
        }
    }

    private fun buildReview() {
        caption("Recipients")
        for (name in draft.people) body.addView(context.label(name, 16, R.color.ink), context.row(4))
        caption("Access")
        body.addView(context.actionButton(draft.role, R.color.tint, R.color.link) { open(FORM) }, context.row(4))
        caption("Expiry")
        body.addView(context.label("The example link expires after seven days", 14, R.color.muted), context.row(4))
        footer("Prepare invite") { open(READY) }
    }
}
