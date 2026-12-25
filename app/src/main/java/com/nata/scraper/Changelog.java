package com.nata.scraper;

/**
 * Changelog dalam aplikasi (permintaan Nata 25 Des 2026):
 * Pengaturan -> Tentang & Bantuan -> Changelog.
 *
 * Data konstanta teks, tanpa jaringan. Entri terbaru di urutan
 * teratas; tiap rilis baru WAJIB menambah satu entri di sini
 * (lihat AGENTS.md proyek). Isi diringkas dari CHANGELOG-v*.md
 * dan riwayat versi; versi lokal yang tidak dirilis diberi
 * label jujur. Nama lama NataScrape dipertahankan untuk versi
 * sebelum rebrand v2.0.0.
 */
public final class Changelog {

    public static final class Entry {
        public final String version;
        public final String date;
        public final String[] points;

        Entry(String version, String date, String... points) {
            this.version = version;
            this.date = date;
            this.points = points;
        }
    }

    private static final Entry[] ENTRIES = {
        new Entry("2.1.0", "25 Des 2026",
            "Jaringan diganti library resmi OkHttp (Square): koneksi dipakai ulang dan retry otomatis, analisis/unduhan lebih stabil.",
            "Preview video diganti ExoPlayer/Media3 (Google): buffering lebih halus, video HLS (.m3u8/.ts Reddit) kini bisa dipreview di kartu dan layar penuh.",
            "Ukuran APK naik dari ±198 KB ke ±1,2 MB karena dua library resmi itu; package dan riwayat tetap sama."),
        new Entry("2.0.2", "25 Des 2026",
            "Nama file story Instagram sekarang memuat username: username_Story_Hako.mp4, termasuk lewat jalur cadangan FastDL/InDown/Cobalt.",
            "Changelog ditambahkan di dalam aplikasi (Pengaturan → Tentang & Bantuan), dari rilis terbaru sampai awal rilis v1.0."),
        new Entry("2.0.1", "25 Des 2026",
            "Preview video di kartu hasil tidak hitam polos lagi: poster thumbnail + indikator memuat tampil sampai frame pertama benar-benar muncul.",
            "Ketuk area preview untuk jeda/putar; error/timeout kembali ke poster dengan pesan jelas."),
        new Entry("2.0.0", "25 Des 2026",
            "Rebrand NataScrape menjadi Hako: nama, logo garis bertumpuk membentuk kotak, palet charcoal/cream/teal tanpa ungu.",
            "Akhiran file _Hako dan folder simpan default Hako; riwayat lama tetap terbaca, repo GitHub baru Nataslamet/Hako."),
        new Entry("1.9.1", "25 Des 2026",
            "Grid Platform 4 kolom dengan ikon platform asli yang digambar sendiri; judul grid bukan \"Didukung dari\" lagi.",
            "Hasil Instagram dipisah section Foto & thumbnail dan Video; label watermark TikTok jujur per jalur."),
        new Entry("1.9.0", "25 Des 2026 (lokal, tidak dirilis)",
            "UI Material You: thumbnail hasil lebih besar, pilihan kualitas jadi chip, grid platform 3 kolom."),
        new Entry("1.8.6", "25 Des 2026",
            "Preview kartu mengikuti pilihan Foto/Thumbnail/Video yang diketuk, tidak lagi jatuh ke foto pertama."),
        new Entry("1.8.5", "25 Des 2026",
            "Thumbnail grid profil Instagram diperbaiki: varian URL FastDL/InDown lebih banyak dikenali dan kegagalan tidak permanen."),
        new Entry("1.8.4", "25 Des 2026",
            "Dialog profil jadi pratinjau grid 3 kolom: ketuk untuk centang berurutan, tekan lama untuk pratinjau besar.",
            "Username polos dan link profil tanpa skema diterima, dengan pilihan Instagram/TikTok yang diingat."),
        new Entry("1.8.3", "22 Des 2026",
            "Mode tanpa riwayat: unduhan dan link baru tidak masuk riwayat/statistik selama saklar nyala.",
            "Data aplikasi tidak lagi ikut backup cloud Android (allowBackup=false); dokumen privasi/keamanan ditambahkan."),
        new Entry("1.8.2", "20 Des 2026",
            "Perbaikan bug fatal transisi: halaman lama langsung disembunyikan, tidak ada teks tumpang tindih/ghosting.",
            "Tombol tema Beranda dan radio tema Pengaturan kembali normal."),
        new Entry("1.8.1", "20 Des 2026",
            "Tombol ganti tema terang/gelap langsung di header Beranda.",
            "Animasi tab dan preview lebih halus (rilis ini yang memicu bug transisi, diperbaiki di v1.8.2)."),
        new Entry("1.8.0", "20 Des 2026",
            "Animasi tab, kartu hasil, tombol, dan centang selesai unduh; shimmer saat analisis.",
            "Riwayat bisa dicari/difilter/diurutkan dengan statistik unduhan; peringatan hemat kuota di atas 50 MB."),
        new Entry("1.7.1", "19 Des 2026",
            "Update dalam aplikasi lewat folder Download: APK terverifikasi disalin ke Download lalu dibuka untuk tap-install."),
        new Entry("1.7.0", "19 Des 2026",
            "Tema Terang/Gelap/Ikuti sistem, banner clipboard, unduh dari profil TikTok/Instagram dengan centang pilihan.",
            "Jadwal unduh malam, ekstrak audio batch dari riwayat, widget Tempel & Analisis di layar utama."),
        new Entry("1.6.4", "19 Des 2026",
            "Preview lebih besar mengikuti rasio; layar penuh video dengan jeda/geser dan foto bisa pinch-zoom."),
        new Entry("1.6.3", "19 Des 2026",
            "Izin install paket dicabut karena memicu blokir Play Protect; update tetap bisa dari dalam aplikasi."),
        new Entry("1.6.2", "19 Des 2026",
            "Update diunduh di dalam aplikasi dengan progres/batal dan diverifikasi sebelum dipasang.",
            "Ikon outline bersih ala Mori/YTDLnis menggantikan ikon emoji."),
        new Entry("1.6.1", "19 Des 2026",
            "Cek update tidak menggantung lagi: batas 15 detik dan hasil tampil di samping tombolnya."),
        new Entry("1.6.0", "19 Des 2026",
            "UI baru ala Mori + YTDLnis: navigasi bawah Beranda/Riwayat/Pengaturan dan grid 21 platform."),
        new Entry("1.5.0", "19 Des 2026",
            "Preview media sebelum unduh.",
            "Kompresi video opsional 720p/480p sebagai file terpisah, file asli tetap utuh (tidak pernah otomatis).",
            "Ikon dan tampilan diperbarui."),
        new Entry("1.4.0", "18 Des 2026",
            "14 platform baru (total 21): Threads, Spotify, Bandcamp, Bilibili, Douyin, RedNote, Pixiv, TeraBox, MediaFire, Sfile, Pixeldrain, Catbox, Google Drive, audio YouTube.",
            "Jalur cadangan tambahan untuk TikTok, Facebook, X, dan Reddit."),
        new Entry("1.3.0", "18 Des 2026",
            "Antrean multi-link, cek update GitHub dalam aplikasi, tombol bagikan hasil.",
            "Nama folder simpan bisa diganti; ekstrak audio M4A untuk Instagram/Facebook/X."),
        new Entry("1.2.0", "18 Des 2026",
            "Kredit pembuat di dalam aplikasi dan tautan GitHub yang bisa diketuk."),
        new Entry("1.1.9", "18 Des 2026",
            "Format nama file unduhan username_judul_NataScrape, termasuk nomor urut untuk carousel."),
        new Entry("1.1.8", "18 Des 2026",
            "Nama file diawali username; Riwayat Link ditambahkan di atas Riwayat Download.",
            "Tombol Analisis memberi umpan balik sentuh dan status menganalisis."),
        new Entry("1.1.7", "18 Des 2026",
            "Penyempurnaan komposit foto live TikTok (foto + audio/slideshow) di HP."),
        new Entry("1.1.6", "18 Des 2026",
            "Komposit foto + audio tidak macet lagi: progres/encoder diperbaiki dan ada batas waktu 20 detik."),
        new Entry("1.1.5", "18 Des 2026",
            "Post foto live TikTok: MP4 hitam berisi audio saja disembunyikan, diganti komposit foto + audio berlabel jujur."),
        new Entry("1.1.4", "18 Des 2026",
            "Carousel Instagram bisa diunduh semua fotonya sekaligus; story dan post foto terkonfirmasi jalan."),
        new Entry("1.1.3", "18 Des 2026",
            "Jalur cadangan Instagram FastDL → InDown → Cobalt, seperti yang dipakai Mori."),
        new Entry("1.1.2", "18 Des 2026",
            "Perbaikan header jalur cadangan Cobalt untuk reel Instagram."),
        new Entry("1.1.1", "18 Des 2026",
            "Rantai cadangan pihak ketiga untuk TikTok, Instagram, Facebook, dan X, berlabel jelas.",
            "Unduhan langsung TikTok tidak 403 lagi (cookie sesi ikut dikirim)."),
        new Entry("1.1.0", "18 Des 2026",
            "Scraping langsung dicoba dulu, lalu cadangan TikWM khusus TikTok dengan saklar di layar utama."),
        new Entry("1.0.2", "18 Des 2026",
            "Link pendek vt.tiktok.com jalan: parser halaman mobile TikTok dan label kualitas diperbaiki."),
        new Entry("1.0.1", "18 Des 2026",
            "Cadangan 7 strategi saat TikTok memberi halaman tantangan, lengkap dengan log yang bisa disalin."),
        new Entry("1.0", "18 Des 2026",
            "Rilis pertama NataScrape: downloader scraping langsung di HP, tempel/share link lalu unduh media aslinya.",
            "TikTok, X, Facebook publik, Pinterest, Reddit, SoundCloud; Instagram beta. Tanpa login, ukuran ±53 KB."),
    };

    private Changelog() {
    }

    public static Entry[] entries() {
        return ENTRIES.clone();
    }

    /** Teks changelog siap tampil; versi berjalan ditandai. */
    public static String format(String currentVersion) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ENTRIES.length; i++) {
            Entry e = ENTRIES[i];
            if (i > 0) sb.append("\n\n");
            sb.append("v").append(e.version)
                    .append(" — ").append(e.date);
            if (currentVersion != null
                    && currentVersion.equals(e.version)) {
                sb.append(" (versi ini)");
            }
            for (String point : e.points) {
                sb.append("\n• ").append(point);
            }
        }
        return sb.toString();
    }
}
