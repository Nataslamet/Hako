# Hako v2.0.1

Perbaikan preview video di kartu hasil (laporan Nata dari Galaxy
A56, 25 Desember 2026 14:34 WIB), selesai dibangun 14:45 WIB.
versionCode 36. Package tetap `com.nata.scraper` atas keputusan
Nata (ganti package = aplikasi baru + riwayat kosong), keystore
sama: menimpa instalasi v2.0.0, riwayat/pengaturan tetap.
Build lokal untuk tes A56 dulu; belum push/release GitHub.

## Bug

Hasil TikTok via TikWM, opsi Video MP4 HD terpilih, preview di
kartu (tanpa layar penuh) tampil kotak hitam polos besar di
bawah chip pilihan. Layar penuh normal. Penyebab: preview kartu
lama memakai VideoView (SurfaceView) di dalam kartu/ScrollView
dengan background hitam dan tanpa poster/indikator memuat, jadi
selama frame pertama belum tampil (buffering server/koneksi)
yang terlihat hanya hitam polos tanpa penjelasan.

## Yang berubah

- Preview kartu diganti TextureView + MediaPlayer (cocok di
  dalam kartu scroll, sudut membulat, lebar penuh kartu, rasio
  video utuh fit-center, tinggi dibatasi 200-520dp).
- Selama memuat tampil poster thumbnail opsi/hasil +
  spinner + teks "Memuat preview…". Poster hilang hanya
  setelah frame pertama benar-benar tampil
  (MEDIA_INFO_VIDEO_RENDERING_START), bukan sekadar onPrepared.
  State murni di `PreviewState.java`, dites JVM.
- Ketuk area preview: jeda/putar dengan label jelas. Buffering
  di tengah menampilkan spinner di atas frame terakhir.
  Selesai/error/timeout 25 detik tanpa frame: kembali ke
  poster dengan pesan + ajakan coba lagi / Layar penuh /
  Unduh, tidak hitam menggantung.
- Berhenti bersih (MediaPlayer + Surface dilepas, tidak ada
  audio bocor): ganti opsi, hasil analisis baru, analisis/
  unduhan mulai, pindah tab, buka layar penuh,
  activity pause/destroy, surface texture hancur.
- Review terpisah sebelum pengiriman menemukan jeda sebelum
  frame pertama bisa membuat poster+spinner menggantung di
  atas video yang jalan; diperbaiki di build yang sama
  (frame saat PAUSED tercatat, onPrepared tidak start()
  saat dijeda, timeout tidak menghitung masa jeda, error
  basi dari player lama diabaikan).
- Header preview (Referer/User-Agent/Cookie) dan jalur layar
  penuh/foto tidak berubah. Tanpa `REQUEST_INSTALL_PACKAGES`.

## Terbukti di komputer

- Tes JVM hijau semua: PreviewThumb 15/15, ProfileThumb 26,
  ProfileUsername 49, PrivacyMode 6, InstagramGroup 18,
  RebrandTest 9, PreviewStateTest 61/61 (poster tetap tampil
  setelah onPrepared, hilang hanya setelah frame pertama;
  buffering/jeda/selesai/error/timeout/event basi; jeda
  sebelum frame pertama: frame saat PAUSED tercatat tanpa
  membatalkan jeda, poster pra-frame tetap, timeout tidak
  menghitung masa jeda; tinggi rasio dibatasi). Tes urutan
  jeda-pra-frame sempat merah sebelum perbaikan review.
- Build `./build.sh` hijau; `verify-apk.sh` lulus semua
  (apksigner v2/v3, badging Hako 2.0.1/code 36 package
  com.nata.scraper, label Hako, zipalign, resources.arsc
  Stored, tanpa REQUEST_INSTALL_PACKAGES). Sertifikat sama
  dengan v2.0.0.
- APK 198.240 byte (±194 KB), universal, minSdk 26 targetSdk
  34, SHA-256
  `254477c41d711c5c25b9f0e5f9df2f0c750bf4650511e8327f353f970150e77e`.

## Belum terbukti di HP

Checklist Galaxy A56: install menimpa v2.0.0 (riwayat tetap);
analisis TikTok, ketuk "Preview pilihan ini" — poster +
"Memuat preview…" tampil, lalu video benar-benar tampil di
kartu (bukan hitam); ketuk area preview jeda/putar, termasuk
jeda saat masih "Memuat preview…" lalu putar lagi (poster
tidak menggantung); ganti opsi
saat preview jalan (suara berhenti); buka Layar penuh dari
preview kartu; unduh 1 file seperti biasa.
