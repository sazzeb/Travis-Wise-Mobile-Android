package com.sazzeb.tavelwisemobile.trips.builder

import android.os.Bundle

/** Shared by the editable search criteria for the lifetime of a search session. */
internal class SearchDraft(val state: Bundle) {
    var start: Long?
        get() = state.getLong("start").takeIf { state.containsKey("start") }
        set(value) { if (value == null) state.remove("start") else state.putLong("start", value) }
    var end: Long?
        get() = state.getLong("end").takeIf { state.containsKey("end") }
        set(value) { if (value == null) state.remove("end") else state.putLong("end", value) }

    var party: String
        get() = state.getString("party") ?: "Solo"
        set(value) = state.putString("party", value)
    var budgetEntry: String?
        get() = state.getString("budgetEntry")
        set(value) = state.putString("budgetEntry", value)

    fun selections(filter: TripFilter, section: String): Set<String> =
        state.getStringArrayList("${filter.name}/$section").orEmpty().toSet()

    fun setSelected(filter: TripFilter, section: String, option: String, checked: Boolean) {
        val current = selections(filter, section)
        val updated = if (checked) current + option else current - option
        state.putStringArrayList("${filter.name}/$section", ArrayList(updated))
    }

    fun count(field: PartyCount) = state.getInt(field.name, field.minimum)
    fun setCount(field: PartyCount, value: Int) = state.putInt(field.name, value.coerceAtLeast(field.minimum))
}

internal enum class PartyCount(val label: String, val minimum: Int) {
    ADULTS("Adults", 1), CHILDREN("Children / infants", 0), ROOMS("Rooms", 1)
}

internal enum class SearchStep(val screen: Int, val heading: String, val next: Int, val filter: TripFilter? = null) {
    DATES(11, "Dates & duration", 15),
    PARTY(15, "Travel party", 17),
    BUDGET(17, "Set a trip budget", 29),
    ACCOMMODATION(29, "Accommodation", 31, TripFilter.ACCOMMODATION),
    TRANSPORTATION(31, "Transportation", 59, TripFilter.TRANSPORTATION),
    ACTIVITY_TIMES(59, "Activity times", 39, TripFilter.ACTIVITY_TIMES),
    SHOPPING(39, "Shopping", 41, TripFilter.SHOPPING),
    CULTURE_HISTORY(41, "Culture & history", 43, TripFilter.CULTURE_HISTORY),
    ACTIVITIES_RECREATION(43, "Activities & recreation", 45, TripFilter.ACTIVITIES_RECREATION),
    FOOD_DRINK(45, "Food & drink", 47, TripFilter.FOOD_DRINK),
    EVENTS_NIGHTLIFE(47, "Events & nightlife", 49, TripFilter.EVENTS_NIGHTLIFE),
    NATURE_OUTDOORS(49, "Nature & outdoors", 51, TripFilter.NATURE_OUTDOORS),
    WELLNESS_RELAXATION(51, "Wellness & relaxation", 53, TripFilter.WELLNESS_RELAXATION),
    ACCESSIBILITY(53, "Accessibility", 55, TripFilter.ACCESSIBILITY),
    PRACTICAL_NEEDS(55, "Practical needs", 57, TripFilter.PRACTICAL_NEEDS),
    TRIP_STYLE(57, "Trip style", 61, TripFilter.TRIP_STYLE),
    SEARCH_RULES(61, "Set your must-haves", 67, TripFilter.SEARCH_RULES)
}
