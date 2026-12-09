package com.sazzeb.tavelwisemobile.trips.builder

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import android.widget.TextView
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** UTC midnight represents a civil day so that a change of time zone cannot move a trip date. */
internal class TripDatesView(context: Context, private val draft: SearchDraft) : LinearLayout(context) {
    private val utc = TimeZone.getTimeZone("UTC")
    private val fullDate = DateFormat.getDateInstance(DateFormat.MEDIUM).apply { timeZone = utc }
    private val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).apply { timeZone = utc }
    private val weekday = SimpleDateFormat("EEE", Locale.getDefault()).apply { timeZone = utc }
    private val calendarPanel = context.column()
    private val startButton = dateButton(true)
    private val endButton = dateButton(false)
    private var shownMonth = 0L

    init {
        orientation = VERTICAL
        addView(startButton, context.row())
        addView(endButton, context.row(8))
        addView(calendarPanel, context.row(18))
        refresh()
    }

    private fun dateButton(start: Boolean) =
        context.actionButton("", R.color.secondary, R.color.ink, true) { pick(start) }

    private fun calendar(value: Long) = Calendar.getInstance(utc).apply { timeInMillis = value }
    private fun monthOf(day: Long) = calendar(day).apply { set(Calendar.DAY_OF_MONTH, 1) }.timeInMillis

    private fun pick(start: Boolean) {
        val selected = if (start) draft.start else draft.end ?: draft.start
        val initial = selected?.let(::calendar) ?: Calendar.getInstance()
        val dialog = DatePickerDialog(context, R.style.TravelDatePickerDialog, { _, year, month, day ->
            val date = Calendar.getInstance(utc).apply { clear(); set(year, month, day) }.timeInMillis
            if (start) {
                draft.start = date
                if (draft.end?.let { it < date } == true) draft.end = null
            } else draft.end = date
            refresh()
        }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH))
        if (!start) draft.start?.let { date ->
            val c = calendar(date)
            dialog.datePicker.minDate = Calendar.getInstance().apply {
                clear()
                set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        dialog.show()
        // The framework assigns its own text colors to these two interactive header labels.
        for (name in listOf("date_picker_header_year", "date_picker_header_date")) {
            val id = context.resources.getIdentifier(name, "id", "android")
            dialog.datePicker.findViewById<TextView>(id)?.setTextColor(Color.WHITE)
        }
        dialog.window?.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun refresh() {
        fun label(name: String, day: Long?) = day?.let { "$name  ·  ${fullDate.format(Date(it))}" } ?: name
        startButton.text = label("Start date", draft.start)
        endButton.text = label("End date", draft.end)
        calendarPanel.removeAllViews()
        val first = draft.start ?: return
        val last = draft.end ?: return
        shownMonth = monthOf(first)
        showMonth(first, last)
    }

    private fun showMonth(first: Long, last: Long) {
        calendarPanel.removeAllViews()
        val month = calendar(shownMonth)
        val header = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        fun arrow(forward: Boolean) = context.actionButton(if (forward) "›" else "‹", R.color.tint, R.color.link) {
            month.add(Calendar.MONTH, if (forward) 1 else -1)
            shownMonth = month.timeInMillis
            showMonth(first, last)
        }.apply {
            contentDescription = if (forward) "Next month" else "Previous month"
            isEnabled = if (forward) shownMonth < monthOf(last) else shownMonth > monthOf(first)
            alpha = if (isEnabled) 1f else 0.35f
        }
        header.addView(arrow(false), LayoutParams(context.dp(48), -2))
        header.addView(context.label(monthName.format(month.time), 18, R.color.ink, true).apply {
            gravity = Gravity.CENTER
        }, LayoutParams(0, -2, 1f))
        header.addView(arrow(true), LayoutParams(context.dp(48), -2))
        calendarPanel.addView(header)
        val day = month.clone() as Calendar
        val offset = (day.get(Calendar.DAY_OF_WEEK) - day.firstDayOfWeek + 7) % 7
        day.add(Calendar.DATE, -offset)
        val labels = LinearLayout(context)
        val labelDay = day.clone() as Calendar
        repeat(7) {
            labels.addView(context.label(weekday.format(labelDay.time), 12, R.color.muted).apply {
                gravity = Gravity.CENTER
            }, LayoutParams(0, context.dp(32), 1f))
            labelDay.add(Calendar.DATE, 1)
        }
        calendarPanel.addView(labels)
        do {
            val week = LinearLayout(context)
            repeat(7) {
                val value = day.timeInMillis
                val endpoint = value == first || value == last
                val cell = context.label(day.get(Calendar.DATE).toString(), 15,
                    if (endpoint) android.R.color.white else R.color.ink).apply {
                    gravity = Gravity.CENTER
                    contentDescription = fullDate.format(day.time)
                    if (day.get(Calendar.MONTH) != month.get(Calendar.MONTH)) visibility = View.INVISIBLE
                    else if (value in first..last) {
                        background = context.roundedSurface(if (endpoint) R.color.accent else R.color.tint, if (endpoint) 12 else 0)
                        isSelected = true
                    }
                }
                week.addView(cell, LayoutParams(0, context.dp(40), 1f))
                day.add(Calendar.DATE, 1)
            }
            calendarPanel.addView(week)
        } while (day.get(Calendar.MONTH) == month.get(Calendar.MONTH))
    }
}
