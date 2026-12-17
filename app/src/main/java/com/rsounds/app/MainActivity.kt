package com.rsounds.app

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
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

private data class AudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: Uri
)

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
    var selectedTab by remember { mutableStateOf("Library") }
    var localTracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var currentTitle by remember { mutableStateOf("Belum ada lagu") }
    var currentArtist by remember { mutableStateOf("Pilih musik dari perangkat") }
    var isPlaying by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableStateOf(-1) }
    var queueCount by remember { mutableStateOf(0) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var libraryMessage by remember { mutableStateOf("Tekan Pindai musik untuk membaca koleksi audio perangkat.") }

    fun scanLocalAudio() {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.IS_MUSIC
        )
        val found = mutableListOf<AudioTrack>()
        try {
            context.contentResolver.query(
                collection,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(titleColumn)?.takeIf { it.isNotBlank() } ?: "Judul tidak diketahui"
                    val artist = cursor.getString(artistColumn)?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Artis tidak diketahui"
                    val album = cursor.getString(albumColumn)?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Album tidak diketahui"
                    val duration = cursor.getLong(durationColumn)
                    val songUri = Uri.withAppendedPath(collection, id.toString())
                    found += AudioTrack(id, title, artist, album, duration, songUri)
                }
            }
            localTracks = found
            libraryMessage = if (found.isEmpty()) {
                "Belum ada musik yang terindeks. Pastikan file audio tersimpan di perangkat."
            } else {
                "Ditemukan ${found.size} lagu di perangkat."
            }
        } catch (_: SecurityException) {
            libraryMessage = "Izin akses musik belum diberikan."
        } catch (_: Exception) {
            libraryMessage = "Koleksi musik gagal dibaca. Coba pindai lagi."
        }
    }

    val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) scanLocalAudio()
        else libraryMessage = "Izin musik ditolak. Izinkan akses audio agar lagu lokal dapat ditampilkan."
    }

    fun requestLibraryScan() {
        if (ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED) {
            scanLocalAudio()
        } else {
            permissionLauncher.launch(audioPermission)
        }
    }

    DisposableEffect(controllerFuture) {
        controllerFuture.addListener({
            try {
                controller = controllerFuture.get()
            } catch (_: Exception) {
                playbackError = "Layanan pemutar tidak dapat dihubungkan."
            }
        }, mainExecutor)
        onDispose { MediaController.releaseFuture(controllerFuture) }
    }

    DisposableEffect(controller) {
        val activeController = controller
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "Tidak ada lagu"
                currentArtist = mediaItem?.mediaMetadata?.artist?.toString() ?: ""
                currentIndex = activeController?.currentMediaItemIndex ?: -1
                queueCount = activeController?.mediaItemCount ?: 0
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                queueCount = activeController?.mediaItemCount ?: 0
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Tidak dapat memutar file audio ini."
                isPlaying = false
            }
        }
        activeController?.addListener(listener)
        isPlaying = activeController?.isPlaying == true
        queueCount = activeController?.mediaItemCount ?: 0
        onDispose { activeController?.removeListener(listener) }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some document providers do not offer persistable permissions.
            }
            val name = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
            } ?: uri.lastPathSegment ?: "Audio"
            val item = MediaItem.Builder()
                .setUri(uri)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(name).setArtist("File audio").build())
                .build()
            controller?.setMediaItem(item)
            controller?.prepare()
            controller?.play()
            playbackError = null
        }
    }

    fun playTrack(index: Int) {
        val activeController = controller ?: return
        if (index !in localTracks.indices) return
        val queue = localTracks.map { track ->
            MediaItem.Builder()
                .setMediaId(track.id.toString())
                .setUri(track.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setAlbumTitle(track.album)
                        .build()
                )
                .build()
        }
        activeController.setMediaItems(queue, index, 0L)
        activeController.prepare()
        activeController.play()
        currentTitle = localTracks[index].title
        currentArtist = localTracks[index].artist
        currentIndex = index
        queueCount = queue.size
        playbackError = null
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 18.dp),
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

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Musik di perangkat", color = PrimaryText, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(libraryMessage, color = SecondaryText, fontSize = 12.sp)
                }
                Text(
                    "PINDAI",
                    color = Accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { requestLibraryScan() }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${localTracks.size} LAGU", color = SecondaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(
                    "PILIH FILE",
                    color = SecondaryText,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { audioPicker.launch(arrayOf("audio/*")) }.padding(6.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (localTracks.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(18.dp)).padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = Accent, modifier = Modifier.size(34.dp))
                            Text("Perpustakaan masih kosong", color = PrimaryText, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                            Text("Pindai musik lokal untuk menampilkan lagu di sini.", color = SecondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                } else {
                    items(localTracks, key = { it.id }) { track ->
                        val trackIndex = localTracks.indexOf(track)
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(if (currentIndex == trackIndex) Accent.copy(alpha = 0.13f) else SurfaceColor, RoundedCornerShape(14.dp))
                                .clickable { playTrack(trackIndex) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).background(Accent.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Accent)
                            }
                            Column(modifier = Modifier.weight(1f).padding(start = 11.dp, end = 8.dp)) {
                                Text(track.title, color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist} • ${track.album}", color = SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(formatDuration(track.durationMs), color = SecondaryText, fontSize = 10.sp)
                        }
                    }
                }
            }

            if (playbackError != null) {
                Text(playbackError ?: "", color = Color(0xFFFF8A8A), fontSize = 11.sp, modifier = Modifier.padding(vertical = 5.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.size(40.dp).background(Accent.copy(alpha = 0.18f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Accent)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(currentTitle, color = PrimaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(currentArtist, color = SecondaryText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Antrean: $queueCount lagu", color = SecondaryText, fontSize = 9.sp)
                }
                Icon(
                    Icons.Default.SkipPrevious,
                    contentDescription = "Lagu sebelumnya",
                    tint = if (queueCount > 0) Accent else SecondaryText,
                    modifier = Modifier.size(24.dp).clickable(enabled = controller != null && queueCount > 0) { controller?.seekToPreviousMediaItem() }
                )
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Jeda" else "Putar",
                    tint = Accent,
                    modifier = Modifier.size(30.dp).clickable(enabled = controller != null && queueCount > 0) {
                        if (controller?.isPlaying == true) controller?.pause() else controller?.play()
                    }
                )
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = "Lagu berikutnya",
                    tint = if (queueCount > 0) Accent else SecondaryText,
                    modifier = Modifier.size(24.dp).clickable(enabled = controller != null && queueCount > 0) { controller?.seekToNextMediaItem() }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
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

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs.coerceAtLeast(0L) / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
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
