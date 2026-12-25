# Hako v2.1.0

Build lokal 2026-12-25 21:40 WIB (perbaikan review), versionName 2.1.0,
versionCode 38. Keputusan Nata 25 Des 21:14 WIB: "gasdah
keduanya, gas library okhttp sm exoplayer". Belum push/
release; menunggu tes Galaxy A56. Package tetap
`com.nata.scraper`, keystore sama, tanpa
`REQUEST_INSTALL_PACKAGES`, izin/exported tidak bertambah.

## Library resmi

- **OkHttp 5.4.0** (Square, Apache 2.0) di balik API `Http`
  lama: pooling, retry, header/cookie/Referer/UA persis
  (HttpHeaders murni + LibraryTest), redirect manual 8 hop
  dengan cookie per hop, form POST FastDL/InDown, unduhan
  streaming Http.Stream + progres + batal, update
  checker/installer di client bersama. Semua response
  ditutup. 5.5.1 tidak dipakai: minCompileSdk 37, platform
  tersedia maks 36.
- **ExoPlayer/Media3 1.11.2** (Google, Apache 2.0):
  preview kartu TextureView + ExoPlayer, layar penuh
  SurfaceView + ExoPlayer, OkHttpDataSource dengan
  previewHeaders, DefaultMediaSourceFactory + modul HLS,
  MIME HLS dari PreviewState.isHls. Poster/spinner/jeda
  pra-frame/timeout/error mengikuti PreviewState v2.0.1
  (onRenderedFirstFrame menggantikan
  MEDIA_INFO_VIDEO_RENDERING_START). HLS Reddit kini bisa
  dipreview; komposit/audio/POST tetap tidak.
- Dependensi 23 artefak resmi (Maven Central/Google Maven),
  SHA-1 repo cocok saat unduh, SHA-256 terkunci di
  `deps.lock`; build.sh mengunduh ke `libs/` (gitignored)
  dan memverifikasi sebelum build. R8 shrink + consumer
  rules AAR, tanpa obfuscate. Manifest library tidak
  digabung: WAKE_LOCK Media3 dan provider App Startup
  OkHttp sengaja tidak dideklarasikan (tidak dibutuhkan
  jalur yang dipakai). Aset PublicSuffixDatabase OkHttp
  sengaja TIDAK dikemas (hemat ~41 KB terkompresi): cookie
  jar Hako sendiri, topPrivateDomain/CookieJar OkHttp tidak
  pernah dipanggil. Kotlin builtins dikemas; string
  exo_download_*
  values default saja (tanpa 80+ locale).
- Ikut terbawa v2.0.2: username story IG + changelog dalam
  aplikasi (37 entri, v2.1.0 teratas).

## Perbaikan review terpisah (build yang sama)

- Preview layar penuh mengikuti rasio video
  (PreviewState.fitWithin, latar hitam di sisa ruang,
  orientasi tetap); sebelumnya SurfaceView MATCH_PARENT
  membuat video melar.
- Preview kartu berhenti saat analisis/unduhan baru dimulai
  (stopPreview di onAnalyzeClicked + onDownloadClicked
  setelah konfirmasi kuota): audio tidak bocor, bandwidth
  tidak rebutan.
- Batal unduhan membatalkan Call OkHttp sejak fase
  connect/redirect (Http.CallListener mendaftarkan call
  sebelum execute; pola sama UpdateInstaller), bukan hanya
  saat body mengalir.
- Ringan: Stream menutup response bila wrapGzip gagal;
  cuplikan error POST aman dari substring berlebih
  (HttpHeaders.errorSnippet); tombol Putar setelah ENDED
  seekTo(0) dulu; UpdateInstaller body null-check.
- Temuan cookie scoping domain SENGAJA tidak diubah:
  cookie sesi ke CDN unduhan terbukti dibutuhkan (403
  tanpa cookie); scoping berisiko mematahkan unduhan
  TikTok. Catatan terbuka di AGENTS.md proyek.

## Bukti komputer

- Tes JVM hijau: ChangelogTest 178, LibraryTest 33 (baru),
  PreviewStateTest 69, InstagramStoryUsernameTest 26,
  ProfileUsernameTest 49, ProfileThumbTest 26,
  InstagramGroupTest 18, PreviewThumbTest 15,
  RebrandTest 9, PrivacyModeTest 6.
- `./build.sh` hijau (aapt2 multi-package, javac, R8),
  `verify-apk.sh` lulus, badging com.nata.scraper
  2.1.0/code 38 minSdk 26 targetSdk 34, zipalign OK,
  resources.arsc Stored, tanda tangan v2/v3.
- Audit dex 1.513 kelas: OkHttpClient, ExoPlayer,
  HlsMediaSource, OkHttpDataSource,
  DefaultMediaSourceFactory ada.

## File

- `Hako-v2.1.0.apk` — universal, Android 8 ke atas,
  1.141.206 byte (±1,2 MB; v2.0.2 202.336 byte), SHA-256
  `0430d1fd4b2be68b6f2cc20e7487cc53fd0c3d31b70d355d377f20c43a8e9c95`.

## Checklist Galaxy A56 (belum terbukti)

- [ ] Install menimpa v2.0.1/v2.0.2, riwayat tetap ada.
- [ ] Analisis TikTok + preview kartu tampil (tidak hitam),
      jeda/putar, jeda sebelum frame pertama.
- [ ] Preview layar penuh 9:16 dan 16:9 tidak melar + seek
      + tutup, tanpa audio bocor; Putar setelah selesai
      mengulang dari awal.
- [ ] Preview kartu jalan lalu Analisis/Unduh: preview
      berhenti, audio tidak bocor.
- [ ] Batal unduhan segera setelah ditekan (fase
      connect/redirect) benar-benar berhenti.
- [ ] Analisis + unduh story IG: nama file
      `username_Story_Hako.mp4`.
- [ ] Preview HLS Reddit bila ada link contoh.
- [ ] Unduh file besar: progres jalan, batal berfungsi.
- [ ] Pengaturan → Tentang & Bantuan → Changelog tampil,
      v2.1.0 teratas "(versi ini)".
