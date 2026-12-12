package com.sazzeb.tavelwisemobile.account

import android.os.Bundle
import androidx.lifecycle.ViewModel

internal enum class AccountPage {
    OPTIONS, HELP, EMAIL, CODE, PASSWORD, CREATE
}

/** Navigation and non-secret account drafts survive recreation. */
internal class AccountSession : ViewModel() {
    private val history = mutableListOf<AccountPage>()
    val page: AccountPage? get() = history.lastOrNull()
    var email = ""
    var traveler = DEFAULT_NAME
    var emailDraft: String? = null
    var nameDraft: String? = null
    var challengeId: String? = null
    // Needed only to repeat a pending password signup. Never write credentials to a Bundle.
    var pendingSignup: org.json.JSONObject? = null
    val verifyingSignup get() = history.dropLast(1).lastOrNull() == AccountPage.CREATE

    fun open(next: AccountPage) {
        if (next != AccountPage.CODE) pendingSignup = null
        if (next != page) history.add(next)
        clearDrafts()
    }

    fun goBack() {
        pendingSignup = null
        if (history.isNotEmpty()) history.removeAt(history.lastIndex)
        clearDrafts()
    }

    private fun clearDrafts() {
        emailDraft = null
        nameDraft = null
    }

    fun save() = Bundle().apply {
        putStringArrayList("pages", ArrayList(history.map { it.name }))
        putString("challengeId", challengeId)
        putString("email", email)
        putString("name", traveler)
        putString("emailDraft", emailDraft)
        putString("nameDraft", nameDraft)
    }

    fun restore(state: Bundle) {
        history.clear()
        history.addAll(state.getStringArrayList("pages").orEmpty().mapNotNull { name -> AccountPage.entries.find { it.name == name } })
        challengeId = state.getString("challengeId")
        email = state.getString("email").orEmpty()
        traveler = state.getString("name") ?: DEFAULT_NAME
        emailDraft = state.getString("emailDraft")
        nameDraft = state.getString("nameDraft")
    }

    companion object {
        const val DEFAULT_NAME = "Sample traveler"
    }
}
