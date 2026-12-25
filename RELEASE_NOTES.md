# Hako v2.0.1

Perbaikan preview video di kartu hasil: sebelumnya preview di
kartu (tanpa layar penuh) bisa tampil kotak hitam polos selama
memuat, seperti yang ditemukan di Galaxy A56 pada v2.0.0.
Package dan keystore tidak berubah, jadi v2.0.1 menimpa
instalasi lama dan riwayat/pengaturan tetap terbaca.

## Yang berubah

- Preview kartu memakai TextureView + MediaPlayer dengan
  poster thumbnail dan indikator "Memuat preview…" sampai
  frame pertama benar-benar tampil.
- Ketuk area preview untuk jeda/putar; buffering menampilkan
  spinner; selesai/error/timeout kembali ke poster dengan
  pesan jelas, tidak hitam menggantung.
- Preview berhenti bersih saat ganti opsi, analisis/unduhan
  mulai, pindah tab, atau buka layar penuh (tidak ada audio
  bocor). Jalur layar penuh dan foto tidak berubah.
- Package tetap `com.nata.scraper` atas keputusan pemilik
  aplikasi (ganti package berarti aplikasi baru dan riwayat
  kosong).

## Catatan jujur

- Build lokal untuk tes Galaxy A56 dulu; belum tentu terbit
  sebagai Release sampai tes perangkat lulus.
- Tanpa izin `REQUEST_INSTALL_PACKAGES`; update lewat folder
  Download. Kontributor dan kredit scrapr (MIT) dipertahankan
  di README.

## File

- `Hako-v2.0.1.apk` — universal (semua arsitektur CPU), Android
  8 ke atas, 198.240 byte (±194 KB), SHA-256
  `254477c41d711c5c25b9f0e5f9df2f0c750bf4650511e8327f353f970150e77e`,
  keystore sama, menimpa instalasi lama tanpa uninstall.
