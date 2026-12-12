package com.sazzeb.tavelwisemobile.trips

import android.content.ActivityNotFoundException
import android.content.Intent
import com.sazzeb.tavelwisemobile.MainActivity
import com.sazzeb.tavelwisemobile.account.TravelerSession
import androidx.core.net.toUri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.os.BundleCompat
import androidx.lifecycle.lifecycleScope
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.friends.InviteDraft
import com.sazzeb.tavelwisemobile.trips.friends.TripInviteView
import com.sazzeb.tavelwisemobile.trips.builder.SearchDraft
import com.sazzeb.tavelwisemobile.trips.builder.SearchStep
import com.sazzeb.tavelwisemobile.trips.builder.SearchStepView
import com.sazzeb.tavelwisemobile.trips.data.TripAction
import com.sazzeb.tavelwisemobile.trips.data.TripCatalog
import com.sazzeb.tavelwisemobile.trips.ui.TripTabBar
import com.sazzeb.tavelwisemobile.trips.ui.TripViewport
import com.sazzeb.tavelwisemobile.ui.components.TravelActivity
import com.sazzeb.tavelwisemobile.ui.components.column
import com.sazzeb.tavelwisemobile.ui.motion.Direction
import com.sazzeb.tavelwisemobile.ui.motion.showPage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TripActivity : TravelActivity() {
    private val walletPrefs by lazy { getSharedPreferences("trip_wallet_barcelona", MODE_PRIVATE) }
    private val addedFunds get() = walletPrefs.getString("added", "0.00")!!.toBigDecimal()
    private lateinit var conversionDraft: Bundle
    private var fundsDraft = "100.00"
    private val catalog by lazy { TripCatalog(assets) }
    private lateinit var inviteDraft: InviteDraft
    private lateinit var searchDraft: SearchDraft
    private val history = mutableListOf<TripLocation>()
    private var current = TripLocation()
    private var viewport: TripViewport? = null
    private var screenJob: Job? = null
    private lateinit var container: FrameLayout
    private lateinit var tabs: TripTabBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        conversionDraft = savedInstanceState?.getBundle("conversion") ?: Bundle()
        fundsDraft = savedInstanceState?.getString("fundsDraft") ?: "100.00"
        inviteDraft = InviteDraft(savedInstanceState?.getBundle("inviteDraft") ?: Bundle())
        searchDraft = SearchDraft(savedInstanceState?.getBundle("searchDraft") ?: Bundle())
        container = FrameLayout(this).apply { setBackgroundColor(getColor(R.color.surface)) }
        tabs = TripTabBar(this, ::openTab)
        installRoot(column().apply {
            addView(container, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(tabs, LinearLayout.LayoutParams(-1, -2))
        })
        savedInstanceState?.let { state ->
            history.addAll(BundleCompat.getParcelableArrayList(state, "history", Bundle::class.java)
                .orEmpty().map(TripLocation::restore))
            state.getBundle("current")?.let { current = TripLocation.restore(it) }
        }
        onBackPressedDispatcher.addCallback(this) { back() }
        load(current, Direction.IMMEDIATE)
    }

    override fun onStart() {
        super.onStart()
        if (TravelerSession.accessToken == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun snapshot() = viewport?.let { current.copy(scroll = it.scrollPositions(), countryQuery = it.countryQuery,
        selectedCountries = it.selectedCountries, countrySearchStarted = it.countrySearchStarted, countryDirectory = it.countryDirectory) } ?: current

    private fun returnToSearchTrip() = returnToTab(TripTab.SEARCH)

    private fun returnToTab(tab: TripTab) {
        val index = history.indexOfLast { it.screen == tab.screen }
        if (index < 0) {
            openTab(tab)
        } else {
            val landing = history[index]
            history.subList(index, history.size).clear()
            load(landing, Direction.BACK)
        }
    }

    private fun openTab(tab: TripTab) {
        if (current.tab == tab && (current.screen == tab.screen || current.screen < 0)) return
        history.add(snapshot())
        load(TripLocation(tab.screen, tab, current.darkOverride), Direction.FADE)
    }

    private fun load(target: TripLocation, direction: Direction) {
        screenJob?.cancel()
        current = target
        viewport = null
        val dark = target.darkOverride ?: isNightMode
        tabs.show(target.tab, dark)
        screenJob = lifecycleScope.launch {
            try {
                val (id, design) = withContext(Dispatchers.IO) {
                    val index = if (target.screen < 0) catalog.start else target.screen
                    index to catalog.load(index, dark)
                }
                current = target.copy(screen = id)
                val step = SearchStep.values().firstOrNull { it.screen == id }
                val editor = when (id) {
                    662 -> CurrencyCalculatorView(this@TripActivity, conversionDraft, dark) { returnToTab(TripTab.WALLETS) }
                    657 -> {
                        val opening = when (history.lastOrNull()?.screen) {
                            655 -> "321.50"
                            656 -> "206.00"
                            else -> "221.50"
                        }.toBigDecimal()
                        AddFundsView(this@TripActivity, opening + addedFunds, fundsDraft, dark,
                            { fundsDraft = it }, { amount ->
                                walletPrefs.edit().putString("added", (addedFunds + amount).toPlainString()).apply()
                            }, { returnToTab(TripTab.WALLETS) })
                    }
                    TripInviteView.FORM, TripInviteView.REVIEW ->
                        TripInviteView(this@TripActivity, inviteDraft, id == TripInviteView.REVIEW) { screen ->
                            act(TripAction.Open(screen, null))
                        }
                    else -> step?.let { SearchStepView(this@TripActivity, it, searchDraft, ::act) }
                }
                val page = TripViewport(this@TripActivity, design, id == TripTab.SEARCH.screen, target.scroll, target.countryQuery,
                    target.selectedCountries, target.countrySearchStarted, target.countryDirectory, editor, addedFunds, ::returnToSearchTrip, ::act)
                viewport = page
                container.setBackgroundColor(design.background)
                updateBarAppearance(container, dark)
                container.showPage(page, direction)
                title = design.title
                design.timer?.let {
                    delay(it.delayMillis)
                    act(it.action)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.e("TripCatalog", "Loading trip screen ${target.screen}", failure)
                val retry = Button(this@TripActivity).apply {
                    setText(R.string.retry_trip)
                    setOnClickListener { load(target, Direction.FADE) }
                }
                container.removeAllViews()
                container.addView(retry, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
            }
        }
    }

    private fun act(action: TripAction) {
        if (viewport == null) return
        when (action) {
            is TripAction.Open -> {
                if (action.screen == current.screen && action.dark == null) return
                if (action.screen == 657) fundsDraft = "100.00"
                history.add(snapshot())
                load(TripLocation(action.screen, TripTab.forScreen(action.screen, current.tab),
                    action.dark ?: current.darkOverride), Direction.FORWARD)
            }
            TripAction.FriendsHome -> returnToTab(TripTab.FRIENDS)
            TripAction.SearchHome -> returnToSearchTrip()
            TripAction.Back -> back()
            is TripAction.Scroll -> viewport?.scrollToAnchor(action.anchor)
            is TripAction.OpenUrl -> openUrl(action.url)
        }
    }

    private fun openUrl(address: String) {
        val uri = address.toUri()
        if (uri.scheme != "https") return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    private fun back() {
        if (viewport?.showContinentGrid() == true) return
        val previous = history.removeLastOrNull()
        if (previous == null) finish() else load(previous, Direction.BACK)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBundle("conversion", conversionDraft)
        outState.putString("fundsDraft", fundsDraft)
        outState.putBundle("inviteDraft", inviteDraft.state)
        outState.putBundle("searchDraft", searchDraft.state)
        outState.putBundle("current", snapshot().save())
        outState.putParcelableArrayList("history", ArrayList(history.map(TripLocation::save)))
    }
}
