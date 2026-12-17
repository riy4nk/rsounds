package com.rsounds.app

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor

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
    val context = LocalContext.current
    val sessionToken = remember {
        SessionToken(context, ComponentName(context, PlaybackService::class.java))
    }
    val controllerFuture: ListenableFuture<MediaController> = remember {
        MediaController.Builder(context, sessionToken).buildAsync()
    }
    val mainExecutor = remember {
        val handler = Handler(Looper.getMainLooper())
        Executor { command -> handler.post(command) }
    }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedName by remember { mutableStateOf("Belum ada lagu") }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(controllerFuture) {
        controllerFuture.addListener({
            try {
                controller = controllerFuture.get()
            } catch (_: Exception) {
                playbackError = "Layanan pemutar tidak dapat dihubungkan."
            }
        }, mainExecutor)
        onDispose {
            MediaController.releaseFuture(controllerFuture)
        }
    }

    DisposableEffect(controller) {
        val activeController = controller
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Tidak dapat memutar file audio ini."
                isPlaying = false
            }
        }
        activeController?.addListener(listener)
        isPlaying = activeController?.isPlaying == true
        onDispose {
            activeController?.removeListener(listener)
        }
    }

    LaunchedEffect(controller, selectedUri, selectedName) {
        val activeController = controller
        val uri = selectedUri
        if (activeController != null && uri != null) {
            activeController.setMediaItem(
                MediaItem.Builder()
                    .setUri(uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle(selectedName).build()
                    )
                    .build()
            )
            activeController.prepare()
            activeController.play()
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some document providers do not offer persistable permissions.
            }
            val name = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
            } ?: uri.lastPathSegment ?: "Audio"
            selectedName = name
            selectedUri = uri
            playbackError = null
        }
    }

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
                        Text("Pencarian akan dikembangkan", color = SecondaryText, modifier = Modifier.padding(start = 12.dp))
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
                        Text("MUSIK DI PERANGKAT", color = SecondaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Column(
                            modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(20.dp)).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                if (selectedUri == null) "Pilih musik untuk mulai" else selectedName,
                                color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (selectedUri == null) "Pilih file audio dari penyimpanan perangkat. RSOUNDS akan memutarnya langsung." else "File audio sudah dipilih. Gunakan pemutar di bawah atau panel notifikasi.",
                                color = SecondaryText, fontSize = 13.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Accent.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable { audioPicker.launch(arrayOf("audio/*")) }.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Accent)
                                Text("PILIH FILE AUDIO", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                            }
                            playbackError?.let {
                                Text(it, color = Color(0xFFFF8A8A), fontSize = 12.sp)
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Pemutaran berjalan melalui layanan media Android agar kontrol musik dapat muncul di notifikasi dan layar kunci.",
                        color = SecondaryText, fontSize = 12.sp
                    )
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
                    Text(selectedName, color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(
                        when {
                            selectedUri == null -> "Pilih musik dari perangkat"
                            isPlaying -> "Sedang diputar"
                            else -> "Siap diputar"
                        },
                        color = SecondaryText, fontSize = 11.sp
                    )
                }
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Jeda" else "Putar",
                    tint = if (selectedUri == null) SecondaryText else Accent,
                    modifier = Modifier.size(32.dp).clickable(enabled = selectedUri != null && controller != null) {
                        playbackError = null
                        if (controller?.isPlaying == true) controller?.pause() else controller?.play()
                    }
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
