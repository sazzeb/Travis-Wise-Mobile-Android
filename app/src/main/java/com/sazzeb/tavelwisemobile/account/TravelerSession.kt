package com.sazzeb.tavelwisemobile.account

import android.os.SystemClock

/** The bearer credential stays in process memory and expires with the server session. */
internal object TravelerSession {
    private var token: String? = null
    private var expiresAt = 0L
    val accessToken: String? get() = token.takeIf { SystemClock.elapsedRealtime() < expiresAt }

    fun start(value: String, lifetimeSeconds: Long) {
        token = value
        expiresAt = SystemClock.elapsedRealtime() + lifetimeSeconds * 1000
    }
}
