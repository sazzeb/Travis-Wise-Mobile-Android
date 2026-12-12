package com.sazzeb.tavelwisemobile.trips.builder

import android.content.Context
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*

/** Both the keyboard and the in-page keypad edit the same selection and decimal amount. */
internal class BudgetAmountInput(context: Context, initial: String?, walletAmount: Boolean = false, changed: (String) -> Unit) : LinearLayout(context) {
    private val field = EditText(context)
    private val currencyPattern = Regex("[0-9]{0,12}(\\.[0-9]{0,2})?")
    init {
        orientation = VERTICAL
        field.apply {
            contentDescription = if (walletAmount) "Amount in USD" else "Total trip budget · USD"
            hint = "Enter amount"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine()
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            setPadding(context.dp(14), 0, context.dp(14), 0)
            setTextColor(context.getColor(R.color.ink))
            setHintTextColor(context.getColor(R.color.muted))
            background = context.roundedSurface(R.color.budget_key, 14, true)
            filters = arrayOf(InputFilter { source, start, end, dest, from, to ->
                val candidate = dest.replaceRange(from, to, source.subSequence(start, end))
                if (currencyPattern.matches(candidate)) null else dest.subSequence(from, to)
            })
            setText(initial.orEmpty())
            if (walletAmount) {
                showSoftInputOnFocus = false
                setSelectAllOnFocus(true)
                selectAll()
            } else setSelection(length())
            doAfterTextChanged { changed(it.toString()) }
        }
        addView(field, context.row(height = 54))
        for (keys in listOf("123", "456", "789", ".0⌫")) {
            val row = LinearLayout(context)
            for ((index, key) in keys.withIndex()) {
                val button = context.actionButton(key.toString(), R.color.budget_key, R.color.ink, true) { edit(key) }
                button.textSize = 20f
                if (key == '⌫') button.contentDescription = "Delete last digit"
                row.addView(button, LayoutParams(0, context.dp(52), 1f).apply {
                    if (index > 0) marginStart = context.dp(6)
                })
            }
            addView(row, context.row(6))
        }
    }

    private fun edit(key: Char) {
        val from = minOf(field.selectionStart, field.selectionEnd).coerceAtLeast(0)
        val to = maxOf(field.selectionStart, field.selectionEnd).coerceAtLeast(from)
        if (key == '⌫') {
            field.text.delete(if (from == to) (from - 1).coerceAtLeast(0) else from, to)
        } else {
            val candidate = field.text.replaceRange(from, to, key.toString())
            if (currencyPattern.matches(candidate)) {
                field.text.replace(from, to, key.toString())
                field.setSelection(from + 1)
            }
        }
    }

    fun setDollars(value: Int) {
        field.setText(value.toString())
        field.setSelection(field.length())
    }
}
