package com.example.uni_find.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.uni_find.AppState
import com.example.uni_find.LoadingScreen
import com.example.uni_find.data.model.UserSession
import com.example.uni_find.ui.auth.*
import com.example.uni_find.ui.screens.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

@Composable
fun AppNavigation(auth: FirebaseAuth) {
    var appState by rememberSaveable {
        mutableStateOf(if (auth.currentUser != null) AppState.LOADING else AppState.START_UP)
    }

    // Initial Data Fetch (Forces Main App on startup if already logged in)
    LaunchedEffect(Unit) {
        if (auth.currentUser != null && appState == AppState.LOADING) {
            fetchUserData(auth.currentUser!!.uid) { _ ->
                appState = AppState.MAIN_APP // Bypass the onboarding check
            }
        }
    }

    Crossfade(targetState = appState, label = "AppMasterFlow") { state ->
        when (state) {
            AppState.LOADING -> LoadingScreen()
            AppState.START_UP -> StartUpScreen(
                onSignUp = { appState = AppState.ONBOARD_EMAIL },
                onLogIn = { appState = AppState.LOG_IN }
            )
            AppState.LOG_IN -> LogInScreen(
                auth = auth,
                onCompleted = {
                    auth.currentUser?.let { user ->
                        appState = AppState.LOADING
                        fetchUserData(user.uid) { _ ->
                            appState = AppState.MAIN_APP // Force home page after logging in
                        }
                    }
                }
            )
            AppState.ONBOARD_EMAIL -> EmailScreen(onNext = { appState = AppState.ONBOARD_USERNAME })
            AppState.ONBOARD_USERNAME -> UsernameScreen(onNext = { appState = AppState.ONBOARD_PASSWORD })
            AppState.ONBOARD_PASSWORD -> PasswordScreen(
                auth = auth,
                onNext = { appState = AppState.ONBOARD_INFO }
            )
            AppState.ONBOARD_INFO -> InfoScreen(onNext = { appState = AppState.ONBOARD_PREFERENCES })
            AppState.ONBOARD_PREFERENCES -> PreferencesScreen(onNext = { appState = AppState.ONBOARD_FRIENDS })
            AppState.ONBOARD_FRIENDS -> FriendsScreen(onNext = { appState = AppState.ONBOARD_GROUPS })
            AppState.ONBOARD_GROUPS -> GroupsScreen(onFinish = {
                auth.currentUser?.let { user ->
                    appState = AppState.LOADING
                    saveUserData(user.uid) {
                        appState = AppState.MAIN_APP
                    }
                }
            })
            AppState.MAIN_APP -> MainDashboard(onLogout = {
                auth.signOut()
                UserSession.clear()
                appState = AppState.START_UP
            })
        }
    }
}

// Ensure the Firebase data functions are fully complete
private fun fetchUserData(uid: String, onComplete: (Boolean) -> Unit) {
    val db = Firebase.firestore
    db.collection("users").document(uid).get()
        .addOnSuccessListener { document ->
            if (document != null && document.exists()) {
                UserSession.username = document.getString("username") ?: ""
                UserSession.email = document.getString("email") ?: ""
                UserSession.birthday = document.getString("birthday") ?: ""
                UserSession.university = document.getString("university") ?: ""
                UserSession.course = document.getString("course") ?: ""
                UserSession.year = document.getString("year") ?: ""

                (document.get("interests") as? List<*>)?.filterIsInstance<String>()?.let { interests ->
                    UserSession.Interests.clear()
                    UserSession.Interests.addAll(interests)
                }
                (document.get("friends") as? List<*>)?.filterIsInstance<String>()?.let { friends ->
                    UserSession.Friends.clear()
                    UserSession.Friends.addAll(friends)
                }
                onComplete(document.getBoolean("onboardingComplete") ?: false)
            } else {
                onComplete(false)
            }
        }
        .addOnFailureListener { onComplete(false) }
}

private fun saveUserData(uid: String, onComplete: () -> Unit) {
    val db = Firebase.firestore
    val userMap = hashMapOf(
        "username" to UserSession.username,
        "email" to UserSession.email,
        "birthday" to UserSession.birthday,
        "university" to UserSession.university,
        "course" to UserSession.course,
        "year" to UserSession.year,
        "interests" to UserSession.Interests.toList(),
        "friends" to UserSession.Friends.toList(),
        "onboardingComplete" to true
    )
    db.collection("users").document(uid).set(userMap)
        .addOnCompleteListener { onComplete() }
}