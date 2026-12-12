package com.sazzeb.tavelwisemobile

import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.DatePicker
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import android.widget.RadioButton
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.pressImeActionButton
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.platform.app.InstrumentationRegistry
import com.sazzeb.tavelwisemobile.trips.TripActivity
import com.sazzeb.tavelwisemobile.ui.components.EXTRA_DARK_MODE
import org.hamcrest.Matchers.not
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.allOf
import org.junit.Assert.assertTrue
import org.junit.Test

class TravelJourneyTest {
    @org.junit.Before fun establishSessionForTripScreens() {
        com.sazzeb.tavelwisemobile.account.TravelerSession.start("instrumentation-session", 600)
    }

    @Test fun localPasswordFormReceivesServerResponse() {
        org.junit.Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("localApi") == "true")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitText(scenario, "Go somewhere")
            tapForm("I already have an account")
            tapForm("Sign in with a password")
            onView(withHint(R.string.account_email_hint)).perform(replaceText("mobile-connectivity-check@example.com"))
            onView(allOf(isAssignableFrom(android.widget.EditText::class.java), withInputType(
                android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)))
                .perform(replaceText("local-connectivity-check"), androidx.test.espresso.action.ViewActions.closeSoftKeyboard())
            val submitted = SystemClock.uptimeMillis()
            tapForm("Sign in")
            onView(withContentDescription("Contacting Travel Wise"))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).check(matches(isDisplayed()))
            awaitText(scenario, "Invalid credentials")
            assertTrue(SystemClock.uptimeMillis() - submitted >= 5000)

        }
    }

    @Test fun emailSignInRequiresAnAddress() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitText(scenario, "Go somewhere")
            tapForm("I already have an account")
            tapForm("Continue with email")
            onView(withHint(R.string.account_email_sign_in_hint)).check(matches(withText("")))
            tapForm("Send code")
            onView(withHint(R.string.account_email_sign_in_hint)).check(matches(
                androidx.test.espresso.matcher.ViewMatchers.hasErrorText("Enter a valid email address")))

        }
    }

    @Test fun datesActionsReturnToSearchOrContinueToTravelParty() {
        ActivityScenario.launch(TripActivity::class.java).use { scenario ->
            fun awaitScreen(title: String) = await {
                var visible = false
                scenario.onActivity { visible = it.title == title }
                visible
            }
            fun openDates() {
                awaitScreen("Search Trip · Start here")
                onView(withText("Build a search")).perform(click())
                awaitScreen("Filters · All controls")
                onView(withText("Dates & duration")).perform(click())
                awaitScreen("Dates · Choose timing")
            }
            openDates()
            onView(withText("Search Trip")).perform(click())
            openDates()
            onView(withText("Start date")).perform(click())
            onView(isAssignableFrom(DatePicker::class.java)).check { picker, error ->
                if (error != null) throw error
                for (name in listOf("date_picker_header_year", "date_picker_header_date")) {
                    val id = picker.resources.getIdentifier(name, "id", "android")
                    val label = picker.findViewById<android.widget.TextView>(id)
                    assertTrue(label.currentTextColor == android.graphics.Color.WHITE)
                }
                val panel = picker.rootView.findViewById<View>(android.R.id.content)
                assertTrue("Dialog should fit the calendar", panel.width - picker.width <=
                    8 * picker.resources.displayMetrics.density)
            }
            onView(withId(android.R.id.button1)).perform(click())
            onView(withText("End date")).perform(click())
            onView(isAssignableFrom(DatePicker::class.java)).perform(object : ViewAction {
                override fun getConstraints() = isAssignableFrom(DatePicker::class.java)
                override fun getDescription() = "Select the fifteenth of next month"
                override fun perform(controller: UiController, view: View) {
                    val picker = view as DatePicker
                    val month = picker.month + 1
                    picker.updateDate(picker.year + month / 12, month % 12, 15)
                    controller.loopMainThreadUntilIdle()
                }
            })
            onView(withId(android.R.id.button1)).perform(click())
            onView(withContentDescription("Next month")).perform(scrollTo(), click())
            onView(withContentDescription("Previous month")).perform(click())
            onView(withText("Continue")).perform(click())
            awaitScreen("Travelers · Party and rooms")
            val children = onView(withContentDescription("Children / infants"))
            children.check(matches(not(isEnabled())))
            onView(withText("Family")).perform(scrollTo(), click())
            children.check(matches(isEnabled()))
            onView(withContentDescription("Adults")).perform(scrollTo(), replaceText("3"))
            onView(withContentDescription("Increase Adults")).perform(click())
            onView(withContentDescription("Adults")).check(matches(withText("4")))
            onView(withContentDescription("Increase Rooms")).perform(scrollTo(), click())
            onView(withContentDescription("Rooms")).check(matches(withText("2")))
            onView(withText("Continue")).perform(click())
            awaitScreen("Budget · $1,400")
            val amount = onView(withHint("Enter amount"))
            for (digit in "20100") onView(withText(digit.toString())).perform(scrollTo(), click())
            onView(withText(".")).perform(scrollTo(), click())
            onView(withText("5")).perform(click())
            onView(withText("$20,100.50")).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withContentDescription("Delete last digit")).perform(scrollTo(), click())
            amount.check(matches(withText("20100.")))
            amount.perform(replaceText("345.25"))
            onView(withText("$345.25")).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withContentDescription("Total spending ceiling")).perform(scrollTo(), click())
            amount.check(matches(not(withText("345.25"))))
            onView(withText("Continue")).perform(click())
            awaitScreen("Accommodation · Filter options")
        }
    }

    @Test fun buildSearchFiltersAllowIndependentSelectionsAcrossSteps() {
        ActivityScenario.launch(TripActivity::class.java).use { scenario ->
            fun awaitPage(title: String) = await {
                var visible = false
                scenario.onActivity { visible = it.title == title }
                visible
            }
            fun toggle(name: String) = onView(withText(name)).perform(scrollTo(), click())
            fun checked(name: String) = onView(withText(name)).check(matches(isChecked()))
            fun next() = onView(withText("Continue")).perform(click())
            awaitPage("Search Trip · Start here")
            onView(withText("Build a search")).perform(click())
            awaitPage("Filters · All controls")
            toggle("Accommodation")
            awaitPage("Accommodation · Filter options")
            toggle("Hotel")
            toggle("Apartment")
            checked("Hotel")
            checked("Apartment")
            next()
            awaitPage("Transportation · Filter options")
            toggle("Train")
            toggle("Walk")
            next()
            awaitPage("Activity times · Filter options")
            toggle("Morning · 09–12")
            toggle("Weekends")
            scenario.recreate()
            awaitPage("Activity times · Filter options")
            checked("Morning · 09–12")
            checked("Weekends")
            toggle("Weekends")
            onView(withText("Weekends")).check(matches(not(isChecked())))
            next()
            val interests = listOf(
                Triple("Shopping · Filter options", "Local markets", "Farmers markets"),
                Triple("Culture & history · Filter options", "UNESCO heritage", "Museums"),
                Triple("Activities & recreation · Filter options", "Hiking", "Cycling"),
                Triple("Food & drink · Filter options", "Local cuisine", "Street food"),
                Triple("Events & nightlife · Filter options", "Concerts", "Festivals"),
                Triple("Nature & outdoors · Filter options", "National parks", "Beaches"),
                Triple("Wellness & relaxation · Filter options", "Spas", "Thermal baths"),
                Triple("Accessibility · Filter options", "Step-free entrance", "Wheelchair-accessible route"),
                Triple("Practical needs · Filter options", "Children", "Infants"),
                Triple("Trip style · Filter options", "City break", "Beach escape"),
                Triple("Filters · Required versus preferred", "Within total trip budget", "Verified accessibility"),
            )
            for ((title, first, second) in interests) {
                awaitPage(title)
                toggle(first)
                toggle(second)
                checked(first)
                checked(second)
                next()
            }
            awaitPage("Review · $1,400 total · Hotel · Any time")
            pressBack()
            awaitPage("Filters · Required versus preferred")
            checked("Within total trip budget")
            onView(withText("Search Trip")).perform(click())
            awaitPage("Search Trip · Start here")
        }
    }

    @Test fun inviteContinuesToBalancesAndReturnsToFriends() {
        ActivityScenario.launch(TripActivity::class.java).use { scenario ->
            fun awaitPage(title: String) = await {
                var visible = false
                scenario.onActivity { visible = it.title == title }
                visible
            }
            awaitPage("Search Trip · Start here")
            onView(allOf(withText(R.string.tab_friends), isAssignableFrom(RadioButton::class.java))).perform(click())
            awaitPage("Friends / Travel with friends")
            onView(withText("Invite to this trip")).perform(click())
            awaitPage("Friends / Invite to Barcelona")
            val person = onView(withHint("Invite email or username"))
            person.perform(replaceText("maya@example.com"))
            onView(withText("Add")).perform(click())
            person.perform(replaceText("jo"), pressImeActionButton())
            onView(withText("maya@example.com")).check(matches(isDisplayed()))
            onView(withText("jo")).check(matches(isDisplayed()))
            onView(withText("Owner role")).perform(scrollTo(), click())
            onView(withText("Can suggest")).check(matches(not(isChecked())))
            scenario.recreate()
            awaitPage("Friends / Invite to Barcelona")
            onView(withText("Owner role")).check(matches(isChecked()))
            onView(withText("Continue")).perform(click())
            awaitPage("Friends / Group balances")
            onView(allOf(withText("Friends"), not(isAssignableFrom(RadioButton::class.java)))).perform(click())
            awaitPage("Friends / Travel with friends")
            onView(withText("Shared balances")).check(matches(isDisplayed()))
            for (removed in listOf("Who’s free?", "Activity poll", "Requests")) {
                onView(withText(removed)).check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist())
            }
        }
    }

    @Test fun tripLinksTabsAndBackHistorySurviveRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, TripActivity::class.java).putExtra(EXTRA_DARK_MODE, true)
        ActivityScenario.launch<TripActivity>(intent).use { scenario ->
            fun screen(expected: String) = await {
                var found = false
                scenario.onActivity { found = it.title == expected }
                found
            }
            screen("Search Trip · Start here")
            onView(withContentDescription(R.string.trip_search_action)).perform(click())
            screen("Search · Suggestions")
            pressBack()
            screen("Search Trip · Start here")
            onView(allOf(withText(R.string.tab_research), isAssignableFrom(RadioButton::class.java))).perform(click())
            screen("Travel Research · Example result sets")
            onView(withText("Barcelona, Spain")).perform(click())
            screen("Search results · 1–10")
            onView(withText("Barcelona")).perform(click())
            screen("Barcelona research · Hotel Atlas Barcelona")
            onView(withText("Save trip")).perform(click())
            screen("Plans / Save this trip")
            onView(withText("Save to Plans")).perform(click())
            screen("Plans / Barcelona itinerary")
            onView(allOf(withText(R.string.tab_wallets), isAssignableFrom(RadioButton::class.java))).perform(click())
            screen("Wallet / Trip wallet")
            onView(withText("Trip spending")).perform(scrollTo(), click())
            screen("Spending / Trip spending")
            scenario.recreate()
            screen("Spending / Trip spending")
            pressBack()
            screen("Wallet / Trip wallet")
            onView(allOf(withText(R.string.tab_wallets), isAssignableFrom(RadioButton::class.java)))
                .check(matches(isChecked()))
        }
    }

    @Test fun countrySearchSupportsSixRemovableSelections() {
        ActivityScenario.launch(TripActivity::class.java).use { scenario ->
            fun awaitScreen(title: String) = await {
                var found = false
                scenario.onActivity { found = it.title == title }
                found
            }
            awaitScreen("Search Trip · Start here")
            onView(withText("Browse continents")).perform(click())
            awaitScreen("Destination · Continent picker")
            val field = onView(withHint(R.string.country_search_hint))
            field.perform(click())
            onView(withText("Africa")).check(matches(isDisplayed()))
            onView(withText(R.string.search_your_interest)).check(matches(isDisplayed()))
            field.perform(replaceText("A"))
            onData(equalTo("Algeria")).check(matches(isDisplayed()))
            onData(equalTo("Argentina")).check(matches(isDisplayed()))
            field.perform(replaceText("zzzz"))
            onView(withText(R.string.country_search_empty)).check(matches(isDisplayed()))
            field.perform(replaceText("ar"))
            onData(equalTo("Argentina")).perform(click())
            onView(withContentDescription("Remove Argentina")).check(matches(isDisplayed()))
            onView(withText(R.string.back_to_destinations)).perform(click())
            onView(withContentDescription("Remove Argentina")).check(matches(isDisplayed()))
            onView(withContentDescription("South America")).perform(scrollTo(), click())
            onData(equalTo("Brazil")).perform(click())
            onData(equalTo("Chile")).perform(click())
            onView(withText(R.string.back_to_destinations)).perform(click())
            onView(withContentDescription("Remove Chile")).check(matches(isDisplayed()))
            onView(withText("Africa")).perform(click())
            onData(equalTo("Egypt")).perform(click())
            field.perform(replaceText("Can"))
            onData(equalTo("Canada")).perform(click())
            field.perform(replaceText(""))
            onData(equalTo("France")).perform(click())
            onData(equalTo("Ghana")).perform(click())
            field.check(matches(hasErrorText("You can select up to 6 countries. Remove one to choose another.")))
            scenario.recreate()
            awaitScreen("Destination · Continent picker")
            onView(withContentDescription("Remove Argentina")).perform(scrollTo(), click())
            onData(equalTo("Ghana")).perform(click())
            onView(withContentDescription("Remove Ghana")).check(matches(isDisplayed()))
            onView(withText(R.string.search_your_interest)).perform(click())
            awaitScreen("Search Trip · Start here")
        }
    }

    private fun awaitText(scenario: ActivityScenario<MainActivity>, text: String) = await {
        var shown = false
        scenario.onActivity { activity ->
            val found = ArrayList<View>()
            activity.window.decorView.findViewsWithText(found, text, View.FIND_VIEWS_WITH_TEXT)
            shown = found.any { it.isShown }
        }
        shown
    }

    private fun tapForm(text: String) = onView(withText(text)).perform(scrollTo(), click())

    private fun await(predicate: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 20_000
        while (!predicate() && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(50)
        assertTrue("Expected travel screen did not appear", predicate())
    }
}
