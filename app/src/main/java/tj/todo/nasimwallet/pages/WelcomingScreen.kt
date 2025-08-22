package tj.todo.nasimwallet.pages

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.app
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import tj.todo.nasimwallet.R
import tj.todo.nasimwallet.navigation.Screen
import tj.todo.nasimwallet.shared_pref.MySharedPref


@Composable
fun WelcomingScreen(navController: NavController) {

    LaunchedEffect(Unit) {
        delay(1500)
        val isRegistered = MySharedPref.getHasRegistered()

//        val users = Firebase.firestore.collection("users")
//        val data = mapOf("balance" to "5000")
//        users.document("+992111111111").set(data).await()

        if (isRegistered)
            navController.navigate(Screen.HomeScreen.route){popUpTo(Screen.WelcomeScreen.route) { inclusive = true }
                launchSingleTop = true}
        else
            navController.navigate(Screen.LogInSignUpScreen.route)
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            contentDescription = null,
            painter = painterResource(R.drawable.logotip),
            modifier = Modifier
        )
    }

}