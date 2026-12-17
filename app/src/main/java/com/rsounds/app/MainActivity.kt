package com.rsounds.app

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class AudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: Uri,
    val albumId: Long,
    val folder: String
) {
    val artworkUri: Uri? get() = if (albumId > 0L) Uri.parse("content://media/external/audio/albumart/$albumId") else null
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val themePrefs = getSharedPreferences("rsounds_appearance", android.content.Context.MODE_PRIVATE)
        setContent {
            var themeMode by remember { mutableStateOf(themePrefs.getString("theme_mode", "System") ?: "System") }
            val darkTheme = when (themeMode) {
                "Light" -> false
                "Dark" -> true
                else -> isSystemInDarkTheme()
            }
            val palette = if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF10A37F), onPrimary = Color.White,
                    background = Color(0xFF212121), surface = Color(0xFF2F2F2F),
                    onBackground = Color(0xFFECECEC), onSurface = Color(0xFFECECEC),
                    onSurfaceVariant = Color(0xFFB4B4B4), surfaceVariant = Color(0xFF3A3A3A),
                    error = Color(0xFFF2A3A3)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF0D9373), onPrimary = Color.White,
                    background = Color(0xFFFFFFFF), surface = Color(0xFFF7F7F8),
                    onBackground = Color(0xFF0D0D0D), onSurface = Color(0xFF0D0D0D),
                    onSurfaceVariant = Color(0xFF6B6B6B), surfaceVariant = Color(0xFFECECEC),
                    error = Color(0xFFB42318)
                )
            }
            MaterialTheme(colorScheme = palette) {
                RSoundsHome(themeMode = themeMode, onThemeModeChange = { mode ->
                    themeMode = mode
                    themePrefs.edit().putString("theme_mode", mode).apply()
                })
            }
        }
    }
}

@Composable
private fun RSoundsHome(themeMode: String, onThemeModeChange: (String) -> Unit) {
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
    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableStateOf(Player.REPEAT_MODE_OFF) }
    var currentIndex by remember { mutableStateOf(-1) }
    var queueCount by remember { mutableStateOf(0) }
    var queueVersion by remember { mutableStateOf(0) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var sleepMinutesInput by remember { mutableStateOf("90") }
    var sleepTimerMessage by remember { mutableStateOf<String?>(null) }
    val sleepTimerRemaining by produceState(initialValue = PlaybackService.sleepTimerRemainingSeconds()) {
        while (true) {
            value = PlaybackService.sleepTimerRemainingSeconds()
            kotlinx.coroutines.delay(1000L)
        }
    }
    var showQueue by remember { mutableStateOf(false) }
    var showDiagnostics by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var diagnosticsRefresh by remember { mutableStateOf(0) }
    var currentAlbum by remember { mutableStateOf("") }
    var currentArtworkUri by remember { mutableStateOf<Uri?>(null) }
    var currentTrackUri by remember { mutableStateOf<Uri?>(null) }
    val favoritePrefs = remember { context.getSharedPreferences("rsounds_favorites", android.content.Context.MODE_PRIVATE) }
    var favoriteUris by remember { mutableStateOf(favoritePrefs.getStringSet("uris", emptySet())?.toSet() ?: emptySet()) }
    var searchQuery by remember { mutableStateOf("") }
    val displayedTracks = localTracks.filter { track ->
        (selectedTab != "Favorites" || track.uri.toString() in favoriteUris) &&
        (selectedTab != "Search" || searchQuery.isBlank() || track.title.contains(searchQuery, true) || track.artist.contains(searchQuery, true) || track.album.contains(searchQuery, true))
    }

    fun toggleFavorite(uri: Uri?) {
        if (uri == null) return
        val updated = favoriteUris.toMutableSet()
        if (!updated.add(uri.toString())) updated.remove(uri.toString())
        favoriteUris = updated
        favoritePrefs.edit().putStringSet("uris", updated).apply()
    }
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
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DATA,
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
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val dataColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(titleColumn)?.takeIf { it.isNotBlank() } ?: "Judul tidak diketahui"
                    val artist = cursor.getString(artistColumn)?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Artis tidak diketahui"
                    val album = cursor.getString(albumColumn)?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Album tidak diketahui"
                    val duration = cursor.getLong(durationColumn)
                    val albumId = cursor.getLong(albumIdColumn)
                    val songUri = Uri.withAppendedPath(collection, id.toString())
                    val filePath = if (dataColumn >= 0) cursor.getString(dataColumn).orEmpty() else ""
                    val folder = filePath.substringBeforeLast("/", "Musik lainnya").substringAfterLast("/").ifBlank { "Musik lainnya" }
                    found += AudioTrack(id, title, artist, album, duration, songUri, albumId, folder)
                }
            }
            localTracks = found
            libraryMessage = if (found.isEmpty()) {
                "Belum ada musik yang terindeks. Pastikan file audio tersimpan di perangkat."
            } else {
                "Ditemukan ${found.size} lagu di perangkat."
            }
        } catch (e: SecurityException) {
            DiagnosticsLog.record(context, "SCAN_PERMISSION", "Izin akses musik ditolak", e)
            libraryMessage = "Izin akses musik belum diberikan."
        } catch (e: Exception) {
            DiagnosticsLog.record(context, "LIBRARY_SCAN", "Pemindaian koleksi musik gagal", e)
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
            } catch (e: Exception) {
                playbackError = "Layanan pemutar tidak dapat dihubungkan."
                DiagnosticsLog.record(context, "PLAYER_CONNECTION", "Gagal menghubungkan layanan pemutar", e)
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

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                shuffleEnabled = shuffleModeEnabled
            }

            override fun onRepeatModeChanged(repeatModeValue: Int) {
                repeatMode = repeatModeValue
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "Tidak ada lagu"
                currentArtist = mediaItem?.mediaMetadata?.artist?.toString() ?: ""
                currentAlbum = mediaItem?.mediaMetadata?.albumTitle?.toString() ?: ""
                currentArtworkUri = mediaItem?.mediaMetadata?.artworkUri
                currentTrackUri = mediaItem?.localConfiguration?.uri
                queueVersion++
                currentIndex = activeController?.currentMediaItemIndex ?: -1
                queueCount = activeController?.mediaItemCount ?: 0
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                queueCount = activeController?.mediaItemCount ?: 0
                queueVersion++
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                queueCount = activeController?.mediaItemCount ?: 0
                queueVersion++
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Tidak dapat memutar file audio ini."
                DiagnosticsLog.record(context, "PLAYBACK_ERROR", "Media3 gagal memutar lagu", error)
                isPlaying = false
            }
        }
        activeController?.addListener(listener)
        isPlaying = activeController?.isPlaying == true
        shuffleEnabled = activeController?.shuffleModeEnabled == true
        repeatMode = activeController?.repeatMode ?: Player.REPEAT_MODE_OFF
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
                        .setArtworkUri(track.artworkUri)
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
        queueVersion++
        currentAlbum = localTracks[index].album
        currentArtworkUri = localTracks[index].artworkUri
        currentTrackUri = localTracks[index].uri
        playbackError = null
    }

    val activeQueue = remember(controller, queueVersion) {
        (0 until (controller?.mediaItemCount ?: 0)).map { index -> controller?.getMediaItemAt(index) }
    }


    if (showSettings) {
        Dialog(onDismissRequest = { showSettings = false }) {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Tampilan", color = MaterialTheme.colorScheme.onSurface, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Pilih tema aplikasi", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    listOf("System", "Light", "Dark").forEach { mode ->
                        val selected = themeMode == mode
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable { onThemeModeChange(mode) }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(when (mode) { "System" -> "Ikuti perangkat"; "Light" -> "Terang"; else -> "Gelap" },
                                    color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(when (mode) { "System" -> "Menyesuaikan pengaturan Android"; "Light" -> "Latar putih dan teks gelap"; else -> "Latar gelap dan teks terang" },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            if (selected) Text("✓", color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Palet netral terinspirasi tampilan ChatGPT, dengan aksen hijau RSOUNDS.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Text("SELESAI", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.End).clickable { showSettings = false }.padding(8.dp))
                }
            }
        }
    }

    if (showDiagnostics) {
        val events = remember(diagnosticsRefresh) { DiagnosticsLog.read(context) }
        Dialog(onDismissRequest = { showDiagnostics = false }) {
            Surface(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("RSOUNDS Diagnostics", color = MaterialTheme.colorScheme.onBackground, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("Pemeriksaan lokal • " + events.size + " catatan", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Text("TUTUP", color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { showDiagnostics = false }.padding(6.dp))
                    }
                    Text("Status aplikasi", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                    Text("Layanan pemutar: " + (if (controller != null) "Terhubung" else "Belum terhubung"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("Izin musik: " + (if (ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED) "Diizinkan" else "Belum diizinkan"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("Koleksi lokal: " + localTracks.size + " lagu", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("Status pemutaran: " + (playbackError ?: "Tidak ada error aktif"), color = if (playbackError == null) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFFF8A8A), fontSize = 12.sp)
                    Text("Riwayat masalah", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                    if (events.isEmpty()) {
                        Text("Belum ada masalah tercatat.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(events) { event ->
                                Text(event, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp)).padding(10.dp))
                            }
                        }
                    }
                    Text("BAGIKAN LAPORAN", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                        val report = DiagnosticsLog.createReport(context)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "RSOUNDS Bug Report")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan laporan RSOUNDS"))
                    }.padding(top = 12.dp))
                    Text("HAPUS RIWAYAT", color = Color(0xFFFF8A8A), fontSize = 11.sp, modifier = Modifier.clickable { DiagnosticsLog.clear(context); diagnosticsRefresh++ }.padding(top = 12.dp))
                }
            }
        }
    }

    if (showNowPlaying) {
        Dialog(onDismissRequest = { showNowPlaying = false }) {
            Surface(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("SEDANG DIPUTAR", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text("TUTUP", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, modifier = Modifier.clickable { showNowPlaying = false }.padding(6.dp))
                    }
                    TrackArtwork(currentArtworkUri, Modifier.fillMaxWidth().weight(1f).padding(vertical = 18.dp), 112)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(currentTitle, color = MaterialTheme.colorScheme.onBackground, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(currentArtist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(top = 5.dp))
                        if (currentAlbum.isNotBlank()) Text(currentAlbum, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp)) {
                            Icon(if ((currentTrackUri?.toString()?.let { it in favoriteUris } == true)) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Favorit", tint = if ((currentTrackUri?.toString()?.let { it in favoriteUris } == true)) Color(0xFFFF7A9E) else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(25.dp).clickable(enabled = currentTrackUri != null) { toggleFavorite(currentTrackUri) })
                            Text(if ((currentTrackUri?.toString()?.let { it in favoriteUris } == true)) "Tersimpan di Favorit" else "Tambahkan ke Favorit", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (shuffleEnabled) "SHUFFLE AKTIF" else "SHUFFLE", color = if (shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(enabled = controller != null) {
                                val next = !(controller?.shuffleModeEnabled ?: false)
                                controller?.shuffleModeEnabled = next
                                shuffleEnabled = next
                            }.padding(10.dp))
                        Text(when (repeatMode) {
                            Player.REPEAT_MODE_ONE -> "ULANGI: SATU"
                            Player.REPEAT_MODE_ALL -> "ULANGI: SEMUA"
                            else -> "ULANGI: MATI"
                        }, color = if (repeatMode == Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(enabled = controller != null) {
                                val next = when (controller?.repeatMode ?: Player.REPEAT_MODE_OFF) {
                                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
                                    Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
                                    else -> Player.REPEAT_MODE_OFF
                                }
                                controller?.repeatMode = next
                                repeatMode = next
                            }.padding(10.dp))
                    }
                    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp)).padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("SLEEP TIMER", color = MaterialTheme.colorScheme.onBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(if (sleepTimerRemaining > 0L) "SISA " + (sleepTimerRemaining / 60L) + ":" + (sleepTimerRemaining % 60L).toString().padStart(2, '0') else "NONAKTIF",
                                color = if (sleepTimerRemaining > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(15, 30, 45, 60).forEach { minutes ->
                                Text(minutes.toString() + " mnt", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), RoundedCornerShape(9.dp))
                                        .clickable { sleepTimerMessage = if (PlaybackService.startSleepTimer(minutes)) "Musik akan berhenti dalam " + minutes + " menit." else "Layanan pemutar belum siap." }
                                        .padding(vertical = 9.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.OutlinedTextField(
                                value = sleepMinutesInput,
                                onValueChange = { value -> sleepMinutesInput = value.filter { it.isDigit() }.take(3) },
                                modifier = Modifier.weight(1f), singleLine = true,
                                label = { Text("Menit khusus") }
                            )
                            Text("MULAI", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    val minutes = sleepMinutesInput.toIntOrNull()
                                    sleepTimerMessage = when {
                                        minutes == null || minutes !in 1..720 -> "Masukkan 1–720 menit."
                                        PlaybackService.startSleepTimer(minutes) -> "Timer aktif selama " + minutes + " menit."
                                        else -> "Layanan pemutar belum siap."
                                    }
                                }.padding(10.dp))
                            if (sleepTimerRemaining > 0L) {
                                Text("BATAL", color = Color(0xFFFF8A8A), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        PlaybackService.cancelSleepTimer()
                                        sleepTimerMessage = "Sleep Timer dibatalkan."
                                    }.padding(8.dp))
                            }
                        }
                        sleepTimerMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp)) }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Lagu sebelumnya", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp).clickable(enabled = queueCount > 0) { controller?.seekToPreviousMediaItem() })
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = if (isPlaying) "Jeda" else "Putar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(58.dp).clickable(enabled = queueCount > 0) { if (controller?.isPlaying == true) controller?.pause() else controller?.play() })
                        Icon(Icons.Default.SkipNext, contentDescription = "Lagu berikutnya", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp).clickable(enabled = queueCount > 0) { controller?.seekToNextMediaItem() })
                    }
                    Text("ANTREAN • $queueCount LAGU", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), RoundedCornerShape(14.dp)).clickable { showQueue = true }.padding(15.dp))
                }
            }
        }
    }

    if (showQueue) {
        Dialog(onDismissRequest = { showQueue = false }) {
            Surface(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Antrean putar", color = MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("$queueCount lagu", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Text("SELESAI", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, modifier = Modifier.clickable { showQueue = false }.padding(6.dp))
                    }
                    LazyColumn(modifier = Modifier.weight(1f).padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(activeQueue.size) { index ->
                            val item = activeQueue[index]
                            val title = item?.mediaMetadata?.title?.toString() ?: "Lagu ${index + 1}"
                            val artist = item?.mediaMetadata?.artist?.toString() ?: "Artis tidak diketahui"
                            val isCurrent = controller?.currentMediaItemIndex == index
                            Row(modifier = Modifier.fillMaxWidth().background(if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp)).clickable { controller?.seekTo(index, 0L); controller?.play() }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(artist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("↑", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(enabled = index > 0) { controller?.moveMediaItem(index, index - 1); queueVersion++ }.padding(horizontal = 8.dp, vertical = 6.dp))
                                Text("↓", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(enabled = index < activeQueue.lastIndex) { controller?.moveMediaItem(index, index + 1); queueVersion++ }.padding(horizontal = 8.dp, vertical = 6.dp))
                                Text("×", color = Color(0xFFFF8A8A), fontSize = 18.sp, modifier = Modifier.clickable { controller?.removeMediaItem(index); queueVersion++; queueCount = controller?.mediaItemCount ?: 0 }.padding(horizontal = 7.dp, vertical = 4.dp))
                            }
                        }
                    }
                    Text("Atur urutan dengan ↑ ↓ atau hapus lagu dengan ×.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(42.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("RSOUNDS", color = MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("MUSIC PLAYER", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = "Pengaturan tampilan",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp).clickable { showSettings = true }.padding(2.dp))
                    Text("DIAGNOSTIK", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { showDiagnostics = true; diagnosticsRefresh++ }.padding(8.dp))
                }
            }

            if (selectedTab == "Search") {
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    singleLine = true,
                    label = { Text("Cari judul, artis, atau album") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Musik di perangkat", color = MaterialTheme.colorScheme.onBackground, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(libraryMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Text(
                    "PINDAI",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .clickable { requestLibraryScan() }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (selectedTab == "Favorites") "${displayedTracks.size} FAVORIT" else if (selectedTab == "Search") "${displayedTracks.size} HASIL" else "${localTracks.size} LAGU", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(
                    "PILIH FILE",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { audioPicker.launch(arrayOf("audio/*")) }.padding(6.dp)
                )
            }

            if (selectedTab == "Library") {
                LibraryBrowser(localTracks, modifier = Modifier.weight(1f)) { track ->
                    val trackIndex = localTracks.indexOfFirst { it.id == track.id }
                    if (trackIndex >= 0) playTrack(trackIndex)
                }
            } else if (selectedTab == "Playlists") {
                PlaylistLibrary(localTracks, modifier = Modifier.weight(1f)) { tracks ->
                    val items = tracks.map { track ->
                        MediaItem.Builder().setMediaId(track.id.toString()).setUri(track.uri)
                            .setMediaMetadata(MediaMetadata.Builder().setTitle(track.title).setArtist(track.artist).setAlbumTitle(track.album).setArtworkUri(track.artworkUri).build())
                            .build()
                    }
                    if (items.isNotEmpty()) {
                        controller?.setMediaItems(items)
                        controller?.prepare()
                        controller?.play()
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (displayedTracks.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)).padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                                Text(if (selectedTab == "Favorites") "Belum ada lagu favorit" else "Perpustakaan masih kosong", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                                Text(if (selectedTab == "Favorites") "Ketuk ikon hati pada lagu untuk menyimpannya di sini." else "Pindai musik lokal untuk menampilkan lagu di sini.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    } else {
                        items(displayedTracks, key = { it.id }) { track ->
                            val trackIndex = localTracks.indexOf(track)
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(if (currentIndex == trackIndex) MaterialTheme.colorScheme.primary.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                                    .clickable { playTrack(trackIndex) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TrackArtwork(track.artworkUri, Modifier.size(40.dp), 20)
                                Column(modifier = Modifier.weight(1f).padding(start = 11.dp, end = 8.dp)) {
                                    Text(track.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${track.artist} • ${track.album}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(formatDuration(track.durationMs), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                Icon(if (track.uri.toString() in favoriteUris) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Favorit", tint = if (track.uri.toString() in favoriteUris) Color(0xFFFF7A9E) else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 10.dp).size(21.dp).clickable { toggleFavorite(track.uri) })
                            }
                        }
                    }
                }
            }

            if (playbackError != null) {
                Text(playbackError ?: "", color = Color(0xFFFF8A8A), fontSize = 11.sp, modifier = Modifier.padding(vertical = 5.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TrackArtwork(currentArtworkUri, Modifier.size(40.dp), 20)
                Column(modifier = Modifier.weight(1f).clickable { showNowPlaying = true }) {
                    Text(currentTitle, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(currentArtist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Buka pemutar • Antrean: $queueCount", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                }
                Text("QUEUE", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showQueue = true }.padding(4.dp))
                Icon(
                    Icons.Default.SkipPrevious,
                    contentDescription = "Lagu sebelumnya",
                    tint = if (queueCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp).clickable(enabled = controller != null && queueCount > 0) { controller?.seekToPreviousMediaItem() }
                )
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Jeda" else "Putar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp).clickable(enabled = controller != null && queueCount > 0) {
                        if (controller?.isPlaying == true) controller?.pause() else controller?.play()
                    }
                )
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = "Lagu berikutnya",
                    tint = if (queueCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
                BottomItem("Playlists", Icons.Default.LibraryMusic, selectedTab) { selectedTab = "Playlists" }
                BottomItem("Favorites", Icons.Default.FavoriteBorder, selectedTab) { selectedTab = "Favorites" }
            }
        }
    }
}

@Composable
private fun TrackArtwork(uri: Uri?, modifier: Modifier = Modifier, fallbackIconSize: Int = 28) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            if (uri == null) null else try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                null
            }
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Sampul album",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(fallbackIconSize.dp))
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
        Icon(icon, contentDescription = label, tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Text(label, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
    }
}


@Composable
private fun PlaylistLibrary(tracks: List<AudioTrack>, modifier: Modifier = Modifier, onPlay: (List<AudioTrack>) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("rsounds_playlists", android.content.Context.MODE_PRIVATE) }
    fun loadPlaylists(): Map<String, List<String>> {
        return try {
            val root = org.json.JSONObject(prefs.getString("data", "{}") ?: "{}")
            val result = linkedMapOf<String, List<String>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                val values = root.optJSONArray(name) ?: org.json.JSONArray()
                result[name] = (0 until values.length()).map { values.getString(it) }
            }
            result
        } catch (_: Exception) { emptyMap() }
    }
    var playlists by remember { mutableStateOf(loadPlaylists()) }
    var showCreate by remember { mutableStateOf(false) }
    var playlistNameInput by remember { mutableStateOf("") }
    var openedPlaylist by remember { mutableStateOf<String?>(null) }
    var addingTracks by remember { mutableStateOf(false) }

    fun save(updated: Map<String, List<String>>) {
        val root = org.json.JSONObject()
        updated.forEach { (name, uris) ->
            val array = org.json.JSONArray()
            uris.forEach { array.put(it) }
            root.put(name, array)
        }
        prefs.edit().putString("data", root.toString()).apply()
        playlists = updated
    }

    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${playlists.size} PLAYLIST", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("+ BUAT PLAYLIST", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { playlistNameInput = ""; showCreate = true }.padding(8.dp))
        }
        if (playlists.isEmpty()) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                Text("Belum ada playlist", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Text("Buat playlist untuk mengelompokkan lagu lokal.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(playlists.keys.toList(), key = { it }) { name ->
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)).clickable { openedPlaylist = name; addingTracks = false }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(name, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("${playlists[name].orEmpty().size} lagu tersimpan", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Text("BUKA", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    if (showCreate) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showCreate = false }) {
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Buat playlist", color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.material3.OutlinedTextField(value = playlistNameInput, onValueChange = { playlistNameInput = it }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), label = { Text("Nama playlist") })
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End) {
                        Text("BATAL", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { showCreate = false }.padding(10.dp))
                        Text("SIMPAN", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                            val name = playlistNameInput.trim()
                            if (name.isNotEmpty() && !playlists.containsKey(name)) {
                                save(playlists + (name to emptyList()))
                                showCreate = false
                            }
                        }.padding(10.dp))
                    }
                }
            }
        }
    }

    if (openedPlaylist != null) {
        val name = openedPlaylist!!
        val savedUris = playlists[name].orEmpty()
        val savedTracks = savedUris.mapNotNull { uri -> tracks.firstOrNull { it.uri.toString() == uri } }
        androidx.compose.ui.window.Dialog(onDismissRequest = { openedPlaylist = null; addingTracks = false }) {
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f)) {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(name, color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("${savedTracks.size} lagu tersedia di perangkat", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Text("TUTUP", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, modifier = Modifier.clickable { openedPlaylist = null; addingTracks = false }.padding(6.dp))
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("PUTAR", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onPlay(savedTracks) }.padding(8.dp))
                        Text("TAMBAH LAGU", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { addingTracks = !addingTracks }.padding(8.dp))
                        Text("HAPUS PLAYLIST", color = Color(0xFFFF8A8A), fontSize = 9.sp, modifier = Modifier.clickable { save(playlists - name); openedPlaylist = null }.padding(8.dp))
                    }
                    if (addingTracks) {
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(tracks, key = { it.id }) { track ->
                                val exists = track.uri.toString() in savedUris
                                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, RoundedCornerShape(9.dp)).padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(track.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, maxLines = 1)
                                        Text(track.artist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1)
                                    }
                                    Text(if (exists) "ADA" else "+ TAMBAH", color = if (exists) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary, fontSize = 10.sp,
                                        modifier = Modifier.clickable(enabled = !exists) { save(playlists + (name to (savedUris + track.uri.toString()))) }.padding(7.dp))
                                }
                            }
                        }
                    } else {
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(savedTracks, key = { it.id }) { track ->
                                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, RoundedCornerShape(9.dp)).padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(track.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, maxLines = 1)
                                        Text(track.artist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1)
                                    }
                                    Text("HAPUS", color = Color(0xFFFF8A8A), fontSize = 10.sp, modifier = Modifier.clickable {
                                        save(playlists + (name to savedUris.filterNot { it == track.uri.toString() }))
                                    }.padding(7.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun LibraryBrowser(tracks: List<AudioTrack>, modifier: Modifier = Modifier, onPlay: (AudioTrack) -> Unit) {
    var category by remember { mutableStateOf("Semua") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }
    val groups = when (category) {
        "Artis" -> tracks.groupBy { it.artist }.toSortedMap(String.CASE_INSENSITIVE_ORDER)
        "Album" -> tracks.groupBy { it.album }.toSortedMap(String.CASE_INSENSITIVE_ORDER)
        "Folder" -> tracks.groupBy { it.folder }.toSortedMap(String.CASE_INSENSITIVE_ORDER)
        else -> emptyMap()
    }
    val visibleTracks = if (category == "Semua") tracks else selectedGroup?.let { groups[it].orEmpty() }.orEmpty()
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Semua", "Artis", "Album", "Folder").forEach { item ->
                val active = category == item
                Text(item, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                    modifier = Modifier.background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                        .clickable { category = item; selectedGroup = null }
                        .padding(horizontal = 13.dp, vertical = 9.dp))
            }
        }
        if (category != "Semua" && selectedGroup == null) {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                if (groups.isEmpty()) item { Text("Belum ada data \${category.lowercase()}.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
                items(groups.keys.toList(), key = { it }) { group ->
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(13.dp))
                        .clickable { selectedGroup = group }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (category == "Folder") {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        } else {
                            val representativeArtwork = groups[group].orEmpty().firstOrNull()?.artworkUri
                            TrackArtwork(representativeArtwork, Modifier.size(48.dp), 22)
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text(group, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("\${groups[group].orEmpty().size} lagu", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Text("BUKA", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                    }
                }
            }
        } else {
            if (category != "Semua") {
                Row(Modifier.fillMaxWidth().clickable { selectedGroup = null }.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("‹  \$selectedGroup", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                if (visibleTracks.isEmpty()) item { Text("Perpustakaan masih kosong. Pindai musik lokal terlebih dahulu.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
                items(visibleTracks, key = { it.id }) { track ->
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(13.dp))
                        .clickable { onPlay(track) }.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                        TrackArtwork(track.artworkUri, Modifier.size(40.dp), 20)
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text(track.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("\${track.artist} • \${track.album}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(formatDuration(track.durationMs), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
