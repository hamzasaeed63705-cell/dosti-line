package com.dostiline.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Accent = Color(0xFFFF3D57)

data class Video(val title: String, val channel: String, val views: String,
                 val duration: String, val colors: List<Color>, val tag: String)

private val demoVideos = listOf(
    Video("Amazing places you should see", "Dosti Travel", "24K views • 2 days ago", "12:48",
        listOf(Color(0xFF126B78), Color(0xFF65C5B7)), "TRAVEL"),
    Video("Funny moments that made my day", "Desi Fun", "8.2K views • 1 day ago", "08:16",
        listOf(Color(0xFF6B348C), Color(0xFFE78B70)), "FUN"),
    Video("Peaceful nature and relaxing sounds", "Nature World", "51K views • 1 week ago", "15:02",
        listOf(Color(0xFF285B36), Color(0xFF9AC66B)), "NATURE")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DostiTvApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DostiTvApp() {
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Video?>(null) }
    var liked by remember { mutableStateOf(setOf<String>()) }
    var subscribed by remember { mutableStateOf(setOf<String>()) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                                .background(Accent), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                            }
                            Spacer(Modifier.width(9.dp))
                            Text("Dosti", fontWeight = FontWeight.Bold, fontSize = 21.sp)
                            Text(" TV", color = Accent, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { tab = "Search" }) { Icon(Icons.Default.Search, "Search") }
                        IconButton(onClick = { tab = "Notifications" }) { Icon(Icons.Default.NotificationsNone, "Notifications") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Color.White) {
                    listOf("Home", "Shorts", "Upload", "Subscriptions", "You").forEach { item ->
                        val icon = when (item) {
                            "Home" -> Icons.Default.Home
                            "Shorts" -> Icons.Default.Movie
                            "Upload" -> Icons.Default.AddCircle
                            "Subscriptions" -> Icons.Default.Subscriptions
                            else -> Icons.Default.Person
                        }
                        NavigationBarItem(
                            selected = tab == item, onClick = { tab = item },
                            icon = { Icon(icon, item) }, label = { Text(item, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent, indicatorColor = Accent.copy(alpha = .15f),
                                selectedTextColor = Color.White, unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                "Home" -> HomeScreen(Modifier.padding(padding), demoVideos, liked, { liked = if (it in liked) liked - it else liked + it }, { selected = it })
                "Search" -> SearchScreen(Modifier.padding(padding), query, { query = it }, demoVideos) { selected = it }
                "Shorts" -> ShortsScreen(Modifier.padding(padding))
                "Upload" -> UploadScreen(Modifier.padding(padding))
                "Subscriptions" -> SimpleScreen(Modifier.padding(padding), "Your subscriptions", "Channels you follow will appear here.")
                "Notifications" -> SimpleScreen(Modifier.padding(padding), "Notifications", "You're all caught up.")
                else -> SimpleScreen(Modifier.padding(padding), "Your channel", "Welcome to Dosti line. Your profile and uploaded videos will appear here.")
            }
        }
        selected?.let { video ->
            AlertDialog(
                onDismissRequest = { selected = null },
                title = { Text(video.title) },
                text = { Text("Video preview for ${video.channel}. Connect a video player and media URL to play full videos.") },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("Close") } },
                containerColor = Panel, titleContentColor = Color.White, textContentColor = Color.LightGray
            )
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier, videos: List<Video>, liked: Set<String>,
               onLike: (String) -> Unit, onOpen: (Video) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Music", "Gaming", "News", "Learning").forEachIndexed { i, label ->
                    Surface(color = if (i == 0) Color.White else Panel,
                        shape = RoundedCornerShape(18.dp)) {
                        Text(label, Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            color = if (i == 0) Ink else Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
        items(videos) { video ->
            Column(Modifier.fillMaxWidth().clickable { onOpen(video) }) {
                Box(Modifier.fillMaxWidth().height(205.dp)
                    .background(Brush.linearGradient(video.colors))) {
                    Text(video.tag, Modifier.align(Alignment.Center), color = Color.White,
                        fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text(video.duration, Modifier.align(Alignment.BottomEnd).padding(10.dp)
                        .background(Color.Black.copy(alpha = .8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp), color = Color.White, fontSize = 11.sp)
                }
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
                        Text(video.channel.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                        Text(video.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("${video.channel} • ${video.views}", color = Color.LightGray, fontSize = 12.sp)
                    }
                    IconButton(onClick = { onLike(video.title) }) {
                        Icon(if (video.title in liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            "Like", tint = if (video.title in liked) Accent else Color.LightGray)
                    }
                    Icon(Icons.Default.MoreVert, "More", tint = Color.LightGray, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}

@Composable
fun SearchScreen(modifier: Modifier, query: String, onQuery: (String) -> Unit,
                 videos: List<Video>, onOpen: (Video) -> Unit) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search Dosti line") }, leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true, colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = Accent, unfocusedBorderColor = Color.Gray))
        Spacer(Modifier.height(12.dp))
        videos.filter { it.title.contains(query, true) || it.channel.contains(query, true) }.forEach {
            Text(it.title, Modifier.fillMaxWidth().clickable { onOpen(it) }.padding(14.dp), color = Color.White)
        }
    }
}

@Composable
fun ShortsScreen(modifier: Modifier) {
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF24214A), Color(0xFF8B3C55))))) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.PlayCircle, null, tint = Color.White, modifier = Modifier.size(72.dp))
            Text("Dosti Shorts", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Vertical short videos will appear here", color = Color.White.copy(alpha = .8f))
        }
    }
}

@Composable
fun UploadScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.CloudUpload, null, tint = Accent, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Upload to Dosti line", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Add Android media picker, upload storage, and video processing to enable publishing.",
            color = Color.LightGray)
        Spacer(Modifier.height(18.dp))
        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
            Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Choose video (setup needed)")
        }
    }
}

@Composable
fun SimpleScreen(modifier: Modifier, title: String, subtitle: String) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Color.LightGray)
    }
}
