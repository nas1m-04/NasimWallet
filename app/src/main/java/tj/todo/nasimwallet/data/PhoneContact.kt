package tj.todo.nasimwallet.data

data class PhoneContact(
    val id: Long,
    val name: String,
    val numbers: List<String> = emptyList()
)