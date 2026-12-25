package com.nata.scraper;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pemetaan header/cookie permintaan HTTP (v2.1.0, logika murni
 * tanpa Android/OkHttp supaya bisa dites JVM di
 * tests/LibraryTest.java). Isi header dipertahankan persis
 * seperti Http lama berbasis HttpURLConnection: header halaman
 * navigasi browser untuk request halaman, header fetch/API
 * untuk endpoint JSON, cookie sesi analisis ikut terbawa.
 * OkHttp hanya mesin transportnya (pooling, retry, HTTP/2).
 */
public final class HttpHeaders {

    private HttpHeaders() {
    }

    /**
     * Header dasar satu permintaan. {@code page=true} untuk
     * halaman HTML, {@code false} untuk API/media. Cookie dari
     * jar sesi ditambahkan bila tidak kosong.
     */
    public static Map<String, String> base(String url, String userAgent,
                                           String referer, boolean page,
                                           String cookieHeader) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", userAgent);
        headers.put("Accept-Language",
                "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7");
        // Sengaja manual seperti versi lama: server melihat
        // Accept-Encoding yang sama, body gzip dibuka sendiri
        // di Http (OkHttp tidak mengompres/dekompres diam-diam
        // bila header ini dipasang eksplisit).
        headers.put("Accept-Encoding", "gzip");
        boolean mobile = userAgent != null
                && userAgent.contains("Android");
        headers.put("Sec-CH-UA",
                "\"Chromium\";v=\"131\", \"Google Chrome\";v=\"131\", "
                        + "\"Not_A Brand\";v=\"24\"");
        headers.put("Sec-CH-UA-Mobile", mobile ? "?1" : "?0");
        headers.put("Sec-CH-UA-Platform",
                mobile ? "\"Android\"" : "\"Windows\"");
        if (page) {
            // Header navigasi browser sungguhan. TikTok di
            // sebagian HP memberi halaman challenge kecil
            // (sekitar 1,4 KB) ke request berheader minim;
            // header lengkap membuat request halaman terlihat
            // seperti Chrome membuka link-nya langsung.
            headers.put("Accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,"
                            + "image/avif,image/webp,image/apng,*/*;q=0.8");
            headers.put("Upgrade-Insecure-Requests", "1");
            headers.put("Sec-Fetch-Dest", "document");
            headers.put("Sec-Fetch-Mode", "navigate");
            headers.put("Sec-Fetch-Site", fetchSite(url, referer));
            headers.put("Sec-Fetch-User", "?1");
        } else {
            headers.put("Accept", "application/json, text/plain, */*");
            headers.put("Sec-Fetch-Dest", "empty");
            headers.put("Sec-Fetch-Mode", "cors");
            headers.put("Sec-Fetch-Site", fetchSite(url, referer));
        }
        if (referer != null && !referer.isEmpty()) {
            headers.put("Referer", referer);
        }
        if (cookieHeader != null && !cookieHeader.isEmpty()) {
            headers.put("Cookie", cookieHeader);
        }
        return headers;
    }

    /** Nilai Sec-Fetch-Site: none (tanpa referer), same-origin, cross-site. */
    public static String fetchSite(String url, String referer) {
        if (referer == null || referer.isEmpty()) return "none";
        try {
            String host = new URL(url).getHost();
            String refHost = new URL(referer).getHost();
            return host.equalsIgnoreCase(refHost)
                    ? "same-origin" : "cross-site";
        } catch (Exception e) {
            return "cross-site";
        }
    }

    /** Cookie jar -> nilai header Cookie ("a=1; b=2"). */
    public static String cookieHeader(Map<String, String> cookies) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : cookies.entrySet()) {
            if (sb.length() > 0) sb.append("; ");
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        return sb.toString();
    }

    /**
     * Simpan pasangan nama=nilai dari satu header Set-Cookie
     * (atribut sesudah ';' dibuang, seperti jar lama).
     * Mengembalikan true bila ada pasangan yang tersimpan.
     */
    public static boolean storeSetCookie(Map<String, String> cookies,
                                         String setCookie) {
        if (setCookie == null) return false;
        String pair = setCookie.split(";", 2)[0];
        int eq = pair.indexOf('=');
        if (eq <= 0) return false;
        cookies.put(pair.substring(0, eq).trim(),
                pair.substring(eq + 1).trim());
        return true;
    }

    /** Isi jar dari nilai header Cookie sesi analisis. */
    public static void parseCookieHeader(Map<String, String> cookies,
                                         String header) {
        if (header == null) return;
        for (String pair : header.split(";")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                cookies.put(pair.substring(0, eq).trim(),
                        pair.substring(eq + 1).trim());
            }
        }
    }

    /** Status redirect yang diikuti manual (cookie/log per hop). */
    public static boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 303
                || status == 307 || status == 308;
    }

    /**
     * Redirect POST yang mengulang body sebagai POST lagi
     * (307/308); 301/302/303 diikuti sebagai GET tanpa body.
     */
    public static boolean redirectKeepsPost(int status) {
        return status == 307 || status == 308;
    }

    /**
     * Cuplikan pesan error server untuk ditampilkan: URL
     * disensor, dipotong maks 160 karakter. Panjang dihitung
     * SETELAH sensor — URL panjang yang menyusut jadi
     * "&lt;url&gt;" tidak boleh membuat substring melebihi
     * panjang teks hasil sensor (temuan review v2.1.0).
     */
    public static String errorSnippet(String text) {
        if (text == null || text.isEmpty()) return "";
        String redacted = text.replaceAll("https?://\\S+", "<url>");
        return redacted.substring(0,
                Math.min(160, redacted.length()));
    }
}
