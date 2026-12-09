package com.sazzeb.tavelwisemobile.onboarding

import android.content.Context
import android.graphics.Bitmap
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Space
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.ui.components.*
import kotlin.math.roundToInt

internal enum class OnboardingStep(val title: Int, val body: Int, val photo: Int, val description: Int) {
    WELCOME(R.string.welcome_title, R.string.welcome_body, R.drawable.onboarding_hikers, R.string.hikers_description),
    COMPANIONS(R.string.companions_title, R.string.companions_body, R.drawable.onboarding_canal, R.string.canal_description),
    PLAN(R.string.plan_title, R.string.plan_body, R.drawable.onboarding_lake, R.string.lake_description)
}

internal class OnboardingPage(
    context: Context,
    private val step: OnboardingStep,
    photo: Bitmap,
    private val navigate: (OnboardingStep) -> Unit,
    complete: () -> Unit,
    signIn: () -> Unit
) : ScrollView(context) {
    init {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        val content = context.column()
        addView(content)
        with(context) {
            content.setPadding(dp(24), dp(12), dp(24), dp(12))
            content.addView(header(), row())
            val hero = HeroImage(context).apply {
                setImageBitmap(photo)
                contentDescription = getString(step.description)
            }
            content.addView(hero, row(20))
            content.addView(progress(), row(24))
            val title = label(getString(step.title), 36, R.color.ink, true).apply {
                minLines = 2
                letterSpacing = -0.025f
                ViewCompat.setAccessibilityHeading(this, true)
            }
            content.addView(title, row(24))
            content.addView(label(getString(step.body), 15, R.color.muted), row(12))
            content.flexibleSpace(24)
            val last = step == OnboardingStep.PLAN
            content.addView(actionButton(getString(if (last) R.string.start else R.string.launch_continue),
                R.color.accent, android.R.color.white) {
                if (last) complete() else navigate(OnboardingStep.entries[step.ordinal + 1])
            }, row())
            content.addView(actionButton(getString(R.string.account), R.color.secondary, R.color.link,
                onClick = signIn), row(12))
        }
    }

    private fun header() = with(context) {
        LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
            if (step != OnboardingStep.WELCOME) {
                val back = actionButton(getString(R.string.back_arrow), R.color.tint, R.color.link) {
                    navigate(OnboardingStep.entries[step.ordinal - 1])
                }
                back.contentDescription = getString(R.string.launch_back)
                addView(back, dp(48), dp(48))
            }
            if (step != OnboardingStep.PLAN) {
                addView(Space(context), LinearLayout.LayoutParams(0, 1, 1f))
                addView(actionButton(getString(R.string.launch_skip), R.color.surface, R.color.link) {
                    navigate(OnboardingStep.PLAN)
                })
            }
        }
    }

    private fun progress() = with(context) {
        LinearLayout(this).apply {
            contentDescription = getString(R.string.launch_progress, step.ordinal + 1, OnboardingStep.entries.size)
            for (item in OnboardingStep.entries) {
                val segment = View(context)
                segment.background = roundedSurface(if (item == step) R.color.accent else R.color.orbit_line, 2)
                addView(segment, LinearLayout.LayoutParams(dp(20), dp(4)).apply { marginEnd = dp(4) })
            }
        }
    }
}

private class HeroImage(context: Context) : AppCompatImageView(context) {
    init {
        scaleType = ScaleType.CENTER_CROP
        background = context.roundedSurface(R.color.surface, 24)
        clipToOutline = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = (MeasureSpec.getSize(widthMeasureSpec) * 214f / 209f).roundToInt()
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(minOf(height, context.dp(420)), MeasureSpec.EXACTLY))
    }
}
