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

import java.util.EnumMap;

/**
 * Procedural 44.1 kHz 16-bit PCM dictation audio cues for Gboard Rambler.
 *
 * <p>Generates tiny in-memory PCM buffers (zero APK audio assets, ~18 KB RAM while enabled,
 * freed when disabled) and plays them on a dedicated background worker using
 * {@link AudioAttributes#USAGE_ASSISTANCE_SONIFICATION} without requesting AudioFocus.</p>
 *
 * <p>Audio policy:
 * <ul>
 *   <li>{@link AudioManager#RINGER_MODE_SILENT} always silences live dictation cues.</li>
 *   <li>{@link AudioManager#RINGER_MODE_VIBRATE} silences cues on phone speaker, while still
 *       allowing subtle cues when wired or Bluetooth headphones/earbuds are connected.</li>
 *   <li>When "Headphones &amp; earbuds only" is enabled, cues only play over connected
 *       wired/Bluetooth/USB audio outputs.</li>
 * </ul></p>
 */
public final class RamblerDictationSounds {
    static final int SAMPLE_RATE_HZ = 44100;

    enum Cue {
        START,
        DONE
    }

    interface PlaybackListener {
        void onPlay(String style, Cue cue, float gain, short[] pcm);
    }

    private static final Object LOCK = new Object();
    private static final long AUDITION_DONE_DELAY_MS = 760L;
    private static final long TRACK_RELEASE_MARGIN_MS = 300L;

    private static String cachedStyle;
    private static EnumMap<Cue, short[]> cachedBuffers;
    private static HandlerThread workerThread;
    private static Handler workerHandler;
    private static Handler mainHandler;
    private static final Object AUDITION_TOKEN = new Object();
    private static final Object DELAYED_PLAY_TOKEN = new Object();

    private static volatile PlaybackListener playerOverrideForTesting;
    private static volatile Boolean headphonesOverrideForTesting;
    private static volatile Integer ringerModeOverrideForTesting;

    private RamblerDictationSounds() {
    }

    static void setPlayerOverrideForTesting(PlaybackListener listener) {
        playerOverrideForTesting = listener;
    }

    static void setHeadphonesOverrideForTesting(Boolean connected) {
        headphonesOverrideForTesting = connected;
    }

    static void setRingerModeOverrideForTesting(Integer ringerMode) {
        ringerModeOverrideForTesting = ringerMode;
    }

    static void clearForTesting() {
        playerOverrideForTesting = null;
        headphonesOverrideForTesting = null;
        ringerModeOverrideForTesting = null;
        cancelAudition();
        release();
    }

    static boolean styleHasDoneCue(String style) {
        return true;
    }

    static float gainForVolume(String volume) {
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume);
        if (RamblerEnhancementsSettings.SOUND_VOLUME_LOUD.equals(normalized)) {
            return 1.0f;
        }
        if (RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM.equals(normalized)) {
            return 0.68f;
        }
        return 0.38f;
    }

    static String displayStyleName(String style) {
        return displayStyleName(null, style);
    }

    static String displayStyleName(Context context, String style) {
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
        if (RamblerEnhancementsSettings.SOUND_STYLE_CLICK.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_click);
        }
        if (RamblerEnhancementsSettings.SOUND_STYLE_WOOD.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_wood);
        }
        if (RamblerEnhancementsSettings.SOUND_STYLE_THOCK.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_thock);
        }
        if (RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_classic);
        }
        return RamblerText.get(context, R.string.rambler_sound_style_soft);
    }

    static String describeStyle(String style) {
        return describeStyle(null, style);
    }

    static String describeStyle(Context context, String style) {
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
        if (RamblerEnhancementsSettings.SOUND_STYLE_CLICK.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_click_desc);
        }
        if (RamblerEnhancementsSettings.SOUND_STYLE_WOOD.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_wood_desc);
        }
        if (RamblerEnhancementsSettings.SOUND_STYLE_THOCK.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_thock_desc);
        }
        if (RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_style_classic_desc);
        }
        return RamblerText.get(context, R.string.rambler_sound_style_soft_desc);
    }

    static String displayVolumeName(String volume) {
        return displayVolumeName(null, volume);
    }

    static String displayVolumeName(Context context, String volume) {
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume);
        if (RamblerEnhancementsSettings.SOUND_VOLUME_LOUD.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_volume_loud);
        }
        if (RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_sound_volume_medium);
        }
        return RamblerText.get(context, R.string.rambler_sound_volume_subtle);
    }

    static void playCue(Cue cue) {
        playCue(RamblerFlagRuntime.resolveContext(), cue, 0L);
    }

    static void playCue(Cue cue, long delayMs) {
        playCue(RamblerFlagRuntime.resolveContext(), cue, delayMs);
    }

    static void playCue(Context context, Cue cue) {
        playCue(context, cue, 0L);
    }

    static void playCue(Context context, Cue cue, long delayMs) {
        try {
            if (context == null || cue == null) {
                return;
            }
            if (!RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            if (!shouldPlayLiveCue(context)) {
                return;
            }
            String style = RamblerEnhancementsSettings.readDictationSoundsStyle(context);
            String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(context);
            if (delayMs > 0L && playerOverrideForTesting == null) {
                Handler handler = ensureMainHandler();
                if (handler != null) {
                    handler.removeCallbacksAndMessages(DELAYED_PLAY_TOKEN);
                    Context appCtx = context.getApplicationContext() != null
                            ? context.getApplicationContext()
                            : context;
                    handler.postAtTime(
                            () -> {
                                if (RamblerEnhancementsSettings.readDictationSoundsEnabled(appCtx)
                                        && shouldPlayLiveCue(appCtx)) {
                                    playSynthesized(style, volume, cue);
                                }
                            },
                            DELAYED_PLAY_TOKEN,
                            android.os.SystemClock.uptimeMillis() + delayMs);
                    return;
                }
            }
            playSynthesized(style, volume, cue);
        } catch (Throwable ignored) {
            // Audio cues are optional and must never disrupt dictation.
        }
    }

    /**
     * Plays a single preview cue from Settings (bypasses the headphones-only gate so the user
     * can sample sounds while configuring).
     *
     * @return {@code true} if the device is not muted on the active output route.
     */
    static boolean previewCue(Context context, String style, String volume, Cue cue) {
        try {
            if (context == null || cue == null) {
                return false;
            }
            cancelAudition();
            boolean audible = isAudibleForPreview(context);
            playSynthesized(style, volume, cue);
            return audible;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Auditions a style's Start &rarr; Commit (Done) cadence in Settings.
     *
     * @return {@code true} if the device is not muted on the active output route.
     */
    static boolean auditionStyle(Context context, String style, String volume) {
        try {
            if (context == null) {
                return false;
            }
            cancelAudition();
            String normalizedStyle =
                    RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
            String normalizedVolume =
                    RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume);
            boolean audible = isAudibleForPreview(context);
            playSynthesized(normalizedStyle, normalizedVolume, Cue.START);

            Handler handler = ensureMainHandler();
            if (handler != null) {
                long base = android.os.SystemClock.uptimeMillis();
                handler.postAtTime(
                        () -> playSynthesized(normalizedStyle, normalizedVolume, Cue.DONE),
                        AUDITION_TOKEN,
                        base + AUDITION_DONE_DELAY_MS);
            }
            return audible;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void cancelAudition() {
        try {
            Handler handler = mainHandler;
            if (handler != null) {
                handler.removeCallbacksAndMessages(AUDITION_TOKEN);
            }
        } catch (Throwable ignored) {
        }
    }

    static void cancelPendingDelayedCue() {
        try {
            Handler handler = mainHandler;
            if (handler != null) {
                handler.removeCallbacksAndMessages(DELAYED_PLAY_TOKEN);
            }
        } catch (Throwable ignored) {
        }
    }

    static void release() {
        cancelAudition();
        cancelPendingDelayedCue();
        synchronized (LOCK) {
            cachedStyle = null;
            cachedBuffers = null;
        }
    }

    /**
     * Hook called at entry of Gboard's {@code VoiceSoundManager.playSound(int)} so Gboard's
     * built-in mic start/end beep does not overlap or leak over custom dictation audio cues.
     */
    public static boolean shouldSuppressStockVoiceSound() {
        try {
            if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                return false;
            }
            Context context = RamblerFlagRuntime.resolveContext();
            return context != null
                    && RamblerEnhancementsSettings.readDictationSoundsEnabled(context);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean shouldPlayLiveCue(Context context) {
        if (context == null) {
            return false;
        }
        boolean headphones = isHeadphonesOrExternalAudioConnected(context);
        if (RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(context) && !headphones) {
            return false;
        }
        int ringerMode = resolveRingerMode(context);
        if (ringerMode == AudioManager.RINGER_MODE_SILENT) {
            return false;
        }
        if (ringerMode == AudioManager.RINGER_MODE_VIBRATE && !headphones) {
            return false;
        }
        return true;
    }

    static boolean isAudibleForPreview(Context context) {
        int ringerMode = resolveRingerMode(context);
        if (ringerMode == AudioManager.RINGER_MODE_SILENT) {
            return false;
        }
        return ringerMode != AudioManager.RINGER_MODE_VIBRATE
                || isHeadphonesOrExternalAudioConnected(context);
    }

    static boolean isHeadphonesOrExternalAudioConnected(Context context) {
        Boolean override = headphonesOverrideForTesting;
        if (override != null) {
            return override;
        }
        if (context == null) {
            return false;
        }
        try {
            AudioManager audioManager =
                    (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager == null) {
                return false;
            }
            AudioDeviceInfo[] outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (outputs == null) {
                return false;
            }
            for (AudioDeviceInfo device : outputs) {
                if (device == null) {
                    continue;
                }
                int type = device.getType();
                if (type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                        || type == AudioDeviceInfo.TYPE_USB_HEADSET
                        || type == AudioDeviceInfo.TYPE_HEARING_AID) {
                    return true;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        && (type == AudioDeviceInfo.TYPE_BLE_HEADSET
                        || type == AudioDeviceInfo.TYPE_BLE_SPEAKER)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static int resolveRingerMode(Context context) {
        Integer override = ringerModeOverrideForTesting;
        if (override != null) {
            return override;
        }
        if (context == null) {
            return AudioManager.RINGER_MODE_NORMAL;
        }
        try {
            AudioManager audioManager =
                    (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            return audioManager == null
                    ? AudioManager.RINGER_MODE_NORMAL
                    : audioManager.getRingerMode();
        } catch (Throwable ignored) {
            return AudioManager.RINGER_MODE_NORMAL;
        }
    }

    private static void playSynthesized(String style, String volume, Cue cue) {
        String normalizedStyle =
                RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);
        short[] pcm = resolveCachedPcm(normalizedStyle, cue);
        if (pcm == null || pcm.length == 0) {
            return;
        }
        float gain = gainForVolume(volume);
        PlaybackListener testOverride = playerOverrideForTesting;
        if (testOverride != null) {
            testOverride.onPlay(normalizedStyle, cue, gain, pcm);
            return;
        }
        Handler worker = ensureWorkerHandler();
        if (worker != null) {
            worker.post(() -> playPcmOnWorker(pcm, gain, worker));
        }
    }

    private static void playPcmOnWorker(short[] pcm, float gain, Handler worker) {
        AudioTrack track = null;
        try {
            int bufferBytes = pcm.length * 2;
            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            AudioFormat format = new AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build();
            track = new AudioTrack.Builder()
                    .setAudioAttributes(attributes)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            if (track.getState() == AudioTrack.STATE_UNINITIALIZED) {
                track.release();
                return;
            }
            int written = track.write(pcm, 0, pcm.length);
            if (written <= 0 || track.getState() != AudioTrack.STATE_INITIALIZED) {
                track.release();
                return;
            }
            track.setVolume(Math.max(0.0f, Math.min(1.0f, gain)));
            track.play();

            long durationMs = Math.max(20L, (pcm.length * 1000L) / SAMPLE_RATE_HZ);
            final AudioTrack trackToRelease = track;
            track = null;
            worker.postDelayed(() -> releaseTrackSafely(trackToRelease),
                    durationMs + TRACK_RELEASE_MARGIN_MS);
        } catch (Throwable ignored) {
            if (track != null) {
                releaseTrackSafely(track);
            }
        }
    }

    private static void releaseTrackSafely(AudioTrack track) {
        if (track == null) {
            return;
        }
        try {
            if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop();
            }
        } catch (Throwable ignored) {
        }
        try {
            track.release();
        } catch (Throwable ignored) {
        }
    }

    private static Handler ensureWorkerHandler() {
        synchronized (LOCK) {
            if (workerHandler != null) {
                return workerHandler;
            }
            try {
                workerThread = new HandlerThread("RamblerDictationSounds");
                workerThread.setDaemon(true);
                workerThread.start();
                Looper looper = workerThread.getLooper();
                if (looper != null) {
                    workerHandler = new Handler(looper);
                }
            } catch (Throwable ignored) {
                workerHandler = null;
            }
            return workerHandler;
        }
    }

    private static Handler ensureMainHandler() {
        if (mainHandler != null) {
            return mainHandler;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                mainHandler = new Handler(main);
            }
        } catch (Throwable ignored) {
        }
        return mainHandler;
    }

    private static short[] resolveCachedPcm(String normalizedStyle, Cue cue) {
        synchronized (LOCK) {
            if (cachedBuffers == null || !normalizedStyle.equals(cachedStyle)) {
                EnumMap<Cue, short[]> map = new EnumMap<Cue, short[]>(Cue.class);
                for (Cue c : Cue.values()) {
                    short[] synthesized = synthesizePcm(normalizedStyle, c);
                    if (synthesized != null) {
                        map.put(c, synthesized);
                    }
                }
                cachedStyle = normalizedStyle;
                cachedBuffers = map;
            }
            return cachedBuffers.get(cue);
        }
    }

    /**
     * Synthesizes a 44.1 kHz mono 16-bit PCM buffer for the given style and cue.
     */
    static short[] synthesizePcm(String style, Cue cue) {
        if (cue == null) {
            return null;
        }
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsStyle(style);

        double[] raw;
        int seed = normalized.hashCode() * 31 + cue.ordinal() * 997;

        if (RamblerEnhancementsSettings.SOUND_STYLE_CLICK.equals(normalized)) {
            raw = synthClick(cue, seed);
        } else if (RamblerEnhancementsSettings.SOUND_STYLE_WOOD.equals(normalized)) {
            raw = synthWood(cue, seed);
        } else if (RamblerEnhancementsSettings.SOUND_STYLE_THOCK.equals(normalized)) {
            raw = synthThock(cue, seed);
        } else if (RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC.equals(normalized)) {
            raw = synthClassic(cue);
        } else {
            raw = synthSoft(cue);
        }

        if (raw == null || raw.length == 0) {
            return null;
        }
        short[] pcm = new short[raw.length];
        for (int i = 0; i < raw.length; i++) {
            double clamped = Math.max(-1.0, Math.min(1.0, raw[i]));
            pcm[i] = (short) Math.round(clamped * 32767.0);
        }
        return pcm;
    }

    private static double[] synthSoft(Cue cue) {
        if (cue == Cue.START) {
            double dur = 0.044;
            int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
            double[] buf = new double[n];
            double ph1 = 0.0;
            double ph2 = 0.0;
            for (int i = 0; i < n; i++) {
                double t = i / (double) SAMPLE_RATE_HZ;
                double k = t / dur;
                double f = 510.0 + 170.0 * (1.0 - Math.exp(-k * 4.5));
                ph1 += (2.0 * Math.PI * f) / SAMPLE_RATE_HZ;
                ph2 += (2.0 * Math.PI * f * 2.0) / SAMPLE_RATE_HZ;
                double env = smoothAttack(t, 0.004) * Math.exp(-t / 0.015) * tailFade(i, n, 180);
                buf[i] = (Math.sin(ph1) + 0.14 * Math.sin(ph2)) * env;
            }
            return normalizePeak(buf, 0.72);
        }
        // DONE: two-note muted bell bloom (D5 -> A5)
        double dur = 0.110;
        int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
        double[] buf = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) SAMPLE_RATE_HZ;
            double env1 = smoothAttack(t, 0.004) * Math.exp(-t / 0.024);
            double v = (Math.sin(2.0 * Math.PI * 587.3 * t)
                    + 0.12 * Math.sin(2.0 * Math.PI * 1174.6 * t)) * env1 * 0.75;
            double t2 = t - 0.034;
            if (t2 > 0.0) {
                double env2 = smoothAttack(t2, 0.004) * Math.exp(-t2 / 0.032);
                v += (Math.sin(2.0 * Math.PI * 880.0 * t2)
                        + 0.10 * Math.sin(2.0 * Math.PI * 1760.0 * t2)) * env2 * 0.90;
            }
            buf[i] = v * tailFade(i, n, 260);
        }
        return normalizePeak(buf, 0.68);
    }

    private static double[] synthClick(Cue cue, int seed) {
        SimpleRng rng = new SimpleRng(seed);
        if (cue == Cue.START) {
            double dur = 0.024;
            int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
            double[] buf = new double[n];
            double prev = 0.0;
            for (int i = 0; i < n; i++) {
                double t = i / (double) SAMPLE_RATE_HZ;
                double noise = rng.nextSigned();
                double hp = noise - prev * 0.85;
                prev = noise;
                double snap = hp * Math.exp(-t / 0.0014) * 0.65;
                double ping = Math.sin(2.0 * Math.PI * 1950.0 * t) * Math.exp(-t / 0.0034) * 0.85;
                double body = Math.sin(2.0 * Math.PI * 880.0 * t) * Math.exp(-t / 0.0048) * 0.45;
                buf[i] = (snap + ping + body) * smoothAttack(t, 0.0005) * tailFade(i, n, 120);
            }
            return normalizePeak(buf, 0.75);
        }
        // DONE: crisp double micro-tick
        double dur = 0.058;
        int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
        double[] buf = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) SAMPLE_RATE_HZ;
            double v = Math.sin(2.0 * Math.PI * 1620.0 * t)
                    * Math.exp(-t / 0.0036) * smoothAttack(t, 0.0006) * 0.65;
            double t2 = t - 0.024;
            if (t2 > 0.0) {
                v += Math.sin(2.0 * Math.PI * 2180.0 * t2)
                        * Math.exp(-t2 / 0.0052) * smoothAttack(t2, 0.0006) * 0.85;
            }
            buf[i] = v * tailFade(i, n, 160);
        }
        return normalizePeak(buf, 0.65);
    }

    private static double[] synthWood(Cue cue, int seed) {
        SimpleRng rng = new SimpleRng(seed);
        if (cue == Cue.START) {
            double dur = 0.048;
            int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
            double[] buf = new double[n];
            double lp = 0.0;
            for (int i = 0; i < n; i++) {
                double t = i / (double) SAMPLE_RATE_HZ;
                lp += 0.18 * (rng.nextSigned() - lp);
                buf[i] = woodTapSample(t, 660.0, 0.011, lp) * tailFade(i, n, 180);
            }
            return normalizePeak(buf, 0.74);
        }
        // DONE: two-tap kalimba/wood interval
        double dur = 0.092;
        int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
        double[] buf = new double[n];
        double lp1 = 0.0;
        double lp2 = 0.0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SAMPLE_RATE_HZ;
            lp1 += 0.18 * (rng.nextSigned() - lp1);
            double v1 = woodTapSample(t, 587.0, 0.012, lp1) * 0.75;
            double v2 = 0.0;
            double t2 = t - 0.034;
            if (t2 > 0.0) {
                lp2 += 0.18 * (rng.nextSigned() - lp2);
                v2 = woodTapSample(t2, 784.0, 0.014, lp2) * 0.95;
            }
            buf[i] = (v1 + v2) * tailFade(i, n, 220);
        }
        return normalizePeak(buf, 0.70);
    }

    private static double woodTapSample(double t, double f0, double tau, double lpNoise) {
        if (t < 0.0) {
            return 0.0;
        }
        double mallet = lpNoise * Math.exp(-t / 0.0016) * 0.45;
        double fund = Math.sin(2.0 * Math.PI * f0 * t) * Math.exp(-t / tau);
        double over = Math.sin(2.0 * Math.PI * (f0 * 2.756) * t) * Math.exp(-t / (tau * 0.32)) * 0.30;
        double warm = Math.sin(2.0 * Math.PI * (f0 * 0.5) * t) * Math.exp(-t / (tau * 0.60)) * 0.14;
        return (fund + over + warm + mallet) * smoothAttack(t, 0.0012);
    }

    private static double[] synthThock(Cue cue, int seed) {
        SimpleRng rng = new SimpleRng(seed);
        if (cue == Cue.START) {
            double dur = 0.042;
            int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
            double[] buf = new double[n];
            double ph = 0.0;
            double lp = 0.0;
            for (int i = 0; i < n; i++) {
                double t = i / (double) SAMPLE_RATE_HZ;
                double f = 140.0 + 150.0 * Math.exp(-t / 0.0055);
                ph += (2.0 * Math.PI * f) / SAMPLE_RATE_HZ;
                lp += 0.14 * (rng.nextSigned() - lp);
                double body = Math.sin(ph) * Math.exp(-t / 0.0115);
                double sub = Math.sin(ph * 0.5) * Math.exp(-t / 0.013) * 0.32;
                double rim = Math.sin(2.0 * Math.PI * 620.0 * t) * Math.exp(-t / 0.0032) * 0.24;
                double thud = lp * Math.exp(-t / 0.0028) * 0.55;
                buf[i] = (body + sub + rim + thud) * smoothAttack(t, 0.001) * tailFade(i, n, 180);
            }
            return normalizePeak(buf, 0.80);
        }
        // DONE: warm mechanical double-thock commit settle (rising second keycap tap)
        double dur = 0.078;
        int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
        double[] buf = new double[n];
        double ph1 = 0.0;
        double ph2 = 0.0;
        double lp1 = 0.0;
        double lp2 = 0.0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SAMPLE_RATE_HZ;
            double f1 = 155.0 + 125.0 * Math.exp(-t / 0.0045);
            ph1 += (2.0 * Math.PI * f1) / SAMPLE_RATE_HZ;
            lp1 += 0.16 * (rng.nextSigned() - lp1);
            double v1 = (Math.sin(ph1) * Math.exp(-t / 0.009) * 0.72
                    + Math.sin(2.0 * Math.PI * 720.0 * t) * Math.exp(-t / 0.0026) * 0.24
                    + lp1 * Math.exp(-t / 0.0022) * 0.35) * smoothAttack(t, 0.0008);
            double v2 = 0.0;
            double t2 = t - 0.028;
            if (t2 > 0.0) {
                double f2 = 205.0 + 145.0 * Math.exp(-t2 / 0.005);
                ph2 += (2.0 * Math.PI * f2) / SAMPLE_RATE_HZ;
                lp2 += 0.16 * (rng.nextSigned() - lp2);
                v2 = (Math.sin(ph2) * Math.exp(-t2 / 0.011) * 0.90
                        + Math.sin(2.0 * Math.PI * 960.0 * t2) * Math.exp(-t2 / 0.0030) * 0.28
                        + lp2 * Math.exp(-t2 / 0.0022) * 0.32) * smoothAttack(t2, 0.0008);
            }
            buf[i] = (v1 + v2) * tailFade(i, n, 200);
        }
        return normalizePeak(buf, 0.76);
    }

    private static double[] synthClassic(Cue cue) {
        if (cue == Cue.START) {
            double dur = 0.064;
            int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
            double[] buf = new double[n];
            for (int i = 0; i < n; i++) {
                double t = i / (double) SAMPLE_RATE_HZ;
                double v = 0.0;
                if (t < 0.030) {
                    v += Math.sin(2.0 * Math.PI * 660.0 * t)
                            * smoothAttack(t, 0.003) * Math.exp(-t / 0.016) * 0.80;
                }
                double t2 = t - 0.022;
                if (t2 > 0.0) {
                    v += Math.sin(2.0 * Math.PI * 880.0 * t2)
                            * smoothAttack(t2, 0.003) * Math.exp(-t2 / 0.018);
                }
                buf[i] = v * tailFade(i, n, 180);
            }
            return normalizePeak(buf, 0.66);
        }
        // DONE: single clean confirmation chime (B5)
        double dur = 0.072;
        int n = (int) Math.round(SAMPLE_RATE_HZ * dur);
        double[] buf = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) SAMPLE_RATE_HZ;
            double e = smoothAttack(t, 0.004) * Math.exp(-t / 0.022);
            buf[i] = (Math.sin(2.0 * Math.PI * 987.77 * t)
                    + 0.08 * Math.sin(2.0 * Math.PI * 1975.5 * t)) * e * tailFade(i, n, 220);
        }
        return normalizePeak(buf, 0.62);
    }

    private static double smoothAttack(double t, double attackSec) {
        if (t >= attackSec) {
            return 1.0;
        }
        return 0.5 - 0.5 * Math.cos((Math.PI * t) / attackSec);
    }

    private static double tailFade(int i, int n, int fadeSamples) {
        int rem = n - 1 - i;
        if (rem >= fadeSamples) {
            return 1.0;
        }
        return 0.5 - 0.5 * Math.cos((Math.PI * Math.max(0, rem)) / fadeSamples);
    }

    private static double[] normalizePeak(double[] buf, double targetPeak) {
        double maxAbs = 0.0;
        for (double v : buf) {
            double a = Math.abs(v);
            if (a > maxAbs) {
                maxAbs = a;
            }
        }
        if (maxAbs > 1e-6) {
            double scale = targetPeak / maxAbs;
            for (int i = 0; i < buf.length; i++) {
                buf[i] *= scale;
            }
        }
        return buf;
    }

    private static final class SimpleRng {
        private int state;

        SimpleRng(int seed) {
            this.state = seed == 0 ? 0x9E3779B9 : seed;
        }

        double nextSigned() {
            state = state * 1664525 + 1013904223;
            return ((state >>> 8) / (double) 0x00FFFFFF) * 2.0 - 1.0;
        }
    }

    // Legacy entry points used by the patch hooks.
    static void playListeningStart() {
        playListeningStart(RamblerFlagRuntime.resolveContext());
    }

    static void playListeningStart(Context context) {
        playCue(context, Cue.START);
    }

    static void playListeningStop() {
        playListeningStop(RamblerFlagRuntime.resolveContext());
    }

    static void playListeningStop(Context context) {
        playCue(context, Cue.DONE);
    }

    static void playVoiceError() {
        playVoiceError(RamblerFlagRuntime.resolveContext());
    }

    static void playVoiceError(Context context) {
        try {
            if (context == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            AudioManager audioManager = resolveAudioManager(context);
            if (audioManager != null) {
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } catch (Throwable ignored) {
            // Dictation sounds are optional and must never interrupt dictation.
        }
    }

    static void onVoiceSoundPlayed(int soundId) {
        onVoiceSoundPlayed(soundId, RamblerFlagRuntime.resolveContext());
    }

    static void onVoiceSoundPlayed(int soundId, Context context) {
        try {
            if (context == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            AudioManager audioManager = resolveAudioManager(context);
            if (audioManager != null) {
                switch (soundId) {
                    case AudioManager.FX_KEYPRESS_STANDARD:
                    case AudioManager.FX_KEYPRESS_SPACEBAR:
                    case AudioManager.FX_KEYPRESS_DELETE:
                        audioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_UP);
                        break;
                    default:
                        break;
                }
            }
        } catch (Throwable ignored) {
            // Dictation sounds are optional and must never interrupt dictation.
        }
    }

    private static AudioManager resolveAudioManager(Context context) {
        try {
            return (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
