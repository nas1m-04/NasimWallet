package tj.todo.nasimwallet.Repository


import android.os.Build
import androidx.annotation.RequiresApi
import com.google.firebase.Timestamp
import tj.todo.nasimwallet.data.UiTx
import tj.todo.nasimwallet.pages.TxStatus
import tj.todo.nasimwallet.utilities.dayTitleAndOrder
import tj.todo.nasimwallet.utilities.formatTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.String
import com.google.firebase.firestore.DocumentSnapshot as DocSnap


@RequiresApi(Build.VERSION_CODES.O)
private fun parseDateFlexible(anyTs: Any?): Date? {
    try {
        when (anyTs) {
            is Timestamp -> {
                val d = anyTs.toDate()

                return d
            }
            is Number -> {
                val v = anyTs.toLong()
                val millis = if (v in 1_000_000_000L..99_999_999_999L) v * 1000 else v
                val d = Date(millis)

                return d
            }
            is String -> {
                val s = anyTs.trim()
                if (s.all { it.isDigit() }) {
                    val v = s.toLongOrNull()
                    if (v != null) {
                        val millis = if (s.length in 10..11) v * 1000 else v
                        val d = Date(millis)
                        return d
                    }
                }
                runCatching {
                    val d = Date.from(java.time.OffsetDateTime.parse(s).toInstant())
                    return d
                }
                runCatching {
                    val d = Date.from(java.time.Instant.parse(s))

                    return d
                }
                val patterns = listOf(
                    "dd.MM.yyyy_HH:mm:ss",
                    "dd.MM.yyyy HH:mm:ss",
                    "yyyy-MM-dd HH:mm:ss",
                    "yyyy/MM/dd HH:mm:ss"
                )
                for (p in patterns) {
                    val sdf = SimpleDateFormat(p, Locale.getDefault()).apply { isLenient = false }
                    val d = runCatching { sdf.parse(s) }.getOrNull()
                    if (d != null) {

                        return d
                    }
                }
            }
        }
    } catch (t: Throwable) {

    }
    return null
}

@RequiresApi(Build.VERSION_CODES.O)
fun DocSnap.ToUiTx(
    isIncome: Boolean
): UiTx? {
    val from = getString("from")
    val to = getString("to")
    val amountStr = getDouble("amount")
    val tsAny = get("timestamp")


    from.isNullOrBlank() || to.isNullOrBlank()

    val ts = parseDateFlexible(tsAny)

    val (dayTitle, dayOrder) = dayTitleAndOrder(ts)
    val title = if (isIncome) "Перевод от $from" else "Перевод $to"
    val subtitle = "${formatTime(ts)} · ${if (isIncome) from else to}"


    return UiTx(
        id = id,
        title = title,
        subtitle = subtitle,
        amount = amountStr ?: 0.0,
        isIncome = isIncome,
        status = TxStatus.Success,
        dayTitle = dayTitle,
        dayOrder = dayOrder
    )
}
