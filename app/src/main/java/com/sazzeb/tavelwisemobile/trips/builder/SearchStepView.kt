package com.sazzeb.tavelwisemobile.trips.builder

import android.content.Context
import java.math.BigDecimal
import android.content.res.ColorStateList
import android.graphics.Typeface
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.data.TripAction
import com.sazzeb.tavelwisemobile.ui.components.*
import java.text.NumberFormat
import java.util.Locale

internal class SearchStepView(
    context: Context,
    step: SearchStep,
    private val draft: SearchDraft,
    private val navigate: (TripAction) -> Unit
) : LinearLayout(context) {
    private val body = context.column()
    private fun button(title: String, click: () -> Unit) =
        context.actionButton(title, R.color.secondary, R.color.ink, true, click)
    private fun caption(text: String) = body.addView(context.label(text, 15, R.color.ink, true), context.row(18))
    private fun LinearLayout.equal(view: View, weight: Float = 1f) =
        addView(view, LayoutParams(0, -2, weight))

    init {
        orientation = VERTICAL
        isFocusableInTouchMode = true
        setBackgroundColor(context.getColor(R.color.surface))
        setPadding(context.dp(22), context.dp(8), context.dp(22), context.dp(8))
        addView(ScrollView(context).apply { addView(body) }, LayoutParams(-1, 0, 1f))
        if (step == SearchStep.DATES) body.addView(context.label("TRIP BASICS", 11, R.color.link, true))
        if (step.filter != null) body.addView(context.label("SELECT MULTIPLE", 11, R.color.link, true))
        body.addView(context.label(step.heading, 30, R.color.ink, true), context.row(8))
        when (step) {
            SearchStep.DATES -> body.addView(TripDatesView(context, draft), context.row(16))
            SearchStep.PARTY -> buildParty()
            SearchStep.BUDGET -> buildBudget()
            else -> buildFilter(requireNotNull(step.filter))
        }
        val footer = LinearLayout(context)
        footer.equal(button("Search Trip") { navigate(TripAction.SearchHome) })
        footer.addView(Space(context), LayoutParams(context.dp(10), 1))
        footer.equal(context.actionButton("Continue", R.color.accent, android.R.color.white) {
            navigate(TripAction.Open(step.next, null))
        }, 1.4f)
        addView(footer, context.row(8))
    }

    private fun buildFilter(filter: TripFilter) {
        body.addView(context.label(filter.description, 14, R.color.muted), context.row(8))
        for (section in filter.sections) {
            caption(section.title)
            val selected = draft.selections(filter, section.title)
            val options = ChipGroup(context).apply {
                isSingleSelection = false
                chipSpacingHorizontal = context.dp(6)
                chipSpacingVertical = context.dp(2)
            }
            for (name in section.options) {
                val chip = context.optionChip(name)
                chip.isChecked = name in selected
                chip.setOnCheckedChangeListener { _, checked ->
                    draft.setSelected(filter, section.title, name, checked)
                }
                options.addView(chip)
            }
            body.addView(options, context.row(4))
        }
        if (filter == TripFilter.ACTIVITY_TIMES || filter == TripFilter.ACCESSIBILITY) {
            val note = context.column().apply {
                setPadding(context.dp(12), context.dp(10), context.dp(12), context.dp(10))
                background = context.roundedSurface(R.color.tint, 14)
                addView(context.label("Unknown details stay visible as unverified", 14, R.color.link, true))
                addView(context.label("A hard requirement removes options whose hours or eligibility cannot be confirmed.", 13, R.color.muted), context.row(4))
                setOnClickListener { navigate(TripAction.Open(61, null)) }
            }
            body.addView(note, context.row(12))
        }
    }

    private fun buildParty() {
        body.addView(context.label("Set the group and let people browse relevant places.", 15, R.color.muted), context.row(8))
        val options = ChipGroup(context).apply {
            isSingleSelection = true
            isSelectionRequired = true
            chipSpacingHorizontal = context.dp(8)
            chipSpacingVertical = context.dp(2)
        }
        body.addView(options, context.row(12))
        for (name in listOf("Solo", "Couple", "Family", "Friends", "Group", "Work trip")) {
            val option = context.optionChip(name)
            options.addView(option)
            if (name == draft.party) options.check(option.id)
        }
        val counters = PartyCount.values().associateWith { field ->
            countControl(field).also { body.addView(it, context.row(12)) }
        }
        val children = counters.getValue(PartyCount.CHILDREN)
        fun updateChildren() {
            val enabled = draft.party == "Family"
            for (index in 0 until children.childCount) children.getChildAt(index).isEnabled = enabled
            val input = children.findViewWithTag<EditText>(PartyCount.CHILDREN)
            if (!enabled) input.setText("0")
            input.setTextColor(context.getColor(if (enabled) R.color.ink else R.color.muted))
        }
        updateChildren()
        options.setOnCheckedStateChangeListener { group, ids ->
            ids.firstOrNull()?.let {
                draft.party = group.findViewById<Chip>(it).text.toString()
                updateChildren()
            }
        }
    }

    private fun numberField(label: String, value: Long, digits: Int) = EditText(context).apply {
        contentDescription = label
        inputType = InputType.TYPE_CLASS_NUMBER
        setSingleLine()
        filters = arrayOf(InputFilter.LengthFilter(digits))
        setSelectAllOnFocus(true)
        textSize = 20f
        includeFontPadding = false
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setPadding(context.dp(2), 0, context.dp(2), 0)
        gravity = Gravity.CENTER
        setText(value.toString())
        setTextColor(context.getColor(R.color.ink))
        background = context.roundedSurface(R.color.secondary, 12, true)
        minHeight = context.dp(48)
    }

    private fun countControl(field: PartyCount): LinearLayout {
        val row = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = context.roundedSurface(R.color.budget_key, 16, true)
            setPadding(context.dp(12), context.dp(8), context.dp(6), context.dp(8))
        }
        val label = context.label(field.label, 15, R.color.ink, true)
        row.addView(label, LayoutParams(0, -2, 1f))
        val input = numberField(field.label, draft.count(field).toLong(), 9)
        input.tag = field
        input.id = View.generateViewId()
        label.labelFor = input.id
        fun adjust(delta: Int) {
            input.setText((draft.count(field) + delta).coerceIn(field.minimum, 999999999).toString())
        }
        input.doAfterTextChanged { draft.setCount(field, it.toString().toIntOrNull() ?: field.minimum) }
        input.setOnFocusChangeListener { _, focused ->
            if (!focused) input.setText(draft.count(field).toString())
        }
        fun stepButton(symbol: String, action: String, delta: Int) =
            context.actionButton(symbol, R.color.tint, R.color.link) { adjust(delta) }.apply {
                contentDescription = "$action ${field.label}"
                textSize = 20f
                setTextColor(ColorStateList(
                    arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
                    intArrayOf(context.getColor(R.color.muted), context.getColor(R.color.link))
                ))
            }
        row.addView(stepButton("−", "Decrease", -1), LayoutParams(context.dp(48), context.dp(48)))
        row.addView(input, LayoutParams(context.dp(62), context.dp(48)).apply {
            marginStart = context.dp(4)
            marginEnd = context.dp(4)
        })
        row.addView(stepButton("+", "Increase", 1), LayoutParams(context.dp(48), context.dp(48)))
        return row
    }

    private fun buildBudget() {
        body.addView(context.label("Use a total, a per-person amount, or a custom range.", 14, R.color.muted), context.row(8))
        val summary = context.column().apply {
            background = context.roundedSurface(R.color.budget_summary, 16)
            setPadding(context.dp(16), context.dp(14), context.dp(16), context.dp(16))
        }
        body.addView(summary, context.row(18))
        summary.addView(context.label("Total plan ceiling", 13, R.color.link, true))
        val money = NumberFormat.getCurrencyInstance(Locale.US)
        val amount = context.label("", 40, R.color.ink, true)
        summary.addView(amount, context.row(6))
        val adults = draft.count(PartyCount.ADULTS)
        val start = draft.start
        val end = draft.end
        val nights = if (start != null && end != null) java.util.concurrent.TimeUnit.MILLISECONDS.toDays(end - start) else null
        val details = buildList {
            add("USD")
            add(if (adults == 1) "1 adult" else "$adults adults")
            if (nights != null) add(if (nights == 1L) "1 night" else "$nights nights")
        }
        summary.addView(context.label(details.joinToString(" · "), 13, R.color.muted), context.row(6))
        val slider = SeekBar(context).apply {
            thumbTintList = ColorStateList.valueOf(context.getColor(R.color.accent))
            progressTintList = thumbTintList
            progressBackgroundTintList = ColorStateList.valueOf(context.getColor(R.color.orbit_line))
            max = 20000
            contentDescription = "Total spending ceiling"
        }
        body.addView(slider, context.row(6, 48))
        val limits = LinearLayout(context)
        limits.equal(context.label("$0", 13, R.color.muted))
        limits.equal(context.label("$20,000+", 13, R.color.muted).apply { gravity = Gravity.END })
        body.addView(limits)
        caption("Total trip budget · USD")
        fun showAmount(value: BigDecimal) {
            money.minimumFractionDigits = if (value.stripTrailingZeros().scale() > 0) 2 else 0
            amount.text = money.format(value) + if (value.compareTo(slider.max.toBigDecimal()) == 0) "+" else ""
            slider.progress = value.min(slider.max.toBigDecimal()).toInt()
        }
        val input = BudgetAmountInput(context, draft.budgetEntry) { entered ->
            draft.budgetEntry = entered
            showAmount(entered.toBigDecimalOrNull() ?: BigDecimal.ZERO)
        }
        body.addView(input, context.row(6))
        showAmount((draft.budgetEntry ?: "1400").toBigDecimalOrNull() ?: BigDecimal.ZERO)
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) {
                if (fromUser) input.setDollars(value)
            }
            override fun onStartTrackingTouch(bar: SeekBar) = Unit
            override fun onStopTrackingTouch(bar: SeekBar) = Unit
        })
    }
}
