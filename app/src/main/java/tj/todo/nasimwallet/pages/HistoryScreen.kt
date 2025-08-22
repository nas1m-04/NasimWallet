
package tj.todo.nasimwallet.pages

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import tj.todo.nasimwallet.Repository.ToUiTx
import tj.todo.nasimwallet.data.UiTx

import tj.todo.nasimwallet.shared_pref.MySharedPref
import tj.todo.nasimwallet.utilities.dayTitleAndOrder
import tj.todo.nasimwallet.utilities.formatMoney
import tj.todo.nasimwallet.utilities.formatTime
import kotlin.math.absoluteValue
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

// ---------- ЛОГИ ----------
private const val TAG = "с"

// ---------- Цвета ----------
private val AppPrimary = Color(0xFF1A87DD)
private val AppBg = Color.White
private val AppSurface = Color.White
private val AppSurfaceAlt = Color(0xFFF5F7FB)
private val AppOn = Color(0xFF0F172A)
private val AppMuted = Color(0xFF64748B)
private val Income = Color(0xFF16A34A)
private val Outcome = Color(0xFFDC2626)
private val Pending = Color(0xFFCA8A04)
private val Failed = Color(0xFF991B1B)

private val LightColors = lightColorScheme(
    primary = AppPrimary,
    background = AppBg,
    surface = AppSurface,
    onPrimary = Color.White,
    onBackground = AppOn,
    onSurface = AppOn
)

// ---------- Модели ----------
enum class TxStatus { Success, Pending, Failed }
enum class TxFilter { All, Incoming, Outgoing }


// ---------- Экран ----------
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController? = null,
    modifier: Modifier =Modifier,
    onSearchChange: (String) -> Unit = {},
    onFilterChange: (TxFilter) -> Unit = {},
    onCalendarClick: () -> Unit = {},
    onTxClick: (UiTx) -> Unit = {}
) {
    MaterialTheme(colorScheme = LightColors) {
        var search by remember { mutableStateOf("") }
        var filter by remember { mutableStateOf(TxFilter.All) }

        var items by remember { mutableStateOf<List<UiTx>>(emptyList()) }
        val myPhone = remember {
             MySharedPref.getMobilePhone()
        }

        // Подписка на входящие/исходящие
        DisposableEffect(myPhone) {
            val db = Firebase.firestore

            var regIncoming: ListenerRegistration? = null
            var regOutgoing: ListenerRegistration? = null

            var incoming: List<UiTx> = emptyList()
            var outgoing: List<UiTx> = emptyList()

            fun mergeAndSet() {
                val map = LinkedHashMap<String, UiTx>()
                (incoming + outgoing).forEach { map[it.id] = it }
                items = map.values.sortedByDescending { it.dayOrder }
            }

            // INCOMING
            regIncoming = db.collection("transactions")
                .whereEqualTo("to", myPhone)
                .addSnapshotListener { snap, e ->
                    if (e != null) {
                        return@addSnapshotListener
                    }

                    incoming = snap?.documents?.mapNotNull { doc ->
                        try {
                            val tx = doc.ToUiTx(isIncome = true)
                            if (tx == null) {

                            } else {
                            }
                            tx
                        } catch (t: Throwable) {
                            null
                        }
                    } ?: emptyList()
                    mergeAndSet()
                }

            // OUTGOING
            regOutgoing = db.collection("transactions")
                .whereEqualTo("from", myPhone)
                .addSnapshotListener { snap, e ->
                    if (e != null) {

                        return@addSnapshotListener
                    }

                    outgoing = snap?.documents?.mapNotNull { doc ->

                            val tx = doc.ToUiTx(isIncome = false)
                            if (tx == null) {
                                Log.w(TAG, "OUTGOING doc '${doc.id}' -> toUiTx() returned null (missing required fields)")
                            } else {
                                Log.d(TAG, "OUTGOING doc '${doc.id}' mapped: amount=${tx.amount}, title='${tx.title}', dayOrder=${tx.dayOrder}")
                            }
                            tx
                    } ?: emptyList()
                    mergeAndSet()
                }

            onDispose {

            }
        }

        // Фильтрация/поиск
        val filtered = remember(items, search, filter) {
            val res = items.filter {
                val byText = search.isBlank()
                        || it.title.contains(search, true)
                        || it.subtitle.contains(search, true)
                val byFilter = when (filter) {
                    TxFilter.All -> true
                    TxFilter.Incoming -> it.isIncome
                    TxFilter.Outgoing -> !it.isIncome
                }
                byText && byFilter
            }

            res
        }

        val incomeSum = filtered.filter { it.isIncome }.sumOf { it.amount }
        val outcomeSum = filtered.filter { !it.isIncome }.sumOf { it.amount }
        val total = incomeSum - outcomeSum
        val opsCount = filtered.size

        val grouped = filtered.groupBy { it.dayTitle }
            .toList()
            .sortedByDescending { (_, list) -> list.firstOrNull()?.dayOrder ?: 0 }

        Scaffold(
            containerColor = AppBg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("История операций", fontWeight = FontWeight.SemiBold)
                            Text("Платежи и переводы", style = MaterialTheme.typography.bodySmall, color = AppMuted)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBg)
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(AppBg)
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Верхняя карточка + поиск
                item {
                    HeroSummaryCard(
                        total = total,
                        income = incomeSum,
                        outcome = outcomeSum,
                        opsCount = opsCount,
                        periodLabel = "Сегодня",

                    )
                    Spacer(Modifier.height(12.dp))
                    SearchAndFiltersRow(
                        search = search,
                        onSearch = {
                            search = it
                            onSearchChange(it)
                            Log.d(TAG, "Search changed: '$it'")
                        },
                        selected = filter,
                        onSelect = {
                            filter = it
                            onFilterChange(it)
                            Log.d(TAG, "Filter changed: $it")
                        },
                        onCalendarClick = onCalendarClick
                    )
                    Spacer(Modifier.height(8.dp))
                }

                // Секции по дням
                grouped.forEach { (dayTitle, list) ->
                    stickyHeader(key = "header_$dayTitle") { DayHeader(dayTitle) }
                    itemsIndexed(list, key = { _, item -> item.id }) { idx, tx ->
                        TxRow(tx, onClick = {
                            Log.d(TAG, "Tx clicked id='${tx.id}', amount=${tx.amount}, income=${tx.isIncome}")
                            onTxClick(tx)
                        })
                        if (idx != list.lastIndex) Divider(color = AppSurfaceAlt)
                    }
                }
            }
        }
    }
}

// ---------- Компоненты UI ----------
@Composable
private fun HeroSummaryCard(
    total: Double,
    income: Double,
    outcome: Double,
    opsCount: Int,
    periodLabel: String = "Сегодня",
    onInfoClick: () -> Unit = {}
) {
    val total = remember { MySharedPref.getBalance() }
    val grad = Brush.linearGradient(listOf(AppPrimary, Color(0xFF5CB2FF)))
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(Modifier.background(grad).padding(16.dp)) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Итоги за", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    total + " TJS",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("Remainder = Income − Outcome", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatPill("Income", "+${formatMoney(income)}", Icons.Filled.ArrowDownward, Income)
                    StatPill("Expenses", "−${formatMoney(outcome.absoluteValue)}", Icons.Filled.ArrowUpward, Outcome)
                    StatPill("transactions", opsCount.toString(), Icons.Filled.ListAlt, Color.White, forceWhiteIcon = true)
                }
            }
        }
    }
}




@Composable
private fun StatPill(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    forceWhiteIcon: Boolean = false
) {
    val container = Color.White.copy(alpha = 0.18f)
    Surface(shape = RoundedCornerShape(12.dp), color = container, tonalElevation = 0.dp) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (forceWhiteIcon) Color.White else tint)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelMedium)
                Text(value, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SearchAndFiltersRow(
    search: String,
    onSearch: (String) -> Unit,
    selected: TxFilter,
    onSelect: (TxFilter) -> Unit,
    onCalendarClick: () -> Unit
) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        TextField(
            value = search,
            onValueChange = onSearch,
            placeholder = { Text("Search by name or amount", color = AppMuted) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AppPrimary) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AppSurfaceAlt,
                unfocusedContainerColor = AppSurfaceAlt,
                disabledContainerColor = AppSurfaceAlt,
                cursorColor = AppPrimary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = AppOn,
                unfocusedTextColor = AppOn
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChipM3("Все", selected == TxFilter.All) { onSelect(TxFilter.All) }
            FilterChipM3("Входящие", selected == TxFilter.Incoming) { onSelect(TxFilter.Incoming) }
            FilterChipM3("Исходящие", selected == TxFilter.Outgoing) { onSelect(TxFilter.Outgoing) }
            Spacer(Modifier.weight(1f))
            FilledTonalIconButton(
                onClick = onCalendarClick,
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = AppSurfaceAlt)
            ) { Icon(Icons.Filled.CalendarToday, contentDescription = "Выбрать дату", tint = AppOn) }
        }
    }
}

@Composable
private fun FilterChipM3(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        leadingIcon = if (selected) ({
            Box(Modifier.size(6.dp).clip(CircleShape).background(AppPrimary))
        }) else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AppSurfaceAlt,
            selectedLabelColor = AppOn,
            containerColor = Color.Transparent,
            labelColor = AppOn,
            iconColor = AppPrimary
        ),
        shape = RoundedCornerShape(999.dp)
    )
}

@Composable private fun DayHeader(text: String) {
    Surface(modifier = Modifier.fillMaxWidth(), color = AppBg) {
        Text(
            text = text,
            color = AppMuted,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
        )
    }
}

@Composable
private fun TxRow(tx: UiTx, onClick: () -> Unit) {
    val circleBg = if (tx.isIncome) Color(0xFFD1FAE5) else Color(0xFFFFE4E6)
    val arrowTint = if (tx.isIncome) Income else Outcome
    val amountColor = when (tx.status) {
        TxStatus.Success -> if (tx.isIncome) Income else Outcome
        TxStatus.Pending -> Pending
        TxStatus.Failed  -> Failed
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Transparent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(circleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (tx.isIncome) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                contentDescription = null,
                tint = arrowTint
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                tx.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = AppOn,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                tx.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AppMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = (if (tx.isIncome) "+" else "−") + formatMoney(tx.amount) + " TJS",
                color = amountColor,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            StatusPill(tx.status)
        }
    }
}

@Composable
private fun StatusPill(status: TxStatus) {
    val (bg, dot) = when (status) {
        TxStatus.Success -> Color(0xFFE8F5E9) to Income
        TxStatus.Pending -> Color(0xFFFFF7E6) to Pending
        TxStatus.Failed  -> Color(0xFFFFEBEE) to Failed
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(6.dp))
        Text(
            when (status) {
                TxStatus.Success -> "Success"
                TxStatus.Pending -> "Pending"
                TxStatus.Failed  -> "Failed"
            },
            color = AppOn,
            style = MaterialTheme.typography.labelSmall
        )
    }
}







