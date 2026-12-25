# Hako v2.0.2

Build lokal 2026-12-25 20:29 WIB (username story 20:26, changelog dalam aplikasi digabung 20:29), versionName 2.0.2,
versionCode 37. Package tetap `com.nata.scraper`, keystore sama,
tanpa `REQUEST_INSTALL_PACKAGES`. **Belum push/release** —
menunggu tes Galaxy A56 Nata.

## Perbaikan

- Nama file unduhan story Instagram sekarang memuat username:
  `username_Story_Hako.mp4`. Sebelumnya story yang jatuh ke
  jalur cadangan FastDL/InDown/Cobalt menghasilkan
  `Instagram (beta)_Hako.mp4` tanpa username (screenshot
  Galaxy A56 Nata 25 Des 2026 20:23 WIB), karena layanan
  pihak ketiga itu tidak mengisi username/judul hasil dan
  DownloadManager memakai nama platform sebagai judul.
- Username diambil dari URL yang memuatnya secara pasti:
  `instagram.com/stories/<username>/<id>/` dan pola
  `/<username>/reel|reels|p|tv/...`. URL `/p/<code>/` tanpa
  username tidak ditebak; kata cadangan IG (stories,
  highlights, explore, accounts, dll) ditolak.
- Dipasang di semua jalur IG: langsung (`Scrapers.instagram`)
  dan rantai cadangan (`ThirdParty.instagramChain`, mencakup
  FastDL/InDown/Cobalt). Username/judul yang sudah terisi dari
  halaman/layanan tidak ditimpa; judul "Story" hanya untuk
  story tanpa judul.
- Helper murni baru `InstagramUrl.java`
  (`usernameFromUrl`/`isStoryUrl`/`enrich`).
- **Changelog di dalam aplikasi** (permintaan Nata 25 Des
  20:27 WIB, digabung ke build v2.0.2 yang sama supaya tidak
  install dua kali): Pengaturan → Tentang & Bantuan →
  tombol Changelog membuka daftar versi terbaru sampai awal
  rilis v1.0 (36 entri, 1-3 poin per versi, diringkas dari
  CHANGELOG-v*.md + riwayat versi; v1.9.0 lokal dilabeli
  tidak dirilis), versi berjalan ditandai "(versi ini)".
  Data konstanta `Changelog.java`, tanpa jaringan.

## Terbukti di komputer

- Tes baru `InstagramStoryUsernameTest` 26/26 (merah dulu
  sebelum helper dibuat): story username bertitik
  `jkt48.delynn` → nama file `jkt48.delynn_Story_Hako`, pola
  reel/postingan ber-username, kata cadangan ditolak, URL
  bukan story tidak berubah, enrich tidak menimpa
  username/judul lama.
- Tes baru `ChangelogTest` 171 cek (merah dulu sebelum
  `Changelog.java` dibuat): 36 entri v2.0.2 sampai v1.0,
  urutan terbaru ke lama, tanda "(versi ini)" hanya untuk
  versi berjalan.
- Semua tes JVM hijau: PreviewThumb 15/15, ProfileThumb 26,
  ProfileUsername 49, PrivacyMode 6, InstagramGroup 18,
  PreviewState 61/61, Rebrand 9, InstagramStoryUsername 26,
  Changelog 171.
- `./build.sh` hijau; `verify-apk.sh` semua lulus (apksigner
  v2/v3, badging `com.nata.scraper` 2.0.2/code 37 label Hako,
  zipalign, resources.arsc Stored). Sertifikat identik dengan
  v2.0.1 (digest `43b1061f…bb2bb0`).

## File

- `Hako-v2.0.2.apk` — universal, Android 8 ke atas,
  202.336 byte (±198 KB), SHA-256
  `5e9e98377edff16e71da024354ddac91f7b042e6f2bce59dda6cf253e3f35cbf`.

## Checklist tes Galaxy A56

- [ ] Install menimpa v2.0.1, riwayat/pengaturan tetap.
- [ ] Unduh story IG lagi → nama file `username_Story_Hako.mp4`
      di folder Hako (bukan `Instagram (beta)_Hako.mp4`).
- [ ] Unduh reel/postingan IG biasa → nama file tetap
      `username_judul_Hako` seperti sebelumnya.
- [ ] Pengaturan → Tentang & Bantuan → Changelog: daftar
      tampil sampai v1.0, v2.0.2 tertandai "(versi ini)",
      ketuk lagi untuk menutup, scroll Pengaturan lancar.
