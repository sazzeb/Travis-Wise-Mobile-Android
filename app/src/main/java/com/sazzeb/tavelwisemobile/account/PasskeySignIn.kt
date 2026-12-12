package com.sazzeb.tavelwisemobile.account

import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.json.JSONObject

internal fun AccountForm.signInWithPasskey() {
    submit("passkeys/login/start", JSONObject()) { challenge ->
        val option = GetPublicKeyCredentialOption(challenge.getJSONObject("publicKey").toString())
        findViewTreeLifecycleOwner()?.lifecycleScope?.launch {
            try {
                val response = CredentialManager.create(context).getCredential(context, GetCredentialRequest(listOf(option)))
                val credential = response.credential as? PublicKeyCredential ?: return@launch
                if (isAttachedToWindow) submit("passkeys/login/finish", JSONObject()
                    .put("token", challenge.getString("token"))
                    .put("credential", JSONObject(credential.authenticationResponseJson)), ::signedIn)
            } catch (_: GetCredentialException) {
                showFeedback("Passkey sign-in did not complete. Try again or continue with email.")
            }
        }
    }
}
