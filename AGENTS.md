# AGENTS.md — Hako (dulu NataScrape)

Baca juga `~/AGENTS.md` dan skill `coding-workflow-nata` +
`android_apk_build` sebelum mengubah proyek ini.

## Tujuan

Downloader Android berbasis scraping langsung di HP (tempel/share
link, baca halaman platform, unduh media aslinya), terinspirasi Mori
tapi orisinal. Scraping langsung dicoba dulu; rantai cadangan pihak
ketiga berlabel jelas dan bisa dimatikan. Untuk video YouTube pakai
NataDL; Hako hanya audio YouTube via pihak ketiga.

- Package: `com.nata.scraper`, minSdk 26, targetSdk 34, Java.
- Library resmi sejak v2.1.0 (Apache 2.0): OkHttp 5.4.0
  (Square; 5.5.x butuh compileSdk 37) + Media3/ExoPlayer
  1.11.2 (Google). Artefak terkunci SHA-256 di `deps.lock`,
  diunduh build.sh dari Maven Central/Google Maven ke
  `libs/` (gitignored, binary tidak masuk repo). Update
  dependensi: cek minSdk/minCompileSdk AAR dulu, verifikasi
  checksum repo resmi, perbarui deps.lock + Gradle +
  dokumen, build + tes + audit dex. Manifest library jangan
  digabung membabi buta: WAKE_LOCK Media3 dan provider App
  Startup OkHttp sengaja tidak dideklarasikan.
- Versi terakhir diketahui: **Hako v2.1.0** (versionCode 38,
  OkHttp + ExoPlayer/HLS, build lokal 2026-12-25 21:40 WIB (perbaikan review),
  1.141.206 byte, lulus tes Galaxy A56 Nata 2026-12-25
  22:11 WIB ("ok aman semua"), dirilis atas izin Nata;
  membawa v2.0.2 username story IG + changelog dalam
  aplikasi; di atas
  v2.0.1 perbaikan preview kartu hitam yang lulus tes A56
  dan dirilis 25 Des 15:00 WIB; di atas v2.0.0
  rebrand dari NataScrape 2026-12-25: nama/logo/palet tanpa ungu,
  akhiran file `_Hako`, folder default `Hako`, update checker ke
  repo baru Nataslamet/Hako; repo lama Nataslamet/NataScrape
  tetap arsip, jangan dihapus/diubah. Package/keystore sama.
  v1.9.1 dirilis di repo lama dan dites Nata di A56 sebelum
  rebrand.) Cek changelog terbaru sebelum mengutip status.
- Build: `./build.sh` (manual; Gradle tidak jalan di VM ini).
- Verifikasi APK: `~/workspace/tools/verify-apk.sh Hako-v<versi>.apk`.

## Batas keras

- **Tanpa `REQUEST_INSTALL_PACKAGES`.** Di v1.6.2 izin itu memicu
  Play Protect memblokir aplikasi di A56; v1.6.3 tanpa izin itu
  terinstal aman. Update dalam aplikasi: APK terverifikasi disalin
  ke Download publik dan Downloads/Files dibuka untuk tap-install.
- Jangan pernah meninggalkan dua halaman terlihat dalam transisi
  (bug fatal v1.8.1). Satu halaman terpasang, halaman lama langsung
  disembunyikan.
- Kompresi opsional dan tidak destruktif: file terpisah, tidak pernah
  otomatis mengganti aslinya.
- Fallback pihak ketiga: label layanan yang menangani hasil di UI
  dan log, ada saklar mematikan, dan jujur bahwa link dikirim ke
  layanan itu. Validasi hasil (tipe media/durasi/ukuran) sebelum
  ditawarkan sebagai unduhan.
- Jumlah platform/fitur di chat/README/changelog dihitung dari
  registry kode, bukan dari ingatan.
- Batas jujur yang tidak boleh dijanjikan: live photo TikTok asli,
  foto+lagu IG jadi video (belum diimplementasikan).
- Ikon outline bersih ala Mori/YTDLnis, bukan ikon emoji/AI-looking.
- Tanpa padding ukuran APK. Keystore sama; password tidak pernah
  ditampilkan/dicatat.
- Jangan push/release GitHub tanpa izin eksplisit Nata untuk
  Hako.
- Changelog dalam aplikasi (`Changelog.java`, Pengaturan →
  Tentang & Bantuan, sejak v2.0.2 atas permintaan Nata):
  tiap versi baru WAJIB menambah satu entri di urutan
  teratas (versi, tanggal, 1-3 poin jujur) bersamaan dengan
  CHANGELOG-v*.md; versi lokal tidak dirilis dilabeli apa
  adanya.
- Keputusan sadar v2.1.0 (temuan review, catatan terbuka):
  cookie sesi analisis dikirim juga ke CDN unduhan tanpa
  scoping domain — terbukti dibutuhkan (CDN TikTok 403
  tanpa cookie), scoping berisiko mematahkan unduhan.
  Jangan diubah tanpa bukti unduhan tetap jalan per
  platform. Konsekuensi: aset PublicSuffixDatabase OkHttp
  tidak dikemas (cookie jar sendiri, topPrivateDomain
  tidak dipanggil); kembalikan aset itu bila scoping
  domain OkHttp suatu saat dipakai.
- Pelajaran v2.0.1: preview video di kartu jangan VideoView/
  SurfaceView polos di dalam kartu scroll — tampil hitam polos
  selama frame pertama belum tampil (laporan A56 25 Des 14:34).
  Pakai TextureView + poster thumbnail + spinner (mesin
  sejak v2.1.0 ExoPlayer/Media3 + OkHttpDataSource berheader
  previewHeaders, HLS ikut bisa); poster hilang hanya setelah
  frame pertama benar-benar tampil (onRenderedFirstFrame),
  bukan STATE_READY/onPrepared. State
  murni di PreviewState + tes JVM. Jeda sebelum frame pertama
  (review v2.0.1): onFirstFrame saat PAUSED harus mencatat
  frame tanpa membatalkan jeda, poster PAUSED pra-frame tetap
  tampil, onPrepared tidak boleh start() saat PAUSED, dan
  timeout frame pertama tidak menghitung masa jeda (jeda
  mencabut, resume memasang ulang) — kalau tidak, poster+
  spinner menggantung di atas video yang jalan. Catatan
  terbuka preview kartu (belum dikerjakan, jangan ditumpuk
  tanpa tes A56): poster kosong hanya latar tema+spinner;
  buffering di tengah tanpa timeout; ketuk saat LOADING tidak
  menjeda; rotasi saat preview jalan; label aksesibilitas
  area preview; poster bergantung penuh pada
  onRenderedFirstFrame (codec/server yang tidak mengirimnya
  akan kena timeout 25 detik). Package tetap
  `com.nata.scraper` atas keputusan Nata 25 Des 2026 setelah
  tahu ganti package = aplikasi baru + riwayat kosong; jangan
  ganti package tanpa keputusan baru + rencana migrasi.
- Pelajaran v2.0.2: jalur cadangan IG (FastDL/InDown/Cobalt)
  tidak mengisi username/judul hasil, jadi unduhan story
  tersimpan "Instagram (beta)_Hako.mp4" tanpa username
  (laporan A56 25 Des 20:23). Username wajib diambil dari URL
  yang memuatnya secara pasti (`/stories/<username>/...`,
  `/<username>/reel|p/...`) lewat `InstagramUrl.enrich` di
  jalur langsung DAN `ThirdParty.instagramChain`; story tanpa
  judul diberi judul "Story" (nama file
  `username_Story_Hako`). Jangan menebak username dari
  `/p/<code>/`, kata cadangan IG ditolak, dan enrich tidak
  boleh menimpa username/judul yang sudah terisi.
- Pelajaran v1.8.6: setiap opsi hasil harus punya jalur preview
  sendiri (`previewImageUrl`); opsi Thumbnail/Video FastDL yang
  tanpa thumbnailUrl membuat preview kartu jatuh ke foto pertama
  walau layar penuh benar. Pairing <img> global ke Foto hanya
  aman di carousel murni.
- Pelajaran v1.8.4→v1.8.5: parser thumbnail layanan pihak ketiga
  jangan hanya membaca `src="..."` — FastDL/InDown bisa memakai
  `data-src`/`srcset`/kutip tunggal/URL relatif, dan kegagalan
  thumbnail jangan ditandai permanen untuk seluruh dialog.
  Verifikasi thumbnail per platform/layanan (fixture varian +
  log teredaksi host/status/content-type), bukan hanya "parser
  mengembalikan URL".

## Checklist tes Galaxy A56 (tiap versi)

- [ ] Install menimpa, riwayat/pengaturan lama tetap.
- [ ] Unduh dari 2-3 platform utama; nama file dan galeri benar.
- [ ] Tema terang/gelap dan transisi halaman tidak tumpang tindih.
- [ ] Fitur baru versi ini sesuai changelog.
- [ ] Bila crash/gagal: kirim log diagnostik sebelum perbaikan.
