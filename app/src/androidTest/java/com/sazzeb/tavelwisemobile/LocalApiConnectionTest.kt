package com.sazzeb.tavelwisemobile

import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Test

class LocalApiConnectionTest {
    @Test fun localServerAcceptsRequestsFromTheApp() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("localApi") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(TravelWiseApi.isReady(context))
        try {
            TravelWiseApi.auth(context, "password/login", JSONObject())
            fail("Missing credentials should fail validation")
        } catch (error: TravelWiseApi.AuthError) {
            assertTrue(error.message.orEmpty().contains("422"))
        }
    }
}
