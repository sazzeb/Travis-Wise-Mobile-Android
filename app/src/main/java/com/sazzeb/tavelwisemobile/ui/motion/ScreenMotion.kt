package com.sazzeb.tavelwisemobile.ui.motion

import android.content.Context
import android.provider.Settings
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import com.sazzeb.tavelwisemobile.ui.components.dp

internal enum class Direction { FORWARD, BACK, FADE, IMMEDIATE }

internal fun Context.motionEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

/** Only the incoming page receives input. Rapid navigation cancels any unfinished entrance. */
internal fun FrameLayout.showPage(page: View, direction: Direction) {
    for (index in 0 until childCount) getChildAt(index).animate().cancel()
    removeAllViews()
    addView(page)
    if (direction == Direction.IMMEDIATE || !context.motionEnabled()) return
    val offset = when (direction) {
        Direction.FORWARD -> 18
        Direction.BACK -> -18
        else -> 0
    }
    val sign = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) -1 else 1
    page.translationX = context.dp(offset).toFloat() * sign
    page.alpha = 0f
    page.animate().alpha(1f).translationX(0f).setDuration(220)
        .setInterpolator(PathInterpolator(0.2f, 0f, 0f, 1f)).start()
}
