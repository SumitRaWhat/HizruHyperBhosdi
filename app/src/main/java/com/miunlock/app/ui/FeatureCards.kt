package com.miunlock.app.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.miunlock.app.data.DebugLog
import com.miunlock.app.domain.AccountVerdict
import com.miunlock.app.domain.AppState
import java.io.File

private enum class CheckState { PASS, FAIL, UNKNOWN }

private data class EligibilityRow(
    val title: String,
    val detail: String,
    val state: CheckState,
)

/**
 * Pre-application eligibility checklist, derived from the last
 * authoritative state check (Mi Community is_pass/button_state).
 * Anything Xiaomi does not tell us is marked unknown, not guessed.
 */
@Composable
fun EligibilityCard(state: AppState) {
    val settings = state.settings
    val signedIn = settings.credentials.isValid
    val verdict = settings.accountVerdict
    val stateCode = settings.accountStateCode
    val checked = settings.accountStatusCheckedAt > 0 &&
        settings.accountStatusUserId == settings.credentials.userId

    val ageRow = when {
        !signedIn -> EligibilityRow(
            "Account age 30+ days", "Sign in first, then check status.", CheckState.UNKNOWN,
        )
        !checked -> EligibilityRow(
            "Account age 30+ days",
            "Not checked yet. Tap Check Status above.",
            CheckState.UNKNOWN,
        )
        stateCode == 4 -> EligibilityRow(
            "Account age 30+ days",
            "Xiaomi says this account was created less than 30 days ago. " +
                "Wait until it is older, then apply.",
            CheckState.FAIL,
        )
        stateCode in 1..3 -> EligibilityRow(
            "Account age 30+ days",
            "Xiaomi did not flag this account as too new.",
            CheckState.PASS,
        )
        else -> EligibilityRow(
            "Account age 30+ days",
            "Xiaomi did not share this in the last check.",
            CheckState.UNKNOWN,
        )
    }

    val permissionRow = when (verdict) {
        AccountVerdict.GRANTED, AccountVerdict.WAITING -> EligibilityRow(
            "Permission state", "Permission already granted. No need to apply again.",
            CheckState.PASS,
        )
        AccountVerdict.NOT_APPLIED -> EligibilityRow(
            "Permission state", "No permission yet, and Xiaomi allows applying.",
            CheckState.PASS,
        )
        AccountVerdict.QUOTA_FULL -> EligibilityRow(
            "Permission state",
            "Today's quota was full. Apply again at the next reset (9:30 PM IST).",
            CheckState.FAIL,
        )
        AccountVerdict.ACCOUNT_ERROR -> EligibilityRow(
            "Permission state",
            "Xiaomi reported an account error" +
                if (settings.accountDeadline.isNotBlank()) {
                    ". Try again after ${settings.accountDeadline}."
                } else {
                    "."
                },
            CheckState.FAIL,
        )
        else -> EligibilityRow(
            "Permission state",
            if (signedIn) {
                "Not verified yet. Tap Check Status above."
            } else {
                "Sign in first, then check status."
            },
            CheckState.UNKNOWN,
        )
    }

    val rows = listOf(
        EligibilityRow(
            "Mi account signed in",
            if (signedIn) {
                "Signed in" + if (settings.credentials.userId.isNotBlank()) {
                    " (Mi ID ${settings.credentials.userId})"
                } else {
                    ""
                } + "."
            } else {
                "Sign in from the profile or Unlock Application section."
            },
            if (signedIn) CheckState.PASS else CheckState.FAIL,
        ),
        ageRow,
        EligibilityRow(
            "Community region",
            "Xiaomi does not share the account region with this app. " +
                "Keep Xiaomi Community region set to Global, and use the " +
                "same account everywhere.",
            CheckState.UNKNOWN,
        ),
        permissionRow,
    )

    SketchCard {
        SectionTitle("✓", "ELIGIBILITY CHECK")
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(
                    when (row.state) {
                        CheckState.PASS -> "✅"
                        CheckState.FAIL -> "❌"
                        CheckState.UNKNOWN -> "❔"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Column(Modifier.padding(start = 10.dp)) {
                    Text(row.title, fontWeight = FontWeight.Bold)
                    Text(
                        row.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

/** Reads an Android system property, or "" when it is not readable. */
private fun systemProperty(key: String): String = runCatching {
    val clazz = Class.forName("android.os.SystemProperties")
    val get = clazz.getMethod("get", String::class.java, String::class.java)
    (get.invoke(null, key, "") as? String).orEmpty()
}.getOrDefault("")

private data class DeviceInfo(
    val model: String,
    val android: String,
    val hyperOs: String,
    val bootloader: String,
)

private fun readDeviceInfo(): DeviceInfo {
    val miui = systemProperty("ro.miui.ui.version.name")
    val incremental = systemProperty("ro.build.version.incremental")
    val hyperOs = when {
        miui.isNotBlank() && incremental.isNotBlank() -> "$miui ($incremental)"
        miui.isNotBlank() -> miui
        incremental.isNotBlank() -> incremental
        else -> "Unknown (not a Xiaomi build?)"
    }
    val flashLocked = systemProperty("ro.boot.flash.locked")
    val vbState = systemProperty("ro.boot.verifiedbootstate")
    val bootloader = when {
        flashLocked == "1" -> "Locked"
        flashLocked == "0" -> "Unlocked"
        vbState.equals("orange", ignoreCase = true) -> "Unlocked (verified boot: orange)"
        vbState.isNotBlank() -> "Verified boot: $vbState"
        else -> "Unknown (not readable on this phone)"
    }
    return DeviceInfo(
        model = listOf(Build.MANUFACTURER, Build.MODEL)
            .filter { it.isNotBlank() }.joinToString(" ")
            .ifBlank { "Unknown" },
        android = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        hyperOs = hyperOs,
        bootloader = bootloader,
    )
}

/** This phone at a glance: model, Android/HyperOS build, bootloader state. */
@Composable
fun DeviceInfoCard() {
    val info = remember { readDeviceInfo() }
    SketchCard {
        SectionTitle("📱", "THIS DEVICE")
        InfoRow("Model", info.model)
        InfoRow("Android", info.android)
        InfoRow("HyperOS / MIUI", info.hyperOs)
        InfoRow("Bootloader", info.bootloader)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

private val CHANGELOG = listOf(
    "1.6.2 — HizruQuotaUnlock" to listOf(
        "Renamed to HizruQuotaUnlock, by Sumit Rawat",
    ),
    "1.6 — Major update" to listOf(
        "Account Status card that checks the real state, even when Xiaomi says quota reached",
        "Eligibility checker, quota reset countdown and 10-minute reminder",
        "Waiting period countdown, auto-retry next day, result notifications",
        "Profile sign-in, up to 3 saved Mi accounts, application history and stats",
        "Share result card, backup checklist, guide and FAQ",
        "Themes: M3 Expressive (default), Mi Orange, Material You, AMOLED Black",
        "Dark/light mode, dynamic color, font size",
        "Device info card, quota widget, update checker, log export",
    ),
)

/** Version history, shown in the About section. */
@Composable
fun ChangelogSection() {
    Spacer(Modifier.height(14.dp))
    Text("CHANGELOG", fontWeight = FontWeight.Black)
    CHANGELOG.forEach { (version, entries) ->
        Spacer(Modifier.height(6.dp))
        Text(version, fontWeight = FontWeight.Bold, color = Color.Unspecified)
        entries.forEach { entry ->
            Text(
                "• $entry",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )
        }
    }
}

/**
 * One-tap debug log share. The exported text is redacted first
 * (DebugLog.redactSecrets): tokens and cookie values never leave
 * the phone in the shared file.
 */
fun shareDebugLog(context: Context) {
    runCatching {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "hizruquotaunlock-log.txt")
        file.writeText(DebugLog.exportText())
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "HizruQuotaUnlock debug log")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share debug log"))
    }.onFailure {
        DebugLog.error(com.miunlock.app.data.LogTag.UI, "log share failed: ${it.message}")
    }
}

@Composable
fun LogExportButton() {
    val context = LocalContext.current
    OutlinedButton(
        onClick = { shareDebugLog(context) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
    ) { Text("SHARE DEBUG LOG", maxLines = 1) }
    Spacer(Modifier.height(4.dp))
    Text(
        "Tokens and cookies are removed from the shared log.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.secondary,
    )
}
