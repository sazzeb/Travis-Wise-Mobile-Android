package com.sazzeb.tavelwisemobile.onboarding

import android.content.Context
import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.content.res.AppCompatResources
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*
import com.sazzeb.tavelwisemobile.ui.motion.motionEnabled
import kotlin.math.cos
import kotlin.math.roundToInt

/** Both launch stages share a frame clock so the mark and its orbit stay synchronized. */
internal class LaunchAnimation(context: Context, private val finished: () -> Unit) : FrameLayout(context) {
    private val loader = OrbitArtwork(context, false)
    private val orbit = OrbitArtwork(context, true)
    private val caption = context.column().apply {
        gravity = Gravity.CENTER
        addView(context.label(context.getString(R.string.app_name), 42, R.color.ink, true).apply {
            gravity = Gravity.CENTER
        }, context.row())
        addView(context.label(context.getString(R.string.tagline), 16, R.color.muted).apply {
            gravity = Gravity.CENTER
        }, context.row(12))
    }
    private val animateArtwork = context.motionEnabled()
    private var playing = false
    private var elapsedMillis = 0L
    private var visibleSince: Long? = null
    private val tick = Runnable { updateFrame() }

    private companion object {
        const val LOADING_MS = 5_000L
        const val LAUNCH_MS = 10_000L
        const val CROSSFADE_MS = 220L
        const val FLIP_CYCLE_MS = 1_250L
    }

    init {
        setBackgroundColor(context.getColor(R.color.surface))
        contentDescription = context.getString(R.string.loading)
        addView(loader)
        addView(orbit)
        addView(caption, LayoutParams(-1, -2))
        drawPhase(0L)
    }

    fun play() {
        playing = true
        if (windowVisibility == VISIBLE) resumeClock()
    }

    private fun resumeClock() {
        if (!playing || visibleSince != null) return
        visibleSince = SystemClock.uptimeMillis()
        postOnAnimation(tick)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (!playing) return
        if (visibility == VISIBLE) resumeClock() else {
            visibleSince?.let { elapsedMillis += SystemClock.uptimeMillis() - it }
            visibleSince = null
            removeCallbacks(tick)
        }
    }

    override fun onDetachedFromWindow() {
        playing = false
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    private fun updateFrame() {
        val start = visibleSince ?: return
        val elapsed = elapsedMillis + (SystemClock.uptimeMillis() - start)
        if (elapsed >= LOADING_MS + LAUNCH_MS) {
            playing = false
            finished()
            return
        }
        drawPhase(elapsed)
        if (animateArtwork) postOnAnimation(tick) else {
            val nextStage = if (elapsed < LOADING_MS) LOADING_MS else LOADING_MS + LAUNCH_MS
            postDelayed(tick, nextStage - elapsed)
        }
    }

    private fun drawPhase(elapsed: Long) {
        val launchElapsed = (elapsed - LOADING_MS).coerceAtLeast(0L)
        val blend = when {
            elapsed < LOADING_MS -> 0f
            !animateArtwork -> 1f
            else -> (launchElapsed.toFloat() / CROSSFADE_MS).coerceAtMost(1f)
        }
        loader.alpha = 1f - blend
        orbit.alpha = blend
        caption.alpha = blend
        if (animateArtwork) {
            if (blend < 1f) loader.flipCycles = elapsed.toFloat() / FLIP_CYCLE_MS
            if (blend > 0f) orbit.flipCycles = launchElapsed.toFloat() / FLIP_CYCLE_MS
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        val orbitSize = minOf(context.dp(312), (width * 0.75f).toInt(), (height * 0.46f).toInt())
        orbit.layoutParams.width = orbitSize
        orbit.layoutParams.height = orbitSize
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        loader.layout(0, 0, width, height)
        val size = orbit.measuredWidth
        val left = (width - size) / 2
        val top = minOf((height * 0.43f).toInt() - size / 2,
            height - size - caption.measuredHeight - context.dp(32)).coerceAtLeast(0)
        orbit.layout(left, top, left + size, top + size)
        val captionTop = top + size + minOf(context.dp(36), height / 24)
        caption.layout(0, captionTop, width, captionTop + caption.measuredHeight)
    }
}

private class OrbitArtwork(context: Context, private val showRings: Boolean) : View(context) {
    private val icon = requireNotNull(AppCompatResources.getDrawable(context,
        if (showRings) R.drawable.travel_mark else R.drawable.loading_icon))
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val camera = Camera()
    private val projection = Matrix()
    private val lineColor = context.getColor(R.color.orbit_line)
    private val dotColor = context.getColor(R.color.accent)
    var flipCycles = 0f
        set(value) {
            field = value
            invalidate()
        }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val side = minOf(w, h)
        val iconWidth = if (showRings) (side * 0.233f).roundToInt() else minOf(context.dp(136), side / 3)
        val iconHeight = iconWidth * icon.intrinsicHeight / icon.intrinsicWidth
        icon.setBounds(0, 0, iconWidth, iconHeight)
        camera.setLocation(0f, 0f, -maxOf(8f, iconWidth / 12f))
    }

    override fun onDraw(canvas: Canvas) {
        canvas.save()
        canvas.translate(width / 2f, height / 2f)
        if (showRings) drawRings(canvas)
        // Ease both ends of the diagonal flip and land face-up before the next screen.
        val turn = (1.0 - cos(flipCycles * Math.PI * 2.0)).toFloat() * 90f
        if (!showRings) canvas.rotate(flipCycles * 180f)
        canvas.rotate(-45f)
        camera.save()
        camera.rotateY(turn)
        camera.getMatrix(projection)
        camera.restore()
        canvas.concat(projection)
        canvas.rotate(45f)
        canvas.translate(-icon.bounds.width() / 2f, -icon.bounds.height() / 2f)
        icon.draw(canvas)
        canvas.restore()
    }

    private fun drawRings(canvas: Canvas) {
        val radius = minOf(width, height) * 0.475f
        paint.color = lineColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = context.dp(1).toFloat()
        canvas.drawCircle(0f, 0f, radius, paint)
        canvas.drawCircle(0f, 0f, radius * 0.813f, paint)
        canvas.drawCircle(0f, 0f, radius * 0.625f, paint)
        paint.style = Paint.Style.FILL
        paint.color = dotColor
        // The launch clock advances one flip cycle every 1.25 seconds.
        drawDot(canvas, radius, radius, -117f + flipCycles * 75f)
        drawDot(canvas, radius * 0.813f, radius, -13f - flipCycles * 112.5f)
        drawDot(canvas, radius * 0.625f, radius, 68f + flipCycles * 150f)
    }

    private fun drawDot(canvas: Canvas, orbitRadius: Float, outerRadius: Float, angle: Float) {
        canvas.save()
        canvas.rotate(angle)
        canvas.drawCircle(orbitRadius, 0f, outerRadius * 0.042f, paint)
        canvas.restore()
    }
}
