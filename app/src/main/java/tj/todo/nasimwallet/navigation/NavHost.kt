package tj.todo.nasimwallet.navigation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import tj.todo.nasimwallet.pages.LogInScreen
import tj.todo.nasimwallet.pages.LogInSignUpScreen
import tj.todo.nasimwallet.SmsVerification.VerificationCodeScreen
import tj.todo.nasimwallet.pages.HistoryScreen
import tj.todo.nasimwallet.pages.HomeScreen
import tj.todo.nasimwallet.pages.PaymentsScreen
import tj.todo.nasimwallet.pages.SettingsScreen
import tj.todo.nasimwallet.pages.TransferMoneyScreen
import tj.todo.nasimwallet.pages.WelcomingScreen
import tj.todo.nasimwallet.ui.TransferReceiptScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.WelcomeScreen.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.WelcomeScreen.route) {
            WelcomingScreen(navController)
        }
        composable(Screen.LogInSignUpScreen.route) {
            LogInSignUpScreen(navController)

        }

        composable(route = Screen.LogInScreen.route) {
            LogInScreen(navController)
        }

        composable(route = Screen.HomeScreen.route) {
            HomeScreen(navController)
        }

        composable(route = Screen.PaymentsScreen.route) {
            PaymentsScreen()
        }

        composable(
            route = Screen.TransferMoneyScreen.route,
            arguments = listOf(
                navArgument("phone") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("name")  { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone")
            val name  = backStackEntry.arguments?.getString("name")
            TransferMoneyScreen(
                navController = navController,
                prefilledPhone = phone,
                prefilledName = name,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TransferReceiptScreen.route,
            arguments = listOf(
                navArgument("from") { type = NavType.StringType },
                navArgument("to") { type = NavType.StringType },
                navArgument("amt") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val from = backStackEntry.arguments?.getString("from").orEmpty()
            val to   = backStackEntry.arguments?.getString("to").orEmpty()
            val amt  = backStackEntry.arguments?.getString("amt")?.toDoubleOrNull() ?: 0.0

            // Передай эти значения в UI экрана квитанции
            TransferReceiptScreen(navController, amount = amt, senderPhone=from, receiverPhone = to)
        }

        composable(
            route = Screen.HistoryScreen.route,
        ) { backStackEntry ->

            // Передай эти значения в UI экрана квитанции
            HistoryScreen(navController)
        }

        composable(
            Screen.VerificationCodeScreen.route,
            arguments = listOf(
                navArgument("verificationId") {
                    type = NavType.StringType
                },
            )
        ) { backStack ->

            val verificationId =
                backStack.arguments?.getString("verificationId") ?: return@composable

            VerificationCodeScreen(navController, verificationId)
        }
        composable(Screen.SettingsScreen.route) {
            SettingsScreen(navController)
        }
    }
}



