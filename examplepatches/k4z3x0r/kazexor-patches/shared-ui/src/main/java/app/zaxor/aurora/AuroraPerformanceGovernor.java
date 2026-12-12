/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;
import android.os.Build;
import android.os.PowerManager;

import java.lang.reflect.Method;

/**
 * Adaptive non-destructive Thermal, Battery-Saver, and Frame-Jank Visual Budget Governor
 * shared across all 15 patched applications in the Aurora X0R v3.5+ design system.
 *
 * <p>Automatically steps down expensive GPU effects (AGSL shaders, RenderEffect blur, ambient
 * glow) while the device is thermally constrained, in Battery Saver mode, or experiencing
 * sustained frame jank, without ever mutating or overwriting the user's persisted preferences.
 *
 * <p>100% non-root, API 24–38 compatible (uses reflection for API 29+ thermal status).
 */
public final class AuroraPerformanceGovernor {
    private AuroraPerformanceGovernor() { }

    /** No throttling active; user's configured visual profile applies at full fidelity. */
    public static final int TIER_NONE = 0;
    /** Battery Saver, moderate thermal pressure, or moderate frame jank: disables AGSL, halves blur/glow. */
    public static final int TIER_CONSERVE = 1;
    /** Severe/critical thermal status or sustained heavy jank: disables blur/ambient/AGSL for 60-120fps stability. */
    public static final int TIER_THERMAL_GUARD = 2;

    /** Standard Android PowerManager thermal status constants (API 29+). */
    public static final int THERMAL_NONE = 0;
    public static final int THERMAL_LIGHT = 1;
    public static final int THERMAL_MODERATE = 2;
    public static final int THERMAL_SEVERE = 3;
    public static final int THERMAL_CRITICAL = 4;

    private static volatile int lastResolvedTier = TIER_NONE;
    private static volatile int lastThermalStatus = THERMAL_NONE;
    private static volatile boolean lastPowerSaveMode = false;
    private static volatile boolean thermalMethodResolved = false;
    private static volatile Method cachedThermalStatusMethod = null;

    /** Immutable governance decision returned by {@link #evaluate}. */
    public static final class Decision {
        public final int tier;
        public final int thermalStatus;
        public final boolean powerSaveMode;
        public final float jankRatio;
        public final AuroraConfig effectiveConfig;

        public Decision(int tier, int thermalStatus, boolean powerSaveMode, float jankRatio,
                AuroraConfig effectiveConfig) {
            this.tier = tier;
            this.thermalStatus = thermalStatus;
            this.powerSaveMode = powerSaveMode;
            this.jankRatio = jankRatio;
            this.effectiveConfig = effectiveConfig;
        }
    }

    /** Adapts a copy of {@code cfg} for live thermal/power/jank telemetry without mutating {@code cfg}. */
    public static AuroraConfig adapt(Context context, AuroraConfig cfg) {
        AuroraConfig base = cfg != null ? cfg : new AuroraConfig();
        if (context == null) {
            return base;
        }
        boolean powerSave = queryPowerSaveMode(context);
        int thermal = queryThermalStatus(context);
        float targetHz = AuroraMotion.detectRefreshRate(context);
        AuroraMotion.FrameTimingSample sample = AuroraMotion.getLastFrameTimingSample();
        Decision decision = evaluate(base, powerSave, thermal, sample, targetHz);
        lastResolvedTier = decision.tier;
        lastThermalStatus = decision.thermalStatus;
        lastPowerSaveMode = decision.powerSaveMode;
        return decision.effectiveConfig;
    }

    /** Pure-JVM deterministic evaluator (100% unit-testable across all thermal/power/jank states). */
    public static Decision evaluate(AuroraConfig cfg, boolean powerSaveMode, int thermalStatus,
            AuroraMotion.FrameTimingSample recentSample, float targetHz) {
        AuroraConfig base = cfg != null ? cfg : new AuroraConfig();
        int safeThermal = Math.max(THERMAL_NONE, thermalStatus);
        float hz = targetHz > 1f ? targetHz : 60f;
        float budgetMs = 1000f / hz;

        float jankRatio = 0f;
        boolean severeJank = false;
        boolean moderateJank = false;
        if (recentSample != null && recentSample.sampleCount >= 6) {
            jankRatio = (float) recentSample.jankFrames / (float) recentSample.sampleCount;
            if (jankRatio >= 0.35f || recentSample.p95FrameMs > budgetMs * 2.5f) {
                severeJank = true;
            } else if (jankRatio >= 0.20f || recentSample.p95FrameMs > budgetMs * 1.9f) {
                moderateJank = true;
            }
        }

        int tier = TIER_NONE;
        if (safeThermal >= THERMAL_SEVERE || severeJank) {
            tier = TIER_THERMAL_GUARD;
        } else if (powerSaveMode || safeThermal >= THERMAL_MODERATE || moderateJank) {
            tier = TIER_CONSERVE;
        }

        if (tier == TIER_NONE || base.perfMode == AuroraConfig.PERF_MINIMAL) {
            return new Decision(tier, safeThermal, powerSaveMode, jankRatio, base);
        }

        AuroraConfig adapted = base.copy();
        if (tier == TIER_THERMAL_GUARD) {
            adapted.perfMode = AuroraConfig.PERF_PERFORMANCE;
            adapted.blurDp = 0;
            adapted.glowPct = Math.min(adapted.effectiveGlowPct(), 15);
            adapted.shadowPct = Math.min(adapted.effectiveShadowPct(), 15);
            adapted.glassPct = Math.min(adapted.effectiveGlassPct(), 24);
            adapted.ambientEffects = false;
            adapted.motionIntensity = Math.min(adapted.effectiveMotionIntensity(), AuroraConfig.MOTION_SUBTLE);
            adapted.motionSpeedPct = 150;
        } else {
            // TIER_CONSERVE: keep tasteful glass look while dropping heavy AGSL shaders & halving blur/glow.
            adapted.snapshotEffectiveToCustom();
            adapted.ambientEffects = false;
            adapted.blurDp = Math.min(8, adapted.blurDp / 2);
            adapted.glowPct = Math.min(40, adapted.glowPct / 2);
            adapted.shadowPct = Math.min(30, (adapted.shadowPct * 2) / 3);
            adapted.glassPct = Math.min(48, adapted.glassPct);
        }
        return new Decision(tier, safeThermal, powerSaveMode, jankRatio, adapted);
    }

    public static int getLastResolvedTier() {
        return lastResolvedTier;
    }

    public static int getLastThermalStatus() {
        return lastThermalStatus;
    }

    public static boolean isLastPowerSaveMode() {
        return lastPowerSaveMode;
    }

    public static String tierLabel(int tier) {
        switch (tier) {
            case TIER_CONSERVE: return "CONSERVE";
            case TIER_THERMAL_GUARD: return "THERMAL_GUARD";
            default: return "NORMAL";
        }
    }

    public static String thermalLabel(int thermalStatus) {
        switch (thermalStatus) {
            case THERMAL_LIGHT: return "LIGHT";
            case THERMAL_MODERATE: return "MODERATE";
            case THERMAL_SEVERE: return "SEVERE";
            case THERMAL_CRITICAL: return "CRITICAL";
            default: return thermalStatus > THERMAL_CRITICAL ? "EMERGENCY" : "NONE";
        }
    }

    public static void clearForTests() {
        lastResolvedTier = TIER_NONE;
        lastThermalStatus = THERMAL_NONE;
        lastPowerSaveMode = false;
    }

    private static boolean queryPowerSaveMode(Context context) {
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isPowerSaveMode();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int queryThermalStatus(Context context) {
        if (Build.VERSION.SDK_INT < 29) return THERMAL_NONE;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (pm == null) return THERMAL_NONE;
            Method m = cachedThermalStatusMethod;
            if (m == null && !thermalMethodResolved) {
                thermalMethodResolved = true;
                try {
                    m = PowerManager.class.getMethod("getCurrentThermalStatus");
                    cachedThermalStatusMethod = m;
                } catch (Throwable ignored) {
                    return THERMAL_NONE;
                }
            }
            if (m == null) return THERMAL_NONE;
            Object v = m.invoke(pm);
            return v instanceof Number ? ((Number) v).intValue() : THERMAL_NONE;
        } catch (Throwable ignored) {
            return THERMAL_NONE;
        }
    }
}
