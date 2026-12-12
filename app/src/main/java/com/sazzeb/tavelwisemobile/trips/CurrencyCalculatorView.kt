package com.sazzeb.tavelwisemobile.trips

import android.content.Context
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.widget.*
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*
import kotlinx.coroutines.*
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import java.util.Currency
import java.util.Locale

private data class Country(val code: String, val name: String, val currency: Currency) {
    override fun toString(): String {
        val flag = code.map { String(Character.toChars(0x1F1E6 + (it - 'A'))) }.joinToString("")
        return "$flag  $name · ${currency.currencyCode}"
    }
}

internal class CurrencyCalculatorView(context: Context, private val draft: Bundle, dark: Boolean, back: () -> Unit) : ScrollView(context) {
    private val body = context.column()
    private val countries = Locale.getISOCountries().mapNotNull { code ->
        val locale = Locale.Builder().setRegion(code).build()
        val currency = Currency.getInstance(locale) ?: return@mapNotNull null
        Country(code, locale.getDisplayCountry(Locale.getDefault()), currency)
    }.sortedBy { it.name }
    private fun restored(key: String, fallback: String) =
        countries.firstOrNull { it.code == draft.getString(key) } ?: countries.first { it.code == fallback }
    private var source = restored("from", "US")
    private var target = restored("to", "ES")
    private val amount = EditText(context)
    private val card = WalletAmountCard(context, dark)
    private var picker: androidx.appcompat.app.AlertDialog? = null
    private val retry: Button
    private var quote: BigDecimal? = null
    private var pair = ""
    private var request: Job? = null

    init {
        val pad = context.dp(20)
        body.setPadding(pad, pad, pad, pad)
        body.isFocusableInTouchMode = true
        addView(body)
        body.addView(context.label("Currency calculator", 30, R.color.ink, true))
        selector("Convert From", source) { source = it }
        selector("Convert To", target) { target = it }
        body.addView(context.label("Amount to convert", 16, R.color.ink, true), context.row(16))
        amount.apply {
            contentDescription = "Amount to convert"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            filters = arrayOf(InputFilter.LengthFilter(18))
            setSingleLine()
            setText(draft.getString("amount") ?: "40.00")
            setSelectAllOnFocus(true)
            doAfterTextChanged { draft.putString("amount", it.toString()); render() }
        }
        body.addView(amount, context.row(4))
        card.caption.text = "Converted amount"
        body.addView(card, context.row(16))
        retry = context.actionButton("Retry conversion", R.color.budget_key, R.color.ink, true) { refresh() }
        body.addView(retry, context.row(8))
        body.addView(context.actionButton("Back to Trip wallet", R.color.budget_key, R.color.ink, true, back), context.row(12))
    }

    private fun selector(title: String, initial: Country, select: (Country) -> Unit) {
        body.addView(context.label(title, 14, R.color.muted, true), context.row(16))
        val field = context.actionButton("", R.color.budget_key, R.color.ink, true) {}
        field.gravity = Gravity.START or Gravity.CENTER_VERTICAL
        field.textSize = 16f
        field.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, android.R.drawable.arrow_down_float, 0)
        fun display(country: Country) {
            field.text = country.toString()
            field.contentDescription = "$title, $country"
        }
        display(initial)
        field.setOnClickListener {
            showCountries(title) { country ->
                display(country)
                select(country)
                refreshIfChanged()
            }
        }
        body.addView(field, context.row(6, 56))
    }

    private fun showCountries(title: String, select: (Country) -> Unit) {
        val panel = context.column()
        val inset = context.dp(16)
        panel.setPadding(inset, inset, inset, 0)
        panel.isFocusableInTouchMode = true
        val search = EditText(context).apply {
            hint = "Search country or currency"
            setSingleLine()
            background = context.roundedSurface(R.color.budget_key, 12, true)
            setPadding(inset, 0, inset, 0)
        }
        panel.addView(search, context.row(height = 48))
        val options = ArrayAdapter<Country>(context, android.R.layout.simple_list_item_1, countries.toMutableList())
        val list = ListView(context).apply { adapter = options }
        panel.addView(list, context.row(8, 320))
        val empty = context.label("No matching countries", 16, R.color.muted)
        panel.addView(empty, context.row(12))
        list.emptyView = empty
        search.doAfterTextChanged { entry ->
            val query = entry.toString().trim()
            options.setNotifyOnChange(false)
            options.clear()
            options.addAll(countries.filter {
                it.name.contains(query, true) || it.currency.currencyCode.contains(query, true) ||
                    it.currency.displayName.contains(query, true) || it.code.equals(query, true)
            })
            options.notifyDataSetChanged()
            list.setSelection(0)
        }
        val dialog = MaterialAlertDialogBuilder(context).setTitle(title).setView(panel)
            .setNegativeButton(android.R.string.cancel, null).create()
        list.setOnItemClickListener { _, _, position, _ ->
            options.getItem(position)?.let(select)
            dialog.dismiss()
        }
        picker = dialog
        dialog.setOnDismissListener { picker = null }
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        dialog.show()
    }

    private fun refreshIfChanged() {
        draft.putString("from", source.code)
        draft.putString("to", target.code)
        val selected = "${source.currency.currencyCode}/${target.currency.currencyCode}"
        card.detail.text = "${source.currency.currencyCode} → ${target.currency.currencyCode} · ${target.name}"
        if (selected != pair) {
            pair = selected
            refresh()
        } else render()
    }

    private fun render() {
        val rate = quote ?: return
        val value = amount.text.toString().toBigDecimalOrNull()
        card.total.text = if (value == null) "Enter an amount" else {
            val currency = target.currency
            val converted = (value * rate).setScale(currency.defaultFractionDigits.coerceAtLeast(0), RoundingMode.HALF_UP)
            val local = Locale.Builder().setLanguage("en").setRegion(target.code).build()
            val symbol = if (currency.currencyCode == "NGN") "₦" else currency.getSymbol(local)
            "${symbol.takeUnless { it == currency.currencyCode }.orEmpty()}${converted.toPlainString()} ${currency.currencyCode}"
        }
    }

    private fun refresh() {
        request?.cancel()
        retry.visibility = View.GONE
        quote = null
        if (source.currency == target.currency) {
            quote = BigDecimal.ONE
            render()
            return
        }
        card.total.text = "Getting exchange rate…"
        val selected = pair
        request = CoroutineScope(Dispatchers.Main).launch {
            try {
                quote = withContext(Dispatchers.IO) {
                    val connection = URL("https://api.frankfurter.dev/v2/rate/$selected").openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 8000
                        connection.readTimeout = 8000
                        connection.inputStream.bufferedReader().use { JSONObject(it.readText()).getString("rate").toBigDecimal() }
                    } finally { connection.disconnect() }
                }
                render()
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                card.total.text = "Rate unavailable for this currency pair."
                retry.visibility = View.VISIBLE
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        refreshIfChanged()
    }

    override fun onDetachedFromWindow() {
        request?.cancel()
        picker?.dismiss()
        pair = ""
        super.onDetachedFromWindow()
    }
}
