package com.miunlock.app.domain

import java.time.Instant

data class Credentials(
    val serviceToken: String = "",
    val deviceId: String = "",
    val versionName: String = "5.4.11",
    val versionCode: Int = 500411,
    /** uid аккаунта: по нему видно, ЧЬЁ разрешение показывает статус. */
    val userId: String = "",
) {
    val isValid: Boolean get() = serviceToken.isNotBlank() && deviceId.isNotBlank()
}

enum class ProxyType { NONE, HTTP }

/** Appearance choices in settings. M3 Expressive is the default for new installs. */
enum class AppearanceTheme { MI_ORANGE, MATERIAL_YOU, M3_EXPRESSIVE, AMOLED_BLACK }

/** UI font size choice in Appearance. */
enum class FontSize { SMALL, DEFAULT, LARGE }

/** Light/dark choice, independent of the appearance theme. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Authoritative account verdict shown on home/profile. It always comes
 * from a fresh state check (unlock server by device token first, then
 * Mi Community bl-switch/state), never from the apply response alone:
 * Xiaomi often answers "quota limit" even when permission was granted.
 */
/** A saved Mi account for quick switching. Token stays in DataStore only. */
data class SavedAccount(
    val userId: String = "",
    val serviceToken: String = "",
    val deviceId: String = "",
    val versionName: String = "5.4.11",
    val versionCode: Int = 500411,
    val profileName: String = "",
    val profileAvatarUrl: String = "",
) {
    val isValid: Boolean get() = serviceToken.isNotBlank() && deviceId.isNotBlank()
    val key: String get() = userId.ifBlank { deviceId }
}

/** One recorded unlock-application attempt. */
data class AttemptRecord(
    val epochMs: Long = 0L,
    val userId: String = "",
    val verdict: AccountVerdict = AccountVerdict.UNKNOWN,
)

enum class AccountVerdict {
    UNKNOWN, NOT_APPLIED, QUOTA_FULL, GRANTED, WAITING, ACCOUNT_ERROR, UNVERIFIED
}

/** Формула расчёта смещения: старая проверенная или новая «после полуночи». */
enum class TimingFormula { LEGACY, NEW }

data class ProxySettings(
    val type: ProxyType = ProxyType.NONE,
    val host: String = "",
    val port: Int = 0,
    val username: String = "",
    val password: String = "",
) {
    val isEnabled: Boolean get() = type != ProxyType.NONE
    val isValid: Boolean get() = !isEnabled || (host.isNotBlank() && port in 1..65535)
}

data class UserSettings(
    val credentials: Credentials = Credentials(),
    val delayMs: Int = SubmitTiming.LEGACY_DEFAULT_ADVANCE_MS,
    val timingFormula: TimingFormula = TimingFormula.LEGACY,
    /** Авто: смещение считается по RTT при старте подачи. */
    val autoAdvance: Boolean = true,
    val proxyType: ProxyType = ProxyType.NONE,
    val httpProxy: ProxySettings = ProxySettings(type = ProxyType.HTTP),
    val autoResume: Boolean = false,
    val vibration: Boolean = true,
    val statusNotifications: Boolean = true,
    val language: String = "ru",
    val theme: AppearanceTheme = AppearanceTheme.M3_EXPRESSIVE,
    val fontSize: FontSize = FontSize.DEFAULT,
    /** Notification 10 minutes before the 21:30 IST quota reset. */
    val quotaReminder: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Retry automatically at the next day's quota reset after a quota-full result. */
    val autoRetryNextDay: Boolean = false,
    /** Epoch ms of the scheduled auto-retry, 0 when none. */
    val nextRetryEpochMs: Long = 0L,
    /** Last authoritative account verdict and when it was checked. */
    val accountVerdict: AccountVerdict = AccountVerdict.UNKNOWN,
    val accountStatusMessage: String = "",
    val accountDeadline: String = "",
    /** Unlock-eligible moment when the server named wait hours, else 0. */
    val accountDeadlineEpochMs: Long = 0L,
    val accountStatusCheckedAt: Long = 0L,
    val accountStatusUserId: String = "",
    /** Raw Mi Community state fields from the last check, for eligibility. */
    val accountStateCode: Int = -1,
    val accountIsPass: Int = -1,
    val accountButtonState: Int = -1,
    /** Manual waiting-period record: when the account was bound + wait days. */
    val bindTimeEpochMs: Long = 0L,
    val waitDays: Int = 7,
    /** Take colors from the system wallpaper palette (Android 12+). */
    val dynamicColor: Boolean = false,
    /** Cached Mi Community profile, tied to [profileUserId] so accounts never mix. */
    val profileName: String = "",
    val profileAvatarUrl: String = "",
    val profileUserId: String = "",
    /** Manual profile edit: wins over the Mi account name/avatar when set. */
    val profileNameOverride: String = "",
    /** Local file path (gallery copy) or an https avatar URL (Telegram). */
    val profileAvatarOverride: String = "",
    val profileTelegramUsername: String = "",
    /** Пользователь нажал «Принять» с галочкой — окно про «попробуйте завтра» больше не показываем. */
    val hideRetryLaterHint: Boolean = false,
    /** Up to 3 saved Mi accounts; the active one is [credentials]. */
    val savedAccounts: List<SavedAccount> = emptyList(),
    /** Recorded application attempts, newest first, capped. */
    val attemptHistory: List<AttemptRecord> = emptyList(),
    /** Ticked backup-checklist item ids, comma separated. */
    val backupChecklist: String = "",
    /** Update checker cache. */
    val lastUpdateCheckMs: Long = 0L,
    val latestReleaseTag: String = "",
    val latestReleaseUrl: String = "",
    val updateStatusMessage: String = "",
) {
    /** Name shown in the profile: manual edit first, then the Mi account name. */
    val displayProfileName: String
        get() = profileNameOverride.ifBlank {
            if (profileUserId.isNotBlank() && profileUserId == credentials.userId) profileName else ""
        }

    /** Avatar shown in the profile: manual edit first, then the Mi account avatar. */
    val displayProfileAvatar: String
        get() = profileAvatarOverride.ifBlank {
            if (profileUserId.isNotBlank() && profileUserId == credentials.userId) profileAvatarUrl else ""
        }

    val proxy: ProxySettings
        get() = when (proxyType) {
            ProxyType.HTTP -> httpProxy
            ProxyType.NONE -> ProxySettings()
        }
}

enum class RunPhase { IDLE, CHECKING, WAITING, WARMING, SENDING, SUCCESS, ERROR, STOPPED }

data class ServiceSnapshot(
    val phase: RunPhase = RunPhase.IDLE,
    val message: String = "Готово к запуску",
    val target: Instant? = null,
    val lastServerTime: Instant? = null,
    val lastUpdated: Instant = Instant.now(),
    val attempt: Int = 0,
    /** Xiaomi ответил «попробуйте позже»: это не отказ, разрешение могло быть выдано. */
    val retryLater: Boolean = false,
)

data class StateResult(
    val code: Int,
    val message: String,
    val deadline: String = "",
    /** Сырые поля ответа: нужны, чтобы разбирать чужие статусы без гадания. */
    val isPass: Int = -1,
    val buttonState: Int = -1,
)

enum class FollowUp {
    /** Приговор или прямой отказ: повтор сегодня ничего не изменит. */
    NONE,

    /** Сессия кончилась или случился сбой: заявку не рассмотрели, а квота ещё может быть. */
    AT_ONCE,

    /** Ответ без приговора: сервер принимает следующую заявку не раньше чем через минуту. */
    AFTER_PAUSE,
}

data class ApplyResult(
    val code: Int,
    val message: String,
    val serverTime: Instant? = null,
    val successful: Boolean = false,
    /** Xiaomi не подтвердил результат явно: правду даст только проверка статуса. */
    val needsStateCheck: Boolean = false,
    val followUp: FollowUp = FollowUp.NONE,
    /** Аккаунт заблокирован навсегда: повторять смысла нет. */
    val banned: Boolean = false,
) {
    companion object {
        /**
         * Из ответов на основную и запасную заявки: Xiaomi рассматривает одну,
         * на другую говорит «попробуйте через минуту», поэтому весит та, где есть приговор.
         */
        fun best(answers: List<ApplyResult>): ApplyResult? =
            answers.firstOrNull { it.successful } ?: answers.firstOrNull { !it.needsStateCheck } ?: answers.firstOrNull()
    }
}

sealed interface AppIntent {
    data class SetToken(val value: String) : AppIntent
    data class SetDeviceId(val value: String) : AppIntent
    data class SetDelay(val value: Int) : AppIntent
    data class SetTimingFormula(val value: TimingFormula) : AppIntent
    data class SetAutoAdvance(val value: Boolean) : AppIntent
    data class SetProxyType(val value: ProxyType) : AppIntent
    data class SetProxyHost(val value: String) : AppIntent
    data class SetProxyPort(val value: String) : AppIntent
    data class SetProxyUsername(val value: String) : AppIntent
    data class SetProxyPassword(val value: String) : AppIntent
    data class SetAutoResume(val value: Boolean) : AppIntent
    data class SetVibration(val value: Boolean) : AppIntent
    data class SetHideRetryLaterHint(val value: Boolean) : AppIntent
    data class SetStatusNotifications(val value: Boolean) : AppIntent
    data class SetLanguage(val value: String) : AppIntent
    data class SetTheme(val value: AppearanceTheme) : AppIntent
    data class SetThemeMode(val value: ThemeMode) : AppIntent
    data class SetFontSize(val value: FontSize) : AppIntent
    data class SetQuotaReminder(val value: Boolean) : AppIntent
    data class SetAutoRetryNextDay(val value: Boolean) : AppIntent
    data object RefreshAccountStatus : AppIntent
    data class RecordBindTime(val waitDays: Int) : AppIntent
    data object ClearBindTime : AppIntent
    data class SetDynamicColor(val value: Boolean) : AppIntent
    data object RefreshProfile : AppIntent
    data object SignOut : AppIntent
    data class SwitchAccount(val key: String) : AppIntent
    data class RemoveAccount(val key: String) : AppIntent
    data class SetBackupItem(val id: String, val done: Boolean) : AppIntent
    data class CheckUpdate(val manual: Boolean) : AppIntent
    data class SaveProfileEdit(
        val name: String,
        val avatarRef: String,
        val telegramUsername: String,
    ) : AppIntent
    data object Save : AppIntent
    data object Start : AppIntent
    data object Stop : AppIntent
    data object CheckNow : AppIntent
    data object CheckProxy : AppIntent
    data object DismissMessage : AppIntent
}

data class AppState(
    val settings: UserSettings = UserSettings(),
    val draftToken: String = "",
    val draftDeviceId: String = "",
    val snapshot: ServiceSnapshot = ServiceSnapshot(),
    val isBusy: Boolean = false,
    val proxyStatus: String? = null,
    val snackbar: String? = null,
    /** Сохранён ли токен телефона: без него часы ожидания не прочитать. */
    val hasDeviceToken: Boolean = false,
    val statusChecking: Boolean = false,
)
