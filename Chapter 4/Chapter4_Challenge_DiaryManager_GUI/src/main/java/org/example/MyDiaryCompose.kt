package org.example

/*
 * NOTE: This file contains Jetpack Compose code for an Android application.
 * It is placed here for reference as requested. To run this, you need an
 * Android project (created via Android Studio) with Jetpack Compose enabled.
 * This code will not compile or run in the current JavaFX/Maven environment.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Data Models ---

data class DiaryEntryModel(
    val id: String,
    val title: String,
    val content: String,
    val time: String,
    val date: String, // e.g., "2023-10-26"
    val icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Create
)

// --- Sample Data ---

val sampleEntries = listOf(
    DiaryEntryModel("1", "Morning Reflections", "Started the day with some meditation and tea. Feeling grateful.", "8:15 AM", "2023-10-26", Icons.Default.Face),
    DiaryEntryModel("2", "A Productive Afternoon", "Finished the project proposal and sent it for review.", "1:30 PM", "2023-10-26", Icons.Default.CheckCircle),
    DiaryEntryModel("3", "Evening Walk", "Walked around the park, saw a beautiful sunset.", "6:45 PM", "2023-10-26", Icons.Default.Place)
)

// --- Main Composable ---

@Composable
fun MyDiaryApp() {
    var currentView by remember { mutableStateOf("Main") } // "Main" or "Alternative"

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF2196F3),
            secondary = Color(0xFF009688),
            background = Color(0xFFF5F5F5),
            surface = Color.White,
            onPrimary = Color.White,
            onSurface = Color.Black
        )
    ) {
        Scaffold(
            topBar = { TopAppBar(currentView) { currentView = if (currentView == "Main") "Alternative" else "Main" } },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { /* TODO: New Entry */ },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Entry")
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                if (currentView == "Main") {
                    MainScreenLayout()
                } else {
                    AlternativeViewLayout()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(currentView: String, onSwitchView: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Menu, contentDescription = "App Icon", tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("My Diary", fontWeight = FontWeight.Bold)
            }
        },
        actions = {
            IconButton(onClick = onSwitchView) {
                Icon(Icons.Default.Refresh, contentDescription = "Switch View")
            }
            IconButton(onClick = { /* Profile */ }) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.Gray)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

// --- View 1: Main Screen Layout (Calendar + List) ---

@Composable
fun MainScreenLayout() {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Search Bar
        SearchBar()
        
        // Split Content
        // For mobile, we usually stack. For tablet/desktop, we might use Row.
        // Assuming mobile portrait for this implementation, we'll stack Calendar then List.
        
        Column(modifier = Modifier.fillMaxSize()) {
            // Calendar Section (Simplified)
            CalendarSection()
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Entries Section
            EntriesListSection()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar() {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Search entries...", color = Color.Gray)
        }
    }
}

@Composable
fun CalendarSection() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) { Icon(Icons.Default.ArrowBack, "Prev") }
                Text("October 2024", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                IconButton(onClick = {}) { Icon(Icons.Default.ArrowForward, "Next") }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Days Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                    Text(day, color = Color.Gray, fontSize = 12.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Dates (Dummy Row for the week of 26th)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val dates = listOf(22, 23, 24, 25, 26, 27, 28)
                dates.forEach { date ->
                    val isSelected = date == 26
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent)
                    ) {
                        Text(
                            text = date.toString(),
                            color = if (isSelected) Color.White else Color.Black,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EntriesListSection() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            "Tuesday, October 26",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(sampleEntries) { entry ->
                EntryCard(entry)
            }
        }
    }
}

@Composable
fun EntryCard(entry: DiaryEntryModel) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(
                text = entry.time,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.width(60.dp)
            )
            Column {
                Text(entry.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(entry.content, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
            }
        }
    }
}

// --- View 2: Alternative View (Sidebar + List + Detail) ---

@Composable
fun AlternativeViewLayout() {
    Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Sidebar
        NavigationRail(
            containerColor = Color.White,
            modifier = Modifier.width(80.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            NavigationRailItem(
                selected = true,
                onClick = { },
                icon = { Icon(Icons.Default.DateRange, "Today") },
                label = { Text("Today") }
            )
            NavigationRailItem(
                selected = false,
                onClick = { },
                icon = { Icon(Icons.Default.List, "Entries") },
                label = { Text("Entries") }
            )
            Spacer(modifier = Modifier.weight(1f))
            NavigationRailItem(
                selected = false,
                onClick = { },
                icon = { Icon(Icons.Default.Settings, "Settings") },
                label = { Text("Settings") }
            )
        }
        
        // List of Entries
        Column(modifier = Modifier.width(300.dp).padding(16.dp)) {
            Text("Entries", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sampleEntries) { entry ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth().clickable { }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(entry.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(entry.title, fontWeight = FontWeight.Bold)
                                Text(entry.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
        
        // Detail View
        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Gratitude Journal", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = {}) { Icon(Icons.Outlined.FavoriteBorder, "Favorite") }
                        IconButton(onClick = {}) { Icon(Icons.Outlined.Edit, "Edit") }
                    }
                    Text("October 26, 2023", color = Color.Gray)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.",
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 1000, heightDp = 800)
@Composable
fun MyDiaryAppPreview() {
    MyDiaryApp()
}
