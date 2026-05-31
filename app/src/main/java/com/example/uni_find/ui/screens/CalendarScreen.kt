package com.example.uni_find.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.UserSession
import com.example.uni_find.ui.theme.*

@Composable
fun CalendarScreen() {
    val todaysEvents = UserSession.Events

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Today", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("${todaysEvents.size} Activities", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.fillMaxSize().background(CardSurfaceColor, RoundedCornerShape(12.dp)).padding(12.dp)) {
            Column {
                listOf("12 am", "1 pm", "2 pm", "3 pm", "4 pm", "5 pm", "6 pm", "7 pm", "8 pm", "9 pm").forEach { timeLabel ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(40.dp)) {
                        Text(timeLabel, fontSize = 12.sp, color = BrandDarkBlue, modifier = Modifier.width(45.dp))
                        Spacer(modifier = Modifier.height(1.dp).weight(1f).background(Color.LightGray))
                    }
                }
            }

            todaysEvents.forEach { event ->
                val topOffset = (event.time.hour * 40).dp
                Surface(
                    color = BrandYellowAccent, shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(start = 55.dp, top = topOffset).fillMaxWidth().height(60.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(event.title, fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 12.sp)
                        Text(event.groupId, color = Color.DarkGray, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}