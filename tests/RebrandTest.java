package com.nata.scraper;

/**
 * Tes JVM rebrand Hako v2.0.0: akhiran file _Hako, folder default
 * Hako, migrasi folder default lama NataScrape, folder kustom awet.
 * Jalankan bersama java + Models.java (android.jar di cp).
 */
public final class RebrandTest {
    private static int checks = 0;

    private static void expect(Object expected, Object actual, String label) {
        checks++;
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + ": expected=" + expected
                    + " actual=" + actual);
        }
    }

    public static void main(String[] args) {
        expect("Hako", MediaSaver.DEFAULT_FOLDER, "folder default");
        expect("Hako", MediaSaver.resolveSaveFolderName(null), "folder null");
        expect("Hako", MediaSaver.resolveSaveFolderName(""), "folder kosong");
        expect("Hako", MediaSaver.resolveSaveFolderName("NataScrape"),
                "migrasi default lama");
        expect("Hako", MediaSaver.resolveSaveFolderName(" natascrape "),
                "migrasi default lama beda kapital/spasi");
        expect("Koleksi Saya",
                MediaSaver.resolveSaveFolderName("Koleksi Saya"),
                "folder kustom dipertahankan");
        expect("delynn_judul_Hako",
                MediaSaver.fileBaseName("delynn", "", "judul"),
                "akhiran file");
        expect("delynn_judul_2_Hako",
                MediaSaver.fileBaseName("delynn", "", "judul", 2),
                "akhiran file berurutan");
        expect("Hako_Hako", MediaSaver.fileBaseName("", "", ""),
                "judul kosong jadi Hako");
        System.out.println("RebrandTest PASS " + checks + " checks");
    }
}
