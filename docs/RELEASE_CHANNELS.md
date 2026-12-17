# RSOUNDS Build & Release Channels

Dokumen ini menetapkan rancangan kanal distribusi RSOUNDS. Kanal bukan berarti fiturnya sudah tersedia; setiap varian tetap harus berhasil dibangun dan diuji.

## Istilah

- **Build type** menentukan konfigurasi teknis Android: `debug` atau `release`.
- **Release channel** menentukan tujuan distribusi: internal, Alpha, Beta, Nightly, atau Stable.
- **APK** dipakai untuk instalasi langsung dan pengujian.
- **AAB** dipakai untuk distribusi melalui Google Play.

## Kanal RSOUNDS

| Kanal | Pengguna | Kualitas yang diharapkan | Distribusi |
|---|---|---|---|
| Debug | Pengembang | Logging dan pemeriksaan; belum untuk pengguna umum | Actions artifact |
| Alpha | Penguji awal | Fitur eksperimental, risiko bug tinggi | GitHub prerelease/artifact |
| Beta | Penguji terbatas | Fitur utama sudah terintegrasi, masih perlu validasi | GitHub prerelease / Play testing |
| Nightly | Penguji teknis | Snapshot perubahan terbaru; dapat tidak stabil | Actions artifact |
| Stable / Release | Semua pengguna | Sudah melewati pengujian rilis | GitHub Release / Google Play |

## Aturan rilis

1. Jangan membuat GitHub Release dari build yang gagal.
2. Jangan menyebut APK sebagai Beta atau Stable sebelum pengujian kanal tersebut dilakukan.
3. Alpha/Beta/Nightly adalah label distribusi, bukan jaminan kualitas.
4. Stable harus dibuat dari tag versi yang jelas.
5. Simpan changelog untuk setiap rilis yang dibagikan.
6. Simpan APK debug sebagai artifact sementara, bukan sebagai rilis stabil.
7. Untuk Google Play, gunakan AAB dan konfigurasi signing yang aman.
8. Keystore dan password tidak boleh dimasukkan ke Git; gunakan GitHub Actions Secrets jika pipeline signing sudah disiapkan.

## Versi Android

Konfigurasi awal:
- `versionName = 0.0.0`
- `versionCode = 1`

Aturan:
- `versionName` mengikuti MAJOR.MINOR.PATCH dan menggambarkan tingkat perubahan.
- `versionCode` integer dan wajib lebih tinggi daripada build yang sebelumnya didistribusikan.
- Jangan menaikkan versionCode hanya karena commit; naikkan ketika menyiapkan APK/AAB baru untuk distribusi/pembaruan.
- Jangan pernah menggunakan ulang atau menurunkan versionCode.
- Catat versionName dan versionCode pada setiap rilis.

Contoh nama file yang disarankan:
- `RSOUNDS-debug-v0.0.0-1.apk`
- `RSOUNDS-alpha-v0.1.0-2.apk`
- `RSOUNDS-beta-v0.5.0-10.apk`
- `RSOUNDS-nightly-v0.5.1-11.apk`
- `RSOUNDS-v1.0.0-20-release.apk`

Contoh nama di atas hanya pola penamaan, bukan bukti bahwa versi tersebut sudah dibangun.

## Urutan implementasi

1. Pastikan debug APK berhasil dibangun melalui GitHub Actions.
2. Tambahkan pengujian dasar dan pemeriksaan hasil APK.
3. Siapkan konfigurasi release dan signing secara aman.
4. Tambahkan Alpha dan Beta setelah build dasar stabil.
5. Tambahkan Nightly setelah alur otomatisasi dan changelog siap.
6. Aktifkan AAB/Google Play hanya jika distribusi Play Store memang diperlukan.

## Status saat ini

- [x] Rancangan kanal ditetapkan.
- [x] Workflow CI debug tersedia.
- [ ] Build debug berhasil diverifikasi.
- [ ] APK debug artifact tersedia.
- [ ] Signing release disiapkan.
- [ ] Alpha/Beta/Nightly diotomatisasi.
- [ ] AAB disiapkan.
