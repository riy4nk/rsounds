# RSOUNDS Architecture & Feature Audit

Dokumen ini menjadi pedoman utama perencanaan RSOUNDS. Isinya mencatat hasil audit fitur Blazify sebagai referensi, rancangan tujuh repository jangka panjang, tahapan pengembangan, dan kebijakan versi Android.

**Project:** RSOUNDS  
**Repository utama:** https://github.com/riy4nk/rsounds  
**Platform awal:** Android  
**Bahasa utama:** Kotlin  
**Status:** Perencanaan — belum menjadi daftar fitur yang sudah diimplementasikan  
**Versi awal yang direncanakan:** 0.0.0  
**Version code awal yang direncanakan:** 1

---

## 1. Tujuan RSOUNDS

RSOUNDS ditujukan menjadi pemutar musik Android yang ringan, modular, dan multifungsi. Aplikasi dirancang untuk mengelola musik lokal serta mengintegrasikan sumber musik online yang didukung.

Prinsip pengembangan:

1. Satu aplikasi utama dengan pengalaman pemakaian yang terpadu.
2. Fitur dipisahkan menjadi modul internal terlebih dahulu.
3. Repository tambahan hanya dibuat ketika ada alasan teknis yang nyata.
4. Ukuran APK, konsumsi RAM, baterai, dan data jaringan harus diperhatikan.
5. Fitur online harus menggunakan sumber dan metode yang diizinkan.
6. Tidak semua fitur Blazify wajib ditiru; RSOUNDS harus memiliki identitas dan prioritas sendiri.
7. Fitur yang belum dibuat tidak boleh ditulis seolah-olah sudah tersedia.

## 2. Sumber audit Blazify

Audit referensi dilakukan terhadap:

- Aplikasi Android: https://github.com/rajendra7169/blazify
- README dan daftar fitur: https://github.com/rajendra7169/blazify/blob/main/README.md
- Roadmap: https://github.com/rajendra7169/blazify/blob/main/ROADMAP.md
- Mesin ekstraksi: https://github.com/rajendra7169/BlazifyExtractor
- Dokumentasi extractor: https://github.com/rajendra7169/BlazifyExtractor/blob/main/README.md

Blazify adalah klien YouTube Music dan pemutar musik lokal lintas sumber. RSOUNDS tidak harus menjadi klien YouTube Music. Daftar di bawah adalah inventaris kemampuan Blazify untuk bahan evaluasi, bukan keputusan bahwa semua sumber atau fitur akan disalin ke RSOUNDS.

**Cara membaca status audit:**
- **Terdokumentasi:** tercantum dalam README/dokumentasi proyek Blazify.
- **Terlihat di struktur kode:** terdapat implementasi atau komponen dengan nama dan tanggung jawab yang relevan dalam source tree.
- Audit ini bukan pengujian langsung seluruh fungsi di perangkat. Perilaku, kualitas, dan ketersediaan layanan eksternal tetap perlu diuji sebelum RSOUNDS mengadopsinya.

## 3. Inventaris fitur Blazify

### 3.1 Pemutaran dan mesin audio

- Streaming musik online.
- Pemutaran musik lokal dari penyimpanan perangkat.
- Pemutaran tanpa jeda antar-track (gapless playback).
- Pemilihan kualitas audio.
- Antrean pemutaran (queue).
- Mengurutkan ulang antrean dengan drag.
- Menghapus lagu dari antrean dengan swipe.
- Play next, add to queue, shuffle, repeat one, dan repeat all.
- Radio dan autoplay lagu terkait setelah antrean selesai.
- Rekomendasi lagu berdasarkan konteks pemutaran.
- Menyembunyikan lagu agar tidak muncul pada antrean, radio, rekomendasi, dan Android Auto.
- Double-tap untuk seek dengan jarak yang dapat diatur.
- Crossfade (tercatat dalam catatan perubahan/penanganan bug).
- Kontrol pemutaran saat layar mati melalui layanan pemutaran latar belakang.
- Kontrol media pada notifikasi dan lock screen.
- Pemulihan pemutaran saat koneksi atau perangkat audio terganggu.

**Jejak kode yang terlihat:** `app/src/main/kotlin/com/blazify/music/playback/`, `playback/queues/`, `ui/player/`, dan `models/PersistPlayerState.kt`.

### 3.2 Musik lokal dan pengelolaan koleksi

- Memindai musik di perangkat.
- Menampilkan musik berdasarkan lagu, album, artis, dan folder.
- Menelusuri folder lokal.
- Mengedit atau memperbaiki tag musik lokal.
- Menyimpan perubahan tag lokal secara terpisah bila diperlukan.
- Mencari lagu lokal.
- Pencarian offline untuk lagu lokal, unduhan, dan cache.
- Menyatukan musik lokal dan online dalam pengalaman antrean/pemutar.
- Menyembunyikan lagu atau artis.
- Riwayat pemutaran.
- Daftar lagu yang disukai.
- Koleksi dan playlist lokal.
- Playlist otomatis dan daftar berdasarkan cache.

**Jejak kode:** `utils/LocalMusic.kt`, `db/entities/LocalItem.kt`, `db/entities/LocalTagOverride.kt`, `ui/screens/library/LocalFoldersScreen.kt`, dan `ui/screens/search/LocalSearchScreen.kt`.

### 3.3 Download, cache, dan offline

- Mengunduh lagu untuk didengarkan offline.
- Mengunduh album atau playlist.
- Mengelola unduhan dari halaman album/playlist.
- Layanan unduhan latar belakang.
- Informasi status dan progres unduhan.
- Menghapus atau membatalkan unduhan.
- Menyimpan cover/artwork untuk tampilan offline.
- Menggunakan cache untuk mempercepat pemutaran.
- Menyiapkan lagu berikutnya agar pemutaran dapat berlanjut ketika koneksi hilang.
- Mengatur agar unduhan hanya berjalan melalui Wi-Fi.
- Kontrol penggunaan data seluler.
- Mencari lagu unduhan ketika offline.
- Menangani unduhan gagal dan mencoba ulang secara terbatas.
- Mengatur penyimpanan dan daftar konten offline.

**Jejak kode:** `playback/DownloadAll.kt`, `playback/DownloadUtil.kt`, `playback/ExoDownloadService.kt`, `ui/screens/settings/StorageSettings.kt`, dan `ui/screens/playlist/CachePlaylistScreen.kt`.

**Catatan RSOUNDS:** cache sementara tidak sama dengan unduhan permanen. Unduhan hanya boleh tersedia dari sumber yang mengizinkan penyimpanan offline. Jangan mengakali DRM atau pembatasan layanan.

### 3.4 Pencarian, penemuan musik, dan katalog

- Pencarian lagu, album, artis, playlist, dan konten terkait.
- Saran pencarian.
- Riwayat pencarian.
- Rekomendasi dan bagian For You.
- Quick Picks.
- Radio berbasis lagu/artis/album.
- Charts.
- New releases.
- Trending yang mengikuti negara/lokasi pengguna.
- Halaman artis dan album.
- Konten terkait dan antrean berikutnya.
- Pencarian lokal ketika tidak ada koneksi internet.

### 3.5 Podcast

- Penjelajahan dan pemutaran podcast online.
- Menyimpan kecepatan pemutaran untuk setiap acara.
- Mengelola daftar podcast.
- Memperbarui konten podcast.

**Jejak kode:** `db/entities/PodcastEntity.kt`, `ui/screens/library/LibraryPodcastsScreen.kt`, `ui/screens/podcast/OnlinePodcastScreen.kt`, dan `utils/PodcastRefreshTrigger.kt`.

### 3.6 Equalizer dan efek suara

- Equalizer 10-band.
- Kurva respons frekuensi secara visual.
- 13 preset: Rock, Pop, Jazz, Classical, Hip-hop, Electronic, Acoustic, Vocal, Bass Boost, Treble Boost, Loudness, Podcast, dan Flat.
- Pengaturan preamp.
- Bass boost.
- Surround.
- Reverb.
- Mode suara 3D: Surround dan 8D.
- AutoEQ melalui profil headphone.
- Wizard untuk mencari profil headphone.
- Pengalihan output ke speaker, kabel, USB, atau Bluetooth.

**Jejak kode:** `eq/EqualizerService.kt`, `eq/audio/CustomEqualizerAudioProcessor.kt`, `eq/data/GitHubAutoEqSearch.kt`, dan `ui/screens/equalizer/`.

### 3.7 Kontrol dan fitur audio tambahan

- Normalisasi volume.
- Pengaturan tempo.
- Pengaturan pitch.
- Skip silence.
- Sleep timer dengan hitung mundur.
- Mode sleep timer setelah lagu selesai.
- Kontrol playback dari Quick Settings.
- Pengaturan kecepatan podcast.
- Pengenalan lagu dari suara sekitar.

### 3.8 Song recognition

- Mengenali lagu yang sedang diputar di sekitar pengguna.
- Tampilan proses mendengarkan dan pencarian.
- Riwayat hasil pengenalan.
- Memutar lagu yang berhasil dikenali di aplikasi.

**Jejak kode:** `recognition/MusicRecognitionService.kt`, `recognition/RecognitionForegroundService.kt`, `recognition/ShazamSignatureGenerator.kt`, dan modul `shazamkit/`.

### 3.9 Lirik

- Lirik tersinkronisasi.
- Penyorotan kata demi kata.
- Menggunakan beberapa penyedia lirik.
- Mengatur urutan prioritas penyedia.
- Terjemahan lirik.
- Romanisasi.
- Pengaturan ukuran, jarak, perataan, glow, dan animasi.
- Menyelaraskan ulang waktu lirik.
- Menampilkan lirik pada layar pemutar.
- Membuat video lirik.
- Menggunakan foto sendiri sebagai latar video.
- Mengatur gaya, posisi, dan ukuran teks video.

**Jejak kode:** `lyrics/`, `ui/component/Lyrics.kt`, `ui/screens/settings/LyricsSettings.kt`, dan `ui/lyricvideo/`. Integrasi pendukung yang terlihat mencakup Better Lyrics, LRCLIB, KuGou, Paxsenix, dan sumber YouTube.

### 3.10 Tampilan dan personalisasi

- Hub Look & Feel dengan live preview.
- Preview untuk Theme, Player, Mini-player, Lyrics, dan Home.
- Warna dinamis berdasarkan artwork.
- Pemilihan warna sendiri.
- Pemilih hue dan saturation/value.
- Input kode warna hex.
- Mode gelap.
- Pure black untuk layar OLED.
- Beberapa desain player: Classic, Ring, Full Art, Record, Cassette, Radio, dan Video Art.
- Beberapa gaya seek bar: Capsule, Wavy, Slim.
- Beberapa gaya navigasi.
- Header Home yang dapat dikonfigurasi.
- Pilihan tombol mini-player.
- Artwork dan animasi player yang berbeda.

**Jejak kode:** `ui/screens/settings/LookAndFeelScreen.kt`, `ThemeScreen.kt`, `PlayerDesignScreen.kt`, `ui/player/`, dan `ui/theme/`.

### 3.11 Playlist dan berbagi

- Membuat dan mengelola playlist.
- Menambahkan lagu ke playlist.
- Mengimpor playlist dari tautan layanan lain.
- Sumber impor yang didokumentasikan: Spotify, Apple Music, YouTube Music, JioSaavn, Deezer, dan Gaana.
- Mengimpor playlist dari file.
- Mengimpor playlist CSV.
- Mengekspor playlist.
- Membagikan playlist melalui tautan.
- QR code untuk playlist bersama.
- Mencocokkan lagu impor berdasarkan judul dan artis.

**Jejak kode:** `utils/PlaylistSources.kt`, `utils/PlaylistLink.kt`, `utils/SharedPlaylistImport.kt`, `utils/SpotifyPlaylist.kt`, dan `utils/PlaylistExporter.kt`.

### 3.12 Social / Listen Together

- Membuat room untuk mendengarkan bersama.
- Bergabung ke room.
- Sinkronisasi status dan posisi pemutaran.
- Mengundang teman melalui kode atau tautan.
- Protokol pesan dan sinkronisasi waktu.
- Backend real-time untuk komunikasi room.

**Jejak kode:** `listentogether/`, `ui/screens/ListenTogetherScreen.kt`, serta integrasi backend metroserver. Fitur ini memerlukan layanan jaringan; bukan fungsi offline.

### 3.13 Statistik dan rangkuman tahunan

- Riwayat dan statistik mendengarkan.
- Lagu teratas.
- Artis teratas.
- Album dan jumlah pemutaran.
- Rangkuman tahunan ala Wrapped.
- Mix dari lagu-lagu teratas.
- Animasi halaman yang mengikuti irama.
- Membuat video singkat rangkuman tahun untuk dibagikan.

**Jejak kode:** `ui/screens/wrapped/`, `db/entities/RecognitionHistory.kt`, dan modul Wrapped.

### 3.14 Integrasi perangkat dan layanan

- Android Auto.
- Home-screen playback widgets.
- Widget playlist.
- Widget song recognition.
- Google Cast pada varian build yang mendukung Google services.
- Last.fm scrobbling.
- ListenBrainz dan Discord tercantum pada area pengaturan integrasi.
- Output audio Bluetooth, USB, kabel, dan speaker.
- Quick Settings tile untuk playback dan pengenalan lagu.

### 3.15 Akun, data, privasi, dan pemeliharaan

- Penggunaan tanpa akun untuk fungsi dasar yang didukung.
- Login Google bersifat opsional pada Blazify.
- Menyimpan lebih dari satu akun dan berpindah akun.
- Sinkronisasi library/playlist dengan akun yang didukung.
- Backup dan restore koleksi, playlist, riwayat, dan data terkait.
- Pengaturan privasi dan konten.
- Laporan masalah dari dalam aplikasi.
- Informasi diagnostik yang relevan untuk membantu perbaikan.
- In-app updater.
- Pemberitahuan versi baru.
- Beta update.
- Changelog dan What's New.
- Pengaturan penggunaan penyimpanan.

**Jejak kode:** `ui/screens/settings/BackupAndRestore.kt`, `BackupRestoreViewModel.kt`, `utils/BugReport.kt`, `utils/Updater.kt`, `utils/UpdateInstaller.kt`, dan halaman Settings.

### 3.16 Bahasa, aksesibilitas, dan distribusi

- Mengikuti bahasa perangkat.
- Terjemahan melalui Weblate.
- Dukungan beberapa bahasa.
- Dukungan aksesibilitas seperti label TalkBack pada kontrol penting.
- Distribusi melalui GitHub Releases dan F-Droid; README juga mencantumkan kanal distribusi lain.
- Varian build dengan/ tanpa Google services.
- Android 8.0 (API 26) atau lebih baru menurut README yang diaudit.

### 3.17 Platform lain dan proyek pendukung

Blazify memiliki proyek terpisah untuk:
- Android.
- Windows/Linux desktop.
- iOS.

README juga mencantumkan library atau integrasi pendukung seperti:
- BlazifyExtractor untuk ekstraksi stream dan metadata.
- metroserver untuk Listen Together.
- Better Lyrics, LRCLIB, KuGou, dan penyedia lirik lain.
- MusicRecognizer/ShazamKit untuk pengenalan musik.
- Last.fm untuk scrobbling.

---

## 4. Evaluasi fitur untuk RSOUNDS

Inventaris Blazify tidak berarti semua fitur harus masuk RSOUNDS. Prioritas RSOUNDS ditentukan berdasarkan manfaat, ukuran APK, kerumitan pemeliharaan, izin sumber musik, dan kebutuhan pengguna.

### Prioritas awal — fondasi pemutar

1. Pemutar musik lokal.
2. Pemindaian dan library musik.
3. Queue, shuffle, repeat, dan kontrol latar belakang.
4. Playlist dan favorit.
5. Pencarian lokal.
6. Tampilan player dan mini-player.
7. Pengaturan dasar.

### Prioritas berikutnya — hybrid dan offline

1. Integrasi sumber musik online yang dipilih.
2. Pencarian online dan metadata.
3. Download Manager untuk sumber yang mengizinkan pengunduhan.
4. Daftar musik unduhan.
5. Pemutaran offline.
6. Cache dan pengaturan penggunaan data.
7. Penyimpanan dan pengelolaan file.

### Prioritas lanjutan — peningkatan pengalaman

1. Lirik dan sinkronisasi.
2. Equalizer dan efek audio.
3. Sleep timer.
4. Folder browser dan editor tag.
5. Widget dan Android Auto.
6. Backup dan restore.
7. Statistik pemutaran.
8. Integrasi scrobbling.

### Fitur besar — hanya jika kebutuhan dan sumber daya memungkinkan

1. Listen Together.
2. Song recognition.
3. Wrapped dan video lirik.
4. Akun dan sinkronisasi cloud.
5. Website dan aplikasi lintas platform.
6. Sistem update otomatis.
7. Terjemahan komunitas.

---

## 5. Rancangan tujuh repository jangka panjang

**Batas rancangan ekosistem: 7 repository.** Ini bukan kewajiban membuat tujuh repository sekarang. Mulai dengan satu repository utama. Modul internal lebih baik daripada memecah kode terlalu dini.

| No. | Nama repository | Tanggung jawab |
|---|---|---|
| 1 | `RSOUNDS` | Aplikasi Android Kotlin, UI, navigasi, integrasi modul, konfigurasi dan distribusi APK. |
| 2 | `RSOUNDS-Core` | Model domain, playback engine abstraction, queue, aturan bisnis, dan komponen inti yang bisa digunakan ulang. |
| 3 | `RSOUNDS-Extractor` | Adaptor sumber online, pencarian, metadata, dan resolusi stream yang diizinkan. |
| 4 | `RSOUNDS-Backend` | Layanan server opsional: akun, sinkronisasi, room Listen Together, dan data cloud. |
| 5 | `RSOUNDS-Web` | Website resmi, halaman unduhan, dokumentasi pengguna, status layanan, dan dashboard bila diperlukan. |
| 6 | `RSOUNDS-Desktop` | Klien desktop atau platform tambahan jika benar-benar masuk roadmap. |
| 7 | `RSOUNDS-Tools` | Skrip build/release, pengujian, otomatisasi, pemeriksaan kualitas, dan alat pengembang. |

### Aturan pemisahan repository

- **Sekarang:** hanya `RSOUNDS` yang dibuat dan dikembangkan.
- Modul Core, Extractor, Download, Local Library, Lyrics, dan UI dapat berada di dalam repository utama terlebih dahulu.
- Repository baru dibuat ketika komponennya mandiri, memiliki siklus rilis sendiri, atau digunakan oleh lebih dari satu aplikasi.
- Backend tidak dibuat sebelum ada fitur yang benar-benar memerlukan server.
- Website, Desktop, dan Tools tidak menjadi dependensi wajib APK Android.
- Jangan membuat repository kosong hanya untuk memenuhi angka tujuh.

---

## 6. Struktur modul internal awal

Struktur ini adalah arah desain, bukan perintah untuk membuat seluruh modul sekaligus.

```text
RSOUNDS/
├── app/              # Android application dan UI
├── core/             # Model dan aturan bisnis inti
├── playback/         # Mesin pemutar dan queue
├── local/            # MediaStore, folder, tag, library lokal
├── online/           # Integrasi sumber online
├── download/         # Download manager dan offline
├── lyrics/           # Lirik dan sinkronisasi
├── equalizer/        # Audio effects dan EQ
├── data/             # Database, repository, preferences
├── docs/             # Dokumentasi proyek
├── RSOUNDS_ARCHITECTURE.md
└── README.md
```

Modul yang belum dibutuhkan tidak perlu dibuat. Struktur final akan mengikuti kebutuhan dan kemampuan build.

---

## 7. Kebijakan versi Android

RSOUNDS menggunakan dua nomor yang berbeda:

- **versionName:** versi yang terlihat pengguna, mengikuti format `MAJOR.MINOR.PATCH`.
- **versionCode:** angka integer untuk Android; harus selalu meningkat pada setiap APK yang diterbitkan.

### Titik awal

| Kondisi | versionName | versionCode |
|---|---:|---:|
| Repository baru, belum ada APK | 0.0.0 | 1 (nilai awal yang disiapkan) |
| APK pengembangan pertama | 0.0.0 | 1 |
| APK berikutnya | ditentukan dari perubahan | 2 atau lebih |

Jika APK pertama sudah dibuat dengan code 1, build APK berikutnya harus memakai code minimal 2. Jangan mengubah versionCode kembali ke angka lebih rendah.

### Aturan menaikkan versionName

Selama masih di bawah versi 1.0.0:

- **PATCH** — perbaikan bug, crash, tampilan kecil, atau penyempurnaan tanpa fitur besar. Contoh: 0.0.0 → 0.0.1.
- **MINOR** — penambahan kemampuan atau fitur yang cukup berarti dan tetap kompatibel. Contoh: 0.0.1 → 0.1.0.
- **MAJOR** — tonggak besar atau perubahan yang memutus kompatibilitas/merombak fondasi. Sebelum rilis stabil, tetap gunakan 0.x.x kecuali ada keputusan rilis 1.0.0.
- **1.0.0** — hanya ketika fondasi dan fitur inti RSOUNDS dinilai layak menjadi rilis stabil pertama.

Setiap kali APK baru dibuat untuk dibagikan atau diuji sebagai build baru, naikkan versionCode satu angka. versionName boleh tetap sama untuk build internal yang tidak mengubah tingkat versi, tetapi setiap APK yang menggantikan APK sebelumnya harus memiliki versionCode lebih tinggi.

### Contoh riwayat versi (rencana, bukan build yang sudah terjadi)

| Perubahan nyata | versionName contoh |
|---|---:|
| Kerangka aplikasi pertama | 0.0.0 |
| Pemutar lokal dasar selesai | 0.1.0 |
| Library, playlist, dan queue | 0.2.0 |
| Integrasi online pertama | 0.3.0 |
| Download Manager dan offline | 0.4.0 |
| Lirik dan equalizer | 0.5.0 |
| Penyempurnaan dan perbaikan sebelum stabil | 0.5.1, 0.5.2, dst. |
| Rilis stabil pertama | 1.0.0 |

Nomor di atas hanya contoh urutan. Versi aktual ditentukan dari perubahan yang benar-benar selesai, diuji, dan masuk ke build. Fitur yang belum selesai tidak boleh menaikkan versi seolah-olah sudah dirilis.

### Aturan versionCode

- Mulai dari 1.
- Naik satu untuk setiap APK build baru yang dibagikan/dijadikan pembaruan.
- Tidak boleh turun atau digunakan ulang.
- Catat pasangan versionName dan versionCode di changelog/release.
- Jangan menaikkan versionCode hanya karena commit biasa jika belum menghasilkan APK baru.
- Jangan menentukan versi berdasarkan jumlah commit atau nomor issue.

### Catatan konfigurasi

Saat proyek Android dibuat, nilai versi harus disimpan di konfigurasi Gradle, bukan ditulis berbeda-beda di beberapa tempat. Nilai aktual harus diperiksa sebelum setiap build.

---

## 8. Aturan pengembangan dan dokumentasi

1. Catat setiap fitur dengan status: Planned, In Progress, Implemented, Tested, atau Released.
2. Catat fitur yang benar-benar masuk APK di changelog.
3. Perbarui README saat identitas dan kemampuan aplikasi sudah nyata.
4. Jangan mengklaim dukungan sumber online sebelum integrasi diuji.
5. Periksa ukuran APK dan dependensi setiap kali menambahkan library.
6. Pisahkan bug fix, fitur baru, dan perubahan arsitektur.
7. Build harus diuji sebelum membuat release.
8. Gunakan versionCode yang meningkat dan versionName yang sesuai dampak perubahan.

## 9. Lisensi dan atribusi referensi

Repository Blazify dan BlazifyExtractor yang diaudit mencantumkan GPL-3.0. Jika kode sumbernya disalin atau dimodifikasi untuk RSOUNDS, kewajiban lisensi, atribusi, pemberitahuan hak cipta, dan distribusi source harus diperiksa serta dipenuhi. Mengambil inspirasi konsep/fitur dan menulis implementasi sendiri berbeda dari menyalin kode.

RSOUNDS belum menetapkan lisensi pada tahap ini. Keputusan lisensi harus dibuat sebelum mendistribusikan kode atau APK yang memuat kode pihak lain.

---

## 10. Status proyek terkini

Status berikut mencerminkan source code di branch `main`, hasil GitHub Actions, dan pengujian langsung yang telah dikonfirmasi pengguna. Status **Tested** hanya diberikan setelah APK berhasil dipasang dan fungsi diuji di perangkat.

### Fondasi dan build
- [x] Repository utama `riy4nk/rsounds` dan dokumentasi arsitektur.
- [x] Android Kotlin, Jetpack Compose, Media3, dan MediaSessionService.
- [x] GitHub Actions untuk build APK Debug.
- [x] APK Debug berhasil dibangun, dipasang, dan diuji di perangkat.
- [x] Pemutaran file audio lokal termasuk M4A.

### Fitur yang sudah diimplementasikan dan diuji
- [x] Pemindaian musik lokal melalui MediaStore.
- [x] Daftar lagu dengan judul, artis, album, dan durasi.
- [x] Pemutaran dari daftar dan kontrol previous, play/pause, next.
- [x] Queue: melihat antrean, menghapus lagu, dan mengurutkan ulang.
- [x] Notifikasi media dan kontrol pemutaran latar belakang.
- [x] Artwork pada pemutar serta daftar album dan artis.
- [x] Library berdasarkan lagu, artis, album, dan folder.
- [x] Favorit lokal.
- [x] Playlist lokal: membuat, membuka, menambah, memutar, menghapus lagu, dan menghapus playlist.
- [x] Pencarian musik lokal.
- [x] Shuffle dan mode repeat: mati, satu lagu, dan semua lagu.
- [x] Pusat diagnostik, pencatatan error, dan ekspor Bug Report.
- [x] Sleep Timer: preset dan durasi khusus, hitung mundur, serta pembatalan timer.
- [x] Build #42 berhasil dipasang dan seluruh fitur yang diuji pengguna dilaporkan berjalan normal; Sleep Timer termasuk pengujian terbaru.

### Belum diimplementasikan / belum dikonfirmasi
- [ ] Integrasi musik online.
- [ ] Download manager dan pemutaran offline untuk sumber yang mengizinkan.
- [ ] Lirik dan sinkronisasi.
- [ ] Equalizer dan efek audio.
- [ ] Widget dan Android Auto.
- [ ] Fitur lanjutan lain pada roadmap.

Status fitur harus diperbarui setelah perubahan nyata. `Implemented` berarti kode tersedia; `Tested` berarti build terkait berhasil dan fitur telah diuji di perangkat; `Released` hanya untuk versi yang benar-benar diterbitkan.

**Prinsip akhir:** RSOUNDS harus kecil dalam beban, besar dalam kemampuan, modular dalam kode, dan jujur dalam setiap klaim fiturnya.


---

## 11. Audit teknis lanjutan — 18 Desember 2026

Bagian ini memisahkan **audit dokumentasi**, **pemeriksaan struktur source**, dan **pengujian perangkat**. Pemeriksaan ini mencakup README dan catatan rilis Blazify, pohon repository, serta source utama untuk Look & Feel, Theme, Player Design, Mini Player, dan Settings. Ini bukan klaim bahwa setiap baris seluruh repository Blazify telah ditinjau atau semua fiturnya telah diuji langsung.

### 11.1 Temuan dari implementasi Blazify

Pemeriksaan source menunjukkan beberapa pola arsitektur yang penting untuk dipelajari:

1. **Look & Feel merupakan satu pusat personalisasi**, bukan dialog tema terpisah. Halaman ini mengelompokkan Theme, Player, Mini-player, Lyrics, dan Home dalam satu alur dengan preview ponsel.
2. **Preview terhubung ke preferensi nyata.** Perubahan pilihan tema, desain player, mini-player, slider, posisi lirik, dan tata letak Home langsung terlihat pada preview.
3. **Tema memiliki beberapa lapisan pengaturan:** mode sistem/terang/gelap, warna aksen, dynamic color, dan pure black. Warna dinamis artwork adalah opsi tersendiri dan tidak boleh menghilangkan pilihan warna manual.
4. **Desain player dipisahkan dari mesin pemutaran.** Pilihan layout player dan mini-player disimpan sebagai preferensi; desain UI tidak seharusnya mengambil alih kepemilikan queue atau playback service.
5. **Pengaturan dikelompokkan berdasarkan domain.** Look & Feel, Player, Lyrics, Equalizer, Storage, Backup, Integrations, dan About tidak dicampur menjadi satu layar panjang.
6. **Fitur audio memiliki domain sendiri.** EQ memakai state/view-model, editor band, preset, serta grafik respons frekuensi; ini lebih terawat daripada menaruh semua logika audio di Activity.
7. **Struktur repository Blazify modular di tingkat Gradle**, dengan modul/library terpisah untuk beberapa integrasi dan kapabilitas. RSOUNDS belum perlu menyalin skala modul itu sekarang.

README Blazify mencantumkan player Classic, Ring, Full Art, Record, Cassette, dan beberapa layout tambahan yang kemudian muncul pada catatan rilis (Radio dan Video Art). Daftar dan jumlah desain dapat berubah antarrilis; RSOUNDS tidak mengunci target jumlah desain berdasarkan angka tersebut.

### 11.2 Audit kondisi RSOUNDS saat ini

Pemeriksaan branch `main` menunjukkan:

- Source aplikasi utama masih terkonsentrasi di `MainActivity.kt`.
- Tema dibentuk langsung di `MainActivity.onCreate` menggunakan `darkColorScheme` dan `lightColorScheme`.
- Mode yang tersedia baru System, Light, dan Dark, disimpan melalui SharedPreferences.
- Palet saat ini sudah memakai dasar netral gelap/terang dengan aksen hijau RSOUNDS, tetapi belum menjadi sistem token desain terpusat.
- Pengaturan tampilan saat ini berupa dialog sederhana; belum ada halaman Look & Feel, preview langsung, pilihan aksen, pure black OLED, dynamic artwork, atau pilihan desain player.
- Belum ada pengaturan terpisah untuk animasi, mini-player, gaya seek bar, navigasi, atau tampilan lirik.
- File aplikasi yang terlihat saat audit adalah `MainActivity.kt`, `PlaybackService.kt`, dan `Diagnostics.kt`; belum ada pemisahan modul Gradle untuk domain-domain tersebut.
- Repository sudah memiliki folder aset dan beberapa SVG untuk branding, ikon, fitur, library, navigasi, player, ilustrasi, serta dokumentasi aset. Artinya fondasi aset sudah dimulai, tetapi belum sama dengan sistem komponen UI yang konsisten.

**Kesimpulan:** ketidakpuasan terhadap tampilan sekarang beralasan. RSOUNDS sudah memiliki pilihan Light/Dark dasar, tetapi belum mempunyai design system dan personalisasi yang layak disebut fondasi tampilan final.

### 11.3 Keputusan desain RSOUNDS

RSOUNDS mengambil prinsip pengalaman yang baik, bukan menyalin identitas atau source Blazify.

#### A. Sistem warna dan tema

- Mode: Ikuti sistem, Terang, Gelap.
- Dark palette netral bergaya ChatGPT: latar utama sekitar `#212121`, permukaan bertingkat sekitar `#2F2F2F` dan `#3A3A3A`, teks utama terang, teks sekunder abu-abu.
- Light palette netral: latar terang, surface sedikit abu-abu, teks utama gelap, teks sekunder abu-abu.
- Aksen default RSOUNDS tetap hijau, tetapi dapat diganti melalui pilihan palet.
- Pilihan tambahan: Pure Black untuk OLED, warna aksen manual, dan dynamic color dari artwork (opsional).
- Seluruh warna wajib berasal dari token tema terpusat. Komponen tidak boleh menanam warna acak di masing-masing layar.
- Kontras teks, ikon, status, dan kontrol harus diperiksa pada tema terang maupun gelap.

#### B. Hub personalisasi / Look & Feel

Satu halaman pengaturan dengan kategori dan preview yang konsisten:

- **Theme:** mode, aksen, palet, pure black, dynamic artwork.
- **Player:** layout pemutar, latar, artwork, kontrol, seek bar.
- **Mini-player:** gaya, tombol yang ditampilkan, ukuran, dan perilaku.
- **Lyrics:** ukuran, jarak, posisi, warna, highlight, dan animasi.
- **Home:** header, navigasi, urutan/visibilitas bagian, serta kepadatan tampilan.

Preview harus merepresentasikan komponen RSOUNDS yang benar, bukan gambar mockup yang tidak terkait implementasi. Perubahan baru diterapkan permanen ketika disimpan atau langsung diterapkan sesuai desain interaksi yang dipilih.

#### C. Sistem animasi

Animasi harus menjadi preferensi global dengan pilihan minimal:

- System/default.
- Reduced / minimal.
- Full / expressive.

Pengaturan mencakup transisi halaman, perubahan tab, artwork, mini-player, queue, dan elemen lirik. Animasi harus menghormati Android reduced-motion bila tersedia, tidak mengganggu kontrol playback, dan tidak berjalan terus-menerus tanpa kebutuhan. Efek visual berat harus dapat dimatikan untuk menghemat baterai dan RAM.

#### D. Desain pemutar

Target awal bukan meniru seluruh galeri Blazify. Bangun satu desain standar yang matang terlebih dahulu, lalu tambahkan desain alternatif setelah kontrak data dan kontrol stabil. Kandidat tahap lanjut: Classic, Full Art, dan satu desain eksperimental. Setiap desain harus menggunakan state playback yang sama.

### 11.4 Arsitektur teknis yang dituju

Struktur bertahap yang lebih realistis untuk repository saat ini:

```text
app/
  application/       # Application, Activity, navigation, dependency wiring
  ui/
    theme/           # Color tokens, typography, shapes, theme resolver
    components/      # Reusable Compose components
    screens/         # Library, Player, Settings, Diagnostics
  settings/          # Appearance and playback preferences
core/
  model/             # Track, Album, Artist, Playlist, Playback state
  common/            # Shared result/error types and utilities
playback/
  service/           # MediaSessionService and ExoPlayer ownership
  queue/             # Queue rules and operations
  settings/          # Playback preferences
local/
  media/             # MediaStore scanning and metadata
  library/           # Local library queries
data/
  preferences/       # Persistent settings storage
  database/          # Room database when required
assets/
docs/
```

Aturan pemisahan:

- `PlaybackService` tetap menjadi pemilik mesin playback dan lifecycle audio.
- UI hanya mengirim perintah dan mengamati state; UI tidak membuat instance ExoPlayer sendiri.
- Tema dan pengaturan tampilan dipisah dari logika playback.
- Preferensi baru harus memiliki key, default, validasi, dan migrasi yang jelas.
- SharedPreferences yang sudah ada tidak boleh dihapus sebelum migrasi data tema selesai. Untuk pengembangan berikutnya, gunakan satu repository preferensi terpusat; DataStore dapat dipakai setelah dependensi dan migrasinya disiapkan.
- Pecah source ke package terlebih dahulu. Konversi ke Gradle modules dilakukan bertahap setelah batas dependensi jelas dan build tetap stabil.
- Jangan menambah library besar hanya untuk efek dekoratif.

### 11.5 Roadmap implementasi yang disetujui

| Tahap | Pekerjaan | Syarat selesai |
|---|---|---|
| 0 — Audit & dokumentasi | Inventaris fitur, kondisi source, arsitektur, status | Dokumen ini diperbarui dan menjadi acuan |
| 1 — Design system | Token warna, typography, shapes, komponen, Light/Dark/System | Semua layar memakai token; tidak ada warna tema tersebar |
| 2 — Appearance settings | Halaman pengaturan tema, palet aksen, pure black, simpan preferensi | Preferensi bertahan setelah aplikasi ditutup dan dibuka |
| 3 — Motion settings | Pilihan animasi System/Minimal/Full dan penerapan konsisten | Pengaturan mengubah animasi nyata tanpa mengganggu playback |
| 4 — Look & Feel hub | Preview Theme, Player, Mini-player, Lyrics, Home | Preview sesuai pilihan dan state aktual |
| 5 — Player refresh | Mini-player, Now Playing, seek bar, artwork, kontrol | Seluruh kontrol playback lama tetap berfungsi |
| 6 — Modularisasi | Pecah package dan domain yang sudah stabil | Build Debug sukses pada setiap pemisahan |
| 7 — Fitur lanjutan | Lyrics, EQ, download yang diizinkan, widget, Android Auto, dan lainnya | Setiap fitur memiliki status, pengujian, dan catatan versi |

Urutan ini mengutamakan fondasi visual karena masalah tampilan telah menjadi hambatan utama. Fitur playback yang sudah diuji harus dipertahankan sepanjang perubahan.

### 11.6 Kriteria kualitas dan verifikasi

Setiap tahap wajib melewati:

1. Source dan konfigurasi diperiksa sebelum diubah.
2. Build GitHub Actions Debug selesai dengan status sukses.
3. APK dipasang dan dibuka di perangkat Android.
4. Light, Dark, dan System diperiksa; teks dan ikon tidak boleh hilang.
5. Pengaturan harus tersimpan setelah aplikasi ditutup paksa dan dibuka kembali.
6. Perubahan UI tidak boleh merusak pemindaian musik, queue, notifikasi, background playback, shuffle/repeat, playlist, favorit, artwork, atau sleep timer.
7. Periksa layout pada ukuran layar yang berbeda dan orientasi yang didukung.
8. Catat bug, commit, build, dan hasil tes. Status Tested hanya setelah tes perangkat dikonfirmasi.

### 11.7 Batas fitur dan adaptasi

**Masuk dalam arah RSOUNDS:** personalisasi tema, player/mini-player, animasi, library lokal, queue, lirik, EQ, statistik, backup, widget, Android Auto, dan diagnostik.

**Perlu adaptasi:** online search, radio, autoplay, playlist import, scrobbling, podcast, recognition, cache, download, dan sinkronisasi. Masing-masing bergantung pada sumber data, izin, privasi, biaya operasional, serta kompatibilitas perangkat.

**Tidak menjadi fondasi wajib:** login akun, Listen Together, cloud backend, desktop/iOS, video lirik, updater internal, atau fitur sosial. Fitur ini dipertimbangkan setelah kebutuhan nyata, keamanan, biaya, dan pemeliharaannya jelas.

**Batas hukum/teknis:** RSOUNDS tidak akan melewati DRM, autentikasi, paywall, atau pembatasan unduhan dari penyedia. Hanya integrasi dan penyimpanan offline yang diizinkan yang dapat dipertimbangkan.

### 11.8 Status audit

- [x] README dan rilis resmi Blazify diperiksa.
- [x] Struktur repository Blazify diperiksa.
- [x] Source Look & Feel, Theme, Player Design, dan Settings diperiksa sebagai sampel implementasi.
- [x] Struktur dan source utama RSOUNDS diperiksa.
- [x] Kesenjangan tema, pengaturan, modularisasi, dan animasi dicatat.
- [x] Arah desain dan roadmap RSOUNDS ditetapkan.
- [ ] Seluruh source Blazify ditinjau file per file — bukan cakupan audit ini.
- [ ] Tahap implementasi design system dan Look & Feel — belum dimulai oleh dokumen ini.
- [ ] Build dan pengujian perangkat untuk perubahan berikutnya — menunggu implementasi.

Dokumen ini adalah keputusan arsitektur dan roadmap. Penulisan dokumen tidak berarti fitur tampilan baru sudah tersedia di APK.

### 11.9 Catatan pengujian perangkat — Build #45

- [x] GitHub Actions Build #45 selesai dengan status `success`.
- [x] Pengguna mengonfirmasi APK Build #45 selesai dipasang dan diuji.
- [x] Fondasi tema Light/Dark bergaya netral ChatGPT dinyatakan lolos pengujian pengguna pada build tersebut.
- [ ] Sistem palet aksen lengkap, Pure Black OLED, dynamic artwork, preview Look & Feel, dan pengaturan animasi masih merupakan pekerjaan berikutnya; jangan dianggap selesai hanya karena Build #45 lolos.

Build #45: https://github.com/riy4nk/rsounds/actions/runs/50167674814
Build #44 (implementasi tema dasar): https://github.com/riy4nk/rsounds/actions/runs/50166940011

Catatan: Build #45 membangun commit dokumentasi setelah perubahan tema pada Build #44. Konfirmasi pengguna atas Build #45 dicatat sebagai verifikasi APK yang diuji, sementara cakupan fitur yang dinyatakan lulus tetap dibatasi pada fondasi tema yang memang tersedia.



---

## 12. Keputusan migrasi fitur RYM-USIX — 18 Desember 2026

### 12.1 Keputusan produk

Mulai keputusan ini, RYM-USIX menjadi **baseline fungsional utama RSOUNDS**. Sasaran migrasi bukan mengambil beberapa fitur pilihan, melainkan mencapai cakupan kemampuan fungsional RYM-USIX secara menyeluruh, kemudian mengembangkan fitur tambahan RSOUNDS.

Yang diadopsi:
- Seluruh kemampuan fungsional yang relevan dari RYM-USIX, termasuk playback, library lokal/online, pencarian, antrean, playlist, download/offline, lirik, audio effects, podcast, recognition, statistik, backup/restore, integrasi perangkat, dan fitur sosial.
- Perilaku, aturan bisnis, model domain, serta alur data yang diperlukan agar kemampuan tersebut bekerja.
- Penanganan error, persistensi, background services, dan pengujian yang relevan.

Yang tidak diadopsi:
- UI/UX, layout, screen composition, navigasi visual, tema, palet warna, typography, animasi visual, ikon, ilustrasi, logo, font, screenshot, dan aset branding RYM-USIX.
- Identitas aplikasi, application ID, signing identity, nama produk, dan konfigurasi distribusi RYM-USIX.
- Fitur yang tidak kompatibel dengan tujuan RSOUNDS atau tidak dapat digunakan secara legal/teknis; item seperti ini harus dicatat sebagai pengecualian, bukan dihilangkan diam-diam.

RSOUNDS mempertahankan identitas dan design system sendiri. Seluruh fitur baru harus dihubungkan ke UI RSOUNDS, bukan membawa layar RYM-USIX.

### 12.2 Strategi migrasi teknis

Migrasi dilakukan sebagai **porting fungsional bertahap**, bukan menimpa seluruh repository RSOUNDS sekaligus.

1. Audit seluruh source tree RYM-USIX dan petakan setiap subsystem, dependensi, service, database, permission, manifest entry, konfigurasi build, serta test.
2. Buat matriks fitur RYM-USIX → modul RSOUNDS → status migrasi → bukti build/test.
3. Pisahkan domain/data/playback/integrasi dari UI dan aset upstream.
4. Port subsystem secara bertahap dengan package, namespace, application ID, dan lifecycle RSOUNDS.
5. Adaptasikan persistence/database dan migrasi skema; jangan menghapus data lokal pengguna tanpa strategi migrasi/backup.
6. Integrasikan tiap subsystem ke UI RSOUNDS sendiri.
7. Jalankan build, unit tests, lint, lalu tes perangkat untuk tiap milestone; tes regresi semua fitur playback yang sudah ada.
8. Catat status secara jujur: Planned, Audited, Porting, Integrated, Build Passed, Device Tested.

Jangan menganggap klaim "RYM-USIX berjalan baik" sebagai bukti bahwa hasil port ke RSOUNDS otomatis berjalan. Perbedaan namespace, manifest, Gradle, dependency versions, services, database, permission, dan device lifecycle tetap memerlukan validasi ulang.

### 12.3 Kelompok subsystem yang wajib diaudit dan dimigrasikan

- Core/domain models dan data persistence (Room, DataStore/Preferences, converters, repositories).
- Local library, MediaStore, folder scanning, metadata/tag overrides, albums/artists.
- Online catalog/source adapters, search, browse, recommendations, charts, artist/album/playlist pages.
- Playback engine, MediaSession, queue types, persistence, background service, audio focus, output routing.
- Download manager, download service, cache, offline index, storage policy.
- Playlist creation/import/export/share dan history/favorites.
- Lyrics providers, synchronization, translation/romanization, resync.
- Equalizer, audio processors, presets, AutoEQ, volume normalization, silence skipping, tempo/pitch, spatial effects.
- Podcast browsing, playback, and per-show speed.
- Music recognition and its foreground/service lifecycle.
- Sleep timer, alarms, Quick Settings tiles, widgets, Android Auto, Cast variants.
- Listen Together protocol/client/server integration and external backend dependencies.
- Statistics, scrobbling, Wrapped, integrations, backup/restore, diagnostics, updater, localization, accessibility.
- Build flavors, signing separation, release automation, and tests.

Setiap fitur harus ditandai apakah dapat dipindahkan langsung, perlu adaptasi, perlu layanan/backend eksternal, memerlukan kredensial, atau dikecualikan.

### 12.4 Lisensi dan atribusi — wajib sebelum menyalin kode

Repository RYM-USIX menyertakan GNU General Public License v3.0 dan NOTICE yang menyatakan RYM-USIX merupakan turunan Blazify, yang berbasis Metrolist/InnerTune. Karena itu:
- Menyalin atau mengadaptasi kode RYM-USIX yang dilindungi hak cipta berarti kewajiban lisensi GPL-3.0 harus dipenuhi untuk karya turunan yang didistribusikan.
- Jika RSOUNDS mengambil kode tersebut, distribusi RSOUNDS harus mematuhi GPL-3.0, termasuk menyertakan lisensi dan mempertahankan pemberitahuan hak cipta/atribusi yang relevan, menandai perubahan, serta menyediakan Corresponding Source sesuai ketentuan GPL.
- Tidak boleh menghapus atau menyamarkan NOTICE upstream.
- UI, aset, dan branding RYM-USIX tetap dikecualikan dari porting sesuai keputusan produk, tetapi pengecualian itu tidak menghapus kewajiban GPL atas kode yang digunakan.
- Jika pemilik proyek ingin mempertahankan lisensi lain atau kode tertutup, jangan menyalin kode GPL; implementasikan perilaku/fitur secara independen berdasarkan spesifikasi fungsional dan pastikan tidak menyalin ekspresi kode berhak cipta.
- Audit lisensi dependency, API, layanan eksternal, dan aset dilakukan terpisah. Jangan menganggap semua komponen memiliki lisensi yang sama.

**Status lisensi RSOUNDS: DISETUJUI — GPL-3.0-or-later.** Pemilik proyek secara eksplisit menyetujui penggunaan GPL-3.0 agar source code RYM-USIX dapat dimigrasikan. Repository RSOUNDS harus menyertakan berkas LICENSE dan NOTICE, mempertahankan atribusi upstream, menandai modifikasi, serta menyediakan Corresponding Source sesuai GPL-3.0 ketika mendistribusikan binary. Persetujuan ini mengunci pilihan lisensi proyek; audit dependency dan komponen pihak ketiga tetap wajib.

### 12.5 Aturan keberhasilan migrasi

- Cakupan target adalah seluruh fitur RYM-USIX yang relevan, bukan hanya fitur yang mudah dipindahkan.
- Tidak ada fitur yang boleh ditandai selesai hanya karena source file sudah disalin.
- Fitur berstatus Integrated belum berarti Build Passed atau Device Tested.
- Semua fitur RSOUNDS yang sudah diuji sebelumnya harus melewati regression test setelah subsystem terkait diganti.
- Fitur online dan download harus mematuhi ketentuan sumber, hak akses, DRM, dan izin penyimpanan.
- UI/UX RSOUNDS dan design system RSOUNDS tetap menjadi satu-satunya identitas visual aplikasi.


---

## 13. Audit source RYM-USIX dan matriks migrasi — 18 Desember 2026

Audit repository sumber dan pemetaan fitur terperinci sudah dicatat di **[docs/RYMUSIX_MIGRATION_MATRIX.md](docs/RYMUSIX_MIGRATION_MATRIX.md)**. Acuan source saat audit: **riy4nk/rym-usix**, commit **f6c899b613ce0fc6e187d3b4273e31a000f3e80a**.

Ringkasan temuan:
- RYM-USIX memiliki 1.992 entri tree, 732 file Kotlin di seluruh repository/modul, 537 file Kotlin utama pada app, 55 file test Kotlin yang terdeteksi dan 7 library Android pendamping.
- Modul pendamping: **innertube**, **kugou**, **lrclib**, **lastfm**, **betterlyrics**, **shazamkit**, dan **paxsenix**.
- Dua repository pendukung berada di luar tree RYM-USIX: **rym-usixExtractor** (library extractor) dan **metroserver** (backend Listen Together). Keduanya diaudit sebagai dependency/integrasi eksternal, bukan modul lokal.
- Sekitar 289 file Kotlin pada area UI RYM-USIX tidak dipindahkan. Aset, tema visual, ikon, ilustrasi, font, layout, screen dan identitas upstream tetap dikecualikan.
- RSOUNDS saat ini masih satu app module dengan empat file Kotlin utama yang terinventarisasi; MainActivity dan PlaybackService sudah diperiksa. Fondasi lokal/playback yang pernah diuji pengguna wajib dipertahankan dan menjadi regression gate.
- Build stack RYM-USIX dan RSOUNDS berbeda, khususnya JDK/toolchain, Gradle, AGP, Kotlin, Room, Hilt, Ktor dan Protobuf. Tidak ada dependency yang boleh disalin secara buta; compatibility register dan urutan migrasi ada di matriks.
- Matriks memetakan 30 kelompok fitur: local library, online catalog/search, discovery, playback, queue/radio, download/offline, playlists/import/export, lyrics, EQ/DSP, podcast, recognition, Listen Together, social/scrobbling, statistics/Wrapped, Android Auto, Cast, widgets, Quick Settings, alarm, backup/restore, updater, diagnostics, AI translation, localization, release pipeline, UI dan assets.

**Status audit:** inventaris tree, struktur modul, konfigurasi build, manifest dan file inti perwakilan sudah diperiksa. Ini belum berarti seluruh 732 file Kotlin telah ditinjau baris demi baris; file yang tersisa akan diperiksa saat subsystem terkait dipersiapkan untuk porting. Tidak ada implementasi fitur RYM-USIX yang disalin pada tahap audit ini.

**Tahap selanjutnya yang disetujui:** Tahap 1 dalam matriks — stabilisasi toolchain/dependency dan Application/DI/network contracts. Implementasi tidak boleh mengganti UI RYM-USIX, menghapus data RSOUNDS, atau merusak playback yang sudah lulus pengujian.
