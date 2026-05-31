package com.example.uni_find.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.Group
import com.example.uni_find.data.model.UserSession
import com.example.uni_find.ui.theme.BrandDarkBlue
import com.example.uni_find.ui.theme.BrandGreenAccent
import com.example.uni_find.ui.theme.CardSurfaceColor

@Composable
fun GroupsScreen(onFinish: () -> Unit) {
    // 1. Convert plain strings to proper Group data models
    val initialGroups = listOf(
        Group("1", "AUEB Foodies", listOf(), "Join us for local burgers and diverse cuisines."),
        Group("2", "Robotics Club", listOf(), "Building cool bots and learning together."),
        Group("3", "Hiking Society", listOf(), "Explore the great outdoors every weekend.")
    )

    // 2. Use a mutable list so that clicking "Ignore" removes it from the screen
    val suggestedGroups = remember { mutableStateListOf(*initialGroups.toTypedArray()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Join Groups", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Discover communities on campus", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(bottom = 16.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // 3. Loop through the Group objects
            items(suggestedGroups) { group ->
                OnboardGroupCard(
                    group = group,
                    onIgnore = {
                        suggestedGroups.remove(group)
                    },
                    onJoin = {
                        // Safely add or remove from the global UserSession
                        if (UserSession.Groups.any { it.id == group.id }) {
                            UserSession.Groups.removeAll { it.id == group.id }
                        } else {
                            UserSession.Groups.add(group)
                        }
                    }
                )
            }
        }

        Button(
            onClick = onFinish,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Complete Setup", color = MaterialTheme.colorScheme.onSecondary)
        }
    }
}

@Composable
fun OnboardGroupCard(group: Group, onIgnore: () -> Unit, onJoin: () -> Unit) {
    // Watch the global state to trigger recomposition when the user joins
    val joinedGroups = UserSession.Groups
    val isJoined = joinedGroups.any { it.id == group.id }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(group.name, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(group.description, color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("Ignore", modifier = Modifier
                    .weight(1f)
                    .clickable { onIgnore() }
                    .padding(8.dp),
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray)

                Surface(
                    color = if (isJoined) Color.Gray else BrandGreenAccent,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onJoin() }
                ) {
                    Text(
                        text = if (isJoined) "Joined" else "Join",
                        modifier = Modifier.padding(8.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = BrandDarkBlue
                    )
                }
            }
        }
    }
}