package com.sazzeb.tavelwisemobile.account

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.Window
import android.webkit.WebView
import android.widget.FrameLayout
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.dp
import com.sazzeb.tavelwisemobile.ui.components.roundedSurface

internal class PostLoadingDialog(context: Context) : Dialog(context) {
    private val spinner = WebView(context)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setCancelable(false)
        val size = context.dp(96)
        val panel = FrameLayout(context).apply {
            background = context.roundedSurface(R.color.surface, 20)
            clipToOutline = true
            addView(spinner, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
        }
        spinner.setBackgroundColor(Color.TRANSPARENT)
        spinner.contentDescription = "Contacting Travel Wise"
        spinner.isVerticalScrollBarEnabled = false
        spinner.isHorizontalScrollBarEnabled = false
        spinner.loadUrl("file:///android_asset/ui/travelwise-spinner.svg")
        setContentView(panel)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(size, size)
    }

    override fun onStop() {
        (spinner.parent as? FrameLayout)?.removeView(spinner)
        spinner.destroy()
        super.onStop()
    }
}
