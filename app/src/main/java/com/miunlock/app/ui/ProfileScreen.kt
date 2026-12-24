package com.miunlock.app.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.Intent
import com.miunlock.app.BuildConfig
import com.miunlock.app.auth.MiLoginActivity
import com.miunlock.app.domain.AppIntent
import com.miunlock.app.domain.AppState
import com.miunlock.app.domain.AppearanceTheme
import com.miunlock.app.ui.theme.MiOrange
import com.miunlock.app.ui.theme.MiOrangeSoft
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Profile section: Mi account identity, appearance settings,
 * special thanks and credits.
 *
 * The name/avatar come from the saved Mi Community session when
 * Xiaomi shares them. A manual edit (gallery photo, typed name or
 * a Telegram username) always wins over the fetched profile.
 */
@Composable
fun ProfileScreen(
    state: AppState,
    dispatch: (AppIntent) -> Unit,
    onBack: () -> Unit,
    onGuide: () -> Unit = {},
    onGitHub: () -> Unit,
    onTelegram: () -> Unit,
) {
    val settings = state.settings
    val signedIn = settings.credentials.isValid
    val displayName = settings.displayProfileName
    val displayAvatar = settings.displayProfileAvatar

    // Pull the Mi profile once per visit; the result is cached in settings.
    LaunchedEffect(settings.credentials.userId, settings.credentials.serviceToken) {
        if (signedIn) dispatch(AppIntent.RefreshProfile)
        dispatch(AppIntent.RefreshAccountStatus)
    }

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
            AppTopBar(
                title = tr("Профиль", "Profile", "个人资料"),
                onBack = onBack,
            ) {
                TelegramButton(onClick = onTelegram)
                GithubButton(onClick = onGitHub)
            }

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SketchCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarImage(avatarUrl = displayAvatar, name = displayName, size = 72.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                displayName.ifBlank {
                                    if (signedIn) {
                                        tr("Mi Account", "Mi Account", "小米账号")
                                    } else {
                                        tr("Вы не вошли", "Not signed in", "未登录")
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                when {
                                    settings.credentials.userId.isNotBlank() ->
                                        "Mi ID: ${settings.credentials.userId}"
                                    signedIn -> tr(
                                        "Сессия Mi Community сохранена",
                                        "Mi Community session saved",
                                        "小米社区会话已保存",
                                    )
                                    else -> tr(
                                        "Войдите в Mi Account кнопкой ниже — вход общий с подачей заявки.",
                                        "Sign in with the button below. The same sign-in is used for the unlock application.",
                                        "使用下方按钮登录，与申请解锁共用同一登录。",
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            if (settings.profileTelegramUsername.isNotBlank()) {
                                Text(
                                    "Telegram: @${settings.profileTelegramUsername}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    }
                    if (signedIn && displayName.isBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            tr(
                                "Xiaomi не отдал имя и фото для этой сессии. Можно задать их вручную ниже.",
                                "Xiaomi did not share a name or photo for this session. You can set them manually below.",
                                "小米未提供此会话的昵称和头像，可以在下方手动设置。",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    MiAccountButtons(state, dispatch)
                }

                AccountsCard(state, dispatch)

                AccountStatusCard(state, dispatch, onGuide, showBindControls = true)

                EligibilityCard(state)

                HistoryStatsCard(state)

                EditProfileCard(state, dispatch)

                AppearanceCard(state, dispatch)

                SketchCard {
                    SectionTitle("03", tr("О ПРИЛОЖЕНИИ", "ABOUT", "关于"))
                    Text(
                        "HizruQuotaUnlock ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tr(
                            "Автор: Sumit Rawat (@SumitRaWhat).",
                            "By Sumit Rawat (@SumitRaWhat).",
                            "作者：Sumit Rawat (@SumitRaWhat)。",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(10.dp))
                    AboutLink("Telegram channel — HizruModules", "https://t.me/HizruModules")
                    AboutLink("GitHub — HizruQuotaUnlock", "https://github.com/SumitRaWhat/HizruQuotaUnlock")
                    AboutLink("Telegram — @SumitRaWhat", "https://t.me/SumitRaWhat")
                    Spacer(Modifier.height(10.dp))
                    val updateAvailable = settings.latestReleaseTag.isNotBlank() &&
                        com.miunlock.app.data.UpdateChecker.isNewer(
                            settings.latestReleaseTag, BuildConfig.VERSION_NAME,
                        )
                    if (updateAvailable) {
                        Text(
                            "Update available: ${settings.latestReleaseTag}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MiOrange,
                        )
                        if (settings.latestReleaseUrl.isNotBlank()) {
                            AboutLink(
                                "Download ${settings.latestReleaseTag}",
                                settings.latestReleaseUrl,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    OutlinedButton(
                        onClick = { dispatch(AppIntent.CheckUpdate(manual = true)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) { Text("CHECK FOR UPDATES", maxLines = 1) }
                    if (settings.updateStatusMessage.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            settings.updateStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LogExportButton()
                    ChangelogSection()
                }

                ThanksCard()
            }
        }
    }
}


/**
 * Mi Account sign-in right in the profile. Uses the same login flow and
 * saved session as the unlock application, so signing in here signs in
 * there too; the token change re-triggers the profile + status refresh.
 */
@Composable
private fun MiAccountButtons(state: AppState, dispatch: (AppIntent) -> Unit) {
    val context = LocalContext.current
    val signedIn = state.settings.credentials.isValid
    fun signIn() {
        context.startActivity(
            Intent(context, MiLoginActivity::class.java)
                .putExtra("language", state.settings.language),
        )
    }
    if (!signedIn) {
        Button(
            onClick = { signIn() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MiOrange),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(tr("ВОЙТИ В MI ACCOUNT", "SIGN IN TO MI ACCOUNT", "登录小米账号"))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            tr(
                "Один вход для профиля, проверки статуса и подачи заявки.",
                "One sign-in for your profile, status check and unlock application.",
                "一次登录即可用于个人资料、状态检查和申请解锁。",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
        )
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { signIn() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(tr("СМЕНИТЬ АККАУНТ", "SWITCH ACCOUNT", "切换账号"), maxLines = 1)
            }
            OutlinedButton(
                onClick = { dispatch(AppIntent.SignOut) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(tr("ВЫЙТИ", "SIGN OUT", "退出登录"), maxLines = 1)
            }
        }
    }
}

/** Manual profile edit: name, gallery photo, or a Telegram username avatar. */
@Composable
private fun EditProfileCard(state: AppState, dispatch: (AppIntent) -> Unit) {
    val settings = state.settings
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by rememberSaveable(settings.profileNameOverride) {
        mutableStateOf(settings.profileNameOverride)
    }
    var telegram by rememberSaveable(settings.profileTelegramUsername) {
        mutableStateOf(settings.profileTelegramUsername)
    }
    var avatarRef by rememberSaveable(settings.profileAvatarOverride) {
        mutableStateOf(settings.profileAvatarOverride)
    }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by rememberSaveable { mutableStateOf(false) }

    // tr() is composable, so strings used inside callbacks are read here.
    val savedText = tr("Сохранено", "Saved", "已保存")
    val photoUpdatedText = tr("Фото обновлено", "Photo updated", "头像已更新")
    val photoFailedText = tr("Не удалось прочитать фото", "Could not read that photo", "无法读取该图片")
    val badUsernameText = tr("Проверьте имя пользователя Telegram", "Check the Telegram username", "请检查 Telegram 用户名")
    val telegramSetText = tr("Фото из Telegram установлено", "Telegram photo set", "已设置 Telegram 头像")
    val telegramMissingText = tr(
        "Фото не найдено. Аккаунт может быть закрытым или без фото.",
        "No photo found. The account may be private or have no photo.",
        "未找到头像，账号可能为私密或未设置头像。",
    )
    val resetDoneText = tr(
        "Снова используется профиль Mi Account",
        "Back to the Mi account profile",
        "已恢复小米账号资料",
    )

    fun save() {
        dispatch(
            AppIntent.SaveProfileEdit(
                name = name,
                avatarRef = avatarRef,
                telegramUsername = telegram,
            ),
        )
        status = savedText
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            // Copy into app storage: a gallery URI alone may stop working
            // after a reboot or when the original photo is deleted.
            val copied = withContext(Dispatchers.IO) {
                runCatching {
                    val target = File(context.filesDir, "profile_avatar.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        target.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("empty stream")
                    target.absolutePath
                }.getOrNull()
            }
            busy = false
            if (copied != null) {
                avatarRef = copied
                dispatch(
                    AppIntent.SaveProfileEdit(
                        name = name,
                        avatarRef = copied,
                        telegramUsername = telegram,
                    ),
                )
                status = photoUpdatedText
            } else {
status = photoFailedText
            }
        }
    }

    SketchCard {
        SectionTitle("01", tr("ИЗМЕНИТЬ ПРОФИЛЬ", "EDIT PROFILE", "编辑资料"))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(tr("Имя", "Display name", "昵称")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = telegram,
            onValueChange = { telegram = it.removePrefix("@") },
            label = { Text(tr("Имя пользователя Telegram", "Telegram username", "Telegram 用户名")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") },
                enabled = !busy,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    tr("ФОТО ИЗ ГАЛЕРЕИ", "GALLERY PHOTO", "从相册选择"),
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = {
                    val username = telegram.trim().removePrefix("@")
                    if (!username.matches(Regex("[A-Za-z0-9_]{5,32}"))) {
status = badUsernameText
                        return@OutlinedButton
                    }
                    busy = true
                    scope.launch {
                        val url = "https://t.me/i/userpic/320/$username.jpg"
                        val ok = withContext(Dispatchers.IO) {
                            runCatching {
                                val connection = URL(url).openConnection() as HttpURLConnection
                                connection.connectTimeout = 10_000
                                connection.readTimeout = 10_000
                                connection.instanceFollowRedirects = true
                                connection.inputStream.use {
                                    BitmapFactory.decodeStream(it) != null
                                }
                            }.getOrDefault(false)
                        }
                        busy = false
                        if (ok) {
                            avatarRef = url
                            dispatch(
                                AppIntent.SaveProfileEdit(
                                    name = name,
                                    avatarRef = url,
                                    telegramUsername = username,
                                ),
                            )
status = telegramSetText
                        } else {
status = telegramMissingText
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    tr("ФОТО ИЗ TELEGRAM", "TELEGRAM PHOTO", "Telegram 头像"),
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Button(
            onClick = { save() },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MiOrange),
            shape = RoundedCornerShape(14.dp),
        ) { Text(tr("СОХРАНИТЬ", "SAVE", "保存")) }

        if (settings.profileNameOverride.isNotBlank() ||
            settings.profileAvatarOverride.isNotBlank()
        ) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    name = ""
                    telegram = ""
                    avatarRef = ""
                    dispatch(AppIntent.SaveProfileEdit("", "", ""))
status = resetDoneText
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    tr(
                        "СБРОСИТЬ К ПРОФИЛЮ MI ACCOUNT",
                        "RESET TO MI ACCOUNT PROFILE",
                        "恢复小米账号资料",
                    ),
                    maxLines = 1,
                )
            }
        }

        status?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

/** Appearance picker: M3 Expressive (default), Mi Orange, Material You, AMOLED Black. */
@Composable
fun AppearanceCard(state: AppState, dispatch: (AppIntent) -> Unit) {
    SketchCard {
        SectionTitle("02", tr("ВНЕШНИЙ ВИД", "APPEARANCE", "外观"))
        Text(
            tr(
                "M3 Expressive — яркий стиль Google, тема по умолчанию. Mi Orange — исходная, Material You — цвета из обоев, AMOLED — чистый чёрный.",
                "M3 Expressive is Google's bold style and the default. Mi Orange is the original, Material You takes wallpaper colors, AMOLED is pure black.",
                "M3 Expressive 为默认主题。Mi Orange 为原始主题，Material You 从壁纸取色，AMOLED 为纯黑。",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionButton(
                label = "Mi Orange",
                selected = state.settings.theme == AppearanceTheme.MI_ORANGE,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetTheme(AppearanceTheme.MI_ORANGE)) }
            ThemeOptionButton(
                label = "Material You",
                selected = state.settings.theme == AppearanceTheme.MATERIAL_YOU,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetTheme(AppearanceTheme.MATERIAL_YOU)) }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionButton(
                label = "M3 Expressive",
                selected = state.settings.theme == AppearanceTheme.M3_EXPRESSIVE,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetTheme(AppearanceTheme.M3_EXPRESSIVE)) }
            ThemeOptionButton(
                label = "AMOLED Black",
                selected = state.settings.theme == AppearanceTheme.AMOLED_BLACK,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetTheme(AppearanceTheme.AMOLED_BLACK)) }
        }
        if (state.settings.theme == AppearanceTheme.AMOLED_BLACK) {
            Spacer(Modifier.height(6.dp))
            Text(
                "AMOLED Black is always dark with a pure black background, " +
                    "whatever the mode below says.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            tr("РЕЖИМ", "MODE", "模式"),
            fontWeight = FontWeight.Black,
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionButton(
                label = tr("Система", "System", "跟随系统"),
                selected = state.settings.themeMode == com.miunlock.app.domain.ThemeMode.SYSTEM,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetThemeMode(com.miunlock.app.domain.ThemeMode.SYSTEM)) }
            ThemeOptionButton(
                label = tr("Светлая", "Light", "浅色"),
                selected = state.settings.themeMode == com.miunlock.app.domain.ThemeMode.LIGHT,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetThemeMode(com.miunlock.app.domain.ThemeMode.LIGHT)) }
            ThemeOptionButton(
                label = tr("Тёмная", "Dark", "深色"),
                selected = state.settings.themeMode == com.miunlock.app.domain.ThemeMode.DARK,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetThemeMode(com.miunlock.app.domain.ThemeMode.DARK)) }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    tr("Динамический цвет", "Dynamic Color", "动态颜色"),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    tr(
                        "Цвета из обоев системы (Android 12+)",
                        "Colors from the system wallpaper (Android 12+)",
                        "从系统壁纸取色（Android 12+）",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Switch(
                checked = state.settings.dynamicColor,
                onCheckedChange = { dispatch(AppIntent.SetDynamicColor(it)) },
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            tr("РАЗМЕР ШРИФТА", "FONT SIZE", "字体大小"),
            fontWeight = FontWeight.Black,
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionButton(
                label = tr("Мелкий", "Small", "小"),
                selected = state.settings.fontSize == com.miunlock.app.domain.FontSize.SMALL,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetFontSize(com.miunlock.app.domain.FontSize.SMALL)) }
            ThemeOptionButton(
                label = tr("Обычный", "Default", "默认"),
                selected = state.settings.fontSize == com.miunlock.app.domain.FontSize.DEFAULT,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetFontSize(com.miunlock.app.domain.FontSize.DEFAULT)) }
            ThemeOptionButton(
                label = tr("Крупный", "Large", "大"),
                selected = state.settings.fontSize == com.miunlock.app.domain.FontSize.LARGE,
                modifier = Modifier.weight(1f),
            ) { dispatch(AppIntent.SetFontSize(com.miunlock.app.domain.FontSize.LARGE)) }
        }
    }
}

@Composable
private fun ThemeOptionButton(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MiOrangeSoft else Color.Transparent,
        ),
        shape = RoundedCornerShape(14.dp),
    ) { Text(label, maxLines = 1) }
}

/** Special thanks, moved here from the home screen. */
@Composable
private fun ThanksCard() {
    var open by rememberSaveable { mutableStateOf(false) }
    SketchCard {
        SectionTitle("04", tr("ОТДЕЛЬНАЯ БЛАГОДАРНОСТЬ", "SPECIAL THANKS", "特别鸣谢"))
        Text(
            tr(
                "Приложению помогли эти люди.",
                "These people helped the app happen.",
                "感谢以下人员对本应用的帮助。",
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { open = !open },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                if (open) {
                    tr("СКРЫТЬ", "HIDE", "收起")
                } else {
                    tr("ПОКАЗАТЬ СПИСОК", "SHOW THE LIST", "展开名单")
                },
            )
        }
        if (open) {
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 132.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                THANKS.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { name ->
                            Text(
                                name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp, horizontal = 1.dp),
                            )
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private val THANKS = listOf(
    "san4ezzep",
    "BarsOk",
    "ded181966",
    "Adizbey",
    "mrmanson",
    "Tatarin76",
)


@Composable
private fun AboutLink(label: String, url: String) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = { openLink(context, url) },
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        shape = RoundedCornerShape(14.dp),
    ) { Text(label, maxLines = 1) }
}
