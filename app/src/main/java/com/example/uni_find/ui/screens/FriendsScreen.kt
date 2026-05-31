package com.example.uni_find.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.UserSession

@Composable
fun FriendsScreen(onNext: () -> Unit) {
    val suggestedFriends = listOf("Maria K.", "Nikos Pappas", "Eleni M.", "John Smith")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Find Friends", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Connect with classmates", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(bottom = 16.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(suggestedFriends) { friend ->
                val isAdded = UserSession.Friends.contains(friend)
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).background(Color.LightGray, CircleShape))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(friend, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Button(
                        onClick = {
                            if (isAdded) UserSession.Friends.remove(friend) else UserSession.Friends.add(friend)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isAdded) Color.Gray else MaterialTheme.colorScheme.primary)
                    ) {
                        Text(if (isAdded) "Added" else "Add")
                    }
                }
            }
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Next", color = MaterialTheme.colorScheme.onSecondary)
        }
    }
}