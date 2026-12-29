package com.mrcheeku.passgen

import android.content.Context
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class RemoteAppConfig(
    val latestVersion: String,
    val minimumSupportedVersion: String,
    val maintenanceMode: Boolean,
    val announcementTitle: String?,
    val announcementMessage: String?,
    val updateUrl: String?,
    val privacyPolicyUrl: String?
) {
    companion object {
        private const val PREFS = "passgen_remote_config"
        private const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L

        fun load(context: Context): RemoteAppConfig? {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            if (now - prefs.getLong("fetched_at", 0L) < CACHE_TTL_MS) {
                return cached(prefs)
            }
            // Throttle failed attempts too, so an offline device does not retry on every launch.
            prefs.edit().putLong("fetched_at", now).apply()

            var connection: HttpURLConnection? = null
            return try {
                connection = (URL(
                    "${BuildConfig.SUPABASE_URL}/rest/v1/app_public_config?select=latest_version,minimum_supported_version,maintenance_mode,announcement_title,announcement_message,update_url,privacy_policy_url&singleton=eq.true"
                ).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_PUBLISHABLE_KEY}")
                    setRequestProperty("Accept", "application/json")
                }
                if (connection.responseCode !in 200..299) return cached(prefs)
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val row = JSONArray(body).optJSONObject(0) ?: return cached(prefs)
                prefs.edit()
                    .putString("latest_version", row.optString("latest_version", "1.0.2"))
                    .putString("minimum_supported_version", row.optString("minimum_supported_version", "1.0.2"))
                    .putBoolean("maintenance_mode", row.optBoolean("maintenance_mode", false))
                    .putString("announcement_title", row.optString("announcement_title").takeIf { it.isNotBlank() && it != "null" })
                    .putString("announcement_message", row.optString("announcement_message").takeIf { it.isNotBlank() && it != "null" })
                    .putString("update_url", row.optString("update_url").takeIf { it.isNotBlank() && it != "null" })
                    .putString("privacy_policy_url", row.optString("privacy_policy_url").takeIf { it.isNotBlank() && it != "null" })
                    .apply()
                cached(prefs)
            } catch (_: Exception) {
                cached(prefs)
            } finally {
                connection?.disconnect()
            }
        }

        private fun cached(prefs: android.content.SharedPreferences): RemoteAppConfig? {
            if (!prefs.contains("latest_version")) return null
            return RemoteAppConfig(
                latestVersion = prefs.getString("latest_version", "1.0.2") ?: "1.0.2",
                minimumSupportedVersion = prefs.getString("minimum_supported_version", "1.0.2") ?: "1.0.2",
                maintenanceMode = prefs.getBoolean("maintenance_mode", false),
                announcementTitle = prefs.getString("announcement_title", null),
                announcementMessage = prefs.getString("announcement_message", null),
                updateUrl = prefs.getString("update_url", null),
                privacyPolicyUrl = prefs.getString("privacy_policy_url", null)
            )
        }
    }
}
