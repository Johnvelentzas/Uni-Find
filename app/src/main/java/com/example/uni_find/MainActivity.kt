package com.example.uni_find

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Locale
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import java.util.Calendar

// --- DESIGN SYSTEM (60-30-10 Architecture) ---
val BrandDarkBlue = Color(0xFF0A2B42)
val BrandOrange = Color(0xFFF6A059)
val BrandCoral = Color(0xFFF86A5E)
val BrandYellowAccent = Color(0xFFF4B14A)
val BrandGreenAccent = Color(0xFF82C155)
val AppBackgroundColor = Color(0xFFEFEFF4)
val CardSurfaceColor = Color(0xFFFFF8F0)

enum class AppState {
    START_UP, LOG_IN, ONBOARD_USERNAME, ONBOARD_PASSWORD, ONBOARD_INFO, ONBOARD_PREFERENCES, ONBOARD_FRIENDS, ONBOARD_GROUPS, MAIN_APP
}

enum class AppDestinations(val label: String, val icon: ImageVector, val hasBadge: Boolean = false) {
    HOME("Home", Icons.Default.Home),
    SEARCH("Search", Icons.Default.Search),
    MESSAGES("Messages", Icons.AutoMirrored.Filled.Send),
    PROFILE("Profile", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                var appState by rememberSaveable { mutableStateOf(AppState.START_UP) }

                Crossfade(targetState = appState, label = "AppMasterFlow") { state ->
                    when (state) {
                        AppState.START_UP -> StartUpScreen(
                            onSignUp = { appState = AppState.ONBOARD_USERNAME },
                            onLogIn = { appState = AppState.LOG_IN }
                        )
                        AppState.LOG_IN -> LogInScreen(onCompleted = { appState = AppState.MAIN_APP })
                        AppState.ONBOARD_USERNAME -> UsernameScreen(onNext = { appState = AppState.ONBOARD_PASSWORD })
                        AppState.ONBOARD_PASSWORD -> PasswordScreen(onNext = { appState = AppState.ONBOARD_INFO })
                        AppState.ONBOARD_INFO -> InfoScreen(onNext = { appState = AppState.ONBOARD_PREFERENCES })
                        AppState.ONBOARD_PREFERENCES -> PreferencesScreen(onNext = { appState = AppState.ONBOARD_FRIENDS })
                        AppState.ONBOARD_FRIENDS -> FriendsScreen(onNext = { appState = AppState.ONBOARD_GROUPS })
                        AppState.ONBOARD_GROUPS -> GroupsScreen(onFinish = { appState = AppState.MAIN_APP })
                        AppState.MAIN_APP -> UniFindDashboard()
                    }
                }
            }
        }
    }
}

@Composable
fun DestinationIcon(destination: AppDestinations, tintColor: Color) {
    Icon(
        imageVector = destination.icon,
        contentDescription = destination.label,
        tint = tintColor,
        modifier = Modifier.size(24.dp)
    )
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

// --- ONBOARDING SCREENS ---

@Composable
fun StartUpScreen(onSignUp: () -> Unit, onLogIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BrandOrange, BrandCoral))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to", fontSize = 20.sp, color = BrandDarkBlue, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))
        Surface(color = BrandDarkBlue, shape = RoundedCornerShape(16.dp)) {
            Text("Uni Find", color = BrandYellowAccent, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 36.dp, vertical = 12.dp))
        }
        Spacer(modifier = Modifier.height(100.dp))
        Button(onClick = onSignUp, colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceColor), shape = RoundedCornerShape(12.dp), modifier = Modifier
            .fillMaxWidth(0.6f)
            .height(50.dp)) {
            Text("Sign Up", color = BrandDarkBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Already have an Account?", color = BrandDarkBlue, fontSize = 14.sp)
        TextButton(onClick = onLogIn) {
            Text("Log In", color = BrandGreenAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LogInScreen(onCompleted: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Username", color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Password", color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onCompleted,
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
            modifier = Modifier.align(Alignment.End),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Log in", color = Color.White)
        }
    }
}

@Composable
fun UsernameScreen(onNext: () -> Unit) {
    var usernameInput by remember { mutableStateOf(UserSession.username) }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Username", fontWeight = FontWeight.Bold, color = BrandDarkBlue)
        Text("(You can change it later)", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = usernameInput,
            onValueChange = {
                usernameInput = it
                UserSession.username = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent), modifier = Modifier.align(Alignment.End)) {
            Text("Next", color = Color.White)
        }
    }
}

@Composable
fun PasswordScreen(onNext: () -> Unit) {
    var passwordInput by remember { mutableStateOf(UserSession.password) }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Create a strong password", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = passwordInput,
            onValueChange = { passwordInput = it
                UserSession.password = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent), modifier = Modifier.align(Alignment.End)) {
            Text("Next", color = Color.White)
        }
    }
}

@Composable
fun InfoScreen(onNext: () -> Unit) {
    var birthday by remember { mutableStateOf(UserSession.birthday) }
    var university by remember { mutableStateOf(UserSession.university) }
    var course by remember { mutableStateOf(UserSession.course) }
    var year by remember { mutableStateOf(UserSession.year) }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Birthday", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = birthday,
            onValueChange = { birthday = it
                UserSession.birthday = it},
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("DD/MM/YYYY") }
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("University", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = university,
            onValueChange = { university = it
                UserSession.university = it},
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Course", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = course,
            onValueChange = { course = it
                UserSession.course = it},
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Year", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = year,
            onValueChange = { year = it
                UserSession.year = it},
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Next", color = Color.White)
        }
    }
}

@Composable
fun PreferencesScreen(onNext: () -> Unit) {
    val tags = listOf(
        "Studying", "Sports", "Theatre", "Music", "Art",
        "Football", "Basketball", "Food", "Coffee",
        "Running", "Robotics", "Marketing"
    )
    val selectedTags = UserSession.Interests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackgroundColor)
            .padding(24.dp)
            .padding(bottom = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Select your interests:", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 16.dp))

        CustomFlowRow(modifier = Modifier.fillMaxWidth(), horizontalSpacing = 8.dp, verticalSpacing = 8.dp) {
            tags.forEach { tag ->
                val isSelected = selectedTags.contains(tag)
                Surface(
                    color = if (isSelected) BrandGreenAccent else CardSurfaceColor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
                        .clickable {
                            if (isSelected) selectedTags.remove(tag) else selectedTags.add(tag)
                        }
                ) {
                    Text(text = tag, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 14.sp, color = BrandDarkBlue)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent), modifier = Modifier.align(Alignment.End)) {
            Text("Next", color = Color.White)
        }
    }
}

@Composable
fun FriendsScreen(onNext: () -> Unit) {
    val allFriends = listOf("John Smith", "Maria Pappa", "Kostas Vele", "Takis Papad", "Eleni K.")
    val friends = UserSession.Friends

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp)
        .padding(bottom = 30.dp)) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Connect with friends", fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 20.sp)

        LazyColumn(modifier = Modifier
            .padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(allFriends) { friendName ->
                val isSelected = friends.contains(friendName)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) BrandGreenAccent.copy(alpha = 0.3f) else CardSurfaceColor,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(14.dp)
                        .clickable {
                            if (isSelected) friends.remove(friendName) else friends.add(friendName)
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(friendName, color = BrandDarkBlue)
                    Box(modifier = Modifier
                        .size(18.dp)
                        .background(
                            if (isSelected) BrandGreenAccent else Color.LightGray,
                            CircleShape
                        ))
                }
            }
        }
        var searchQuery by remember { mutableStateOf("") }
        OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, placeholder = { Text("Search friends...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent), modifier = Modifier.align(Alignment.End)) {
            Text("Next", color = Color.White)
        }
    }
}

@Composable
fun GroupsScreen(onFinish: () -> Unit) {
    val allGroups = remember {
        mutableStateListOf(
            Group("1", "AUEB Foodies", emptyList(), "Do you love food? Join us!"),
            Group("2", "Olympiacos FC", emptyList(), "Only for true fans."),
            Group("3", "AUA Music Club", emptyList(), "Play, jam, and perform.")
        )
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp)
        .padding(bottom = 30.dp)){
        Spacer(modifier = Modifier.height(40.dp))
        Text("Suggested Groups", fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 20.sp)

        LazyColumn(modifier = Modifier
            .weight(1f)
            .padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(allGroups) { group ->
                OnboardGroupCard(
                    group = group,
                    onIgnore = { allGroups.remove(group) },
                    onJoin = { if (!UserSession.Groups.contains(group)) UserSession.Groups.add(group) }
                )
            }
        }
        OutlinedTextField(value = "", onValueChange = {}, placeholder = { Text("Search groups...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { onFinish() },
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Finish", color = Color.White)
        }
    }
}

@Composable
fun OnboardGroupCard(group: Group, onIgnore: () -> Unit, onJoin: () -> Unit) {
    val isJoined = UserSession.Groups.contains(group)
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(group.name, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(group.description, color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("Ignore", modifier = Modifier
                    .weight(1f)
                    .clickable { onIgnore() }
                    .padding(8.dp), textAlign = TextAlign.Center, color = Color.DarkGray)
                Surface(
                    color = if (isJoined) Color.Gray else BrandGreenAccent,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onJoin() }
                ) {
                    Text(text = if (isJoined) "Joined" else "Join", modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                }
            }
        }
    }
}

// --- MAIN DASHBOARD VIEW & ACTUAL POPUP DIALOGS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniFindDashboard() {
    var currentScreen by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    var showCreateMenu by remember { mutableStateOf(false) }

    var showGroupDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }
    var showChatDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackgroundColor,
        bottomBar = {
            NavigationBar(containerColor = CardSurfaceColor) {
                val entries = AppDestinations.entries
                entries.forEachIndexed { index, target ->
                    val isSelected = currentScreen == target

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            currentScreen = target
                            showCreateMenu = false
                        },
                        label = { Text(target.label, fontSize = 11.sp) },
                        icon = {
                            BadgedBox(badge = {
                                if (target.hasBadge) {
                                    val unreadCount = UserSession.Messages.count { it.isUnread }
                                    if (unreadCount > 0) {
                                        Badge(containerColor = BrandYellowAccent) {
                                            Text(unreadCount.toString(), color = BrandDarkBlue, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }) {
                                DestinationIcon(destination = target, tintColor = if (isSelected) BrandOrange else BrandDarkBlue)
                            }
                        }
                    )

                    if (index == 1) {
                        NavigationBarItem(
                            selected = showCreateMenu,
                            onClick = { showCreateMenu = !showCreateMenu },
                            label = { Text("Create", fontSize = 11.sp) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Quick Create Action",
                                    tint = if (showCreateMenu) BrandOrange else BrandDarkBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {
            when (currentScreen) {
                AppDestinations.HOME -> HomeScreen()
                AppDestinations.SEARCH -> SearchScreen()
                AppDestinations.MESSAGES -> TextScreen()
                AppDestinations.PROFILE -> ProfileScreen()
            }

            if (showCreateMenu) {
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                        .width(200.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = "Create New", fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))

                        // Custom Safe Divider
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.LightGray.copy(alpha = 0.4f)))

                        CreateMenuItem(label = "Group") {
                            showCreateMenu = false
                            showGroupDialog = true
                        }
                        CreateMenuItem(label = "Event") {
                            showCreateMenu = false
                            showEventDialog = true
                        }
                        CreateMenuItem(label = "Text Message") {
                            showCreateMenu = false
                            showChatDialog = true
                        }
                    }
                }
            }

            // --- 1. ΔΙΑΛΟΓΟΣ ΔΗΜΙΟΥΡΓΙΑΣ ΟΜΑΔΑΣ (GROUP) ---
            if (showGroupDialog) {
                var groupName by remember { mutableStateOf("") }
                var groupDesc by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showGroupDialog = false },
                    title = { Text("Create New Group", color = BrandDarkBlue, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = groupName, onValueChange = { groupName = it }, label = { Text("Group Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = groupDesc, onValueChange = { groupDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                        }
                    },
                    confirmButton = {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
                            onClick = {
                                if (groupName.isNotBlank()) {
                                    val newId = (UserSession.Groups.size + 1).toString()
                                    UserSession.Groups.add(Group(newId, groupName, emptyList(), groupDesc))
                                }
                                showGroupDialog = false
                            }
                        ) { Text("Create", color = Color.White) }
                    },
                    dismissButton = { TextButton(onClick = { showGroupDialog = false }) { Text("Cancel", color = Color.Gray) } }
                )
            }

            // --- 2. ΔΙΑΛΟΓΟΣ ΔΗΜΙΟΥΡΓΙΑΣ ΕΚΔΗΛΩΣΗΣ (EVENT) ---
            if (showEventDialog) {
                var eventTitle by remember { mutableStateOf("") }
                var eventDesc by remember { mutableStateOf("") }
                var associatedGroup by remember { mutableStateOf("All") }

                AlertDialog(
                    onDismissRequest = { showEventDialog = false },
                    title = { Text("Create New Event", color = BrandDarkBlue, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = eventTitle, onValueChange = { eventTitle = it }, label = { Text("Event Title") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = eventDesc, onValueChange = { eventDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())

                            Text("Select Group Source:", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                            val availableGroups =   UserSession.Groups.map { it.name }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(availableGroups) { grp ->
                                    val isSelected = grp == associatedGroup
                                    Surface(
                                        color = if (isSelected) BrandOrange else Color.LightGray.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable { associatedGroup = grp }
                                    ) {
                                        Text(grp, modifier = Modifier.padding(6.dp), fontSize = 12.sp, color = BrandDarkBlue)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
                            onClick = {
                                if (eventTitle.isNotBlank()) {
                                    val newId = (UserSession.Events.size + 1).toString()
                                    UserSession.Events.add(Event(newId, eventTitle, eventDesc, associatedGroup, Date(), LocalTime.now()))
                                    currentScreen = AppDestinations.HOME
                                }
                                showEventDialog = false
                            }
                        ) { Text("Post Event", color = Color.White) }
                    },
                    dismissButton = { TextButton(onClick = { showEventDialog = false }) { Text("Cancel", color = Color.Gray) } }
                )
            }

            // --- 3. ΔΙΑΛΟΓΟΣ ΔΗΜΙΟΥΡΓΙΑΣ CHAT THREAD (TEXT MESSAGE) ---
            if (showChatDialog) {
                AlertDialog(
                    onDismissRequest = { showChatDialog = false },
                    title = { Text("Start Chat Thread", color = BrandDarkBlue, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Select a student or group to message:", color = Color.Gray, fontSize = 13.sp)

                            val targets = remember {
                                val baseList = mutableListOf("John Smith", "Maria Pappa", "Kostas Vele", "AUEB Foodies", "Robotics Club")
                                UserSession.Friends.forEach { if (!baseList.contains(it)) baseList.add(it) }
                                UserSession.Groups.forEach { if (!baseList.contains(it.name)) baseList.add(it.name) }
                                baseList
                            }

                            Box(modifier = Modifier.heightIn(max = 200.dp)) {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(targets) { target ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Color.LightGray.copy(alpha = 0.2f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    if (UserSession.Messages.none { grp -> grp.sender == target }) {
                                                        val newId =
                                                            (UserSession.Messages.size + 1).toString()
                                                        UserSession.Messages.add(
                                                            Message(
                                                                newId,
                                                                target,
                                                                "Thread started just now...",
                                                                false
                                                            )
                                                        )
                                                    }
                                                    currentScreen = AppDestinations.MESSAGES
                                                    showChatDialog = false
                                                }
                                                .padding(12.dp)
                                        ) {
                                            Text(target, color = BrandDarkBlue, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = { showChatDialog = false }) { Text("Close", color = Color.Gray) } }
                )
            }
        }
    }
}

@Composable
fun CreateMenuItem(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = BrandDarkBlue, fontSize = 14.sp)
    }
}

// --- FEATURE SCREENS ---
@Composable
fun HomeScreen() {
    if (UserSession.Events.isEmpty()) {
        UserSession.Events.addAll(
            listOf(
                Event("1", "Burger Tasting", "Join us for local burgers", "AUEB Foodies", Date(), LocalTime.of(19, 0)),
                Event("2", "Intercultural Dinner", "A night of diverse cuisines", "AUEB Foodies", Date(), LocalTime.of(20, 0)),
                Event("3", "Robotics Meetup", "Building cool bots", "Robotics Club", Date(), LocalTime.of(17, 30))
            )
        )
    }
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("All") }

    // State to track which event is currently clicked/open in the big window
    var detailedEvent by remember { mutableStateOf<Event?>(null) }

    val filteredEvents = when (selectedFilter) {
        "All" -> UserSession.Events
        "Recommended" -> UserSession.Events.filter { event ->
            !UserSession.Groups.any { group -> group.name == event.groupId }
        }
        else -> UserSession.Events.filter { it.groupId == selectedFilter }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text("${filteredEvents.size} Upcoming Events", modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue, fontWeight = FontWeight.Medium)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(filteredEvents) { event ->
                val isGroupJoined = UserSession.Groups.any { it.name == event.groupId }

                PrimaryEventCard(
                    event = event,
                    isJoined = event.isJoined,
                    isRecommended = !isGroupJoined,
                    onJoinClick = {
                        val index = UserSession.Events.indexOfFirst { it.id == event.id }
                        if (index != -1) {
                            UserSession.Events[index] = event.copy(isJoined = !event.isJoined)
                        }
                    },
                    // Pass a click handler down to open the dialog
                    onCardClick = { detailedEvent = event }
                )
            }
        }

        HorizontalFilterRow(
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it },
            extraOptions = listOf("Recommended")
        )
    }

    // --- BIG DETAILED WINDOW (DIALOG) ---
    detailedEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { detailedEvent = null },
            title = { Text(text = event.title, fontWeight = FontWeight.Bold, color = BrandDarkBlue) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hosted by: ${event.groupId}", color = BrandOrange, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(text = formatEventDateTime(event.date, event.time), color = Color.Gray, fontSize = 13.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(text = event.description, color = BrandDarkBlue, fontSize = 15.sp)
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = BrandDarkBlue),
                    onClick = {
                        // Construct exact execution timestamp for the phone's calendar
                        val cal = Calendar.getInstance().apply {
                            time = event.date
                            set(Calendar.HOUR_OF_DAY, event.time.hour)
                            set(Calendar.MINUTE, event.time.minute)
                        }

                        // Fire Android Intent to open native system calendar setup
                        val intent = Intent(Intent.ACTION_INSERT).apply {
                            data = CalendarContract.Events.CONTENT_URI
                            putExtra(CalendarContract.Events.TITLE, event.title)
                            putExtra(CalendarContract.Events.DESCRIPTION, event.description)
                            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, cal.timeInMillis)
                            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, cal.timeInMillis + (60 * 60 * 1000)) // Default 1 Hour duration
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("Add to Calendar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { detailedEvent = null }) {
                    Text("Close", color = Color.Gray)
                }
            }
        )
    }
}
@Composable
fun SearchScreen() {
    val allResults = listOf("AUEB Foodies", "Robotics Club", "Burger Tasting", "Olympiacos FC")
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("AUEB") }
    val filtered = allResults.filter { it.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Card(modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text("${filtered.size} Results", modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(filtered) { result -> Text(result, modifier = Modifier.padding(16.dp)) }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            // Just pass the custom "Unread Messages" flag as an extra option
            HorizontalFilterRow(
                selectedFilter = selectedFilter,
                onFilterSelected = { filter -> selectedFilter = filter },
                extraOptions = listOf("Unread Messages")
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, placeholder = { Text("Search...") }, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun TextScreen() {
    if (UserSession.Messages.isEmpty()) {
        UserSession.Messages.addAll(
            listOf(
                Message("1", "AUEB Foodies", "New event added!", true),
                Message("2", "John Smith", "Hey, are you going?", false)
            )
        )
        UserSession.ChatHistories["AUEB Foodies"] = remember {
            mutableStateListOf(
                ChatMessage(
                    "1",
                    "AUEB Foodies",
                    "Welcome to AUEB Foodies group chat!",
                    false,
                    "12:00 PM"
                ),
                ChatMessage("2", "AUEB Foodies", "New event added!", false, "12:05 PM")
            )
        }
        UserSession.ChatHistories["John Smith"] = remember {
            mutableStateListOf(
                ChatMessage("1", "John Smith", "Hey, are you going?", false, "Yesterday")
            )
        }
    }

    val messages = UserSession.Messages
    var selectedFilter by remember { mutableStateOf("All") }
    var activeChatSender by remember { mutableStateOf<String?>(null) }

    if (activeChatSender != null) {
        val senderName = activeChatSender!!

        // Fixed Explicit Type Inference here
        val history = UserSession.ChatHistories.getOrPut(senderName) { mutableStateListOf<ChatMessage>() }

        ChatDetailScreen(
            senderName = senderName,
            chatMessages = history,
            onBack = { activeChatSender = null },
            onSendMessage = { newText ->
                val newMsgId = (history.size + 1).toString()
                val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val currentTime = sdf.format(Date())

                history.add(ChatMessage(newMsgId, "Me", newText, true, currentTime))

                val index = messages.indexOfFirst { it.sender == senderName }
                if (index != -1) {
                    messages[index] = messages[index].copy(preview = newText, isUnread = false)
                }
            }
        )
    } else {
        val filteredMessages = when (selectedFilter) {
            "AUEB Foodies" -> messages.filter { it.sender == "AUEB Foodies" }
            "Unread Messages" -> messages.filter { it.isUnread }
            else -> messages
        }

        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
                Text(text = "${messages.count { it.isUnread }} New Messages", modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue, fontWeight = FontWeight.Bold)
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(filteredMessages) { msg ->
                    InboxItem(
                        title = msg.sender,
                        subtitle = msg.preview,
                        alert = msg.isUnread,
                        onClick = {
                            val index = messages.indexOfFirst { it.id == msg.id }
                            if (index != -1) {
                                messages[index] = messages[index].copy(isUnread = false)
                            }
                            activeChatSender = msg.sender
                        }
                    )
                }
            }

            // Pass specific search tabs as extra options, keeping "All" and groups up front
            HorizontalFilterRow(
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it },
                extraOptions = listOf("Events", "Groups")
            )
        }
    }
}

@Composable
fun ChatDetailScreen(senderName: String, chatMessages: List<ChatMessage>, onBack: () -> Unit, onSendMessage: (String) -> Unit) {
    var typedText by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .background(CardSurfaceColor)
            .padding(horizontal = 8.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back", color = BrandOrange, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = senderName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
        }

        LazyColumn(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chatMessages) { chatMsg ->
                val isMe = chatMsg.isFromMe
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart) {
                    Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                        Surface(
                            color = if (isMe) BrandDarkBlue else CardSurfaceColor,
                            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = if (isMe) 12.dp else 0.dp, bottomEnd = if (isMe) 0.dp else 12.dp),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Text(text = chatMsg.text, color = if (isMe) Color.White else Color.Black, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 15.sp)
                        }
                        Text(text = chatMsg.timestamp, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp))
                    }
                }
            }
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .background(CardSurfaceColor)
            .padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = typedText, onValueChange = { typedText = it }, placeholder = { Text("Type a message...") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent, unfocusedBorderColor = Color.LightGray))
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (typedText.isNotBlank()) {
                        onSendMessage(typedText)
                        typedText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
                shape = RoundedCornerShape(24.dp)
            ) { Text("Send", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun InboxItem(title: String, subtitle: String, alert: Boolean = false, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurfaceColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(title, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
        }
        if (alert) {
            Box(modifier = Modifier
                .size(18.dp)
                .background(BrandYellowAccent, CircleShape), contentAlignment = Alignment.Center) {
                Text(text = "1", fontSize = 11.sp, color = BrandDarkBlue, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    var isEditing by remember { mutableStateOf(false) }

    // Local edit states initialized with session values or fallbacks
    var editUsername by remember { mutableStateOf(UserSession.username.ifBlank { "John Velentzas" }) }
    var editUniversity by remember { mutableStateOf(UserSession.university.ifBlank { "AUEB" }) }
    var editCourse by remember { mutableStateOf(UserSession.course.ifBlank { "Informatics" }) }
    var editYear by remember { mutableStateOf(UserSession.year.ifBlank { "5" }) }
    var editBirthday by remember { mutableStateOf(UserSession.birthday.ifBlank { "01/01/2000" }) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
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

        // --- 4. MANAGING ACTIVE GROUPS (LEAVE OPTION) ---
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
    }
}

// Simple internal component to safely render clean labeled metadata rows
@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, color = BrandDarkBlue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

// --- ATOM UI COMPONENTS ---
@Composable
fun PrimaryEventCard(
    event: Event,
    isJoined: Boolean,
    isRecommended: Boolean,
    onJoinClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {onCardClick()},
        colors = CardDefaults.cardColors(containerColor = CardSurfaceColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BrandDarkBlue)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Εμφάνιση του Recommended Tag αν ο χρήστης δεν ανήκει στο Group
                    if (isRecommended) {
                        Surface(color = BrandYellowAccent.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                            Text("Recommended", color = BrandYellowAccent, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(color = BrandOrange.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                        Text(event.groupId, color = BrandOrange, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(event.description, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))

            // Κάτω μπάρα με την ημερομηνία και το κουμπί Join
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatEventDateTime(event.date, event.time), fontSize = 13.sp, color = BrandDarkBlue)

                Button(
                    onClick = onJoinClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isJoined) BrandGreenAccent else BrandDarkBlue
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = if (isJoined) "Joined" else "Join",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun HorizontalFilterRow(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    extraOptions: List<String> = emptyList()
) {
    // Dynamically builds the filter list: "All" first, then joined groups, then any screen-specific options
    val filterItems = remember(UserSession.Groups.size, extraOptions) {
        val groupNames = UserSession.Groups.map { it.name }
        (listOf("All") + groupNames + extraOptions).distinct()
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        items(filterItems) { filterText ->
            val isSelected = filterText == selectedFilter
            Surface(
                color = if (isSelected) BrandGreenAccent else Color(0xFFE5E5E9),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.clickable { onFilterSelected(filterText) }
            ) {
                Text(
                    text = filterText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    color = BrandDarkBlue,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

fun formatEventDateTime(date: Date, time: LocalTime): String {
    val dateFormatter = SimpleDateFormat("EEE", Locale.getDefault())
    return "${dateFormatter.format(date)} • ${time.hour}:${time.minute.toString().padStart(2, '0')}"
}

data class Message(val id: String, val sender: String, val preview: String, var isUnread: Boolean)

data class ChatMessage(val id: String, val sender: String, val text: String, val isFromMe: Boolean, val timestamp: String)

// Global Reactive Shared State
object UserSession {
    var username = ""
    var password = ""
    var birthday = ""
    var university = ""
    var course = ""
    var year = ""
    val Interests = mutableStateListOf<String>()
    val Friends = mutableStateListOf<String>()
    val Groups = mutableStateListOf<Group>()
    val Events = mutableStateListOf<Event>()
    val Messages = mutableStateListOf<Message>()
    val ChatHistories = mutableMapOf<String, SnapshotStateList<ChatMessage>>()
}

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val groupId: String,
    val date: Date,
    val time: LocalTime,
    val isJoined: Boolean = false // Added this flag
)

data class Group(val id: String, val name: String, val memberIds: List<String>, val description: String)