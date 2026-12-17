# RSOUNDS — Matriks Audit dan Migrasi Fitur RYM-USIX

Tanggal audit: 18 Desember 2026  
Repository target: https://github.com/riy4nk/rsounds  
Repository sumber: https://github.com/riy4nk/rym-usix  
Commit sumber yang diaudit: f6c899b613ce0fc6e187d3b4273e31a000f3e80a  
Commit RSOUNDS saat audit dimulai: 8b86addfae0d019c106593ce8e0dce7324e8eba7  
Lisensi proyek yang disetujui: GNU GPL-3.0-or-later

Dokumen ini menjadi baseline teknis untuk memindahkan seluruh kemampuan fungsional RYM-USIX ke RSOUNDS. Yang dipindahkan adalah perilaku, aturan bisnis, model data, layanan, integrasi dan pengujian. UI, layout, tema visual, ikon, ilustrasi, font, logo, screenshot dan aset RYM-USIX tidak dipindahkan. RSOUNDS tetap menggunakan application ID, nama, identitas, design system dan UI miliknya sendiri.

## 1. Ringkasan hasil audit

### 1.1 Ukuran dan struktur sumber

| Area | Hasil inventaris |
|---|---:|
| Seluruh tree RYM-USIX | 1.992 entri tree |
| File Kotlin di seluruh repository RYM-USIX dan modul pendamping | 732 |
| Kotlin utama pada app RYM-USIX | 537 |
| File test Kotlin yang ditemukan | 55 |
| File/resource Android pada app | 452 resource |
| Tree app | 1.117 entri |
| Modul Android/library di luar app | 7 |
| Tree RSOUNDS saat audit | 92 entri |
| File Kotlin utama RSOUNDS saat audit | 4 |
| Modul Gradle RSOUNDS saat audit | 1 app |

RYM-USIX bukan satu modul player. Sebagian besar logika fitur berada di modul app yang besar, ditambah tujuh modul library. Dari 537 file Kotlin utama pada app, sekitar 289 berada di area UI. Area UI dan sumber daya visual itu dikecualikan dari porting. Area domain, data, playback, provider, service, integrasi dan test menjadi sumber migrasi.

Area utama RYM-USIX yang ditemukan:
- db: 37 file Kotlin, termasuk entity, DAO, converter, Room database dan migrasi skema.
- playback: 22 file, termasuk MusicService, PlayerConnection, callback MediaLibrary, queue, sleep timer, download service dan audio processor.
- lyrics: 18 file, termasuk registry dan beberapa provider.
- eq: 13 file, termasuk service, preset, parametric EQ dan audio processor.
- discord: 13 file integrasi.
- utils: 54 file, termasuk local music, offline data, playlist import/export, scrobbling, updater, network dan utility.
- viewmodels: 32 file; sebagian mencampur state, aturan bisnis dan dependensi UI sehingga harus dipecah, bukan disalin utuh.
- listentogether: 7 file protokol/client.
- recognition: 6 file.
- widget: 7 file.
- quicksettings: 2 file.
- innertube: library 121 entri; modul penyedia data dan media online.
- modul pendamping lain: kugou, lrclib, lastfm, betterlyrics, shazamkit dan paxsenix.

### 1.2 Kondisi RSOUNDS sekarang

RSOUNDS masih berupa satu Android app module. File utama yang diperiksa:
- app/src/main/java/com/rsounds/app/MainActivity.kt — UI dan sejumlah alur aplikasi masih terkonsentrasi dalam satu file besar.
- app/src/main/java/com/rsounds/app/PlaybackService.kt — Media3 MediaSessionService dasar dan sleep timer.
- app/src/main/java/com/rsounds/app/Diagnostics.kt — fondasi diagnostik.
- app/src/main/java/com/rsounds/app/ui/theme/RSoundsTheme.kt — design system awal RSOUNDS.

RSOUNDS telah memiliki fondasi yang sudah diuji pengguna: pemindaian dan daftar musik lokal, metadata dasar, pemutaran, antrean, kontrol sebelumnya/berikutnya, notifikasi/background playback, favorit, playlist dasar, shuffle/repeat, artwork dan sleep timer. Fondasi itu tidak dianggap setara dengan kedalaman sistem RYM-USIX dan tidak boleh dihapus sebelum pengganti melewati tes regresi.

Kesenjangan arsitektur utama: belum ada modul domain/data terpisah, belum ada Room database dan repository dengan cakupan setara, belum ada provider online terintegrasi, download manager lengkap, lyrics subsystem, EQ/audio processor, podcast, recognition, Listen Together, widget dan integrasi sistem selengkap RYM-USIX.

## 2. Matriks fitur RYM-USIX → RSOUNDS

Status pada kolom RSOUNDS menunjukkan kondisi awal ketika audit dimulai, bukan hasil migrasi.

| No. | Area/fitur yang harus dicapai | Bukti source RYM-USIX | Kondisi awal RSOUNDS | Rencana migrasi |
|---:|---|---|---|---|
| 1 | Application foundation, dependency injection, konfigurasi jaringan, logging dan crash handling | App.kt; di/AppModule.kt; di/NetworkModule.kt; di/Qualifiers.kt; utils/ProblemLog.kt; utils/CrashHandler.kt | Belum ada lapisan DI/network yang sebanding; ada Diagnostics dasar | Buat Application, dependency graph, shared network clients, logger dan error boundary RSOUNDS. Jangan menyalin nama package atau konfigurasi aplikasi sumber. |
| 2 | Domain model dan persistensi | db/MusicDatabase.kt; db/DatabaseDao.kt; db/Converters.kt; db/entities/*; app/schemas/* | Data masih sederhana dan berada di app | Port model yang dibutuhkan, Room, DAO, repository, converters, migrations dan backup contract. Audit tiap entity; jangan menyalin database binary atau menghapus data RSOUNDS. |
| 3 | Local music library | utils/LocalMusic.kt; viewmodels/LocalFoldersViewModel.kt; db/entities/LocalItem.kt; LocalTagOverride.kt; album/artist/song entities | Sudah ada pemindaian lokal dan metadata dasar | Ganti mesin pemindaian dengan repository/scanner modular yang mendukung folder, tag override, album/artis, artwork recovery, permission dan rescan. Pertahankan perilaku yang sudah diuji. |
| 4 | Online catalog, search, browse, detail dan stream providers | modul innertube; YouTube.kt; Innertube.kt; viewmodels/OnlineSearchViewModel.kt; BrowseViewModel.kt; Artist/Album viewmodels; extractor eksternal | Belum ada sistem online setara | Buat interface source provider, katalog, search, browse, metadata dan resolusi media. Setiap provider dinilai terpisah dari sisi izin dan ketentuan layanan. |
| 5 | Discovery, Home, rekomendasi, quick picks, charts, mood/genre dan new releases | viewmodels/HomeViewModel.kt; BrowseViewModel.kt; ChartsViewModel.kt; MoodAndGenresViewModel.kt; NewReleaseViewModel.kt; utils/QuickPicksMix.kt | Belum ada mesin discovery online | Port aturan rekomendasi dan use case; UI Home/Feed dibuat ulang oleh RSOUNDS. |
| 6 | Playback engine dan MediaSession | playback/MusicService.kt; PlayerConnection.kt; MediaLibrarySessionCallback.kt; extensions/PlayerExt.kt | Sudah ada Media3 service dasar dan pemutaran lokal | Port perilaku playback, audio focus, lifecycle, MediaLibrary, error recovery, stream handling, output routing dan media controls secara bertahap. Jangan mengganti service sebelum tes background/notification/device lulus. |
| 7 | Queue engine, queue persistence, radio dan autoplay | playback/queues/*; models/PersistQueue.kt; models/PersistPlayerState.kt; automix methods pada MusicService.kt | Queue dasar sudah ada | Port tipe queue lokal/online/album radio/playlist, reorder, play-next, automix, persistence dan restore state. Kontrak queue menjadi bagian core domain. |
| 8 | Download manager, cache dan offline playback | playback/DownloadUtil.kt; ExoDownloadService.kt; DownloadAll.kt; utils/OfflineSongs.kt; OfflineCovers.kt | Belum setara dengan download manager penuh | Tambahkan DownloadManager, service, cache, progres, status, retry, storage policy, offline index dan validasi file rusak. Hanya download dari sumber yang mengizinkan; jangan melewati DRM, paywall atau kontrol akses. |
| 9 | Playlist, favorites, history, hidden songs dan import/export | db/entities/Playlist*; DatabaseDao.kt; viewmodels/LocalPlaylistViewModel.kt; OnlinePlaylistViewModel.kt; utils/PlaylistSources.kt; SpotifyImport.kt; PlaylistExporter.kt; SharedPlaylistImport.kt | Playlist/favorit dasar sudah ada | Port seluruh operasi playlist lokal/online, sorting, collaborative/import matching, CSV/M3U, link/share/QR, history, likes, hide/block rules. Import playlist berarti mengimpor daftar metadata dan mencocokkan track yang tersedia, bukan menyalin audio dari layanan lain. |
| 10 | Lyrics providers dan synchronized lyrics | lyrics/*; modul betterlyrics, lrclib, kugou, paxsenix; lyrics/LyricsHelper.kt; LyricsSync.kt; LyricsResyncHelper.kt | Belum ada subsystem lirik yang sebanding | Port provider registry, timed/unsynced parsing, sync, resync, translation, romanization dan cache. RSOUNDS membuat layar liriknya sendiri. |
| 11 | Audio effects, equalizer dan DSP | eq/EqualizerService.kt; AudioEffectsService.kt; audio/CustomEqualizerAudioProcessor.kt; SpatialAudioProcessor.kt; EQProfileRepository.kt; EqPresets.kt | Belum ada EQ/DSP | Port audio session lifecycle, preset, parametric EQ, preamp, bass boost, virtualizer/reverb/spatial processor dan persistensi profil. Uji kompatibilitas perangkat dan output. |
| 12 | Playback enhancements | playback/audio/SilenceDetectorAudioProcessor.kt; VolumeNormalizationAudioProcessor.kt; MusicService.kt; SleepTimer.kt; BufferAhead.kt | Sleep timer dasar tersedia; fitur audio lanjutan belum | Port gapless/crossfade, silence skip, volume normalization, tempo/pitch, repeat-N, buffering, per-show speed dan timer berbasis waktu/lagu. Verifikasi bahwa audio processor tidak mengganggu pemutaran normal. |
| 13 | Podcast | db/entities/PodcastEntity.kt; innertube/pages/PodcastPage.kt; viewmodels/OnlinePodcastViewModel.kt; PodcastRefreshTrigger.kt | Belum ada | Port katalog/subscribe, refresh, episode, library podcast dan aturan playback khusus. UI podcast dibangun ulang. |
| 14 | Music recognition | modul shazamkit; recognition/MusicRecognitionService.kt; RecognitionForegroundService.kt; ShazamSignatureGenerator.kt; recognition history entity | Belum ada | Port alur rekam, signature, request, history dan foreground lifecycle. Permission mikrofon bersifat opsional, diminta pada saat pengguna memulai recognition, dengan penjelasan privasi. |
| 15 | Listen Together | listentogether/*; proto/listentogether.proto; ListenTogetherViewModel.kt | Belum ada | Port protocol/client, state machine, sync clock, queue sync, reconnection dan tests. Server tidak dianggap bagian APK; endpoint dan deployment RSOUNDS harus dikendalikan terpisah. |
| 16 | Listen Together backend | repository eksternal riy4nk/metroserver; Rust, WebSocket, Protobuf dan persistence | Belum ada backend | Catat sebagai integrasi opsional lintas repository. Evaluasi self-hosting RSOUNDS, keamanan, biaya, uptime, privacy dan kompatibilitas protokol sebelum mengaktifkan fitur sosial. Jangan menyalin endpoint publik sumber sebagai ketergantungan permanen. |
| 17 | Scrobbling dan social integrations | lastfm module; utils/ListenBrainz.kt; ScrobbleManager.kt; discord/* | Belum ada | Port Last.fm/ListenBrainz opt-in, Discord presence/OAuth dan token handling. Gunakan kredensial RSOUNDS sendiri, penyimpanan aman, dan kontrol disconnect/revoke. |
| 18 | Statistics, listening history dan Wrapped | db/entities/PlayCountEntity.kt; Event.kt; StatsViewModel.kt; WrappedManager/AudioService dan tests | Belum ada | Port event recording, play counts, unique artist/album/song, time ranges, top lists dan yearly Wrapped data. Rendering visual/video menggunakan komponen RSOUNDS sendiri. |
| 19 | Android Auto dan media browser | MediaLibrarySessionCallback.kt; AndroidAutoSettings.kt; manifest car metadata dan media browser service | Belum ada | Port browse tree, media controls, root/children paging dan metadata yang ramah kendaraan. Uji dengan Media Controller/Android Auto sebelum release. |
| 20 | Cast dan output routing | source set foss/gms/izzy; CastManager; CastConnectionHandler; AudioOutput | Belum ada | Pisahkan Google Cast sebagai integrasi opsional. Jangan menambahkan Google Play dependency ke build yang tidak memilikinya. Uji speaker/Bluetooth/output switching secara terpisah. |
| 21 | Home screen widgets dan Quick Settings tiles | widget/*; quicksettings/*; AndroidManifest entries | Belum ada | Port receiver/service dan state contract; widget layout dan ikon didesain ulang untuk RSOUNDS. |
| 22 | Alarm, timer dan system events | playback/alarm/*; SleepTimer.kt; boot/time/timezone receivers | Sleep timer dasar tersedia | Port alarm terjadwal, reschedule setelah reboot/timezone/time change dan timer berbasis lagu; gunakan izin exact alarm hanya bila benar-benar perlu. |
| 23 | Backup/restore dan data portability | BackupRestoreViewModel.kt; backup serialization; CSV/M3U support | Belum setara | Rancang format backup RSOUNDS dengan versi skema, preview, validasi, partial restore dan rollback. Tidak mengimpor cookie/token privat RYM-USIX secara otomatis. |
| 24 | Updater, release channel dan version handling | utils/Updater.kt; build types/flavors; release metadata | RSOUNDS memiliki alur build CI, belum updater aplikasi | Buat updater RSOUNDS sendiri hanya setelah signing, release hosting, integrity verification dan channel Debug/Beta/Release ditetapkan. Jangan menggunakan URL, package ID, key atau release metadata RYM-USIX. |
| 25 | Diagnostics, crash report dan problem logs | CrashHandler.kt; ProblemLog.kt; BugReport.kt; tests | RSOUNDS sudah memiliki Diagnostics/Bug Report dasar | Port log terstruktur, redaction data sensitif, export report, crash recovery dan consent sebelum share. |
| 26 | Localization, accessibility dan text/data features | app resources, locale utilities, transliteration dictionaries, tests | Belum diaudit/diimplementasikan setara | Port data/aturan transliterasi yang lisensinya sesuai; terjemahkan ulang string RSOUNDS. Accessibility harus diuji pada UI RSOUNDS sendiri. |
| 27 | API-assisted lyrics translation and AI services | api/DeepLService.kt; MistralService.kt; OpenRouterService.kt; OpenRouterStreamingService.kt | Belum ada | Integrasikan hanya sebagai provider pilihan dan opt-in. API key milik pengguna/proyek tidak boleh ditanam ke source publik; jelaskan privasi dan kemungkinan biaya. |
| 28 | Player/home visual variants, theme screens and animations | ui/*; ui/theme/*; player design files; resources | RSOUNDS sedang membangun design system sendiri | Tidak menyalin layar, layout, palette, asset, animation artwork atau kode UI upstream. Hanya preferensi/behavior yang memang merupakan kemampuan produk boleh dijadikan spesifikasi untuk implementasi RSOUNDS yang baru. |
| 29 | Marketing site, artwork, font dan release screenshots | docs/*; fastlane/*; website-i18n/*; res/*; assets/font | RSOUNDS punya branding/aset sendiri | Tidak dipindahkan. Jangan mengambil logo, ikon, ilustrasi, font, screenshot, warna identitas atau copywriting visual RYM-USIX. |
| 30 | Test suite dan quality gates | app/src/test; modul src/test; 55 file test Kotlin yang terdeteksi | RSOUNDS masih memiliki coverage terbatas | Port/adaptasi unit tests dan tambahkan contract/integration tests untuk tiap subsystem. Jangan menganggap test hijau dari RYM sebagai pengganti build atau tes perangkat RSOUNDS. |

## 3. Peta modul dan file sumber

| Target internal RSOUNDS | Sumber utama RYM-USIX | Tanggung jawab di RSOUNDS |
|---|---|---|
| app | MainActivity, App, manifest, UI integration points | Lifecycle, navigation dan UI RSOUNDS sendiri. Tidak menyalin screen RYM. |
| core | models/MediaMetadata.kt; ItemsPage.kt; SimilarRecommendation.kt; models/PersistQueue.kt; constants/*; extensions/* | Domain models, use cases, queue contracts, playback abstractions, error types dan shared rules. |
| data | db/*; utils/DataStore.kt; di/AppModule.kt; converters dan repositories | Room, DAO, DataStore/preferences, repository, migration dan backup schema. |
| local | utils/LocalMusic.kt; LocalFoldersViewModel.kt; local DB entities | MediaStore scanner, folders, tags, albums/artists lokal dan artwork. |
| online | innertube module; YouTube APIs; extractor; online viewmodels; source adapters | Catalog/search/browse/provider adapter dan metadata/stream abstraction yang diizinkan. |
| playback | playback/*; PlayerConnection.kt; MusicService.kt; MediaLibrarySessionCallback.kt; queues/* | Media3 engine, session, notification, audio focus, queue, radio, autoplay dan output. |
| download | DownloadUtil.kt; ExoDownloadService.kt; OfflineSongs.kt; OfflineCovers.kt | Download manager, cache, offline storage, status dan recovery. |
| lyrics | lyrics/*; betterlyrics; lrclib; kugou; paxsenix | Provider registry, parser, synchronized lyrics, translation dan cache. |
| equalizer/audio | eq/*; playback/audio/* | EQ, DSP, preset, audio effects, normalization dan spatial processing. |
| podcast | PodcastEntity, PodcastPage, OnlinePodcastViewModel, PodcastRefreshTrigger | Podcast catalog, subscription, episode model dan playback profile. |
| recognition | shazamkit; recognition/*; recognition history | Audio capture, signature generation, recognition service dan history. |
| integrations | listentogether/*; lastfm; discord/*; ListenBrainz; widgets; quicksettings; Cast; Android Auto | Integrasi perangkat dan layanan pihak ketiga yang dipilih pengguna. |
| analytics | PlayCountEntity, Event, StatsViewModel, Wrapped logic | History, statistics, yearly summaries dan export. |

Semua modul internal di atas tetap berada dalam satu repository RSOUNDS. Batas maksimal tujuh repository ekosistem tidak berubah; jangan membuat repository baru hanya untuk setiap modul Android.

## 4. Modul dan dependency upstream

### 4.1 Modul Android RYM-USIX

| Modul sumber | Fungsi | Keputusan |
|---|---|---|
| innertube | YouTube Music/InnerTube models, browse, search, player dan responses | Audit provider/legal/security lebih lanjut sebelum port. |
| kugou | API/model lirik Kugou | Port sebagai provider opsional bila endpoint dan penggunaan diizinkan. |
| lrclib | API/model LRCLIB | Port provider lirik. |
| lastfm | API dan model Last.fm | Port integrasi opt-in; credential RSOUNDS sendiri. |
| betterlyrics | Parser TTML/provider BetterLyrics | Port parser dan tests; UI tidak dibawa. |
| shazamkit | API/model recognition | Port setelah audit API/SDK dan permission. |
| paxsenix | API/model lyrics provider | Port jika endpoint stabil dan ketentuan layanan dipenuhi. |

### 4.2 Repository eksternal

- rym-usixExtractor: https://github.com/riy4nk/rym-usixExtractor — library extractor terpisah, GPL-3.0, dipanggil dari dependency JitPack com.github.riy4nk.rym-usixExtractor:extractor:v1.0.0. Source ini bukan submodule di tree rym-usix; pin versi dan audit dependency transitive sebelum digunakan.
- metroserver: https://github.com/riy4nk/metroserver — backend Rust/WebSocket/Protobuf untuk Listen Together. Backend merupakan deployment terpisah, bukan dependency Android. Butuh keputusan hosting, security, privacy, capacity dan uptime.
- Integrasi eksternal lain: YouTube/InnerTube, Last.fm, ListenBrainz, Discord, DeepL, Mistral, OpenRouter dan Shazam. Masing-masing memerlukan evaluasi API, credential, terms, rate limit, user consent dan data handling.

## 5. Compatibility register: build dan dependency

| Item | RYM-USIX sumber | RSOUNDS saat audit | Keputusan |
|---|---|---|---|
| Gradle wrapper | 9.4.1 | 9.3.1 | Jangan menaikkan sebelum workflow dan seluruh plugin lolos. |
| Android Gradle Plugin | 9.2.1 | 9.1.1 | Evaluasi kompatibilitas AGP/Kotlin/Gradle secara bersama. |
| Kotlin | 2.3.21 | Compose plugin 2.5.0 tercatat di konfigurasi RSOUNDS | Verifikasi plugin/compiler matrix; jangan campur versi sembarang. |
| JDK/toolchain | JDK 21; Java 21 source/target | JDK 17 workflow RSOUNDS | Migrasi ke JDK 21 kemungkinan diperlukan; ubah workflow dan test build dahulu. |
| compile/target/min SDK | 37 / 36 / 26 | 37 / 36 / 26 | Selaras pada level SDK awal. |
| Media3 | 1.10.1, ExoPlayer/session/HLS/OkHttp dan optional Cast | 1.11.1 ExoPlayer/session | Pilih satu versi kompatibel dan kunci seluruh Media3 artifact bersama-sama. |
| Room | 2.8.4 | Belum ada | Tambahkan KSP/compiler, schema export, migration tests. |
| Hilt/KSP | Hilt 2.59.2; KSP 2.3.6 | Belum ada | Tambahkan bertahap dengan Application/DI setup. |
| Ktor | 3.5.0; CIO/OkHttp/serialization/content negotiation | Belum ada | Tambahkan sebagai shared network stack jika dibutuhkan provider. |
| Kotlin serialization | Plugin dan JSON serialization | Belum ada | Tambahkan untuk DTO/protocol yang relevan. |
| Protobuf | 4.34.1 Java/Kotlin lite | Belum ada | Tambahkan hanya untuk Listen Together protocol. |
| DataStore | 1.2.1 | SharedPreferences sederhana | Migrasi preferensi secara terencana, bukan mengganti semua key sekaligus. |
| Test | JUnit 4, Robolectric, AndroidX Test, Ktor Mock | Coverage awal terbatas | Tambahkan test dependencies sesuai kebutuhan tiap modul. |

RYM-USIX mempunyai varian FOSS/GMS/Izzy dan build type Beta/Release. RSOUNDS harus mempertahankan identitas build channel yang sudah ditetapkan untuk proyeknya sendiri. Jangan menyalin applicationId app.riynk.rymusix, debug/release keystore, Discord App ID, Last.fm API key/secret, updater URLs, signing identity, nama paket, atau konfigurasi distribusi upstream.

## 6. Manifest, permission dan lifecycle yang perlu diadaptasi

Manifest RYM-USIX memuat lebih banyak komponen daripada manifest RSOUNDS saat ini: MediaLibraryService, download service, media button receiver, alarm receivers, Listen Together action receiver, widgets, recognition foreground services, Quick Settings tiles, FileProvider, Android Auto metadata dan optional Cast provider.

Permission yang perlu dinilai satu per satu meliputi:
- INTERNET dan ACCESS_NETWORK_STATE untuk fitur online.
- READ_MEDIA_AUDIO dan READ_EXTERNAL_STORAGE versi lama untuk library lokal.
- FOREGROUND_SERVICE dan tipe media playback/data sync/microphone sesuai fitur yang aktif.
- POST_NOTIFICATIONS untuk notifikasi Android.
- WAKE_LOCK untuk playback/service yang memerlukannya.
- SCHEDULE_EXACT_ALARM hanya jika timer/alarm membutuhkan presisi dan memenuhi kebijakan Android.
- RECORD_AUDIO hanya untuk music recognition saat pengguna memintanya.
- RECEIVE_BOOT_COMPLETED hanya untuk reschedule task yang memang harus pulih setelah reboot.
- REQUEST_INSTALL_PACKAGES tidak diadopsi otomatis; updater harus ditinjau ulang dan mengikuti kebijakan distribusi Android.

Jangan menyalin seluruh manifest upstream sekaligus. Tambahkan setiap permission, receiver, service dan intent filter bersamaan dengan implementasi, alasan, serta tesnya.

## 7. Aturan porting dan perlindungan data

1. RYM-USIX source dan dependency GPL yang disalin/adaptasi harus tetap berada di bawah kewajiban GPL-3.0-or-later, dengan LICENSE/NOTICE, attribution upstream dan penanda modifikasi. Audit lisensi dependency lain tetap terpisah.
2. Tidak mengimpor UI/UX atau aset RYM-USIX: 289 file Kotlin area UI, resource visual app, static website, fastlane artwork, font, logo, theme, palette, ikon dan screenshot berada di luar ruang lingkup porting.
3. ViewModel RYM-USIX bukan otomatis domain layer. Ekstrak aturan bisnis dari ViewModel dan pisahkan dari Compose state, navigation dan screen dependencies.
4. Tidak menimpa seluruh app sekaligus. Port modul terisolasi, arahkan UI RSOUNDS ke interface baru setelah test lulus, lalu hapus implementasi lama hanya jika parity dan regression terbukti.
5. Migrasi Room harus punya schema version, migration test, backup/restore dan strategi fallback. Jangan menghapus database, playlist, favorites, atau preferensi RSOUNDS pengguna.
6. Jangan mengimpor cookie, OAuth token, API key atau data akun RYM-USIX. Akun/integrasi RSOUNDS harus opt-in dan menggunakan credential milik RSOUNDS/pengguna.
7. Semua source online dan download wajib patuh terms, hak akses, lisensi, dan pembatasan penyedia. Tidak boleh melewati DRM, paywall, login gate atau kontrol akses.
8. Listen Together backend bukan fitur lokal yang selesai hanya karena client berhasil dikompilasi. Server, domain, TLS, abuse controls, privacy dan biaya operasi adalah pekerjaan terpisah.
9. Feature status harus dibedakan: Audited → Porting → Integrated → Build Passed → Device Tested. Source file yang disalin tidak otomatis berarti fitur terintegrasi atau berfungsi.
10. Tes RSOUNDS harus mencakup Android yang didukung dan regression playback, background playback, notification, audio focus, queue, Bluetooth, data usage, permission dan persistence.

## 8. Urutan migrasi yang ditetapkan

| Tahap | Ruang lingkup | Kriteria selesai |
|---:|---|---|
| 0 | Audit source tree, subsystem, external repositories, dependency dan mapping | Matriks ini disimpan; sumber dan pengecualian teridentifikasi. |
| 1 | Build/toolchain, license notices, application foundation, DI, logging dan network contracts | Clean build, dependency graph stabil, secrets tidak tertanam, tidak ada UI upstream. |
| 2 | Core domain models, Room/data layer, DataStore dan repository | Schema/migration tests lulus; data RSOUNDS sebelumnya tetap aman. |
| 3 | Playback engine, MediaSession, queue model, state persistence dan sleep timer | Local playback, queue, notification, background playback dan audio focus lulus regression. |
| 4 | Local scanner, folders, metadata/tag overrides, album/artist/artwork | Library lokal parity, rescan dan permission lulus. |
| 5 | Online provider adapters, catalog, search, browse dan recommendations | Provider opt-in/allowed, failure recovery dan network tests lulus. |
| 6 | Playlist, import/export, favorites, history dan share | Data CRUD, sorting, import matching dan restore lulus. |
| 7 | Download manager, cache dan offline index | Retry, resume, corrupted-file recovery, permission dan permitted source checks lulus. |
| 8 | Lyrics providers, parsing, sync, resync, translation dan romanization | Parser/provider/offset/cache tests lulus. |
| 9 | Equalizer, effects, DSP, normalization, silence skip, tempo/pitch | Audio effect lifecycle dan device/output tests lulus. |
| 10 | Podcast, recognition dan system integration | Permission, foreground service, lifecycle dan device compatibility lulus. |
| 11 | Listen Together, scrobbling, Discord, statistics, Wrapped, backup, widgets, Auto, Cast dan updater | Integrasi eksternal dapat dimatikan/diatur; privacy, server dan release tests lulus. |
| 12 | Full regression, performance, release channels dan documentation | Debug/Beta/Release dibangun dan diuji; release notes dan source correspondence tersedia. |

Urutan dapat dipecah menjadi milestone kecil, tetapi dependensi antar tahap tidak boleh dilompati. Tahap 3 harus melindungi playback yang sekarang sudah lulus sebelum fitur online/downloader ditambahkan.

## 9. Status audit saat baseline dibuat

- [x] Tree RYM-USIX lengkap berhasil diambil tanpa truncation.
- [x] Repository source revision dicatat.
- [x] Inventory modul Android, modul pendamping, folder sumber, tests, resources dan external repositories dibuat.
- [x] README, MIGRATION.md, ROADMAP.md, Gradle wrapper, version catalog, app Gradle dan AndroidManifest diperiksa.
- [x] File inti Room, DAO, playback service, player connection, download service, local scanner, lyrics helper, audio effects, recognition, Listen Together, backup/restore, updater dan ViewModel perwakilan diperiksa.
- [x] Struktur RSOUNDS, app Gradle, manifest, MainActivity, PlaybackService dan design system diperiksa.
- [x] Batas UI/assets dan aturan lisensi dicatat.
- [x] Matriks fitur dan dependency compatibility dibuat.
- [ ] Audit baris demi baris seluruh 732 file Kotlin belum selesai; file sumber yang belum diperiksa harus di-review saat subsystem terkait mulai di-port.
- [ ] Tidak ada kode fitur RYM-USIX yang dipindahkan ke RSOUNDS pada tahap audit ini.
- [ ] Build RSOUNDS setelah perubahan dokumentasi perlu diverifikasi melalui GitHub Actions.

**Kesimpulan:** audit tree dan baseline subsystem telah selesai. RSOUNDS belum menerima implementasi fitur RYM-USIX. Tahap implementasi berikutnya adalah Tahap 1: menyelaraskan toolchain dan menyiapkan kontrak Application/DI/network tanpa mengubah UI atau mengganggu playback yang sudah berjalan.
