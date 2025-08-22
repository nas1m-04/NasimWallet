package tj.todo.nasimwallet.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.lightColorScheme

// -------- фиксированные светлые цвета (не реагируют на dark mode) --------
private val Primary = Color(0xFF1A87DD)
private val White = Color(0xFFFFFFFF)
private val Black = Color(0xFF0F172A)
private val Muted = Color(0xFF667085)
private val Outline = Color(0xFFCBD5E1)
private val Divider = Color(0xFFE5E7EB)
private val SurfaceAlt = Color(0xFFF5F7FB)

// Локальная светлая палитра для этого экрана
private val FixedLight = lightColorScheme(
    primary = Primary,
    onPrimary = White,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = Black
)

@Composable
fun PaymentsScreen() {
    // ВАЖНО: локально переопределяем MaterialTheme на фиксированный светлый
    MaterialTheme(colorScheme = FixedLight) {
        val tabs = listOf("Платежи", "Переводы")
        var selectedTabIndex by remember { mutableStateOf(0) }
        var searchText by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
        ) {
            // Заголовок
            Text(
                text = "Платежи и переводы",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Black,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )

            // Поиск
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Поиск по категориям и операторам", color = Muted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Muted) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Outline,
                    unfocusedBorderColor = Outline,
                    disabledBorderColor = Outline,
                    focusedTextColor = Black,
                    unfocusedTextColor = Black,
                    cursorColor = Primary,
                    focusedContainerColor = White,
                    unfocusedContainerColor = White,
                    disabledContainerColor = White
                )
            )

            // Табы (всегда белый фон и чёрный текст)
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = White,
                contentColor = Black,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = Primary
                    )
                },
                divider = { HorizontalDivider(color = Divider) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, color = Black) },
                        selectedContentColor = Black,
                        unselectedContentColor = Muted
                    )
                }
            }

            if (selectedTabIndex == 0) {
                PaymentCategoryList()
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Экран переводов", color = Black)
                }
            }
        }
    }
}

@Composable
fun PaymentCategoryList() {
    val paymentCategories = listOf(
        PaymentCategory("Мобильный", Icons.Default.PhoneIphone, color = Primary),
        PaymentCategory("Интернет и ТВ", Icons.Default.Wifi, color = Primary),
        PaymentCategory("Оплата по QR", Icons.Default.QrCodeScanner, color = Primary),
        PaymentCategory("ЖКХ", Icons.Default.Home, color = Primary),
        PaymentCategory("Транспорт", Icons.Default.DirectionsCar, color = Primary),
        PaymentCategory("Игры", Icons.Default.SportsEsports, color = Primary),
        PaymentCategory("Благотворительность", Icons.Default.FamilyRestroom, color = Primary),
        PaymentCategory("Штрафы ГИБДД", Icons.Default.Receipt, color = Primary),
        PaymentCategory("Другое", Icons.Default.MoreHoriz, color = Primary)
    )

    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .background(White)) {
        items(paymentCategories.size) { index ->
            PaymentCategoryItem(paymentCategories[index])
            HorizontalDivider(color = Divider)
        }
    }
}

data class PaymentCategory(val title: String, val icon: ImageVector, val color: Color)

@Composable
fun PaymentCategoryItem(category: PaymentCategory) {
    ListItem(
        headlineContent = { Text(category.title, color = Black) },
        leadingContent = {
            Icon(
                imageVector = category.icon,
                contentDescription = category.title,
                tint = category.color,
                modifier = Modifier.size(28.dp)
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = White,
            headlineColor = Black,
            leadingIconColor = category.color
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: обработка нажатия */ }
            .background(White)
            .padding(horizontal = 0.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewPaymentsScreen() {
    PaymentsScreen()
}
