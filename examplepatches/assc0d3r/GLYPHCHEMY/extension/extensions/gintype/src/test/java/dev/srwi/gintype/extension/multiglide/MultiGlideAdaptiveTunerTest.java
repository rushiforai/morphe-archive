package dev.srwi.gintype.extension.multiglide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.ScoringFeatures;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.After;
import org.junit.Test;

public class MultiGlideAdaptiveTunerTest {

    @After
    public void restoreDefaults() {
        KineticaConstants.applyRuntimeTuning(
                GboardMultiGlideSettings.DEFAULT_BEAM_WIDTH,
                GboardMultiGlideSettings.DEFAULT_FREQ_WEIGHT_FLOOR,
                GboardMultiGlideSettings.DEFAULT_GEO_EXPONENT,
                GboardMultiGlideSettings.DEFAULT_BEAM_FREQ_WEIGHT);
    }

    @Test
    public void scoringFeaturesRescoreMatchesKineticaConstantsExactly() {
        float geoExp = 4.15f;
        float floor = 0.32f;
        KineticaConstants.applyRuntimeTuning(256, floor, geoExp, 0.50f);

        // 1) Saturated DFS candidate with bigram boost past GEO_SATURATION_KW
        ScoringFeatures dfs = new ScoringFeatures(
                0.72f, 0.65f, 180f / 255f, 1.45f, 0.85f, KineticaConstants.GEO_SATURATION_LONG_KW);
        float expectedFw = floor + (1f - floor) * (180f / 255f);
        float expectedGeo = KineticaConstants.geometricTerm(0.72f, KineticaConstants.GEO_SATURATION_LONG_KW);
        float expectedBm = KineticaConstants.appliedBoost(1.45f, 0.65f);
        assertEquals(expectedFw * expectedGeo * expectedBm * 0.85f, dfs.rescore(geoExp, floor), 1e-6f);

        // 2) Unsaturated beam candidate
        ScoringFeatures beam = new ScoringFeatures(
                0.85f, 0.85f, 40f / 255f, 1.0f, 0.72f, Float.POSITIVE_INFINITY);
        float expectedBeamFw = floor + (1f - floor) * (40f / 255f);
        float expectedBeamGeo = KineticaConstants.geometricTermUnsaturated(0.85f);
        assertEquals(expectedBeamFw * expectedBeamGeo * 0.72f, beam.rescore(geoExp, floor), 1e-6f);
    }

    @Test
    public void tunerAdaptsUpwardWhenUserCorrectsToMorePreciseRarerWords() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        GboardMultiGlideSettings.ensureDefaults(prefs);
        GboardMultiGlideSettings.writeAdaptiveTuningEnabled(prefs, true);

        MultiGlideAdaptiveTuner tuner = new MultiGlideAdaptiveTuner();

        // At default (geo=3.75, floor=0.25):
        // chosen (precise, rarer): d=0.20, freq=0.45 -> fw=0.5875, geo=(1.2)^-3.75=0.5048 -> 0.2966
        // wrong  (sloppier, common): d=0.35, freq=0.95 -> fw=0.9625, geo=(1.35)^-3.75=0.3247 -> 0.3125
        // Slightly higher geoExponent or freqWeightFloor flips chosen above wrong!
        ScoringFeatures chosen = new ScoringFeatures(0.20f, 0.20f, 0.45f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        ScoringFeatures wrong = new ScoringFeatures(0.35f, 0.35f, 0.95f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);

        assertTrue(wrong.rescore(3.75f, 0.25f) > chosen.rescore(3.75f, 0.25f));

        MultiGlideAdaptiveTuner.TuneOutcome last = null;
        for (int i = 0; i < 6; i++) {
            last = tuner.recordCorrectionAndTune(prefs, chosen, wrong);
        }

        assertTrue("Expected at least one adjustment", tuner.getStats(prefs).adjustmentCount > 0);
        // Manual baseline must remain untouched while learned values adapt
        assertEquals(3.75f, GboardMultiGlideSettings.readGeoExponent(prefs), 1e-5f);
        assertEquals(0.25f, GboardMultiGlideSettings.readFreqWeightFloor(prefs), 1e-5f);
        assertTrue(GboardMultiGlideSettings.hasAdaptiveChanges(prefs));

        float tunedGeo = GboardMultiGlideSettings.readAdaptiveGeoExponent(prefs);
        float tunedFloor = GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(prefs);
        assertTrue(
                "Expected geoExponent or freqWeightFloor to increase (geo=" + tunedGeo + ", floor=" + tunedFloor + ")",
                tunedGeo > 3.75f || tunedFloor > 0.25f);
        assertTrue(
                "Tuned parameters should now rank chosen above wrong",
                chosen.rescore(tunedGeo, tunedFloor) > wrong.rescore(tunedGeo, tunedFloor));
        assertEquals(tunedGeo, last.geoExponent, 1e-5f);
        assertEquals(tunedFloor, last.freqWeightFloor, 1e-5f);
        assertEquals(tunedGeo, KineticaConstants.GEO_EXPONENT, 1e-5f);
        assertEquals(tunedFloor, KineticaConstants.FREQ_WEIGHT_FLOOR, 1e-5f);
    }

    @Test
    public void tunerAdaptsDownwardWhenUserCorrectsToCommonSloppierWords() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        GboardMultiGlideSettings.ensureDefaults(prefs);
        GboardMultiGlideSettings.writeAdaptiveTuningEnabled(prefs, true);

        MultiGlideAdaptiveTuner tuner = new MultiGlideAdaptiveTuner();

        // At default (geo=3.75, floor=0.25):
        // chosen (common, slightly sloppier): d=0.33, freq=0.98 -> fw=0.985, geo=0.3435 -> 0.3383
        // wrong  (rarer, slightly closer):    d=0.18, freq=0.50 -> fw=0.625, geo=0.5377 -> 0.3361 (adjust slightly so wrong wins at 3.75/0.25)
        ScoringFeatures chosen = new ScoringFeatures(0.34f, 0.34f, 0.98f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        ScoringFeatures wrong = new ScoringFeatures(0.18f, 0.18f, 0.50f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);

        assertTrue(wrong.rescore(3.75f, 0.25f) > chosen.rescore(3.75f, 0.25f));

        for (int i = 0; i < 6; i++) {
            tuner.recordCorrectionAndTune(prefs, chosen, wrong);
        }

        float tunedGeo = GboardMultiGlideSettings.readAdaptiveGeoExponent(prefs);
        float tunedFloor = GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(prefs);
        assertTrue(
                "Expected geoExponent or freqWeightFloor to decrease (geo=" + tunedGeo + ", floor=" + tunedFloor + ")",
                tunedGeo < 3.75f || tunedFloor < 0.25f);
        assertTrue(chosen.rescore(tunedGeo, tunedFloor) > wrong.rescore(tunedGeo, tunedFloor));
    }

    @Test
    public void tunerRefusesStepThatRegressesMoreAcceptedWordsThanItFixes() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        GboardMultiGlideSettings.ensureDefaults(prefs);
        GboardMultiGlideSettings.writeAdaptiveTuningEnabled(prefs, true);

        MultiGlideAdaptiveTuner tuner = new MultiGlideAdaptiveTuner();

        // 10 tightly-balanced accepted samples that would BREAK if geoExponent/floor increased
        ScoringFeatures accWinner = new ScoringFeatures(0.34f, 0.34f, 0.98f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        ScoringFeatures accRunner = new ScoringFeatures(0.19f, 0.19f, 0.49f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        assertTrue(accWinner.rescore(3.75f, 0.25f) > accRunner.rescore(3.75f, 0.25f));
        for (int i = 0; i < 10; i++) {
            tuner.recordAccepted(prefs, accWinner, accRunner);
        }

        // Only 3 corrections pushing the opposite direction -> moving would lose 10 accepted to gain 3 corrections
        ScoringFeatures corrChosen = new ScoringFeatures(0.20f, 0.20f, 0.45f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        ScoringFeatures corrWrong = new ScoringFeatures(0.35f, 0.35f, 0.95f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        for (int i = 0; i < 3; i++) {
            MultiGlideAdaptiveTuner.TuneOutcome out = tuner.recordCorrectionAndTune(prefs, corrChosen, corrWrong);
            assertFalse("Should not regress accepted majority", out.updated);
        }

        assertEquals(3.75f, GboardMultiGlideSettings.readGeoExponent(prefs), 1e-5f);
        assertEquals(0.25f, GboardMultiGlideSettings.readFreqWeightFloor(prefs), 1e-5f);
    }

    @Test
    public void ringbufferIsBoundedAndPersistsAcrossRestart() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        GboardMultiGlideSettings.ensureDefaults(prefs);

        MultiGlideAdaptiveTuner tuner = new MultiGlideAdaptiveTuner();
        ScoringFeatures a = new ScoringFeatures(0.15f, 0.15f, 0.80f, 1.2f, 0.95f, 0.5f);
        ScoringFeatures b = new ScoringFeatures(0.45f, 0.45f, 0.40f, 1.0f, 0.90f, Float.POSITIVE_INFINITY);

        for (int i = 0; i < 130; i++) {
            tuner.recordAccepted(prefs, a, b);
        }
        assertEquals(MultiGlideAdaptiveTuner.MAX_ACCEPTED_SAMPLES, tuner.getStats(prefs).acceptedCount);

        // Fresh tuner instance reloads persisted buffer from SharedPreferences
        MultiGlideAdaptiveTuner reloaded = new MultiGlideAdaptiveTuner();
        MultiGlideAdaptiveTuner.Stats stats = reloaded.getStats(prefs);
        assertEquals(MultiGlideAdaptiveTuner.MAX_ACCEPTED_SAMPLES, stats.acceptedCount);
        assertEquals(0, stats.correctionCount);
    }

    @Test
    public void enablingPreservesBaselineDisableCanKeepOrRestoreAndResetReturnsToBaseline() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        GboardMultiGlideSettings.ensureDefaults(prefs);

        // User sets custom manual baseline first
        GboardMultiGlideSettings.writeGeoExponent(prefs, 4.50f);
        GboardMultiGlideSettings.writeFreqWeightFloor(prefs, 0.40f);

        // Enabling adaptive tuning starts learned values at the manual baseline
        assertTrue(GboardMultiGlideSettings.enableAdaptiveTuning(prefs));
        assertEquals(4.50f, GboardMultiGlideSettings.readGeoExponent(prefs), 1e-5f);
        assertEquals(0.40f, GboardMultiGlideSettings.readFreqWeightFloor(prefs), 1e-5f);
        assertEquals(4.50f, GboardMultiGlideSettings.readAdaptiveGeoExponent(prefs), 1e-5f);
        assertEquals(0.40f, GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(prefs), 1e-5f);
        assertFalse(GboardMultiGlideSettings.hasAdaptiveChanges(prefs));

        // Simulate learned adaptation away from baseline
        assertTrue(GboardMultiGlideSettings.writeAdaptiveParameters(prefs, 4.80f, 0.45f));
        assertTrue(GboardMultiGlideSettings.hasAdaptiveChanges(prefs));
        assertEquals(4.50f, GboardMultiGlideSettings.readGeoExponent(prefs), 1e-5f);
        assertEquals(4.80f, KineticaConstants.GEO_EXPONENT, 1e-5f);
        assertEquals(0.45f, KineticaConstants.FREQ_WEIGHT_FLOOR, 1e-5f);

        // Disabling with keepLearned=false restores previous manual baseline
        assertTrue(GboardMultiGlideSettings.disableAdaptiveTuning(prefs, false));
        assertEquals(4.50f, GboardMultiGlideSettings.readGeoExponent(prefs), 1e-5f);
        assertEquals(0.40f, GboardMultiGlideSettings.readFreqWeightFloor(prefs), 1e-5f);
        assertEquals(4.50f, KineticaConstants.GEO_EXPONENT, 1e-5f);
        assertEquals(0.40f, KineticaConstants.FREQ_WEIGHT_FLOOR, 1e-5f);

        // Re-enable, adapt, then disable with keepLearned=true -> adopts learned values into sliders
        assertTrue(GboardMultiGlideSettings.enableAdaptiveTuning(prefs));
        assertTrue(GboardMultiGlideSettings.writeAdaptiveParameters(prefs, 4.90f, 0.48f));
        assertTrue(GboardMultiGlideSettings.disableAdaptiveTuning(prefs, true));
        assertEquals(4.90f, GboardMultiGlideSettings.readGeoExponent(prefs), 1e-5f);
        assertEquals(0.48f, GboardMultiGlideSettings.readFreqWeightFloor(prefs), 1e-5f);
        assertEquals(4.90f, KineticaConstants.GEO_EXPONENT, 1e-5f);
        assertEquals(0.48f, KineticaConstants.FREQ_WEIGHT_FLOOR, 1e-5f);

        // Re-enable at 4.90/0.48, adapt to 5.10/0.50, then reset adaptive tuning -> returns to 4.90/0.48 baseline
        assertTrue(GboardMultiGlideSettings.enableAdaptiveTuning(prefs));
        MultiGlideAdaptiveTuner tuner = new MultiGlideAdaptiveTuner();
        ScoringFeatures f1 = new ScoringFeatures(0.2f, 0.2f, 0.8f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        ScoringFeatures f2 = new ScoringFeatures(0.4f, 0.4f, 0.3f, 1.0f, 1.0f, Float.POSITIVE_INFINITY);
        tuner.recordAccepted(prefs, f1, f2);
        assertTrue(GboardMultiGlideSettings.writeAdaptiveParameters(prefs, 5.10f, 0.50f));
        assertTrue(tuner.resetLearnedParametersAndHistory(prefs));
        assertFalse(GboardMultiGlideSettings.hasAdaptiveChanges(prefs));
        assertEquals(4.90f, GboardMultiGlideSettings.readAdaptiveGeoExponent(prefs), 1e-5f);
        assertEquals(0.48f, GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(prefs), 1e-5f);
        assertEquals(0, tuner.getStats(prefs).acceptedCount);
        assertEquals(0, tuner.getStats(prefs).correctionCount);
        assertEquals(0, tuner.getStats(prefs).adjustmentCount);
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(values); }
        @Override public String getString(String key, String defValue) {
            Object v = values.get(key);
            return (v instanceof String) ? (String) v : defValue;
        }
        @Override public Set<String> getStringSet(String key, Set<String> defValues) {
            return defValues == null ? Collections.emptySet() : new HashSet<>(defValues);
        }
        @Override public int getInt(String key, int defValue) {
            Object v = values.get(key);
            return (v instanceof Integer) ? (Integer) v : defValue;
        }
        @Override public long getLong(String key, long defValue) {
            Object v = values.get(key);
            return (v instanceof Long) ? (Long) v : defValue;
        }
        @Override public float getFloat(String key, float defValue) {
            Object v = values.get(key);
            return (v instanceof Float) ? (Float) v : defValue;
        }
        @Override public boolean getBoolean(String key, boolean defValue) {
            Object v = values.get(key);
            return (v instanceof Boolean) ? (Boolean) v : defValue;
        }
        @Override public boolean contains(String key) { return values.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, Object> pending = new HashMap<>();
                private final Set<String> removals = new HashSet<>();
                private boolean clear = false;

                @Override public Editor putString(String k, String v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor putInt(String k, int v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor putLong(String k, long v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor putFloat(String k, float v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor remove(String k) { removals.add(k); pending.remove(k); return this; }
                @Override public Editor clear() { clear = true; pending.clear(); removals.clear(); return this; }
                @Override public boolean commit() { apply(); return true; }
                @Override public void apply() {
                    if (clear) values.clear();
                    for (String k : removals) values.remove(k);
                    values.putAll(pending);
                }
            };
        }
    }
}
