/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAudioDsp.java
package app.zaxor.extension.netflix;

import android.annotation.TargetApi;
import android.media.AudioTrack;
import android.media.audiofx.DynamicsProcessing;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Build;

import java.lang.ref.WeakReference;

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
    public static final String PRESET_CUSTOM = "custom";

    private static final Object LOCK = new Object();
    private static volatile int lastAudioSessionId;
    private static volatile WeakReference<AudioTrack> lastAudioTrackRef;
    private static volatile float lastTrackVolume = 1.0f;
    private static volatile LoudnessEnhancer activeEnhancer;
    private static volatile int activeEnhancerSessionId;
    private static volatile Object activeDynamics;
    private static volatile int activeDynamicsSessionId;
    private static volatile String activeDynamicsPreset = "";
    private static volatile String activeCustomEqSig = "";

    private NetflixAudioDsp() {
    }

    public static int getBoostGainMb() {
        if (NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            String route = NetflixDeviceAudioProfile.getActiveRoute();
            return NetflixSettings.getDeviceProfileBoostDb(route) * 100;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            return 0;
        }
        return NetflixSettings.getAudioBoostDb() * 100;
    }

    public static String getEffectiveDspPreset() {
        String p;
        if (NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            p = NetflixSettings.getDeviceProfileDspPreset(NetflixDeviceAudioProfile.getActiveRoute());
        } else if (NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            p = NetflixSettings.getAudioDspPreset();
        } else {
            p = PRESET_OFF;
        }
        p = NetflixWaveVController.resolveNightDialoguePreset(p);
        if (PRESET_NIGHT_DRC.equals(p)
                || PRESET_DIALOGUE.equals(p)
                || PRESET_CINEMA_BASS.equals(p)
                || PRESET_CUSTOM.equals(p)) {
            return p;
        }
        return PRESET_OFF;
    }

    /**
     * Computes stereo [leftGain, rightGain] in [0.0f..1.0f] for a balance percent in [-100..+100].
     * -100 = full Left [1.0, 0.0], 0 = Center [1.0, 1.0], +100 = full Right [0.0, 1.0].
     */
    public static float[] computeStereoChannelGains(int balancePct) {
        int clamped = Math.max(-100, Math.min(100, balancePct));
        float left = clamped > 0 ? (100 - clamped) / 100.0f : 1.0f;
        float right = clamped < 0 ? (100 + clamped) / 100.0f : 1.0f;
        return new float[]{left, right};
    }

    public static int getEffectiveBalancePct() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE)) {
            return 0;
        }
        return NetflixSettings.getAudioBalancePct();
    }

    public static String formatBalanceLabel(int balancePct) {
        int c = Math.max(-100, Math.min(100, balancePct));
        if (c == 0) return NetflixI18n.t("Giữa (0%)", "Center (0%)");
        if (c < 0) return NetflixI18n.t("Trái ", "Left ") + (-c) + "%";
        return NetflixI18n.t("Phải ", "Right ") + c + "%";
    }

    public static AudioTrack onAudioTrackBuilt(AudioTrack track) {
        if (track == null) {
            return null;
        }
        try {
            lastAudioTrackRef = new WeakReference<>(track);
            applyStereoBalance(track);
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

    @SuppressWarnings("deprecation")
    public static int setAudioTrackVolume(AudioTrack track, float volume) {
        if (track == null) return AudioTrack.ERROR_BAD_VALUE;
        float clampedVol = Float.isNaN(volume) ? 1.0f : Math.max(0.0f, Math.min(1.0f, volume));
        lastTrackVolume = clampedVol;
        lastAudioTrackRef = new WeakReference<>(track);
        int pct = getEffectiveBalancePct();
        if (pct == 0) {
            return track.setVolume(clampedVol);
        }
        float[] gains = computeStereoChannelGains(pct);
        return track.setStereoVolume(gains[0] * clampedVol, gains[1] * clampedVol);
    }

    @SuppressWarnings("deprecation")
    private static void applyStereoBalance(AudioTrack track) {
        if (track == null) return;
        int pct = getEffectiveBalancePct();
        if (pct == 0 && !NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE)) {
            return;
        }
        float vol = lastTrackVolume;
        float[] gains = computeStereoChannelGains(pct);
        try {
            int rc = pct == 0
                    ? track.setVolume(vol)
                    : track.setStereoVolume(gains[0] * vol, gains[1] * vol);
            if (rc == AudioTrack.SUCCESS) {
                NetflixLogger.info("Applied stereo channel balance: " + pct + "% (L=" + (gains[0] * vol) + ", R=" + (gains[1] * vol) + ")");
            } else {
                NetflixLogger.warn("AudioTrack stereo balance returned rc=" + rc);
            }
        } catch (Throwable t) {
            NetflixLogger.warn("AudioTrack stereo balance skipped: " + t.getMessage());
        }
    }

    public static void refresh() {
        WeakReference<AudioTrack> ref = lastAudioTrackRef;
        AudioTrack track = ref != null ? ref.get() : null;
        if (track != null) {
            applyStereoBalance(track);
        }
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
        String eqSig = PRESET_CUSTOM.equals(preset) ? NetflixSettings.getCustomEqBands() : "";
        if (activeDynamics != null && activeDynamicsSessionId == sessionId
                && preset.equals(activeDynamicsPreset)
                && eqSig.equals(activeCustomEqSig)) {
            return;
        }
        releaseDynamicsLocked();
        try {
            activeDynamics = createDynamicsApi28(sessionId, preset);
            activeDynamicsSessionId = sessionId;
            activeDynamicsPreset = preset;
            activeCustomEqSig = eqSig;
            NetflixLogger.info("Applied Cinema Audio DSP preset: " + preset
                    + (eqSig.isEmpty() ? "" : " [" + eqSig + "]") + " (session=" + sessionId + ")");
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
        } else if (PRESET_CUSTOM.equals(preset)) {
            // User-configured 5-band parametric EQ (-12..+12 dB)
            eqGains = NetflixAudioEqStudio.toFloatGains(NetflixSettings.getCustomEqBands());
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
        activeCustomEqSig = "";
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
        lastAudioTrackRef = null;
        lastTrackVolume = 1.0f;
        releaseAll();
    }
}
