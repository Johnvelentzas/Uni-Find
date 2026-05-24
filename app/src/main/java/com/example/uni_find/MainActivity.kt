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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Locale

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

// Map your R.drawable resources directly to the destinations
enum class AppDestinations(val label: String, val iconResId: Int, val hasBadge: Boolean = false) {
    HOME("Home", R.drawable.ic_home),
    SEARCH("Search", R.drawable.ic_search),
    MESSAGES("Messages", R.drawable.ic_messages, hasBadge = true),
    CALENDAR("Calendar", R.drawable.ic_calendar, hasBadge = true),
    PROFILE("Profile", R.drawable.ic_profile)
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

// --- CORE UTILITY: R.DRAWABLE ICON COMPONENT ---
@Composable
fun DestinationIcon(destination: AppDestinations, tintColor: Color) {
    Icon(
        painter = painterResource(id = destination.iconResId),
        contentDescription = destination.label,
        tint = tintColor,
        modifier = Modifier.size(24.dp)
    )
}

// --- ZERO-DEPENDENCY FLEXIBLE FLOW LAYOUT FOR ONBOARDING TAGS ---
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

// --- 1. STARTUP SCREEN ---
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

// --- 2. AUTHENTICATION & ONBOARDING SUB-SCREENS ---
@Composable
fun LogInScreen(onCompleted: () -> Unit) {
    // Add mutable state for username and password
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Username", color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it }, // Update state when user types
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Password", color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it }, // Update state when user types
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreenAccent)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Forgot password?", color = BrandOrange, fontSize = 14.sp, modifier = Modifier.clickable { })
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onCompleted,
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
            modifier = Modifier.align(Alignment.End),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Log in >", color = Color.White)
        }
    }
}

@Composable
fun UsernameScreen(onNext: () -> Unit) {
    // Add mutable state for the username text field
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
                UserSession.username = it }, // Update state when user types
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
    // Add mutable state for the password text field
    var passwordInput by remember { mutableStateOf(UserSession.password) }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Create a strong password", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = passwordInput,
            onValueChange = { passwordInput = it
                UserSession.password = it }, // Update state when user types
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
    // Add independent state tracking for each text field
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
                UserSession.birthday = it}, // Let the user type
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("DD/MM/YYYY") }
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("University", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = university,
            onValueChange = { university = it
                UserSession.university = it}, // Let the user edit
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Course", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = course,
            onValueChange = { course = it
                UserSession.course = it}, // Let the user edit
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Year", color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = year,
            onValueChange = { year = it
                UserSession.year = it}, // Let the user edit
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

    // Create a dynamic state list to keep track of whichever tags are selected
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
        Text(
            text = "Select your interests:",
            fontWeight = FontWeight.Bold,
            color = BrandDarkBlue,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        CustomFlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalSpacing = 8.dp,
            verticalSpacing = 8.dp
        ) {
            tags.forEach { tag ->
                // Check if this specific tag is currently inside our selected list
                val isSelected = selectedTags.contains(tag)

                Surface(
                    color = if (isSelected) BrandGreenAccent else CardSurfaceColor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
                        .clickable {
                            // If it's already selected, remove it. Otherwise, add it!
                            if (isSelected) {
                                selectedTags.remove(tag)
                            } else {
                                selectedTags.add(tag)
                            }
                        }
                ) {
                    Text(
                        text = tag,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        fontSize = 14.sp,
                        color = BrandDarkBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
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
fun FriendsScreen(onNext: () -> Unit) {
    // Mock data for the UI
    val allFriends = listOf("John Smith", "Maria Pappa", "Kostas Vele", "Takis Papad", "Eleni K.")

    // Reference the singleton list
    val friends = UserSession.Friends

    Column(modifier = Modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .padding(24.dp, bottom = 30.dp)) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Connect with friends", fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 20.sp)

        LazyColumn(modifier = Modifier
            .weight(1f)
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
                            // Toggle selection
                            if (isSelected) friends.remove(friendName)
                            else friends.add(friendName)
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(friendName, color = BrandDarkBlue)
                    // Visual indicator (Circle)
                    Box(modifier = Modifier
                        .size(18.dp)
                        .background(
                            if (isSelected) BrandGreenAccent else Color.LightGray,
                            CircleShape
                        ))
                }
            }
        }

        // Search field (Optional: make this functional later by filtering the allFriends list)
        var searchQuery by remember { mutableStateOf("") }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search friends...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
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
fun GroupsScreen(onFinish: () -> Unit) {
    val allGroups = remember {
        mutableStateListOf(
            Group("1", "AUEB Foodies",emptyList(), "Do you love food? Join us!"),
            Group("2", "Olympiacos FC",emptyList(), "Only for true fans."),
            Group("3", "AUA Music Club",emptyList(), "Play, jam, and perform.")
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(AppBackgroundColor).padding(24.dp, bottom = 30.dp).verticalScroll(rememberScrollState())) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Suggested Groups", fontWeight = FontWeight.Bold, color = BrandDarkBlue, fontSize = 20.sp)

        LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(allGroups) { group ->
                OnboardGroupCard(
                    group = group,
                    onIgnore = {allGroups.remove(group)},
                    onJoin = { UserSession.Groups.add(group) })
            }
        }

        OutlinedTextField(value = "", onValueChange = {}, placeholder = { Text("Search groups...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                // Optional: Print to log for debugging
                println("User joined groups: ${UserSession.Groups}")
                onFinish()
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreenAccent),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Finish", color = Color.White)
        }
    }
}

@Composable
fun OnboardGroupCard(group: Group, onIgnore: () -> Unit, onJoin: () -> Unit) {
    val joinedGroups = UserSession.Groups
    val isJoined = joinedGroups.contains(group)

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(group.name, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(group.description, color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("Ignore", modifier = Modifier
                    .weight(1f)
                    .clickable { onIgnore() }
                    .padding(8.dp),
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray)

                Surface(
                    color = if (isJoined) Color.Gray else BrandGreenAccent,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onJoin() } // This triggers the parent's logic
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
}

// --- 3. MAIN DASHBOARD VIEW CONTEXT ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniFindDashboard() {
    var currentScreen by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackgroundColor,
        bottomBar = {
            NavigationBar(containerColor = CardSurfaceColor) {
                AppDestinations.entries.forEach { target ->
                    val isSelected = currentScreen == target
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = target },
                        label = { Text(target.label, fontSize = 11.sp) },
                        icon = {
                            BadgedBox(badge = {
                                if (target.hasBadge) {
                                    Badge(containerColor = BrandYellowAccent) {
                                        Text("1", color = BrandDarkBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }) {
                                DestinationIcon(destination = target, tintColor = if (isSelected) BrandOrange else BrandDarkBlue)
                            }
                        }
                    )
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
                AppDestinations.CALENDAR -> CalendarScreen()
                AppDestinations.PROFILE -> ProfileScreen()
            }
        }
    }
}

// --- 4. PRIMARY FEATURE SCREENS ---
@Composable
fun HomeScreen() {
    // Note: Use java.util.Date() and java.time.LocalTime.now() for dummy data
    val allEvents = remember {
        listOf(
            Event("1", "Burger Tasting", "Join us for local burgers", "AUEB Foodies",
                Date(), LocalTime.of(19, 0)),
            Event("2", "Intercultural Dinner", "A night of diverse cuisines", "AUEB Foodies",
                Date(), LocalTime.of(20, 0)),
            Event("3", "Robotics Meetup", "Building cool bots", "Robotics Club",
                Date(), LocalTime.of(17, 30))
        )
    }

    var selectedFilter by remember { mutableStateOf("All") }

    // Filter logic based on groupId
    val filteredEvents = if (selectedFilter == "All") allEvents else allEvents.filter { it.groupId == selectedFilter }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text("${filteredEvents.size} Upcoming Events", modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue, fontWeight = FontWeight.Medium)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(filteredEvents) { event ->
                PrimaryEventCard(
                    event = event,
                    isJoined = UserSession.Events.contains(event),
                    onJoin = {
                        if (!UserSession.Events.contains(event)) UserSession.Events.add(event)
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
@Composable
fun SearchScreen() {
    // Mock searchable content (you can merge Events, Groups, etc.)
    val allResults = listOf("AUEB Foodies", "Robotics Club", "Burger Tasting", "Olympiacos FC")
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("AUEB") }
    // Filter logic
    val filtered = allResults.filter { it.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor)) {
            Text("${filtered.size} Results", modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center, color = BrandDarkBlue)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(filtered) { result ->
                // Reuse your existing components here
                Text(result, modifier = Modifier.padding(16.dp))
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalFilterRow(
                items = listOf("AUEB", "Events", "Groups"),
                selectedFilter = selectedFilter,
                onFilterSelected = {selectedFilter = it}
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search...") },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

data class Message(val id: String, val sender: String, val preview: String, var isUnread: Boolean)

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

@Composable
fun CalendarScreen() {
    val todaysEvents = UserSession.Events

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Today", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("${todaysEvents.size} Activities", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.fillMaxSize().background(CardSurfaceColor, RoundedCornerShape(12.dp)).padding(12.dp)) {
            // Background Grid
            Column {
                listOf("12 am", "1 pm", "2 pm", "3 pm", "4 pm", "5 pm", "6 pm", "7 pm", "8 pm", "9 pm").forEach { timeLabel ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(40.dp)) {
                        Text(timeLabel, fontSize = 12.sp, color = BrandDarkBlue, modifier = Modifier.width(45.dp))
                        Spacer(modifier = Modifier.height(1.dp).weight(1f).background(Color.LightGray))
                    }
                }
            }

            // Map the events onto the grid
            todaysEvents.forEach { event ->
                // Simple math: (hour - startHour) * rowHeight.
                // Adjust '190.dp' to match your grid starting offset
                Surface(
                    color = BrandYellowAccent, shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(start = 55.dp, top = 190.dp).fillMaxWidth().height(60.dp)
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

@Composable
fun ProfileScreen() {
    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier
                    .size(45.dp)
                    .background(BrandDarkBlue, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painter = painterResource(id = R.drawable.ic_profile), contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("John Velentzas", fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                    Text("john_vele", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
        item {
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp)) {
                Text("University info", fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.padding(bottom = 6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("University", color = Color.Gray); Text("AUEB") }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Course", color = Color.Gray); Text("Informatics") }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Year", color = Color.Gray); Text("5") }
            }
        }
        item {
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Chronological"); Switch(checked = true, onCheckedChange = {}) }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Hide private events"); Switch(checked = false, onCheckedChange = {}) }
            }
        }
        item {
            Column(modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceColor, RoundedCornerShape(12.dp))
                .padding(16.dp)) {
                Text("favourites", fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                listOf("AUEB Foodies", "Group 2", "Group 3").forEach { fav ->
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(fav, color = BrandDarkBlue)
                        Box(modifier = Modifier
                            .size(12.dp)
                            .background(BrandDarkBlue, CircleShape))
                    }
                }
            }
        }
    }
}

// --- 5. ATOM UI COMPONENTS ---
@Composable
fun PrimaryEventCard(event: Event, isJoined: Boolean, onJoin: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardSurfaceColor), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BrandDarkBlue)
            Text(event.description, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))
            // Display formatted date and time
            Text(formatEventDateTime(event.date, event.time), fontSize = 13.sp, color = BrandDarkBlue)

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
            Box(modifier = Modifier
                .size(18.dp)
                .background(BrandYellowAccent, CircleShape), contentAlignment = Alignment.Center) {
                Text("1", fontSize = 10.sp, color = BrandDarkBlue, fontWeight = FontWeight.Bold)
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
fun formatEventDateTime(date: Date, time: LocalTime): String {
    val dateFormatter = SimpleDateFormat("EEE", Locale.getDefault()) // e.g., "Sat"
    return "${dateFormatter.format(date)} • ${time.hour}:${time.minute.toString().padStart(2, '0')}"
}
// This object lives as long as your app is running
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

}

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val groupId: String, // Links to the group
    val date: Date,
    val time: LocalTime
)

data class Group(
    val id: String,
    val name: String,
    val memberIds: List<String>,
    val description: String
)