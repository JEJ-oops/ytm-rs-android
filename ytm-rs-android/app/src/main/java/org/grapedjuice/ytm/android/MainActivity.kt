package org.grapedjuice.ytm.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090909)
private val Surface = Color(0xFF171717)
private val Surface2 = Color(0xFF222222)
private val Muted = Color(0xFFA5A5A5)
private val Accent = Color(0xFFFF4545)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 9, 9)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 9)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        setContent { YtmAndroidApp() }
    }
}

private enum class Destination(val label: String) { Home("Home"), Explore("Explore"), Library("Library") }
private data class Mix(val title: String, val subtitle: String, val colors: List<Color>, val glyph: String)
private val mixes = listOf(
    Mix("Discover Mix", "Made for you", listOf(Color(0xFF8D3547), Color(0xFF251A38)), "✦"),
    Mix("Your likes", "Songs you love", listOf(Color(0xFFB14B36), Color(0xFF3A2024)), "♥"),
    Mix("Daily mix 1", "Your favorites", listOf(Color(0xFF3D6480), Color(0xFF172A3B)), "♫"),
    Mix("Chill mix", "Easy listening", listOf(Color(0xFF527A69), Color(0xFF1A342D)), "☾")
)

@Composable
private fun YtmAndroidApp() {
    var destination by remember { mutableStateOf(Destination.Home) }
    var showPlayer by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Surface, primary = Accent, onBackground = Color.White,
        onSurface = Color.White, secondary = Muted
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (showPlayer) {
                NowPlayingScreen(playing = playing, onPlay = { playing = !playing }, onBack = { showPlayer = false })
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Accent), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.GraphicEq, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("ytm", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
                        Text("-rs", color = Accent, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { destination = Destination.Explore }) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
                        IconButton(onClick = {}) { Icon(Icons.Rounded.AccountCircle, "Account", tint = Color.White) }
                    }
                    when (destination) {
                        Destination.Home -> HomeScreen(onOpenPlayer = { showPlayer = true })
                        Destination.Explore -> ExploreScreen(query, { query = it }, onOpenPlayer = { showPlayer = true })
                        Destination.Library -> LibraryScreen(onOpenPlayer = { showPlayer = true })
                    }
                    MiniPlayer(playing = playing, onPlay = { playing = !playing }, onOpen = { showPlayer = true })
                    NavigationBar(containerColor = Ink, contentColor = Color.White, tonalElevation = 0.dp) {
                        Destination.values().forEach { item ->
                            NavigationBarItem(selected = destination == item, onClick = { destination = item },
                                icon = { Icon(when(item) { Destination.Home -> Icons.Rounded.Home; Destination.Explore -> Icons.Rounded.Explore; Destination.Library -> Icons.Rounded.LibraryMusic }, item.label) },
                                label = { Text(item.label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = Accent, selectedTextColor = Color.White, indicatorColor = Color(0xFF382022), unselectedIconColor = Muted, unselectedTextColor = Muted))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onOpenPlayer: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("GOOD AFTERNOON", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                Text("Your soundtrack.\nYour world.", fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
                Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = true, onClick = {}, label = { Text("For you") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF3A2022), selectedLabelColor = Color.White))
                    FilterChip(selected = false, onClick = {}, label = { Text("Energize") })
                    FilterChip(selected = false, onClick = {}, label = { Text("Relax") })
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeading("Your quick picks", "PLAY ALL")
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    mixes.forEach { mix -> MixCard(mix, onOpenPlayer) }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeading("Made for your mood", "EXPLORE")
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("Late night", "Focus mode", "Main character").forEachIndexed { i, title ->
                        Column(Modifier.width(190.dp).clip(RoundedCornerShape(18.dp)).background(Surface).clickable { onOpenPlayer() }) {
                            Box(Modifier.fillMaxWidth().height(112.dp).background(Brush.linearGradient(listOf(mixes[i].colors[0], mixes[i].colors[1]))), contentAlignment = Alignment.Center) {
                                Text(mixes[i].glyph, color = Color.White.copy(alpha = .9f), fontSize = 48.sp)
                            }
                            Text(title, Modifier.padding(start = 12.dp, top = 10.dp, bottom = 12.dp), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading("Recently played", "HISTORY")
                SongRow("Birds of a Feather", "Billie Eilish", "B", onOpenPlayer)
                SongRow("Snooze", "SZA", "S", onOpenPlayer)
                SongRow("Die With A Smile", "Lady Gaga, Bruno Mars", "D", onOpenPlayer)
            }
        }
        item { Text("Preview interface · Connect the Rust music engine to enable your account and playback", Modifier.padding(horizontal = 20.dp), color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun ExploreScreen(query: String, onQuery: (String) -> Unit, onOpenPlayer: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Explore", Modifier.padding(start = 20.dp, top = 8.dp), fontSize = 30.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth().padding(16.dp), placeholder = { Text("Songs, artists, albums") }, leadingIcon = { Icon(Icons.Rounded.Search, null) }, singleLine = true, shape = RoundedCornerShape(18.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Surface2, focusedBorderColor = Accent))
        LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
            item { Text("BROWSE CATEGORIES", Modifier.padding(horizontal = 20.dp, vertical = 10.dp), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp) }
            items(listOf("New releases", "Charts", "Moods & genres", "Podcasts", "Live performances")) { name ->
                Row(Modifier.fillMaxWidth().clickable { onOpenPlayer() }.padding(horizontal = 20.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(Surface2), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MusicNote, null, tint = Accent) }
                    Text(name, Modifier.weight(1f).padding(start = 14.dp), fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Rounded.ChevronRight, null, tint = Muted)
                }
            }
            item { Text("Search and browse are UI previews until the upstream backend is integrated.", Modifier.padding(20.dp), color = Muted, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun LibraryScreen(onOpenPlayer: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Your library", Modifier.padding(start = 20.dp, top = 8.dp, bottom = 18.dp), fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Playlists", "Songs", "Albums", "Artists", "Downloads").forEachIndexed { i, label ->
                AssistChip(onClick = {}, label = { Text(label) }, leadingIcon = { Icon(if (i == 4) Icons.Rounded.Download else Icons.Rounded.MusicNote, null, Modifier.size(16.dp)) })
            }
        }
        Column(Modifier.padding(20.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface).padding(18.dp)) {
            Icon(Icons.Rounded.LibraryMusic, null, tint = Accent, modifier = Modifier.size(32.dp))
            Text("Your music lives here", Modifier.padding(top = 14.dp), fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Sign in and connect the original ytm-rs library to see your playlists, liked songs, albums and offline downloads.", Modifier.padding(top = 6.dp), color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            Button(onClick = onOpenPlayer, Modifier.padding(top = 16.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Text("Preview player") }
        }
    }
}

@Composable
private fun NowPlayingScreen(playing: Boolean, onPlay: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF48232B), Ink, Ink))).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.KeyboardArrowDown, "Close player", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("NOW PLAYING", fontSize = 10.sp, letterSpacing = 1.7.sp, color = Muted); Text("From your quick picks", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) { Icon(Icons.Rounded.MoreHoriz, "More", tint = Color.White) }
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Color(0xFFD16B60), Color(0xFF5B3048), Color(0xFF1D3049)))), contentAlignment = Alignment.Center) {
            Text("♫", fontSize = 116.sp, color = Color.White.copy(alpha = .9f), fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(30.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Your next favorite", fontSize = 22.sp, fontWeight = FontWeight.Bold); Text("ytm-rs Android preview", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp)) }
            IconButton(onClick = {}) { Icon(Icons.Rounded.FavoriteBorder, "Like", tint = Color.White) }
        }
        Slider(value = 0.32f, onValueChange = {}, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(alpha = .25f)))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("1:12", color = Muted, fontSize = 11.sp); Text("3:48", color = Muted, fontSize = 11.sp) }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
            IconButton(onClick = {}) { Icon(Icons.Rounded.Shuffle, "Shuffle", tint = Muted) }
            IconButton(onClick = {}) { Icon(Icons.Rounded.SkipPrevious, "Previous", modifier = Modifier.size(34.dp), tint = Color.White) }
            FilledIconButton(onClick = onPlay, modifier = Modifier.size(68.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = Ink)) { Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (playing) "Pause" else "Play", modifier = Modifier.size(36.dp)) }
            IconButton(onClick = {}) { Icon(Icons.Rounded.SkipNext, "Next", modifier = Modifier.size(34.dp), tint = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Rounded.QueueMusic, "Queue", tint = Muted) }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = {}) { Icon(Icons.Rounded.Lyrics, null); Spacer(Modifier.width(6.dp)); Text("Lyrics") }
            TextButton(onClick = {}) { Icon(Icons.Rounded.QueueMusic, null); Spacer(Modifier.width(6.dp)); Text("Up next") }
            TextButton(onClick = {}) { Icon(Icons.Rounded.Tune, null); Spacer(Modifier.width(6.dp)); Text("Audio") }
        }
    }
}

@Composable
private fun MiniPlayer(playing: Boolean, onPlay: () -> Unit, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF292020)).clickable { onOpen() }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(9.dp)).background(Brush.linearGradient(listOf(Color(0xFFBD665C), Color(0xFF34233F)))), contentAlignment = Alignment.Center) { Text("♫", color = Color.White, fontSize = 22.sp) }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) { Text("Your next favorite", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1); Text("ytm-rs preview", color = Muted, fontSize = 11.sp) }
        IconButton(onClick = onPlay) { Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (playing) "Pause" else "Play", tint = Color.White) }
        IconButton(onClick = onOpen) { Icon(Icons.Rounded.SkipNext, "Open player", tint = Color.White) }
    }
}

@Composable
private fun MixCard(mix: Mix, onClick: () -> Unit) {
    Column(Modifier.width(142.dp).clickable { onClick() }) {
        Box(Modifier.size(142.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(mix.colors)), contentAlignment = Alignment.Center) {
            Text(mix.glyph, fontSize = 56.sp, color = Color.White.copy(alpha = .92f))
            Box(Modifier.align(Alignment.BottomEnd).padding(9.dp).size(31.dp).clip(CircleShape).background(Color.Black.copy(alpha = .38f)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.PlayArrow, null, tint = Color.White) }
        }
        Text(mix.title, Modifier.padding(top = 9.dp), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(mix.subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SectionHeading(title: String, action: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(action, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun SongRow(title: String, artist: String, glyph: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Surface2), contentAlignment = Alignment.Center) { Text(glyph, color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1); Text(artist, fontSize = 12.sp, color = Muted, maxLines = 1) }
        Icon(Icons.Rounded.MoreHoriz, null, tint = Muted)
    }
}
