package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;

/**
 * Immutable snapshot of every audio parameter across Equalizer, Speed & Pitch, and Settings.
 * A-B Loop fields are stored strictly in per-track profiles and stripped from global profiles.
 */
public final class AudioSettingsSnapshot {

    public static final int NUM_BANDS = 10;
    public static final double[] BAND_HZ = {
            31.25, 62.5, 125.0, 250.0, 500.0,
            1000.0, 2000.0, 4000.0, 8000.0, 16000.0
    };
    public static final String[] BAND_LABELS = {
            "31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k"
    };

    /** Slider value 21 encodes infinite loop; 0 encodes Skip (whole-track mode only); 1..20 = total passes. */
    public static final int AB_PASSES_INFINITE = -1;
    public static final int AB_PASSES_SKIP = 0;
    public static final int AB_PASSES_MAX = 20;

    // Equalizer tab
    public final float[] eqBandsDb;                 // -12 .. +12 dB
    public final boolean adjacentBands;
    public final float preampDb;                    // -12 .. +12 dB
    public final float bassBoostDb;                 // 0 .. +12 dB
    public final boolean compressorEnabled;
    public final float compThresholdDb;             // -40 .. 0 dB
    public final float compRatio;                   // 1 .. 20
    public final float compMakeupDb;                // 0 .. +24 dB
    public final boolean limiterEnabled;
    public final float limiterCeilingDb;            // -12 .. -0.1 dB
    public final String selectedPresetId;

    // Speed & Pitch tab
    public final float speed;                       // 0.25 .. 4.00
    public final float pitch;                       // 0.25 .. 4.00
    public final boolean speedPitchLinked;
    public final float balance;                     // -1 .. +1
    public final float stereoWidth;                 // 0 .. 2 (1.0 = natural)
    public final float reverbWet;                   // 0 .. 1
    public final float roomSize;                    // 0 .. 1
    public final boolean mono;

    // Settings tab
    public final int crossfadeSeconds;              // 0 .. 15
    public final float manualCrossfadeSeconds;      // 0.0 .. 5.0 (step 0.5)
    public final boolean seamlessTransitionEnabled;
    public final boolean skipSilenceEnabled;
    public final boolean loudnessNormEnabled;
    public final float targetLufs;                  // -24 .. -6
    public final boolean enhancementEnabled;
    public final float enhancementIntensity;        // 0 .. 1
    public final boolean exciterEnabled;
    public final boolean transientShaperEnabled;
    public final boolean midSideEnabled;
    public final boolean softKneeLimiterEnabled;

    // Per-track only A-B Loop
    public final boolean abLoopEnabled;
    public final long abPointAMs;                   // -1 if unset
    public final long abPointBMs;                   // -1 if unset
    public final float abCrossfadeSec;              // 0.0 .. 5.0 (step 0.5)
    public final int abPasses;                      // 0=Skip (whole track only), 1..20=total passes, -1=Infinite
    public final boolean abLoopOnly;                // false=whole track, true=only [A..B]

    public AudioSettingsSnapshot(
            float[] eqBandsDb,
            boolean adjacentBands,
            float preampDb,
            float bassBoostDb,
            boolean compressorEnabled,
            float compThresholdDb,
            float compRatio,
            float compMakeupDb,
            boolean limiterEnabled,
            float limiterCeilingDb,
            String selectedPresetId,
            float speed,
            float pitch,
            boolean speedPitchLinked,
            float balance,
            float stereoWidth,
            float reverbWet,
            float roomSize,
            boolean mono,
            int crossfadeSeconds,
            float manualCrossfadeSeconds,
            boolean seamlessTransitionEnabled,
            boolean skipSilenceEnabled,
            boolean loudnessNormEnabled,
            float targetLufs,
            boolean enhancementEnabled,
            float enhancementIntensity,
            boolean exciterEnabled,
            boolean transientShaperEnabled,
            boolean midSideEnabled,
            boolean softKneeLimiterEnabled,
            boolean abLoopEnabled,
            long abPointAMs,
            long abPointBMs,
            float abCrossfadeSec,
            int abPasses,
            boolean abLoopOnly
    ) {
        float[] bands = new float[NUM_BANDS];
        if (eqBandsDb != null) {
            for (int i = 0; i < Math.min(NUM_BANDS, eqBandsDb.length); i++) {
                bands[i] = clamp(eqBandsDb[i], -12f, 12f);
            }
        }
        this.eqBandsDb = bands;
        this.adjacentBands = adjacentBands;
        this.preampDb = clamp(preampDb, -12f, 12f);
        this.bassBoostDb = clamp(bassBoostDb, 0f, 12f);
        this.compressorEnabled = compressorEnabled;
        this.compThresholdDb = clamp(compThresholdDb, -40f, 0f);
        this.compRatio = clamp(compRatio, 1f, 20f);
        this.compMakeupDb = clamp(compMakeupDb, 0f, 24f);
        this.limiterEnabled = limiterEnabled;
        this.limiterCeilingDb = clamp(limiterCeilingDb, -12f, -0.1f);
        this.selectedPresetId = selectedPresetId == null ? "" : selectedPresetId;

        this.speed = clamp(speed, 0.25f, 4.00f);
        this.pitch = clamp(pitch, 0.25f, 4.00f);
        this.speedPitchLinked = speedPitchLinked;
        this.balance = clamp(balance, -1f, 1f);
        this.stereoWidth = clamp(stereoWidth, 0f, 2f);
        this.reverbWet = clamp(reverbWet, 0f, 1f);
        this.roomSize = clamp(roomSize, 0f, 1f);
        this.mono = mono;

        this.crossfadeSeconds = Math.max(0, Math.min(15, crossfadeSeconds));
        this.manualCrossfadeSeconds = Math.round(clamp(manualCrossfadeSeconds, 0f, 5f) * 2f) * 0.5f;
        this.seamlessTransitionEnabled = seamlessTransitionEnabled;
        this.skipSilenceEnabled = skipSilenceEnabled;
        this.loudnessNormEnabled = loudnessNormEnabled;
        this.targetLufs = clamp(targetLufs, -24f, -6f);
        this.enhancementEnabled = enhancementEnabled;
        this.enhancementIntensity = clamp(enhancementIntensity, 0f, 1f);
        this.exciterEnabled = exciterEnabled;
        this.transientShaperEnabled = transientShaperEnabled;
        this.midSideEnabled = midSideEnabled;
        this.softKneeLimiterEnabled = softKneeLimiterEnabled;

        long a = abPointAMs < 0L ? -1L : abPointAMs;
        long b = abPointBMs < 0L ? -1L : abPointBMs;
        if (a >= 0L && b >= 0L && b < a) {
            long tmp = a;
            a = b;
            b = tmp;
        }
        this.abPointAMs = a;
        this.abPointBMs = b;
        this.abCrossfadeSec = Math.round(clamp(abCrossfadeSec, 0f, 5f) * 2f) * 0.5f;
        this.abLoopOnly = abLoopOnly;
        int normalizedPasses = abPasses < 0 ? AB_PASSES_INFINITE : Math.min(AB_PASSES_MAX, abPasses);
        if (abLoopOnly && normalizedPasses == AB_PASSES_SKIP) {
            normalizedPasses = 1;
        }
        this.abPasses = normalizedPasses;
        this.abLoopEnabled = abLoopEnabled;
    }

    public static AudioSettingsSnapshot defaults() {
        return new AudioSettingsSnapshot(
                new float[NUM_BANDS],
                false,
                0f,
                0f,
                false,
                -18f,
                3.0f,
                0f,
                true,
                -0.3f,
                "flat",
                1.0f,
                1.0f,
                false,
                0f,
                1.0f,
                0f,
                0.50f,
                false,
                0,
                0f,
                false,
                false,
                false,
                -14.0f,
                false,
                0.50f,
                true,
                true,
                true,
                true,
                false,
                -1L,
                -1L,
                0f,
                AB_PASSES_INFINITE,
                false
        );
    }

    public boolean hasBothAbPoints() {
        return abPointAMs >= 0L && abPointBMs > abPointAMs;
    }

    public boolean isAbLoopActive() {
        return abLoopEnabled && hasBothAbPoints();
    }

    public AudioSettingsSnapshot withoutAbLoop() {
        Builder b = toBuilder();
        b.abLoopEnabled = false;
        b.abPointAMs = -1L;
        b.abPointBMs = -1L;
        b.abCrossfadeSec = 0f;
        b.abPasses = AB_PASSES_INFINITE;
        b.abLoopOnly = false;
        return b.build();
    }

    public Builder toBuilder() {
        return new Builder(this);
    }

    public boolean isAudioDspNeutral() {
        if (Math.abs(preampDb) > 0.01f || bassBoostDb > 0.01f
                || compressorEnabled || limiterEnabled
                || Math.abs(balance) > 0.005f || Math.abs(stereoWidth - 1f) > 0.005f
                || reverbWet > 0.005f || mono
                || skipSilenceEnabled || loudnessNormEnabled || enhancementEnabled) {
            return false;
        }
        for (float v : eqBandsDb) {
            if (Math.abs(v) > 0.01f) return false;
        }
        return true;
    }

    public JSONObject toJson() {
        return toJson(true);
    }

    public JSONObject toJson(boolean includeAbLoop) {
        JSONObject obj = new JSONObject();
        try {
            JSONArray bandsArr = new JSONArray();
            for (float b : eqBandsDb) bandsArr.put(b);
            obj.put("eqBandsDb", bandsArr);
            obj.put("adjacentBands", adjacentBands);
            obj.put("preampDb", preampDb);
            obj.put("bassBoostDb", bassBoostDb);
            obj.put("compressorEnabled", compressorEnabled);
            obj.put("compThresholdDb", compThresholdDb);
            obj.put("compRatio", compRatio);
            obj.put("compMakeupDb", compMakeupDb);
            obj.put("limiterEnabled", limiterEnabled);
            obj.put("limiterCeilingDb", limiterCeilingDb);
            obj.put("selectedPresetId", selectedPresetId);

            obj.put("speed", speed);
            obj.put("pitch", pitch);
            obj.put("speedPitchLinked", speedPitchLinked);
            obj.put("balance", balance);
            obj.put("stereoWidth", stereoWidth);
            obj.put("reverbWet", reverbWet);
            obj.put("roomSize", roomSize);
            obj.put("mono", mono);

            obj.put("crossfadeSeconds", crossfadeSeconds);
            obj.put("manualCrossfadeSeconds", manualCrossfadeSeconds);
            obj.put("seamlessTransitionEnabled", seamlessTransitionEnabled);
            obj.put("skipSilenceEnabled", skipSilenceEnabled);
            obj.put("loudnessNormEnabled", loudnessNormEnabled);
            obj.put("targetLufs", targetLufs);
            obj.put("enhancementEnabled", enhancementEnabled);
            obj.put("enhancementIntensity", enhancementIntensity);
            obj.put("exciterEnabled", exciterEnabled);
            obj.put("transientShaperEnabled", transientShaperEnabled);
            obj.put("midSideEnabled", midSideEnabled);
            obj.put("softKneeLimiterEnabled", softKneeLimiterEnabled);

            if (includeAbLoop) {
                obj.put("abLoopEnabled", abLoopEnabled);
                obj.put("abPointAMs", abPointAMs);
                obj.put("abPointBMs", abPointBMs);
                obj.put("abCrossfadeSec", abCrossfadeSec);
                obj.put("abPasses", abPasses);
                obj.put("abLoopOnly", abLoopOnly);
            }
        } catch (Throwable ignored) {
        }
        return obj;
    }

    public static AudioSettingsSnapshot fromJson(JSONObject obj) {
        return fromJson(obj, true);
    }

    public static AudioSettingsSnapshot fromJson(JSONObject obj, boolean allowAbLoop) {
        if (obj == null) return defaults();
        AudioSettingsSnapshot d = defaults();
        float[] bands = new float[NUM_BANDS];
        JSONArray arr = obj.optJSONArray("eqBandsDb");
        if (arr != null) {
            for (int i = 0; i < Math.min(NUM_BANDS, arr.length()); i++) {
                if (!arr.isNull(i)) {
                    bands[i] = (float) arr.optDouble(i, 0.0);
                }
            }
        }
        String presetId = !obj.isNull("selectedPresetId")
                ? obj.optString("selectedPresetId", d.selectedPresetId)
                : d.selectedPresetId;

        return new AudioSettingsSnapshot(
                bands,
                obj.optBoolean("adjacentBands", d.adjacentBands),
                (float) obj.optDouble("preampDb", d.preampDb),
                (float) obj.optDouble("bassBoostDb", d.bassBoostDb),
                obj.optBoolean("compressorEnabled", d.compressorEnabled),
                (float) obj.optDouble("compThresholdDb", d.compThresholdDb),
                (float) obj.optDouble("compRatio", d.compRatio),
                (float) obj.optDouble("compMakeupDb", d.compMakeupDb),
                obj.optBoolean("limiterEnabled", d.limiterEnabled),
                (float) obj.optDouble("limiterCeilingDb", d.limiterCeilingDb),
                presetId,
                (float) obj.optDouble("speed", d.speed),
                (float) obj.optDouble("pitch", d.pitch),
                obj.optBoolean("speedPitchLinked", d.speedPitchLinked),
                (float) obj.optDouble("balance", d.balance),
                (float) obj.optDouble("stereoWidth", d.stereoWidth),
                (float) obj.optDouble("reverbWet", d.reverbWet),
                (float) obj.optDouble("roomSize", d.roomSize),
                obj.optBoolean("mono", d.mono),
                obj.optInt("crossfadeSeconds", d.crossfadeSeconds),
                (float) obj.optDouble("manualCrossfadeSeconds", d.manualCrossfadeSeconds),
                obj.optBoolean("seamlessTransitionEnabled", d.seamlessTransitionEnabled),
                obj.optBoolean("skipSilenceEnabled", d.skipSilenceEnabled),
                obj.optBoolean("loudnessNormEnabled", d.loudnessNormEnabled),
                (float) obj.optDouble("targetLufs", d.targetLufs),
                obj.optBoolean("enhancementEnabled", d.enhancementEnabled),
                (float) obj.optDouble("enhancementIntensity", d.enhancementIntensity),
                obj.optBoolean("exciterEnabled", d.exciterEnabled),
                obj.optBoolean("transientShaperEnabled", d.transientShaperEnabled),
                obj.optBoolean("midSideEnabled", d.midSideEnabled),
                obj.optBoolean("softKneeLimiterEnabled", d.softKneeLimiterEnabled),
                allowAbLoop && obj.optBoolean("abLoopEnabled", false),
                allowAbLoop ? obj.optLong("abPointAMs", -1L) : -1L,
                allowAbLoop ? obj.optLong("abPointBMs", -1L) : -1L,
                allowAbLoop ? (float) obj.optDouble("abCrossfadeSec", 0.0) : 0f,
                allowAbLoop ? obj.optInt("abPasses", AB_PASSES_INFINITE) : AB_PASSES_INFINITE,
                allowAbLoop && obj.optBoolean("abLoopOnly", false)
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AudioSettingsSnapshot)) return false;
        AudioSettingsSnapshot that = (AudioSettingsSnapshot) o;
        return adjacentBands == that.adjacentBands
                && Float.compare(that.preampDb, preampDb) == 0
                && Float.compare(that.bassBoostDb, bassBoostDb) == 0
                && compressorEnabled == that.compressorEnabled
                && Float.compare(that.compThresholdDb, compThresholdDb) == 0
                && Float.compare(that.compRatio, compRatio) == 0
                && Float.compare(that.compMakeupDb, compMakeupDb) == 0
                && limiterEnabled == that.limiterEnabled
                && Float.compare(that.limiterCeilingDb, limiterCeilingDb) == 0
                && Float.compare(that.speed, speed) == 0
                && Float.compare(that.pitch, pitch) == 0
                && speedPitchLinked == that.speedPitchLinked
                && Float.compare(that.balance, balance) == 0
                && Float.compare(that.stereoWidth, stereoWidth) == 0
                && Float.compare(that.reverbWet, reverbWet) == 0
                && Float.compare(that.roomSize, roomSize) == 0
                && mono == that.mono
                && crossfadeSeconds == that.crossfadeSeconds
                && Float.compare(that.manualCrossfadeSeconds, manualCrossfadeSeconds) == 0
                && seamlessTransitionEnabled == that.seamlessTransitionEnabled
                && skipSilenceEnabled == that.skipSilenceEnabled
                && loudnessNormEnabled == that.loudnessNormEnabled
                && Float.compare(that.targetLufs, targetLufs) == 0
                && enhancementEnabled == that.enhancementEnabled
                && Float.compare(that.enhancementIntensity, enhancementIntensity) == 0
                && exciterEnabled == that.exciterEnabled
                && transientShaperEnabled == that.transientShaperEnabled
                && midSideEnabled == that.midSideEnabled
                && softKneeLimiterEnabled == that.softKneeLimiterEnabled
                && abLoopEnabled == that.abLoopEnabled
                && abPointAMs == that.abPointAMs
                && abPointBMs == that.abPointBMs
                && Float.compare(that.abCrossfadeSec, abCrossfadeSec) == 0
                && abPasses == that.abPasses
                && abLoopOnly == that.abLoopOnly
                && Arrays.equals(eqBandsDb, that.eqBandsDb)
                && selectedPresetId.equals(that.selectedPresetId);
    }

    private static float clamp(float v, float min, float max) {
        if (Float.isNaN(v)) return min;
        return Math.max(min, Math.min(max, v));
    }

    public static final class Builder {
        public float[] eqBandsDb;
        public boolean adjacentBands;
        public float preampDb;
        public float bassBoostDb;
        public boolean compressorEnabled;
        public float compThresholdDb;
        public float compRatio;
        public float compMakeupDb;
        public boolean limiterEnabled;
        public float limiterCeilingDb;
        public String selectedPresetId;

        public float speed;
        public float pitch;
        public boolean speedPitchLinked;
        public float balance;
        public float stereoWidth;
        public float reverbWet;
        public float roomSize;
        public boolean mono;

        public int crossfadeSeconds;
        public float manualCrossfadeSeconds;
        public boolean seamlessTransitionEnabled;
        public boolean skipSilenceEnabled;
        public boolean loudnessNormEnabled;
        public float targetLufs;
        public boolean enhancementEnabled;
        public float enhancementIntensity;
        public boolean exciterEnabled;
        public boolean transientShaperEnabled;
        public boolean midSideEnabled;
        public boolean softKneeLimiterEnabled;

        public boolean abLoopEnabled;
        public long abPointAMs;
        public long abPointBMs;
        public float abCrossfadeSec;
        public int abPasses;
        public boolean abLoopOnly;

        Builder(AudioSettingsSnapshot s) {
            this.eqBandsDb = s.eqBandsDb.clone();
            this.adjacentBands = s.adjacentBands;
            this.preampDb = s.preampDb;
            this.bassBoostDb = s.bassBoostDb;
            this.compressorEnabled = s.compressorEnabled;
            this.compThresholdDb = s.compThresholdDb;
            this.compRatio = s.compRatio;
            this.compMakeupDb = s.compMakeupDb;
            this.limiterEnabled = s.limiterEnabled;
            this.limiterCeilingDb = s.limiterCeilingDb;
            this.selectedPresetId = s.selectedPresetId;

            this.speed = s.speed;
            this.pitch = s.pitch;
            this.speedPitchLinked = s.speedPitchLinked;
            this.balance = s.balance;
            this.stereoWidth = s.stereoWidth;
            this.reverbWet = s.reverbWet;
            this.roomSize = s.roomSize;
            this.mono = s.mono;

            this.crossfadeSeconds = s.crossfadeSeconds;
            this.manualCrossfadeSeconds = s.manualCrossfadeSeconds;
            this.seamlessTransitionEnabled = s.seamlessTransitionEnabled;
            this.skipSilenceEnabled = s.skipSilenceEnabled;
            this.loudnessNormEnabled = s.loudnessNormEnabled;
            this.targetLufs = s.targetLufs;
            this.enhancementEnabled = s.enhancementEnabled;
            this.enhancementIntensity = s.enhancementIntensity;
            this.exciterEnabled = s.exciterEnabled;
            this.transientShaperEnabled = s.transientShaperEnabled;
            this.midSideEnabled = s.midSideEnabled;
            this.softKneeLimiterEnabled = s.softKneeLimiterEnabled;

            this.abLoopEnabled = s.abLoopEnabled;
            this.abPointAMs = s.abPointAMs;
            this.abPointBMs = s.abPointBMs;
            this.abCrossfadeSec = s.abCrossfadeSec;
            this.abPasses = s.abPasses;
            this.abLoopOnly = s.abLoopOnly;
        }

        public AudioSettingsSnapshot build() {
            return new AudioSettingsSnapshot(
                    eqBandsDb, adjacentBands, preampDb, bassBoostDb,
                    compressorEnabled, compThresholdDb, compRatio, compMakeupDb,
                    limiterEnabled, limiterCeilingDb, selectedPresetId,
                    speed, pitch, speedPitchLinked, balance, stereoWidth,
                    reverbWet, roomSize, mono,
                    crossfadeSeconds, manualCrossfadeSeconds, seamlessTransitionEnabled,
                    skipSilenceEnabled, loudnessNormEnabled, targetLufs,
                    enhancementEnabled, enhancementIntensity,
                    exciterEnabled, transientShaperEnabled, midSideEnabled, softKneeLimiterEnabled,
                    abLoopEnabled, abPointAMs, abPointBMs, abCrossfadeSec, abPasses, abLoopOnly
            );
        }
    }
}