package tj.todo.nasimwallet.utilities

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class TransferItem(
    val name: String,
    val color: Color,
    val icon: ImageVector? = null,
    val badgeCount: Int = 0
)

@Composable
fun TransferItemView(
    item: TransferItem,
    onClick: (() -> Unit)? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .clickable {
                    onClick?.invoke()
                }
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(item.color),
            contentAlignment = Alignment.Center
        ) {
            if (item.icon != null) {
                IconButton(onClick = { onClick?.invoke() }) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                val initials = item.name
                    .split(" ")
                    .mapNotNull { it.firstOrNull()?.toString() }
                    .take(2)
                    .joinToString("")
                Text(initials, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            if (item.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .background(Color(0xFFFF6D00), CircleShape)
                        .size(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = item.name,
            fontSize = 12.sp,
            maxLines = 1,
            modifier = Modifier.width(64.dp),
            textAlign = TextAlign.Center
        )
    }
}
