package com.rsounds.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF0B0A12)
private val SurfaceColor = Color(0xFF171522)
private val Accent = Color(0xFF9B7BFF)
private val PrimaryText = Color(0xFFF5F1FF)
private val SecondaryText = Color(0xFFAAA4BA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent,
                background = Background,
                surface = SurfaceColor,
                onPrimary = Color.White,
                onBackground = PrimaryText,
                onSurface = PrimaryText
            )) {
                RSoundsHome()
            }
        }
    }
}

@Composable
private fun RSoundsHome() {
    var selectedTab by remember { mutableStateOf("Home") }
    var isPlaying by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(42.dp).background(Accent.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Accent)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("RSOUNDS", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("MUSIC PLAYER", color = SecondaryText, fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                item {
                    Text(
                        when (selectedTab) {
                            "Search" -> "Temukan musik"
                            "Library" -> "Pustaka musik"
                            else -> "Musik untuk harimu"
                        },
                        color = PrimaryText, fontSize = 27.sp, fontWeight = FontWeight.Bold
                    )
                    Text("Musik lokal dan online dalam satu tempat.", color = SecondaryText, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(16.dp)).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = SecondaryText)
                        Text("Cari lagu, artis, atau album", color = SecondaryText, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("JELAJAHI", color = SecondaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ExploreTile("Lagu", Icons.Default.MusicNote, Modifier.weight(1f))
                            ExploreTile("Album", Icons.Default.Album, Modifier.weight(1f))
                            ExploreTile("Favorit", Icons.Default.FavoriteBorder, Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("MULAI DARI SINI", color = SecondaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Box(
                            modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(20.dp)).padding(18.dp)
                        ) {
                            Column {
                                Text("Perpustakaan masih kosong", color = PrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                Text("Pindai musik di perangkat untuk mulai mendengarkan.", color = SecondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                                Text("PEMINDAIAN BELUM TERSEDIA", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(top = 14.dp))
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(42.dp).background(Accent.copy(alpha = 0.18f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Accent)
                }
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Belum ada lagu", color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Pilih musik dari perangkat", color = SecondaryText, fontSize = 11.sp)
                }
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Jeda demo" else "Putar demo",
                    tint = Accent,
                    modifier = Modifier.size(30.dp).clickable { isPlaying = !isPlaying }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomItem("Home", Icons.Default.Home, selectedTab) { selectedTab = "Home" }
                BottomItem("Search", Icons.Default.Search, selectedTab) { selectedTab = "Search" }
                BottomItem("Library", Icons.Default.LibraryMusic, selectedTab) { selectedTab = "Library" }
            }
        }
    }
}

@Composable
private fun ExploreTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(SurfaceColor, RoundedCornerShape(16.dp)).padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(24.dp))
        Text(label, color = PrimaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun BottomItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: String, onClick: () -> Unit) {
    val active = selected == label
    Column(
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (active) Accent else SecondaryText, modifier = Modifier.size(22.dp))
        Text(label, color = if (active) Accent else SecondaryText, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
