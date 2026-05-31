package com.example.uni_find.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.data.model.UserSession
import com.example.uni_find.ui.common.CustomFlowRow
import com.example.uni_find.ui.theme.*

@Composable
fun ProfileScreen(onLogout: () -> Unit) { // Added the onLogout parameter
    var isEditing by remember { mutableStateOf(false) }

    // Local edit states initialized with session values or fallbacks
    var editUsername by remember { mutableStateOf(UserSession.username.ifBlank { "Student" }) }
    var editUniversity by remember { mutableStateOf(UserSession.university.ifBlank { "AUEB" }) }
    var editCourse by remember { mutableStateOf(UserSession.course.ifBlank { "Informatics" }) }
    var editYear by remember { mutableStateOf(UserSession.year.ifBlank { "1st Year" }) }
    var editBirthday by remember { mutableStateOf(UserSession.birthday.ifBlank { "01/01/2000" }) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackgroundColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- 1. PROFILE HEADER SECTION (WITH EDIT TOGGLE) ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier
                        .size(50.dp)
                        .background(BrandDarkBlue, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        if (isEditing) {
                            OutlinedTextField(
                                value = editUsername,
                                onValueChange = { editUsername = it },
                                label = { Text("Username", fontSize = 11.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
                            )
                        } else {
                            Text(text = editUsername, fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 18.sp)
                            Text("University Student", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isEditing) {
                            // Committing edits back into global UserSession
                            UserSession.username = editUsername
                            UserSession.university = editUniversity
                            UserSession.course = editCourse
                            UserSession.year = editYear
                            UserSession.birthday = editBirthday
                        }
                        isEditing = !isEditing
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isEditing) BrandGreenAccent else BrandOrange),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isEditing) "Save" else "Edit", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- 2. ACADEMIC & PERSONAL INFO ---
        item {
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp)) {
                Text("University Info", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 8.dp))

                if (isEditing) {
                    OutlinedTextField(value = editUniversity, onValueChange = { editUniversity = it }, label = { Text("University") }, modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp))
                    OutlinedTextField(value = editCourse, onValueChange = { editCourse = it }, label = { Text("Course") }, modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp))
                    OutlinedTextField(value = editYear, onValueChange = { editYear = it }, label = { Text("Year") }, modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp))
                    OutlinedTextField(value = editBirthday, onValueChange = { editBirthday = it }, label = { Text("Birthday") }, modifier = Modifier.fillMaxWidth())
                } else {
                    ProfileInfoRow(label = "University", value = editUniversity)
                    ProfileInfoRow(label = "Course", value = editCourse)
                    ProfileInfoRow(label = "Year", value = editYear)
                    ProfileInfoRow(label = "Birthday", value = editBirthday)
                }
            }
        }

        // --- 3. MANAGING INTERESTS ---
        item {
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp)) {
                Text("Your Interests (${UserSession.Interests.size})", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 8.dp))
                if (UserSession.Interests.isEmpty()) {
                    Text("No interests added yet. Head to setup to select tags.", color = Color.Gray, fontSize = 13.sp)
                } else {
                    CustomFlowRow(modifier = Modifier.fillMaxWidth(), horizontalSpacing = 6.dp, verticalSpacing = 6.dp) {
                        UserSession.Interests.forEach { interest ->
                            Surface(
                                color = BrandOrange.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable(enabled = isEditing) {
                                    UserSession.Interests.remove(interest)
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(text = interest, fontSize = 12.sp, color = BrandDarkBlue)
                                    if (isEditing) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("✕", color = BrandCoral, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 4. MANAGING ACTIVE GROUPS ---
        item {
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp)) {
                Text("Your Groups (${UserSession.Groups.size})", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 8.dp))
                if (UserSession.Groups.isEmpty()) {
                    Text("You haven't joined any groups yet.", color = Color.Gray, fontSize = 13.sp)
                } else {
                    UserSession.Groups.forEach { group ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("• ${group.name}", color = BrandDarkBlue, fontSize = 14.sp)
                            if (isEditing) {
                                Text(
                                    text = "Leave",
                                    color = BrandCoral,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { UserSession.Groups.remove(group) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 5. LOGOUT BUTTON ---
        item {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = BrandCoral),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(50.dp)
            ) {
                Text("Log Out", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.Gray, fontSize = 14.sp)
        Text(text = value, color = BrandDarkBlue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}