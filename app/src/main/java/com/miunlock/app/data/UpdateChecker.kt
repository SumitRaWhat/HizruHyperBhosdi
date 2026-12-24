package com.miunlock.app.data

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** Checks the fork's GitHub releases for a newer version. */
object UpdateChecker {
    private const val LATEST_URL =
        "https://api.github.com/repos/SumitRaWhat/HizruQuotaUnlock/releases/latest"

    data class Release(val tag: String, val url: String)

    /** Latest release, or null when there is none / network failed. */
    fun fetchLatest(): Release? = runCatching {
        val connection = URL(LATEST_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "HizruQuotaUnlock")
        if (connection.responseCode != 200) return null
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val tag = json.optString("tag_name").trim()
        if (tag.isBlank()) return null
        Release(tag, json.optString("html_url").trim())
    }.getOrNull()

    /** True when [tag] (e.g. "v1.7") is newer than [current] (e.g. "1.6"). */
    fun isNewer(tag: String, current: String): Boolean {
        fun parts(v: String) = v.trim().removePrefix("v").removePrefix("V")
            .split(".", "-", "_")
            .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val a = parts(tag)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
