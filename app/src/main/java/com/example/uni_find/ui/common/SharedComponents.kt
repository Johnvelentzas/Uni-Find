package com.example.uni_find.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.Event
import com.example.uni_find.ui.theme.*
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Date
import java.util.Locale

@Composable
fun PrimaryEventCard(event: Event, isJoined: Boolean, onJoin: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BrandDarkBlue)
            Text(event.description, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))

            val dateFormatter = SimpleDateFormat("EEE", Locale.getDefault())
            val timeString = "${dateFormatter.format(event.date)} • ${event.time.hour}:${event.time.minute.toString().padStart(2, '0')}"
            Text(timeString, fontSize = 13.sp, color = BrandDarkBlue)

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = if (isJoined) Color.Gray else BrandGreenAccent,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().clickable { onJoin() }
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

@Composable
fun HorizontalFilterRow(items: List<String>, selectedFilter: String, onFilterSelected: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        items(items) { filterText ->
            val isSelected = filterText == selectedFilter
            Surface(
                color = if (isSelected) BrandGreenAccent else Color(0xFFE5E5E9),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.clickable { onFilterSelected(filterText) }
            ) {
                Text(filterText, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontSize = 12.sp, color = BrandDarkBlue, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun InboxItem(title: String, subtitle: String, alert: Boolean = false) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .background(CardSurfaceColor, RoundedCornerShape(12.dp))
        .padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(title, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        if (alert) {
            Box(modifier = Modifier.size(18.dp).background(BrandYellowAccent, CircleShape), contentAlignment = Alignment.Center) {
                Text("1", fontSize = 10.sp, color = BrandDarkBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CustomFlowRow(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 8.dp,
    verticalSpacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val rows = mutableListOf<List<Placeable>>()
        var currentRow = mutableListOf<Placeable>()
        var currentRowWidth = 0

        placeables.forEach { placeable ->
            if (currentRowWidth + placeable.width + horizontalSpacing.roundToPx() > constraints.maxWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }
            currentRow.add(placeable)
            currentRowWidth += placeable.width + horizontalSpacing.roundToPx()
        }
        if (currentRow.isNotEmpty()) rows.add(currentRow)

        var totalHeight = 0
        rows.forEachIndexed { index, row ->
            val rowHeight = row.maxOf { it.height }
            totalHeight += rowHeight
            if (index < rows.size - 1) totalHeight += verticalSpacing.roundToPx()
        }

        layout(constraints.maxWidth, totalHeight) {
            var yOffset = 0
            rows.forEach { row ->
                var xOffset = 0
                val rowHeight = row.maxOf { it.height }
                row.forEach { placeable ->
                    placeable.placeRelative(x = xOffset, y = yOffset)
                    xOffset += placeable.width + horizontalSpacing.roundToPx()
                }
                yOffset += rowHeight + verticalSpacing.roundToPx()
            }
        }
    }
}