package nl.johninnl.soundcloud;

import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;

/**
 * Real-time Mel-spectrum & bass analyzer driven directly by AudioTrack PCM & interpolated playback head.
 */
@SuppressWarnings("unused")
public final class RealtimeAudioAnalyzer {

    public static final int NUM_BARS = 40;
    private static final float SENSITIVITY = 1.0f;
    private static final float PREEMPHASIS = 0.85f;
    private static final float TILT_MAX = 10.0f;

    private static final int N_FFT = 2048;
    private static final double TARGET_SR = 22050.0;
    private static final float HEADROOM = 1.8f;
    private static final float MIN_DB = -30.0f;
    private static final float RUNNING_MAX_FLOOR = 3.0f;
    private static final double RUNNING_MAX_FALL_DB_PER_SEC = 0.6;

    private static final double ATTACK_TAU_SEC = 0.065;
    private static final double RELEASE_TAU_SEC = 0.135;
    private static final double BASS_TAU_SEC = 0.025;
    private static final long FRAME_COALESCE_NANOS = 4_000_000L;

    private static final int RING_SIZE = 0x40000;
    private static final int RING_MASK = RING_SIZE - 1;

    private static final float[] HANN_WINDOW = new float[N_FFT];
    private static final float[] RING = new float[RING_SIZE];
    private static final Object RING_LOCK = new Object();

    private static short[] shortScratch = new short[4096];
    private static float[] floatScratch = new float[4096];

    private static volatile boolean enabled;
    private static volatile boolean playing;
    private static volatile WeakReference<AudioTrack> activeTrackRef = new WeakReference<>(null);

    private static int sampleRate = 48000;
    private static int channels = 2;
    private static int encoding = AudioFormat.ENCODING_PCM_16BIT;
    private static long written;
    private static long segmentStart;
    private static long trackFramesWritten;
    private static long headBase;
    private static int segmentEpoch;
    private static long lastFeedElapsedMs;

    private static final float[] UI_RE = new float[N_FFT];
    private static final float[] UI_IM = new float[N_FFT];
    private static final float[] UI_RAW_BANDS = new float[NUM_BARS];
    private static final float[] UI_SMOOTHED = new float[NUM_BARS];
    private static float runningMax = RUNNING_MAX_FLOOR;
    private static float bassLevel = 0f;
    private static long lastAnalyzeNanos;
    private static boolean lastAnalyzeValid;
    private static int lastUiEpoch = -1;
    private static long lastObservedHead = -1L;
    private static long lastObservedHeadNanos;

    private static int fbSampleRate;
    private static int step = 1;
    private static float[][] melFb;
    private static int[] fLeft;
    private static int[] fRight;
    private static final float[] TILT = new float[NUM_BARS];

    static {
        for (int i = 0; i < N_FFT; i++) {
            HANN_WINDOW[i] = (float) (0.5 * (1.0 - Math.cos(2.0 * Math.PI * i / (N_FFT - 1))));
        }
        for (int b = 0; b < NUM_BARS; b++) {
            float frac = NUM_BARS > 1 ? (float) b / (NUM_BARS - 1) : 1f;
            TILT[b] = (float) Math.pow(10.0, (TILT_MAX / 10.0) * frac);
        }
    }

    private RealtimeAudioAnalyzer() {
    }

    public static void enable() {
        enabled = true;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void onPlayState(AudioTrack track, boolean isNowPlaying) {
        if (track == null) return;
        synchronized (RING_LOCK) {
            if (activeTrackRef.get() != track) {
                switchTrackLocked(track);
            }
        }
        playing = isNowPlaying;
        if (isNowPlaying) {
            LiquidGlassTabBar.wakeMiniPlayerVisualizer();
        }
    }

    public static void onFlush(AudioTrack track) {
        if (track == null) return;
        long head = readPlaybackHeadSafe(track);
        synchronized (RING_LOCK) {
            if (activeTrackRef.get() != track) {
                switchTrackLocked(track);
            } else {
                segmentStart = written;
                trackFramesWritten = 0L;
                headBase = head;
                segmentEpoch++;
            }
        }
    }

    public static void onRelease(AudioTrack track) {
        if (track == null) return;
        synchronized (RING_LOCK) {
            if (activeTrackRef.get() == track) {
                activeTrackRef = new WeakReference<>(null);
                playing = false;
                resetRingLocked();
            }
        }
    }

    public static void feedBuffer(AudioTrack track, ByteBuffer slice) {
        if (track == null || slice == null || !slice.hasRemaining()) return;
        int enc = track.getAudioFormat();
        if (enc != AudioFormat.ENCODING_PCM_16BIT && enc != AudioFormat.ENCODING_PCM_FLOAT) return;

        if (slice.order() == null) slice.order(ByteOrder.nativeOrder());

        synchronized (RING_LOCK) {
            prepareTrackLocked(track, enc);
            int chCount = Math.max(1, channels);
            if (enc == AudioFormat.ENCODING_PCM_16BIT) {
                ShortBuffer sb = slice.asShortBuffer();
                int total = sb.remaining();
                if (total <= 0) return;
                if (shortScratch.length < total) shortScratch = new short[total];
                sb.get(shortScratch, 0, total);
                pushShortsLocked(shortScratch, 0, total, chCount);
            } else {
                FloatBuffer fb = slice.asFloatBuffer();
                int total = fb.remaining();
                if (total <= 0) return;
                if (floatScratch.length < total) floatScratch = new float[total];
                fb.get(floatScratch, 0, total);
                pushFloatsLocked(floatScratch, 0, total, chCount);
            }
        }
    }

    public static void feedBytes(AudioTrack track, byte[] data, int offsetBytes, int bytesWritten) {
        if (track == null || data == null || bytesWritten <= 1) return;
        int enc = track.getAudioFormat();
        if (enc != AudioFormat.ENCODING_PCM_16BIT) return;

        synchronized (RING_LOCK) {
            prepareTrackLocked(track, enc);
            int chCount = Math.max(1, channels);
            int frameBytes = chCount * 2;
            int frames = Math.min(bytesWritten, data.length - offsetBytes) / frameBytes;
            if (frames <= 0) return;
            boolean le = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
            float norm = 32768f * chCount;
            for (int i = 0; i < frames; i++) {
                int base = offsetBytes + i * frameBytes;
                float sum = 0f;
                for (int c = 0; c < chCount; c++) {
                    int p = base + c * 2;
                    int b0 = data[p] & 0xFF;
                    int b1 = data[p + 1] & 0xFF;
                    short s = (short) (le ? (b0 | (b1 << 8)) : ((b0 << 8) | b1));
                    sum += s;
                }
                RING[(int) (written & RING_MASK)] = sum / norm;
                written++;
                trackFramesWritten++;
            }
            lastFeedElapsedMs = SystemClock.elapsedRealtime();
        }
    }

    public static void feedFloats(AudioTrack track, float[] data, int offsetFloats, int floatsWritten) {
        if (track == null || data == null || floatsWritten <= 0) return;
        int enc = track.getAudioFormat();
        if (enc != AudioFormat.ENCODING_PCM_FLOAT) return;

        synchronized (RING_LOCK) {
            prepareTrackLocked(track, enc);
            int chCount = Math.max(1, channels);
            int total = Math.min(floatsWritten, data.length - offsetFloats);
            pushFloatsLocked(data, offsetFloats, total, chCount);
        }
    }

    public static boolean isPlaying() {
        if (!enabled) return false;
        AudioTrack track = activeTrackRef.get();
        if (track == null) return false;
        try {
            if (track.getState() == AudioTrack.STATE_UNINITIALIZED) return false;
            return track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING || playing;
        } catch (Throwable ignored) {
            return playing;
        }
    }

    public static float getBassLevel() {
        return bassLevel;
    }

    public static boolean sampleBands(float[] outBars) {
        if (!enabled || outBars == null || outBars.length < NUM_BARS) return false;

        long nowNanos = System.nanoTime();
        if (lastAnalyzeNanos != 0L && (nowNanos - lastAnalyzeNanos) < FRAME_COALESCE_NANOS) {
            if (lastAnalyzeValid) {
                System.arraycopy(UI_SMOOTHED, 0, outBars, 0, NUM_BARS);
            }
            return lastAnalyzeValid;
        }

        AudioTrack track = activeTrackRef.get();
        if (track == null) {
            lastAnalyzeNanos = nowNanos;
            lastAnalyzeValid = false;
            return false;
        }

        boolean trackPlaying;
        long head;
        try {
            if (track.getState() == AudioTrack.STATE_UNINITIALIZED) {
                lastAnalyzeNanos = nowNanos;
                lastAnalyzeValid = false;
                return false;
            }
            trackPlaying = track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
            head = Integer.toUnsignedLong(track.getPlaybackHeadPosition());
        } catch (Throwable ignored) {
            lastAnalyzeNanos = nowNanos;
            lastAnalyzeValid = false;
            return false;
        }

        if ((!trackPlaying && !playing)
                || (SystemClock.elapsedRealtime() - lastFeedElapsedMs > 1500L && !trackPlaying)) {
            lastAnalyzeNanos = nowNanos;
            lastAnalyzeValid = false;
            return false;
        }

        int localSr;
        int localStep;

        synchronized (RING_LOCK) {
            if (written <= segmentStart || sampleRate <= 0) {
                lastAnalyzeNanos = nowNanos;
                lastAnalyzeValid = false;
                return false;
            }
            localSr = sampleRate;
            localStep = Math.max(1, (int) Math.round(localSr / TARGET_SR));

            if (lastUiEpoch != segmentEpoch || head != lastObservedHead) {
                lastUiEpoch = segmentEpoch;
                lastObservedHead = head;
                lastObservedHeadNanos = nowNanos;
            }

            long smoothHead = head;
            if (trackPlaying && lastObservedHeadNanos > 0L) {
                long dtHeadNanos = Math.max(0L, nowNanos - lastObservedHeadNanos);
                long extra = Math.min(localSr / 20L, Math.round((dtHeadNanos / 1e9) * localSr));
                smoothHead = head + extra;
            }

            if (head < headBase) {
                headBase = 0L;
            }
            long playedFrames = Math.max(0L, smoothHead - headBase);
            if (playedFrames > trackFramesWritten) {
                playedFrames = trackFramesWritten;
            }

            long halLatency = localSr / 28L;
            long sampleIdx = Math.max(segmentStart, segmentStart + playedFrames - halLatency);
            if (sampleIdx > written) sampleIdx = written;

            long minValid = Math.max(segmentStart, written - RING_SIZE);
            if (sampleIdx < minValid) sampleIdx = minValid;

            long halfSpan = ((long) localStep * N_FFT) / 2L;
            long startSample = sampleIdx - halfSpan;

            float prev = 0f;
            for (int i = 0; i < N_FFT; i++) {
                long idx = startSample + (long) i * localStep;
                float s = (idx >= minValid && idx < written) ? RING[(int) (idx & RING_MASK)] : 0f;
                float emphasized = s - PREEMPHASIS * prev;
                prev = s;
                UI_RE[i] = emphasized * HANN_WINDOW[i];
                UI_IM[i] = 0f;
            }
        }

        ensureFilterbank(localSr, localStep);
        fft(UI_RE, UI_IM);

        float frameMax = 1e-10f;
        for (int b = 0; b < NUM_BARS; b++) {
            float[] weights = melFb[b];
            int left = fLeft[b];
            int right = fRight[b];
            float sum = 0f;
            for (int k = left; k < right; k++) {
                float w = weights[k];
                if (w > 0f) {
                    float mag2 = UI_RE[k] * UI_RE[k] + UI_IM[k] * UI_IM[k];
                    sum += mag2 * w;
                }
            }
            sum *= TILT[b];
            if (sum > frameMax) frameMax = sum;
            UI_RAW_BANDS[b] = sum;
        }

        double dtSec = lastAnalyzeNanos == 0L
                ? 0.016
                : Math.min(1.0, Math.max(0.0, (nowNanos - lastAnalyzeNanos) / 1e9));
        lastAnalyzeNanos = nowNanos;

        float decay = (float) Math.pow(10.0, (-RUNNING_MAX_FALL_DB_PER_SEC * dtSec) / 10.0);
        runningMax = Math.max(RUNNING_MAX_FLOOR, Math.max(frameMax, runningMax * decay));

        int bassBins = Math.max(1, Math.min(NUM_BARS, Math.max(2, NUM_BARS / 6)));
        float bassSum = 0f;
        float denom = runningMax * HEADROOM;

        for (int b = 0; b < NUM_BARS; b++) {
            float db = (float) (10.0 * Math.log10(Math.max(1e-12, UI_RAW_BANDS[b] / denom)));
            float norm = (db - MIN_DB) / 30.0f;
            if (norm < 0f) norm = 0f;
            else if (norm > 1f) norm = 1f;

            if (b < bassBins) bassSum += norm;

            float scaled = norm * SENSITIVITY;
            if (scaled > 1f) scaled = 1f;
            UI_RAW_BANDS[b] = scaled;
        }

        float rawBass = bassSum / bassBins;
        if (dtSec > 0.25) {
            bassLevel = rawBass;
            System.arraycopy(UI_RAW_BANDS, 0, UI_SMOOTHED, 0, NUM_BARS);
        } else {
            float bassAlpha = (float) (1.0 - Math.exp(-dtSec / BASS_TAU_SEC));
            bassLevel += (rawBass - bassLevel) * bassAlpha;

            float attackAlpha = (float) (1.0 - Math.exp(-dtSec / ATTACK_TAU_SEC));
            float releaseAlpha = (float) (1.0 - Math.exp(-dtSec / RELEASE_TAU_SEC));
            for (int b = 0; b < NUM_BARS; b++) {
                float cur = UI_SMOOTHED[b];
                float target = UI_RAW_BANDS[b];
                float alpha = target >= cur ? attackAlpha : releaseAlpha;
                UI_SMOOTHED[b] = cur + (target - cur) * alpha;
            }
        }

        lastAnalyzeValid = true;
        System.arraycopy(UI_SMOOTHED, 0, outBars, 0, NUM_BARS);
        return true;
    }

    private static void prepareTrackLocked(AudioTrack track, int enc) {
        boolean wake = false;
        if (activeTrackRef.get() != track) {
            switchTrackLocked(track);
            wake = true;
        }
        int sr = track.getSampleRate();
        int ch = track.getChannelCount();
        if (sr > 0) sampleRate = sr;
        if (ch > 0) channels = ch;
        encoding = enc;
        if (wake) {
            LiquidGlassTabBar.wakeMiniPlayerVisualizer();
        }
    }

    private static void switchTrackLocked(AudioTrack track) {
        activeTrackRef = new WeakReference<>(track);
        int sr = track.getSampleRate();
        int ch = track.getChannelCount();
        if (sr > 0) sampleRate = sr;
        if (ch > 0) channels = ch;
        encoding = track.getAudioFormat();
        segmentStart = written;
        trackFramesWritten = 0L;
        headBase = readPlaybackHeadSafe(track);
        segmentEpoch++;
    }

    private static long readPlaybackHeadSafe(AudioTrack track) {
        try {
            if (track.getState() == AudioTrack.STATE_UNINITIALIZED) return 0L;
            return Integer.toUnsignedLong(track.getPlaybackHeadPosition());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static void pushShortsLocked(short[] src, int offset, int totalShorts, int chCount) {
        int frames = totalShorts / chCount;
        float norm = 32768f * chCount;
        for (int i = 0; i < frames; i++) {
            int base = offset + i * chCount;
            float sum = 0f;
            for (int c = 0; c < chCount; c++) {
                sum += src[base + c];
            }
            RING[(int) (written & RING_MASK)] = sum / norm;
            written++;
            trackFramesWritten++;
        }
        lastFeedElapsedMs = SystemClock.elapsedRealtime();
    }

    private static void pushFloatsLocked(float[] src, int offset, int totalFloats, int chCount) {
        int frames = totalFloats / chCount;
        for (int i = 0; i < frames; i++) {
            int base = offset + i * chCount;
            float sum = 0f;
            for (int c = 0; c < chCount; c++) {
                sum += src[base + c];
            }
            RING[(int) (written & RING_MASK)] = sum / chCount;
            written++;
            trackFramesWritten++;
        }
        lastFeedElapsedMs = SystemClock.elapsedRealtime();
    }

    private static void resetRingLocked() {
        written = 0L;
        segmentStart = 0L;
        trackFramesWritten = 0L;
        headBase = 0L;
        segmentEpoch++;
        lastFeedElapsedMs = 0L;
        lastAnalyzeNanos = 0L;
        lastAnalyzeValid = false;
        runningMax = RUNNING_MAX_FLOOR;
        bassLevel = 0f;
        Arrays.fill(UI_SMOOTHED, 0f);
    }

    private static void ensureFilterbank(int sr, int newStep) {
        if (fbSampleRate == sr && step == newStep && melFb != null) return;
        fbSampleRate = sr;
        step = newStep;
        double effSr = (double) sr / step;
        double fMax = effSr * 0.5;
        double melLow = hzToMel(0.0);
        double melHigh = hzToMel(fMax);

        int nPoints = NUM_BARS + 2;
        double[] hz = new double[nPoints];
        int[] bins = new int[nPoints];
        for (int i = 0; i < nPoints; i++) {
            double m = melLow + i * (melHigh - melLow) / (NUM_BARS + 1);
            hz[i] = melToHz(m);
            bins[i] = (int) Math.floor((N_FFT + 1) * hz[i] / effSr);
        }

        int nBins = N_FFT / 2 + 1;
        melFb = new float[NUM_BARS][nBins];
        fLeft = new int[NUM_BARS];
        fRight = new int[NUM_BARS];

        for (int m = 1; m <= NUM_BARS; m++) {
            int idx = m - 1;
            int left = bins[m - 1];
            int center = bins[m];
            int right = Math.min(bins[m + 1], nBins);
            fLeft[idx] = left;
            fRight[idx] = right;

            double norm = 2.0 / Math.max(1e-9, hz[m + 1] - hz[m - 1]);
            for (int k = left; k < center && k < nBins; k++) {
                if (center != left) {
                    melFb[idx][k] = (float) (((double) (k - left) / (center - left)) * norm);
                }
            }
            for (int k = center; k < right; k++) {
                if (bins[m + 1] != center) {
                    melFb[idx][k] = (float) (((double) (bins[m + 1] - k) / (bins[m + 1] - center)) * norm);
                }
            }
        }
    }

    private static double hzToMel(double f) {
        if (f >= 1000.0) {
            double logStep = Math.log(6.4) / 27.0;
            return 15.0 + Math.log(f / 1000.0) / logStep;
        }
        return f / 66.66666666666667;
    }

    private static double melToHz(double m) {
        if (m >= 15.0) {
            double logStep = Math.log(6.4) / 27.0;
            return 1000.0 * Math.exp((m - 15.0) * logStep);
        }
        return m * 66.66666666666667;
    }

    private static void fft(float[] re, float[] im) {
        int n = re.length;
        int j = 0;
        for (int i = 1; i < n; i++) {
            int bit = n >> 1;
            while (j >= bit) {
                j -= bit;
                bit >>= 1;
            }
            j += bit;
            if (i < j) {
                float tr = re[i];
                float ti = im[i];
                re[i] = re[j];
                im[i] = im[j];
                re[j] = tr;
                im[j] = ti;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            int half = len >> 1;
            double ang = -2.0 * Math.PI / len;
            float wStepR = (float) Math.cos(ang);
            float wStepI = (float) Math.sin(ang);
            for (int i = 0; i < n; i += len) {
                float wR = 1f;
                float wI = 0f;
                for (int k = 0; k < half; k++) {
                    int even = i + k;
                    int odd = even + half;
                    float oR = re[odd] * wR - im[odd] * wI;
                    float oI = re[odd] * wI + im[odd] * wR;
                    re[odd] = re[even] - oR;
                    im[odd] = im[even] - oI;
                    re[even] += oR;
                    im[even] += oI;
                    float nextWR = wR * wStepR - wI * wStepI;
                    wI = wR * wStepI + wI * wStepR;
                    wR = nextWR;
                }
            }
        }
    }
}