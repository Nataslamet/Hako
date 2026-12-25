import com.nata.scraper.ProfileScraper;

/**
 * Tes JVM parsing username polos (v1.8.4), tanpa framework tes.
 * Jalankan:
 *   javac -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-34/android.jar" \
 *     -d /tmp/natascrape-test \
 *     app/src/main/java/com/nata/scraper/Models.java \
 *     app/src/main/java/com/nata/scraper/Http.java \
 *     app/src/main/java/com/nata/scraper/ProfileScraper.java \
 *     tests/ProfileUsernameTest.java
 *   java -cp "/tmp/natascrape-test:$ANDROID_HOME/platforms/android-34/android.jar" \
 *     ProfileUsernameTest
 */
public final class ProfileUsernameTest {

    private static int checks = 0;

    private static void expect(String actual, String expected,
                               String label) {
        checks++;
        if (expected == null ? actual != null
                : !expected.equals(actual)) {
            throw new AssertionError(label + ": diharapkan " + expected
                    + ", dapat " + actual);
        }
    }

    public static void main(String[] args) {
        // Username polos valid.
        expect(ProfileScraper.bareUsername("jkt48.delynn"),
                "jkt48.delynn", "username bertitik");
        expect(ProfileScraper.bareUsername("@jkt48.delynn"),
                "jkt48.delynn", "username dengan @");
        expect(ProfileScraper.bareUsername("  nama_user123  "),
                "nama_user123", "spasi pinggir + underscore");
        expect(ProfileScraper.bareUsername("a"), "a", "satu huruf");
        expect(ProfileScraper.bareUsername("jkt48.delynn/"),
                "jkt48.delynn", "slash di akhir");
        expect(ProfileScraper.bareUsername("@jkt48.delynn/"),
                "jkt48.delynn", "@ + slash di akhir");
        expect(ProfileScraper.bareUsername("jkt48.delynn//"), null,
                "slash ganda di akhir");

        // Kata cadangan IG bukan username.
        expect(ProfileScraper.bareUsername("reel"), null, "reel");
        expect(ProfileScraper.bareUsername("explore"), null, "explore");
        expect(ProfileScraper.bareUsername("@stories"), null,
                "@stories");
        expect(ProfileScraper.bareUsername("Accounts"), null,
                "Accounts kapital");
        expect(ProfileScraper.bareUsername("login"), null, "login");
        expect(ProfileScraper.bareUsername("www"), null, "www");
        expect(ProfileScraper.bareUsername("help"), null, "help");
        expect(ProfileScraper.bareUsername("privacy"), null,
                "privacy");

        // URL/domain bukan username polos.
        expect(ProfileScraper.bareUsername(
                "https://www.instagram.com/jkt48.delynn/"), null,
                "URL lengkap");
        expect(ProfileScraper.bareUsername("instagram.com/jkt48.delynn"),
                null, "domain + path");
        expect(ProfileScraper.bareUsername("instagram.com"), null,
                "domain saja");
        expect(ProfileScraper.bareUsername("www.tiktok.com"), null,
                "domain tiktok");

        // Teks bebas / kosong / bentuk rusak.
        expect(ProfileScraper.bareUsername("halo dunia"), null,
                "teks berspasi");
        expect(ProfileScraper.bareUsername(""), null, "kosong");
        expect(ProfileScraper.bareUsername("   "), null, "spasi saja");
        expect(ProfileScraper.bareUsername(null), null, "null");
        expect(ProfileScraper.bareUsername("@"), null, "@ saja");
        expect(ProfileScraper.bareUsername(".delynn"), null,
                "titik di awal");
        expect(ProfileScraper.bareUsername("delynn."), null,
                "titik di akhir");
        expect(ProfileScraper.bareUsername("jkt48..delynn"), null,
                "titik ganda");
        expect(ProfileScraper.bareUsername("nama-user"), null,
                "tanda hubung");
        expect(ProfileScraper.bareUsername(
                "abcdefghijklmnopqrstuvwxyzabcde"), null,
                "31 karakter kepanjangan");

        // URL profil kanonis per platform.
        expect(ProfileScraper.profileUrlFor("Instagram", "jkt48.delynn"),
                "https://www.instagram.com/jkt48.delynn/",
                "URL profil IG");
        expect(ProfileScraper.profileUrlFor("TikTok", "jkt48.delynn"),
                "https://www.tiktok.com/@jkt48.delynn",
                "URL profil TikTok");

        // Link profil lama tetap dikenali seperti sebelumnya.
        expect(ProfileScraper.profileUsername(
                "https://www.instagram.com/jkt48.delynn/"),
                "jkt48.delynn", "link profil IG lama");
        expect(ProfileScraper.profileUsername(
                "https://www.tiktok.com/@jkt48.delynn"),
                "jkt48.delynn", "link profil TikTok lama");
        expect(ProfileScraper.profileUsername(
                "https://www.instagram.com/reel/ABC123/"), null,
                "link reel bukan profil");

        // Link profil tanpa skema diterima (v1.8.4 perbaikan).
        expect(ProfileScraper.schemelessProfileUrl(
                "instagram.com/jkt48.delynn"),
                "https://www.instagram.com/jkt48.delynn/",
                "IG tanpa skema");
        expect(ProfileScraper.schemelessProfileUrl(
                "www.instagram.com/jkt48.delynn"),
                "https://www.instagram.com/jkt48.delynn/",
                "IG www tanpa skema");
        expect(ProfileScraper.schemelessProfileUrl(
                "instagram.com/jkt48.delynn/"),
                "https://www.instagram.com/jkt48.delynn/",
                "IG tanpa skema slash akhir");
        expect(ProfileScraper.schemelessProfileUrl(
                "tiktok.com/@jkt48.delynn"),
                "https://www.tiktok.com/@jkt48.delynn",
                "TikTok tanpa skema");
        expect(ProfileScraper.schemelessProfileUrl(
                "www.tiktok.com/@jkt48.delynn?lang=id"),
                "https://www.tiktok.com/@jkt48.delynn",
                "TikTok www tanpa skema + query");
        expect(ProfileScraper.schemelessProfileUrl(
                "INSTAGRAM.COM/Jkt48.Delynn"),
                "https://www.instagram.com/Jkt48.Delynn/",
                "domain kapital");

        // Bukan link profil tanpa skema.
        expect(ProfileScraper.schemelessProfileUrl(
                "https://www.instagram.com/jkt48.delynn/"), null,
                "sudah ber-https bukan urusan fungsi ini");
        expect(ProfileScraper.schemelessProfileUrl(
                "instagram.com/reel/ABC123/"), null,
                "reel tanpa skema bukan profil");
        expect(ProfileScraper.schemelessProfileUrl(
                "instagram.com/explore"), null,
                "explore tanpa skema bukan profil");
        expect(ProfileScraper.schemelessProfileUrl(
                "instagram.com/login"), null,
                "login tanpa skema bukan profil");
        expect(ProfileScraper.schemelessProfileUrl(
                "evilinstagram.com/jkt48.delynn"), null,
                "domain mirip-mirip");
        expect(ProfileScraper.schemelessProfileUrl(
                "instagram.com.evil.com/jkt48.delynn"), null,
                "subdomain jebakan");
        expect(ProfileScraper.schemelessProfileUrl(
                "jkt48.delynn"), null,
                "username polos bukan link tanpa skema");
        expect(ProfileScraper.schemelessProfileUrl(
                "cek instagram.com/jkt48.delynn ya"), null,
                "teks bebas berisi link");
        expect(ProfileScraper.schemelessProfileUrl(null), null,
                "null tanpa skema");

        System.out.println("ProfileUsernameTest OK (" + checks + " cek)");
    }
}
