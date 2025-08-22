package tj.todo.nasimwallet.utilities

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

fun formatMoney(v: Double): String {
    val s = v.toLong().toString()
    val sb = StringBuilder()
    var c = 0
    for (i in s.length - 1 downTo 0) {
        sb.append(s[i]); c++
        if (c == 3 && i != 0) { sb.append(' '); c = 0 }
    }
    return sb.reverse().toString()
}
fun dayTitleAndOrder(date: Date?): Pair<String, Int> {
    if (date == null) return "Без даты" to Int.MIN_VALUE
    val cal = Calendar.getInstance().apply { time = date }
    val now = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

    fun same(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    val title = when {
        same(cal, now) -> "Today"
        same(cal, yesterday) -> "Yesterday"
        else -> SimpleDateFormat("d MMMM yyyy", Locale("ru")).format(date)
    }
    val order = TimeUnit.MILLISECONDS.toDays(date.time).toInt()
    return title to order
}

 fun formatTime(date: Date?): String =
    date?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(it) } ?: "--:--"
