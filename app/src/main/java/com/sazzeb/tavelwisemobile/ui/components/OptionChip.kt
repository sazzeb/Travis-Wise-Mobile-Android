package com.sazzeb.tavelwisemobile.ui.components

import android.content.Context
import android.view.View
import android.content.res.ColorStateList
import com.google.android.material.chip.Chip
import com.sazzeb.tavelwisemobile.R

internal fun Context.optionChip(name: String): Chip {
    fun checkedColors(active: Int, idle: Int) = ColorStateList(
        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
        intArrayOf(getColor(active), getColor(idle))
    )
    return Chip(this).apply {
        id = View.generateViewId()
        text = name
        isCheckable = true
        isCheckedIconVisible = false
        chipStrokeWidth = 0f
        chipCornerRadius = dp(24).toFloat()
        chipMinHeight = dp(40).toFloat()
        chipBackgroundColor = checkedColors(R.color.accent, R.color.tint)
        setTextColor(checkedColors(android.R.color.white, R.color.link))
        setEnsureMinTouchTargetSize(true)
    }
}

