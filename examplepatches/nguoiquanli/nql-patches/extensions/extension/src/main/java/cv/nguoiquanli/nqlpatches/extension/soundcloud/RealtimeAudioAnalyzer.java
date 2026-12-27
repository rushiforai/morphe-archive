package cv.nguoiquanli.nqlpatches.extension.soundcloud;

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
 * Real-time Mel-spectrum & multi-band onset analyzer driven directly by AudioTrack PCM.
 */
@SuppressWarnings("unused")
public final class RealtimeAudioAnalyzer {

    public static final int NUM_BARS = 40;
    public static final int MAX_BARS = 128;

    public static final int SRC_BASS = 0;
    public static final int SRC_KICK = 1;
    public static final int SRC_SNARE = 2;
    public static final int SRC_HIHAT = 3;
    public static final int SRC_ALL = 4;

    private static final int N_FFT = 2048;
    private static final double TARGET_SR = 22050.0;
    private static final float HEADROOM = 1.8f;
    private static final float RUNNING_MAX_FLOOR = 3.0f;
    private static final double RUNNING_MAX_FALL_DB_PER_SEC = 0.6;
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
    private static final float[] UI_RAW_BANDS = new float[MAX_BARS];
    private static final float[] UI_SMOOTHED = new float[MAX_BARS];
    private static final float[] TILT = new float[MAX_BARS];

    // Onset FFT buffers (native sample rate, no downsampling -> crisp hi-hat & snare bands)
    private static final float[] O_RE = new float[N_FFT];
    private static final float[] O_IM = new float[N_FFT];
    private static final float[] SRC_LEVEL = new float[5];
    private static final float[] RANGE_MAX_DB = new float[4];
    private static boolean srcPrimed;
    private static boolean lastOnsetComputed;

    private static float runningMax = RUNNING_MAX_FLOOR;
    private static float bassLevel = 0f;
    private static long lastAnalyzeNanos;
    private static boolean lastAnalyzeValid;
    private static int lastCfgVersion = -1;
    private static int lastBarCount = -1;
    private static int lastUiEpoch = -1;
    private static long lastObservedHead = -1L;
    private static long lastObservedHeadNanos;

    private static int fbSampleRate;
    private static int fbBarCount;
    private static float fbTiltMax = Float.NaN;
    private static int step = 1;
    private static float[][] melFb;
    private static int[] fLeft;
    private static int[] fRight;

    static {
        for (int i = 0; i < N_FFT; i++) {
            HANN_WINDOW[i] = (float) (0.5 * (1.0 - Math.cos(2.0 * Math.PI * i / (N_FFT - 1))));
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

    public static float getSourceLevel(int source) {
        if (source <= SRC_BASS || source > SRC_ALL) {
            return bassLevel;
        }
        return srcPrimed ? SRC_LEVEL[source] : Float.NaN;
    }

    /** Legacy 40-bar API kept for LiquidGlassTabBar binary compatibility. */
    public static boolean sampleBands(float[] outBars) {
        if (outBars == null) return false;
        int count = Math.min(outBars.length, NUM_BARS);
        return sampleBands(outBars, count, false);
    }

    public static boolean sampleBands(float[] outBars, int requestedBars, boolean needOnsetSources) {
        if (!enabled || outBars == null || requestedBars <= 0) return false;
        int barCount = Math.max(1, Math.min(outBars.length, Math.min(MAX_BARS, requestedBars)));
        VisualizerConfig.Snapshot cfg = VisualizerConfig.get();

        long nowNanos = System.nanoTime();
        boolean canReuse = lastAnalyzeNanos != 0L
                && (nowNanos - lastAnalyzeNanos) < FRAME_COALESCE_NANOS
                && lastCfgVersion == cfg.version
                && lastBarCount == barCount
                && (!needOnsetSources || lastOnsetComputed);
        if (canReuse) {
            if (lastAnalyzeValid) {
                System.arraycopy(UI_SMOOTHED, 0, outBars, 0, barCount);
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
        long localSampleIdx;
        long localMinValid;
        long localWritten;
        float preemph = cfg.preemphasis;

        synchronized (RING_LOCK) {
            if (written <= segmentStart || sampleRate <= 0) {
                lastAnalyzeNanos = nowNanos;
                lastAnalyzeValid = false;
                return false;
            }
            localSr = sampleRate;
            localStep = Math.max(1, (int) Math.round(localSr / TARGET_SR));
            localWritten = written;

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
            long userOffsetFrames = Math.round((cfg.audioOffsetMs / 1000.0) * localSr);
            long sampleIdx = segmentStart + playedFrames - halLatency - userOffsetFrames;
            if (sampleIdx < segmentStart) sampleIdx = segmentStart;
            if (sampleIdx > localWritten) sampleIdx = localWritten;

            long minValid = Math.max(segmentStart, localWritten - RING_SIZE);
            if (sampleIdx < minValid) sampleIdx = minValid;

            localSampleIdx = sampleIdx;
            localMinValid = minValid;

            long halfSpan = ((long) localStep * N_FFT) / 2L;
            long startSample = sampleIdx - halfSpan;

            float prev = 0f;
            for (int i = 0; i < N_FFT; i++) {
                long idx = startSample + (long) i * localStep;
                float s = (idx >= minValid && idx < localWritten) ? RING[(int) (idx & RING_MASK)] : 0f;
                float emphasized = s - preemph * prev;
                prev = s;
                UI_RE[i] = emphasized * HANN_WINDOW[i];
                UI_IM[i] = 0f;
            }

            if (needOnsetSources) {
                long oStart = localSampleIdx - (N_FFT / 2);
                for (int i = 0; i < N_FFT; i++) {
                    long idx = oStart + i;
                    float s = (idx >= localMinValid && idx < localWritten) ? RING[(int) (idx & RING_MASK)] : 0f;
                    O_RE[i] = s * HANN_WINDOW[i];
                    O_IM[i] = 0f;
                }
            }
        }

        boolean barCountChanged = (lastBarCount != barCount);
        ensureFilterbank(localSr, localStep, barCount, cfg.tiltMax);
        fft(UI_RE, UI_IM);

        float frameMax = 1e-10f;
        for (int b = 0; b < barCount; b++) {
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

        int bassBins = Math.max(1, Math.min(barCount, Math.max(2, barCount / 6)));
        float bassSum = 0f;
        float denom = runningMax * HEADROOM;
        float minDb = cfg.minDb;
        float spanDb = Math.max(6.0f, -minDb);
        float sens = cfg.sensitivity;

        for (int b = 0; b < barCount; b++) {
            float db = (float) (10.0 * Math.log10(Math.max(1e-12, UI_RAW_BANDS[b] / denom)));
            float norm = (db - minDb) / spanDb;
            if (norm < 0f) norm = 0f;
            else if (norm > 1f) norm = 1f;

            if (b < bassBins) bassSum += norm;

            float scaled = norm * sens;
            if (scaled > 1f) scaled = 1f;
            UI_RAW_BANDS[b] = scaled;
        }

        float rawBass = bassSum / bassBins;
        if (dtSec > 0.25 || barCountChanged) {
            bassLevel = rawBass;
            System.arraycopy(UI_RAW_BANDS, 0, UI_SMOOTHED, 0, barCount);
            if (barCount < MAX_BARS) {
                Arrays.fill(UI_SMOOTHED, barCount, MAX_BARS, 0f);
            }
        } else {
            double attackTau = Math.max(0.005, cfg.attackMs / 1000.0);
            double releaseTau = Math.max(0.010, cfg.releaseMs / 1000.0);
            float bassAlpha = (float) (1.0 - Math.exp(-dtSec / BASS_TAU_SEC));
            bassLevel += (rawBass - bassLevel) * bassAlpha;

            float attackAlpha = (float) (1.0 - Math.exp(-dtSec / attackTau));
            float releaseAlpha = (float) (1.0 - Math.exp(-dtSec / releaseTau));
            for (int b = 0; b < barCount; b++) {
                float cur = UI_SMOOTHED[b];
                float target = UI_RAW_BANDS[b];
                float alpha = target >= cur ? attackAlpha : releaseAlpha;
                UI_SMOOTHED[b] = cur + (target - cur) * alpha;
            }
        }

        if (needOnsetSources) {
            updateSourceLevels(localSr, dtSec);
            lastOnsetComputed = true;
        } else {
            lastOnsetComputed = false;
        }

        lastCfgVersion = cfg.version;
        lastBarCount = barCount;
        lastAnalyzeValid = true;
        System.arraycopy(UI_SMOOTHED, 0, outBars, 0, barCount);
        return true;
    }

    /** Exact ExteraGram BeatDetector multi-band source extraction (Kick, Snare, Hi-hat, Overall). */
    private static void updateSourceLevels(int sr, double dtSec) {
        fft(O_RE, O_IM);
        double hzPerBin = (double) sr / N_FFT;
        float nyq = (sr * 0.5f) - 500f;
        float fallDb = (float) (0.6 * Math.min(1.0, Math.max(0.0, dtSec)));

        // Kick: 35-120 Hz
        float kickDb = bandDb(35f, 120f, hzPerBin);
        SRC_LEVEL[SRC_KICK] = scaledDb(0, kickDb, fallDb);

        // Hi-hat: 7000-16000 Hz
        float hiMax = Math.max(7500f, Math.min(16000f, nyq));
        float hiDb = bandDb(7000f, hiMax, hzPerBin);
        SRC_LEVEL[SRC_HIHAT] = scaledDb(1, hiDb, fallDb);

        // Overall loudness: 30 Hz - Nyquist-500 Hz
        float allDb = bandDb(30f, Math.max(200f, nyq), hzPerBin);
        SRC_LEVEL[SRC_ALL] = scaledDb(2, allDb, fallDb);

        // Snare: 1500-5000 Hz gated by energy ratio over hi-hat band
        float snareDb = bandDb(1500f, 5000f, hzPerBin);
        float snareScaled = scaledDb(3, snareDb, fallDb);
        float ratio = (snareDb - hiDb) / 30f + 0.5f;
        ratio = Math.max(0f, Math.min(1f, ratio));
        float targetSnare = snareScaled > 0.2f ? ratio : 0f;

        if (!srcPrimed) {
            SRC_LEVEL[SRC_SNARE] = targetSnare;
            srcPrimed = true;
        } else {
            float alpha = (float) (1.0 - Math.exp(-dtSec / 0.025));
            SRC_LEVEL[SRC_SNARE] += (targetSnare - SRC_LEVEL[SRC_SNARE]) * alpha;
        }
    }

    private static float bandDb(float lowHz, float highHz, double hzPerBin) {
        if (hzPerBin <= 0.0 || highHz <= lowHz) return -90f;
        int from = Math.max(1, (int) Math.floor(lowHz / hzPerBin));
        int to = Math.min(N_FFT / 2, (int) Math.ceil(highHz / hzPerBin));
        double power = 1e-9;
        for (int k = from; k <= to; k++) {
            float re = O_RE[k];
            float im = O_IM[k];
            power += (double) (re * re + im * im);
        }
        return (float) (10.0 * Math.log10(power));
    }

    private static float scaledDb(int slot, float db, float fallDb) {
        float peak = srcPrimed ? Math.max(db, RANGE_MAX_DB[slot] - fallDb) : db;
        RANGE_MAX_DB[slot] = peak;
        float norm = (db - (peak - 30f)) / 30f;
        if (norm < 0f) return 0f;
        return Math.min(1f, norm);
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
            StandaloneMiniPlayerVisualizer.wake();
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
        lastOnsetComputed = false;
        srcPrimed = false;
        runningMax = RUNNING_MAX_FLOOR;
        bassLevel = 0f;
        Arrays.fill(UI_SMOOTHED, 0f);
        Arrays.fill(SRC_LEVEL, 0f);
    }

    private static void ensureFilterbank(int sr, int newStep, int barCount, float tiltMax) {
        if (fbBarCount != barCount || Float.compare(fbTiltMax, tiltMax) != 0) {
            fbTiltMax = tiltMax;
            for (int b = 0; b < barCount; b++) {
                float frac = barCount > 1 ? (float) b / (barCount - 1) : 1f;
                TILT[b] = (float) Math.pow(10.0, (tiltMax / 10.0) * frac);
            }
        }
        if (fbSampleRate == sr && step == newStep && fbBarCount == barCount && melFb != null) {
            return;
        }
        fbSampleRate = sr;
        step = newStep;
        fbBarCount = barCount;

        double effSr = (double) sr / step;
        double fMax = effSr * 0.5;
        double melLow = hzToMel(0.0);
        double melHigh = hzToMel(fMax);

        int nPoints = barCount + 2;
        double[] hz = new double[nPoints];
        int[] bins = new int[nPoints];
        for (int i = 0; i < nPoints; i++) {
            double m = melLow + i * (melHigh - melLow) / (barCount + 1);
            hz[i] = melToHz(m);
            bins[i] = (int) Math.floor((N_FFT + 1) * hz[i] / effSr);
        }

        int nBins = N_FFT / 2 + 1;
        melFb = new float[barCount][nBins];
        fLeft = new int[barCount];
        fRight = new int[barCount];

        for (int m = 1; m <= barCount; m++) {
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