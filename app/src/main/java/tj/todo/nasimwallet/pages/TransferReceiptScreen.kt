@file:Suppress("UnusedImport")

package tj.todo.nasimwallet.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tj.todo.nasimwallet.navigation.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransferReceiptScreen(
    navController: NavHostController,
    amount: Double,
    senderPhone: String,
    receiverName: String?="User",
    receiverPhone: String,
    date: Date = Date(),
    @DrawableRes illustrationResId: Int? = null,
) {
    BackHandler(enabled = true) {navController.navigate(Screen.HomeScreen.route){ popUpTo(0) { inclusive = true } // эквивалентно почистить всё
        launchSingleTop = true}
        }
    val bgTop = Color(0xFFEAF3FF)
    val bgBottom = Color(0xFFFFFFFF)
    val primary = Color(0xFF1A87DD)
    val success = Color(0xFF22C55E)
    val textMain = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)
    val cardBg = Color(0xFFFFFFFF)

    val formattedDate = SimpleDateFormat("dd.MM.yyyy • HH:mm", Locale.getDefault()).format(date)
    val amountText = "%,.2f TJS".format(Locale.US, amount)

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(bgTop, bgBottom),
                    tileMode = TileMode.Clamp
                )
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Иллюстрация / аватар
            if (illustrationResId != null) {
                Image(
                    painter = painterResource(illustrationResId),
                    contentDescription = null,
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .shadow(12.dp, RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                // fallback: градиентный круг с галочкой
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(success.copy(alpha = 0.25f), Color.White),
                                radius = 220f
                            )
                        )
                        .border(2.dp, success.copy(alpha = 0.6f), CircleShape)
                        .shadow(10.dp, CircleShape, clip = false),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = rememberVectorPainter(Icons.Filled.Check),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Translation completed",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = textMain
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = formattedDate,
                fontSize = 14.sp,
                color = textSecondary
            )

            Spacer(Modifier.height(18.dp))


            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = amountText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )

                    Spacer(Modifier.height(16.dp))

                    InfoRow(title = "Reciever", value = "$receiverName • $receiverPhone", textMain, textSecondary)
                    Spacer(Modifier.height(8.dp))
                    InfoRow(title = "Sender", value = senderPhone.toString(), textMain, textSecondary)


                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Bank commission: 0 TJS",
                fontSize = 13.sp,
                color = textSecondary,
                textAlign = TextAlign.Center
            )
        }


        Button(
            onClick = {navController.navigate(Screen.HomeScreen.route){popUpTo(0) { inclusive = true }
                launchSingleTop = true} },
            colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Done", fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun InfoRow(
    title: String,
    value: String,
    textMain: Color,
    textSecondary: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, fontSize = 12.sp, color = textSecondary)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 16.sp, color = textMain, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun TransferReceiptScreenPreview() {
    // НИЧЕГО не берём из темы — просто для превью
    MaterialTheme {
        TransferReceiptScreen(
            navController = rememberNavController(),
            amount = 125.50,
            senderPhone = "+992111111111",
            receiverName = "Азизбек",
            receiverPhone = "+992900000000",
        )
    }
}
