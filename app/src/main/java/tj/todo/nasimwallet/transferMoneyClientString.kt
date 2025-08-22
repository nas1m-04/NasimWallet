package tj.todo.nasimwallet

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

suspend fun transferMoneyClientString(
    senderPhone: String,
    receiverPhone: String,
    amount: Double
) {
    require(amount > 0)
    require(senderPhone != receiverPhone)

    val db = Firebase.firestore
    val users = db.collection("users")
    val sRef = users.document(senderPhone)
    val rRef = users.document(receiverPhone)

    db.runTransaction { tx ->
        val sSnap = tx.get(sRef)
        val rSnap = tx.get(rRef)
        if (!sSnap.exists()) throw IllegalStateException("Sender not found")
        if (!rSnap.exists()) throw IllegalStateException("Receiver not found")

        fun toNum(v: Any?): Double = when (v) {
            is Number -> v.toDouble()
            is String -> v.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }

        val sBal = toNum(sSnap.get("balance"))
        val rBal = toNum(rSnap.get("balance"))

        if (sBal < amount) throw IllegalStateException("Insufficient funds")

        tx.update(sRef, "balance", (sBal - amount).toString())
        tx.update(rRef, "balance", (rBal + amount).toString())
        null
    }.await()
}
