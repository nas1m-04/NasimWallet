package tj.todo.nasimwallet.SmsVerification

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tj.todo.nasimwallet.R
import tj.todo.nasimwallet.navigation.Screen
import tj.todo.nasimwallet.shared_pref.MySharedPref

private const val TAG = "PhoneAuth"

private val users = Firebase.firestore.collection("users")

@Composable
fun VerificationCodeScreen(
    navController: NavController,
    verificationId: String
) {

    var smsCode by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            Text(
                text = "Enter the code that we texted to you",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = smsCode,
                onValueChange = { smsCode = it },
                textStyle = TextStyle(color = Color.Black),
                label = { Text("Verification Code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
        }

        Button(
            onClick = {
                val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
                loading = true
                signInWithPhoneAuthCredential(credential, navController,scope) {
                    loading = false
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(id = R.color.primaryColor),
                contentColor = Color.White
            ),
            border = BorderStroke(1.dp, Color.Gray)
        ) {
            if (!loading) Text(
                "NEXT",
                color = Color.White
            ) else CircularProgressIndicator(color = Color.White)
        }
    }
}

/**
 * Авторизация по полученному PhoneAuthCredential
 */
private fun signInWithPhoneAuthCredential(
    credential: PhoneAuthCredential,
    navController: NavController,
    scope: CoroutineScope,
    changeOnLoading: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    auth.signInWithCredential(credential)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                changeOnLoading()

                scope.launch {
                    try {
                        addUser()
                        withContext(Dispatchers.Main) {

                            MySharedPref.setHasRegistered(true)
                            FirebaseAuth.getInstance().currentUser?.phoneNumber?.let {
                                MySharedPref.setMobilePhone(
                                    it
                                )
                            }

                            navController.navigate(Screen.HomeScreen.route) {
                                popUpTo(Screen.VerificationCodeScreen.route) { inclusive = true }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to add user", e)
                    }
                }


            } else {
                Log.w(TAG, "signInWithCredential:failure", task.exception)
                if (task.exception is FirebaseAuthInvalidCredentialsException) {
                    Log.e(TAG, "Invalid verification code")
                }
                changeOnLoading()
            }
        }
}

fun addUser() {
    try {
        val authPhone = FirebaseAuth.getInstance().currentUser?.phoneNumber
            ?: throw IllegalStateException("User is not signed in")

        val data = mapOf("balance" to "5000")

        Firebase.firestore.collection("users")
            .document(authPhone)
            .set(data)

    } catch (e: Exception) {
        Log.e("FirestoreDebug", "Failed to add user", e)
    }
}

