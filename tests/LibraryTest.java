import com.nata.scraper.HttpHeaders;
import com.nata.scraper.PreviewState;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tes JVM pemetaan header/cookie (yang kini dikirim lewat
 * OkHttp) dan keputusan HLS/preview ExoPlayer, tanpa jaringan.
 * Jalankan:
 *   javac -encoding UTF-8 -d /tmp/hako-test \
 *     app/src/main/java/com/nata/scraper/HttpHeaders.java \
 *     app/src/main/java/com/nata/scraper/PreviewState.java \
 *     tests/LibraryTest.java
 *   java -cp /tmp/hako-test LibraryTest
 */
public final class LibraryTest {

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

    private static void expectTrue(boolean actual, String label) {
        expect(Boolean.TRUE, actual, label);
    }

    private static void expectFalse(boolean actual, String label) {
        expect(Boolean.FALSE, actual, label);
    }

    public static void main(String[] args) {
        // Header halaman vs API harus persis perilaku lama.
        Map<String, String> page = HttpHeaders.base(
                "https://www.tiktok.com/@x/video/1",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                        + "Chrome/131.0.0.0 Safari/537.36",
                null, true, "sessionid=abc");
        expect("sessionid=abc", page.get("Cookie"), "cookie halaman");
        expect("gzip", page.get("Accept-Encoding"), "gzip eksplisit");
        expectTrue(page.get("Accept").contains("text/html"),
                "accept halaman");
        expect("document", page.get("Sec-Fetch-Dest"),
                "sec-fetch halaman");
        expectFalse(page.containsKey("Referer"),
                "tanpa referer bila kosong");

        Map<String, String> api = HttpHeaders.base(
                "https://example.com/api/x",
                "Mozilla/5.0 (Linux; Android 14) Chrome/131.0.0.0 "
                        + "Mobile Safari/537.36",
                "https://example.com/", false, null);
        expect("https://example.com/", api.get("Referer"),
                "referer api");
        expect("application/json, text/plain, */*",
                api.get("Accept"), "accept api");
        expect("empty", api.get("Sec-Fetch-Dest"), "sec-fetch api");
        expect("same-origin", api.get("Sec-Fetch-Site"),
                "fetch-site same-origin");
        expect("?1", api.get("Sec-CH-UA-Mobile"), "ua mobile");
        expect("\"Android\"", api.get("Sec-CH-UA-Platform"),
                "platform mobile");

        expect("cross-site", HttpHeaders.fetchSite(
                "https://cdn.other.com/v.mp4",
                "https://www.reddit.com/r/x"), "fetch-site cross");
        expect("none", HttpHeaders.fetchSite(
                "https://x.com/", null), "fetch-site none");

        // Cookie jar: simpan Set-Cookie, kirim balik utuh.
        Map<String, String> jar = new LinkedHashMap<>();
        HttpHeaders.storeSetCookie(jar,
                "sessionid=abc; Path=/; HttpOnly");
        HttpHeaders.storeSetCookie(jar, "ttwid=xyz; Domain=.tiktok.com");
        expect("sessionid=abc; ttwid=xyz",
                HttpHeaders.cookieHeader(jar), "cookie header jar");
        HttpHeaders.storeSetCookie(jar, "sessionid=baru; Path=/");
        expect("sessionid=baru; ttwid=xyz",
                HttpHeaders.cookieHeader(jar), "cookie ditimpa");
        HttpHeaders.parseCookieHeader(jar, "a=1; b=2");
        expectTrue(HttpHeaders.cookieHeader(jar).contains("a=1"),
                "parse cookie header");
        expect("", HttpHeaders.cookieHeader(
                new LinkedHashMap<String, String>()), "jar kosong");

        // Redirect: POST hanya dipertahankan 307/308.
        expectTrue(HttpHeaders.isRedirect(301), "301 redirect");
        expectTrue(HttpHeaders.isRedirect(308), "308 redirect");
        expectFalse(HttpHeaders.isRedirect(200), "200 bukan redirect");
        expectTrue(HttpHeaders.redirectKeepsPost(307), "307 simpan POST");
        expectTrue(HttpHeaders.redirectKeepsPost(308), "308 simpan POST");
        expectFalse(HttpHeaders.redirectKeepsPost(302), "302 jadi GET");

        // Keputusan HLS ExoPlayer.
        expectTrue(PreviewState.isHls(true,
                "https://v.redd.it/abc/DASHPlaylist.mpd"),
                "flag hls menang");
        expectTrue(PreviewState.isHls(false,
                "https://v.redd.it/abc/HLSPlaylist.m3u8?a=1"),
                "url m3u8 + query");
        expectTrue(PreviewState.isHls(false,
                "https://cdn.example.com/master.M3U8#x"),
                "m3u8 kapital + fragment");
        expectFalse(PreviewState.isHls(false,
                "https://v.redd.it/abc/seg-1.ts"),
                "segmen ts bukan playlist");
        expectFalse(PreviewState.isHls(false,
                "https://cdn.example.com/video.mp4"), "mp4 bukan hls");
        expectFalse(PreviewState.isHls(false, null), "url null");
        expect("application/x-mpegURL", PreviewState.HLS_MIME,
                "mime hls");

        // Cuplikan error: URL panjang disensor menyusut,
        // substring tidak boleh melebihi hasil sensor.
        String longUrl = "gagal https://cdn.example.com/"
                + "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
                + "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
                + "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
                + "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
                + "?token=rahasia selesai";
        expect("gagal <url> selesai",
                HttpHeaders.errorSnippet(longUrl),
                "error snippet url disensor");
        expect("", HttpHeaders.errorSnippet(null),
                "error snippet null");
        expect(160, HttpHeaders.errorSnippet(
                "x".repeat(300)).length(),
                "error snippet dipotong 160");

        System.out.println("LibraryTest OK (" + checks + " cek)");
    }
}
