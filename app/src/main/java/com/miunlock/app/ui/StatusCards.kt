package com.miunlock.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miunlock.app.domain.AccountVerdict
import com.miunlock.app.domain.AppIntent
import com.miunlock.app.domain.AppState
import com.miunlock.app.ui.theme.MiOrange
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

/** Ticking clock for countdowns, one update per second. */
@Composable
fun rememberNowMs(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }
    return now
}

fun formatCountdownMs(ms: Long): String {
    val total = (ms.coerceAtLeast(0) / 1000)
    val days = total / 86_400
    val hours = (total % 86_400) / 3_600
    val minutes = (total % 3_600) / 60
    val seconds = total % 60
    return if (days > 0) {
        "%dd %02d:%02d:%02d".format(days, hours, minutes, seconds)
    } else {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}

fun formatDateTimeMs(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))

/** Next quota reset: 00:00 Beijing time (21:30 IST). */
fun nextQuotaResetMs(nowMs: Long): Long {
    val zone = ZoneId.of("Asia/Shanghai")
    val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
    var reset = today.atStartOfDay(zone).toInstant().toEpochMilli()
    if (reset <= nowMs) {
        reset = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    }
    return reset
}

@Composable
fun QuotaCountdownCard() {
    val now = rememberNowMs()
    val reset = nextQuotaResetMs(now)
    SketchCard {
        SectionTitle("◷", "QUOTA RESET")
        Text(
            "Daily unlock-permission quota resets at 00:00 Beijing time (9:30 PM IST).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            formatCountdownMs(reset - now),
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = MiOrange,
        )
        Text(
            "Next reset: ${formatDateTimeMs(reset)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

/**
 * Authoritative account status. The verdict comes from a fresh state
 * check (see AccountStatusRepository), so "quota reached" from the
 * apply response is never shown as the final word on its own.
 */
@Composable
fun AccountStatusCard(
    state: AppState,
    dispatch: (AppIntent) -> Unit,
    onGuide: () -> Unit,
    showBindControls: Boolean = false,
) {
    val settings = state.settings
    val now = rememberNowMs()
    val sameAccount = settings.accountStatusUserId.isBlank() ||
        settings.accountStatusUserId == settings.credentials.userId
    val verdict = if (sameAccount) settings.accountVerdict else AccountVerdict.UNKNOWN

    // Waiting-period target: server deadline first, then manual bind record.
    val manualTarget = if (settings.bindTimeEpochMs > 0) {
        settings.bindTimeEpochMs + settings.waitDays * 86_400_000L
    } else {
        0L
    }
    val waitTarget = when {
        settings.accountDeadlineEpochMs > now -> settings.accountDeadlineEpochMs
        manualTarget > now -> manualTarget
        else -> 0L
    }

    SketchCard {
        SectionTitle("✓", "ACCOUNT STATUS")
        val headline = when {
            state.statusChecking -> "Checking account status…"
            verdict == AccountVerdict.GRANTED -> "🎉 Permission granted — bind your account in Settings"
            verdict == AccountVerdict.WAITING -> "⏳ Permission granted — waiting period running"
            verdict == AccountVerdict.QUOTA_FULL -> "Quota full today, try tomorrow"
            verdict == AccountVerdict.NOT_APPLIED -> "Not applied yet — you can apply"
            verdict == AccountVerdict.ACCOUNT_ERROR -> "Account error"
            verdict == AccountVerdict.UNVERIFIED ->
                "Couldn't verify — check Mi Unlock status in Settings"
            else -> "Status not checked yet"
        }
        Text(headline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)

        val detail = when (verdict) {
            AccountVerdict.GRANTED ->
                "Xiaomi has granted unlock permission for this account. " +
                    "Now bind it on the phone: Settings → About phone → tap MIUI/HyperOS " +
                    "version 7 times → Developer options → Mi Unlock status → Add account. " +
                    "Then the waiting period starts."
            AccountVerdict.WAITING ->
                "Permission is granted and the mandatory waiting period is running. " +
                    "Don't re-bind, log out, or factory reset during the wait."
            AccountVerdict.QUOTA_FULL ->
                "Today's quota is finished. The next chance is at the quota reset " +
                    "(00:00 Beijing / 9:30 PM IST). This verdict is from a fresh " +
                    "account check, not just the apply response."
            AccountVerdict.NOT_APPLIED ->
                "No permission on this account yet, and nothing is blocking an application."
            AccountVerdict.ACCOUNT_ERROR ->
                settings.accountStatusMessage.ifBlank {
                    "Xiaomi reported an account problem. See the guide for common causes."
                }
            AccountVerdict.UNVERIFIED ->
                "The status check did not get an answer, so nothing here is final. " +
                    "Check Settings → Developer options → Mi Unlock status, or tap Check again."
            AccountVerdict.UNKNOWN ->
                "Tap Check status. Note: Xiaomi sometimes says \"quota reached\" even " +
                    "when permission was granted — this card checks the real account state."
        }
        Spacer(Modifier.height(6.dp))
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )

        if (waitTarget > 0 && verdict != AccountVerdict.QUOTA_FULL) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Unlock eligible in",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                formatCountdownMs(waitTarget - now),
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = MiOrange,
            )
            Text(
                "Eligible at: ${formatDateTimeMs(waitTarget)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        } else if (settings.accountDeadline.isNotBlank() &&
            verdict == AccountVerdict.GRANTED
        ) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Permission valid until: ${settings.accountDeadline} (Beijing time)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        if (settings.accountStatusCheckedAt > 0 && sameAccount) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Last checked: ${formatDateTimeMs(settings.accountStatusCheckedAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        if (settings.autoRetryNextDay && settings.nextRetryEpochMs > now) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Auto-retry scheduled: ${formatDateTimeMs(settings.nextRetryEpochMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        if (verdict == AccountVerdict.GRANTED || verdict == AccountVerdict.WAITING) {
            ShareResultButton()
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val haptic = rememberHaptic()
            Button(
                onClick = { haptic(); dispatch(AppIntent.RefreshAccountStatus) },
                enabled = !state.statusChecking,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MiOrange),
                shape = RoundedCornerShape(14.dp),
            ) { Text(if (state.statusChecking) "CHECKING…" else "CHECK STATUS") }
            OutlinedButton(
                onClick = onGuide,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) { Text("GUIDE") }
        }

        if (showBindControls) {
            Spacer(Modifier.height(14.dp))
            Text("WAITING PERIOD", fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text(
                "Bound your account in Mi Unlock status? Record it here and " +
                    "pick the waiting days Xiaomi showed you.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 7, 14, 30).forEach { days ->
                    OutlinedButton(
                        onClick = { dispatch(AppIntent.RecordBindTime(days)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    ) { Text("${days}d") }
                }
            }
            if (settings.bindTimeEpochMs > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Bound: ${formatDateTimeMs(settings.bindTimeEpochMs)} · " +
                        "wait ${settings.waitDays} days · eligible " +
                        formatDateTimeMs(manualTarget),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                OutlinedButton(
                    onClick = { dispatch(AppIntent.ClearBindTime) },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("CLEAR BIND RECORD") }
            }
        }
    }
}
