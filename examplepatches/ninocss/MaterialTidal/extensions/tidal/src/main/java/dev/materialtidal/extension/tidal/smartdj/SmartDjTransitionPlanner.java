package dev.materialtidal.extension.tidal.smartdj;

import java.util.Locale;

/**
 * Pure-Java transition planner that chooses the optimal DJ blend preset, duration,
 * incoming cue point, bass-swap crossover, filter/echo parameters, vocal ducking depth,
 * and optional pitch-preserving tempo-sync ratio for each outgoing → incoming pair.
 */
@SuppressWarnings("unused")
public final class SmartDjTransitionPlanner {

    public static final class TransitionPlan {
        public final int resolvedStyle;
        public final long effectiveDurationMs;
        public final long incomingIntroCueMs;
        public final float bassCrossoverHz;
        public final float bassSwapCenter;
        public final float filterSweepDepth;
        public final float echoSendAmount;
        public final float echoDelayMs;
        public final float vocalDuckDepth;
        public final float initialIncomingSpeed;
        public final String debugSummary;

        public TransitionPlan(
                int resolvedStyle,
                long effectiveDurationMs,
                long incomingIntroCueMs,
                float bassCrossoverHz,
                float bassSwapCenter,
                float filterSweepDepth,
                float echoSendAmount,
                float echoDelayMs,
                float vocalDuckDepth,
                float initialIncomingSpeed,
                String debugSummary
        ) {
            this.resolvedStyle = resolvedStyle;
            this.effectiveDurationMs = effectiveDurationMs;
            this.incomingIntroCueMs = Math.max(0L, incomingIntroCueMs);
            this.bassCrossoverHz = bassCrossoverHz;
            this.bassSwapCenter = bassSwapCenter;
            this.filterSweepDepth = filterSweepDepth;
            this.echoSendAmount = echoSendAmount;
            this.echoDelayMs = echoDelayMs;
            this.vocalDuckDepth = vocalDuckDepth;
            this.initialIncomingSpeed = initialIncomingSpeed;
            this.debugSummary = debugSummary != null ? debugSummary : "";
        }
    }

    private SmartDjTransitionPlanner() {
    }

    public static TransitionPlan buildPlan(
            SmartDjTrackProfile outProfile,
            SmartDjTrackProfile inProfile,
            float liveOutBass,
            float liveOutRms,
            int configuredStyle,
            int baseDurationSec,
            boolean bassSwapEnabled,
            boolean silenceTrimEnabled,
            boolean beatKeyEnabled,
            boolean tempoSyncEnabled,
            int stemMode
    ) {
        int clampedBaseSec = SmartDjConfig.clampDurationSeconds(baseDurationSec);
        long baseMs = clampedBaseSec * 1000L;

        float outBass = outProfile != null && outProfile.outroBassEnergy > 0.01f
                ? outProfile.outroBassEnergy
                : clamp01(liveOutBass);
        float inBass = inProfile != null && inProfile.introBassEnergy > 0.01f
                ? inProfile.introBassEnergy
                : outBass;
        float avgBass = 0.5f * (outBass + inBass);

        boolean haveConfidentBpms = beatKeyEnabled
                && outProfile != null && inProfile != null
                && outProfile.bpm >= 60f && inProfile.bpm >= 60f
                && outProfile.bpmConfidence >= 0.35f && inProfile.bpmConfidence >= 0.35f;

        float tempoRatio = 1.0f;
        float bpmDiff = 0f;
        if (haveConfidentBpms) {
            tempoRatio = computeBestTempoRatio(outProfile.bpm, inProfile.bpm);
            bpmDiff = Math.abs(tempoRatio - 1.0f);
        }

        float harmonicCompat = beatKeyEnabled
                ? SmartDjTrackProfile.computeHarmonicCompatibility(outProfile, inProfile)
                : 0.5f;

        // 1. Resolve mix style (Auto vs explicit)
        int resolvedStyle = SmartDjConfig.clampStyle(configuredStyle);
        if (resolvedStyle == SmartDjConfig.STYLE_AUTO) {
            boolean bpmClash = haveConfidentBpms && bpmDiff > 0.14f;
            boolean keyClash = beatKeyEnabled
                    && outProfile != null && inProfile != null
                    && outProfile.keyConfidence >= 0.30f && inProfile.keyConfidence >= 0.30f
                    && harmonicCompat < 0.35f;

            if (bpmClash || keyClash) {
                resolvedStyle = SmartDjConfig.STYLE_ECHO_OUT;
            } else if (bassSwapEnabled && avgBass > 0.35f) {
                resolvedStyle = SmartDjConfig.STYLE_BASS_SWAP;
            } else if (liveOutRms > 0.18f && bassSwapEnabled && avgBass > 0.25f) {
                resolvedStyle = SmartDjConfig.STYLE_BASS_SWAP;
            } else {
                resolvedStyle = SmartDjConfig.STYLE_FILTER_SWEEP;
            }
        }

        // 2. Dynamic duration
        long effectiveMs;
        if (resolvedStyle == SmartDjConfig.STYLE_ECHO_OUT) {
            effectiveMs = clampLong(Math.round(baseMs * 0.55), 2800L, 5500L);
        } else if (resolvedStyle == SmartDjConfig.STYLE_BASS_SWAP && harmonicCompat >= 0.80f) {
            effectiveMs = clampLong(Math.round(baseMs * 1.20), 4000L, 12000L);
        } else {
            effectiveMs = clampLong(baseMs, 3000L, 12000L);
        }

        if (silenceTrimEnabled && outProfile != null && outProfile.outroTrimMs > 0L) {
            long addTrim = Math.min(outProfile.outroTrimMs, 4500L);
            effectiveMs += addTrim;
        }
        effectiveMs = clampLong(effectiveMs, 2500L, 12000L);
        if (outProfile != null && outProfile.durationMs > 8000L) {
            long maxAllowed = (long) (outProfile.durationMs * 0.45);
            if (effectiveMs > maxAllowed) {
                effectiveMs = Math.max(2500L, maxAllowed);
            }
        }

        // 3. Incoming cue point (silence trim + optional downbeat snap)
        long cueMs = 0L;
        if (silenceTrimEnabled && inProfile != null) {
            cueMs = Math.min(inProfile.introCueMs, 8000L);
            if (beatKeyEnabled && inProfile.bpmConfidence >= 0.45f && inProfile.firstDownbeatMs > 0L) {
                long snapDist = Math.abs(inProfile.firstDownbeatMs - cueMs);
                if (snapDist <= 120L) {
                    cueMs = inProfile.firstDownbeatMs;
                }
            }
        }

        // 4. Optional Stage 2 tempo-sync (±6%)
        float initialSpeed = 1.0f;
        if (haveConfidentBpms && tempoSyncEnabled && bpmDiff <= 0.065f) {
            initialSpeed = clampFloat(tempoRatio, 0.94f, 1.06f);
        }

        // 5. DSP parameters per style
        float bassCrossoverHz = 185f;
        float bassSwapCenter = 0.50f;
        float filterSweepDepth = (resolvedStyle == SmartDjConfig.STYLE_FILTER_SWEEP) ? 1.0f
                : (resolvedStyle == SmartDjConfig.STYLE_ECHO_OUT ? 0.80f : 0.35f);
        float echoSend = (resolvedStyle == SmartDjConfig.STYLE_ECHO_OUT) ? 0.58f : 0f;
        float echoDelayMs = 375f;
        if (outProfile != null && outProfile.bpm >= 60f) {
            // Dotted 8th / half-beat echo feel clamped to [220..560 ms]
            echoDelayMs = clampFloat((float) (45000.0 / outProfile.bpm), 220f, 560f);
        }

        // 6. Optional Stage 3 vocal ducking
        float vocalDuck = 0f;
        if (stemMode != SmartDjConfig.STEM_MODE_OFF) {
            boolean bothVocal = outProfile != null && inProfile != null
                    && outProfile.outroVocalPresence > 0.40f
                    && inProfile.introVocalPresence > 0.40f;
            vocalDuck = bothVocal ? 0.85f : 0.60f;
        }

        // 7. Human-readable summary for Settings UI
        String styleName = SmartDjConfig.getStyleLabel(resolvedStyle, false);
        StringBuilder summary = new StringBuilder();
        summary.append(styleName)
                .append(" · ")
                .append(String.format(Locale.US, "%.1f s", effectiveMs / 1000.0));
        if (haveConfidentBpms) {
            summary.append(String.format(Locale.US, " · %.0f→%.0f BPM", outProfile.bpm, inProfile.bpm));
        }
        if (Math.abs(initialSpeed - 1.0f) >= 0.005f) {
            summary.append(String.format(Locale.US, " (sync %.2fx)", initialSpeed));
        }
        if (beatKeyEnabled && outProfile != null && inProfile != null
                && outProfile.camelotNumber >= 1 && inProfile.camelotNumber >= 1
                && outProfile.keyConfidence >= 0.25f && inProfile.keyConfidence >= 0.25f) {
            summary.append(" · ")
                    .append(outProfile.getCamelotLabel())
                    .append("→")
                    .append(inProfile.getCamelotLabel());
        }
        if (stemMode == SmartDjConfig.STEM_MODE_DSP_VOCAL) {
            summary.append(" · Vocal DSP");
        } else if (stemMode == SmartDjConfig.STEM_MODE_LOCAL_AI) {
            boolean aiActive = (outProfile != null && outProfile.hasAiStems)
                    || (inProfile != null && inProfile.hasAiStems);
            summary.append(aiActive ? " · AI Stems" : " · Vocal DSP");
        }

        return new TransitionPlan(
                resolvedStyle,
                effectiveMs,
                cueMs,
                bassCrossoverHz,
                bassSwapCenter,
                filterSweepDepth,
                echoSend,
                echoDelayMs,
                vocalDuck,
                initialSpeed,
                summary.toString()
        );
    }

    /**
     * Picks the closest BPM ratio among {1x, 0.5x, 2x} to handle half/double-time genres.
     */
    public static float computeBestTempoRatio(float outBpm, float inBpm) {
        if (outBpm <= 0f || inBpm <= 0f) {
            return 1.0f;
        }
        float r1 = outBpm / inBpm;
        float rHalf = (outBpm * 0.5f) / inBpm;
        float rDouble = (outBpm * 2.0f) / inBpm;

        float best = r1;
        float bestDist = Math.abs(r1 - 1.0f);
        if (Math.abs(rHalf - 1.0f) < bestDist) {
            best = rHalf;
            bestDist = Math.abs(rHalf - 1.0f);
        }
        if (Math.abs(rDouble - 1.0f) < bestDist) {
            best = rDouble;
        }
        return best;
    }

    public static float computeOutGain(TransitionPlan plan, float progress, float targetVolume) {
        float t = clamp01(progress);
        float target = clamp01(targetVolume);
        if (t <= 0f) return target;
        if (t >= 1f) return 0f;

        int style = plan != null ? plan.resolvedStyle : SmartDjConfig.STYLE_BASS_SWAP;
        double base;
        switch (style) {
            case SmartDjConfig.STYLE_BASS_SWAP:
                // Hold outgoing energy slightly past start because EQ cleanly swaps basses
                base = 1.0 - smoothstep(0.42, 1.0, t);
                break;
            case SmartDjConfig.STYLE_ECHO_OUT:
                // Clean dry cut so the stereo feedback echo tail carries over the incoming beat
                base = 1.0 - smoothstep(0.10, 0.58, t);
                break;
            case SmartDjConfig.STYLE_FILTER_SWEEP:
            default:
                base = Math.cos(t * (Math.PI * 0.5));
                break;
        }
        return clamp01((float) (base * target));
    }

    public static float computeInGain(TransitionPlan plan, float progress, float targetVolume) {
        float t = clamp01(progress);
        float target = clamp01(targetVolume);
        if (t <= 0f) return 0f;
        if (t >= 1f) return target;

        int style = plan != null ? plan.resolvedStyle : SmartDjConfig.STYLE_BASS_SWAP;
        double base;
        switch (style) {
            case SmartDjConfig.STYLE_BASS_SWAP:
                base = smoothstep(0.0, 0.50, t);
                break;
            case SmartDjConfig.STYLE_ECHO_OUT:
                base = smoothstep(0.0, 0.42, t);
                break;
            case SmartDjConfig.STYLE_FILTER_SWEEP:
            default:
                base = Math.sin(t * (Math.PI * 0.5));
                break;
        }
        return clamp01((float) (base * target));
    }

    /**
     * Smoothly holds {@code plan.initialIncomingSpeed} through the blend midpoint,
     * then glides back to {@code 1.0f} by {@code t = 0.95}.
     */
    public static float computeIncomingSpeedAt(TransitionPlan plan, float progress) {
        if (plan == null) {
            return 1.0f;
        }
        float init = plan.initialIncomingSpeed;
        if (Float.isNaN(init) || Math.abs(init - 1.0f) < 0.002f) {
            return 1.0f;
        }
        float t = clamp01(progress);
        if (t <= 0.45f) {
            return init;
        }
        if (t >= 0.95f) {
            return 1.0f;
        }
        double u = smoothstep(0.45, 0.95, t);
        return (float) (init + (1.0 - init) * u);
    }

    public static double smoothstep(double edge0, double edge1, double x) {
        if (edge1 <= edge0) {
            return x >= edge1 ? 1.0 : 0.0;
        }
        double u = (x - edge0) / (edge1 - edge0);
        if (u <= 0.0) return 0.0;
        if (u >= 1.0) return 1.0;
        return u * u * (3.0 - 2.0 * u);
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v) || v <= 0f) return 0f;
        if (v >= 1f) return 1f;
        return v;
    }

    private static float clampFloat(float v, float min, float max) {
        if (Float.isNaN(v)) return min;
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    private static long clampLong(long v, long min, long max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }
}
