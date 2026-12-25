# Hako v2.0.0

Rebrand dari NataScrape (keputusan Nata 25 Desember 2026), selesai
14:15 WIB. versionCode 35. Repo baru Nataslamet/Hako; repo lama
Nataslamet/NataScrape tetap ada sebagai arsip, tidak dihapus/diubah.
Package `com.nata.scraper` dan keystore sama: menimpa instalasi
lama, riwayat/pengaturan tetap terbaca.

## Yang berubah

- Nama aplikasi, header, footer kredit ("Dibuat oleh Nata
  (Nataslamet) bersama Pixel"), widget, notifikasi, log, dan
  pesan error menjadi **Hako** (bahasa Jepang: kotak).
- Logo/ikon adaptif baru orisinal: garis horizontal bertumpuk
  membentuk kotak (pilihan Nata nomor 7 dari sheet elegan),
  charcoal di atas cream; ikon monokrom ikut.
- Palet UI charcoal/cream/teal gelap, **tanpa ungu** (ikon brand
  platform tetap warna aslinya); aksen
  dinamis wallpaper dimatikan supaya ungu wallpaper tidak masuk.
- Akhiran nama file hasil unduhan `_Hako`; folder simpan default
  `Hako`. Folder default lama `NataScrape` dimigrasi ke `Hako`;
  folder kustom dipertahankan. File lama tidak dipindah/dihapus,
  riwayat lama tetap terbaca.
- Update checker + link GitHub menunjuk repo baru
  `Nataslamet/Hako`; aset update `Hako-vX.Y.Z.apk`.
- Semua fungsi dipertahankan (21 platform, kelompok IG, label
  watermark, preview mengikuti pilihan, tema, riwayat, widget,
  jadwal, update lewat folder Download). Tanpa
  `REQUEST_INSTALL_PACKAGES`.

## Terbukti di komputer

- Tes JVM hijau: PreviewThumb 15/15, ProfileThumb 26,
  ProfileUsername 49, PrivacyMode 6, InstagramGroup 18,
  RebrandTest 9 cek (akhiran _Hako, migrasi folder, kustom awet).
- Build `./build.sh` hijau; `verify-apk.sh` lulus semua
  (apksigner v2/v3, badging Hako 2.0.0/code 35 package
  com.nata.scraper, zipalign, resources.arsc Stored).
- APK 194.144 byte (±190 KB), universal, minSdk 26 targetSdk 34,
  SHA-256 `1424620ab7c986846cc58228ae40d9d17427c298bd9251d3f6d9dddb1d7816f0`.

## Belum terbukti di HP

Checklist Galaxy A56: install menimpa NataScrape (label+ikon Hako
di launcher, riwayat/pengaturan lama tetap); tema terang/gelap
tanpa ungu; unduh 1 file (nama `_Hako`, folder `Hako`); widget +
notifikasi bernama Hako; cek update menunjuk repo Hako.
