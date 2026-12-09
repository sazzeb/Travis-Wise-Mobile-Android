package com.sazzeb.tavelwisemobile.trips.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import androidx.appcompat.widget.AppCompatTextView
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.data.LayerContent
import kotlin.math.roundToInt

/** Native text semantics paired with the original Manrope outlines and line breaks. */
internal class DesignLabel(
    context: Context,
    design: LayerContent.Text,
    color: Int,
    scale: Float
) : AppCompatTextView(context) {
    private val outline = Path()
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = context.catalogTextColor(color)
        // Small exported glyphs have thin stems. Reinforce them by at most half a pixel per edge.
        if (design.fontSize <= 16f) {
            style = Paint.Style.FILL_AND_STROKE
            strokeJoin = Paint.Join.ROUND
            strokeWidth = (design.fontSize * scale * 0.022f).coerceIn(0.35f, 1f)
        }
    }

    init {
        text = design.value
        setPadding(0, 0, 0, 0)
        val fontPixels = design.fontSize * scale
        val placement = Matrix()
        for (glyph in design.glyphs) {
            placement.setScale(fontPixels, -fontPixels)
            // Keep fractional horizontal spacing and align the baseline to a display pixel.
            placement.postTranslate(glyph.x * scale, (glyph.y * scale).roundToInt().toFloat())
            outline.addPath(glyph.path, placement)
        }
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawPath(outline, ink)
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (isClickable) info.className = Button::class.java.name
    }
}

/** Match the exported foreground swatch because a trip can override the device theme. */
private fun Context.catalogTextColor(source: Int): Int = when (source) {
    0xff62596d.toInt() -> getColor(R.color.text_secondary_light)
    0xffc3b7d0.toInt() -> getColor(R.color.text_secondary_dark)
    0xff5d16be.toInt() -> getColor(R.color.text_link_light)
    0xffdbb9ff.toInt() -> getColor(R.color.text_link_dark)
    0xfff6f2fb.toInt() -> android.graphics.Color.WHITE
    else -> source
}
