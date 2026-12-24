package com.miunlock.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miunlock.app.ui.theme.MiOrange

/**
 * Стартовый экран: выбор режима. Открывается всегда при запуске.
 * Оформление то же, что в меню подачи заявки: те же карточки, кнопки и отступы.
 */
@Composable
fun HomeScreen(
    version: String,
    state: com.miunlock.app.domain.AppState,
    dispatch: (com.miunlock.app.domain.AppIntent) -> Unit,
    onApply: () -> Unit,
    onUnlock: () -> Unit,
    onProfile: () -> Unit,
    onGuide: () -> Unit,
    onGitHub: () -> Unit,
    onTelegram: () -> Unit,
) {
    val haptic = rememberHaptic()
    val profileName = state.settings.displayProfileName
    val profileAvatar = state.settings.displayProfileAvatar
    // Fresh authoritative status check whenever home opens.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        dispatch(com.miunlock.app.domain.AppIntent.RefreshAccountStatus)
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        PaperBackground()
        // При рисунке от края до края трёхкнопочная панель навигации (телефоны,
        // Waydroid, Chromebook) ложится поверх низа окна и закрывает строку версии.
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            AppTopBar(title = "HizruQuotaUnlock") {
                TelegramButton(onClick = onTelegram)
                GithubButton(onClick = onGitHub)
                ProfileButton(
                    avatarUrl = profileAvatar,
                    name = profileName,
                    onClick = onProfile,
                )
            }

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AccountStatusCard(state, dispatch, onGuide)
                SketchCard {
                    SectionTitle("01", tr("ПОДАЧА ЗАЯВКИ", "UNLOCK APPLICATION", "申请解锁资格"))
                    Text(
                        tr(
                            "Вход в Mi Account, проверка аккаунта и отправка заявки на разблокировку.",
                            "Mi Account sign-in, account check and sending the unlock application.",
                            "登录小米账号、检查账号状态并自动提交解锁申请。",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { haptic(); onApply() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MiOrange),
                        shape = RoundedCornerShape(14.dp),
                    ) { Text(tr("ПОДАТЬ ЗАЯВКУ", "SUBMIT APPLICATION", "前往申请")) }
                }

                QuotaCountdownCard()

                DeviceInfoCard()

                SketchCard {
                    SectionTitle("02", tr("РАЗБЛОКИРОВКА ЗАГРУЗЧИКА", "BOOTLOADER UNLOCK", "解锁 Bootloader"))
                    Text(
                        tr(
                            "Разблокируйте телефон прямо с этого телефона: подключите его по OTG-кабелю. Компьютер не нужен.",
                            "Unlock a phone right from this phone: connect it with an OTG cable. No computer needed.",
                            "直接用本机解锁另一台手机：通过 OTG 数据线连接，无需电脑。",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { haptic(); onUnlock() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) { Text(tr("ПЕРЕЙТИ К РАЗБЛОКИРОВКЕ", "GO TO UNLOCK", "前往解锁")) }
                }

                SketchCard {
                    SectionTitle("03", "GUIDE")
                    Text(
                        "How permission works, quota reset time, waiting period, " +
                            "binding your account and safe unlock steps.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { haptic(); onGuide() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) { Text("OPEN GUIDE") }
                }

            }

            Column(Modifier.fillMaxWidth()) {
                Text(
                    tr("версия ", "version ", "版本 ") + version,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}
