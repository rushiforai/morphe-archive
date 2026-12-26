package app.patchlab.youtube.audio;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.dubbing.AiDubbingEngine;

/**
 * PatchLab Advanced Audio Engine (v2 — non-blocking off ExoPlayer audio thread).
 *
 * Uses native Android AudioEffect APIs (Equalizer 5-to-10 bands depending on device HAL,
 * BassBoost, LoudnessEnhancer) bound to YouTube's ExoPlayer AudioSessionId,
 * plus real-time hardware Stereo Balance via AudioTrack.setStereoVolume(left, right).
 *
 * CRITICAL: All AudioEffect creation, Binder configuration, and release operations execute
 * asynchronously on a dedicated single-thread background executor so ExoPlayer's
 * DefaultAudioSink.handleBuffer() hot path NEVER blocks on AudioFlinger IPC or locks.
 */
public final class AudioEngine {
    private static final String TAG = "PatchLab-Audio";
    private static final int MAX_SAFE_LOUDNESS_MB = 600; // +6 dB ceiling to prevent clipping

    private static final ExecutorService AUDIO_FX_EXECUTOR = Executors.newSingleThreadExecutor(
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "PatchLab-AudioFx");
                    t.setDaemon(true);
                    return t;
                }
            });

    private static volatile int activeSessionId = 0;
    private static volatile int attachedSessionId = 0;
    private static volatile int failedSessionId = 0;
    private static volatile boolean settingsDirty = false;

    private static volatile WeakReference<AudioTrack> lastAudioTrackRef = new WeakReference<AudioTrack>(null);
    private static volatile float lastBaseVolume = 1.0f;

    // Only accessed on AUDIO_FX_EXECUTOR (plus synchronized guard for safety)
    private static Equalizer equalizer;
    private static BassBoost bassBoost;
    private static LoudnessEnhancer loudnessEnhancer;

    private static volatile short bandCount = 5;
    private static volatile short minLevelMb = -1500;
    private static volatile short maxLevelMb = 1500;
    private static volatile boolean effectsSupported = true;
    private static volatile String lastStatusCode = "idle";
    private static volatile String lastStatusDetail = "";

    private AudioEngine() {}

    /**
     * Hooked from ExoPlayer DefaultAudioSink right after AudioTrack.getAudioSessionId().
     * Lock-free and non-blocking on the hot audio thread: dispatches any AudioEffect work
     * to AUDIO_FX_EXECUTOR only when the session changes or user settings changed.
     */
    public static void onAudioSessionId(final int sessionId) {
        if (sessionId <= 0) return;
        activeSessionId = sessionId;

        if (!PatchLabPrefs.isAudioEngineEnabled()) {
            if (attachedSessionId != 0) {
                AUDIO_FX_EXECUTOR.execute(new Runnable() {
                    @Override
                    public void run() {
                        releaseAllInternal("disabled");
                    }
                });
            } else {
                setStatus("disabled", "");
            }
            return;
        }

        // Fast lock-free exit when session is already configured and settings haven't changed
        if (sessionId == attachedSessionId && !settingsDirty) {
            return;
        }
        // Never retry in a loop if this HAL session already rejected AudioEffect
        if (sessionId == failedSessionId && !settingsDirty) {
            return;
        }

        AUDIO_FX_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                syncSessionOnWorker(sessionId);
            }
        });
    }

    /**
     * Hooked from DefaultAudioSink.setVolumeInternal() in place of AudioTrack.setVolume(float).
     * Applies true hardware stereo balance when AudioEngine is active and balance != 0.
     */
    @SuppressWarnings("deprecation")
    public static int applyAudioTrackVolume(AudioTrack track, float volume) {
        if (track == null) return AudioTrack.ERROR_INVALID_OPERATION;
        lastAudioTrackRef = new WeakReference<AudioTrack>(track);
        lastBaseVolume = volume;
        try {
            float duck = AiDubbingEngine.getOriginalVolumeMultiplier();
            float effective = volume * duck;
            if (PatchLabPrefs.isAudioEngineEnabled()) {
                float bal = PatchLabPrefs.getAudioStereoBalance(); // -1.0 (L) .. +1.0 (R)
                if (Math.abs(bal) > 0.01f) {
                    float left = bal > 0f ? effective * (1f - bal) : effective;
                    float right = bal < 0f ? effective * (1f + bal) : effective;
                    return track.setStereoVolume(
                            Math.max(0f, Math.min(1f, left)),
                            Math.max(0f, Math.min(1f, right)));
                }
            }
            return track.setVolume(effective);
        } catch (Throwable t) {
            try { return track.setVolume(volume); } catch (Throwable ignored) { return AudioTrack.SUCCESS; }
        }
    }

    public static void reapplyTrackVolumePublic() {
        reapplyTrackVolume();
    }

    public static void setStereoBalance(float balance) {
        PatchLabPrefs.setFloat("audio_stereo_balance", Math.max(-1f, Math.min(1f, balance)));
        reapplyTrackVolume();
    }

    private static void reapplyTrackVolume() {
        AudioTrack track = lastAudioTrackRef.get();
        if (track != null) {
            try {
                if (track.getState() == AudioTrack.STATE_INITIALIZED) {
                    applyAudioTrackVolume(track, lastBaseVolume);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void applyCurrentSettings() {
        reapplyTrackVolume();
        settingsDirty = true;
        failedSessionId = 0;
        final int session = activeSessionId;
        AUDIO_FX_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                if (!PatchLabPrefs.isAudioEngineEnabled()) {
                    releaseAllInternal("disabled");
                    return;
                }
                if (session > 0) {
                    syncSessionOnWorker(session);
                } else {
                    settingsDirty = false;
                    setStatus("waiting", "");
                }
            }
        });
    }

    public static void applyProfile(String profile) {
        if (profile == null) profile = "flat";
        PatchLabPrefs.setString("audio_profile", profile);
        int[] gainsMb;
        int bass = 0;
        boolean norm = false;
        switch (profile) {
            case "bass":
                gainsMb = new int[]{450, 300, 0, 100, 150};
                bass = 450;
                break;
            case "vocal":
                gainsMb = new int[]{-150, 100, 400, 350, 100};
                bass = 0;
                norm = true;
                break;
            case "cinema":
                gainsMb = new int[]{350, 200, 100, 250, 300};
                bass = 300;
                norm = true;
                break;
            case "night":
                gainsMb = new int[]{-250, 50, 250, 150, -150};
                bass = 0;
                norm = true;
                break;
            case "flat":
            default:
                gainsMb = new int[]{0, 0, 0, 0, 0};
                bass = 0;
                norm = false;
                break;
        }
        for (int i = 0; i < gainsMb.length; i++) {
            PatchLabPrefs.setInt("audio_eq_band_" + i, gainsMb[i]);
        }
        PatchLabPrefs.setInt("audio_bass_boost", bass);
        PatchLabPrefs.setEnabled("audio_normalize", norm);
        applyCurrentSettings();
    }

    public static void resetDefaults() {
        PatchLabPrefs.setEnabled("audio_engine_enabled", false);
        PatchLabPrefs.setString("audio_profile", "flat");
        for (int i = 0; i < 10; i++) {
            PatchLabPrefs.setInt("audio_eq_band_" + i, 0);
        }
        PatchLabPrefs.setInt("audio_bass_boost", 0);
        PatchLabPrefs.setEnabled("audio_normalize", false);
        PatchLabPrefs.setFloat("audio_stereo_balance", 0f);
        settingsDirty = false;
        failedSessionId = 0;
        reapplyTrackVolume();
        AUDIO_FX_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                releaseAllInternal("reset");
            }
        });
    }

    public static void setBandGainMb(int bandIndex, int gainMb) {
        int clamped = Math.max(-1200, Math.min(900, gainMb));
        PatchLabPrefs.setInt("audio_eq_band_" + bandIndex, clamped);
        PatchLabPrefs.setString("audio_profile", "custom");
        applyCurrentSettings();
    }

    public static int getBandGainMb(int bandIndex) {
        return PatchLabPrefs.getInt("audio_eq_band_" + bandIndex, 0);
    }

    private static void setStatus(String code, String detail) {
        lastStatusCode = code != null ? code : "idle";
        lastStatusDetail = detail != null ? detail : "";
    }

    public static short getBandCount() { return bandCount; }
    public static int getActiveSessionId() { return activeSessionId; }
    public static boolean isEffectsSupported() { return effectsSupported; }
    public static String getLastStatus() {
        String code = lastStatusCode;
        String detail = lastStatusDetail;
        if ("disabled".equals(code)) return PatchLabPrefs.tr("Desactivado (bypass puro)", "Disabled (pure bypass)");
        if ("waiting".equals(code)) return PatchLabPrefs.tr("En espera de sesión de audio activa", "Waiting for active audio session");
        if ("reset".equals(code)) return PatchLabPrefs.tr("Restablecido a valores predeterminados", "Reset to defaults");
        if ("active".equals(code)) return PatchLabPrefs.tr("Activo", "Active") + " (" + detail + ")";
        if ("unsupported".equals(code)) return PatchLabPrefs.tr("No compatible en este entorno", "Unsupported in this environment") + " (" + detail + ")";
        if ("error".equals(code)) return PatchLabPrefs.tr("Error DSP: ", "DSP Error: ") + detail;
        return PatchLabPrefs.tr("Inactivo", "Idle");
    }

    public static boolean isBluetoothAudioActive(Context ctx) {
        try {
            if (ctx == null) ctx = PatchLabPrefs.getAppContext();
            if (ctx == null) return false;
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            AudioDeviceInfo[] devs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            for (AudioDeviceInfo d : devs) {
                int t = d.getType();
                if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                        || t == AudioDeviceInfo.TYPE_BLE_HEADSET
                        || t == AudioDeviceInfo.TYPE_BLE_SPEAKER) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static String getAudioRouteSummary(Context ctx) {
        boolean bt = isBluetoothAudioActive(ctx);
        return String.format(Locale.US, "%s | %d %s | %s #%d | %s",
                bt ? "Bluetooth" : PatchLabPrefs.tr("Altavoz/Cable", "Speaker/Wired"),
                bandCount,
                PatchLabPrefs.tr("bandas", "bands"),
                PatchLabPrefs.tr("Sesión", "Session"),
                activeSessionId,
                getLastStatus());
    }

    private static synchronized void syncSessionOnWorker(int sessionId) {
        if (sessionId <= 0 || sessionId != activeSessionId) {
            return; // Superseded by a newer AudioTrack session
        }
        if (!PatchLabPrefs.isAudioEngineEnabled()) {
            releaseAllInternal("disabled");
            return;
        }
        if (sessionId == attachedSessionId && equalizer != null && !settingsDirty) {
            return;
        }
        if (sessionId != attachedSessionId || equalizer == null) {
            attachEffectsLocked(sessionId);
        } else {
            configureEffectsLocked(sessionId);
        }
    }

    private static void attachEffectsLocked(int sessionId) {
        releaseEffectsOnlyLocked();
        try {
            Equalizer eq = new Equalizer(0, sessionId);
            bandCount = eq.getNumberOfBands();
            short[] range = eq.getBandLevelRange();
            if (range != null && range.length == 2) {
                minLevelMb = range[0];
                maxLevelMb = range[1];
            }
            equalizer = eq;
            attachedSessionId = sessionId;
            failedSessionId = 0;
            effectsSupported = true;
            configureEffectsLocked(sessionId);
            Log.i(TAG, "AudioEngine attached async to session=" + sessionId + " bands=" + bandCount);
        } catch (Throwable t) {
            effectsSupported = false;
            failedSessionId = sessionId;
            attachedSessionId = 0;
            settingsDirty = false;
            setStatus("unsupported", t.getClass().getSimpleName());
            Log.w(TAG, "AudioEffect attach failed for session=" + sessionId + ": " + t.getMessage());
            releaseEffectsOnlyLocked();
        }
    }

    private static void configureEffectsLocked(int sessionId) {
        try {
            if (equalizer != null) {
                short bands = equalizer.getNumberOfBands();
                int posSum = 0;
                boolean anyNonZero = false;
                for (short b = 0; b < bands; b++) {
                    int g = PatchLabPrefs.getInt("audio_eq_band_" + b, 0);
                    if (g != 0) anyNonZero = true;
                    if (g > 0) posSum += g;
                }
                int headroomTrim = (bands > 0 && (posSum / bands) > 350) ? 150 : 0;
                for (short b = 0; b < bands; b++) {
                    int raw = PatchLabPrefs.getInt("audio_eq_band_" + b, 0) - headroomTrim;
                    short clamped = (short) Math.max(minLevelMb, Math.min(Math.min(maxLevelMb, (short) 900), raw));
                    equalizer.setBandLevel(b, clamped);
                }
                equalizer.setEnabled(anyNonZero);
            }

            // Lazily attach BassBoost ONLY when user requests strength > 0 to minimize HAL effect nodes
            int strength = PatchLabPrefs.getAudioBassBoost();
            if (strength > 0) {
                if (bassBoost == null) {
                    try { bassBoost = new BassBoost(0, sessionId); } catch (Throwable ignored) { bassBoost = null; }
                }
                if (bassBoost != null && bassBoost.getStrengthSupported()) {
                    bassBoost.setStrength((short) Math.min(800, strength));
                    bassBoost.setEnabled(true);
                }
            } else if (bassBoost != null) {
                try { bassBoost.setEnabled(false); bassBoost.release(); } catch (Throwable ignored) {}
                bassBoost = null;
            }

            // Lazily attach LoudnessEnhancer ONLY when normalization is enabled
            if (PatchLabPrefs.isAudioNormalizeEnabled()) {
                if (loudnessEnhancer == null) {
                    try { loudnessEnhancer = new LoudnessEnhancer(sessionId); } catch (Throwable ignored) { loudnessEnhancer = null; }
                }
                if (loudnessEnhancer != null) {
                    int gain = Math.min(MAX_SAFE_LOUDNESS_MB,
                            Math.max(0, PatchLabPrefs.getInt("audio_loudness_gain_mb", 350)));
                    loudnessEnhancer.setTargetGain(gain);
                    loudnessEnhancer.setEnabled(true);
                }
            } else if (loudnessEnhancer != null) {
                try { loudnessEnhancer.setEnabled(false); loudnessEnhancer.release(); } catch (Throwable ignored) {}
                loudnessEnhancer = null;
            }

            settingsDirty = false;
            setStatus("active", PatchLabPrefs.getAudioProfile());
        } catch (Throwable t) {
            settingsDirty = false;
            setStatus("error", t.getMessage());
            Log.w(TAG, "AudioEffect configure failed: " + t.getMessage());
        }
    }

    public static void releaseAll() {
        AUDIO_FX_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                releaseAllInternal("idle");
            }
        });
    }

    private static synchronized void releaseAllInternal(String statusCode) {
        releaseEffectsOnlyLocked();
        attachedSessionId = 0;
        settingsDirty = false;
        if (statusCode != null) setStatus(statusCode, "");
    }

    private static void releaseEffectsOnlyLocked() {
        if (equalizer != null) {
            try { equalizer.setEnabled(false); equalizer.release(); } catch (Throwable ignored) {}
            equalizer = null;
        }
        if (bassBoost != null) {
            try { bassBoost.setEnabled(false); bassBoost.release(); } catch (Throwable ignored) {}
            bassBoost = null;
        }
        if (loudnessEnhancer != null) {
            try { loudnessEnhancer.setEnabled(false); loudnessEnhancer.release(); } catch (Throwable ignored) {}
            loudnessEnhancer = null;
        }
    }
}
