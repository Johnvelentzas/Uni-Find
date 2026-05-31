package com.example.uni_find.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.R
import com.example.uni_find.ui.screens.*
import com.example.uni_find.ui.theme.AppBackgroundColor
import com.example.uni_find.ui.theme.BrandDarkBlue
import com.example.uni_find.ui.theme.BrandOrange
import com.example.uni_find.ui.theme.BrandYellowAccent
import com.example.uni_find.ui.theme.CardSurfaceColor

// Map your R.drawable resources directly to the destinations
enum class AppDestinations(val label: String, val iconResId: Int, val hasBadge: Boolean = false) {
    HOME("Home", R.drawable.ic_home),
    SEARCH("Search", R.drawable.ic_search),
    MESSAGES("Messages", R.drawable.ic_messages, hasBadge = true),
    CALENDAR("Calendar", R.drawable.ic_calendar, hasBadge = true),
    PROFILE("Profile", R.drawable.ic_profile)
}

@Composable
fun DestinationIcon(destination: AppDestinations, tintColor: Color) {
    Icon(
        painter = painterResource(id = destination.iconResId),
        contentDescription = destination.label,
        tint = tintColor,
        modifier = Modifier.size(24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(onLogout: () -> Unit) {
    var currentScreen by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackgroundColor,
        bottomBar = {
            NavigationBar(containerColor = CardSurfaceColor) {
                AppDestinations.entries.forEach { target ->
                    val isSelected = currentScreen == target
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = target },
                        label = { Text(target.label, fontSize = 11.sp) },
                        icon = {
                            BadgedBox(badge = {
                                if (target.hasBadge) {
                                    Badge(containerColor = BrandYellowAccent) {
                                        Text("1", color = BrandDarkBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }) {
                                DestinationIcon(
                                    destination = target,
                                    tintColor = if (isSelected) BrandOrange else BrandDarkBlue
                                )
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {
            when (currentScreen) {
                AppDestinations.HOME -> HomeScreen()

                // Note: You might need to create empty composables for these if they don't exist yet!
                AppDestinations.SEARCH -> SearchScreen()
                AppDestinations.MESSAGES -> TextScreen()
                AppDestinations.CALENDAR -> CalendarScreen()

                AppDestinations.PROFILE -> ProfileScreen(onLogout = onLogout)
            }
        }
    }
}