// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyAudioStudio.java
// Java / Android API 26+ / Standard Android AudioEffect DSP (EQ, BassBoost, LoudnessEnhancer & Safe Ceiling)
// Strictly uses standard Android AudioEffect APIs on Spotify's own audioSessionId — zero audio capture/ripping, zero DRM access.

package app.zaxor.extension.spotify.playback;

import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;

import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyAudioStudio {

    public static final String[] PRESET_NAMES_EN = {
            "Flat (Stock)",
            "Studio Warm",
            "Deep Bass",
            "Vocal Clarity",
            "Late Night",
            "Acoustic",
            "Electronic / EDM",
            "Rock & Metal",
            "Jazz & Soul",
            "Hip-Hop / Rap",
            "Classical",
            "Podcast Voice"
    };

    public static final String[] PRESET_NAMES_VI = {
            "Phẳng (Mặc định)",
            "Phòng thu ấm",
            "Siêu trầm (Deep Bass)",
            "Giọng hát rõ nét",
            "Nghe đêm dịu nhẹ",
            "Mộc (Acoustic)",
            "Điện tử / EDM",
            "Rock & Metal",
            "Jazz & Soul",
            "Hip-Hop / Rap",
            "Cổ điển (Classical)",
            "Giọng nói Podcast"
    };

    // 5-band reference curves in millibels (-1200..+1200 mB, i.e., -12..+12 dB)
    public static final short[][] PRESET_CURVES_MB = {
            {0, 0, 0, 0, 0},             // 0: Flat
            {250, 150, 0, 100, 150},     // 1: Studio Warm
            {550, 350, 0, 50, 150},      // 2: Deep Bass
            {-150, 100, 400, 350, 100},  // 3: Vocal Clarity
            {150, 100, 150, -100, -250}, // 4: Late Night
            {150, 100, 150, 250, 200},   // 5: Acoustic
            {450, 250, -100, 250, 400},  // 6: EDM
            {350, 150, -150, 250, 400},  // 7: Rock
            {200, 100, -100, 200, 300},  // 8: Jazz
            {500, 300, 0, 100, 200},     // 9: Hip-Hop
            {100, 0, 0, 200, 300},       // 10: Classical
            {-300, 100, 450, 300, -150}  // 11: Podcast
    };

    private static final Object LOCK = new Object();
    private static volatile int currentSessionId = -1;
    private static volatile String activeDeviceSlot = "speaker";
    private static volatile boolean deviceWatcherRegistered;
    private static Equalizer equalizer;
    private static BassBoost bassBoost;
    private static LoudnessEnhancer loudnessEnhancer;

    private SpotifyAudioStudio() {
    }

    /** Classifies Android AudioDeviceInfo output types into a canonical Spotify X0R EQ profile slot. */
    public static String classifyOutputDeviceType(int deviceType) {
        switch (deviceType) {
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
                return "wired";
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_BLUETOOTH_SCO:
            case AudioDeviceInfo.TYPE_HEARING_AID:
            case 26: // AudioDeviceInfo.TYPE_BLE_HEADSET (API 31)
            case 27: // AudioDeviceInfo.TYPE_BLE_SPEAKER (API 31)
            case 30: // AudioDeviceInfo.TYPE_BLE_BROADCAST (API 33)
                return "bluetooth";
            case AudioDeviceInfo.TYPE_USB_HEADSET:
            case AudioDeviceInfo.TYPE_USB_DEVICE:
            case AudioDeviceInfo.TYPE_USB_ACCESSORY:
                return "usb_dac";
            case AudioDeviceInfo.TYPE_HDMI:
            case AudioDeviceInfo.TYPE_HDMI_ARC:
            case AudioDeviceInfo.TYPE_LINE_ANALOG:
            case AudioDeviceInfo.TYPE_LINE_DIGITAL:
            case AudioDeviceInfo.TYPE_AUX_LINE:
            case AudioDeviceInfo.TYPE_DOCK:
                return "car_hdmi";
            default:
                return "speaker";
        }
    }

    /** Resolves highest-priority connected audio output slot (USB DAC > Wired > Bluetooth > Car/HDMI > Speaker). */
    public static String detectActiveOutputSlot(Context context) {
        if (context == null) return activeDeviceSlot;
        try {
            Context appCtx = context.getApplicationContext();
            if (appCtx == null) appCtx = context;
            AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return activeDeviceSlot;
            AudioDeviceInfo[] outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (outputs == null) return "speaker";
            int bestPriority = 0;
            String best = "speaker";
            for (AudioDeviceInfo dev : outputs) {
                if (dev == null) continue;
                String slot = classifyOutputDeviceType(dev.getType());
                int prio = slotPriority(slot);
                if (prio > bestPriority) {
                    bestPriority = prio;
                    best = slot;
                }
            }
            return best;
        } catch (Throwable ignored) {
            return activeDeviceSlot;
        }
    }

    private static int slotPriority(String slot) {
        if ("usb_dac".equals(slot)) return 4;
        if ("wired".equals(slot)) return 3;
        if ("bluetooth".equals(slot)) return 2;
        if ("car_hdmi".equals(slot)) return 1;
        return 0;
    }

    public static boolean isPersonalHeadphoneRoute(Context context) {
        String slot = detectActiveOutputSlot(context);
        return "wired".equals(slot) || "bluetooth".equals(slot) || "usb_dac".equals(slot);
    }

    public static String getCurrentDeviceSlot() {
        return activeDeviceSlot;
    }

    public static String getCurrentDeviceLabel(Context context, boolean vi) {
        String slot = detectActiveOutputSlot(context);
        activeDeviceSlot = slot;
        return formatDeviceSlotLabel(slot, vi);
    }

    public static String formatDeviceSlotLabel(String slot, boolean vi) {
        if ("wired".equals(slot)) return vi ? "Tai nghe dây" : "Wired Headset";
        if ("bluetooth".equals(slot)) return vi ? "Tai nghe / Loa Bluetooth" : "Bluetooth Audio";
        if ("usb_dac".equals(slot)) return vi ? "USB Audio / DAC" : "USB Audio / DAC";
        if ("car_hdmi".equals(slot)) return vi ? "Xe hơi / Line-Out / HDMI" : "Car / Line-Out / HDMI";
        return vi ? "Loa điện thoại" : "Phone Speaker";
    }

    /** Registers API 26+ AudioDeviceCallback to auto-switch DSP profiles on plug/unplug/Bluetooth route changes. */
    public static void registerOutputDeviceWatcher(Context context) {
        if (context == null || deviceWatcherRegistered) return;
        final Context appCtx = context.getApplicationContext();
        if (appCtx == null) return;
        synchronized (LOCK) {
            if (deviceWatcherRegistered) return;
            try {
                AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                if (am == null) return;
                activeDeviceSlot = detectActiveOutputSlot(appCtx);
                am.registerAudioDeviceCallback(new AudioDeviceCallback() {
                    @Override public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                        onAudioRouteChanged(appCtx);
                    }
                    @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                        onAudioRouteChanged(appCtx);
                    }
                }, new Handler(Looper.getMainLooper()));
                deviceWatcherRegistered = true;
            } catch (Throwable e) {
                SpotifyLogger.warn("AudioDeviceCallback registration skipped", e);
            }
        }
    }

    private static void onAudioRouteChanged(Context context) {
        String nextSlot = detectActiveOutputSlot(context);
        if (!nextSlot.equals(activeDeviceSlot)) {
            activeDeviceSlot = nextSlot;
            SpotifyLogger.info("Audio route switched -> " + nextSlot);
        }
        refresh();
    }

    public static void saveCurrentToActiveDevice(int preset, int bass, int loudMb) {
        SpotifySettings.saveDeviceAudioProfile(activeDeviceSlot, preset, bass, loudMb);
    }

    /** Hooked when Spotify constructs an AudioTrack or binds an audioSessionId. */
    public static void onAudioSessionId(int sessionId) {
        if (sessionId <= 0) return;
        synchronized (LOCK) {
            if (sessionId == currentSessionId && equalizer != null) {
                applyCurrentSettingsLocked();
                return;
            }
            releaseLocked();
            currentSessionId = sessionId;
            try {
                equalizer = new Equalizer(0, sessionId);
            } catch (Throwable e) {
                SpotifyLogger.warn("Equalizer init failed for session " + sessionId, e);
            }
            try {
                bassBoost = new BassBoost(0, sessionId);
            } catch (Throwable e) {
                SpotifyLogger.warn("BassBoost init failed for session " + sessionId, e);
            }
            try {
                loudnessEnhancer = new LoudnessEnhancer(sessionId);
            } catch (Throwable e) {
                SpotifyLogger.warn("LoudnessEnhancer init failed for session " + sessionId, e);
            }
            applyCurrentSettingsLocked();
            SpotifyLogger.info("AudioStudio DSP bound to audioSessionId=" + sessionId);
        }
    }

    public static void refresh() {
        synchronized (LOCK) {
            applyCurrentSettingsLocked();
        }
        enforceSafeVolumeCeiling(SpotifySettings.getAppContext());
    }

    public static void release() {
        synchronized (LOCK) {
            releaseLocked();
            currentSessionId = -1;
        }
    }

    public static int getCurrentSessionId() {
        return currentSessionId;
    }

    /** Interpolates the 5-band reference curve cleanly to any hardware EQ band count. */
    public static short computeBandGainMb(int presetIndex, int bandIndex, int totalBands, short minMb, short maxMb) {
        int safePreset = Math.max(0, Math.min(PRESET_CURVES_MB.length - 1, presetIndex));
        short[] curve = PRESET_CURVES_MB[safePreset];
        if (totalBands <= 1) return clampShort(curve[0], minMb, maxMb);
        float pos = (bandIndex / (float) (totalBands - 1)) * (curve.length - 1);
        int lo = (int) Math.floor(pos);
        int hi = Math.min(curve.length - 1, lo + 1);
        float frac = pos - lo;
        int interpolated = Math.round(curve[lo] + (curve[hi] - curve[lo]) * frac);
        return clampShort(interpolated, minMb, maxMb);
    }

    public static void enforceSafeVolumeCeiling(Context context) {
        if (context == null || !SpotifySettings.isActive("audio_studio_dsp")) return;
        int pct = SpotifySettings.getSafeCeilingPct();
        if (pct >= 100) return;
        try {
            Context appCtx = context.getApplicationContext();
            if (appCtx == null) appCtx = context;
            AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cap = Math.max(1, Math.round(maxVol * (pct / 100f)));
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (cur > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyCurrentSettingsLocked() {
        boolean active = SpotifySettings.isActive("audio_studio_dsp");
        boolean perDevice = SpotifySettings.isActive("per_device_eq_profiles");
        String slot = activeDeviceSlot;
        int preset = perDevice ? SpotifySettings.getDeviceEqPreset(slot) : SpotifySettings.getEqPreset();
        int bass = perDevice ? SpotifySettings.getDeviceBassStrength(slot) : SpotifySettings.getBassStrength();
        int loudMb = perDevice ? SpotifySettings.getDeviceLoudnessMb(slot) : SpotifySettings.getLoudnessMb();

        if (equalizer != null) {
            try {
                boolean eqOn = active && preset > 0;
                equalizer.setEnabled(eqOn);
                if (eqOn) {
                    short bands = equalizer.getNumberOfBands();
                    short[] range = equalizer.getBandLevelRange();
                    short minMb = range != null && range.length >= 2 ? range[0] : -1200;
                    short maxMb = range != null && range.length >= 2 ? range[1] : 1200;
                    for (short b = 0; b < bands; b++) {
                        equalizer.setBandLevel(b, computeBandGainMb(preset, b, bands, minMb, maxMb));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        if (bassBoost != null) {
            try {
                boolean bassOn = active && bass > 0;
                bassBoost.setEnabled(bassOn);
                if (bassOn) {
                    bassBoost.setStrength((short) Math.max(0, Math.min(1000, bass)));
                }
            } catch (Throwable ignored) {
            }
        }

        if (loudnessEnhancer != null) {
            try {
                boolean loudOn = active && loudMb > 0;
                loudnessEnhancer.setEnabled(loudOn);
                if (loudOn) {
                    loudnessEnhancer.setTargetGain(Math.max(0, Math.min(1500, loudMb)));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseLocked() {
        try { if (equalizer != null) equalizer.release(); } catch (Throwable ignored) {}
        try { if (bassBoost != null) bassBoost.release(); } catch (Throwable ignored) {}
        try { if (loudnessEnhancer != null) loudnessEnhancer.release(); } catch (Throwable ignored) {}
        equalizer = null;
        bassBoost = null;
        loudnessEnhancer = null;
    }

    private static short clampShort(int value, short min, short max) {
        return (short) Math.max(min, Math.min(max, value));
    }
}
