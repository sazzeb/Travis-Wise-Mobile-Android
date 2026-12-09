package com.sazzeb.tavelwisemobile.account

import android.os.Bundle
import androidx.lifecycle.ViewModel

internal enum class AccountPage {
    OPTIONS, EMAIL, CODE, PASSKEY, APPLE, HELP, FOUND, PASSWORD, CREATE, FORGOT, SENT, NEW_PASSWORD, UPDATED
}

/** Demo credentials live in memory. Only the route, non-secret drafts and feedback are saved. */
internal class AccountSession : ViewModel() {
    private val history = mutableListOf<AccountPage>()
    val page: AccountPage? get() = history.lastOrNull()
    var email = ""
    var traveler = DEFAULT_NAME
    var emailDraft: String? = null
    var nameDraft: String? = null
    var samplePassword = SAMPLE_PASSWORD
    var expiredCode = false
    var incorrectPassword = false

    fun open(next: AccountPage) {
        if (next != page) history.add(next)
        clearDrafts()
    }

    fun goBack() {
        if (history.isNotEmpty()) history.removeAt(history.lastIndex)
        clearDrafts()
    }

    private fun clearDrafts() {
        emailDraft = null
        nameDraft = null
    }

    fun save() = Bundle().apply {
        putStringArrayList("pages", ArrayList(history.map { it.name }))
        putString("email", email)
        putString("name", traveler)
        putString("emailDraft", emailDraft)
        putString("nameDraft", nameDraft)
        putBoolean("expired", expiredCode)
        putBoolean("incorrect", incorrectPassword)
    }

    fun restore(state: Bundle) {
        history.clear()
        history.addAll(state.getStringArrayList("pages").orEmpty().map(AccountPage::valueOf))
        email = state.getString("email").orEmpty()
        traveler = state.getString("name") ?: DEFAULT_NAME
        emailDraft = state.getString("emailDraft")
        nameDraft = state.getString("nameDraft")
        expiredCode = state.getBoolean("expired")
        incorrectPassword = state.getBoolean("incorrect")
    }

    companion object {
        const val DEFAULT_NAME = "Sample traveler"
        const val SAMPLE_EMAIL = "traveler@example.com"
        const val SAMPLE_PASSWORD = "TravelWise1"
    }
}
