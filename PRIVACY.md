# Kebijakan Privasi Hako

Terakhir diperbarui: 22 Desember 2026 (v2.0.0)

Hako adalah aplikasi Android open source (GPL-3.0) buatan
Nata bersama Pixel. Dokumen ini menjelaskan persis data apa yang
disentuh aplikasi, sesuai perilaku kodenya.

## Ringkasan jujur

- **Tidak ada server Hako, tidak ada akun, tidak ada iklan,
  dan tidak ada analytics/tracking oleh Hako.**
- Aplikasi tetap harus bicara ke internet untuk bekerja: link yang
  kamu analisis dibuka ke platform-nya (TikTok, Instagram, dst),
  dan file media diunduh dari server platform/CDN-nya. Platform itu
  melihat alamat IP HP kamu seperti saat kamu membuka link-nya di
  browser.
- **Pengecualian penting:** rantai cadangan pihak ketiga (default
  nyala, bisa dimatikan di Pengaturan). Kalau scraping langsung
  gagal — atau platform-nya memang hanya bisa lewat pihak ketiga —
  **link yang kamu analisis dan alamat IP HP kamu terkirim ke
  server layanan pihak ketiga** yang dipakai (daftarnya di bawah).
  Hasilnya selalu dilabeli nama layanannya di aplikasi dan log.
  Matikan saklarnya di Pengaturan kalau tidak mau; aplikasi kembali
  murni scraping langsung, dan platform yang hanya bisa lewat pihak
  ketiga akan gagal dengan pesan jujur.

## Data yang disimpan di HP (lokal, tidak dikirim ke mana pun)

- **Riwayat Download** (`history.json` di penyimpanan internal):
  judul, platform, format, waktu, lokasi/URI file, ukuran.
  Statistik unduhan diturunkan dari riwayat ini.
- **Riwayat Link** (`link-history.json`): link yang pernah
  dianalisis (berhasil/gagal), platform, judul/username, waktu.
- **Pengaturan**: tema, saklar pihak ketiga, hemat kuota, mode
  tanpa riwayat, nama folder simpan, waktu cek update terakhir,
  dan link clipboard terakhir yang pernah ditawari banner (supaya
  tidak ditawari berulang).
- **Jadwal unduh**: link yang kamu jadwalkan + jamnya, sampai
  jadwal jalan atau dibatalkan.
- **File hasil unduhan** disimpan ke galeri/folder pilihanmu
  (`Movies/Hako`, `Music/Hako`, `Pictures/Hako`,
  atau folder Downloads untuk file host) lewat MediaStore.
- **Cache sementara**: APK update yang diunduh di dalam aplikasi
  dan file sementara kompresi/ekstraksi, di cache internal.

Sejak v2.0.0 aplikasi memakai `allowBackup="false"`: data di atas
**tidak ikut backup cloud Android maupun transfer perangkat**.
Konsekuensinya, ganti HP = riwayat dan pengaturan tidak ikut
pindah. Update menimpa versi lama tidak menghapus data apa pun.

**Mode tanpa riwayat (v2.0.0, Pengaturan → Unduhan):** saat aktif,
unduhan baru tidak masuk Riwayat Download/statistik dan link yang
dianalisis tidak masuk Riwayat Link. Riwayat lama tidak dihapus,
dan file hasil unduhan tetap tersimpan seperti biasa. Banner di
Beranda menandai mode ini sedang aktif.

## Clipboard

Saat aplikasi dibuka, Hako membaca clipboard sekali untuk
menawarkan banner "Analisis link dari clipboard" bila isinya link
platform yang didukung. Tidak ada analisis otomatis diam-diam;
link hanya dianalisis bila kamu menekan tombolnya (atau memakai
widget Tempel & Analisis / Share → Hako). Link terakhir yang
ditawari disimpan lokal supaya banner yang sama tidak muncul
berulang.

## Layanan pihak ketiga (hanya bila saklarnya nyala)

Saat jalur ini dipakai, link + IP HP terkirim ke layanan yang
kepakai. Daftar per platform:

- TikTok: TikWM, FreeAPI, instance Cobalt publik `co.otomir23.me`,
  SSSTik
- Instagram: FastDL (`fastdl.to`), InDown (`indown.net`), Cobalt
  publik
- Facebook: SaveReelsFast, Cobalt publik, SnapSave
- X/Twitter: FxTwitter, Cobalt publik, TVD, Tweeload, SaveTWT
- Reddit: RapidSave
- Threads: Threadster
- Spotify: Spotisaver
- Bandcamp: BandcampDownloader
- TeraBox: Sechno
- YouTube (audio saja): YTMP3.gg / Convert1s
- Pixiv: proxy `pixiv.re` bila jalur langsung gagal

Layanan-layanan ini bukan milik Hako; kebijakan privasi
mereka berlaku untuk data yang mereka terima, dan ketersediaannya
tidak dijamin.

## Cek update

Aplikasi mengecek rilis terbaru ke GitHub
(`api.github.com/repos/Nataslamet/Hako`) paling sering sekali
sehari saat dibuka, atau saat kamu menekan Cek update. GitHub
melihat IP HP seperti kunjungan web biasa. APK update diunduh dari
GitHub Releases, diverifikasi ukuran/format/package/versinya,
disalin ke folder Download publik, lalu kamu install sendiri dari
aplikasi Unduhan/File HP. Hako tidak mendeklarasikan izin
`REQUEST_INSTALL_PACKAGES`.

## Izin Android

INTERNET dan ACCESS_NETWORK_STATE (analisis/unduh), POST_NOTIFICATIONS
(notifikasi progres), FOREGROUND_SERVICE + FOREGROUND_SERVICE_DATA_SYNC
(unduhan lanjut di latar), RECEIVE_BOOT_COMPLETED (pasang ulang
jadwal setelah restart), WRITE_EXTERNAL_STORAGE hanya Android lama
(API ≤ 28). Tidak ada izin lokasi, kamera, mikrofon, kontak, atau
akses semua file.

## Log diagnostik

Tombol Salin log menyalin log teknis (platform, URL tersensor,
tahap gagal, status HTTP) ke clipboard **hanya saat kamu menekannya**,
supaya bisa kamu tempel ke laporan bug. Periksa isinya sebelum
membagikan.

## Perubahan dokumen ini

Perubahan perilaku privasi dicatat di changelog rilis dan dokumen
ini diperbarui. Pertanyaan: buka issue di
<https://github.com/Nataslamet/Hako/issues>.
