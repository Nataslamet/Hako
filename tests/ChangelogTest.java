package com.nata.scraper;

/**
 * Tes JVM changelog dalam aplikasi (v2.0.2), tanpa jaringan.
 * Permintaan Nata 25 Des 2026 20:27 WIB: changelog di dalam APK,
 * di Pengaturan -> Tentang & Bantuan.
 * Jalankan:
 *   javac -encoding UTF-8 -d /tmp/hako-test \
 *     app/src/main/java/com/nata/scraper/Changelog.java \
 *     tests/ChangelogTest.java
 *   java -cp /tmp/hako-test com.nata.scraper.ChangelogTest
 */
public final class ChangelogTest {

    private static int checks = 0;

    private static void expect(boolean condition, String label) {
        checks++;
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Changelog.Entry[] entries = Changelog.entries();
        expect(entries.length >= 37, "minimal 37 entri versi sampai v1.0");
        expect("2.1.0".equals(entries[0].version),
                "entri teratas versi terbaru 2.1.0");
        expect("2.0.2".equals(entries[1].version),
                "v2.0.2 tetap tercatat di bawah v2.1.0");
        expect("1.0".equals(entries[entries.length - 1].version),
                "entri terbawah 1.0 (awal rilis)");
        for (int i = 0; i < entries.length; i++) {
            expect(entries[i].version != null
                    && !entries[i].version.isEmpty(),
                    "versi terisi #" + i);
            expect(entries[i].date != null && !entries[i].date.isEmpty(),
                    "tanggal terisi " + entries[i].version);
            expect(entries[i].points.length >= 1
                    && entries[i].points.length <= 3,
                    "1-3 poin " + entries[i].version);
            for (String point : entries[i].points) {
                expect(point != null && point.trim().length() >= 10,
                        "poin tidak kosong " + entries[i].version);
            }
        }
        String text = Changelog.format("2.0.2");
        expect(text.contains("v2.0.2"), "format memuat v2.0.2");
        expect(text.contains("versi ini"),
                "versi berjalan ditandai versi ini");
        expect(text.indexOf("v2.0.2") < text.indexOf("v2.0.1")
                && text.indexOf("v2.0.1") < text.indexOf("v1.0 "),
                "urutan terbaru ke lama");
        expect(text.contains("username_Story_Hako"),
                "poin v2.0.2 username story");
        String other = Changelog.format("9.9.9");
        expect(!other.contains("versi ini"),
                "versi tak dikenal tidak ditandai");
        expect(!Changelog.format(null).contains("versi ini"),
                "versi null tidak ditandai");
        System.out.println("ChangelogTest PASS " + checks + " checks");
    }
}
