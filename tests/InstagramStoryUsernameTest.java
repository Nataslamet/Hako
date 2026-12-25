package com.nata.scraper;

/**
 * Tes JVM username story Instagram (v2.0.2), tanpa jaringan.
 * Bug Nata 25 Des 2026 20:23 WIB: unduh story IG menghasilkan
 * "Instagram (beta)_Hako.mp4" tanpa username, karena jalur
 * FastDL/InDown/Cobalt tidak mengisi username/judul padahal URL
 * story memuat username: instagram.com/stories/<username>/<id>/.
 * Jalankan:
 *   javac -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-34/android.jar" \
 *     -d /tmp/hako-test \
 *     app/src/main/java/com/nata/scraper/Models.java \
 *     app/src/main/java/com/nata/scraper/MediaSaver.java \
 *     app/src/main/java/com/nata/scraper/InstagramUrl.java \
 *     tests/InstagramStoryUsernameTest.java
 *   java -cp "/tmp/hako-test:$ANDROID_HOME/platforms/android-34/android.jar" \
 *     com.nata.scraper.InstagramStoryUsernameTest
 */
public final class InstagramStoryUsernameTest {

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
        // Story: username dari URL, termasuk bertitik.
        expect("jkt48.delynn", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/stories/jkt48.delynn/123456789/"),
                "story username bertitik");
        expect("jkt48.delynn", InstagramUrl.usernameFromUrl(
                "https://instagram.com/stories/jkt48.delynn/123456789"
                        + "?igsh=abc"),
                "story tanpa www + query");
        expect("nama_user123", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/stories/nama_user123/"),
                "story tanpa id");
        expect(true, InstagramUrl.isStoryUrl(
                "https://www.instagram.com/stories/jkt48.delynn/123/"),
                "isStoryUrl story");

        // Pola username pasti lain: /<username>/reel/... dan /p/...
        expect("jkt48.delynn", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/jkt48.delynn/reel/DhDZ4JSzXCV/"),
                "reel dengan username");
        expect("jkt48.delynn", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/jkt48.delynn/p/DhDZ4JSzXCV/"),
                "postingan dengan username");
        expect(false, InstagramUrl.isStoryUrl(
                "https://www.instagram.com/jkt48.delynn/reel/DhDZ4JSzXCV/"),
                "isStoryUrl reel bukan story");

        // Kata cadangan ditolak, jangan salah ambil.
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/stories/highlights/123/"),
                "story highlights bukan username");
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/stories/explore/123/"),
                "story explore cadangan");
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/reel/DhDZ4JSzXCV/"),
                "reel tanpa username");
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/p/DhDZ4JSzXCV/"),
                "postingan /p/ tidak ditebak");
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/accounts/login/"),
                "accounts cadangan");
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.instagram.com/explore/tags/musik/"),
                "explore cadangan");
        expect("", InstagramUrl.usernameFromUrl(
                "https://www.tiktok.com/@jkt48.delynn/video/123"),
                "bukan instagram");
        expect("", InstagramUrl.usernameFromUrl(null), "null");
        expect("", InstagramUrl.usernameFromUrl(""), "kosong");
        expect(false, InstagramUrl.isStoryUrl(
                "https://www.instagram.com/p/DhDZ4JSzXCV/"),
                "isStoryUrl postingan");

        // Enrich: story tanpa username/judul -> username + "Story",
        // nama file username_Story_Hako (kasus screenshot Nata).
        Models.ScrapeResult story = new Models.ScrapeResult(
                "Instagram (beta)",
                "https://www.instagram.com/stories/jkt48.delynn/123/");
        InstagramUrl.enrich(story);
        expect("jkt48.delynn", story.username, "enrich username story");
        expect("Story", story.title, "enrich judul story");
        expect("jkt48.delynn_Story_Hako",
                MediaSaver.fileBaseName(story.username, story.author,
                        story.title),
                "nama file story");

        // Enrich tidak menimpa username/judul yang sudah benar.
        Models.ScrapeResult direct = new Models.ScrapeResult(
                "Instagram (beta)",
                "https://www.instagram.com/stories/jkt48.delynn/123/");
        direct.username = "delynn.asli";
        direct.title = "Judul dari halaman";
        InstagramUrl.enrich(direct);
        expect("delynn.asli", direct.username,
                "username lama tidak ditimpa");
        expect("Judul dari halaman", direct.title,
                "judul lama tidak ditimpa");

        // Reel ber-username: username terisi, judul tidak dipaksa.
        Models.ScrapeResult reel = new Models.ScrapeResult(
                "Instagram (beta)",
                "https://www.instagram.com/jkt48.delynn/reel/ABC/");
        InstagramUrl.enrich(reel);
        expect("jkt48.delynn", reel.username, "enrich username reel");
        expect("", reel.title, "judul reel tidak dipaksa Story");

        // URL bukan story/postingan biasa: tidak berubah.
        Models.ScrapeResult post = new Models.ScrapeResult(
                "Instagram (beta)",
                "https://www.instagram.com/p/DhDZ4JSzXCV/");
        InstagramUrl.enrich(post);
        expect("", post.username, "postingan username tetap kosong");
        expect("", post.title, "postingan judul tetap kosong");

        System.out.println("InstagramStoryUsernameTest PASS "
                + checks + " checks");
    }
}
