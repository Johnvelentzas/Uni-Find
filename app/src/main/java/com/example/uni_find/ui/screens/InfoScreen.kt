package com.example.uni_find.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.UserSession

@Composable
fun InfoScreen(onNext: () -> Unit) {
    var university by remember { mutableStateOf(UserSession.university) }
    var course by remember { mutableStateOf(UserSession.course) }
    var year by remember { mutableStateOf(UserSession.year) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Your Studies", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Tell us what you are studying", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(bottom = 24.dp))

        OutlinedTextField(
            value = university,
            onValueChange = { university = it; UserSession.university = it },
            label = { Text("University (e.g. AUEB)") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.secondary)
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = course,
            onValueChange = { course = it; UserSession.course = it },
            label = { Text("Course / Major") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.secondary)
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = year,
            onValueChange = { year = it; UserSession.year = it },
            label = { Text("Year of Study (e.g. 2nd Year)") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.secondary)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (university.isNotEmpty() && course.isNotEmpty()) onNext()
                else Toast.makeText(context, "Please fill in your details", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Next", color = MaterialTheme.colorScheme.onSecondary)
        }
    }
}

@Preview
@Composable
fun InfoScreenPreview() {
    MaterialTheme {
        InfoScreen(onNext = {})
    }
}