package com.miunlock.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.miunlock.app.domain.AccountVerdict
import com.miunlock.app.domain.AppIntent
import com.miunlock.app.domain.AppState
import com.miunlock.app.ui.theme.MiOrange
import java.io.File
import java.time.Instant
import java.time.ZoneId

/** Saved Mi accounts (up to 3): switch the active one or remove it. */
@Composable
fun AccountsCard(state: AppState, dispatch: (AppIntent) -> Unit) {
    val settings = state.settings
    val accounts = settings.savedAccounts
    if (accounts.isEmpty()) return
    SketchCard {
        SectionTitle("◉", "SAVED ACCOUNTS")
        Text(
            "The active account is used for the unlock application and " +
                "status check. Sign in with another account to add it here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(10.dp))
        accounts.forEach { account ->
            val active = account.key == settings.credentials.userId ||
                account.key == settings.credentials.deviceId
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AvatarImage(
                    avatarUrl = account.profileAvatarUrl,
                    name = account.profileName,
                    size = 40.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        account.profileName.ifBlank { "Mi Account" } +
                            if (active) "  •  active" else "",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        if (account.userId.isNotBlank()) {
                            "Mi ID: ${account.userId}"
                        } else {
                            "Mi Community session"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                    )
                }
                if (!active) {
                    OutlinedButton(
                        onClick = { dispatch(AppIntent.SwitchAccount(account.key)) },
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("SWITCH", maxLines = 1) }
                    Spacer(Modifier.width(6.dp))
                }
                OutlinedButton(
                    onClick = { dispatch(AppIntent.RemoveAccount(account.key)) },
                    shape = RoundedCornerShape(12.dp),
                ) { Text("REMOVE", maxLines = 1) }
            }
        }
    }
}

private fun verdictLabel(verdict: AccountVerdict): String = when (verdict) {
    AccountVerdict.GRANTED -> "🎉 Permission granted"
    AccountVerdict.WAITING -> "⏳ Waiting period"
    AccountVerdict.QUOTA_FULL -> "Quota full"
    AccountVerdict.NOT_APPLIED -> "Not applied"
    AccountVerdict.ACCOUNT_ERROR -> "Account error"
    AccountVerdict.UNVERIFIED -> "Couldn't verify"
    AccountVerdict.UNKNOWN -> "Unknown"
}

/** Attempt history + simple stats. */
@Composable
fun HistoryStatsCard(state: AppState) {
    val history = state.settings.attemptHistory
    SketchCard {
        SectionTitle("↺", "APPLICATION HISTORY")
        if (history.isEmpty()) {
            Text(
                "No attempts recorded yet. Your application attempts and " +
                    "their results will show up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            return@SketchCard
        }
        val zone = ZoneId.systemDefault()
        val days = history.map {
            Instant.ofEpochMilli(it.epochMs).atZone(zone).toLocalDate()
        }.toSet().size
        val granted = history.any {
            it.verdict == AccountVerdict.GRANTED || it.verdict == AccountVerdict.WAITING
        } || state.settings.accountVerdict == AccountVerdict.GRANTED ||
            state.settings.accountVerdict == AccountVerdict.WAITING
        Text(
            "Total attempts: ${history.size}  •  Days trying: $days  •  " +
                if (granted) "Permission: granted 🎉" else "Permission: not yet",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(10.dp))
        history.take(15).forEach { record ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                Text(
                    formatDateTimeMs(record.epochMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    verdictLabel(record.verdict),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (record.userId.isNotBlank()) {
                Text(
                    "Mi ID: ${record.userId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        if (history.size > 15) {
            Spacer(Modifier.height(4.dp))
            Text(
                "…and ${history.size - 15} older attempts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

val BACKUP_ITEMS = listOf(
    "photos" to "Photos and videos backed up",
    "whatsapp" to "WhatsApp chats backed up",
    "contacts" to "Contacts synced / exported",
    "files" to "Files and downloads copied",
    "2fa" to "2FA codes and passwords saved safely",
    "sim" to "Same SIM will stay in the phone",
)

/** Before-unlock backup checklist, ticked state is persisted. */
@Composable
fun BackupChecklistCard(state: AppState, dispatch: (AppIntent) -> Unit) {
    val done = state.settings.backupChecklist
        .split(",").filter { it.isNotBlank() }.toSet()
    SketchCard {
        SectionTitle("☑", "BACKUP CHECKLIST")
        Text(
            "Unlocking wipes the phone completely. Tick everything off " +
                "before the final unlock step.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(8.dp))
        BACKUP_ITEMS.forEach { (id, label) ->
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = id in done,
                    onCheckedChange = { dispatch(AppIntent.SetBackupItem(id, it)) },
                )
                Text(label, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "${done.size} of ${BACKUP_ITEMS.size} done" +
                if (done.size == BACKUP_ITEMS.size) " — ready to unlock ✅" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Draws the permission-granted share card and opens the share sheet. */
fun shareGrantedCard(context: Context) {
    runCatching {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    android.graphics.Color.rgb(33, 26, 22),
                    android.graphics.Color.rgb(92, 36, 0),
                    android.graphics.Color.rgb(255, 105, 0),
                ),
                null, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        fun text(
            value: String,
            y: Float,
            size: Float,
            color: Int,
            bold: Boolean = false,
        ) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = size
                textAlign = Paint.Align.CENTER
                typeface = if (bold) {
                    android.graphics.Typeface.DEFAULT_BOLD
                } else {
                    android.graphics.Typeface.DEFAULT
                }
            }
            canvas.drawText(value, width / 2f, y, paint)
        }

        val white = android.graphics.Color.WHITE
        val soft = android.graphics.Color.rgb(255, 226, 204)
        text("🔓", 330f, 190f, white)
        text("HizruQuotaUnlock", 520f, 92f, white, bold = true)
        text("Bootloader Unlock", 680f, 76f, soft, bold = true)
        text("Permission Granted 🎉", 780f, 76f, white, bold = true)
        text(formatDateTimeMs(System.currentTimeMillis()), 900f, 52f, soft)
        text("Quota reset pe automatic application", 1040f, 48f, soft)
        text("Telegram: t.me/HizruModules", 1160f, 56f, white, bold = true)
        text("By Sumit Rawat", 1250f, 48f, soft)

        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "permission-granted.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Bootloader unlock permission granted with HizruQuotaUnlock 🔓 " +
                    "t.me/HizruModules",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share result"))
    }
}

/** Share button shown when permission is granted. */
@Composable
fun ShareResultButton() {
    val context = LocalContext.current
    Spacer(Modifier.height(8.dp))
    Button(
        onClick = { shareGrantedCard(context) },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MiOrange),
        shape = RoundedCornerShape(14.dp),
    ) { Text("SHARE RESULT CARD") }
}

/** Brief branded splash, theme-aware. */
@Composable
fun SplashScreen() {
    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🔓", fontSize = 72.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "HizruQuotaUnlock",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MiOrange,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "HyperOS Bootloader Unlock Permission",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "By Sumit Rawat",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
