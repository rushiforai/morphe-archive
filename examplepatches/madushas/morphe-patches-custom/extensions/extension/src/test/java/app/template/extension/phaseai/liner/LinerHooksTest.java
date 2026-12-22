package app.template.extension.phaseai.liner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class LinerHooksTest {
    /** Local gates are on by default in the real settings store. */
    private static class FakeStore implements app.template.extension.phaseai.SettingStore {
        private final java.util.Map<String, Boolean> booleans = new java.util.HashMap<>();
        private final java.util.Map<String, String> strings = new java.util.HashMap<>();

        @Override public boolean getBoolean(String key, boolean fallback) {
            Boolean value = booleans.get(key);
            return value == null ? fallback : value;
        }

        @Override public void putBoolean(String key, boolean value) {
            booleans.put(key, value);
        }

        @Override public String getString(String key, String fallback) {
            String value = strings.get(key);
            return value == null ? fallback : value;
        }

        @Override public void putString(String key, String value) {
            strings.put(key, value);
        }

        @Override public void clear() {
            booleans.clear();
            strings.clear();
        }

        @Override public void putAll(java.util.Map<String, Boolean> booleanValues,
                java.util.Map<String, String> stringValues) {
        }

        @Override public void remove(String key) {
        }

        @Override public java.util.Set<String> keys() {
            return java.util.Collections.emptySet();
        }
    }

    @Before
    public void setUp() {
        app.template.extension.phaseai.PhaseAiSettings.init(new FakeStore());
        app.template.extension.phaseai.PhaseAiSettings.reset();
        LinerSettingsStatus.setInstalledForTests("telemetry", false);
        LinerSettingsStatus.setInstalledForTests("ads", false);
    }

    @Test
    public void unselectedPatchesLeaveStockBehavior() {
        assertFalse(LinerHooks.telemetryDisabled());
        assertFalse(LinerHooks.adsDisabled());
    }

    @Test
    public void selectedPatchesDefaultOnAndRespectSettingsAndPause() {
        LinerSettingsStatus.setInstalledForTests("telemetry", true);
        LinerSettingsStatus.setInstalledForTests("ads", true);
        assertTrue(LinerHooks.telemetryDisabled());
        assertTrue(LinerHooks.adsDisabled());

        app.template.extension.phaseai.PhaseAiSettings.setBoolean(
                app.template.extension.phaseai.PhaseAiSettings.ADS, false);
        assertFalse(LinerHooks.adsDisabled());
        assertTrue(LinerHooks.telemetryDisabled());

        app.template.extension.phaseai.PhaseAiSettings.setPaused(true);
        assertFalse(LinerHooks.telemetryDisabled());
        assertFalse(LinerHooks.adsDisabled());
        app.template.extension.phaseai.PhaseAiSettings.setPaused(false);
        assertTrue(LinerHooks.telemetryDisabled());
    }
}
