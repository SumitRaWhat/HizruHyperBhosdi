package com.miunlock.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class GuideStep(val title: String, val body: String)

private val GUIDE_STEPS = listOf(
    GuideStep(
        "How permission works",
        "On HyperOS, bootloader unlock permission is applied for in the " +
            "Xiaomi Community app. Xiaomi gives a small daily quota for the " +
            "whole world, and it finishes within seconds. This app logs in " +
            "with your Mi account and sends the application automatically " +
            "the moment the quota opens.",
    ),
    GuideStep(
        "Quota reset time",
        "The quota resets every day at 00:00 Beijing time, which is " +
            "9:30 PM IST. Open the Unlock Application section, sign in, " +
            "tap Check, then Start well before 9:30 PM IST. Keep the phone " +
            "charged, online, and do not swipe the app away. Turn off VPN " +
            "and private DNS, they can make Xiaomi reject the application.",
    ),
    GuideStep(
        "\"Quota reached\" does not always mean failed",
        "Xiaomi often replies \"quota limit reached\" even when permission " +
            "was actually granted. That is why the Account Status card on " +
            "the home and profile screens checks your real account state " +
            "after every attempt. Trust that card, not the raw apply reply.",
    ),
    GuideStep(
        "Bind your account after permission",
        "When the status card says permission is granted, bind the account " +
            "on the phone: Settings → About phone → tap the MIUI/HyperOS " +
            "version 7 times to enable Developer options → Additional " +
            "settings → Developer options → Mi Unlock status → Add account " +
            "and device. Use the same Mi account and keep the SIM in the phone.",
    ),
    GuideStep(
        "Waiting period",
        "After binding, Xiaomi makes you wait — commonly 72 hours, 7 days, " +
            "or longer. The exact time is shown when you bind. Record it in " +
            "the profile screen to see a live countdown. During the wait: " +
            "do not bind again, do not log out of the Mi account, do not " +
            "factory reset, and keep the same SIM. Normal phone use is fine.",
    ),
    GuideStep(
        "Back up everything",
        "Unlocking the bootloader wipes the phone completely — photos, " +
            "apps, chats, everything. Back up all data before the final " +
            "unlock step. There is no undo.",
    ),
    GuideStep(
        "Unlock steps",
        "When the waiting period is over: back up, charge the phone, then " +
            "either use the Bootloader Unlock section in this app with an " +
            "OTG cable and a second phone, or use the official Mi Unlock " +
            "tool on a Windows PC with the same Mi account. Put the phone " +
            "in Fastboot mode (Power + Volume Down), connect it, and unlock. " +
            "The phone will wipe and reboot.",
    ),
    GuideStep(
        "Never relock on a custom ROM",
        "If you install a custom ROM, never relock the bootloader while " +
            "running it — the phone can brick. Only relock on the official " +
            "stock ROM for your exact model and region.",
    ),
    GuideStep(
        "Common account errors",
        "Account younger than 30 days: wait until it is older. " +
            "Account error with a date: try again after that date. " +
            "One account can usually unlock one device per year. " +
            "Always use the same Mi account in the app, in Mi Unlock " +
            "status, and in the unlock tool.",
    ),
)

private val FAQ_ITEMS = listOf(
    "It says quota reached. Did I fail?" to
        "Not always. Xiaomi often sends that reply even when permission " +
        "was granted. Check the Account Status card on the home screen — " +
        "it reads your real account state. If it says granted, bind the " +
        "account in Settings. Do not apply again.",
    "How long is the waiting period?" to
        "Commonly 72 hours or 7 days, sometimes longer. The exact time " +
        "is shown when you bind the account in Mi Unlock status. Record " +
        "it in the profile screen for a live countdown.",
    "How do I bind my account?" to
        "Settings → About phone → tap the HyperOS version 7 times → " +
        "Additional settings → Developer options → Mi Unlock status → " +
        "Add account and device. Same Mi account, SIM in the phone, " +
        "mobile data on.",
    "Can I relock the bootloader later?" to
        "Only on the official stock ROM for your exact model and region. " +
        "Relocking on a custom ROM can brick the phone.",
    "My account is new. Can I apply?" to
        "The Mi account must be at least 30 days old. If Xiaomi flags " +
        "it as too new, wait until it is older and apply again. The " +
        "Eligibility Check in your profile shows this.",
    "Which region should I use?" to
        "Keep Xiaomi Community region set to Global for non-China " +
        "devices, and use the same Mi account in this app, in Mi " +
        "Unlock status, and in the unlock tool.",
    "Will unlocking delete my data?" to
        "Yes, completely. Back up photos, chats, files and 2FA codes " +
        "before the final unlock step. Use the backup checklist above.",
    "One account, how many phones?" to
        "Usually one device per account per year. If you already " +
        "unlocked a phone with this account recently, Xiaomi may " +
        "refuse until the year is over.",
)

@Composable
fun GuideScreen(
    state: com.miunlock.app.domain.AppState,
    dispatch: (com.miunlock.app.domain.AppIntent) -> Unit,
    onBack: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        PaperBackground()
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            AppTopBar(title = "Guide", onBack = onBack) {}
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BackupChecklistCard(state, dispatch)
                GUIDE_STEPS.forEachIndexed { index, step ->
                    SketchCard {
                        SectionTitle("%02d".format(index + 1), step.title.uppercase())
                        Text(
                            step.body,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                SketchCard {
                    SectionTitle("?", "FAQ")
                    FAQ_ITEMS.forEach { (question, answer) ->
                        Spacer(Modifier.height(10.dp))
                        Text(question, fontWeight = FontWeight.Bold)
                        Text(
                            answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "HizruQuotaUnlock by Sumit Rawat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
