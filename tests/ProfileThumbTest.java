import com.nata.scraper.ProfileScraper;

/**
 * Tes JVM parser thumbnail profil IG (v1.8.5), fixture sintetis
 * pola respons FastDL/InDown, tanpa framework tes dan tanpa
 * jaringan. Loop merahnya: parser lama hanya membaca
 * src="..." sehingga 6 dari 9 varian di bawah menghasilkan
 * thumbnail kosong/salah dan grid IG tampil kosong di A56.
 * Jalankan:
 *   javac -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-34/android.jar" \
 *     -d /tmp/natascrape-test \
 *     app/src/main/java/com/nata/scraper/Models.java \
 *     app/src/main/java/com/nata/scraper/Http.java \
 *     app/src/main/java/com/nata/scraper/ProfileScraper.java \
 *     tests/ProfileThumbTest.java
 *   java -cp "/tmp/natascrape-test:$ANDROID_HOME/platforms/android-34/android.jar" \
 *     ProfileThumbTest
 */
public final class ProfileThumbTest {

    private static int checks = 0;
    private static final String CDN =
            "https://scontent.cdninstagram.com/v/t51/thumb.jpg";

    private static void expect(String block, String expected,
                               String label) {
        checks++;
        String actual = ProfileScraper.profileThumbUrl(block,
                "fastdl.to");
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": diharapkan ["
                    + expected + "], dapat [" + actual + "]");
        }
    }

    public static void main(String[] args) {
        // Varian yang sudah jalan sebelum v1.8.5.
        expect("<img src=\"" + CDN + "\">", CDN, "src biasa");
        expect("<img src=\"" + CDN + "?a=1&amp;b=2\">",
                CDN + "?a=1&b=2", "entitas &amp;");

        // Varian yang merah di parser lama.
        expect("<img src=\"data:image/gif;base64,R0lGOD\" "
                + "data-src=\"" + CDN + "\">", CDN,
                "data-src + placeholder data URI");
        expect("<img data-src=\"" + CDN + "\" "
                + "src=\"data:image/gif;base64,R0lGOD\">", CDN,
                "placeholder sesudah data-src");
        expect("<img data-lazy-src=\"" + CDN + "\">", CDN,
                "data-lazy-src");
        expect("<img srcset=\"" + CDN
                + " 320w, https://x.example/big.jpg 640w\">", CDN,
                "srcset saja");
        expect("<img src='" + CDN + "'>", CDN, "kutip tunggal");
        expect("<img src=\"//scontent.cdninstagram.com"
                + "/v/t51/thumb.jpg\">", CDN, "protocol-relative");
        expect("<img src=\"/thumb/abc.jpg\">",
                "https://fastdl.to/thumb/abc.jpg", "path relatif");
        expect("<img src=\"thumb/abc.jpg\">",
                "https://fastdl.to/thumb/abc.jpg",
                "relatif tanpa slash awal");
        expect("<img src=\"https:\\/\\/scontent.cdninstagram.com"
                + "\\/v\\/t51\\/thumb.jpg\">", CDN, "slash ter-escape");
        expect("<img class=\"avatar\" "
                + "src=\"https://x.example/avatar.jpg\">"
                + "<img src=\"" + CDN + "\">", CDN,
                "avatar dilewati");
        expect("<img alt=\"profile picture\" "
                + "src=\"https://x.example/pp.jpg\">"
                + "<img data-src=\"" + CDN + "\">", CDN,
                "foto profil dilewati");

        // Temuan reviewer v1.8.5.
        expect("<img srcset=\"https://x.example/a,b.jpg 320w, "
                + "https://x.example/big.jpg 640w\">",
                "https://x.example/a,b.jpg",
                "srcset URL berkoma tidak terpotong");
        expect("<img src=\"https://x.example/avatar/pp.jpg\">"
                + "<img src=\"" + CDN + "\">", CDN,
                "avatar dari path URL dilewati");
        expect("<img src=\"https://x.example/profile/pp.jpg\">"
                + "<img src=\"" + CDN + "\">", CDN,
                "profile dari path URL dilewati");
        expect("<img src=\"https://fastdl.to/logo.png\">"
                + "<img src=\"" + CDN + "\">", CDN,
                "logo host layanan dilewati");
        expect("<img src=\"https://fastdl.to/thumb/abc.jpg\">"
                + "<img src=\"" + CDN + "\">", CDN,
                "host layanan bukan pilihan pertama");
        expect("<img src=\"https://fastdl.to/thumb/abc.jpg\">",
                "https://fastdl.to/thumb/abc.jpg",
                "host layanan jadi cadangan terakhir");
        expect("<img src=\"http://scontent.cdninstagram.com"
                + "/v/t51/thumb.jpg\">", CDN,
                "http dinaikkan ke https");
        expect("<img src=\"https://x.example/foto saya.jpg\">",
                "https://x.example/foto%20saya.jpg",
                "spasi di-encode");

        // Tanpa kandidat layak -> kosong, bukan URL sampah.
        expect("<div>tanpa img</div>", "", "tanpa img");
        expect("<img src=\"data:image/png;base64,AAAA\">", "",
                "hanya data URI");
        expect("<img src=\"https://x.example/placeholder.png\">",
                "", "hanya placeholder");
        expect("", "", "blok kosong");
        expect(null, "", "blok null");

        System.out.println("ProfileThumbTest OK (" + checks
                + " cek)");
    }
}
