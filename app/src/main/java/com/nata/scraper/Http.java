package com.nata.scraper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

/**
 * HTTP client Hako di atas OkHttp 5.4.0 (Square, Apache 2.0,
 * sejak v2.1.0 atas keputusan Nata): connection pooling,
 * retry koneksi gagal, HTTP/2, dan gzip. API publik dan isi
 * header/cookie dipertahankan persis seperti versi lama
 * berbasis HttpURLConnection (lihat HttpHeaders) supaya
 * parser 21 platform tidak berubah perilakunya. Redirect
 * diikuti manual (maks 8 hop) supaya cookie sesi ikut dan
 * status tiap hop bisa dicatat ke log unduhan.
 *
 * Satu OkHttpClient bersama dipakai semua instance Http
 * (pool koneksi yang sama); cookie jar tetap per instance
 * karena sesi analisis tiap platform tidak boleh tercampur.
 */
public final class Http {

    public static final String UA_DESKTOP =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    public static final String UA_MOBILE =
            "Mozilla/5.0 (Linux; Android 14; SM-A566B) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    private static final int MAX_TEXT_BYTES = 10 * 1024 * 1024;
    private static final int MAX_REDIRECTS = 8;

    private static final OkHttpClient SHARED = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(40, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            // Redirect manual: cookie jar + log per hop.
            .followRedirects(false)
            .followSslRedirects(false)
            .build();

    /** Client bersama (pool yang sama) untuk preview/update. */
    public static OkHttpClient sharedClient() {
        return SHARED;
    }

    private final Map<String, String> cookies = new LinkedHashMap<>();

    /**
     * Dipanggil dengan Call OkHttp SEBELUM execute tiap hop
     * unduhan, supaya tombol Batal bisa membatalkan fase
     * connect/redirect juga, bukan hanya saat body mengalir
     * (temuan review v2.1.0).
     */
    public interface CallListener {
        void onCall(Call call);
    }

    /** Respons teks + status + URL akhir setelah redirect. */
    public static final class Response {
        public final int status;
        public final String body;
        public final String finalUrl;
        public final String contentType;
        /** Header respons (nama huruf kecil -> nilai pertama). */
        public final Map<String, String> headers;

        Response(int status, String body, String finalUrl, String contentType) {
            this(status, body, finalUrl, contentType, null);
        }

        Response(int status, String body, String finalUrl, String contentType,
                 Map<String, String> headers) {
            this.status = status;
            this.body = body;
            this.finalUrl = finalUrl;
            this.contentType = contentType == null ? "" : contentType;
            this.headers = headers == null
                    ? new LinkedHashMap<String, String>() : headers;
        }

        public String header(String name) {
            String value = headers.get(name.toLowerCase(java.util.Locale.US));
            return value == null ? "" : value;
        }

        public boolean ok() {
            return status >= 200 && status < 300;
        }
    }

    /**
     * Stream unduhan yang sedang terbuka (pengganti
     * HttpURLConnection lama). Pemanggil WAJIB menutupnya;
     * cancel() membatalkan permintaan dari thread lain
     * (tombol Batal DownloadManager).
     */
    public static final class Stream implements java.io.Closeable {
        public final int status;
        public final String contentType;
        public final long contentLength;
        public final InputStream input;
        private final Call call;
        private final okhttp3.Response response;

        Stream(Call call, okhttp3.Response response) throws IOException {
            this.call = call;
            this.response = response;
            this.status = response.code();
            ResponseBody body = response.body();
            this.contentType = body == null || body.contentType() == null
                    ? "" : body.contentType().toString();
            this.contentLength = body == null ? -1 : body.contentLength();
            InputStream raw = body == null
                    ? new java.io.ByteArrayInputStream(new byte[0])
                    : body.byteStream();
            try {
                this.input = wrapGzip(response, raw);
            } catch (IOException | RuntimeException e) {
                // Header gzip tapi body rusak: jangan bocorkan
                // response/koneksi (temuan review v2.1.0).
                response.close();
                throw e;
            }
        }

        public void cancel() {
            call.cancel();
        }

        @Override public void close() {
            try { input.close(); } catch (Exception ignored) { }
            response.close();
        }
    }

    /** GET halaman HTML dengan header browser lengkap. */
    public Response get(String url) throws IOException {
        return get(url, UA_DESKTOP, null);
    }

    public Response get(String url, String userAgent, String referer)
            throws IOException {
        return execute(url, "GET", null, null, userAgent, referer,
                null, null, true, false);
    }

    /**
     * GET endpoint API/JSON (oEmbed, sindikasi, api-v2, playlist HLS).
     * Header-nya sengaja beda dari request halaman: Accept JSON dan
     * Sec-Fetch ala fetch(), bukan navigasi dokumen, supaya respons
     * API platform lain tidak berubah gara-gara header halaman.
     */
    public Response getApi(String url) throws IOException {
        return getApi(url, UA_DESKTOP, null);
    }

    public Response getApi(String url, String userAgent, String referer)
            throws IOException {
        return execute(url, "GET", null, null, userAgent, referer,
                null, null, false, false);
    }

    /** GET API dengan header tambahan (tanda tangan layanan, dll). */
    public Response getApi(String url, String userAgent, String referer,
                           Map<String, String> extraHeaders)
            throws IOException {
        return execute(url, "GET", null, null, userAgent, referer,
                null, extraHeaders, false, false);
    }

    /** Status HEAD (fallback GET range kecil). -1 kalau gagal jaringan. */
    public int headStatus(String url, String referer) {
        try {
            int status = executeStatus(url, "HEAD", referer, null, true);
            if (status == 403 || status == 405) {
                Map<String, String> range = new LinkedHashMap<>();
                range.put("Range", "bytes=0-1023");
                status = executeStatus(url, "GET", referer, range, true);
            }
            return status;
        } catch (Exception e) {
            return -1;
        }
    }

    private int executeStatus(String url, String method, String referer,
                              Map<String, String> extraHeaders,
                              boolean followRedirects) throws IOException {
        OkHttpClient client = SHARED.newBuilder()
                .followRedirects(followRedirects)
                .followSslRedirects(followRedirects)
                .build();
        Request.Builder builder = new Request.Builder()
                .url(url)
                .method(method, null);
        applyHeaders(builder, HttpHeaders.base(url, UA_DESKTOP, referer,
                false, HttpHeaders.cookieHeader(cookies)));
        if (extraHeaders != null) {
            for (Map.Entry<String, String> e : extraHeaders.entrySet()) {
                builder.header(e.getKey(), e.getValue());
            }
        }
        try (okhttp3.Response response =
                     client.newCall(builder.build()).execute()) {
            storeCookies(response);
            return response.code();
        }
    }

    /**
     * Ukuran file dari header saja (GET Range 0-0, body tidak dibaca).
     * -1 kalau server tidak memberi tahu. Untuk label foto carousel:
     * FastDL/InDown tidak mencantumkan ukuran di responsnya, tapi CDN
     * mereka menjawab 206 + Content-Range berisi total (terbukti VM
     * 18 Des 2026 untuk post carousel 6 foto).
     */
    public long probeSize(String url, String referer) {
        String current = url;
        OkHttpClient client = SHARED.newBuilder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build();
        try {
            for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                Request.Builder builder = new Request.Builder()
                        .url(current)
                        .header("Range", "bytes=0-0");
                applyHeaders(builder, HttpHeaders.base(current,
                        UA_MOBILE, referer, false,
                        HttpHeaders.cookieHeader(cookies)));
                // Range dipasang sebelum header dasar; pastikan
                // tidak tertimpa header dasar (tidak ada Range di
                // sana, tapi urutan ini menjaga maksudnya jelas).
                builder.header("Range", "bytes=0-0");
                try (okhttp3.Response response =
                             client.newCall(builder.build()).execute()) {
                    int status = response.code();
                    if (HttpHeaders.isRedirect(status)) {
                        String location = response.header("Location");
                        if (location == null || location.isEmpty()) {
                            return -1;
                        }
                        current = new URL(new URL(current), location)
                                .toString();
                        continue;
                    }
                    long size = -1;
                    String range = response.header("Content-Range");
                    if (range != null) {
                        int slash = range.lastIndexOf('/');
                        if (slash >= 0) {
                            try {
                                size = Long.parseLong(
                                        range.substring(slash + 1).trim());
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                    if (size <= 0 && status == 200
                            && response.body() != null) {
                        size = response.body().contentLength();
                    }
                    return size > 0 ? size : -1;
                }
            }
        } catch (Exception ignored) {
        }
        return -1;
    }

    /** Cookie jar sebagai header Cookie (untuk dibawa ke unduhan media). */
    public String cookieHeader() {
        return HttpHeaders.cookieHeader(cookies);
    }

    /** Isi cookie jar dari header Cookie sesi analisis. */
    public void setCookies(String header) {
        HttpHeaders.parseCookieHeader(cookies, header);
    }

    /** POST JSON (API Cobalt publik), respons teks. */
    public Response postJson(String url, String json) throws IOException {
        Map<String, String> extra = new LinkedHashMap<>();
        // Cobalt menolak Accept gabungan ("application/json, text/plain,
        // */*") dengan error.api.header.accept (terbukti di HP + VM
        // 18 Des 2026); dia hanya menerima persis application/json.
        extra.put("Accept", "application/json");
        return execute(url, "POST",
                json.getBytes(StandardCharsets.UTF_8),
                "application/json", UA_DESKTOP, null, null, extra,
                false, false);
    }

    /**
     * POST form urlencoded ala AJAX situs (FastDL/InDown): UA mobile,
     * X-Requested-With, Origin + Referer halaman form-nya. Cookie jar
     * sesi yang sama ikut terbawa.
     */
    public Response postForm(String url, String formBody, String referer,
                             String origin) throws IOException {
        Map<String, String> extra = new LinkedHashMap<>();
        extra.put("Accept",
                "application/json, text/javascript, */*; q=0.01");
        return execute(url, "POST",
                formBody.getBytes(StandardCharsets.UTF_8),
                "application/x-www-form-urlencoded; charset=UTF-8",
                UA_MOBILE, referer, origin, extra, false, true);
    }

    /**
     * POST generik untuk endpoint layanan pihak ketiga (form/JSON/
     * multipart): UA, Referer, Origin, dan header tambahan bisa
     * diatur; cookie jar sesi ikut; redirect 301/302/303 diikuti
     * sebagai GET, 307/308 diulang sebagai POST.
     */
    public Response post(String url, byte[] body, String contentType,
                         String userAgent, String referer, String origin,
                         Map<String, String> extraHeaders, boolean ajax)
            throws IOException {
        return execute(url, "POST", body, contentType,
                userAgent == null ? UA_DESKTOP : userAgent,
                referer, origin, extraHeaders, false, ajax);
    }

    /** POST form dengan UA/Referer/Origin/header bebas. */
    public Response postForm(String url, String formBody, String userAgent,
                             String referer, String origin,
                             Map<String, String> extraHeaders)
            throws IOException {
        return post(url, formBody.getBytes(StandardCharsets.UTF_8),
                "application/x-www-form-urlencoded; charset=UTF-8",
                userAgent, referer, origin, extraHeaders, true);
    }

    /** POST JSON dengan UA/Referer/Origin/header bebas. */
    public Response postJson(String url, String json, String userAgent,
                             String referer, String origin,
                             Map<String, String> extraHeaders)
            throws IOException {
        return post(url, json.getBytes(StandardCharsets.UTF_8),
                "application/json", userAgent, referer, origin,
                extraHeaders, false);
    }

    /** POST multipart/form-data dari field teks sederhana. */
    public Response postMultipart(String url, Map<String, String> fields,
                                  String userAgent, String referer,
                                  String origin,
                                  Map<String, String> extraHeaders)
            throws IOException {
        String boundary = "----Hako"
                + Long.toHexString(System.nanoTime());
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            sb.append("--").append(boundary).append("\r\n");
            sb.append("Content-Disposition: form-data; name=\"")
                    .append(e.getKey()).append("\"\r\n\r\n");
            sb.append(e.getValue()).append("\r\n");
        }
        sb.append("--").append(boundary).append("--\r\n");
        return post(url, sb.toString().getBytes(StandardCharsets.UTF_8),
                "multipart/form-data; boundary=" + boundary,
                userAgent, referer, origin, extraHeaders, true);
    }

    /**
     * Inti semua request teks: redirect manual maks 8 hop,
     * cookie disimpan tiap hop, body dibaca berbatas
     * MAX_TEXT_BYTES, response SELALU ditutup.
     */
    private Response execute(String url, String method, byte[] body,
                             String contentType, String userAgent,
                             String referer, String origin,
                             Map<String, String> extraHeaders,
                             boolean page, boolean ajax)
            throws IOException {
        String current = url;
        byte[] currentBody = body;
        String currentType = contentType;
        String currentMethod = method;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            Request.Builder builder = new Request.Builder().url(current);
            applyHeaders(builder, HttpHeaders.base(current, userAgent,
                    referer, page, HttpHeaders.cookieHeader(cookies)));
            if ("POST".equals(currentMethod) && currentBody != null) {
                if (ajax) {
                    builder.header("X-Requested-With", "XMLHttpRequest");
                }
                if (origin != null && !origin.isEmpty()) {
                    builder.header("Origin", origin);
                }
                if (extraHeaders != null) {
                    for (Map.Entry<String, String> e
                            : extraHeaders.entrySet()) {
                        builder.header(e.getKey(), e.getValue());
                    }
                }
                builder.post(RequestBody.create(currentBody,
                        currentType == null ? null
                                : MediaType.parse(currentType)));
            } else {
                // GET (termasuk redirect POST->GET): header
                // tambahan tetap dibawa seperti jalur GET lama
                // (getApi bertanda tangan layanan).
                if (extraHeaders != null
                        && "GET".equals(method)) {
                    for (Map.Entry<String, String> e
                            : extraHeaders.entrySet()) {
                        builder.header(e.getKey(), e.getValue());
                    }
                }
                builder.get();
            }
            try (okhttp3.Response response =
                         SHARED.newCall(builder.build()).execute()) {
                storeCookies(response);
                int status = response.code();
                if (HttpHeaders.isRedirect(status)) {
                    String location = response.header("Location");
                    if (location == null || location.isEmpty()) {
                        throw new IOException(
                                "Redirect tanpa Location (HTTP "
                                        + status + ")");
                    }
                    current = new URL(new URL(current), location)
                            .toString();
                    if (!HttpHeaders.redirectKeepsPost(status)) {
                        currentBody = null;
                        currentType = null;
                        currentMethod = "GET";
                    }
                    continue;
                }
                String text = readText(response);
                String type = response.header("Content-Type");
                return new Response(status, text, current,
                        type == null ? "" : type,
                        responseHeaders(response));
            }
        }
        throw new IOException("Terlalu banyak redirect");
    }

    /** Buka stream GET untuk unduhan; pemanggil yang menutup. */
    public Stream openStream(String url, String referer)
            throws IOException {
        return openStream(url, referer, null, null, null);
    }

    /**
     * Seperti openStream, tapi UA + cookie sesi analisis ikut dibawa dan
     * status HTTP tiap hop dicatat ke log (tanpa URL bertanda tangan).
     * CDN TikTok memberi 403 untuk unduhan playAddr tanpa cookie sesi
     * analisis (terbukti dari VM 18 Des 2026: tanpa cookie 403 di semua
     * UA, dengan cookie analisis 206).
     */
    public Stream openStream(String url, String referer,
                             String userAgent, String cookie,
                             List<String> log) throws IOException {
        if (cookie != null && !cookie.isEmpty()) setCookies(cookie);
        String ua = userAgent == null || userAgent.isEmpty()
                ? UA_DESKTOP : userAgent;
        return openStreamInternal(url, null, null, referer, ua,
                null, log, "Unduhan hop ", null);
    }

    /**
     * Buka stream POST untuk unduhan (Spotify via Spotisaver):
     * body + header tanda tangan dari opsi, cookie sesi analisis
     * ikut. Redirect 307/308 diulang sebagai POST, 301/302/303
     * diikuti sebagai GET.
     */
    public Stream openPostStream(
            String url, byte[] body, String contentType, String referer,
            String userAgent, String cookie,
            Map<String, String> extraHeaders, List<String> log)
            throws IOException {
        if (cookie != null && !cookie.isEmpty()) setCookies(cookie);
        String ua = userAgent == null || userAgent.isEmpty()
                ? UA_DESKTOP : userAgent;
        return openStreamInternal(url, body, contentType, referer, ua,
                extraHeaders, log, "Unduhan POST hop ", null);
    }

    /** Seperti openStream, tapi Call tiap hop didaftarkan dulu. */
    public Stream openStream(String url, String referer,
                             String userAgent, String cookie,
                             List<String> log,
                             CallListener listener) throws IOException {
        if (cookie != null && !cookie.isEmpty()) setCookies(cookie);
        String ua = userAgent == null || userAgent.isEmpty()
                ? UA_DESKTOP : userAgent;
        return openStreamInternal(url, null, null, referer, ua,
                null, log, "Unduhan hop ", listener);
    }

    /** Seperti openPostStream, tapi Call tiap hop didaftarkan dulu. */
    public Stream openPostStream(
            String url, byte[] body, String contentType, String referer,
            String userAgent, String cookie,
            Map<String, String> extraHeaders, List<String> log,
            CallListener listener) throws IOException {
        if (cookie != null && !cookie.isEmpty()) setCookies(cookie);
        String ua = userAgent == null || userAgent.isEmpty()
                ? UA_DESKTOP : userAgent;
        return openStreamInternal(url, body, contentType, referer, ua,
                extraHeaders, log, "Unduhan POST hop ", listener);
    }

    private Stream openStreamInternal(String url, byte[] body,
                                      String contentType, String referer,
                                      String userAgent,
                                      Map<String, String> extraHeaders,
                                      List<String> log,
                                      String logPrefix,
                                      CallListener listener)
            throws IOException {
        String current = url;
        byte[] currentBody = body;
        // Unduhan file besar: read timeout panjang seperti
        // jalur POST lama (120 dtk antar byte).
        OkHttpClient client = SHARED.newBuilder()
                .readTimeout(120, TimeUnit.SECONDS)
                .build();
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            Request.Builder builder = new Request.Builder().url(current);
            applyHeaders(builder, HttpHeaders.base(current, userAgent,
                    referer, false, HttpHeaders.cookieHeader(cookies)));
            if (currentBody == null) {
                builder.get();
            } else {
                if (extraHeaders != null) {
                    for (Map.Entry<String, String> e
                            : extraHeaders.entrySet()) {
                        builder.header(e.getKey(), e.getValue());
                    }
                }
                builder.post(RequestBody.create(currentBody,
                        contentType == null || contentType.isEmpty()
                                ? null : MediaType.parse(contentType)));
            }
            Call call = client.newCall(builder.build());
            if (listener != null) listener.onCall(call);
            okhttp3.Response response = call.execute();
            storeCookies(response);
            int status = response.code();
            if (log != null) {
                log.add(logPrefix + (hop + 1) + ": HTTP " + status
                        + " dari " + redact(current));
            }
            if (HttpHeaders.isRedirect(status)) {
                String location = response.header("Location");
                response.close();
                if (location == null || location.isEmpty()) {
                    throw new IOException(
                            "Redirect tanpa Location (HTTP " + status + ")");
                }
                current = new URL(new URL(current), location).toString();
                if (!HttpHeaders.redirectKeepsPost(status)) {
                    currentBody = null;
                }
                continue;
            }
            if (status < 200 || status >= 300) {
                String text = "";
                if (body != null) {
                    try {
                        text = readText(response);
                    } catch (Exception ignored) {
                    }
                }
                response.close();
                throw new IOException("HTTP " + status
                        + " saat mengunduh file"
                        + (text.isEmpty() ? "" : ": "
                                + HttpHeaders.errorSnippet(text)));
            }
            return new Stream(call, response);
        }
        throw new IOException("Terlalu banyak redirect");
    }

    public byte[] getBytes(String url, String referer) throws IOException {
        return getBytesInfo(url, referer).bytes;
    }

    /** Hasil getBytes + status/content-type untuk diagnostik. */
    public static final class BytesResult {
        public final byte[] bytes;
        public final int status;
        public final String contentType;

        BytesResult(byte[] bytes, int status, String contentType) {
            this.bytes = bytes;
            this.status = status;
            this.contentType = contentType == null ? "" : contentType;
        }
    }

    /**
     * Seperti getBytes, tapi status HTTP + content-type ikut
     * dikembalikan supaya kegagalan thumbnail bisa dicatat
     * teredaksi (host/status/tipe saja, tanpa query/token).
     * Status non-2xx tetap melempar IOException berpesan
     * "HTTP <status> ...".
     */
    public BytesResult getBytesInfo(String url, String referer)
            throws IOException {
        return getBytesInfo(url, referer, 64L * 1024 * 1024, false);
    }

    /**
     * Varian berbatas untuk thumbnail (v1.8.5): content-type dan
     * content-length dicek SEBELUM body dibaca, jadi respons
     * bukan gambar atau kegedean ditolak tanpa menghabiskan
     * kuota/memori membaca body-nya. Batas juga ditegakkan saat
     * streaming untuk server tanpa content-length.
     */
    public BytesResult getBytesInfo(String url, String referer,
                                    long maxBytes,
                                    boolean requireImage)
            throws IOException {
        try (Stream stream = openStream(url, referer)) {
            int status = stream.status;
            String type = stream.contentType;
            long length = stream.contentLength;
            String typeLower = type == null ? ""
                    : type.toLowerCase(java.util.Locale.US);
            if (requireImage && !typeLower.startsWith("image/")) {
                throw new IOException("HTTP " + status + ", tipe "
                        + (type == null || type.isEmpty()
                                ? "(kosong)" : type)
                        + ", bukan gambar, body tidak dibaca");
            }
            if (length > maxBytes) {
                throw new IOException("HTTP " + status + ", tipe "
                        + (type == null || type.isEmpty()
                                ? "(kosong)" : type)
                        + ", ukuran " + length + " byte melebihi "
                        + "batas " + maxBytes + ", body tidak dibaca");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = stream.input.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > maxBytes) {
                    throw new IOException("Respons melebihi batas "
                            + maxBytes + " byte");
                }
            }
            return new BytesResult(out.toByteArray(), status, type);
        }
    }

    private static void applyHeaders(Request.Builder builder,
                                     Map<String, String> headers) {
        for (Map.Entry<String, String> e : headers.entrySet()) {
            builder.header(e.getKey(), e.getValue());
        }
    }

    private void storeCookies(okhttp3.Response response) {
        for (String header : response.headers("Set-Cookie")) {
            HttpHeaders.storeSetCookie(cookies, header);
        }
    }

    private static Map<String, String> responseHeaders(
            okhttp3.Response response) {
        Map<String, String> headers = new LinkedHashMap<>();
        for (String name : response.headers().names()) {
            String value = response.header(name);
            if (value != null) {
                headers.put(name.toLowerCase(java.util.Locale.US), value);
            }
        }
        return headers;
    }

    private static String readText(okhttp3.Response response)
            throws IOException {
        ResponseBody body = response.body();
        if (body == null) return "";
        try (InputStream in = wrapGzip(response, body.byteStream())) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_TEXT_BYTES) break;
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static InputStream wrapGzip(okhttp3.Response response,
                                        InputStream raw)
            throws IOException {
        String encoding = response.header("Content-Encoding");
        if (encoding != null
                && encoding.toLowerCase(java.util.Locale.US)
                        .contains("gzip")) {
            return new GZIPInputStream(raw);
        }
        return raw;
    }

    /** Sensor URL untuk log: host + awal path, query dibuang. */
    public static String redact(String url) {
        if (url == null) return "";
        try {
            URL u = new URL(url);
            String path = u.getPath();
            if (path.length() > 70) path = path.substring(0, 70) + "...";
            return u.getProtocol() + "://" + u.getHost() + path
                    + (u.getQuery() != null ? "?<disensor>" : "");
        } catch (Exception e) {
            return "(url tidak valid)";
        }
    }
}
