package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Polyphonic procedural SoundPool synthesizer for Live Themes & Effects.
 * Zero bundled audio assets: generates tiny 22.05 kHz 16-bit mono WAV files lazily in cacheDir
 * for 8 distinct sound packs (7 voices per pack: 4 melodic/letter tones, Space, Backspace, Enter).
 * Never requests AudioFocus.
 */
final class RamblerLiveThemeSoundEngine {
    static final int SAMPLE_RATE_HZ = 22050;
    static final int VOICES_PER_PACK = 7; // 0..3 letters/chords, 4 space, 5 backspace, 6 enter
    static final String[] SYNTH_PACKS = {
        "pebble", "bubble_pop", "thock", "click", "lofi_chords", "kalimba", "bitpop",
        "raindrop", "woodblock", "porcelain", "typewriter", "marimba",
        "creamy_linear", "bubble_wrap", "ice_clink", "cat_meow"
    };
    private static final double TWO_PI = 2.0 * Math.PI;

    private static final int KEYCODE_SPACE = 62;
    private static final int KEYCODE_DEL = 67;
    private static final int KEYCODE_ENTER = 66;
    private static final int KEYCODE_ACTION = -10018;

    private static final double[][] LOFI_CHORD_HZ = {
        {261.63, 329.63, 392.00, 493.88}, // Cmaj7
        {220.00, 261.63, 329.63, 392.00}, // Am7
        {174.61, 220.00, 261.63, 329.63}, // Fmaj7
        {196.00, 246.94, 293.66, 349.23}, // G7
    };
    private static final double[][] KALIMBA_CHORD_HZ = {
        {329.63, 392.00, 523.25, 659.25},
        {293.66, 392.00, 493.88, 587.33},
        {261.63, 329.63, 440.00, 523.25},
        {246.94, 329.63, 392.00, 493.88},
    };

    interface PlaybackListener {
        void onPlay(String pack, int voiceIndex, float gain);
    }

    @FunctionalInterface
    private interface SampleFn { double eval(double t); }

    private static final Object LOCK = new Object();
    private static HandlerThread workerThread;
    private static Handler workerHandler;
    private static SoundPool soundPool;
    private static final Map<String, int[]> PACK_SAMPLE_IDS = new HashMap<>();
    private static final Set<String> LOADING_PACKS = new HashSet<>();
    private static final Set<Integer> LOADED_SAMPLE_IDS = new HashSet<>();

    private static int letterCounter;
    private static int chordStep;

    private static volatile PlaybackListener playbackListenerForTesting;
    private static volatile Integer ringerModeOverrideForTesting;
    private static volatile Boolean headphonesOverrideForTesting;

    private RamblerLiveThemeSoundEngine() {}

    static void setPlaybackListenerForTesting(PlaybackListener l) { playbackListenerForTesting = l; }
    static void setRingerModeOverrideForTesting(Integer mode) { ringerModeOverrideForTesting = mode; }
    static void setHeadphonesOverrideForTesting(Boolean connected) { headphonesOverrideForTesting = connected; }

    static void clearForTesting() {
        playbackListenerForTesting = null;
        ringerModeOverrideForTesting = null;
        headphonesOverrideForTesting = null;
        letterCounter = 0;
        chordStep = 0;
        release();
    }

    static int getChordStepForTesting() { return chordStep; }

    static boolean playKeySound(Context context, RamblerLiveThemesSettings.Config cfg, int keyCode) {
        if (context == null || cfg == null || !cfg.enabled) return false;
        String pack = cfg.soundPack;
        if ("stock".equals(pack)) return false;
        if ("silent".equals(pack)) return true;
        if (!isAudible(context)) return true;
        dispatchSound(context, pack, cfg.soundVolume, keyCode);
        return true;
    }

    static boolean previewSound(Context context, String pack, int volumePct, int keyCode) {
        if (context == null || pack == null || "stock".equals(pack) || "silent".equals(pack)) return false;
        if (!isAudible(context)) return false;
        dispatchSound(context, pack, volumePct, keyCode);
        return true;
    }

    private static void dispatchSound(Context context, String pack, int volumePct, int keyCode) {
        float gain = Math.max(0.08f, Math.min(1.0f, volumePct * 0.01f));
        int voice = selectVoiceIndex(pack, keyCode);
        PlaybackListener listener = playbackListenerForTesting;
        if (listener != null) {
            listener.onPlay(pack, voice, gain);
            return;
        }
        try {
            int sampleId = findLoadedSampleId(pack, voice);
            if (sampleId != 0) {
                SoundPool sp = soundPool;
                if (sp != null) sp.play(sampleId, gain, gain, 1, 0, 1.0f);
                return;
            }
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            ensurePackLoading(target, pack, voice, gain);
        } catch (Throwable ignored) {}
    }

    private static boolean usesChordProgression(String pack) {
        return "lofi_chords".equals(pack) || "kalimba".equals(pack) || "marimba".equals(pack);
    }

    static int selectVoiceIndex(String pack, int keyCode) {
        if (keyCode == KEYCODE_SPACE) {
            if (usesChordProgression(pack)) chordStep = (chordStep + 1) & 3;
            return 4;
        }
        if (keyCode == KEYCODE_DEL) return 5;
        if (keyCode == KEYCODE_ENTER || keyCode == KEYCODE_ACTION) {
            if (usesChordProgression(pack)) chordStep = (chordStep + 1) & 3;
            return 6;
        }
        int idx;
        if (usesChordProgression(pack)) {
            idx = (chordStep + (letterCounter++ & 3)) & 3;
        } else {
            idx = (letterCounter++) & 3;
        }
        return idx;
    }

    private static int findLoadedSampleId(String pack, int voice) {
        synchronized (LOCK) {
            int[] ids = PACK_SAMPLE_IDS.get(pack);
            if (ids == null || voice < 0 || voice >= ids.length) return 0;
            int id = ids[voice];
            return LOADED_SAMPLE_IDS.contains(id) ? id : 0;
        }
    }

    private static void ensurePackLoading(Context context, String pack, int pendingVoice, float pendingGain) {
        Handler worker;
        SoundPool pool;
        synchronized (LOCK) {
            if (LOADING_PACKS.contains(pack) || PACK_SAMPLE_IDS.containsKey(pack)) return;
            LOADING_PACKS.add(pack);
            pool = ensureSoundPoolLocked();
            worker = ensureWorkerLocked();
        }
        if (pool == null || worker == null) {
            synchronized (LOCK) { LOADING_PACKS.remove(pack); }
            return;
        }
        worker.post(() -> {
            try {
                File dir = new File(new File(context.getCacheDir(), "rambler-live-sfx"), pack);
                if (!dir.isDirectory() && !dir.mkdirs()) {
                    synchronized (LOCK) { LOADING_PACKS.remove(pack); }
                    return;
                }
                int[] ids = new int[VOICES_PER_PACK];
                for (int v = 0; v < VOICES_PER_PACK; v++) {
                    File wav = new File(dir, "v" + v + ".wav");
                    if (!wav.isFile() || wav.length() < 44L) {
                        byte[] data = synthesizeWavBytes(pack, v);
                        if (data == null || data.length < 44) continue;
                        try (FileOutputStream fos = new FileOutputStream(wav, false)) {
                            fos.write(data);
                            fos.flush();
                        }
                    }
                    ids[v] = pool.load(wav.getAbsolutePath(), 1);
                }
                synchronized (LOCK) {
                    PACK_SAMPLE_IDS.put(pack, ids);
                    LOADING_PACKS.remove(pack);
                }
            } catch (Throwable ignored) {
                synchronized (LOCK) { LOADING_PACKS.remove(pack); }
            }
        });
    }

    private static SoundPool ensureSoundPoolLocked() {
        if (soundPool != null) return soundPool;
        try {
            SoundPool sp = new SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .build();
            sp.setOnLoadCompleteListener((pool, sampleId, status) -> {
                if (status == 0) {
                    synchronized (LOCK) { LOADED_SAMPLE_IDS.add(sampleId); }
                }
            });
            soundPool = sp;
            return sp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Handler ensureWorkerLocked() {
        if (workerHandler != null && workerThread != null && workerThread.isAlive()) return workerHandler;
        try {
            workerThread = new HandlerThread("RamblerLiveThemeSfx");
            workerThread.setDaemon(true);
            workerThread.start();
            workerHandler = new Handler(workerThread.getLooper());
        } catch (Throwable ignored) {
            workerHandler = null;
        }
        return workerHandler;
    }

    static void release() {
        SoundPool sp;
        HandlerThread t;
        Handler h;
        synchronized (LOCK) {
            sp = soundPool;
            soundPool = null;
            t = workerThread;
            workerThread = null;
            h = workerHandler;
            workerHandler = null;
            PACK_SAMPLE_IDS.clear();
            LOADING_PACKS.clear();
            LOADED_SAMPLE_IDS.clear();
        }
        if (h != null) try { h.removeCallbacksAndMessages(null); } catch (Throwable ignored) {}
        if (sp != null) try { sp.release(); } catch (Throwable ignored) {}
        if (t != null) try { t.quitSafely(); } catch (Throwable ignored) {}
    }

    static boolean isAudible(Context context) {
        int ringer = resolveRingerMode(context);
        boolean hp = isHeadphonesConnected(context);
        return ringer != AudioManager.RINGER_MODE_SILENT
                && (ringer != AudioManager.RINGER_MODE_VIBRATE || hp);
    }

    private static int resolveRingerMode(Context context) {
        Integer override = ringerModeOverrideForTesting;
        if (override != null) return override;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            return am == null ? AudioManager.RINGER_MODE_NORMAL : am.getRingerMode();
        } catch (Throwable ignored) { return AudioManager.RINGER_MODE_NORMAL; }
    }

    private static boolean isHeadphonesConnected(Context context) {
        Boolean override = headphonesOverrideForTesting;
        if (override != null) return override;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            AudioDeviceInfo[] outs = am != null ? am.getDevices(AudioManager.GET_DEVICES_OUTPUTS) : null;
            if (outs == null) return false;
            for (AudioDeviceInfo d : outs) {
                if (d == null) continue;
                int type = d.getType();
                if (type == AudioDeviceInfo.TYPE_WIRED_HEADSET || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                        || type == AudioDeviceInfo.TYPE_USB_HEADSET
                        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && type == AudioDeviceInfo.TYPE_HEARING_AID)
                        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                                && (type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_BLE_SPEAKER))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    static byte[] synthesizeWavBytes(String pack, int voice) {
        String p = pack == null ? "pebble" : pack;
        int v = Math.max(0, Math.min(VOICES_PER_PACK - 1, voice));
        int seed = p.hashCode() * 31 + v * 733;
        double[] samples = switch (p) {
            case "pebble" -> synthPebble(v, seed);
            case "bubble_pop" -> synthBubblePop(v);
            case "thock" -> synthThock(v, seed);
            case "click" -> synthClick(v, seed);
            case "lofi_chords" -> synthLofi(v);
            case "kalimba" -> synthKalimba(v);
            case "bitpop" -> synthBitpop(v);
            case "raindrop" -> synthRaindrop(v, seed);
            case "woodblock" -> synthWoodblock(v, seed);
            case "porcelain" -> synthPorcelain(v);
            case "typewriter" -> synthTypewriter(v, seed);
            case "marimba" -> synthMarimba(v);
            case "creamy_linear" -> synthCreamyLinear(v, seed);
            case "bubble_wrap" -> synthBubbleWrap(v, seed);
            case "ice_clink" -> synthIceClink(v);
            case "cat_meow" -> synthCatMeow(v);
            default -> synthPebble(v, seed);
        };
        return encodeWav16BitMono(samples, SAMPLE_RATE_HZ);
    }

    private static double[] synthPebble(int v, int seed) {
        double[] baseFreq = {520, 595, 665, 745, 290, 410, 620};
        double f0 = baseFreq[v];
        double dur = v == 6 ? 0.140 : (v == 4 ? 0.088 : 0.068);
        return render(dur, 120, 0.72, t -> {
            double sweep = v == 6
                    ? f0 + 260.0 * (1.0 - Math.exp(-t / 0.032))
                    : f0 + (v == 5 ? -140.0 : 190.0) * (1.0 - Math.exp(-t / 0.018));
            double env = raisedCos(t, 0.0025) * Math.exp(-t / (v == 6 ? 0.042 : 0.020));
            double tone = Math.sin(TWO_PI * sweep * t) + 0.22 * Math.sin(TWO_PI * sweep * 1.98 * t) * Math.exp(-t / 0.010);
            if (v == 6 && t > 0.028) {
                tone += 0.55 * Math.sin(TWO_PI * (f0 * 1.5) * (t - 0.028)) * Math.exp(-(t - 0.028) / 0.045);
            }
            return tone * env;
        });
    }

    private static double[] synthBubblePop(int v) {
        if (v == 6) {
            return render(0.115, 110, 0.72, t -> {
                double p1 = Math.sin(TWO_PI * (780.0 + 130.0 * (1.0 - Math.exp(-t / 0.011))) * t)
                        * raisedCos(t, 0.0018) * Math.exp(-t / 0.022);
                double p2 = t > 0.026
                        ? (Math.sin(TWO_PI * (1040.0 + 150.0 * (1.0 - Math.exp(-(t - 0.026) / 0.011))) * (t - 0.026))
                        * raisedCos(t - 0.026, 0.0018) * Math.exp(-(t - 0.026) / 0.028))
                        : 0.0;
                return p1 * 0.75 + p2 * 0.85;
            });
        }
        double f0 = v == 4 ? 540.0 : (v == 5 ? 960.0 : (v == 0 ? 760.0 : (v == 1 ? 815.0 : (v == 2 ? 870.0 : 930.0))));
        double dur = v == 4 ? 0.068 : (v == 5 ? 0.036 : 0.052);
        double decay = v == 5 ? 0.012 : (v == 4 ? 0.022 : 0.016);
        return render(dur, 80, 0.74, t -> {
            double sweep = f0 + 135.0 * (1.0 - Math.exp(-t / 0.011));
            double env = raisedCos(t, 0.0018) * Math.exp(-t / decay);
            double tone = Math.sin(TWO_PI * sweep * t)
                    + 0.18 * Math.sin(TWO_PI * sweep * 2.0 * t) * Math.exp(-t / 0.007);
            return tone * env;
        });
    }

    private static double[] synthThock(int v, int seed) {
        Rng rng = new Rng(seed);
        double[] state = new double[2];
        double fStart = (v == 4) ? 145 : (v == 6 ? 170 : (v == 5 ? 195 : 155 + v * 12));
        double dur = v == 6 ? 0.085 : 0.048;
        return render(dur, 90, 0.80, t -> {
            double f = fStart + 160.0 * Math.exp(-t / 0.005);
            state[0] += (TWO_PI * f) / SAMPLE_RATE_HZ;
            state[1] += 0.16 * (rng.next() - state[1]);
            double body = Math.sin(state[0]) * Math.exp(-t / (v == 4 ? 0.018 : 0.012));
            double rim = Math.sin(TWO_PI * (fStart * 4.2) * t) * Math.exp(-t / 0.003) * 0.28;
            double noise = state[1] * Math.exp(-t / 0.0024) * 0.45;
            double tap = (body + rim + noise) * raisedCos(t, 0.0008);
            if (v == 6 && t > 0.026) {
                tap += Math.sin(TWO_PI * (fStart * 1.35) * (t - 0.026)) * Math.exp(-(t - 0.026) / 0.014) * 0.65;
            }
            return tap;
        });
    }

    private static double[] synthClick(int v, int seed) {
        Rng rng = new Rng(seed);
        double[] prev = new double[1];
        double toneF = v == 4 ? 980 : (v == 5 ? 1320 : (v == 6 ? 1850 : 1480 + v * 130));
        return render(v == 6 ? 0.048 : 0.028, 70, 0.72, t -> {
            double n = rng.next();
            double hp = n - prev[0] * 0.84;
            prev[0] = n;
            return (hp * Math.exp(-t / 0.0014) * 0.70
                    + Math.sin(TWO_PI * toneF * t) * Math.exp(-t / 0.0036) * 0.80) * raisedCos(t, 0.0004);
        });
    }

    private static double[] synthLofi(int v) {
        if (v == 4) {
            return render(0.160, 180, 0.68, t ->
                    (Math.sin(TWO_PI * 130.81 * t) + 0.35 * Math.sin(TWO_PI * 261.63 * t))
                            * raisedCos(t, 0.004) * Math.exp(-t / 0.065));
        }
        if (v == 5) {
            return render(0.065, 110, 0.56, t ->
                    Math.sin(TWO_PI * 246.94 * t) * raisedCos(t, 0.003) * Math.exp(-t / 0.020));
        }
        if (v == 6) {
            double[] chord = LOFI_CHORD_HZ[chordStep & 3];
            return render(0.240, 260, 0.65, t -> {
                double sum = 0.0;
                for (int i = 0; i < chord.length; i++) {
                    double dt = t - i * 0.016;
                    if (dt > 0) sum += Math.sin(TWO_PI * chord[i] * dt) * raisedCos(dt, 0.006) * Math.exp(-dt / 0.095);
                }
                return sum * 0.36;
            });
        }
        double f = LOFI_CHORD_HZ[chordStep & 3][v & 3];
        return render(0.130, 160, 0.62, t ->
                (Math.sin(TWO_PI * f * t) + 0.14 * Math.sin(TWO_PI * f * 2.0 * t))
                        * raisedCos(t, 0.004) * Math.exp(-t / 0.048));
    }

    private static double[] synthKalimba(int v) {
        if (v == 4) {
            return render(0.145, 150, 0.68, t ->
                    (Math.sin(TWO_PI * 196.0 * t) + 0.25 * Math.sin(TWO_PI * 588.0 * t) * Math.exp(-t / 0.009))
                            * raisedCos(t, 0.0018) * Math.exp(-t / 0.055));
        }
        if (v == 5) {
            return render(0.070, 100, 0.56, t ->
                    Math.sin(TWO_PI * 329.63 * t) * raisedCos(t, 0.0015) * Math.exp(-t / 0.022));
        }
        if (v == 6) {
            double[] chord = KALIMBA_CHORD_HZ[chordStep & 3];
            return render(0.220, 240, 0.64, t -> {
                double sum = 0.0;
                for (int i = 0; i < chord.length; i++) {
                    double dt = t - i * 0.018;
                    if (dt > 0) sum += Math.sin(TWO_PI * chord[i] * dt) * raisedCos(dt, 0.002) * Math.exp(-dt / 0.080);
                }
                return sum * 0.38;
            });
        }
        double f = KALIMBA_CHORD_HZ[chordStep & 3][v & 3];
        return render(0.140, 160, 0.66, t ->
                (Math.sin(TWO_PI * f * t) + 0.28 * Math.sin(TWO_PI * f * 2.95 * t) * Math.exp(-t / 0.010))
                        * raisedCos(t, 0.0015) * Math.exp(-t / 0.048));
    }

    private static double[] synthBitpop(int v) {
        double[] freqs = {523.25, 659.25, 783.99, 1046.5, 220.0, 311.13, 523.25};
        double f = freqs[v];
        return render(v == 6 ? 0.110 : 0.046, 60, 0.58, t -> {
            double curF = v == 6 ? (t < 0.036 ? f : (t < 0.072 ? f * 1.25 : f * 1.5)) : (v == 5 ? f * (1.0 - t * 4.5) : f);
            double sq = Math.sin(TWO_PI * curF * t) >= 0 ? 0.8 : -0.8;
            double env = raisedCos(t, 0.001) * Math.exp(-t / (v == 6 ? 0.055 : 0.018));
            return sq * env * 0.65;
        });
    }

    private static double[] synthRaindrop(int v, int seed) {
        Rng rng = new Rng(seed);
        double[] lp = new double[1];
        double f = v == 4 ? 380 : (v == 5 ? 610 : (v == 6 ? 720 : 880 + v * 155));
        return render(v == 6 ? 0.130 : 0.068, 120, 0.66, t -> {
            lp[0] += 0.22 * (rng.next() - lp[0]);
            double drop = Math.sin(TWO_PI * (f + 420.0 * (1.0 - Math.exp(-t / 0.012))) * t)
                    * Math.exp(-t / (v == 6 ? 0.038 : 0.016));
            return (drop * 0.85 + lp[0] * Math.exp(-t / 0.008) * 0.28) * raisedCos(t, 0.0015);
        });
    }

    private static double[] synthWoodblock(int v, int seed) {
        Rng rng = new Rng(seed);
        double[] lp = new double[1];
        double f = v == 4 ? 390 : (v == 5 ? 510 : (v == 6 ? 690 : 580 + v * 72));
        return render(v == 6 ? 0.080 : 0.048, 100, 0.72, t -> {
            lp[0] += 0.18 * (rng.next() - lp[0]);
            double tap = (Math.sin(TWO_PI * f * t) * Math.exp(-t / 0.012)
                    + Math.sin(TWO_PI * f * 2.756 * t) * Math.exp(-t / 0.004) * 0.30
                    + lp[0] * Math.exp(-t / 0.002) * 0.42) * raisedCos(t, 0.001);
            if (v == 6 && t > 0.028) {
                tap += Math.sin(TWO_PI * f * 1.33 * (t - 0.028)) * Math.exp(-(t - 0.028) / 0.013) * 0.85;
            }
            return tap;
        });
    }

    private static double[] synthPorcelain(int v) {
        double[] baseFreq = {1046.5, 1174.66, 1318.51, 1567.98, 523.25, 783.99, 1396.91};
        double f = baseFreq[v];
        double dur = v == 6 ? 0.190 : (v == 4 ? 0.120 : 0.095);
        return render(dur, 140, 0.62, t -> {
            double env = raisedCos(t, 0.0012) * Math.exp(-t / (v == 6 ? 0.068 : 0.032));
            double ring = Math.sin(TWO_PI * f * t)
                    + 0.34 * Math.sin(TWO_PI * f * 2.71 * t) * Math.exp(-t / 0.018)
                    + 0.16 * Math.sin(TWO_PI * f * 4.92 * t) * Math.exp(-t / 0.008);
            return ring * env * 0.72;
        });
    }

    private static double[] synthTypewriter(int v, int seed) {
        Rng rng = new Rng(seed);
        double[] prev = new double[1];
        if (v == 6) {
            // Classic mechanical carriage return bell ding!
            return render(0.240, 220, 0.66, t -> {
                double bell = Math.sin(TWO_PI * 2489.0 * t) * Math.exp(-t / 0.095)
                        + 0.40 * Math.sin(TWO_PI * 4978.0 * t) * Math.exp(-t / 0.042)
                        + 0.15 * Math.sin(TWO_PI * 6840.0 * t) * Math.exp(-t / 0.020);
                double clack = rng.next() * Math.exp(-t / 0.0025) * 0.35;
                return (bell * 0.78 + clack) * raisedCos(t, 0.0005);
            });
        }
        double f = v == 4 ? 210 : (v == 5 ? 320 : 280 + v * 35);
        return render(0.046, 80, 0.78, t -> {
            double n = rng.next();
            double hp = n - prev[0] * 0.72;
            prev[0] = n;
            double strike = Math.sin(TWO_PI * (f + 420.0 * Math.exp(-t / 0.002)) * t) * Math.exp(-t / 0.007);
            double snap = hp * Math.exp(-t / 0.0018) * 0.85;
            double rebound = t > 0.015 ? (hp * Math.exp(-(t - 0.015) / 0.0015) * 0.32) : 0.0;
            return (strike * 0.65 + snap + rebound) * raisedCos(t, 0.0004);
        });
    }

    private static double[] synthMarimba(int v) {
        if (v == 4) {
            return render(0.155, 160, 0.68, t ->
                    (Math.sin(TWO_PI * 196.0 * t) + 0.22 * Math.sin(TWO_PI * 784.0 * t) * Math.exp(-t / 0.010))
                            * raisedCos(t, 0.0016) * Math.exp(-t / 0.056));
        }
        if (v == 5) {
            return render(0.072, 100, 0.58, t ->
                    (Math.sin(TWO_PI * 293.66 * t) + 0.18 * Math.sin(TWO_PI * 1174.66 * t) * Math.exp(-t / 0.008))
                            * raisedCos(t, 0.0012) * Math.exp(-t / 0.024));
        }
        if (v == 6) {
            double[] chord = KALIMBA_CHORD_HZ[chordStep & 3];
            return render(0.210, 220, 0.64, t -> {
                double sum = 0.0;
                for (int i = 0; i < chord.length; i++) {
                    double dt = t - i * 0.014;
                    if (dt > 0) {
                        double f = chord[i];
                        sum += (Math.sin(TWO_PI * f * dt) + 0.20 * Math.sin(TWO_PI * f * 4.0 * dt) * Math.exp(-dt / 0.009))
                                * raisedCos(dt, 0.0018) * Math.exp(-dt / 0.072);
                    }
                }
                return sum * 0.36;
            });
        }
        double f = KALIMBA_CHORD_HZ[chordStep & 3][v & 3];
        return render(0.135, 150, 0.66, t ->
                (Math.sin(TWO_PI * f * t) + 0.24 * Math.sin(TWO_PI * f * 4.0 * t) * Math.exp(-t / 0.009))
                        * raisedCos(t, 0.0014) * Math.exp(-t / 0.046));
    }

    private static double[] synthCreamyLinear(int v, int seed) {
        Rng rng = new Rng(seed);
        double[] lp = new double[1];
        double bodyF = v == 4 ? 195.0 : (v == 5 ? 245.0 : (v == 6 ? 225.0 : 260.0 + v * 26.0));
        double tickF = v == 4 ? 1680.0 : (v == 5 ? 1920.0 : 1760.0 + v * 105.0);
        double dur = v == 6 ? 0.095 : (v == 4 ? 0.068 : 0.052);
        return render(dur, 100, 0.78, t -> {
            lp[0] += 0.28 * (rng.next() - lp[0]);
            double f = bodyF + 130.0 * Math.exp(-t / 0.007);
            double body = Math.sin(TWO_PI * f * t) * Math.exp(-t / (v == 4 ? 0.022 : 0.015));
            double creamyTick = Math.sin(TWO_PI * tickF * t) * Math.exp(-t / 0.0042) * 0.28;
            double lubeNoise = lp[0] * Math.exp(-t / 0.0032) * 0.30;
            double hit = (body + creamyTick + lubeNoise) * raisedCos(t, 0.0012);
            if (v == 6 && t > 0.032) {
                double dt = t - 0.032;
                hit += Math.sin(TWO_PI * (bodyF * 1.48) * dt) * Math.exp(-dt / 0.020) * 0.62 * raisedCos(dt, 0.0010);
            }
            return hit;
        });
    }

    private static double[] synthBubbleWrap(int v, int seed) {
        Rng rng = new Rng(seed);
        if (v == 6) {
            return render(0.110, 90, 0.76, t -> {
                double p1 = (Math.sin(TWO_PI * (640.0 + 520.0 * (1.0 - Math.exp(-t / 0.006))) * t)
                        * Math.exp(-t / 0.011) + rng.next() * Math.exp(-t / 0.0022) * 0.45) * raisedCos(t, 0.0007);
                double p2 = 0.0;
                if (t > 0.034) {
                    double dt = t - 0.034;
                    p2 = (Math.sin(TWO_PI * (820.0 + 580.0 * (1.0 - Math.exp(-dt / 0.006))) * dt)
                            * Math.exp(-dt / 0.013) + rng.next() * Math.exp(-dt / 0.0022) * 0.45) * raisedCos(dt, 0.0007);
                }
                return p1 * 0.78 + p2 * 0.88;
            });
        }
        double f0 = v == 4 ? 500.0 : (v == 5 ? 880.0 : 560.0 + v * 84.0);
        double dur = v == 4 ? 0.056 : (v == 5 ? 0.034 : 0.044);
        return render(dur, 70, 0.78, t -> {
            double snap = Math.sin(TWO_PI * (f0 + 480.0 * (1.0 - Math.exp(-t / 0.0055))) * t)
                    * Math.exp(-t / (v == 4 ? 0.013 : 0.009));
            double burst = rng.next() * Math.exp(-t / 0.0024) * 0.50;
            return (snap + burst) * raisedCos(t, 0.0006);
        });
    }

    private static double[] synthIceClink(int v) {
        double[] freqs = {1850.0, 2080.0, 2320.0, 2600.0, 1480.0, 2240.0, 1975.0};
        if (v == 6) {
            return render(0.210, 180, 0.62, t -> {
                double sum = 0.0;
                double[] arp = {1850.0, 2320.0, 2940.0};
                for (int i = 0; i < arp.length; i++) {
                    double dt = t - i * 0.022;
                    if (dt > 0.0) {
                        double f = arp[i];
                        sum += (Math.sin(TWO_PI * f * dt) * Math.exp(-dt / 0.068)
                                + 0.36 * Math.sin(TWO_PI * f * 2.38 * dt) * Math.exp(-dt / 0.028)
                                + 0.16 * Math.sin(TWO_PI * f * 3.91 * dt) * Math.exp(-dt / 0.012))
                                * raisedCos(dt, 0.0007);
                    }
                }
                return sum * 0.42;
            });
        }
        double f = freqs[v];
        double dur = v == 4 ? 0.125 : (v == 5 ? 0.072 : 0.095);
        return render(dur, 120, 0.64, t -> {
            double env = raisedCos(t, 0.0006);
            double clink = Math.sin(TWO_PI * f * t) * Math.exp(-t / (v == 4 ? 0.044 : 0.028))
                    + 0.38 * Math.sin(TWO_PI * f * 2.38 * t) * Math.exp(-t / 0.014)
                    + 0.18 * Math.sin(TWO_PI * f * 3.91 * t) * Math.exp(-t / 0.006);
            return clink * env * 0.72;
        });
    }

    private static double[] synthCatMeow(int v) {
        if (v == 4) {
            // Cozy soft purr trill on Spacebar
            return render(0.145, 160, 0.62, t -> {
                double purrMod = 0.58 + 0.42 * Math.sin(TWO_PI * 26.0 * t);
                double tone = Math.sin(TWO_PI * 145.0 * t) + 0.45 * Math.sin(TWO_PI * 290.0 * t)
                        + 0.18 * Math.sin(TWO_PI * 435.0 * t);
                return tone * purrMod * raisedCos(t, 0.010) * Math.exp(-t / 0.068);
            });
        }
        if (v == 5) {
            // Playful quick chirp on Backspace
            return render(0.068, 95, 0.64, t -> {
                double f = 680.0 + 360.0 * Math.sin(Math.PI * Math.min(1.0, t / 0.062));
                double tone = Math.sin(TWO_PI * f * t) + 0.24 * Math.sin(TWO_PI * f * 2.0 * t) * Math.exp(-t / 0.022);
                return tone * raisedCos(t, 0.003) * Math.exp(-t / 0.032);
            });
        }
        if (v == 6) {
            // Rising gentle meow on Enter
            return render(0.175, 180, 0.64, t -> {
                double norm = Math.min(1.0, t / 0.175);
                double f = 520.0 + 290.0 * Math.sin(Math.PI * norm * 0.85);
                double vib = 1.0 + 0.018 * Math.sin(TWO_PI * 18.0 * t);
                double tone = Math.sin(TWO_PI * f * vib * t)
                        + 0.30 * Math.sin(TWO_PI * f * 2.0 * vib * t) * Math.exp(-t / 0.055)
                        + 0.10 * Math.sin(TWO_PI * f * 3.0 * vib * t) * Math.exp(-t / 0.030);
                return tone * raisedCos(t, 0.008) * Math.exp(-t / 0.088);
            });
        }
        double base = 520.0 + v * 52.0;
        return render(0.095, 110, 0.62, t -> {
            double norm = Math.min(1.0, t / 0.095);
            double f = base + 125.0 * Math.sin(Math.PI * norm);
            double tone = Math.sin(TWO_PI * f * t)
                    + 0.26 * Math.sin(TWO_PI * f * 2.0 * t) * Math.exp(-t / 0.026)
                    + 0.08 * Math.sin(TWO_PI * f * 3.0 * t) * Math.exp(-t / 0.014);
            return tone * raisedCos(t, 0.005) * Math.exp(-t / 0.040);
        });
    }

    private static double[] render(double durSec, int fadeSamples, double peak, SampleFn fn) {
        int n = Math.max(32, (int) Math.round(SAMPLE_RATE_HZ * durSec));
        double[] buf = new double[n];
        double maxAbs = 0.0;
        for (int i = 0; i < n; i++) {
            double v = fn.eval(i / (double) SAMPLE_RATE_HZ) * raisedCos(n - 1 - i, fadeSamples);
            buf[i] = v;
            double a = Math.abs(v);
            if (a > maxAbs) maxAbs = a;
        }
        if (maxAbs > 1e-6) {
            double scale = peak / maxAbs;
            for (int i = 0; i < n; i++) buf[i] *= scale;
        }
        return buf;
    }

    private static double raisedCos(double val, double limit) {
        return val >= limit ? 1.0 : 0.5 - 0.5 * Math.cos((Math.PI * Math.max(0.0, val)) / limit);
    }

    private static byte[] encodeWav16BitMono(double[] samples, int sampleRate) {
        int dataBytes = samples.length * 2;
        ByteBuffer bb = ByteBuffer.allocate(44 + dataBytes).order(ByteOrder.LITTLE_ENDIAN);
        bb.put((byte) 'R').put((byte) 'I').put((byte) 'F').put((byte) 'F');
        bb.putInt(36 + dataBytes);
        bb.put((byte) 'W').put((byte) 'A').put((byte) 'V').put((byte) 'E');
        bb.put((byte) 'f').put((byte) 'm').put((byte) 't').put((byte) ' ');
        bb.putInt(16); // PCM chunk size
        bb.putShort((short) 1); // PCM format
        bb.putShort((short) 1); // mono
        bb.putInt(sampleRate);
        bb.putInt(sampleRate * 2);
        bb.putShort((short) 2); // block align
        bb.putShort((short) 16); // bits per sample
        bb.put((byte) 'd').put((byte) 'a').put((byte) 't').put((byte) 'a');
        bb.putInt(dataBytes);
        for (double s : samples) {
            bb.putShort((short) Math.round(Math.max(-1.0, Math.min(1.0, s)) * 32767.0));
        }
        return bb.array();
    }

    private static final class Rng {
        private int state;
        Rng(int seed) { state = seed == 0 ? 0x9E3779B9 : seed; }
        double next() { state = state * 1664525 + 1013904223; return ((state >>> 8) / (double) 0x00FFFFFF) * 2.0 - 1.0; }
    }
}
