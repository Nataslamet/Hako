package com.nata.scraper;

/**
 * State preview video di kartu hasil (v2.0.1), logika murni tanpa
 * Android supaya bisa dites di JVM (tests/PreviewStateTest.java).
 *
 * Pelajaran bug kotak hitam 25 Des 2026: preview kartu lama
 * (VideoView/SurfaceView, background hitam, tanpa poster/loading)
 * tampil hitam polos selama frame pertama belum tampil, padahal
 * layar penuh normal. Aturan di sini: poster + spinner tampil
 * selama frame pertama belum BENAR-BENAR tampil;
 * {@link #onPrepared()} saja tidak menyembunyikan poster — hanya
 * {@link #onFirstFrame()} (MEDIA_INFO_VIDEO_RENDERING_START).
 * Error/timeout/selesai kembali ke poster dengan pesan, tidak
 * pernah hitam menggantung. Event basi setelah {@link #stop()}
 * diabaikan.
 */
public final class PreviewState {

    public enum State {
        IDLE, LOADING, PLAYING, PAUSED, BUFFERING, ENDED, ERROR
    }

    private State state = State.IDLE;
    private boolean frameRendered = false;

    public State state() {
        return state;
    }

    public boolean frameRendered() {
        return frameRendered;
    }

    /** Poster thumbnail tampil menutupi area video. */
    public boolean posterVisible() {
        switch (state) {
            case LOADING:
            case ENDED:
            case ERROR:
                return true;
            case BUFFERING:
            case PAUSED:
                // Buffering/jeda sebelum frame pertama: poster
                // tetap. Di tengah video: frame terakhir tampil.
                return !frameRendered;
            default:
                return false;
        }
    }

    /** Indikator memuat tampil di atas poster/frame. */
    public boolean spinnerVisible() {
        return state == State.LOADING || state == State.BUFFERING;
    }

    /** Preview aktif (player boleh hidup). */
    public boolean isActive() {
        return state == State.LOADING || state == State.PLAYING
                || state == State.PAUSED
                || state == State.BUFFERING;
    }

    /** Mulai (atau putar lagi dari ENDED/ERROR): loading baru. */
    public void start() {
        state = State.LOADING;
        frameRendered = false;
    }

    /**
     * Player siap memutar, tapi frame pertama belum tentu tampil.
     * Sengaja TIDAK mengubah state: poster tetap menutupi area
     * video sampai onFirstFrame().
     */
    public void onPrepared() {
        // Lihat javadoc di atas — ini inti perbaikan v2.0.1.
    }

    /**
     * Frame pertama benar-benar tampil di layar. Bila datang
     * saat jeda pra-frame, frame tetap dicatat tapi jeda tidak
     * dibatalkan — kalau event ini dibuang, resume masuk
     * LOADING dengan poster+spinner menggantung di atas video
     * yang jalan (temuan review v2.0.1).
     */
    public void onFirstFrame() {
        if (state == State.LOADING || state == State.BUFFERING) {
            frameRendered = true;
            state = State.PLAYING;
        } else if (state == State.PAUSED) {
            frameRendered = true;
        }
    }

    public void onBufferingStart() {
        if (state == State.LOADING || state == State.PLAYING) {
            state = State.BUFFERING;
        }
    }

    public void onBufferingEnd() {
        if (state != State.BUFFERING) return;
        state = frameRendered ? State.PLAYING : State.LOADING;
    }

    public void pause() {
        if (state == State.PLAYING || state == State.BUFFERING) {
            state = State.PAUSED;
        }
    }

    public void resume() {
        if (state == State.PAUSED) {
            state = frameRendered ? State.PLAYING : State.LOADING;
        }
    }

    public void onCompletion() {
        if (isActive()) {
            state = State.ENDED;
        }
    }

    public void onError() {
        if (state != State.IDLE) {
            state = State.ERROR;
        }
    }

    /**
     * Frame pertama tidak kunjung tampil: sama seperti error.
     * PAUSED sengaja tidak kena — masa jeda pra-frame bukan
     * kegagalan memuat; timeout diatur ulang saat resume.
     */
    public void onTimeout() {
        if (state == State.LOADING || state == State.BUFFERING) {
            state = State.ERROR;
        }
    }

    /** Berhenti bersih; event basi sesudahnya diabaikan. */
    public void stop() {
        state = State.IDLE;
        frameRendered = false;
    }

    /**
     * Tinggi area preview mengikuti rasio video, dibatasi
     * [minHeight, maxHeight] (satuan sama dengan width, mis. px).
     * Dimensi video tidak diketahui -> maxHeight; lebar tidak
     * diketahui -> 360 (bawaan lama sebelum rasio diketahui).
     */
    public static int heightFor(int width, int videoWidth,
                                int videoHeight, int minHeight,
                                int maxHeight) {
        if (width <= 0) return 360;
        if (videoWidth <= 0 || videoHeight <= 0) return maxHeight;
        int height = Math.round((float) width * videoHeight
                / videoWidth);
        return Math.max(minHeight, Math.min(maxHeight, height));
    }
}
