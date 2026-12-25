import com.nata.scraper.PreviewState;

/**
 * Tes JVM state preview video di kartu (v2.0.1), tanpa jaringan.
 * Bug Nata 25 Des 2026 14:34 WIB: preview TikTok di kartu tampil
 * kotak hitam polos (VideoView tanpa poster/loading), layar penuh
 * normal. Aturan yang dikunci di sini: poster + spinner tampil
 * selama frame pertama belum benar-benar tampil; onPrepared saja
 * TIDAK menyembunyikan poster; error/selesai kembali ke poster
 * dengan pesan, tidak pernah hitam menggantung.
 * Jalankan:
 *   javac -encoding UTF-8 -d /tmp/hako-test \
 *     app/src/main/java/com/nata/scraper/PreviewState.java \
 *     tests/PreviewStateTest.java
 *   java -cp /tmp/hako-test PreviewStateTest
 */
public final class PreviewStateTest {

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
        PreviewState s = new PreviewState();
        expect(PreviewState.State.IDLE, s.state(), "awal idle");
        expect(false, s.posterVisible(), "idle tanpa poster");
        expect(false, s.spinnerVisible(), "idle tanpa spinner");

        // Mulai preview: poster + spinner, belum ada frame.
        s.start();
        expect(PreviewState.State.LOADING, s.state(), "start loading");
        expect(true, s.posterVisible(), "loading poster tampil");
        expect(true, s.spinnerVisible(), "loading spinner tampil");
        expect(false, s.frameRendered(), "loading belum ada frame");

        // onPrepared BUKAN frame pertama: poster tetap tampil.
        // Ini inti bug kotak hitam v2.0.0.
        s.onPrepared();
        expect(PreviewState.State.LOADING, s.state(),
                "prepared tetap loading");
        expect(true, s.posterVisible(),
                "prepared poster TIDAK hilang");
        expect(true, s.spinnerVisible(), "prepared spinner tetap");

        // Buffering sebelum frame pertama: tetap poster+spinner.
        s.onBufferingStart();
        expect(true, s.posterVisible(), "buffering awal poster");
        s.onBufferingEnd();
        expect(PreviewState.State.LOADING, s.state(),
                "buffering selesai sebelum frame = loading");
        expect(true, s.posterVisible(), "poster masih tampil");

        // Frame pertama benar-benar tampil: poster+spinner hilang.
        s.onFirstFrame();
        expect(PreviewState.State.PLAYING, s.state(), "frame playing");
        expect(false, s.posterVisible(), "playing poster hilang");
        expect(false, s.spinnerVisible(), "playing spinner hilang");
        expect(true, s.frameRendered(), "frame tercatat");

        // Buffering di tengah: spinner muncul, frame tetap (bukan
        // poster, bukan hitam polos tanpa penjelasan).
        s.onBufferingStart();
        expect(PreviewState.State.BUFFERING, s.state(), "buffering");
        expect(true, s.spinnerVisible(), "buffering spinner");
        expect(false, s.posterVisible(), "buffering frame tetap");
        s.onBufferingEnd();
        expect(PreviewState.State.PLAYING, s.state(),
                "buffering selesai playing lagi");
        expect(false, s.spinnerVisible(), "spinner hilang lagi");

        // Jeda/putar lewat ketuk area preview.
        s.pause();
        expect(PreviewState.State.PAUSED, s.state(), "pause");
        expect(false, s.posterVisible(), "pause frame tetap tampil");
        expect(false, s.spinnerVisible(), "pause tanpa spinner");
        s.resume();
        expect(PreviewState.State.PLAYING, s.state(), "resume");

        // Selesai: kembali ke poster + ajakan putar lagi.
        s.onCompletion();
        expect(PreviewState.State.ENDED, s.state(), "ended");
        expect(true, s.posterVisible(), "ended poster tampil");
        expect(false, s.spinnerVisible(), "ended tanpa spinner");

        // Putar lagi dari ended = loading baru, frame direset.
        s.start();
        expect(PreviewState.State.LOADING, s.state(), "restart loading");
        expect(false, s.frameRendered(), "restart frame reset");
        expect(true, s.posterVisible(), "restart poster");

        // Error sebelum frame: poster + pesan, bukan hitam.
        s.onError();
        expect(PreviewState.State.ERROR, s.state(), "error");
        expect(true, s.posterVisible(), "error poster tampil");
        expect(false, s.spinnerVisible(), "error tanpa spinner");

        // Timeout frame pertama diperlakukan sama seperti error.
        PreviewState t = new PreviewState();
        t.start();
        t.onPrepared();
        t.onTimeout();
        expect(PreviewState.State.ERROR, t.state(), "timeout error");
        expect(true, t.posterVisible(), "timeout poster tampil");

        // Event basi setelah stop tidak menghidupkan preview.
        PreviewState u = new PreviewState();
        u.start();
        u.stop();
        expect(PreviewState.State.IDLE, u.state(), "stop idle");
        u.onFirstFrame();
        u.onPrepared();
        u.onError();
        expect(PreviewState.State.IDLE, u.state(),
                "event basi setelah stop diabaikan");
        expect(false, u.posterVisible(), "idle poster sembunyi");

        // Jeda SEBELUM frame pertama (temuan review v2.0.1):
        // buffering pra-frame lalu ketuk jeda. Poster harus tetap
        // tampil (belum ada frame), dan frame pertama yang datang
        // saat PAUSED harus tercatat tanpa membatalkan jeda —
        // kalau dibuang, resume masuk LOADING dengan poster+
        // spinner menggantung di atas video yang jalan.
        PreviewState p = new PreviewState();
        p.start();
        p.onBufferingStart();
        p.pause();
        expect(PreviewState.State.PAUSED, p.state(),
                "jeda pra-frame paused");
        expect(true, p.posterVisible(),
                "jeda pra-frame poster tetap tampil");
        expect(false, p.spinnerVisible(),
                "jeda pra-frame tanpa spinner");
        expect(false, p.frameRendered(),
                "jeda pra-frame belum ada frame");
        p.onFirstFrame();
        expect(PreviewState.State.PAUSED, p.state(),
                "frame saat jeda tetap paused");
        expect(true, p.frameRendered(),
                "frame saat jeda tercatat");
        expect(false, p.posterVisible(),
                "frame saat jeda poster hilang");
        p.resume();
        expect(PreviewState.State.PLAYING, p.state(),
                "resume setelah frame = playing");
        expect(false, p.posterVisible(), "resume poster hilang");
        expect(false, p.spinnerVisible(), "resume tanpa spinner");

        // Variasi tanpa frame pertama: jeda tidak boleh dihitung
        // timeout; resume kembali loading poster+spinner, lalu
        // timeout setelah resume tetap jadi error berposter.
        PreviewState q = new PreviewState();
        q.start();
        q.onBufferingStart();
        q.pause();
        q.onTimeout();
        expect(PreviewState.State.PAUSED, q.state(),
                "timeout tidak menghitung masa jeda");
        q.resume();
        expect(PreviewState.State.LOADING, q.state(),
                "resume tanpa frame = loading");
        expect(true, q.posterVisible(),
                "resume tanpa frame poster tampil");
        expect(true, q.spinnerVisible(),
                "resume tanpa frame spinner tampil");
        q.onTimeout();
        expect(PreviewState.State.ERROR, q.state(),
                "timeout setelah resume error");
        expect(true, q.posterVisible(),
                "timeout setelah resume poster tampil");

        // Tinggi area preview mengikuti rasio, dibatasi min-maks.
        // Portrait 9:16 di lebar 360: 640 -> dibatasi maks 520.
        expect(520, PreviewState.heightFor(360, 720, 1280, 200, 520),
                "portrait dibatasi maks");
        // Landscape 16:9 di lebar 360: 202 (di atas min 200).
        expect(203, PreviewState.heightFor(360, 1280, 720, 200, 520),
                "landscape mengikuti rasio");
        // Sangat lebar: dibatasi min.
        expect(200, PreviewState.heightFor(360, 2560, 720, 200, 520),
                "ultra-wide dibatasi min");
        // Dimensi tidak diketahui: tinggi awal wajar (maks).
        expect(520, PreviewState.heightFor(360, 0, 0, 200, 520),
                "dimensi nol pakai maks");
        expect(360, PreviewState.heightFor(0, 720, 1280, 200, 520),
                "lebar nol pakai bawaan");

        // Layar penuh: muat tanpa melar, sisa ruang hitam.
        // Video 9:16 di layar portrait 1080x2400: lebar penuh,
        // tinggi 1920 (tidak ditarik ke 2400).
        int[] fit = PreviewState.fitWithin(1080, 2400, 720, 1280);
        expect(1080, fit[0], "fit 9:16 lebar");
        expect(1920, fit[1], "fit 9:16 tinggi tidak melar");
        // Video 16:9 di layar landscape 2400x1080: tinggi penuh.
        fit = PreviewState.fitWithin(2400, 1080, 1280, 720);
        expect(1920, fit[0], "fit 16:9 lebar tidak melar");
        expect(1080, fit[1], "fit 16:9 tinggi");
        // Video 16:9 di layar portrait: lebar penuh, tinggi 608.
        fit = PreviewState.fitWithin(1080, 2400, 1280, 720);
        expect(1080, fit[0], "fit 16:9 portrait lebar");
        expect(608, fit[1], "fit 16:9 portrait tinggi");
        // Dimensi video tidak diketahui: ukuran wadah.
        fit = PreviewState.fitWithin(1080, 2400, 0, 0);
        expect(1080, fit[0], "fit tak diketahui lebar");
        expect(2400, fit[1], "fit tak diketahui tinggi");

        System.out.println("PreviewStateTest " + checks + "/"
                + checks + " PASS");
    }
}
