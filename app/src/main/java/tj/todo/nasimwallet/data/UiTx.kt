package tj.todo.nasimwallet.data

import tj.todo.nasimwallet.pages.TxStatus


data class UiTx(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val isIncome: Boolean,
    val status: TxStatus,
    val dayTitle: String,
    val dayOrder: Int?=null
)