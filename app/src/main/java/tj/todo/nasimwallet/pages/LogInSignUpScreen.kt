    package tj.todo.nasimwallet.pages

    import androidx.compose.foundation.Image
    import androidx.compose.foundation.background
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.BoxWithConstraints
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxHeight
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.heightIn
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.widthIn
    import androidx.compose.material3.BottomAppBar
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonColors
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.platform.LocalConfiguration
    import androidx.compose.ui.res.colorResource
    import androidx.compose.ui.res.painterResource
    import androidx.compose.ui.tooling.preview.Preview
    import androidx.compose.ui.unit.dp
    import androidx.navigation.NavController
    import androidx.navigation.compose.rememberNavController
    import kotlin.math.max
    import tj.todo.nasimwallet.R
    import tj.todo.nasimwallet.navigation.Screen

    @Composable
    fun LogInSignUpScreen(navController: NavController) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.log),
                    contentDescription = "App logo",
                    alignment = Alignment.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "The Best Way to Transfer Money Safely",
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Button(
                    onClick = { navController.navigate(Screen.LogInScreen.route)},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors= ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.primaryColor),
                    )  )


                {
                Text(
                    text = "Login ")}


            }
        }
    }
//    @Preview(showBackground = true)
//    @Composable
//    fun LogInSignUpScreen() {
//        MaterialTheme {
//            LogInSignUpScreen (rememberNavController())
//        }
//    }
