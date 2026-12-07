// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAudioDsp.java
package app.zaxor.extension.netflix;

import android.annotation.TargetApi;
import android.media.AudioTrack;
import android.media.audiofx.DynamicsProcessing;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Build;

/**
 * Manages ExoPlayer AudioTrack DSP effects:
 * - {@link LoudnessEnhancer} (+3 dB to +15 dB volume boost, API 26+)
 * - {@link DynamicsProcessing} multi-band compressor / EQ presets (Night Mode DRC,
 *   Dialogue Clarity, Cinema Bass, API 28+).
 */
@SuppressWarnings("unused")
public final class NetflixAudioDsp {

    public static final String PRESET_OFF = "off";
    public static final String PRESET_NIGHT_DRC = "night";
    public static final String PRESET_DIALOGUE = "dialogue";
    public static final String PRESET_CINEMA_BASS = "bass";

    private static final Object LOCK = new Object();
    private static volatile int lastAudioSessionId;
    private static volatile LoudnessEnhancer activeEnhancer;
    private static volatile int activeEnhancerSessionId;
    private static volatile Object activeDynamics;
    private static volatile int activeDynamicsSessionId;
    private static volatile String activeDynamicsPreset = "";

    private NetflixAudioDsp() {
    }

    public static int getBoostGainMb() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            return 0;
        }
        return NetflixSettings.getAudioBoostDb() * 100;
    }

    public static String getEffectiveDspPreset() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            return PRESET_OFF;
        }
        String p = NetflixSettings.getAudioDspPreset();
        if (PRESET_NIGHT_DRC.equals(p) || PRESET_DIALOGUE.equals(p) || PRESET_CINEMA_BASS.equals(p)) {
            return p;
        }
        return PRESET_OFF;
    }

    public static AudioTrack onAudioTrackBuilt(AudioTrack track) {
        if (track == null) {
            return null;
        }
        try {
            int sessionId = track.getAudioSessionId();
            if (sessionId > 0) {
                lastAudioSessionId = sessionId;
                applyToSession(sessionId);
            }
        } catch (Throwable t) {
            NetflixLogger.error("NetflixAudioDsp.onAudioTrackBuilt failed", t);
        }
        return track;
    }

    public static void refresh() {
        int sessionId = lastAudioSessionId;
        if (sessionId > 0) {
            applyToSession(sessionId);
        } else if (getBoostGainMb() <= 0 && PRESET_OFF.equals(getEffectiveDspPreset())) {
            releaseAll();
        }
    }

    public static void releaseAll() {
        synchronized (LOCK) {
            releaseEnhancerLocked();
            releaseDynamicsLocked();
        }
    }

    private static void applyToSession(int sessionId) {
        int gainMb = getBoostGainMb();
        String preset = getEffectiveDspPreset();
        synchronized (LOCK) {
            applyEnhancerLocked(sessionId, gainMb);
            applyDynamicsLocked(sessionId, preset);
        }
    }

    private static void applyEnhancerLocked(int sessionId, int gainMb) {
        if (gainMb <= 0 || sessionId <= 0) {
            releaseEnhancerLocked();
            return;
        }
        try {
            if (activeEnhancer != null && activeEnhancerSessionId != sessionId) {
                releaseEnhancerLocked();
            }
            if (activeEnhancer == null) {
                activeEnhancer = new LoudnessEnhancer(sessionId);
                activeEnhancerSessionId = sessionId;
            }
            activeEnhancer.setTargetGain(gainMb);
            activeEnhancer.setEnabled(true);
            NetflixLogger.info("Applied audio volume boost: +" + (gainMb / 100) + " dB (session=" + sessionId + ")");
        } catch (Throwable t) {
            NetflixLogger.warn("LoudnessEnhancer attach skipped: " + t.getMessage());
            releaseEnhancerLocked();
        }
    }

    private static void applyDynamicsLocked(int sessionId, String preset) {
        if (PRESET_OFF.equals(preset) || sessionId <= 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            releaseDynamicsLocked();
            return;
        }
        if (activeDynamics != null && activeDynamicsSessionId == sessionId && preset.equals(activeDynamicsPreset)) {
            return;
        }
        releaseDynamicsLocked();
        try {
            activeDynamics = createDynamicsApi28(sessionId, preset);
            activeDynamicsSessionId = sessionId;
            activeDynamicsPreset = preset;
            NetflixLogger.info("Applied Cinema Audio DSP preset: " + preset + " (session=" + sessionId + ")");
        } catch (Throwable t) {
            NetflixLogger.warn("DynamicsProcessing attach skipped: " + t.getMessage());
            releaseDynamicsLocked();
        }
    }

    @TargetApi(Build.VERSION_CODES.P)
    private static DynamicsProcessing createDynamicsApi28(int sessionId, String preset) {
        DynamicsProcessing.Config.Builder cfgBuilder = new DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true, 5,
                true, 3,
                false, 0,
                true
        );
        DynamicsProcessing dp = new DynamicsProcessing(0, sessionId, cfgBuilder.build());

        // 5-band Pre-EQ frequencies: 80 Hz, 250 Hz, 1000 Hz, 3200 Hz, 10000 Hz
        float[] eqFreqs = {80f, 250f, 1000f, 3200f, 10000f};
        float[] eqGains;
        if (PRESET_NIGHT_DRC.equals(preset)) {
            // Tame sub-bass rumbles, lift speech clarity
            eqGains = new float[]{-4.5f, -1.5f, 2.5f, 3.5f, 0.5f};
        } else if (PRESET_DIALOGUE.equals(preset)) {
            // Vocal presence lift (1 kHz - 4 kHz)
            eqGains = new float[]{-2.0f, -0.5f, 4.0f, 5.0f, 1.5f};
        } else {
            // Cinema Bass preset
            eqGains = new float[]{5.5f, 2.5f, 0.0f, 1.0f, 1.5f};
        }

        DynamicsProcessing.Eq preEq = new DynamicsProcessing.Eq(true, true, eqFreqs.length);
        for (int i = 0; i < eqFreqs.length; i++) {
            preEq.setBand(i, new DynamicsProcessing.EqBand(true, eqFreqs[i], eqGains[i]));
        }
        dp.setPreEqAllChannelsTo(preEq);

        // 3-band MBC (Dynamic Range Compression)
        DynamicsProcessing.Mbc mbc = new DynamicsProcessing.Mbc(true, true, 3);
        float[] mbcFreqs = {200f, 3000f, 16000f};
        if (PRESET_NIGHT_DRC.equals(preset)) {
            // Aggressive night compressor: boost whispers, tame loud explosions
            for (int i = 0; i < 3; i++) {
                float preGain = (i == 1) ? 4.0f : 1.5f;
                float ratio = (i == 0) ? 6.0f : 4.5f;
                mbc.setBand(i, new DynamicsProcessing.MbcBand(
                        true, mbcFreqs[i], 5f, 120f, ratio, -26f, 6f, -75f, 1.0f, preGain, 2.5f
                ));
            }
            dp.setLimiterAllChannelsTo(new DynamicsProcessing.Limiter(true, true, 0, 2f, 60f, 10f, -6f, 0f));
        } else {
            // Gentle protective compression + peak limiter to prevent clipping
            for (int i = 0; i < 3; i++) {
                mbc.setBand(i, new DynamicsProcessing.MbcBand(
                        true, mbcFreqs[i], 8f, 100f, 2.2f, -18f, 4f, -80f, 1.0f, 0.5f, 0.5f
                ));
            }
            dp.setLimiterAllChannelsTo(new DynamicsProcessing.Limiter(true, true, 0, 2f, 50f, 8f, -2f, 0f));
        }
        dp.setMbcAllChannelsTo(mbc);
        dp.setEnabled(true);
        return dp;
    }

    private static void releaseEnhancerLocked() {
        LoudnessEnhancer le = activeEnhancer;
        activeEnhancer = null;
        activeEnhancerSessionId = 0;
        if (le != null) {
            try {
                le.setEnabled(false);
            } catch (Throwable ignored) {
            }
            try {
                le.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseDynamicsLocked() {
        Object dpObj = activeDynamics;
        activeDynamics = null;
        activeDynamicsSessionId = 0;
        activeDynamicsPreset = "";
        if (dpObj != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            releaseDynamicsApi28(dpObj);
        }
    }

    @TargetApi(Build.VERSION_CODES.P)
    private static void releaseDynamicsApi28(Object dpObj) {
        if (dpObj instanceof DynamicsProcessing) {
            DynamicsProcessing dp = (DynamicsProcessing) dpObj;
            try {
                dp.setEnabled(false);
            } catch (Throwable ignored) {
            }
            try {
                dp.release();
            } catch (Throwable ignored) {
            }
        }
    }

    static void resetForTest() {
        lastAudioSessionId = 0;
        releaseAll();
    }
}
