package app.template.extension.phaseai.deepseek;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DeepSeekHooksTest {
    @Before
    public void setUp() {
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        for (String status : new String[]{
                "knobs", "trackers", "updatePrompts", "expertVision", "accountSwitcher"}) {
            DeepSeekSettingsStatus.setInstalledForTests(status, false);
        }
        DeepSeekSettingsStatus.setInstalledForTests("updatePrompts", true);
    }

    @Test
    public void updatePromptGateIsDefaultOnAndStatusGated() {
        assertTrue(DeepSeekHooks.updatePromptsDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.DS_UPDATE_PROMPTS, false);
        assertFalse(DeepSeekHooks.updatePromptsDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.DS_UPDATE_PROMPTS, true);
        DeepSeekSettingsStatus.setInstalledForTests("updatePrompts", false);
        assertFalse(DeepSeekHooks.updatePromptsDisabled());
    }

    @Test
    public void expertAndVisionModelsRequireStatusAndOptInSetting() {
        assertTrue(DeepSeekHooks.expertOrVisionSwitchable("expert", true));
        assertFalse(DeepSeekHooks.expertOrVisionSwitchable("expert", false));
        assertFalse(DeepSeekHooks.expertOrVisionSwitchable("default", false));
        assertTrue(DeepSeekHooks.expertOrVisionSwitchable("default", true));

        DeepSeekSettingsStatus.setInstalledForTests("expertVision", true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.DS_EXPERT_VISION_MODELS, true);
        assertTrue(DeepSeekHooks.expertOrVisionSwitchable("expert", false));
        assertTrue(DeepSeekHooks.expertOrVisionSwitchable("vision", false));

        PhaseAiSettings.setPaused(true);
        assertFalse(DeepSeekHooks.expertOrVisionSwitchable("expert", false));
        PhaseAiSettings.setPaused(false);
        DeepSeekSettingsStatus.setInstalledForTests("expertVision", false);
        assertFalse(DeepSeekHooks.expertOrVisionSwitchable("expert", false));
    }

    @Test
    public void unselectedTrackerAndKnobPatchesKeepStockBehavior() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        assertFalse(DeepSeekHooks.telemetryDisabled());
        DeepSeekSettingsStatus.setInstalledForTests("knobs", false);
        PhaseAiSettings.setBoolean(PhaseAiSettings.DS_PLAIN_COPY, true);
        // applyLocalSettings is a no-op without the knob patch; at minimum it must not throw.
        DeepSeekHooks.applyLocalSettings(null);
    }

    @Test
    public void localSettingsOnlyWriteSavedKeysAndResolveLegacyOrModernSingleton() throws Exception {
        // Old APK: l(); new APK: m(). Both are static no-arg getters returning MMKV.
        assertEquals("l", DeepSeekHooks.resolveDefaultInstanceMethod(LegacyMmkv.class).getName());
        assertEquals("m", DeepSeekHooks.resolveDefaultInstanceMethod(ModernMmkv.class).getName());

        DeepSeekSettingsStatus.setInstalledForTests("knobs", true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.DS_PLAIN_COPY, false);
        FakeMmkv mmkv = new FakeMmkv();
        DeepSeekHooks.applyLocalSettings(mmkv);
        // Only the two keys backed by the one saved setting are written; untouched defaults
        // (upload size, file count, alerts, etc.) stay out of the way of server values.
        assertEquals(2, mmkv.booleans.size());
        assertEquals(Boolean.FALSE, mmkv.booleans.get("kv_settings_disable_single_dollar_latex"));
        assertEquals(Boolean.FALSE, mmkv.booleans.get("kv_settings_copy_text_without_markdown_syntax"));
        assertTrue(mmkv.ints.isEmpty());
        assertTrue(mmkv.strings.isEmpty());

        PhaseAiSettings.setBoolean(PhaseAiSettings.DS_ALERTS, false);
        DeepSeekHooks.applyLocalSettings(mmkv);
        assertTrue(mmkv.removed.contains("kv_remote_settings_alert"));
    }

    private static final class LegacyMmkv {
        public static LegacyMmkv l() { return new LegacyMmkv(); }
    }

    private static final class ModernMmkv {
        public static ModernMmkv m() { return new ModernMmkv(); }
    }

    private static final class FakeMmkv {
        final Map<String, Boolean> booleans = new HashMap<>();
        final Map<String, Integer> ints = new HashMap<>();
        final Map<String, String> strings = new HashMap<>();
        final Set<String> removed = new HashSet<>();

        public void putBoolean(String key, boolean value) { booleans.put(key, value); }
        public void putInt(String key, int value) { ints.put(key, value); }
        public void putString(String key, String value) { strings.put(key, value); }
        public void remove(String key) { removed.add(key); }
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
