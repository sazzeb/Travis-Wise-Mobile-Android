package com.sazzeb.tavelwisemobile

import android.content.Context
import android.content.pm.PackageManager
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

internal object TravelWiseApi {
    private fun connection(context: Context, path: String): HttpURLConnection {
        val info = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        val base = requireNotNull(info.metaData.getString("travelwise.api.baseUrl"))
        return (URL("$base/$path").openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 15000
            instanceFollowRedirects = false
            useCaches = false
        }
    }

    fun auth(context: Context, endpoint: String, fields: org.json.JSONObject): org.json.JSONObject {
        val connection = connection(context, "api/v1/auth/$endpoint")
        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(fields.toString().toByteArray(Charsets.UTF_8)) }
            if (connection.responseCode !in 200..299) {
                val detail = connection.errorStream?.bufferedReader()?.use { reader ->
                    runCatching { org.json.JSONObject(reader.readText()).opt("detail") as? String }.getOrNull()
                }
                throw AuthError(detail ?: "Request failed (HTTP ${connection.responseCode}).")
            }
            return connection.inputStream.bufferedReader().use { org.json.JSONObject(it.readText()) }
        } finally { connection.disconnect() }
    }

    class AuthError(message: String) : IOException(message)

    fun isReady(context: Context): Boolean {
        val connection = connection(context, "health/ready")
        return try {
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.instanceFollowRedirects = false
            connection.responseCode == HttpURLConnection.HTTP_OK
        } catch (_: IOException) {
            false
        } finally {
            connection.disconnect()
        }
    }
}
