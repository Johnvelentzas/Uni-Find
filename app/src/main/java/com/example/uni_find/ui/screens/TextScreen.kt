package com.example.uni_find.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.uni_find.data.model.Message
import com.example.uni_find.ui.common.HorizontalFilterRow
import com.example.uni_find.ui.common.InboxItem
import com.example.uni_find.ui.theme.*

@Composable
fun TextScreen() {
    val messages = remember { mutableStateListOf(
        Message("1", "AUEB Foodies", "New event added!", true),
        Message("2", "John Smith", "Hey, are you going?", false)
    )}
    var selectedFilter by remember { mutableStateOf("AUEB") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text("${messages.count { it.isUnread }} New Messages", modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue, fontWeight = FontWeight.Bold)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(messages) { msg ->
                InboxItem(title = msg.sender, subtitle = msg.preview, alert = msg.isUnread)
            }
        }
        HorizontalFilterRow(
            items = listOf("AUEB Foodies", "Unread Messages", "New Group +"),
            selectedFilter = selectedFilter,
            onFilterSelected = {selectedFilter = it}
        )
    }
}