package com.example.uni_find.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.UserSession

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreferencesScreen(onNext: () -> Unit) {
    val availableInterests = listOf("Technology", "Food", "Sports", "Music", "Outdoors", "Gaming", "Art", "Robotics", "Networking")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Your Interests", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Tap the topics you care about", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(bottom = 24.dp))

        // Using standard FlowRow for the chips
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableInterests.forEach { interest ->
                val isSelected = UserSession.Interests.contains(interest)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) UserSession.Interests.remove(interest)
                        else UserSession.Interests.add(interest)
                    },
                    label = { Text(interest) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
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