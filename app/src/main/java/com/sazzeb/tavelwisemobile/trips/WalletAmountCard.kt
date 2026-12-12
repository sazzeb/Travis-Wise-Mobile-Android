package com.sazzeb.tavelwisemobile.trips

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.widget.LinearLayout
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*

internal class WalletAmountCard(context: Context, dark: Boolean) : LinearLayout(context) {
    val caption = context.label("", 12, R.color.white, true).apply { setTextColor(0xffeee0fe.toInt()) }
    val total = context.label("", 35, R.color.white, true)
    val detail = context.label("", 12, R.color.white).apply { setTextColor(0xffd8c8e8.toInt()) }

    init {
        orientation = VERTICAL
        background = GradientDrawable().apply {
            setColor(if (dark) 0xff251632.toInt() else 0xff5d16be.toInt())
            cornerRadius = context.dp(22).toFloat()
        }
        minimumHeight = context.dp(138)
        setPadding(context.dp(18), context.dp(16), context.dp(18), context.dp(16))
        addView(caption)
        addView(total, context.row(4))
        addView(detail, context.row(10))
    }
}
