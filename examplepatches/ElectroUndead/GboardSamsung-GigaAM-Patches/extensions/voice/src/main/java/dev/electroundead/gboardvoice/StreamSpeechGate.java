package dev.electroundead.gboardvoice;

/**
 * Adaptive speech-activity gate, silence-safe software mic gain, and visual meter scaler
 * for dictation (GigaAM, TinyASR, and cloud).
 *
 * Sensitivity presets:
 * - "high":   quiet mics / whisper (abs=28, minAdaptive=20, mult=1.8, maxGain=5.0x, minPeak=0.003, targetPeak=0.30)
 * - "auto":   balanced default for Vivo/Redmi/Pixel (abs=48, minAdaptive=38, mult=2.4, maxGain=2.5x, minPeak=0.005, targetPeak=0.20)
 * - "low":    noisy environments (abs=120, minAdaptive=65, mult=2.8, maxGain=1.0x, minPeak=0.010, targetPeak=0.20)
 */
final class StreamSpeechGate {
    static final String SENSITIVITY_HIGH = "high";
    static final String SENSITIVITY_AUTO = "auto";
    static final String SENSITIVITY_LOW = "low";

    private final double absSpeechRms;
    private final double minAdaptiveRms;
    private final double noiseMultiplier;
    private final float maxGain;
    private final float minGainPeak;
    private final float targetPeak;

    private double noiseFloor = -1.0;
    private int observedChunks = 0;
    private boolean speechSeen = false;
    private float sessionPeakAbs = 0f;

    StreamSpeechGate() {
        this(SENSITIVITY_AUTO);
    }

    StreamSpeechGate(String sensitivity) {
        if (SENSITIVITY_HIGH.equals(sensitivity)) {
            this.absSpeechRms = 28.0;
            this.minAdaptiveRms = 20.0;
            this.noiseMultiplier = 1.8;
            this.maxGain = 5.0f;
            this.minGainPeak = 0.003f;
            this.targetPeak = 0.30f;
        } else if (SENSITIVITY_LOW.equals(sensitivity)) {
            this.absSpeechRms = 120.0;
            this.minAdaptiveRms = 65.0;
            this.noiseMultiplier = 2.8;
            this.maxGain = 1.0f;
            this.minGainPeak = 0.010f;
            this.targetPeak = 0.20f;
        } else {
            this.absSpeechRms = 48.0;
            this.minAdaptiveRms = 38.0;
            this.noiseMultiplier = 2.4;
            this.maxGain = 2.5f;
            this.minGainPeak = 0.005f;
            this.targetPeak = 0.20f;
        }
    }

    void reset() {
        noiseFloor = -1.0;
        observedChunks = 0;
        speechSeen = false;
        sessionPeakAbs = 0f;
    }

    boolean onChunkRms(double rms) {
        observedChunks++;
        if (speechSeen) {
            return true;
        }
        if (rms >= absSpeechRms) {
            speechSeen = true;
            return true;
        }
        if (noiseFloor < 0.0) {
            noiseFloor = Math.max(6.0, rms);
        } else {
            noiseFloor = Math.min(noiseFloor, Math.max(6.0, rms));
        }
        if (observedChunks >= 2) {
            double adaptiveThreshold = Math.max(minAdaptiveRms, noiseFloor * noiseMultiplier);
            if (rms >= adaptiveThreshold) {
                speechSeen = true;
            }
        }
        return speechSeen;
    }

    void observePeakAbs(float chunkPeakAbs) {
        if (chunkPeakAbs > sessionPeakAbs) {
            sessionPeakAbs = chunkPeakAbs;
        }
    }

    boolean isSpeechSeen() {
        return speechSeen;
    }

    double getNoiseFloor() {
        return noiseFloor;
    }

    float getMaxGain() {
        return maxGain;
    }

    float getMinGainPeak() {
        return minGainPeak;
    }

    float getTargetPeak() {
        return targetPeak;
    }

    float getSessionPeakAbs() {
        return sessionPeakAbs;
    }

    /**
     * Computes a smooth peak-safe gain factor ONLY when real speech energy is present
     * (peak >= minGainPeak). Pure silence / mic floor hiss stays at 1.0x so offline models
     * never hallucinate words on amplified background hiss.
     */
    static float computeSafeGain(float[] pcm, float sessionPeakAbs, float maxGain, float minGainPeak, float targetPeak) {
        if (pcm == null || pcm.length == 0 || maxGain <= 1.01f) return 1.0f;
        float peak = Math.max(0f, sessionPeakAbs);
        for (float v : pcm) {
            float a = Math.abs(v);
            if (a > peak) peak = a;
        }
        if (peak < minGainPeak) {
            return 1.0f;
        }
        float cap = targetPeak / peak;
        return Math.max(1.0f, Math.min(maxGain, cap));
    }

    static float applyGainInPlace(float[] pcm, float sessionPeakAbs, float maxGain, float minGainPeak, float targetPeak) {
        float gain = computeSafeGain(pcm, sessionPeakAbs, maxGain, minGainPeak, targetPeak);
        if (gain <= 1.01f) return 1.0f;
        for (int i = 0; i < pcm.length; i++) {
            float v = pcm[i] * gain;
            if (v > 0.98f) v = 0.98f;
            else if (v < -0.98f) v = -0.98f;
            pcm[i] = v;
        }
        return gain;
    }

    static int computeVisualLevel(double rms, double peakRms) {
        if (rms <= 0.0) return 0;
        double scale = Math.max(80.0, Math.min(800.0, peakRms * 1.15));
        return (int) Math.max(0L, Math.min(100L, Math.round((rms / scale) * 100.0)));
    }
}
