package com.sazzeb.tavelwisemobile.ui.components

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.sazzeb.tavelwisemobile.R
import kotlin.math.roundToInt

internal fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

internal fun Context.roundedSurface(fill: Int, radius: Int, outlined: Boolean = false) =
    GradientDrawable().apply {
        setColor(getColor(fill))
        cornerRadius = dp(radius).toFloat()
        if (outlined) setStroke(dp(1), getColor(R.color.orbit_line))
    }

internal fun Context.column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

internal fun Context.row(top: Int = 0, height: Int = WRAP_CONTENT) =
    LinearLayout.LayoutParams(MATCH_PARENT, if (height < 0) height else dp(height)).apply {
        topMargin = dp(top)
    }

internal fun LinearLayout.flexibleSpace(minHeight: Int) =
    addView(View(context), LinearLayout.LayoutParams(1, context.dp(minHeight), 1f))

internal fun Context.label(value: CharSequence, size: Int, color: Int, medium: Boolean = false) =
    TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(context.getColor(color))
        includeFontPadding = false
        typeface = Typeface.create(if (medium) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
    }

internal fun Context.actionButton(
    title: CharSequence,
    fill: Int,
    foreground: Int,
    outlined: Boolean = false,
    onClick: () -> Unit
) = Button(this).apply {
    text = title
    textSize = 14f
    isAllCaps = false
    letterSpacing = 0f
    minWidth = 0
    minimumWidth = 0
    minHeight = dp(48)
    setPadding(dp(12), dp(6), dp(12), dp(6))
    stateListAnimator = null
    backgroundTintList = null
    background = RippleDrawable(
        ColorStateList.valueOf(if (outlined) 0x307F55AB else 0x308F66AF),
        roundedSurface(fill, if (outlined) 14 else 16, outlined), null
    )
    setTextColor(context.getColor(foreground))
    gravity = Gravity.CENTER
    setOnClickListener { onClick() }
}
