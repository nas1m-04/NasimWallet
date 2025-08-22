package tj.todo.nasimwallet.pages

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import tj.todo.nasimwallet.navigation.Screen
import tj.todo.nasimwallet.shared_pref.MySharedPref

// ---------- Цвета (под твой стиль)
private val Primary = Color(0xFF1A87DD)
private val PrimaryLight = Color(0xFF60A5FA)
private val Bg = Color.White
private val Surface = Color.White
private val SurfaceAlt = Color(0xFFF5F7FB)
private val On = Color(0xFF0F172A)
private val Muted = Color(0xFF64748B)
private val Danger = Color(0xFFDC2626)

private val FixedLight = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    background = Bg,
    onBackground = On,
    surface = Surface,
    onSurface = On,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = On
)

// ---------- Утилиты ----------
private fun normalizeTjE164(raw: String?): String {
    val d = raw.orEmpty().filter(Char::isDigit)
    if (d.isEmpty()) return ""
    val core = if (d.startsWith("992")) d else "992$d"
    return "+$core"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController? = null,
    onBack: () -> Unit = { /* опционально */ }
) {
    // Локально фиксируем светлую тему (как просил ранее)
    MaterialTheme(colorScheme = FixedLight) {
        val context = LocalContext.current
        val clip = LocalClipboardManager.current

        // Данные пользователя
        val phone = remember { normalizeTjE164(MySharedPref.getMobilePhone()) }
        val shortPhone = remember { if (phone.length >= 6) phone.take(7) + "•••" + phone.takeLast(2) else phone }

        // Настройки (пока локально; при желании можно привязать к DataStore/Firestore)
        var pushEnabled by rememberSaveable { mutableStateOf(true) }
        var marketingEnabled by rememberSaveable { mutableStateOf(false) }
        var biometricEnabled by rememberSaveable { mutableStateOf(false) }
        var quickSendLimit by rememberSaveable { mutableStateOf(500f) } // для примера (TJS)
        var language by rememberSaveable { mutableStateOf("Русский") }
        var currency by rememberSaveable { mutableStateOf("TJS") }

        var showLangSheet by remember { mutableStateOf(false) }
        var showCurrencySheet by remember { mutableStateOf(false) }
        var showLogoutDialog by remember { mutableStateOf(false) }

        Scaffold(
            containerColor = Bg,
            topBar = {
                TopAppBar(
                    title = { Text("Settings", color = On, fontWeight = FontWeight.SemiBold) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = On)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .background(Bg)
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
            ) {

                // ---------- Шапка с градиентом и профилем ----------

                Spacer(Modifier.height(16.dp))

                // ---------- Секция: Аккаунт ----------
                SectionCard(title = "Accaunt") {
                    ChevronItem(
                        leading = { Icon(Icons.Filled.Person, null, tint = Primary) },
                        title = "Profile",
                        subtitle = "Name, avatar",
                        onClick = { /* navController?.navigate(Screen.ProfileScreen.route) */ }
                    )
                    Divider(color = SurfaceAlt)
                    ChevronItem(
                        leading = { Icon(Icons.Filled.Payments, null, tint = Primary) },
                        title = "Payment methods",
                        subtitle = "Cards, details",
                        onClick = { navController?.navigate(Screen.PaymentsScreen.route) }
                    )
                }

                // ---------- Секция: Безопасность ----------
                Spacer(Modifier.height(12.dp))
                SectionCard(title = "Security") {
                    ChevronItem(
                        leading = { Icon(Icons.Filled.Lock, null, tint = Primary) },
                        title = "PIN-cod",
                        subtitle = "Change PIN for transfer",
                        onClick = { /* navController?.navigate(Screen.ChangePin.route) */ }
                    )
                    Divider(color = SurfaceAlt)
                    SwitchItem(
                        leading = { Icon(Icons.Filled.Fingerprint, null, tint = Primary) },
                        title = "Biometric",
                        subtitle = "Confirm with fingerprint/face",
                        checked = biometricEnabled,
                        onCheckedChange = { biometricEnabled = it }
                    )
                    Divider(color = SurfaceAlt)
                    SliderItem(
                        leading = { Icon(Icons.Filled.MonetizationOn, null, tint = Primary) },
                        title = "Fast Send Limit",
                        subtitle = "Maximum without re-entering PIN",
                        value = quickSendLimit,
                        onValueChange = { quickSendLimit = it },
                        valueRange = 50f..2000f,
                        format = { v -> "${v.toInt()} TJS" }
                    )
                }

                // ---------- Секция: Уведомления ----------
                Spacer(Modifier.height(12.dp))
                SectionCard(title = "Notifications") {
                    SwitchItem(
                        leading = { Icon(Icons.Filled.Notifications, null, tint = Primary) },
                        title = "Push-notifications",
                        subtitle = "Transfers, account logins",
                        checked = pushEnabled,
                        onCheckedChange = { pushEnabled = it }
                    )
                    Divider(color = SurfaceAlt)
                    SwitchItem(
                        leading = { Icon(Icons.Filled.Info, null, tint = Primary) },
                        title = "Offers and promotions",
                        subtitle = "Marketing notifications",
                        checked = marketingEnabled,
                        onCheckedChange = { marketingEnabled = it }
                    )
                }

                // ---------- Секция: Интерфейс ----------
                Spacer(Modifier.height(12.dp))
                SectionCard(title = "Interface") {
                    ChevronItem(
                        leading = { Icon(Icons.Filled.Language, null, tint = Primary) },
                        title = "Language",
                        subtitle = language,
                        onClick = { showLangSheet = true }
                    )
                    Divider(color = SurfaceAlt)
                    ChevronItem(
                        leading = { Icon(Icons.Filled.MonetizationOn, null, tint = Primary) },
                        title = "Currency",
                        subtitle = currency,
                        onClick = { showCurrencySheet = true }
                    )
                }

                // ---------- Секция: О приложении ----------
                Spacer(Modifier.height(12.dp))
                SectionCard(title = "About programm") {
                    ChevronItem(
                        leading = { Icon(Icons.Filled.Info, null, tint = Primary) },
                        title = "Vercion",
                        subtitle = "v1.0.0 (build 1)",
                        onClick = { /* показать changelog */ }
                    )
                }

                // ---------- Опасная зона ----------
                Spacer(Modifier.height(12.dp))
                SectionCard {
                    ListItem(
                        headlineContent = {
                            Text("Log out grom programm", color = Danger, fontWeight = FontWeight.SemiBold)
                        },
                        leadingContent = {
                            Icon(Icons.Filled.Logout, null, tint = Danger)
                        },
                        trailingContent = {
                            Icon(Icons.Filled.KeyboardArrowRight, null, tint = Danger)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLogoutDialog = true },
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                }

                Spacer(Modifier.height(24.dp))
            }

            // ---------- Листы выбора ----------
            if (showLangSheet) {
                SimplePickerSheet(
                    title = "Select labguage",
                    options = listOf("Russian", "Tajik", "English"),
                    selected = language,
                    onSelect = { language = it; showLangSheet = false },
                    onDismiss = { showLangSheet = false }
                )
            }
            if (showCurrencySheet) {
                SimplePickerSheet(
                    title = "Display currency",
                    options = listOf("TJS", "USD", "RUB"),
                    selected = currency,
                    onSelect = { currency = it; showCurrencySheet = false },
                    onDismiss = { showCurrencySheet = false }
                )
            }

            // ---------- Диалог выхода ----------
            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    title = { Text("Log out of account?") },
                    text = { Text("You will be able to log in again using your phone number.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showLogoutDialog = false
                            // TODO: очистить сессию/кеш и перейти на Welcome
                            // navController?.navigate(Screen.WelcomeScreen.route) { popUpTo(0) }
                            Toast.makeText(context, "Logout (demo)", Toast.LENGTH_SHORT).show()
                        }) { Text("Выйти", color = Danger) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}


@Composable
private fun SectionCard(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        if (!title.isNullOrBlank()) {
            Text(
                title,
                color = Muted,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            elevation = CardDefaults.elevatedCardElevation(1.dp)
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ChevronItem(
    leading: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, color = On, fontWeight = FontWeight.SemiBold) },
        supportingContent = { if (!subtitle.isNullOrBlank()) Text(subtitle, color = Muted) },
        leadingContent = leading,
        trailingContent = { Icon(Icons.Filled.KeyboardArrowRight, null, tint = Muted) },
        colors = ListItemDefaults.colors(containerColor = Surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}

@Composable
private fun SwitchItem(
    leading: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title, color = On, fontWeight = FontWeight.SemiBold) },
        supportingContent = { if (!subtitle.isNullOrBlank()) Text(subtitle, color = Muted) },
        leadingContent = leading,
        trailingContent = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
        colors = ListItemDefaults.colors(containerColor = Surface)
    )
}

@Composable
private fun SliderItem(
    leading: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    format: (Float) -> String
) {
    Column {
        ListItem(
            headlineContent = { Text(title, color = On, fontWeight = FontWeight.SemiBold) },
            supportingContent = { if (!subtitle.isNullOrBlank()) Text(subtitle, color = Muted) },
            leadingContent = leading,
            trailingContent = { Text(format(value), color = Muted) },
            colors = ListItemDefaults.colors(containerColor = Surface)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimplePickerSheet(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(title, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontWeight = FontWeight.SemiBold)
        options.forEachIndexed { index, opt ->
            ListItem(
                headlineContent = { Text(opt) },
                trailingContent = {
                    if (opt == selected) {
                        Text("Selected", color = Primary)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSelect(opt)
                    },
                colors = ListItemDefaults.colors(containerColor = Surface)
            )
            if (index != options.lastIndex) Divider(color = SurfaceAlt)
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Превью ----------
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun PreviewSettingsScreen() {
    SettingsScreen(navController = rememberNavController())
}
