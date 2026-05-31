package com.example.uni_find

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.uni_find.ui.navigation.AppNavigation
import com.example.uni_find.ui.theme.AppBackgroundColor
import com.example.uni_find.ui.theme.BrandGreenAccent
import com.example.uni_find.ui.theme.UniFindTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

enum class AppState {
    LOADING, START_UP, LOG_IN, ONBOARD_EMAIL, ONBOARD_USERNAME, ONBOARD_PASSWORD, ONBOARD_INFO, ONBOARD_PREFERENCES, ONBOARD_FRIENDS, ONBOARD_GROUPS, MAIN_APP
}

class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth

        enableEdgeToEdge()
        setContent {
            UniFindTheme {
                // Call your dedicated navigation file!
                AppNavigation(auth = auth)
            }
        }
    }
}

// A reusable loading spinner
@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(AppBackgroundColor),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = BrandGreenAccent)
    }
}