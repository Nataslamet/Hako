# Hako v2.1.0

Build lokal 25 Desember 2026 21:40 WIB (perbaikan review),
lulus tes Galaxy A56 Nata 25 Desember 2026 22:11 WIB
("ok aman semua"). Package tetap `com.nata.scraper`
dan keystore sama, jadi v2.1.0 menimpa instalasi lama dan
riwayat/pengaturan tetap terbaca. Tanpa
`REQUEST_INSTALL_PACKAGES`; izin dan komponen exported tidak
bertambah.

## Yang berubah

- **OkHttp 5.4.0** (Square, Apache 2.0) menggantikan
  HttpURLConnection di balik API `Http` yang sama: koneksi
  dipakai ulang (pooling), retry otomatis, header/cookie/
  Referer/User-Agent per permintaan dipertahankan persis
  (cookie sesi TikTok/IG, form POST FastDL/InDown, unduhan
  streaming + progres + batal). Update checker/installer
  ikut memakai client bersama. OkHttp 5.5.x belum dipakai
  karena butuh compileSdk 37 yang belum tersedia.
- **ExoPlayer/Media3 1.11.2** (Google, Apache 2.0)
  menggantikan MediaPlayer kartu dan VideoView layar penuh,
  lewat OkHttpDataSource dengan header preview diteruskan.
  Poster thumbnail + "Memuat preview…" sampai frame pertama
  tampil, ketuk jeda/putar (termasuk jeda pra-frame),
  buffering spinner, error/timeout kembali ke poster,
  berhenti bersih di semua transisi — perilaku yang lulus
  tes A56 di v2.0.1 dipertahankan. Tambahan nyata: video
  HLS (.m3u8/.ts Reddit) kini bisa dipreview.
- Ikut terbawa dari v2.0.2 (belum dirilis): username di nama
  file story IG dan changelog dalam aplikasi (kini 37 entri
  sampai v1.0, v2.1.0 di teratas).
- Ukuran APK naik dari 202.336 byte (v2.0.2) ke 1.141.206
  byte karena dua library resmi; R8 shrink dipakai, tanpa
  obfuscate supaya crash log terbaca. Dependensi terkunci
  di `deps.lock` (SHA-256), diunduh build.sh dari Maven
  Central/Google Maven, binary tidak masuk repo.

- Perbaikan review terpisah di build yang sama: preview
  layar penuh mengikuti rasio video (tidak melar), preview
  kartu berhenti saat analisis/unduhan baru, Batal bekerja
  sejak fase connect/redirect, aset PublicSuffixDatabase
  OkHttp tidak dikemas (hemat kuota; cookie jar Hako
  sendiri). Cookie sesi ke CDN unduhan sengaja tetap
  dikirim (terbukti dibutuhkan, 403 tanpa cookie).

## Bukti tes

- Galaxy A56 Nata, 25 Desember 2026 22:11 WIB: "ok aman
  semua" — preview ExoPlayer, jaringan OkHttp, username
  story, dan changelog dalam aplikasi lulus.

- Semua tes JVM hijau: ChangelogTest 178, LibraryTest 33
  (baru: header/cookie/redirect/HLS), PreviewStateTest 69,
  InstagramStoryUsernameTest 26, ProfileUsernameTest 49,
  ProfileThumbTest 26, InstagramGroupTest 18,
  PreviewThumbTest 15, RebrandTest 9, PrivacyModeTest 6.
- `./build.sh` hijau, `verify-apk.sh` lulus (badging
  com.nata.scraper 2.1.0/code 38, zipalign, resources.arsc
  Stored, tanda tangan v2/v3).
- Audit dex: OkHttpClient, ExoPlayer, HlsMediaSource,
  OkHttpDataSource ada; tidak ada WAKE_LOCK/provider
  startup baru.

## File

- `Hako-v2.1.0.apk` — universal (semua arsitektur CPU),
  Android 8 ke atas, 1.141.206 byte (±1,2 MB), SHA-256
  `0430d1fd4b2be68b6f2cc20e7487cc53fd0c3d31b70d355d377f20c43a8e9c95`.
