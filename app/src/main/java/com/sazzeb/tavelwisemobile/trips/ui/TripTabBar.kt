package com.sazzeb.tavelwisemobile.trips.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.core.widget.TextViewCompat
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.TripTab
import com.sazzeb.tavelwisemobile.ui.components.dp

internal class TripTabBar(context: Context, select: (TripTab) -> Unit) : RadioGroup(context) {
    init {
        orientation = HORIZONTAL
        for (tab in TripTab.entries) {
            val button = RadioButton(context).apply {
                id = View.generateViewId()
                setButtonDrawable(null as Drawable?)
                setText(tab.label)
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                textSize = 12f
                includeFontPadding = false
                minWidth = 0
                minHeight = context.dp(68)
                setPadding(context.dp(2), context.dp(7), context.dp(2), context.dp(5))
                setCompoundDrawablesRelativeWithIntrinsicBounds(0, tab.icon, 0, 0)
                compoundDrawablePadding = context.dp(3)
                background = RippleDrawable(ColorStateList.valueOf(0x228000ff), null, null)
                setOnClickListener { select(tab) }
            }
            addView(button, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
        }
    }

    fun show(selected: TripTab, dark: Boolean) {
        setBackgroundColor(if (dark) 0xff19151e.toInt() else Color.WHITE)
        val colors = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(
                context.getColor(if (dark) R.color.text_link_dark else R.color.text_link_light),
                context.getColor(if (dark) R.color.text_secondary_dark else R.color.text_secondary_light)
            )
        )
        for (index in 0 until childCount) {
            (getChildAt(index) as RadioButton).apply {
                setTextColor(colors)
                TextViewCompat.setCompoundDrawableTintList(this, colors)
            }
        }
        check(getChildAt(selected.ordinal).id)
    }
}
