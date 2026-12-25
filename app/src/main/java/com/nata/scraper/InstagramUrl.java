package com.nata.scraper;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Username dari URL Instagram yang memuatnya secara pasti
 * (v2.0.2). Bug Nata 25 Des 2026 20:23 WIB: unduh story IG
 * menghasilkan "Instagram (beta)_Hako.mp4" tanpa username,
 * karena jalur cadangan FastDL/InDown/Cobalt tidak mengisi
 * username/judul hasil. Padahal URL story sendiri memuat
 * username: instagram.com/stories/<username>/<id>/.
 *
 * Pola yang diterima hanya yang pasti:
 * - /stories/<username>/...        (story)
 * - /<username>/reel|reels|p|tv/... (reel/postingan ber-username)
 * URL /p/<code>/ atau /reel/<code>/ tanpa username TIDAK
 * ditebak. Kata cadangan IG (stories, explore, accounts, ...)
 * ditolak. Murni, bisa dites JVM (InstagramStoryUsernameTest).
 */
public final class InstagramUrl {

    private static final Pattern STORY = Pattern.compile(
            "instagram\\.com/stories/([A-Za-z0-9._]+)(?:[/?#]|$)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern USER_CONTENT = Pattern.compile(
            "instagram\\.com/([A-Za-z0-9._]+)/(?:reel|reels|p|tv)"
                    + "(?:[/?#]|$)",
            Pattern.CASE_INSENSITIVE);

    // Sama seperti ProfileScraper.IG_RESERVED + highlights
    // (sorotan bukan username: /stories/highlights/<id>/).
    private static final String[] RESERVED = {
            "p", "reel", "reels", "stories", "highlights", "explore",
            "accounts", "direct", "tv", "about", "developer",
            "legal", "login", "www", "help", "privacy"};

    private InstagramUrl() {
    }

    /** True bila URL adalah story IG (termasuk highlights). */
    public static boolean isStoryUrl(String url) {
        return url != null && STORY.matcher(url.trim()).find();
    }

    /**
     * Username dari URL IG, atau "" bila URL tidak memuatnya
     * secara pasti. Tidak pernah menebak dari kode postingan.
     */
    public static String usernameFromUrl(String url) {
        if (url == null) return "";
        String trimmed = url.trim();
        Matcher story = STORY.matcher(trimmed);
        if (story.find()) return validUsername(story.group(1));
        Matcher content = USER_CONTENT.matcher(trimmed);
        if (content.find()) return validUsername(content.group(1));
        return "";
    }

    /**
     * Isi username hasil dari URL bila masih kosong, dan judul
     * "Story" untuk story tanpa judul, supaya nama file jadi
     * username_Story_Hako. Username/judul yang sudah terisi
     * (jalur langsung/postingan) tidak ditimpa.
     */
    public static void enrich(Models.ScrapeResult result) {
        if (result == null) return;
        if (result.username == null || result.username.trim().isEmpty()) {
            String fromUrl = usernameFromUrl(result.sourceUrl);
            if (!fromUrl.isEmpty()) result.username = fromUrl;
        }
        if ((result.title == null || result.title.trim().isEmpty())
                && isStoryUrl(result.sourceUrl)) {
            result.title = "Story";
        }
    }

    /** Username valid IG atau "" (cadangan/bentuk rusak ditolak). */
    private static String validUsername(String user) {
        if (user == null || user.isEmpty() || user.length() > 30) {
            return "";
        }
        if (user.startsWith(".") || user.endsWith(".")
                || user.contains("..")) {
            return "";
        }
        String lower = user.toLowerCase(Locale.US);
        for (String reserved : RESERVED) {
            if (reserved.equals(lower)) return "";
        }
        return user;
    }
}
