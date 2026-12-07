// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/dsp/EffectParams.java
// Java / Pure JVM DSP / Immutable audio effect parameter snapshot (10-band EQ, Reverb, Loudness, Balance, Mono, Width, Safe Ceiling)
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.dsp;

public final class EffectParams {
    public static final double[] BAND_HZ = {31.25, 62.5, 125, 250, 500, 1000, 2000, 4000, 8000, 16000};
    public static final int BANDS = BAND_HZ.length;
    public static final double BASS_CORNER_HZ = 110.0;
    public static final float DEFAULT_CEILING_DB = 0f;

    public static final EffectParams NONE = new EffectParams(
            new float[BANDS], 0f, 0f, 0, false, 0f, false, 1.0f, DEFAULT_CEILING_DB
    );

    public final float[] bandDb;
    public final float preampDb;
    public final float bassDb;
    public final int reverb;
    public final boolean loudnessNormalization;
    /** Stereo L/R balance in [-1.0 (full left), +1.0 (full right)], 0.0 = centered. */
    public final float balance;
    /** Accessibility mono downmix: sums L+R equally into both channels. */
    public final boolean monoDownmix;
    /** Mid/Side stereo width multiplier in [0.5, 1.5], 1.0 = natural stereo. */
    public final float stereoWidth;
    /** Safe ear-protection peak ceiling offset in [-12.0, 0.0] dB relative to 0.97 full-scale. */
    public final float safeCeilingDb;

    public EffectParams(float[] bandDb, float preampDb, float bassDb, int reverb, boolean loudnessNormalization) {
        this(bandDb, preampDb, bassDb, reverb, loudnessNormalization, 0f, false, 1.0f, DEFAULT_CEILING_DB);
    }

    public EffectParams(
            float[] bandDb,
            float preampDb,
            float bassDb,
            int reverb,
            boolean loudnessNormalization,
            float balance,
            boolean monoDownmix,
            float stereoWidth,
            float safeCeilingDb
    ) {
        this.bandDb = bandDb != null && bandDb.length == BANDS ? bandDb.clone() : new float[BANDS];
        this.preampDb = preampDb;
        this.bassDb = bassDb;
        this.reverb = Math.max(0, Math.min(3, reverb));
        this.loudnessNormalization = loudnessNormalization;
        this.balance = Math.max(-1f, Math.min(1f, balance));
        this.monoDownmix = monoDownmix;
        this.stereoWidth = Math.max(0.5f, Math.min(1.5f, stereoWidth));
        this.safeCeilingDb = Math.max(-12f, Math.min(0f, safeCeilingDb));
    }

    public double hz(int band) {
        return BAND_HZ[band];
    }

    public boolean isNeutral() {
        if (preampDb != 0f || bassDb != 0f || reverb != 0 || loudnessNormalization
                || Math.abs(balance) > 0.001f || monoDownmix
                || Math.abs(stereoWidth - 1.0f) > 0.005f
                || safeCeilingDb < -0.05f) {
            return false;
        }
        for (float gain : bandDb) {
            if (gain != 0f) {
                return false;
            }
        }
        return true;
    }
}
