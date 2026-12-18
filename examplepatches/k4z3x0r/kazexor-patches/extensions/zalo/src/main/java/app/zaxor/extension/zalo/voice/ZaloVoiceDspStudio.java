/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.voice;

import android.content.Context;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Pure-Java 16-bit PCM voice-note DSP processor: adjustable mic gain (1.0x–3.0x) with soft-knee
 * limiter and configurable noise-gate threshold in dBFS to suppress background room hiss.
 */
public final class ZaloVoiceDspStudio {
    public static final float MIN_GAIN = 1.0f;
    public static final float MAX_GAIN = 3.0f;
    public static final float MIN_GATE_DBFS = -60.0f;
    public static final float MAX_GATE_DBFS = -20.0f;

    private ZaloVoiceDspStudio() { }

    public static float clampGain(float gain) {
        if (Float.isNaN(gain) || Float.isInfinite(gain)) return MIN_GAIN;
        return Math.max(MIN_GAIN, Math.min(MAX_GAIN, gain));
    }

    public static float clampGateDbfs(float dbfs) {
        if (Float.isNaN(dbfs) || Float.isInfinite(dbfs)) return -45.0f;
        return Math.max(MIN_GATE_DBFS, Math.min(MAX_GATE_DBFS, dbfs));
    }

    /**
     * Applies noise gate + linear gain + soft-knee limiter in-place on 16-bit signed PCM samples.
     * Samples below {@code gateDbfs} are attenuated to zero; loud peaks are soft-limited inside [-32767, 32767].
     */
    public static void processPcm16(short[] samples, float gainMultiplier, float gateDbfs) {
        if (samples == null || samples.length == 0) return;
        float gain = clampGain(gainMultiplier);
        float gate = clampGateDbfs(gateDbfs);
        double gateAmplitude = 32767.0 * Math.pow(10.0, gate / 20.0);

        for (int i = 0; i < samples.length; i++) {
            double s = samples[i];
            if (Math.abs(s) < gateAmplitude) {
                samples[i] = 0;
                continue;
            }
            double boosted = s * gain;
            // Soft-knee limiter above 90% full scale to prevent harsh digital clipping
            double norm = boosted / 32767.0;
            if (Math.abs(norm) > 0.9) {
                double sign = norm < 0 ? -1.0 : 1.0;
                double excess = Math.abs(norm) - 0.9;
                double compressed = 0.9 + 0.1 * (excess / (1.0 + excess * 4.0));
                norm = sign * Math.min(0.999, compressed);
            }
            samples[i] = (short) Math.round(norm * 32767.0);
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null
            && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.VOICE_DSP_ENABLED, false);
    }

    public static float getMicGain(Context context) {
        if (context == null) return MIN_GAIN;
        int pct = ZaxorPrefs.of(context).getInt(ZaxorPrefs.VOICE_DSP_GAIN_PCT, 140);
        return clampGain(pct / 100.0f);
    }

    public static float getNoiseGateDbfs(Context context) {
        if (context == null) return -45.0f;
        int db = ZaxorPrefs.of(context).getInt(ZaxorPrefs.VOICE_DSP_GATE_DBFS, -45);
        return clampGateDbfs((float) db);
    }
}
