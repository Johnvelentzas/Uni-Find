package com.example.uni_find.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.Event
import com.example.uni_find.data.model.UserSession
import com.example.uni_find.ui.common.CustomFlowRow
import com.example.uni_find.ui.common.PrimaryEventCard
import com.example.uni_find.ui.theme.*
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.util.Date

data class SearchableEvent(val event: Event, val tags: List<String>)

val allowedFilters = listOf("Studying", "Eating", "Football", "Theater", "Music", "Running", "Gaming", "Outdoors", "Art")

val mockEvents = listOf(
    SearchableEvent(Event("1", "Burger Tasting", "Join us for local burgers at the plaza.", "AUEB Foodies", Date(), LocalTime.of(19, 0)), listOf("Eating", "Outdoors")),
    SearchableEvent(Event("2", "5x5 Tournament", "Casual football match, all skill levels welcome.", "Sports Club", Date(), LocalTime.of(17, 30)), listOf("Football", "Running", "Outdoors")),
    SearchableEvent(Event("3", "Library Focus Session", "Silent studying for finals.", "Study Group", Date(), LocalTime.of(10, 0)), listOf("Studying")),
    SearchableEvent(Event("4", "Acoustic Night", "Live guitar and singing at the student center.", "Music Society", Date(), LocalTime.of(21, 0)), listOf("Music", "Art")),
    SearchableEvent(Event("5", "Campus Marathon", "A 5k run around the university grounds.", "Athletics", Date(), LocalTime.of(8, 0)), listOf("Running", "Outdoors")),
    SearchableEvent(Event("6", "Pizza & Smash Bros", "Eat pizza and play Nintendo Switch.", "Gaming Club", Date(), LocalTime.of(20, 0)), listOf("Eating", "Gaming"))
)

@Composable
fun SearchScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilters by remember { mutableStateOf(listOf<String>()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) } // Catches API Key errors
    val coroutineScope = rememberCoroutineScope()

    // Initialize Gemini (Replace with your actual API Key)
    val generativeModel = remember {
        GenerativeModel(
            modelName = "gemini-3.5-flash",
            apiKey = "AQ.Ab8RN6IyOR5OU-cJ4CrvLNT3FddoyPAYCDaqM9CcbCBWJQZi-A" // <-- MUST BE A REAL KEY TO WORK
        )
    }

    val displayedEvents = if (activeFilters.isEmpty()) {
        mockEvents
    } else {
        mockEvents.filter { searchable ->
            searchable.tags.any { it in activeFilters }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // --- HEADER ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text(
                text = if (isLoading) "AI is thinking..." else "${displayedEvents.size} Recommended Activities",
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                textAlign = TextAlign.Center,
                color = BrandDarkBlue,
                fontWeight = FontWeight.Bold
            )
        }

        // --- RESULTS LIST ---
        if (isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandOrange)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(displayedEvents) { searchableEvent ->
                    val event = searchableEvent.event
                    PrimaryEventCard(
                        event = event,
                        isJoined = UserSession.Events.any { it.id == event.id },
                        onJoin = {
                            if (UserSession.Events.none { it.id == event.id }) {
                                UserSession.Events.add(event)
                            } else {
                                UserSession.Events.removeIf { it.id == event.id }
                            }
                        }
                    )
                }
            }
        }

        // --- BOTTOM SECTION: FILTERS & SEARCH BAR ---
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {

            // Error Message Display
            if (errorMessage != null) {
                Text(errorMessage!!, color = BrandCoral, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            // AI Applied Filters (Directly above the search bar)
            if (activeFilters.isNotEmpty() && !isLoading) {
                Text("AI Applied Filters:", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                CustomFlowRow(horizontalSpacing = 6.dp, verticalSpacing = 6.dp, modifier = Modifier.padding(bottom = 8.dp)) {
                    activeFilters.forEach { filter ->
                        Surface(color = BrandGreenAccent.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(filter, fontSize = 12.sp, color = BrandDarkBlue, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.width(6.dp))
                                // Clickable X to remove a filter manually
                                Text("✕", color = BrandCoral, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                    activeFilters = activeFilters.filter { it != filter }
                                })
                            }
                        }
                    }
                }
            }

            // Smart Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it; errorMessage = null }, // Clear error on type
                placeholder = { Text("Ask AI (e.g., 'I feel athletic')") },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = BrandOrange) },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                isLoading = true
                                errorMessage = null
                                coroutineScope.launch {
                                    try {
                                        // Super-strict prompt to prevent formatting errors
                                        val prompt = """
                                            Analyze this intent: "$searchQuery"
                                            Which of these categories match? [${allowedFilters.joinToString(", ")}]
                                            Rules: 
                                            1. Reply ONLY with the exact words from the list separated by commas.
                                            2. NO brackets, NO quotes, NO extra text.
                                            3. If nothing matches, reply with EXACTLY "None".
                                        """.trimIndent()

                                        val response = generativeModel.generateContent(prompt)
                                        // Clean up the string just in case AI disobeys
                                        val responseText = response.text?.replace("[", "")?.replace("]", "")?.trim() ?: "None"

                                        if (responseText == "None") {
                                            activeFilters = emptyList()
                                            errorMessage = "AI couldn't find a matching activity. Try rewording!"
                                        } else {
                                            activeFilters = responseText.split(",").map { it.trim() }.filter { allowedFilters.contains(it) }
                                            searchQuery = "" // Clear the bar after a successful search
                                        }
                                    } catch (e: Exception) {
                                        activeFilters = emptyList()
                                        errorMessage = "Error: ${e.localizedMessage}"
                                        e.printStackTrace()
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = BrandDarkBlue)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandOrange,
                    unfocusedBorderColor = Color.LightGray
                )
            )
        }
    }
}