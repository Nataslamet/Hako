import com.nata.scraper.PrivacyMode;

/**
 * Tes JVM logika mode tanpa riwayat (v1.8.3), tanpa framework tes.
 * Jalankan:
 *   javac -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-34/android.jar" \
 *     -d /tmp/natascrape-test \
 *     app/src/main/java/com/nata/scraper/PrivacyMode.java \
 *     tests/PrivacyModeTest.java
 *   java -cp "/tmp/natascrape-test:$ANDROID_HOME/platforms/android-34/android.jar" \
 *     PrivacyModeTest
 */
public final class PrivacyModeTest {

    private static int checks = 0;

    private static void expect(boolean actual, boolean expected, String label) {
        checks++;
        if (actual != expected) {
            throw new AssertionError(label + ": diharapkan " + expected
                    + ", dapat " + actual);
        }
    }

    public static void main(String[] args) {
        // Unduhan dimulai mode mati -> dicatat, apa pun saklar sekarang.
        expect(PrivacyMode.shouldRecordDownload(false, false), true,
                "mulai mati, sekarang mati");
        expect(PrivacyMode.shouldRecordDownload(false, true), true,
                "mulai mati, dinyalakan di tengah jalan");
        // Unduhan dimulai mode nyala -> tidak dicatat, apa pun saklar
        // sekarang (snapshot saat mulai yang menentukan).
        expect(PrivacyMode.shouldRecordDownload(true, true), false,
                "mulai nyala, sekarang nyala");
        expect(PrivacyMode.shouldRecordDownload(true, false), false,
                "mulai nyala, dimatikan di tengah jalan");

        // Riwayat link mengikuti keadaan saklar saat analisis.
        expect(PrivacyMode.shouldRecordLink(false), true,
                "link, mode mati");
        expect(PrivacyMode.shouldRecordLink(true), false,
                "link, mode nyala");

        System.out.println("PrivacyModeTest OK (" + checks + " cek)");
    }
}
