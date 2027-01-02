package dev.electroundead.gboardvoice;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class VoiceSettingsBackupTest {

    @Test
    public void panelConfigRoundTripsThroughVoiceSettingsBackupJson() throws Exception {
        VoicePanelConfig cfg = VoicePanelConfig.fromPreset(VoicePanelConfig.PRESET_ONE_HAND);
        cfg.showTopBar = false;
        cfg.addAction(0, VoicePanelConfig.ACTION_LANGUAGE);

        JSONObject root = new JSONObject();
        VoiceSettingsBackup.writePanelConfig(root, cfg);

        assertTrue(root.has(VoiceSettings.KEY_PANEL_CONFIG));
        VoicePanelConfig restored = VoiceSettingsBackup.readPanelConfig(root);
        assertNotNull(restored);
        assertEquals(cfg, restored);
    }

    @Test
    public void legacyV1BackupWithoutPanelConfigReturnsNullWithoutError() throws Exception {
        JSONObject legacyRoot = new JSONObject("{\"schema\":1,\"provider\":\"gigaam_dev\"}");
        assertNull(VoiceSettingsBackup.readPanelConfig(legacyRoot));
    }

    @Test
    public void corruptedPanelConfigInBackupFallsBackToDefaultSafely() throws Exception {
        JSONObject broken = new JSONObject();
        broken.put(VoiceSettings.KEY_PANEL_CONFIG, "{broken");
        VoicePanelConfig restored = VoiceSettingsBackup.readPanelConfig(broken);
        assertEquals(VoicePanelConfig.defaultConfig(), restored);
    }

    @Test
    public void tinyAsrEnabledLangsRoundTripsThroughBackupJson() throws Exception {
        JSONObject root = new JSONObject();
        VoiceSettingsBackup.writeTinyAsrEnabledLangs(root, Arrays.asList("ru", "ky", "uz-Latn"));

        assertTrue(root.has(VoiceSettings.KEY_TINYASR_ENABLED_LANGS));
        List<String> restored = VoiceSettingsBackup.readTinyAsrEnabledLangs(root);
        assertEquals(Arrays.asList("ru", "ky", "uz-Latn"), restored);

        JSONObject legacy = new JSONObject("{\"schema\":1,\"provider\":\"tinyasr\"}");
        assertNull(VoiceSettingsBackup.readTinyAsrEnabledLangs(legacy));

        JSONObject empty = new JSONObject();
        VoiceSettingsBackup.writeTinyAsrEnabledLangs(empty, Collections.emptyList());
        assertEquals(Collections.emptyList(), VoiceSettingsBackup.readTinyAsrEnabledLangs(empty));
    }

    @Test
    public void panelConfigWithGesturesRoundTripsThroughVoiceSettingsBackupJson() throws Exception {
        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();
        cfg.gestureAreaMode = VoicePanelConfig.GEST_AREA_RECT;
        cfg.gestureRectShowBorder = true;
        cfg.gestureSwipeUp = VoicePanelConfig.GEST_TTS_SPEAK;
        cfg.gestureLongPress = VoicePanelConfig.GEST_UNDO;
        cfg.addAction(1, VoicePanelConfig.ACTION_TTS_SPEAK);

        JSONObject root = new JSONObject();
        VoiceSettingsBackup.writePanelConfig(root, cfg);

        VoicePanelConfig restored = VoiceSettingsBackup.readPanelConfig(root);
        assertNotNull(restored);
        assertEquals(cfg, restored);
    }

    @Test
    public void ttsSettingsBackupKeysMatchExpectedSchema() throws Exception {
        JSONObject root = new JSONObject();
        root.put(VoiceSettings.KEY_TTS_ENGINE, "mytts");
        root.put(VoiceSettings.KEY_TTS_VOICE, "ru-ru-x-dfc-local");
        root.put(VoiceSettings.KEY_TTS_SPEECH_RATE, 150);
        root.put(VoiceSettings.KEY_TTS_PITCH, 95);
        root.put(VoiceSettings.KEY_TTS_SMART_CLEAN, true);
        root.put(VoiceSettings.KEY_TTS_MINI_PLAYER, false);

        JSONObject parsed = new JSONObject(root.toString());
        assertEquals("mytts", parsed.getString(VoiceSettings.KEY_TTS_ENGINE));
        assertEquals("ru-ru-x-dfc-local", parsed.getString(VoiceSettings.KEY_TTS_VOICE));
        assertEquals(150, parsed.getInt(VoiceSettings.KEY_TTS_SPEECH_RATE));
        assertEquals(95, parsed.getInt(VoiceSettings.KEY_TTS_PITCH));
        assertTrue(parsed.getBoolean(VoiceSettings.KEY_TTS_SMART_CLEAN));
        assertFalse(parsed.getBoolean(VoiceSettings.KEY_TTS_MINI_PLAYER));
    }
}
