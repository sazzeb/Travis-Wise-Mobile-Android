package com.sazzeb.tavelwisemobile.trips

import android.os.Bundle
import com.sazzeb.tavelwisemobile.R

internal enum class TripTab(val screen: Int, val label: Int, val icon: Int) {
    SEARCH(0, R.string.tab_search, R.drawable.ic_tab_search),
    RESEARCH(389, R.string.tab_research, R.drawable.ic_tab_research),
    FRIENDS(761, R.string.tab_friends, R.drawable.ic_tab_friends),
    WALLETS(654, R.string.tab_wallets, R.drawable.ic_tab_wallet),
    PROFILE(738, R.string.tab_profile, R.drawable.ic_tab_profile);

    companion object {
        /** Shared tools inherit the tab that opened them. These ranges are IDs in catalog.json. */
        fun forScreen(id: Int, origin: TripTab) = when (id) {
            in 0..387 -> SEARCH
            in 388..653 -> RESEARCH
            in 654..711 -> WALLETS
            in 738..751 -> PROFILE
            in 761..776 -> FRIENDS
            else -> origin
        }
    }
}

internal data class TripLocation(
    val screen: Int = -1,
    val tab: TripTab = TripTab.SEARCH,
    val darkOverride: Boolean? = null,
    val scroll: Map<String, Int> = emptyMap(),
    val countryQuery: String = "",
    val selectedCountries: List<String> = emptyList(),
    val countrySearchStarted: Boolean = false,
    val countryDirectory: Int? = null
) {
    fun save() = Bundle().apply {
        putInt("screen", screen)
        putString("countryQuery", countryQuery)
        countryDirectory?.let { putInt("countryDirectory", it) }
        putBoolean("countrySearchStarted", countrySearchStarted)
        putStringArrayList("selectedCountries", ArrayList(selectedCountries))
        putString("tab", tab.name)
        darkOverride?.let { putBoolean("dark", it) }
        putBundle("scroll", Bundle().apply { scroll.forEach { (key, value) -> putInt(key, value) } })
    }

    companion object {
        fun restore(state: Bundle): TripLocation {
            val scroll = state.getBundle("scroll")
            return TripLocation(state.getInt("screen"), TripTab.valueOf(requireNotNull(state.getString("tab"))),
                if (state.containsKey("dark")) state.getBoolean("dark") else null,
                scroll?.keySet()?.associateWith(scroll::getInt).orEmpty(), state.getString("countryQuery").orEmpty(),
                state.getStringArrayList("selectedCountries").orEmpty(), state.getBoolean("countrySearchStarted"),
                if (state.containsKey("countryDirectory")) state.getInt("countryDirectory") else null)
        }
    }
}
