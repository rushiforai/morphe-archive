package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;

import java.util.EnumMap;

/**
 * Procedural 44.1 kHz 16-bit PCM dictation audio cues for Gboard Rambler.
 * Synthesizes tiny in-memory PCM buffers and plays them on a background worker via
 * {@link AudioAttributes#USAGE_ASSISTANCE_SONIFICATION} without taking AudioFocus.
 */
public final class RamblerDictationSounds {
    static final int SAMPLE_RATE_HZ = 44100;
    private static final double TWO_PI = 2.0 * Math.PI;

    enum Cue { START, DONE }

    interface PlaybackListener {
        void onPlay(String style, Cue cue, float gain, short[] pcm);
    }

    @FunctionalInterface
    private interface SampleFn { double eval(double t); }

    private static final Object LOCK = new Object();
    private static final long AUDITION_DONE_DELAY_MS = 760L;
    private static final long TRACK_RELEASE_MARGIN_MS = 300L;

    private static String cachedStyle;
    private static EnumMap<Cue, short[]> cachedBuffers;
    private static HandlerThread workerThread;
    private static Handler workerHandler;
    private static AudioTrack activeTrack;
    private static volatile Handler mainHandler;
    private static final Object AUDITION_TOKEN = new Object();
    private static final Object DELAYED_PLAY_TOKEN = new Object();
    private static final Object TRACK_RELEASE_TOKEN = new Object();

    private static volatile PlaybackListener playerOverrideForTesting;
    private static volatile Boolean headphonesOverrideForTesting;
    private static volatile Integer ringerModeOverrideForTesting;

    private RamblerDictationSounds() {}

    static void setPlayerOverrideForTesting(PlaybackListener listener) { playerOverrideForTesting = listener; }
    static void setHeadphonesOverrideForTesting(Boolean connected) { headphonesOverrideForTesting = connected; }
    static void setRingerModeOverrideForTesting(Integer ringerMode) { ringerModeOverrideForTesting = ringerMode; }

    static void clearForTesting() {
        playerOverrideForTesting = null;
        headphonesOverrideForTesting = null;
        ringerModeOverrideForTesting = null;
        cancelAudition();
        release();
    }

    static boolean styleHasDoneCue(String style) { return true; }

    static float gainForVolume(String volume) {
        return switch (RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume)) {
            case RamblerEnhancementsSettings.SOUND_VOLUME_LOUD -> 1.0f;
            case RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM -> 0.68f;
            default -> 0.38f;
        };
    }

    static String displayStyleName(String style) {
        return switch (RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style)) {
            case RamblerEnhancementsSettings.SOUND_STYLE_CLICK -> "Click";
            case RamblerEnhancementsSettings.SOUND_STYLE_WOOD -> "Wood";
            case RamblerEnhancementsSettings.SOUND_STYLE_THOCK -> "Thock";
            case RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC -> "Classic";
            default -> "Soft";
        };
    }

    static String describeStyle(String style) {
        return switch (RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style)) {
            case RamblerEnhancementsSettings.SOUND_STYLE_CLICK -> "Crisp mechanical micro-click, zero melody.";
            case RamblerEnhancementsSettings.SOUND_STYLE_WOOD -> "Organic muted woodblock & kalimba tap.";
            case RamblerEnhancementsSettings.SOUND_STYLE_THOCK -> "Deep keycap thud with warm double-thock commit.";
            case RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC -> "Clean dual-tone pip for clear eyes-free feedback.";
            default -> "Warm muted sine-bell with gentle commit bloom.";
        };
    }

    static String displayVolumeName(String volume) {
        return switch (RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume)) {
            case RamblerEnhancementsSettings.SOUND_VOLUME_LOUD -> "Loud";
            case RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM -> "Medium";
            default -> "Subtle";
        };
    }

    static void playCue(Cue cue) { playCue(RamblerFlagRuntime.resolveContext(), cue, 0L); }
    static void playCue(Cue cue, long delayMs) { playCue(RamblerFlagRuntime.resolveContext(), cue, delayMs); }
    static void playCue(Context context, Cue cue) { playCue(context, cue, 0L); }

    static void playCue(Context context, Cue cue, long delayMs) {
        try {
            if (context == null || cue == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)
                    || !shouldPlayLiveCue(context)) {
                return;
            }
            String style = RamblerEnhancementsSettings.readDictationSoundsStyle(context);
            String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(context);
            if (delayMs > 0L && playerOverrideForTesting == null) {
                Handler handler = ensureMainHandler();
                if (handler != null) {
                    handler.removeCallbacksAndMessages(DELAYED_PLAY_TOKEN);
                    Context appCtx = context.getApplicationContext() != null
                            ? context.getApplicationContext() : context;
                    handler.postAtTime(() -> {
                        if (RamblerEnhancementsSettings.readDictationSoundsEnabled(appCtx)
                                && shouldPlayLiveCue(appCtx)) {
                            playSynthesized(style, volume, cue);
                        }
                    }, DELAYED_PLAY_TOKEN, SystemClock.uptimeMillis() + delayMs);
                    return;
                }
            }
            playSynthesized(style, volume, cue);
        } catch (Throwable ignored) {}
    }

    static boolean previewCue(Context context, String style, String volume, Cue cue) {
        try {
            if (context == null || cue == null) return false;
            cancelAudition();
            boolean audible = isAudibleForPreview(context);
            playSynthesized(style, volume, cue);
            return audible;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean auditionStyle(Context context, String style, String volume) {
        try {
            if (context == null) return false;
            cancelAudition();
            String normStyle = RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
            String normVol = RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume);
            boolean audible = isAudibleForPreview(context);
            playSynthesized(normStyle, normVol, Cue.START);
            Handler handler = ensureMainHandler();
            if (handler != null) {
                handler.postAtTime(
                        () -> playSynthesized(normStyle, normVol, Cue.DONE),
                        AUDITION_TOKEN, SystemClock.uptimeMillis() + AUDITION_DONE_DELAY_MS);
            }
            return audible;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void cancelAudition() { cancelMainToken(AUDITION_TOKEN); }
    static void cancelPendingDelayedCue() { cancelMainToken(DELAYED_PLAY_TOKEN); }

    private static void cancelMainToken(Object token) {
        try {
            Handler handler = mainHandler;
            if (handler != null) handler.removeCallbacksAndMessages(token);
        } catch (Throwable ignored) {}
    }

    static void release() {
        cancelAudition();
        cancelPendingDelayedCue();
        HandlerThread threadToQuit;
        Handler handlerToClear;
        AudioTrack trackToRelease;
        synchronized (LOCK) {
            cachedStyle = null;
            cachedBuffers = null;
            handlerToClear = workerHandler;
            workerHandler = null;
            threadToQuit = workerThread;
            workerThread = null;
            trackToRelease = activeTrack;
            activeTrack = null;
        }
        if (handlerToClear != null) {
            try { handlerToClear.removeCallbacksAndMessages(null); } catch (Throwable ignored) {}
        }
        releaseTrackSafely(trackToRelease);
        if (threadToQuit != null) {
            try { threadToQuit.quitSafely(); } catch (Throwable ignored) {}
        }
    }

    static boolean hasWorkerThreadForTesting() {
        synchronized (LOCK) { return workerThread != null && workerThread.isAlive(); }
    }

    public static boolean shouldSuppressStockVoiceSound() {
        try {
            if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) return false;
            Context context = RamblerFlagRuntime.resolveContext();
            return context != null && RamblerEnhancementsSettings.readDictationSoundsEnabled(context);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean shouldPlayLiveCue(Context context) {
        if (context == null) return false;
        boolean headphones = isHeadphonesOrExternalAudioConnected(context);
        if (RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(context) && !headphones) return false;
        int ringerMode = resolveRingerMode(context);
        return ringerMode != AudioManager.RINGER_MODE_SILENT
                && (ringerMode != AudioManager.RINGER_MODE_VIBRATE || headphones);
    }

    static boolean isAudibleForPreview(Context context) {
        int ringerMode = resolveRingerMode(context);
        return ringerMode != AudioManager.RINGER_MODE_SILENT
                && (ringerMode != AudioManager.RINGER_MODE_VIBRATE
                || isHeadphonesOrExternalAudioConnected(context));
    }

    static boolean isHeadphonesOrExternalAudioConnected(Context context) {
        Boolean override = headphonesOverrideForTesting;
        if (override != null) return override;
        if (context == null) return false;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            AudioDeviceInfo[] outputs = am != null ? am.getDevices(AudioManager.GET_DEVICES_OUTPUTS) : null;
            if (outputs == null) return false;
            for (AudioDeviceInfo device : outputs) {
                if (device == null) continue;
                int type = device.getType();
                if (type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                        || type == AudioDeviceInfo.TYPE_USB_HEADSET
                        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && type == AudioDeviceInfo.TYPE_HEARING_AID)
                        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                                && (type == AudioDeviceInfo.TYPE_BLE_HEADSET
                                || type == AudioDeviceInfo.TYPE_BLE_SPEAKER))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static int resolveRingerMode(Context context) {
        Integer override = ringerModeOverrideForTesting;
        if (override != null) return override;
        if (context == null) return AudioManager.RINGER_MODE_NORMAL;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            return am == null ? AudioManager.RINGER_MODE_NORMAL : am.getRingerMode();
        } catch (Throwable ignored) {
            return AudioManager.RINGER_MODE_NORMAL;
        }
    }

    private static void playSynthesized(String style, String volume, Cue cue) {
        String normStyle = RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
        short[] pcm = resolveCachedPcm(normStyle, cue);
        if (pcm == null || pcm.length == 0) return;
        float gain = gainForVolume(volume);
        PlaybackListener testOverride = playerOverrideForTesting;
        if (testOverride != null) {
            testOverride.onPlay(normStyle, cue, gain, pcm);
            return;
        }
        Handler worker = ensureWorkerHandler();
        if (worker != null) worker.post(() -> playPcmOnWorker(pcm, gain, worker));
    }

    private static void playPcmOnWorker(short[] pcm, float gain, Handler worker) {
        AudioTrack track = null;
        try {
            worker.removeCallbacksAndMessages(TRACK_RELEASE_TOKEN);
            AudioTrack priorTrack;
            synchronized (LOCK) {
                priorTrack = activeTrack;
                activeTrack = null;
            }
            releaseTrackSafely(priorTrack);

            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE_HZ)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .build())
                    .setBufferSizeInBytes(pcm.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            if (track.getState() == AudioTrack.STATE_UNINITIALIZED
                    || track.write(pcm, 0, pcm.length) <= 0
                    || track.getState() != AudioTrack.STATE_INITIALIZED) {
                track.release();
                return;
            }
            track.setVolume(Math.max(0.0f, Math.min(1.0f, gain)));
            track.play();

            boolean stillCurrentWorker;
            synchronized (LOCK) {
                stillCurrentWorker = (workerHandler == worker);
                if (stillCurrentWorker) activeTrack = track;
            }
            if (!stillCurrentWorker) {
                releaseTrackSafely(track);
                track = null;
                return;
            }
            long durationMs = Math.max(20L, (pcm.length * 1000L) / SAMPLE_RATE_HZ);
            AudioTrack trackToRelease = track;
            track = null;
            worker.postAtTime(() -> {
                AudioTrack toRelease = null;
                synchronized (LOCK) {
                    if (activeTrack == trackToRelease) {
                        activeTrack = null;
                        toRelease = trackToRelease;
                    }
                }
                releaseTrackSafely(toRelease);
            }, TRACK_RELEASE_TOKEN, SystemClock.uptimeMillis() + durationMs + TRACK_RELEASE_MARGIN_MS);
        } catch (Throwable ignored) {
            if (track != null) releaseTrackSafely(track);
        }
    }

    private static void releaseTrackSafely(AudioTrack track) {
        if (track == null) return;
        try { if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) track.stop(); } catch (Throwable ignored) {}
        try { track.release(); } catch (Throwable ignored) {}
    }

    private static Handler ensureWorkerHandler() {
        synchronized (LOCK) {
            if (workerHandler != null && workerThread != null && workerThread.isAlive()) return workerHandler;
            workerHandler = null;
            workerThread = null;
            try {
                workerThread = new HandlerThread("RamblerDictationSounds");
                workerThread.setDaemon(true);
                workerThread.start();
                Looper looper = workerThread.getLooper();
                if (looper != null) workerHandler = new Handler(looper);
            } catch (Throwable ignored) {
                workerHandler = null;
            }
            return workerHandler;
        }
    }

    private static Handler ensureMainHandler() {
        Handler cached = mainHandler;
        if (cached != null) return cached;
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) mainHandler = cached = new Handler(main);
        } catch (Throwable ignored) {}
        return cached;
    }

    private static short[] resolveCachedPcm(String normalizedStyle, Cue cue) {
        synchronized (LOCK) {
            if (cachedBuffers == null || !normalizedStyle.equals(cachedStyle)) {
                EnumMap<Cue, short[]> map = new EnumMap<>(Cue.class);
                for (Cue c : Cue.values()) {
                    short[] synthesized = synthesizePcm(normalizedStyle, c);
                    if (synthesized != null) map.put(c, synthesized);
                }
                cachedStyle = normalizedStyle;
                cachedBuffers = map;
            }
            return cachedBuffers.get(cue);
        }
    }

    static short[] synthesizePcm(String style, Cue cue) {
        if (cue == null) return null;
        String norm = RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
        int seed = norm.hashCode() * 31 + cue.ordinal() * 997;
        double[] raw = switch (norm) {
            case RamblerEnhancementsSettings.SOUND_STYLE_CLICK -> synthClick(cue, seed);
            case RamblerEnhancementsSettings.SOUND_STYLE_WOOD -> synthWood(cue, seed);
            case RamblerEnhancementsSettings.SOUND_STYLE_THOCK -> synthThock(cue, seed);
            case RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC -> synthClassic(cue);
            default -> synthSoft(cue);
        };
        if (raw == null || raw.length == 0) return null;
        short[] pcm = new short[raw.length];
        for (int i = 0; i < raw.length; i++) {
            pcm[i] = (short) Math.round(Math.max(-1.0, Math.min(1.0, raw[i])) * 32767.0);
        }
        return pcm;
    }

    private static double[] render(double durSec, int fadeSamples, double targetPeak, SampleFn fn) {
        int n = (int) Math.round(SAMPLE_RATE_HZ * durSec);
        double[] buf = new double[n];
        double maxAbs = 0.0;
        for (int i = 0; i < n; i++) {
            double v = fn.eval(i / (double) SAMPLE_RATE_HZ) * raisedCos(n - 1 - i, fadeSamples);
            buf[i] = v;
            maxAbs = Math.max(maxAbs, Math.abs(v));
        }
        if (maxAbs > 1e-6) {
            double scale = targetPeak / maxAbs;
            for (int i = 0; i < n; i++) buf[i] *= scale;
        }
        return buf;
    }

    private static double bellTone(double t, double f, double h2Gain, double attack, double tau) {
        return (Math.sin(TWO_PI * f * t) + h2Gain * Math.sin(TWO_PI * f * 2.0 * t))
                * raisedCos(t, attack) * Math.exp(-t / tau);
    }

    private static double sineTone(double t, double f, double attack, double tau) {
        return Math.sin(TWO_PI * f * t) * raisedCos(t, attack) * Math.exp(-t / tau);
    }

    private static double[] synthSoft(Cue cue) {
        if (cue == Cue.START) {
            double[] ph = new double[2];
            return render(0.044, 180, 0.72, t -> {
                double f = 510.0 + 170.0 * (1.0 - Math.exp(-(t / 0.044) * 4.5));
                ph[0] += (TWO_PI * f) / SAMPLE_RATE_HZ;
                ph[1] += (TWO_PI * f * 2.0) / SAMPLE_RATE_HZ;
                return (Math.sin(ph[0]) + 0.14 * Math.sin(ph[1])) * raisedCos(t, 0.004) * Math.exp(-t / 0.015);
            });
        }
        return render(0.110, 260, 0.68, t -> {
            double v = bellTone(t, 587.3, 0.12, 0.004, 0.024) * 0.75;
            return t > 0.034 ? v + bellTone(t - 0.034, 880.0, 0.10, 0.004, 0.032) * 0.90 : v;
        });
    }

    private static double[] synthClick(Cue cue, int seed) {
        SimpleRng rng = new SimpleRng(seed);
        if (cue == Cue.START) {
            double[] prev = new double[1];
            return render(0.024, 120, 0.75, t -> {
                double noise = rng.nextSigned(), hp = noise - prev[0] * 0.85;
                prev[0] = noise;
                return (hp * Math.exp(-t / 0.0014) * 0.65
                        + Math.sin(TWO_PI * 1950.0 * t) * Math.exp(-t / 0.0034) * 0.85
                        + Math.sin(TWO_PI * 880.0 * t) * Math.exp(-t / 0.0048) * 0.45)
                        * raisedCos(t, 0.0005);
            });
        }
        return render(0.058, 160, 0.65, t -> {
            double v = sineTone(t, 1620.0, 0.0006, 0.0036) * 0.65;
            return t > 0.024 ? v + sineTone(t - 0.024, 2180.0, 0.0006, 0.0052) * 0.85 : v;
        });
    }

    private static double[] synthWood(Cue cue, int seed) {
        SimpleRng rng = new SimpleRng(seed);
        if (cue == Cue.START) {
            double[] lp = new double[1];
            return render(0.048, 180, 0.74, t -> {
                lp[0] += 0.18 * (rng.nextSigned() - lp[0]);
                return woodTapSample(t, 660.0, 0.011, lp[0]);
            });
        }
        double[] lp = new double[2];
        return render(0.092, 220, 0.70, t -> {
            lp[0] += 0.18 * (rng.nextSigned() - lp[0]);
            double v = woodTapSample(t, 587.0, 0.012, lp[0]) * 0.75;
            if (t > 0.034) {
                lp[1] += 0.18 * (rng.nextSigned() - lp[1]);
                v += woodTapSample(t - 0.034, 784.0, 0.014, lp[1]) * 0.95;
            }
            return v;
        });
    }

    private static double woodTapSample(double t, double f0, double tau, double lpNoise) {
        if (t < 0.0) return 0.0;
        return (Math.sin(TWO_PI * f0 * t) * Math.exp(-t / tau)
                + Math.sin(TWO_PI * (f0 * 2.756) * t) * Math.exp(-t / (tau * 0.32)) * 0.30
                + Math.sin(TWO_PI * (f0 * 0.5) * t) * Math.exp(-t / (tau * 0.60)) * 0.14
                + lpNoise * Math.exp(-t / 0.0016) * 0.45) * raisedCos(t, 0.0012);
    }

    private static double[] synthThock(Cue cue, int seed) {
        SimpleRng rng = new SimpleRng(seed);
        if (cue == Cue.START) {
            double[] st = new double[2];
            return render(0.042, 180, 0.80, t -> {
                st[0] += (TWO_PI * (140.0 + 150.0 * Math.exp(-t / 0.0055))) / SAMPLE_RATE_HZ;
                st[1] += 0.14 * (rng.nextSigned() - st[1]);
                return (Math.sin(st[0]) * Math.exp(-t / 0.0115)
                        + Math.sin(st[0] * 0.5) * Math.exp(-t / 0.013) * 0.32
                        + Math.sin(TWO_PI * 620.0 * t) * Math.exp(-t / 0.0032) * 0.24
                        + st[1] * Math.exp(-t / 0.0028) * 0.55) * raisedCos(t, 0.001);
            });
        }
        double[] st = new double[4];
        return render(0.078, 200, 0.76, t -> {
            double v = thockDoneTap(t, st, 0, 2, rng, 155.0, 125.0, 0.0045, 0.009, 0.72, 720.0, 0.0026, 0.24, 0.35);
            return t > 0.028
                    ? v + thockDoneTap(t - 0.028, st, 1, 3, rng, 205.0, 145.0, 0.005, 0.011, 0.90, 960.0, 0.0030, 0.28, 0.32)
                    : v;
        });
    }

    private static double thockDoneTap(
            double t, double[] st, int phIdx, int lpIdx, SimpleRng rng,
            double fBase, double fSweep, double fTau, double bodyTau, double bodyGain,
            double rimF, double rimTau, double rimGain, double noiseGain) {
        st[phIdx] += (TWO_PI * (fBase + fSweep * Math.exp(-t / fTau))) / SAMPLE_RATE_HZ;
        st[lpIdx] += 0.16 * (rng.nextSigned() - st[lpIdx]);
        return (Math.sin(st[phIdx]) * Math.exp(-t / bodyTau) * bodyGain
                + Math.sin(TWO_PI * rimF * t) * Math.exp(-t / rimTau) * rimGain
                + st[lpIdx] * Math.exp(-t / 0.0022) * noiseGain) * raisedCos(t, 0.0008);
    }

    private static double[] synthClassic(Cue cue) {
        if (cue == Cue.START) {
            return render(0.064, 180, 0.66, t -> {
                double v = t < 0.030 ? sineTone(t, 660.0, 0.003, 0.016) * 0.80 : 0.0;
                return t > 0.022 ? v + sineTone(t - 0.022, 880.0, 0.003, 0.018) : v;
            });
        }
        return render(0.072, 220, 0.62, t -> bellTone(t, 987.77, 0.08, 0.004, 0.022));
    }

    private static double raisedCos(double val, double limit) {
        return val >= limit ? 1.0 : 0.5 - 0.5 * Math.cos((Math.PI * Math.max(0.0, val)) / limit);
    }

    private static final class SimpleRng {
        private int state;

        SimpleRng(int seed) { this.state = seed == 0 ? 0x9E3779B9 : seed; }

        double nextSigned() {
            state = state * 1664525 + 1013904223;
            return ((state >>> 8) / (double) 0x00FFFFFF) * 2.0 - 1.0;
        }
    }
}
