package com.sazzeb.tavelwisemobile.trips

import android.content.Context
import android.widget.Button
import android.widget.ScrollView
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.builder.BudgetAmountInput
import com.sazzeb.tavelwisemobile.ui.components.*
import java.math.BigDecimal

internal class AddFundsView(context: Context, openingBalance: BigDecimal, initial: String, dark: Boolean,
    changed: (String) -> Unit, save: (BigDecimal) -> Unit, back: () -> Unit) : ScrollView(context) {
    init {
        val body = context.column()
        val pad = context.dp(20)
        body.setPadding(pad, pad, pad, pad)
        body.isFocusableInTouchMode = true
        addView(body)
        body.addView(context.label("Add trip funds", 30, R.color.ink, true))
        body.addView(context.label("Barcelona · May 13–17", 14, R.color.muted), context.row(4))
        val card = WalletAmountCard(context, dark)
        body.addView(card, context.row(16))
        body.addView(context.label("Amount", 16, R.color.ink, true), context.row(12))

        var balance = openingBalance
        var amount = BigDecimal.ZERO
        lateinit var saveButton: Button
        fun update(entry: String) {
            amount = entry.toBigDecimalOrNull()?.setScale(2) ?: BigDecimal.ZERO
            saveButton.isEnabled = amount.signum() > 0
            card.caption.text = if (saveButton.isEnabled) "Barcelona balance after saving" else "Available in Barcelona funds"
            card.total.text = "$" + (balance + amount).toPlainString()
            card.detail.text = "Current wallet balance · $" + balance.toPlainString() + " USD"
        }

        val input = BudgetAmountInput(context, initial, walletAmount = true) {
            changed(it)
            update(it)
        }
        body.addView(input, context.row(6))
        saveButton = context.actionButton("Save funds", R.color.accent, android.R.color.white) {
            save(amount)
            balance += amount
            input.setDollars(0)
            card.announceForAccessibility("Funds saved. " + card.caption.text + " " + card.total.text)
        }
        body.addView(saveButton, context.row(12))
        body.addView(context.actionButton("Back to Trip wallet", R.color.budget_key, R.color.ink, true, back),
            context.row(8))
        update(initial)
    }
}
