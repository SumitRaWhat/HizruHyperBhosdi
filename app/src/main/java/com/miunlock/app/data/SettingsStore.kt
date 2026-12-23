package com.miunlock.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.miunlock.app.domain.AccountVerdict
import com.miunlock.app.domain.AttemptRecord
import com.miunlock.app.domain.SavedAccount
import org.json.JSONArray
import org.json.JSONObject
import com.miunlock.app.domain.AppearanceTheme
import com.miunlock.app.domain.FontSize
import com.miunlock.app.domain.ThemeMode
import com.miunlock.app.domain.Credentials
import com.miunlock.app.domain.ProxySettings
import com.miunlock.app.domain.ProxyType
import com.miunlock.app.domain.SubmitTiming
import com.miunlock.app.domain.TimingFormula
import com.miunlock.app.domain.UserSettings
import com.miunlock.app.domain.defaultLanguage
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("mi_unlock_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val token = stringPreferencesKey("service_token")
        val deviceId = stringPreferencesKey("device_id")
        val versionName = stringPreferencesKey("version_name")
        val versionCode = intPreferencesKey("version_code")
        val userId = stringPreferencesKey("account_user_id")
        val delayMs = intPreferencesKey("delay_ms")
        val proxyType = stringPreferencesKey("proxy_type")
        val proxyHost = stringPreferencesKey("proxy_host")
        val proxyPort = intPreferencesKey("proxy_port")
        val proxyUsername = stringPreferencesKey("proxy_username")
        val proxyPassword = stringPreferencesKey("proxy_password")
        val httpProxyHost = stringPreferencesKey("http_proxy_host")
        val httpProxyPort = intPreferencesKey("http_proxy_port")
        val httpProxyUsername = stringPreferencesKey("http_proxy_username")
        val httpProxyPassword = stringPreferencesKey("http_proxy_password")
        val autoResume = booleanPreferencesKey("auto_resume")
        val vibration = booleanPreferencesKey("vibration")
        val statusNotifications = booleanPreferencesKey("status_notifications")
        val language = stringPreferencesKey("language")
        val hideRetryLaterHint = booleanPreferencesKey("hide_retry_later_hint")
        val wasRunning = booleanPreferencesKey("was_running")
        val delayVersion = intPreferencesKey("delay_version")
        val timingFormula = stringPreferencesKey("timing_formula")
        val autoAdvance = booleanPreferencesKey("auto_advance")
        val theme = stringPreferencesKey("appearance_theme")
        val fontSize = stringPreferencesKey("font_size")
        val quotaReminder = booleanPreferencesKey("quota_reminder")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val themeMode = stringPreferencesKey("theme_mode")
        val autoRetryNextDay = booleanPreferencesKey("auto_retry_next_day")
        val nextRetryEpochMs = longPreferencesKey("next_retry_epoch_ms")
        val accountVerdict = stringPreferencesKey("account_verdict")
        val accountStatusMessage = stringPreferencesKey("account_status_message")
        val accountDeadline = stringPreferencesKey("account_deadline")
        val accountDeadlineEpochMs = longPreferencesKey("account_deadline_epoch_ms")
        val accountStatusCheckedAt = longPreferencesKey("account_status_checked_at")
        val accountStatusUserId = stringPreferencesKey("account_status_user_id")
        val accountStateCode = intPreferencesKey("account_state_code")
        val accountIsPass = intPreferencesKey("account_is_pass")
        val accountButtonState = intPreferencesKey("account_button_state")
        val bindTimeEpochMs = longPreferencesKey("bind_time_epoch_ms")
        val waitDays = intPreferencesKey("wait_days")
        val profileName = stringPreferencesKey("profile_name")
        val profileAvatarUrl = stringPreferencesKey("profile_avatar_url")
        val profileUserId = stringPreferencesKey("profile_user_id")
        val profileNameOverride = stringPreferencesKey("profile_name_override")
        val profileAvatarOverride = stringPreferencesKey("profile_avatar_override")
        val profileTelegramUsername = stringPreferencesKey("profile_telegram_username")
        val savedAccounts = stringPreferencesKey("saved_accounts")
        val attemptHistory = stringPreferencesKey("attempt_history")
        val backupChecklist = stringPreferencesKey("backup_checklist")
        val lastUpdateCheckMs = longPreferencesKey("last_update_check_ms")
        val latestReleaseTag = stringPreferencesKey("latest_release_tag")
        val latestReleaseUrl = stringPreferencesKey("latest_release_url")
        val updateStatusMessage = stringPreferencesKey("update_status_message")
    }

    private fun defaultDelay(formula: TimingFormula): Int =
        if (formula == TimingFormula.LEGACY) SubmitTiming.LEGACY_DEFAULT_ADVANCE_MS
        else SubmitTiming.NEW_DEFAULT_ADVANCE_MS

    val settings: Flow<UserSettings> = context.dataStore.data
        .catch { error ->
            // A corrupted settings file must not crash the app on the
            // splash screen; fall back to defaults instead.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { p ->
        val proxyType = runCatching { ProxyType.valueOf(p[Keys.proxyType] ?: ProxyType.NONE.name) }
            .getOrDefault(ProxyType.NONE)
        val timingFormula = runCatching {
            TimingFormula.valueOf(p[Keys.timingFormula] ?: TimingFormula.LEGACY.name)
        }.getOrDefault(TimingFormula.LEGACY)
        val legacyProxy = ProxySettings(
            type = proxyType,
            host = p[Keys.proxyHost].orEmpty(),
            port = p[Keys.proxyPort] ?: 0,
            username = p[Keys.proxyUsername].orEmpty(),
            password = p[Keys.proxyPassword].orEmpty(),
        )
        UserSettings(
            credentials = Credentials(
                serviceToken = p[Keys.token].orEmpty(),
                deviceId = p[Keys.deviceId].orEmpty(),
                versionName = p[Keys.versionName] ?: "5.4.11",
                versionCode = p[Keys.versionCode] ?: 500411,
                userId = p[Keys.userId].orEmpty(),
            ),
            // Значение прошлой формулы сбрасываем только при миграции старого
            // хранилища; выбор формулы теперь явный и живёт в timing_formula.
            delayMs = (if ((p[Keys.delayVersion] ?: 0) >= 2) p[Keys.delayMs] ?: defaultDelay(timingFormula)
            else defaultDelay(timingFormula)).coerceIn(0, 10_000),
            timingFormula = timingFormula,
            autoAdvance = p[Keys.autoAdvance] ?: true,
            proxyType = proxyType,
            httpProxy = ProxySettings(
                type = ProxyType.HTTP,
                host = p[Keys.httpProxyHost] ?: if (proxyType == ProxyType.HTTP) legacyProxy.host else "",
                port = p[Keys.httpProxyPort] ?: if (proxyType == ProxyType.HTTP) legacyProxy.port else 0,
                username = p[Keys.httpProxyUsername] ?: if (proxyType == ProxyType.HTTP) legacyProxy.username else "",
                password = p[Keys.httpProxyPassword] ?: if (proxyType == ProxyType.HTTP) legacyProxy.password else "",
            ),
            autoResume = p[Keys.autoResume] ?: false,
            vibration = p[Keys.vibration] ?: true,
            statusNotifications = p[Keys.statusNotifications] ?: true,
            language = p[Keys.language] ?: defaultLanguage(),
            hideRetryLaterHint = p[Keys.hideRetryLaterHint] ?: false,
            // No stored choice (fresh install) defaults to M3 Expressive;
            // a stored choice is always respected. Unknown/removed theme
            // names (e.g. the old Liquid Glass) fall back to M3 Expressive.
            theme = runCatching {
                AppearanceTheme.valueOf(p[Keys.theme] ?: AppearanceTheme.M3_EXPRESSIVE.name)
            }.getOrDefault(AppearanceTheme.M3_EXPRESSIVE),
            fontSize = runCatching {
                FontSize.valueOf(p[Keys.fontSize] ?: FontSize.DEFAULT.name)
            }.getOrDefault(FontSize.DEFAULT),
            quotaReminder = p[Keys.quotaReminder] ?: true,
            dynamicColor = p[Keys.dynamicColor] ?: false,
            themeMode = runCatching {
                ThemeMode.valueOf(p[Keys.themeMode] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            autoRetryNextDay = p[Keys.autoRetryNextDay] ?: false,
            nextRetryEpochMs = p[Keys.nextRetryEpochMs] ?: 0L,
            accountVerdict = runCatching {
                AccountVerdict.valueOf(p[Keys.accountVerdict] ?: AccountVerdict.UNKNOWN.name)
            }.getOrDefault(AccountVerdict.UNKNOWN),
            accountStatusMessage = p[Keys.accountStatusMessage].orEmpty(),
            accountDeadline = p[Keys.accountDeadline].orEmpty(),
            accountDeadlineEpochMs = p[Keys.accountDeadlineEpochMs] ?: 0L,
            accountStatusCheckedAt = p[Keys.accountStatusCheckedAt] ?: 0L,
            accountStatusUserId = p[Keys.accountStatusUserId].orEmpty(),
            accountStateCode = p[Keys.accountStateCode] ?: -1,
            accountIsPass = p[Keys.accountIsPass] ?: -1,
            accountButtonState = p[Keys.accountButtonState] ?: -1,
            bindTimeEpochMs = p[Keys.bindTimeEpochMs] ?: 0L,
            waitDays = p[Keys.waitDays] ?: 7,
            profileName = p[Keys.profileName].orEmpty(),
            profileAvatarUrl = p[Keys.profileAvatarUrl].orEmpty(),
            profileUserId = p[Keys.profileUserId].orEmpty(),
            profileNameOverride = p[Keys.profileNameOverride].orEmpty(),
            profileAvatarOverride = p[Keys.profileAvatarOverride].orEmpty(),
            profileTelegramUsername = p[Keys.profileTelegramUsername].orEmpty(),
            savedAccounts = decodeAccounts(p[Keys.savedAccounts].orEmpty()),
            attemptHistory = decodeAttempts(p[Keys.attemptHistory].orEmpty()),
            backupChecklist = p[Keys.backupChecklist].orEmpty(),
            lastUpdateCheckMs = p[Keys.lastUpdateCheckMs] ?: 0L,
            latestReleaseTag = p[Keys.latestReleaseTag].orEmpty(),
            latestReleaseUrl = p[Keys.latestReleaseUrl].orEmpty(),
            updateStatusMessage = p[Keys.updateStatusMessage].orEmpty(),
        )
    }

    suspend fun current() = settings.first()

    suspend fun save(settings: UserSettings) {
        val synced = syncActiveAccount(settings)
        context.dataStore.edit { p ->
            p[Keys.token] = synced.credentials.serviceToken.trim()
            p[Keys.deviceId] = synced.credentials.deviceId.trim()
            p[Keys.versionName] = synced.credentials.versionName
            p[Keys.versionCode] = synced.credentials.versionCode
            p[Keys.userId] = synced.credentials.userId
            p[Keys.delayMs] = synced.delayMs.coerceIn(0, 10_000)
            p[Keys.delayVersion] = 2
            p[Keys.timingFormula] = synced.timingFormula.name
            p[Keys.autoAdvance] = synced.autoAdvance
            p[Keys.proxyType] = synced.proxyType.name
            p[Keys.httpProxyHost] = synced.httpProxy.host.trim()
            p[Keys.httpProxyPort] = synced.httpProxy.port.coerceIn(0, 65535)
            p[Keys.httpProxyUsername] = synced.httpProxy.username.trim()
            p[Keys.httpProxyPassword] = synced.httpProxy.password
            p[Keys.autoResume] = synced.autoResume
            p[Keys.vibration] = synced.vibration
            p[Keys.statusNotifications] = synced.statusNotifications
            p[Keys.language] = synced.language
            p[Keys.hideRetryLaterHint] = synced.hideRetryLaterHint
            p[Keys.theme] = synced.theme.name
            p[Keys.fontSize] = synced.fontSize.name
            p[Keys.quotaReminder] = synced.quotaReminder
            p[Keys.dynamicColor] = synced.dynamicColor
            p[Keys.themeMode] = synced.themeMode.name
            p[Keys.autoRetryNextDay] = synced.autoRetryNextDay
            p[Keys.nextRetryEpochMs] = synced.nextRetryEpochMs
            p[Keys.accountVerdict] = synced.accountVerdict.name
            p[Keys.accountStatusMessage] = synced.accountStatusMessage
            p[Keys.accountDeadline] = synced.accountDeadline
            p[Keys.accountDeadlineEpochMs] = synced.accountDeadlineEpochMs
            p[Keys.accountStatusCheckedAt] = synced.accountStatusCheckedAt
            p[Keys.accountStatusUserId] = synced.accountStatusUserId
            p[Keys.accountStateCode] = synced.accountStateCode
            p[Keys.accountIsPass] = synced.accountIsPass
            p[Keys.accountButtonState] = synced.accountButtonState
            p[Keys.bindTimeEpochMs] = synced.bindTimeEpochMs
            p[Keys.waitDays] = synced.waitDays
            p[Keys.profileName] = synced.profileName
            p[Keys.profileAvatarUrl] = synced.profileAvatarUrl
            p[Keys.profileUserId] = synced.profileUserId
            p[Keys.profileNameOverride] = synced.profileNameOverride
            p[Keys.profileAvatarOverride] = synced.profileAvatarOverride
            p[Keys.profileTelegramUsername] = synced.profileTelegramUsername
            p[Keys.savedAccounts] = encodeAccounts(synced.savedAccounts)
            p[Keys.attemptHistory] = encodeAttempts(synced.attemptHistory)
            p[Keys.backupChecklist] = synced.backupChecklist
            p[Keys.lastUpdateCheckMs] = synced.lastUpdateCheckMs
            p[Keys.latestReleaseTag] = synced.latestReleaseTag
            p[Keys.latestReleaseUrl] = synced.latestReleaseUrl
            p[Keys.updateStatusMessage] = synced.updateStatusMessage
        }
    }

    /**
     * Keeps the active credentials mirrored in the saved-accounts list
     * (max 3), so signing in anywhere makes the account switchable.
     * Tokens are only ever written to DataStore, never logged.
     */
    private fun syncActiveAccount(settings: UserSettings): UserSettings {
        val cred = settings.credentials
        if (!cred.isValid) return settings
        val entry = SavedAccount(
            userId = cred.userId,
            serviceToken = cred.serviceToken,
            deviceId = cred.deviceId,
            versionName = cred.versionName,
            versionCode = cred.versionCode,
            profileName = if (settings.profileUserId == cred.userId) {
                settings.profileName
            } else {
                settings.savedAccounts.firstOrNull { it.key == cred.userId }
                    ?.profileName.orEmpty()
            },
            profileAvatarUrl = if (settings.profileUserId == cred.userId) {
                settings.profileAvatarUrl
            } else {
                settings.savedAccounts.firstOrNull { it.key == cred.userId }
                    ?.profileAvatarUrl.orEmpty()
            },
        )
        val others = settings.savedAccounts.filter { it.key != entry.key }
        return settings.copy(savedAccounts = (listOf(entry) + others).take(3))
    }

    /** Appends one attempt record (newest first, capped at 100). */
    suspend fun recordAttempt(userId: String, verdict: AccountVerdict) {
        val current = current()
        val record = AttemptRecord(System.currentTimeMillis(), userId, verdict)
        save(
            current.copy(
                attemptHistory = (listOf(record) + current.attemptHistory).take(100),
            ),
        )
    }

    private fun encodeAccounts(accounts: List<SavedAccount>): String {
        val array = JSONArray()
        accounts.forEach { a ->
            array.put(
                JSONObject()
                    .put("userId", a.userId)
                    .put("serviceToken", a.serviceToken)
                    .put("deviceId", a.deviceId)
                    .put("versionName", a.versionName)
                    .put("versionCode", a.versionCode)
                    .put("profileName", a.profileName)
                    .put("profileAvatarUrl", a.profileAvatarUrl),
            )
        }
        return array.toString()
    }

    private fun decodeAccounts(raw: String): List<SavedAccount> = runCatching {
        val array = JSONArray(raw)
        List(array.length()) { i ->
            val o = array.getJSONObject(i)
            SavedAccount(
                userId = o.optString("userId"),
                serviceToken = o.optString("serviceToken"),
                deviceId = o.optString("deviceId"),
                versionName = o.optString("versionName", "5.4.11"),
                versionCode = o.optInt("versionCode", 500411),
                profileName = o.optString("profileName"),
                profileAvatarUrl = o.optString("profileAvatarUrl"),
            )
        }.filter { it.isValid }
    }.getOrDefault(emptyList())

    private fun encodeAttempts(attempts: List<AttemptRecord>): String {
        val array = JSONArray()
        attempts.forEach { a ->
            array.put(
                JSONObject()
                    .put("epochMs", a.epochMs)
                    .put("userId", a.userId)
                    .put("verdict", a.verdict.name),
            )
        }
        return array.toString()
    }

    private fun decodeAttempts(raw: String): List<AttemptRecord> = runCatching {
        val array = JSONArray(raw)
        List(array.length()) { i ->
            val o = array.getJSONObject(i)
            AttemptRecord(
                epochMs = o.optLong("epochMs"),
                userId = o.optString("userId"),
                verdict = runCatching {
                    AccountVerdict.valueOf(o.optString("verdict"))
                }.getOrDefault(AccountVerdict.UNKNOWN),
            )
        }
    }.getOrDefault(emptyList())

    suspend fun markRunning(value: Boolean) {
        context.dataStore.edit { it[Keys.wasRunning] = value }
    }

    suspend fun shouldResume(): Boolean {
        val p = context.dataStore.data.first()
        return (p[Keys.autoResume] ?: false) && (p[Keys.wasRunning] ?: false)
    }
}
