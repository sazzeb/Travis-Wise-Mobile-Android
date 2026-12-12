package com.sazzeb.tavelwisemobile.account

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountSessionTest {
    private val session = AccountSession()

    @Test
    fun reopeningCurrentPageDoesNotAddABackStep() {
        session.open(AccountPage.EMAIL)
        session.open(AccountPage.CODE)
        session.open(AccountPage.CODE)
        session.goBack()
        assertEquals(AccountPage.EMAIL, session.page)
        session.goBack()
        session.goBack()
        assertNull(session.page)
    }

    @Test
    fun navigationDiscardsFormDraftsAndKeepsConfirmedIdentity() {
        session.open(AccountPage.EMAIL)
        session.email = "guest@example.com"
        session.traveler = "Guest"
        session.emailDraft = "unfinished"
        session.nameDraft = "unfinished"
        session.open(AccountPage.CREATE)
        assertNull(session.emailDraft)
        assertNull(session.nameDraft)

        session.emailDraft = "new draft"
        session.nameDraft = "another name"
        session.goBack()
        assertNull(session.emailDraft)
        assertNull(session.nameDraft)
        assertEquals("guest@example.com", session.email)
        assertEquals("Guest", session.traveler)
    }
}
