package com.example.uni_find.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.uni_find.data.model.Event
import com.example.uni_find.data.model.UserSession
import com.example.uni_find.ui.common.HorizontalFilterRow
import com.example.uni_find.ui.common.PrimaryEventCard
import com.example.uni_find.ui.theme.*
import java.time.LocalTime
import java.util.Date

@Composable
fun HomeScreen() {
    val allEvents = remember {
        listOf(
            Event("1", "Burger Tasting", "Join us for local burgers", "AUEB Foodies", Date(), LocalTime.of(19, 0)),
            Event("2", "Intercultural Dinner", "A night of diverse cuisines", "AUEB Foodies", Date(), LocalTime.of(20, 0))
        )
    }

    var selectedFilter by remember { mutableStateOf("All") }
    val filteredEvents = if (selectedFilter == "All") allEvents else allEvents.filter { it.groupId == selectedFilter }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text("${filteredEvents.size} Upcoming Events", modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue, fontWeight = FontWeight.Medium)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(filteredEvents) { event ->
                PrimaryEventCard(
                    event = event,
                    isJoined = UserSession.Events.any { it.id == event.id },
                    onJoin = {
                        if (UserSession.Events.none { it.id == event.id }) {
                            UserSession.Events.add(event)
                        }
                    }
                )
            }
        }

        HorizontalFilterRow(
            items = listOf("All", "AUEB Foodies", "Robotics Club"),
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        )
    }
}