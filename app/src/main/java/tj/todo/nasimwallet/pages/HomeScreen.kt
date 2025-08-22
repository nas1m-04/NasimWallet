package tj.todo.nasimwallet.pages

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import tj.todo.nasimwallet.R
import tj.todo.nasimwallet.data.PhoneContact
import tj.todo.nasimwallet.navigation.Screen
import tj.todo.nasimwallet.shared_pref.MySharedPref
import tj.todo.nasimwallet.utilities.TransferItem
import tj.todo.nasimwallet.utilities.TransferItemView

// -------- Тема/цвета
private val Primary = Color(0xFF2563EB)
private val PrimaryLight = Color(0xFF60A5FA)
private val Bg = Color(0xFFF7F9FC)
private val CardBg = Color.White
private val Muted = Color(0xFF667085)

private val AppTheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    background = Bg,
    onBackground = Color(0xFF0F172A),
    surface = CardBg,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF334155)
)


@Composable
fun HomeScreen(navController: NavController) {
    MaterialTheme(colorScheme = AppTheme) {

        val context = LocalContext.current
        val activity = context as? Activity
        val clipboard = LocalClipboardManager.current

        val phoneNumber = remember {
            MySharedPref.getMobilePhone()
        }
        var balance by remember { mutableStateOf("0.0") }

        var contacts by remember { mutableStateOf(emptyList<PhoneContact>()) }

        var hasContactsPermission by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.READ_CONTACTS
                ) == PackageManager.PERMISSION_GRANTED
            )
        }
        var permissionAsked by remember { mutableStateOf(false) }

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            permissionAsked = true
            hasContactsPermission = granted
        }

        // Грузим контакты при появлении разрешения
        LaunchedEffect(hasContactsPermission) {
            if (hasContactsPermission) {
                contacts = fetchContacts(context)
            }
        }

        // Баланс из Firestore
        LaunchedEffect(phoneNumber) {
            try {
                val db = Firebase.firestore
                val users = db.collection("users")
                val docId = if (phoneNumber.startsWith("+")) phoneNumber else "+992$phoneNumber"
                val snapshot = users.document(docId).get().await()
                val safe = snapshot.getString("balance")?.toDoubleOrNull() ?: 0.0
                MySharedPref.setBalance(safe.toString())
                balance = safe.toString()
            } catch (_: Exception) { /* ignore */ }

        }

        val shouldOpenSettings: Boolean =
            !hasContactsPermission && permissionAsked &&
                    (activity?.let {
                        !ActivityCompat.shouldShowRequestPermissionRationale(
                            it, Manifest.permission.READ_CONTACTS
                        )
                    } ?: false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(brush = Brush.verticalGradient(listOf(Primary, PrimaryLight)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = phoneNumber,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                    }
                    Icon(Icons.Default.Notifications, null, tint = Color.White)
                }
            }

            // «Парящая» карточка баланса
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.elevatedCardElevation(6.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset(y = (-28).dp)
                    .fillMaxWidth()
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Your balance", color = Muted, fontSize = 13.sp)
                            Text(
                                "$balance TJS",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { /* top-up */ },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Top up") }
                    }

                    Spacer(Modifier.height(12.dp))

                    // >>> Пилюли
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Pill(
                            icon = Icons.Default.ContentCopy,
                            text = "Copy number",
                        ) {
                            clipboard.setText(AnnotatedString(phoneNumber))
                            Toast.makeText(
                                context, "Номер скопирован", Toast.LENGTH_SHORT
                            ).show()
                        }
                        Pill(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            text = "Кэшбэк: 1.5%",
                        ) {
                            Toast.makeText(
                                context, "Скоро добавим детали кэшбэка", Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // --- Карты
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cards", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add card",
                    tint = Primary,
                    modifier = Modifier.size(26.dp).clickable { /* add card */ }
                )
            }
            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .width(280.dp)
                            .height(160.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(CardBg),
                        elevation = CardDefaults.elevatedCardElevation(3.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.card2),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                item { AddCardStub { /* add card */ } }
            }

            Spacer(Modifier.height(18.dp))

            // --- Переводы
            Text(
                "Transfers",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TransferItemView(
                        item = TransferItem("New", Primary, icon = Icons.Default.Add),
                        onClick = { navController.navigate(Screen.TransferMoneyScreen.route) }
                    )
                }

                if (!hasContactsPermission) {
                    item {
                        val title =
                            if (shouldOpenSettings) "Open Settings" else "Allow contacts"
                        TransferItemView(
                            item = TransferItem(title, Muted, icon = Icons.Default.Person),
                            onClick = {
                                if (shouldOpenSettings) openAppSettings(context)
                                else permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                            }
                        )
                    }
                } else {
                    items(contacts, key = { it.id }) { c ->
                        val title = c.name.ifBlank { "No name" }
                        TransferItemView(
                            item = TransferItem(name = title, color = Muted),
                            onClick = {
                                val raw = c.numbers.firstOrNull()
                                if (!raw.isNullOrBlank()) {
                                    navController.navigate(
                                        Screen.TransferMoneyScreen.routeWith(
                                            phone = raw, name = c.name
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// --- UI утилиты
@Composable
private fun Pill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        color = Color(0xFFF7FAFF),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(44.dp)
            .clickable { onClick() }

    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = Primary)
            Spacer(Modifier.width(8.dp))
            Text(text, fontSize = 13.sp, color = Color(0xFF1F2A37))
        }
    }
}

@Composable
private fun AddCardStub(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        modifier = Modifier
            .width(220.dp)
            .height(160.dp)
    ) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Add, null, tint = Primary)
            Spacer(Modifier.height(6.dp))
            Text("Добавить карту", color = Muted, fontSize = 13.sp)
        }
    }
}

// --- Контакты
private fun fetchContacts(context: Context): List<PhoneContact> {
    fun normalizePhone(s: String) = s.filter { it.isDigit() }
    fun nameLooksLikePhone(name: String, numbers: List<String>): Boolean {
        val hasLetters = name.any { it.isLetter() }
        if (!hasLetters) return true
        val nameDigits = normalizePhone(name)
        if (nameDigits.isBlank()) return false
        val phoneDigits = numbers.map(::normalizePhone).toSet()
        return nameDigits in phoneDigits
    }

    val map = LinkedHashMap<Long, MutableList<String>>()
    val names = HashMap<Long, String>()
    var rows = 0

    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )

    val start = System.currentTimeMillis()
    try {
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection, null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY + " COLLATE LOCALIZED ASC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
            val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                rows++
                val id = cursor.getLong(idIdx)
                val rawName = cursor.getString(nameIdx)?.trim().orEmpty()
                val number = cursor.getString(numIdx)?.trim().orEmpty()

                if (rawName.isNotBlank()) names[id] = rawName
                if (number.isNotBlank()) map.getOrPut(id) { mutableListOf() }.add(number)
            }
        } ?: Log.w("HomeScreen", "query returned NULL cursor")
    } catch (t: Throwable) {
        Log.e("HomeScreen", "fetchContacts(): query failed", t)
    }

    val list = buildList {
        for ((id, nums) in map) {
            val name = names[id]?.trim().orEmpty()
            if (name.isBlank()) continue
            val uniqNums = nums.map(::normalizePhone).filter { it.isNotBlank() }.distinct()
            if (uniqNums.isEmpty()) continue
            if (nameLooksLikePhone(name, nums)) continue

            add(PhoneContact(id = id, name = name, numbers = nums.distinct()))
        }
    }.sortedBy { it.name.lowercase() }

    val elapsed = System.currentTimeMillis() - start
    Log.d("HomeScreen", "fetchContacts(): rows=$rows, uniqueContacts=${list.size}, elapsedMs=$elapsed")
    return list
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null))
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
