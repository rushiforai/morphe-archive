package app.template.extension.phaseai.kimi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class KimiHooksTest {
    @Before
    public void setUp() {
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        for (String status : new String[]{"trackers", "gatedModels", "abFeatures",
                "debugPanels", "asrProvider"}) {
            KimiSettingsStatus.setInstalledForTests(status, false);
        }
        com.moonshot.kimichat.abconfig.b.reset();
    }

    @Test
    public void unselectedPatchesKeepStockBehaviorEvenWithSavedSettings() {
        for (String key : new String[]{
                PhaseAiSettings.KIMI_CLAW_GROUP,
                PhaseAiSettings.KIMI_PLUGINS,
                PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION,
                PhaseAiSettings.KIMI_DEBUG_PANEL,
                PhaseAiSettings.KIMI_ASR_DEBUG,
                PhaseAiSettings.KIMI_ASR_PROVIDER,
                PhaseAiSettings.GATED_MODELS,
        }) {
            PhaseAiSettings.setBoolean(key, true);
        }

        assertFalse(KimiHooks.telemetryDisabled());
        assertFalse(KimiHooks.gatedModelsShown());
        assertFalse(KimiHooks.clawGroupEnabled());
        assertFalse(KimiHooks.pluginListEnabled());
        assertFalse(KimiHooks.audioTranscriptionEnabled());
        assertFalse(KimiHooks.debugPanelEnabled());
        assertFalse(KimiHooks.asrDebugPanelEnabled());

        KimiHooks.applyAsrOverride();
        assertNull(com.moonshot.kimichat.abconfig.b.lastKey);
    }

    @Test
    public void featureTogglesDefaultOffAndRequireInstalledPatch() {
        KimiSettingsStatus.setInstalledForTests("gatedModels", true);
        KimiSettingsStatus.setInstalledForTests("abFeatures", true);
        KimiSettingsStatus.setInstalledForTests("debugPanels", true);

        assertFalse(KimiHooks.gatedModelsShown());
        assertFalse(KimiHooks.clawGroupEnabled());
        assertFalse(KimiHooks.pluginListEnabled());
        assertFalse(KimiHooks.audioTranscriptionEnabled());
        assertFalse(KimiHooks.debugPanelEnabled());
        assertFalse(KimiHooks.asrDebugPanelEnabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.GATED_MODELS, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_CLAW_GROUP, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_PLUGINS, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_DEBUG_PANEL, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_DEBUG, true);

        assertTrue(KimiHooks.gatedModelsShown());
        assertTrue(KimiHooks.clawGroupEnabled());
        assertTrue(KimiHooks.pluginListEnabled());
        assertTrue(KimiHooks.audioTranscriptionEnabled());
        assertTrue(KimiHooks.debugPanelEnabled());
        assertTrue(KimiHooks.asrDebugPanelEnabled());

        PhaseAiSettings.setPaused(true);
        assertFalse(KimiHooks.gatedModelsShown());
        assertFalse(KimiHooks.clawGroupEnabled());
        assertFalse(KimiHooks.pluginListEnabled());
        assertFalse(KimiHooks.audioTranscriptionEnabled());
        assertFalse(KimiHooks.debugPanelEnabled());
        assertFalse(KimiHooks.asrDebugPanelEnabled());
        PhaseAiSettings.setPaused(false);
    }

    @Test
    public void telemetryDefaultsOnWhenTrackersPatchInstalled() {
        KimiSettingsStatus.setInstalledForTests("trackers", true);
        assertTrue(KimiHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(KimiHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(KimiHooks.telemetryDisabled());
    }

    @Test
    public void asrOverrideWritesAliyunOnAndResetsToTencentOff() {
        KimiSettingsStatus.setInstalledForTests("asrProvider", true);
        assertEquals("0", KimiHooks.asrVendorValue(false));
        assertEquals("1", KimiHooks.asrVendorValue(true));

        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_PROVIDER, true);
        KimiHooks.applyAsrOverride();
        assertEquals("a", com.moonshot.kimichat.abconfig.b.lastMethod);
        assertEquals("asr_ali_android", com.moonshot.kimichat.abconfig.b.lastKey);
        assertEquals("1", com.moonshot.kimichat.abconfig.b.lastValue);

        com.moonshot.kimichat.abconfig.b.reset();
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_PROVIDER, false);
        KimiHooks.applyAsrOverride();
        assertEquals("a", com.moonshot.kimichat.abconfig.b.lastMethod);
        assertEquals("asr_ali_android", com.moonshot.kimichat.abconfig.b.lastKey);
        assertEquals("0", com.moonshot.kimichat.abconfig.b.lastValue);

        com.moonshot.kimichat.abconfig.b.reset();
        PhaseAiSettings.setPaused(true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_PROVIDER, true);
        KimiHooks.applyAsrOverride();
        assertEquals("0", com.moonshot.kimichat.abconfig.b.lastValue);
    }

    @Test
    public void asrSetterFallsBackToOlderMethodName() throws Exception {
        KimiHooks.invokeAsrSetter(LegacySetter.class, "1");
        assertEquals("asr_ali_android", LegacySetter.key);
        assertEquals("1", LegacySetter.value);
    }

    public static final class LegacySetter {
        static String key;
        static String value;

        public static void b(String key, String value) {
            LegacySetter.key = key;
            LegacySetter.value = value;
        }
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
