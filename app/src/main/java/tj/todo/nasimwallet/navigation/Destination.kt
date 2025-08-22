package tj.todo.nasimwallet.navigation

import android.net.Uri

sealed class Screen (val route: String){
    object WelcomeScreen: Screen("WelcomeScreen")
    object LogInSignUpScreen: Screen("LogInSignUpScreen")
    object LogInScreen: Screen("LogInScreen")
    object HomeScreen: Screen("HomeScreen")
    object PaymentsScreen: Screen("PaymentsScreen")
    object TransferMoneyScreen : Screen("TransferMoneyScreen/{phone}/{name}") {
        fun routeWith(phone: String?, name: String?): String {
            val p = Uri.encode(phone)
            val n = Uri.encode(name)
            return "TransferMoneyScreen/$p/$n"
        }}

    object TransferReceiptScreen : Screen("TransferReceiptScreen/{from}/{to}/{amt}") {
        fun withArgs(from: String, to: String, amt: Double): String {
            val f = Uri.encode(from)
            val t = Uri.encode(to)
            return "TransferReceiptScreen/$f/$t/${amt}"
        }
    }
    object HistoryScreen: Screen("HistoryScreen")


    object VerificationCodeScreen: Screen("VerificationCodeScreen/{verificationId}") {
        fun withArgs(verificationId : String) = "VerificationCodeScreen/$verificationId"
    }
    object SettingsScreen: Screen("SettingsScreen")


}