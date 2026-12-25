import com.nata.scraper.Models;
import com.nata.scraper.ThirdParty;

/**
 * Tes JVM preview kartu mengikuti pilihan (v1.8.6), fixture
 * sintetis pola FastDL story campuran + carousel, tanpa jaringan.
 * Bug Nata 25 Des 2026: memilih radio Thumbnail tidak mengganti
 * preview kartu (tetap foto pertama), baru benar di layar penuh.
 * Jalankan:
 *   javac -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-34/android.jar" \
 *     -d /tmp/natascrape-test \
 *     app/src/main/java/com/nata/scraper/Models.java \
 *     app/src/main/java/com/nata/scraper/Http.java \
 *     app/src/main/java/com/nata/scraper/ThirdParty.java \
 *     app/src/main/java/com/nata/scraper/Scrapr.java \
 *     app/src/main/java/com/nata/scraper/Scrapers.java \
 *     app/src/main/java/com/nata/scraper/Hls.java \
 *     tests/PreviewThumbTest.java
 *   java -cp "/tmp/natascrape-test:$ANDROID_HOME/platforms/android-34/android.jar" \
 *     PreviewThumbTest
 */
public final class PreviewThumbTest {

    private static int checks = 0;

    private static void expect(Object expected, Object actual,
                               String label) {
        checks++;
        if (expected == null ? actual != null
                : !expected.equals(actual)) {
            throw new AssertionError(label + ": diharapkan ["
                    + expected + "], dapat [" + actual + "]");
        }
    }

    public static void main(String[] args) {
        // Story campuran ala video Nata: Foto, Thumbnail, Video,
        // Thumbnail, Video.
        String story = "<img src=\"https://cdn/img1.jpg\">"
                + "<a href=\"https://cdn/foto1.jpg\">Download Image</a>"
                + "<a href=\"https://cdn/cover1.jpg\">Download Thumbnail</a>"
                + "<a href=\"https://cdn/video1.mp4\">Download Video</a>"
                + "<a href=\"https://cdn/cover2.jpg\">Download Thumbnail</a>"
                + "<a href=\"https://cdn/video2.mp4\">Download Video</a>";
        Models.ScrapeResult r =
                new Models.ScrapeResult("Instagram (beta)", "https://x");
        ThirdParty.parseFastDlData(story, "FastDL",
                "https://fastdl.to/", r);
        expect(5, r.options.size(), "story 5 opsi");
        expect("Foto 1 (dari FastDL)", r.options.get(0).label,
                "label foto");
        expect("https://cdn/foto1.jpg",
                r.options.get(0).previewImageUrl(r.thumbnail),
                "preview foto");
        expect("Thumbnail (dari FastDL)", r.options.get(1).label,
                "label thumbnail");
        expect("https://cdn/cover1.jpg",
                r.options.get(1).previewImageUrl(r.thumbnail),
                "preview thumbnail = gambarnya sendiri");
        expect("https://cdn/cover1.jpg",
                r.options.get(2).previewImageUrl(r.thumbnail),
                "preview video = cover thumbnail sebelumnya");
        expect("https://cdn/cover2.jpg",
                r.options.get(3).previewImageUrl(r.thumbnail),
                "preview thumbnail kedua");
        expect("https://cdn/cover2.jpg",
                r.options.get(4).previewImageUrl(r.thumbnail),
                "preview video kedua = cover kedua");
        expect("Video MP4 2 (dari FastDL)", r.options.get(4).label,
                "label video kedua");

        // Carousel foto: thumbnail sejajar per foto, penomoran
        // tidak melompat.
        String carousel = "<img src=\"https://cdn/t1.jpg\">"
                + "<img src=\"https://cdn/t2.jpg\">"
                + "<a href=\"https://cdn/p1.jpg\">Download Image</a>"
                + "<a href=\"https://cdn/p2.jpg\">Download Image</a>";
        Models.ScrapeResult c =
                new Models.ScrapeResult("Instagram (beta)", "https://x");
        ThirdParty.parseFastDlData(carousel, "FastDL",
                "https://fastdl.to/", c);
        expect("Foto 2 (dari FastDL)", c.options.get(1).label,
                "label foto carousel kedua");
        expect("https://cdn/t2.jpg",
                c.options.get(1).previewImageUrl(c.thumbnail),
                "preview foto carousel kedua");

        // Opsi gambar tanpa thumbnailUrl (jalur lain): preview
        // memakai file-nya sendiri, bukan thumbnail hasil.
        Models.MediaOption img = new Models.MediaOption("Foto 9",
                "https://cdn/p9.jpg", Models.Kind.IMAGE, "jpg",
                false, null);
        expect("https://cdn/p9.jpg",
                img.previewImageUrl("https://cdn/cover.jpg"),
                "opsi gambar tanpa thumbnailUrl");
        // Opsi video tanpa cover: jatuh ke thumbnail hasil.
        Models.MediaOption vid = new Models.MediaOption("Video",
                "https://cdn/v.mp4", Models.Kind.VIDEO, "mp4",
                false, null);
        expect("https://cdn/cover.jpg",
                vid.previewImageUrl("https://cdn/cover.jpg"),
                "video tanpa cover");

        // Campuran foto-video-foto: pairing <img> global tidak
        // boleh menggeser preview Foto 2 ke cover video.
        String mixed = "<img src=\"https://cdn/tf1.jpg\">"
                + "<img src=\"https://cdn/cover.jpg\">"
                + "<img src=\"https://cdn/tf2.jpg\">"
                + "<a href=\"https://cdn/f1.jpg\">Download Image</a>"
                + "<a href=\"https://cdn/cover.jpg\">Download Thumbnail</a>"
                + "<a href=\"https://cdn/v.mp4\">Download Video</a>"
                + "<a href=\"https://cdn/f2.jpg\">Download Image</a>";
        Models.ScrapeResult m =
                new Models.ScrapeResult("Instagram (beta)", "https://x");
        ThirdParty.parseFastDlData(mixed, "FastDL",
                "https://fastdl.to/", m);
        expect("https://cdn/f2.jpg",
                m.options.get(3).previewImageUrl(m.thumbnail),
                "foto setelah video preview URL sendiri");
        expect("https://cdn/cover.jpg",
                m.options.get(2).previewImageUrl(m.thumbnail),
                "video campuran preview cover");

        System.out.println("PreviewThumbTest " + checks + "/"
                + checks + " PASS");
    }
}
