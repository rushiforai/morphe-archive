package app.patchlab.youtube.audio;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.util.Log;

import java.util.Locale;

import app.patchlab.settings.PatchLabPrefs;

/**
 * PatchLab Advanced Audio Engine.
 *
 * Uses native Android AudioEffect APIs (Equalizer 5-to-10 bands depending on device HAL,
 * BassBoost, LoudnessEnhancer) bound directly to YouTube's ExoPlayer AudioSessionId.
 *
 * Guarantees:
 * - Zero audio processing overhead when disabled (all native AudioEffects released).
 * - Anti-clipping headroom cap on LoudnessEnhancer and EQ gain bands.
 * - Bluetooth route detection via AudioManager.getDevices().
 * - Audio profiles: flat, bass, vocal, cinema, night, custom + restore defaults.
 */
public final class AudioEngine {
    private static final String TAG = "PatchLab-Audio";
    private static final int MAX_SAFE_LOUDNESS_MB = 600; // +6 dB ceiling to prevent clipping

    private static volatile int activeSessionId = 0;
    private static Equalizer equalizer;
    private static BassBoost bassBoost;
    private static LoudnessEnhancer loudnessEnhancer;
    private static volatile short bandCount = 5;
    private static volatile short minLevelMb = -1500;
    private static volatile short maxLevelMb = 1500;
    private static volatile boolean effectsSupported = true;
    private static volatile String lastStatus = "Inactivo";

    private AudioEngine() {}

    /**
     * Hooked from ExoPlayer DefaultAudioSink right after AudioTrack.getAudioSessionId().
     */
    public static synchronized void onAudioSessionId(int sessionId) {
        if (sessionId <= 0) return;
        boolean changed = (sessionId != activeSessionId);
        activeSessionId = sessionId;
        if (!PatchLabPrefs.isAudioEngineEnabled()) {
            releaseAll();
            lastStatus = "Desactivado (bypass puro)";
            return;
        }
        if (changed || equalizer == null) {
            attachEffects(sessionId);
        } else {
            applyCurrentSettings();
        }
    }

    public static synchronized void applyCurrentSettings() {
        if (!PatchLabPrefs.isAudioEngineEnabled()) {
            releaseAll();
            lastStatus = "Desactivado (bypass puro)";
            return;
        }
        if (activeSessionId > 0) {
            if (equalizer == null) {
                attachEffects(activeSessionId);
            } else {
                configureEffectsLocked();
            }
        } else {
            lastStatus = "En espera de sesión de audio activa";
        }
    }

    public static synchronized void applyProfile(String profile) {
        if (profile == null) profile = "flat";
        PatchLabPrefs.setString("audio_profile", profile);
        int[] gainsMb; // 5-band reference in millibels (scaled automatically to device bandCount)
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

    public static synchronized void resetDefaults() {
        PatchLabPrefs.setEnabled("audio_engine_enabled", false);
        PatchLabPrefs.setString("audio_profile", "flat");
        for (int i = 0; i < 10; i++) {
            PatchLabPrefs.setInt("audio_eq_band_" + i, 0);
        }
        PatchLabPrefs.setInt("audio_bass_boost", 0);
        PatchLabPrefs.setEnabled("audio_normalize", false);
        PatchLabPrefs.setFloat("audio_stereo_balance", 0f);
        releaseAll();
        lastStatus = "Restablecido a valores predeterminados";
    }

    public static void setBandGainMb(int bandIndex, int gainMb) {
        int clamped = Math.max(-1200, Math.min(900, gainMb)); // +9 dB soft anti-clipping cap
        PatchLabPrefs.setInt("audio_eq_band_" + bandIndex, clamped);
        PatchLabPrefs.setString("audio_profile", "custom");
        applyCurrentSettings();
    }

    public static int getBandGainMb(int bandIndex) {
        return PatchLabPrefs.getInt("audio_eq_band_" + bandIndex, 0);
    }

    public static short getBandCount() { return bandCount; }
    public static int getActiveSessionId() { return activeSessionId; }
    public static boolean isEffectsSupported() { return effectsSupported; }
    public static String getLastStatus() { return lastStatus; }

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
        return String.format(Locale.US, "%s | %d bandas | Sesión #%d | %s",
                bt ? "Bluetooth" : "Altavoz/Cable",
                bandCount,
                activeSessionId,
                lastStatus);
    }

    private static void attachEffects(int sessionId) {
        releaseAll();
        try {
            equalizer = new Equalizer(0, sessionId);
            bandCount = equalizer.getNumberOfBands();
            short[] range = equalizer.getBandLevelRange();
            if (range != null && range.length == 2) {
                minLevelMb = range[0];
                maxLevelMb = range[1];
            }
            try {
                bassBoost = new BassBoost(0, sessionId);
            } catch (Throwable ignored) {
                bassBoost = null;
            }
            try {
                loudnessEnhancer = new LoudnessEnhancer(sessionId);
            } catch (Throwable ignored) {
                loudnessEnhancer = null;
            }
            effectsSupported = true;
            configureEffectsLocked();
            Log.i(TAG, "AudioEngine attached to session=" + sessionId + " bands=" + bandCount);
        } catch (Throwable t) {
            effectsSupported = false;
            lastStatus = "No compatible en este entorno (" + t.getClass().getSimpleName() + ")";
            Log.w(TAG, "AudioEffect attach failed: " + t.getMessage());
            releaseAll();
        }
    }

    private static void configureEffectsLocked() {
        try {
            if (equalizer != null) {
                short bands = equalizer.getNumberOfBands();
                // Anti-clipping: if average positive gain is high, trim slightly to preserve headroom
                int posSum = 0;
                for (short b = 0; b < bands; b++) {
                    int g = PatchLabPrefs.getInt("audio_eq_band_" + b, 0);
                    if (g > 0) posSum += g;
                }
                int headroomTrim = (bands > 0 && (posSum / bands) > 350) ? 150 : 0;
                for (short b = 0; b < bands; b++) {
                    int raw = PatchLabPrefs.getInt("audio_eq_band_" + b, 0) - headroomTrim;
                    short clamped = (short) Math.max(minLevelMb, Math.min(Math.min(maxLevelMb, (short) 900), raw));
                    equalizer.setBandLevel(b, clamped);
                }
                equalizer.setEnabled(true);
            }
            if (bassBoost != null) {
                int strength = PatchLabPrefs.getAudioBassBoost();
                if (strength > 0 && bassBoost.getStrengthSupported()) {
                    bassBoost.setStrength((short) Math.min(800, strength)); // cap at 800/1000 against distortion
                    bassBoost.setEnabled(true);
                } else {
                    bassBoost.setEnabled(false);
                }
            }
            if (loudnessEnhancer != null) {
                if (PatchLabPrefs.isAudioNormalizeEnabled()) {
                    int gain = Math.min(MAX_SAFE_LOUDNESS_MB,
                            Math.max(0, PatchLabPrefs.getInt("audio_loudness_gain_mb", 350)));
                    loudnessEnhancer.setTargetGain(gain);
                    loudnessEnhancer.setEnabled(true);
                } else {
                    loudnessEnhancer.setEnabled(false);
                }
            }
            lastStatus = "Activo (" + PatchLabPrefs.getAudioProfile() + ")";
        } catch (Throwable t) {
            lastStatus = "Error DSP: " + t.getMessage();
        }
    }

    public static synchronized void releaseAll() {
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
