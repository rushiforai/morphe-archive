package app.template.extension.phaseai.pixelstudio;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

public class PixelStudioHooksTest {
    private final FakeStore store = new FakeStore();

    @Before
    public void setUp() {
        PhaseAiSettings.init(store);
        PhaseAiSettings.reset();
        PixelStudioSettingsStatus.setInstalledForTests("telemetry", false);
    }

    @Test
    public void telemetryGateRequiresPatchStatusSettingAndUnpaused() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        assertFalse(PixelStudioHooks.telemetryDisabled());

        PixelStudioSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(PixelStudioHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(PixelStudioHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(PixelStudioHooks.telemetryDisabled());
    }

    private static final class FakeStore implements SettingStore {
        private final Map<String, Boolean> booleans = new HashMap<>();
        private final Map<String, String> strings = new HashMap<>();

        @Override public boolean getBoolean(String key, boolean fallback) {
            return booleans.getOrDefault(key, fallback);
        }

        @Override public String getString(String key, String fallback) {
            return strings.getOrDefault(key, fallback);
        }

        @Override public void putBoolean(String key, boolean value) {
            booleans.put(key, value);
        }

        @Override public void putString(String key, String value) {
            strings.put(key, value);
        }

        @Override public void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues) {
            booleans.putAll(booleanValues);
            strings.putAll(stringValues);
        }

        @Override public void remove(String key) {
            booleans.remove(key);
            strings.remove(key);
        }

        @Override public Set<String> keys() {
            Set<String> keys = new HashSet<>(booleans.keySet());
            keys.addAll(strings.keySet());
            return keys;
        }

        @Override public void clear() {
            booleans.clear();
            strings.clear();
        }
    }
}
