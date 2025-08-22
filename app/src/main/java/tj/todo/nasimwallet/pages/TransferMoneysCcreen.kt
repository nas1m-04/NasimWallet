package tj.todo.nasimwallet.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import tj.todo.nasimwallet.navigation.Screen
import tj.todo.nasimwallet.shared_pref.MySharedPref

// + Firestore для проверки существования пользователя
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

// Утилита: берёт только цифры и возвращает последние 9 (локальный таджикский номер)
private fun String.toTjLocal9(): String = filter { it.isDigit() }.takeLast(9)

enum class TransferSource { Wallet, Card }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferMoneyScreen(
    onBack: () -> Unit = {},
    navController: NavController,
    prefilledPhone: String? = null,
    prefilledName: String? = null
) {
    // Цвета
    val primaryColor = Color(0xFF1A87DD)
    val disabledGray = Color(0xFFBFC5C9)
    val backgroundColor = Color.White
    val textColor = Color.Black

    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // Snackbar для сообщений об ошибках/подтверждениях
    val snackbarHostState = remember { SnackbarHostState() }

    var isLoading by remember { mutableStateOf(false) }

    var cardBalance by rememberSaveable { mutableStateOf("0") }
    var walletBalance by rememberSaveable { mutableStateOf(MySharedPref.getBalance()) }
    var source by rememberSaveable { mutableStateOf(TransferSource.Wallet) }

    // Телефон: храним ТОЛЬКО 9 цифр (без +992)
    val phonePrefix = "+992 "
    val requiredLen = 9
    var phoneDigits by rememberSaveable(prefilledPhone) {
        mutableStateOf(prefilledPhone?.toTjLocal9().orEmpty())
    }

    // Ошибка по телефону (например, "пользователь не найден")
    var phoneError by remember { mutableStateOf<String?>(null) }

    // Префилл из аргумента
    LaunchedEffect(prefilledPhone) {
        if (!prefilledPhone.isNullOrBlank()) {
            phoneDigits = prefilledPhone.toTjLocal9()
        }
    }

    // Сумма/заметка
    var amountText by rememberSaveable { mutableStateOf("0") }
    var note by rememberSaveable { mutableStateOf("") }

    val available = (if (source == TransferSource.Wallet) walletBalance else cardBalance)
        .toDoubleOrNull() ?: 0.0
    val amountTJS = amountText.toDoubleOrNull() ?: 0.0

    val isAmountValid = amountTJS > 0 && amountTJS <= available
    val isPhoneValid = phoneDigits.length == requiredLen
    val canSend = isAmountValid && isPhoneValid && !isLoading

    var showSheet by remember { mutableStateOf(false) }

    // ---- SCAFFOLD С СОСТОЯНИЕМ SNACKBAR ----
    Scaffold(
        modifier = Modifier.background(backgroundColor),
        containerColor = backgroundColor,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Transfer", color = textColor) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textColor
                        )
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    if (isLoading) return@Button
                    focus.clearFocus()

                    val from = MySharedPref.getMobilePhone()
                    val to = "+992$phoneDigits"
                    val amt = amountTJS

                    // обнулим прошлую ошибку по телефону
                    phoneError = null
                    isLoading = true

                    scope.launch {
                        // 1) Проверяем существование получателя
                        val exists = try {
                            Firebase.firestore
                                .collection("users")
                                .document(to)
                                .get()
                                .await()
                                .exists()
                        } catch (e: Exception) {
                            // проблемы сети/доступа — сообщим
                            isLoading = false
                            snackbarHostState.showSnackbar("Ошибка сети. Повторите попытку.")
                            return@launch
                        }

                        if (!exists) {
                            isLoading = false
                            phoneError = "Пользователь не найден"
                            snackbarHostState.showSnackbar("Получатель $to не найден")
                            return@launch
                        }

                        // 2) Делаем перевод (Cloud Function)
                        transferMoney(
                            senderPhone = from,
                            receiverPhone = to,
                            amount = amt
                        ) { success, message ->
                            scope.launch {
                                isLoading = false
                                if (success) {
                                    navController.navigate(
                                        Screen.TransferReceiptScreen.withArgs(from, to, amt)
                                    ) {
                                        popUpTo(Screen.TransferMoneyScreen.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    // Покажем текст ошибки от бэкенда
                                    snackbarHostState.showSnackbar(
                                        message.ifBlank { "Не удалось выполнить перевод" }
                                    )
                                }
                            }
                        }
                    }
                },
                enabled = canSend,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canSend) primaryColor else disabledGray,
                    contentColor = Color.White,
                    disabledContainerColor = disabledGray,
                    disabledContentColor = Color.White
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Идёт перевод…")
                } else {
                    val text = if (amountTJS > 0) "Transfer $amountTJS TJS" else "Transfer"
                    Text(text)
                }
            }
        }
    ) { padding ->
        // Контент + оверлей загрузки
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Payment method", fontSize = 12.sp, color = Color.Gray)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 1.dp,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            focus.clearFocus()
                            showSheet = true
                        }
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${available.toDouble()} TJS",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = primaryColor
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (source == TransferSource.Wallet) "Wallet Nasim •1234" else "Mastercard •0000",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                        Text("Change", color = primaryColor)
                    }
                }

                // Телефон с префиксом +992 и маской xx xxx xx xx
                OutlinedTextField(
                    value = phoneDigits,
                    onValueChange = { newValue ->
                        phoneError = null // очищаем ошибку при изменении
                        phoneDigits = newValue.filter { it.isDigit() }.take(requiredLen)
                    },
                    label = { Text("Receiver number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    visualTransformation = TajikPhoneVisualTransformation(
                        prefix = phonePrefix,
                        prefixStyle = SpanStyle(color = Color.Gray)
                    ),
                    isError = phoneDigits.isEmpty() || phoneError != null,
                    supportingText = {
                        when {
                            phoneError != null -> Text(phoneError!!, color = Color.Red)
                            phoneDigits.isEmpty() -> Text("Введите номер получателя", color = Color.Gray)
                        }
                    }
                )

                // Сумма с форматированием
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        amountText = digits.trimStart('0').ifEmpty { "0" }.take(9)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    visualTransformation = TjsVisualTransformation,
                    isError = amountText.isNotEmpty() && !isAmountValid,
                    supportingText = {
                        if (!isAmountValid && amountText.isNotEmpty())
                            Text(
                                "Not available balance (available ${available.toDouble()})",
                                color = Color.Red
                            )
                    }
                )

                Text("Bank does not take any commission")
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Unspecified,
                        imeAction = ImeAction.Next
                    ),
                    label = { Text("Message to recipient") }
                )
            }

            // -------- ЛОАДЕР-ОВЕРЛЕЙ (поверх всего) --------
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x66000000)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }

    // Лист выбора способа оплаты
    PaymentMethodSheet(
        show = showSheet,
        source = source,
        onSelect = { selected -> source = selected },
        onDismiss = { showSheet = false }
    )
}

/** Низовой лист с выбором Wallet / Card */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentMethodSheet(
    show: Boolean,
    source: TransferSource,
    onSelect: (TransferSource) -> Unit,
    onDismiss: () -> Unit
) {
    if (!show) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Text(
            "Choose payment method",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        @Composable
        fun ItemRow(
            title: String,
            subtitle: String,
            isSelected: Boolean,
            onClick: () -> Unit
        ) {
            ListItem(
                headlineContent = { Text(title) },
                supportingContent = { Text(subtitle) },
                trailingContent = { RadioButton(selected = isSelected, onClick = onClick) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
            )
        }

        ItemRow(
            title = "Wallet",
            subtitle = "Balance • Nasim",
            isSelected = source == TransferSource.Wallet,
            onClick = {
                onSelect(TransferSource.Wallet)
                onDismiss()
            }
        )
        ItemRow(
            title = "Card",
            subtitle = "Mastercard •0000",
            isSelected = source == TransferSource.Card,
            onClick = {
                onSelect(TransferSource.Card)
                onDismiss()
            }
        )

        Spacer(Modifier.height(16.dp))
    }
}

/**
 * Маска телефона для Таджикистана:
 * Рендерит серый префикс "+992 " и группирует цифры как "xx xxx xx xx".
 * В состоянии поля храним ТОЛЬКО цифры после префикса (до 9 символов).
 */
class TajikPhoneVisualTransformation(
    private val prefix: String,
    private val prefixStyle: SpanStyle
) : VisualTransformation {

    private val boundaries = intArrayOf(2, 5, 7) // => "xx xxx xx xx"

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }

        val formattedTail = buildString {
            for (i in digits.indices) {
                append(digits[i])
                if ((i + 1) in boundaries && i + 1 < digits.length) {
                    append(' ')
                }
            }
        }

        val out = buildAnnotatedString {
            pushStyle(prefixStyle)
            append(prefix)
            pop()
            append(formattedTail)
        }

        val prefixLen = prefix.length

        val offsetMapping = object : OffsetMapping {
            fun spacesBefore(k: Int): Int {
                var s = 0
                for (b in boundaries) if (k > b) s++
                return s
            }

            override fun originalToTransformed(originalOffset: Int): Int {
                val spaces = spacesBefore(originalOffset)
                return prefixLen + originalOffset + spaces
            }

            override fun transformedToOriginal(transformedOffset: Int): Int {
                if (transformedOffset <= prefixLen) return 0
                val tailPos = transformedOffset - prefixLen
                var low = 0
                var high = digits.length
                var ans = 0
                while (low <= high) {
                    val mid = (low + high) / 2
                    val need = mid + spacesBefore(mid)
                    if (need <= tailPos) {
                        ans = mid
                        low = mid + 1
                    } else {
                        high = mid - 1
                    }
                }
                return ans.coerceIn(0, digits.length)
            }
        }

        return TransformedText(out, offsetMapping)
    }
}

private object TjsVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }
        val grouped = digits.reversed().chunked(3).joinToString(" ").reversed().trim()
        val suffix = " TJS"
        val transformedString = if (grouped.isEmpty()) "" else grouped + suffix
        val numberLen = grouped.length

        fun transformedIndexForDigits(d: Int): Int {
            var di = 0
            var i = 0
            while (i < numberLen && di < d) {
                if (grouped[i].isDigit()) di++
                i++
            }
            return i
        }

        fun digitsCountAtTransformedIndex(t: Int): Int {
            val clamped = t.coerceIn(0, numberLen)
            var di = 0
            for (i in 0 until clamped) if (grouped[i].isDigit()) di++
            return di
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(originalOffset: Int): Int {
                val safe = originalOffset.coerceIn(0, digits.length)
                return transformedIndexForDigits(safe)
            }

            override fun transformedToOriginal(transformedOffset: Int): Int {
                val clamped = transformedOffset.coerceIn(0, numberLen)
                return digitsCountAtTransformedIndex(clamped)
            }
        }

        return TransformedText(AnnotatedString(transformedString), offsetMapping)
    }
}

fun transferMoney(
    senderPhone: String,
    receiverPhone: String,
    amount: Double,
    onResult: (Boolean, String) -> Unit
) {
    val data = hashMapOf(
        "senderPhone" to senderPhone,
        "receiverPhone" to receiverPhone,
        "amount" to amount
    )

    FirebaseFunctions.getInstance("us-central1")
        .getHttpsCallable("transferBalance")
        .call(data)
        .addOnSuccessListener { result ->
            val res = result.data as? Map<*, *> ?: emptyMap<String, Any>()
            onResult(true, res["message"]?.toString() ?: "ok")
        }
        .addOnFailureListener { e ->
            onResult(false, e.message ?: "Unknown error")
        }
}

@Composable
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
fun PreviewTransferScreen() {
    TransferMoneyScreen(navController = rememberNavController())
}
