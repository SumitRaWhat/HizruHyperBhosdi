package com.miunlock.app.data

import com.miunlock.app.domain.AccountVerdict
import com.miunlock.app.domain.UserSettings
import com.miunlock.app.unlock.AccountStatus
import com.miunlock.app.unlock.AccountStatusChecker
import com.miunlock.app.unlock.UnlockApi
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * One place that answers "what is the account status, really?".
 *
 * Sources, in order (see AccountStatusChecker): the unlock server by
 * saved device token (knows granted + wait hours), then Mi Community
 * bl-switch/state (is_pass/button_state). The apply response alone is
 * never trusted as the verdict, because Xiaomi often replies
 * "quota limit reached" even when permission was actually granted.
 */
class AccountStatusRepository(private val container: AppContainer) {

    suspend fun check(settings: UserSettings): AccountStatus {
        val stored = container.unlockStore.session()
        val session = if (stored.isValid) {
            container.sessionRefresher.refresh(stored)
        } else {
            stored
        }
        val saved = container.unlockStore.deviceToken()
        val usable = if (saved != null && saved.uid.isNotBlank() && session.isValid &&
            saved.uid != session.userId
        ) {
            DebugLog.add("токен от uid ${saved.uid}, сессия ${session.userId} — беру Mi Community")
            null
        } else {
            saved
        }
        if (session.isValid && usable != null) {
            DebugLog.setAuthDump(AuthDump.forUnlock(session, usable, container.unlockStore.proxy()))
        }
        val checker = AccountStatusChecker.create(container.api, UnlockApi(container.unlockStore.proxy()))
        return checker.check(settings.credentials, settings.proxy, session, usable)
    }

    /** Runs a fresh check and persists the verdict for home/profile. */
    suspend fun checkAndStore(): AccountStatus {
        val settings = container.settingsStore.current()
        val status = check(settings)
        store(settings, status)
        return status
    }

    suspend fun store(settings: UserSettings, status: AccountStatus, quotaFull: Boolean = false) {
        val verdict = verdictOf(status, quotaFull)
        val deadlineEpoch = when {
            status.waitHours != null ->
                System.currentTimeMillis() + status.waitHours * 3_600_000L
            else -> parseDeadline(status.deadline)
        }
        val latest = container.settingsStore.current()
        container.settingsStore.save(
            latest.copy(
                accountVerdict = verdict,
                accountStatusMessage = status.message,
                accountDeadline = status.deadline,
                accountDeadlineEpochMs = deadlineEpoch,
                accountStatusCheckedAt = System.currentTimeMillis(),
                accountStatusUserId = settings.credentials.userId,
                accountStateCode = status.stateCode,
                accountIsPass = status.isPass,
                accountButtonState = status.buttonState,
            ),
        )
    }

    companion object {
        fun verdictOf(status: AccountStatus, quotaFull: Boolean = false): AccountVerdict = when {
            status.granted && status.waitHours != null -> AccountVerdict.WAITING
            status.granted -> AccountVerdict.GRANTED
            quotaFull -> AccountVerdict.QUOTA_FULL
            status.canApply -> AccountVerdict.NOT_APPLIED
            status.failed -> AccountVerdict.UNVERIFIED
            else -> AccountVerdict.ACCOUNT_ERROR
        }

        /** deadline_format is a Beijing-time string; parse the common shapes. */
        fun parseDeadline(deadline: String): Long {
            val text = deadline.trim()
            if (text.isBlank()) return 0L
            val patterns = listOf(
                "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy/MM/dd HH:mm:ss",
                "yyyy/MM/dd HH:mm", "yyyy-MM-dd",
            )
            for (pattern in patterns) {
                runCatching {
                    val parsed = if (pattern == "yyyy-MM-dd") {
                        java.time.LocalDate.parse(text, DateTimeFormatter.ofPattern(pattern))
                            .atStartOfDay()
                    } else {
                        LocalDateTime.parse(text, DateTimeFormatter.ofPattern(pattern))
                    }
                    return parsed.atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli()
                }
            }
            return 0L
        }
    }
}
