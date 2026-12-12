package com.sazzeb.tavelwisemobile

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.lifecycleScope
import com.sazzeb.tavelwisemobile.account.AccountForm
import com.sazzeb.tavelwisemobile.account.AccountPage
import com.sazzeb.tavelwisemobile.account.AccountSession
import com.sazzeb.tavelwisemobile.onboarding.LaunchAnimation
import com.sazzeb.tavelwisemobile.onboarding.OnboardingPage
import com.sazzeb.tavelwisemobile.onboarding.OnboardingStep
import com.sazzeb.tavelwisemobile.trips.TripActivity
import com.sazzeb.tavelwisemobile.ui.components.EXTRA_DARK_MODE
import com.sazzeb.tavelwisemobile.ui.components.TravelActivity
import com.sazzeb.tavelwisemobile.ui.motion.Direction
import com.sazzeb.tavelwisemobile.ui.motion.showPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : TravelActivity() {
    private val account by viewModels<AccountSession>()
    private var step = OnboardingStep.WELCOME
    private lateinit var container: FrameLayout
    private lateinit var photos: Map<OnboardingStep, Bitmap>
    private var launchFinished = false
    private val back = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (account.page != null) account.goBack()
            else step = OnboardingStep.entries[step.ordinal - 1]
            render(Direction.BACK)
        }
    }

    private val localNetworkPermission = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) checkServer()
        else android.widget.Toast.makeText(this,
            "Allow Nearby devices in app settings to connect to your local Travel Wise server.",
            android.widget.Toast.LENGTH_LONG).show()
    }

    private fun checkServer() = lifecycleScope.launch {
        val ready = withContext(Dispatchers.IO) { TravelWiseApi.isReady(applicationContext) }
        if (!ready) android.util.Log.w("TravelWiseApi", "API readiness check failed")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_TravelWise)
        super.onCreate(savedInstanceState)
        container = layoutInflater.inflate(R.layout.activity_main, findViewById<ViewGroup>(android.R.id.content), false) as FrameLayout
        installRoot(container)
        onBackPressedDispatcher.addCallback(this, back)
        savedInstanceState?.getString("step")?.let { step = OnboardingStep.valueOf(it) }
        savedInstanceState?.getBundle("account")?.let(account::restore)
        if (savedInstanceState == null) {
            val permission = "android.permission.ACCESS_LOCAL_NETWORK"
            val localBuild = applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
            if (localBuild && android.os.Build.VERSION.SDK_INT >= 37 &&
                checkSelfPermission(permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                localNetworkPermission.launch(permission)
            } else checkServer()
        }
        launchFinished = savedInstanceState != null
        if (!launchFinished) {
            val animation = LaunchAnimation(this) {
                launchFinished = true
                revealWhenReady(Direction.FADE)
            }
            container.addView(animation)
            animation.doOnPreDraw { animation.play() }
        }
        lifecycleScope.launch {
            photos = withContext(Dispatchers.IO) {
                OnboardingStep.entries.associateWith { BitmapFactory.decodeResource(resources, it.photo) }
            }
            revealWhenReady(if (savedInstanceState != null) Direction.IMMEDIATE else Direction.FADE)
        }
    }

    private fun revealWhenReady(direction: Direction) {
        if (launchFinished && ::photos.isInitialized) render(direction)
    }

    private fun render(direction: Direction) {
        currentFocus?.let { focus ->
            getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(focus.windowToken, 0)
            focus.clearFocus()
        }
        val page = if (account.page == null) {
            OnboardingPage(this, step, photos.getValue(step), ::showStep,
                { enterAccount(DESTINATION_GET_STARTED) },
                { enterAccount(DESTINATION_SIGN_IN) })
        } else {
            AccountForm(this, account, ::openAccountPage, back::handleOnBackPressed, ::openTrips)
        }
        container.showPage(page, direction)
        back.isEnabled = account.page != null || step != OnboardingStep.WELCOME
    }

    private fun showStep(next: OnboardingStep) {
        val direction = if (next.ordinal < step.ordinal) Direction.BACK else Direction.FORWARD
        step = next
        render(direction)
    }

    private fun openAccountPage(page: AccountPage) {
        account.open(page)
        render(Direction.FORWARD)
    }

    private fun enterAccount(destination: String) {
        if (callingActivity != null) {
            setResult(RESULT_OK, Intent().putExtra(EXTRA_DESTINATION, destination))
            finish()
        } else openAccountPage(AccountPage.OPTIONS)
    }

    private fun openTrips() {
        if (com.sazzeb.tavelwisemobile.account.TravelerSession.accessToken == null) return
        startActivity(Intent(this, TripActivity::class.java).apply {
            if (this@MainActivity.intent.hasExtra(EXTRA_DARK_MODE)) {
                putExtra(EXTRA_DARK_MODE, this@MainActivity.intent.getBooleanExtra(EXTRA_DARK_MODE, false))
            }
        })
        finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("step", step.name)
        outState.putBundle("account", account.save())
    }

    companion object {
        // Keep the activity-result contract used by callers of the Spark reference.
        const val EXTRA_DESTINATION = "com.sazzeb.sparks.DESTINATION"
        const val DESTINATION_SIGN_IN = "sign_in"
        const val DESTINATION_GET_STARTED = "get_started"
    }
}
