# Kebijakan Keamanan Hako

Terakhir diperbarui: 22 Desember 2026 (v2.0.0)

## Melaporkan kerentanan

Buka issue di <https://github.com/Nataslamet/Hako/issues>
dengan label keamanan, atau hubungi pemilik repo lewat GitHub.
Sertakan versi aplikasi, versi Android, langkah reproduksi, dan
log dari tombol Salin log bila relevan (periksa dulu isinya —
jangan tempel link pribadi yang tidak perlu).

Proyek ini dikerjakan satu orang dibantu AI, jadi tidak ada janji
waktu respons formal; laporan keamanan diprioritaskan di atas
fitur baru.

## Versi yang didukung

Hanya rilis terbaru di
<https://github.com/Nataslamet/Hako/releases> yang menerima
perbaikan keamanan. Update selalu bisa menimpa versi lama karena
ditandatangani keystore yang sama.

## Verifikasi APK

Setiap rilis resmi mencantumkan SHA-256 file APK di catatan
rilisnya. Fingerprint sertifikat penandatangan (SHA-256) yang sah:

```
43:b1:06:1f:15:d1:21:16:85:1e:36:89:d1:84:a7:e2:29:93:c9:fa:f6:00:98:d7:32:c3:4f:a1:45:bb:2b:b0
```

APK dengan fingerprint lain bukan rilis resmi, walau namanya sama.
Jangan install APK Hako dari sumber selain GitHub Releases
repo ini.

## Catatan desain yang disengaja

- **Tanpa `REQUEST_INSTALL_PACKAGES`** sejak v1.6.3: izin itu
  memicu Play Protect memblokir aplikasi sebagai berbahaya di
  Galaxy A56. Update di dalam aplikasi menyalin APK terverifikasi
  ke folder Download dan kamu install dari aplikasi Unduhan/File
  HP.
- **Tanpa dependensi eksternal**: hanya framework Android +
  `org.json` bawaan, jadi permukaan rantai pasok kecil. Build
  manual (aapt2 + javac + d8) dan project Gradle disertakan.
- **`allowBackup="false"`** sejak v2.0.0: riwayat unduhan/link,
  link jadwal, dan pengaturan tidak ikut backup cloud/transfer
  perangkat.
- **Cadangan pihak ketiga bisa dimatikan** di Pengaturan; saat
  nyala, link + IP terkirim ke layanan yang kepakai dan hasilnya
  dilabeli. Lihat [PRIVACY.md](PRIVACY.md).
- Keystore dan password penandatangan tidak pernah masuk repo.
