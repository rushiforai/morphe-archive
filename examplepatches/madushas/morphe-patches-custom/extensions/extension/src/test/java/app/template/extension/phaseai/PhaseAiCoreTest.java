package app.template.extension.phaseai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PhaseAiCoreTest {
    private FakeStore store;

    @Before
    public void setUp() {
        store = new FakeStore();
        PhaseAiSettings.init(store);
        PhaseAiSettings.reset();
        PhaseAiPause.resetForTests();
        PhaseAiDiagnostics.reset();
    }

    @Test
    public void hostsWithTheirOwnFabHooksDoNotInstallTheSharedController() {
        assertEquals("app.template.extension.phaseai.sider.SiderSettingsActivity",
                PhaseAiInitProvider.sharedMenuControllerTarget("ai.sider.ChatGPT.android"));
        assertEquals("app.template.extension.phaseai.wildlife.WildlifeSettingsActivity",
                PhaseAiInitProvider.sharedMenuControllerTarget(
                        "com.google.android.apps.privacy.wildlife"));
        assertEquals(null, PhaseAiInitProvider.sharedMenuControllerTarget("com.deepseek.chat"));
        assertEquals(null, PhaseAiInitProvider.sharedMenuControllerTarget("com.moonshot.kimichat"));
        assertEquals(null, PhaseAiInitProvider.sharedMenuControllerTarget("com.minimax.ai"));
    }

    @Test
    public void savedValuesSurvivePause() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.DEBUG_MENU, true);
        PhaseAiSettings.setPaused(true);

        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.DEBUG_MENU, false));
        assertFalse(PhaseAiSettings.effectiveBoolean(PhaseAiSettings.DEBUG_MENU, true));
        assertTrue(PhaseAiSettings.isPaused());

        PhaseAiSettings.setPaused(false);
        assertTrue(PhaseAiSettings.effectiveBoolean(PhaseAiSettings.DEBUG_MENU, false));
    }

    @Test
    public void resetClearsValuesAndPause() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        PhaseAiSettings.setPaused(true);

        PhaseAiSettings.reset();

        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.TELEMETRY, true));
        assertFalse(PhaseAiSettings.isPaused());
        assertTrue(store.keys().isEmpty());
    }

    @Test
    public void crashStreakAndMarkerEnableSafeMode() throws Exception {
        File dir = new File("build/tmp/phase-ai-test");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File marker = new File(dir, "phase-ai-safe-mode");
        long[] now = {0};
        PhaseAiPause.clock = () -> now[0];

        PhaseAiPause.onProcessStart(store, dir, marker);
        now[0] = 1_000;
        PhaseAiPause.onProcessStart(store, dir, marker);
        now[0] = 2_000;
        PhaseAiPause.onProcessStart(store, dir, marker);
        assertFalse(PhaseAiPause.isPaused());

        now[0] = 3_000;
        PhaseAiPause.onProcessStart(store, dir, marker);
        assertTrue(PhaseAiPause.isPaused());

        PhaseAiPause.resetForTests();
        PhaseAiSettings.setPaused(false);
        //noinspection ResultOfMethodCallIgnored
        marker.createNewFile();
        PhaseAiPause.onProcessStart(store, dir, marker);
        assertTrue(PhaseAiPause.isPaused());
    }

    @Test
    public void backupRoundTripAndAtomicRejection() {
        Map<String, Object> values = new HashMap<>();
        values.put(PhaseAiSettings.DEBUG_MENU, true);
        values.put(PhaseAiSettings.WATERMARK, false);
        values.put(PhaseAiSettings.BING_TIER, "M365Premium");
        String json = PhaseAiBackup.exportJson(values);

        assertEquals(values, PhaseAiBackup.importJson(json));
        assertTrue(json.contains(PhaseAiBackup.FORMAT));

        PhaseAiSettings.setBoolean(PhaseAiSettings.DEBUG_MENU, true);
        String duplicate = "{\"format\":\"phase-ai-settings\",\"schema\":1," +
                "\"settings\":{\"debug_menu\":true,\"debug_menu\":false}}";
        assertThrows(PhaseAiBackup.BackupException.class,
                () -> PhaseAiSettings.importValues(duplicate));
        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.DEBUG_MENU, false));

        String newer = "{\"format\":\"phase-ai-settings\",\"schema\":2,\"settings\":{}}";
        assertThrows(PhaseAiBackup.BackupException.class,
                () -> PhaseAiSettings.importValues(newer));
        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.DEBUG_MENU, false));

        String unknown = "{\"format\":\"phase-ai-settings\",\"schema\":1," +
                "\"settings\":{\"supergrok_unlocked\":true}}";
        assertThrows(PhaseAiBackup.BackupException.class,
                () -> PhaseAiSettings.importValues(unknown));
    }

    @Test
    public void wrongTypesAndEnumsAreRejectedWithoutMutation() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.DEBUG_MENU, true);
        PhaseAiSettings.setString(PhaseAiSettings.DEBUG_MENU_MODE, "ON");
        String[] invalid = {
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"debug_menu\":\"invalid\"}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"debug_menu_mode\":true}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"debug_menu_mode\":\"INVALID\"}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"bing_tier\":\"UNLIMITED\"}}",
        };
        for (String json : invalid) {
            assertThrows(PhaseAiBackup.BackupException.class,
                    () -> PhaseAiSettings.importValues(json));
            assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.DEBUG_MENU, false));
            assertEquals("ON", PhaseAiSettings.exportValues().get(PhaseAiSettings.DEBUG_MENU_MODE));
        }
    }

    @Test
    public void completeSchemaRoundTripsEveryAppSettingType() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.ADS, false);
        PhaseAiSettings.setBoolean(PhaseAiSettings.PUSH_NOTIFICATIONS, false);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_CLAW_GROUP, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION, true);
        PhaseAiSettings.setString(PhaseAiSettings.PROMOTIONS_MODE, "OFF");
        PhaseAiSettings.setInt(PhaseAiSettings.DS_UPLOAD_SIZE, 512);
        PhaseAiSettings.setInt(PhaseAiSettings.DS_FILE_COUNT, 17);
        PhaseAiSettings.setBoolean(PhaseAiSettings.CACHE_CLEANUP, true);
        PhaseAiSettings.setString(PhaseAiSettings.CACHE_CLEANUP_DAYS, "30 days");

        Map<String, Object> exported = PhaseAiSettings.exportValues();
        assertEquals(Boolean.FALSE, exported.get(PhaseAiSettings.ADS));
        assertEquals(Boolean.FALSE, exported.get(PhaseAiSettings.PUSH_NOTIFICATIONS));
        assertEquals(Boolean.TRUE, exported.get(PhaseAiSettings.KIMI_CLAW_GROUP));
        assertEquals(Boolean.TRUE, exported.get(PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION));
        assertEquals("OFF", exported.get(PhaseAiSettings.PROMOTIONS_MODE));
        assertEquals(512, exported.get(PhaseAiSettings.DS_UPLOAD_SIZE));
        assertEquals(17, exported.get(PhaseAiSettings.DS_FILE_COUNT));
        assertEquals(Boolean.TRUE, exported.get(PhaseAiSettings.CACHE_CLEANUP));
        assertEquals("30 days", exported.get(PhaseAiSettings.CACHE_CLEANUP_DAYS));

        String json = PhaseAiBackup.exportJson(exported);
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        PhaseAiSettings.importValues(json);
        assertFalse(PhaseAiSettings.savedBoolean(PhaseAiSettings.ADS, true));
        assertFalse(PhaseAiSettings.savedBoolean(PhaseAiSettings.PUSH_NOTIFICATIONS, true));
        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.KIMI_CLAW_GROUP, false));
        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION, false));
        assertEquals("OFF", PhaseAiSettings.exportValues().get(PhaseAiSettings.PROMOTIONS_MODE));
        assertEquals(512, PhaseAiSettings.savedInt(PhaseAiSettings.DS_UPLOAD_SIZE, 0));
        assertEquals(17, PhaseAiSettings.savedInt(PhaseAiSettings.DS_FILE_COUNT, 0));
        assertTrue(PhaseAiSettings.savedBoolean(PhaseAiSettings.CACHE_CLEANUP, false));
        assertEquals("30 days", PhaseAiSettings.exportValues().get(PhaseAiSettings.CACHE_CLEANUP_DAYS));
    }

    @Test
    public void invalidNewSettingTypesAreRejectedWithoutMutation() {
        PhaseAiSettings.setInt(PhaseAiSettings.DS_UPLOAD_SIZE, 2048);
        String[] invalid = {
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"cache_cleanup_days\":\"forever\"}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"ds_upload_size\":\"512\"}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"ds_file_count\":0}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{\"kimi_claw_group\":\"true\"}}",
        };
        for (String json : invalid) {
            assertThrows(json, PhaseAiBackup.BackupException.class,
                    () -> PhaseAiSettings.importValues(json));
            assertEquals(2048, PhaseAiSettings.savedInt(PhaseAiSettings.DS_UPLOAD_SIZE, 0));
        }
    }

    @Test
    public void storeFailureRollsBackEveryImportedValue() {
        FailingStore failing = new FailingStore();
        PhaseAiSettings.init(failing);
        PhaseAiSettings.setBoolean(PhaseAiSettings.DEBUG_MENU, false);
        PhaseAiSettings.setString(PhaseAiSettings.DEBUG_MENU_MODE, "AUTO");
        String valid = "{\"format\":\"phase-ai-settings\",\"schema\":1," +
                "\"settings\":{\"debug_menu\":true,\"debug_menu_mode\":\"OFF\"}}";

        assertThrows(PhaseAiBackup.BackupException.class,
                () -> PhaseAiSettings.importValues(valid));

        assertFalse(PhaseAiSettings.savedBoolean(PhaseAiSettings.DEBUG_MENU, true));
        assertEquals("AUTO", PhaseAiSettings.exportValues().get(PhaseAiSettings.DEBUG_MENU_MODE));
    }

    @Test
    public void strictJsonRejectsTrailingAndNonstandardDocuments() {
        String valid = "{\"format\":\"phase-ai-settings\",\"schema\":1,\"settings\":{}}";
        String[] invalid = {
                valid + " trailing",
                valid + valid,
                "{'format':'phase-ai-settings','schema':1,'settings':{}}",
                "{format:\"phase-ai-settings\",schema:1,settings:{}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":\"1\",\"settings\":{}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1.0,\"settings\":{}}",
                "{\"format\":\"phase-ai-settings\",\"schema\":1," +
                        "\"settings\":{'debug_menu':true,'debug_menu':false}}",
        };
        for (String json : invalid) {
            assertThrows(json, PhaseAiBackup.BackupException.class,
                    () -> PhaseAiBackup.importJson(json));
        }
    }

    @Test
    public void recoveryResetRemovesMarkerAndCrashRecords() throws Exception {
        File dir = new File("build/tmp/phase-ai-test");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File marker = new File(dir, "phase-ai-safe-mode");
        File start = new File(dir, "phase-ai-start");
        File streak = new File(dir, "phase-ai-start-crashes");
        //noinspection ResultOfMethodCallIgnored
        marker.createNewFile();
        //noinspection ResultOfMethodCallIgnored
        start.createNewFile();
        //noinspection ResultOfMethodCallIgnored
        streak.createNewFile();
        PhaseAiSettings.setPaused(true);

        assertTrue(PhaseAiPause.resetRecovery(store, dir, marker));

        assertFalse(marker.exists());
        assertFalse(start.exists());
        assertFalse(streak.exists());
        assertFalse(PhaseAiSettings.isPaused());
        assertTrue(store.keys().isEmpty());
    }

    @Test
    public void diagnosticsAreBoundedAndResettable() {
        PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.FLAG_READER);
        PhaseAiDiagnostics.suppressed(PhaseAiDiagnostics.Counter.FLAG_READER);
        PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.TELEMETRY);

        Map<PhaseAiDiagnostics.Counter, long[]> snapshot = PhaseAiDiagnostics.snapshot();
        assertEquals(1L, snapshot.get(PhaseAiDiagnostics.Counter.FLAG_READER)[0]);
        assertEquals(1L, snapshot.get(PhaseAiDiagnostics.Counter.FLAG_READER)[1]);
        assertEquals(1L, snapshot.get(PhaseAiDiagnostics.Counter.TELEMETRY)[2]);
        assertThrows(IllegalArgumentException.class,
                () -> PhaseAiDiagnostics.invoked(null));

        PhaseAiDiagnostics.reset();
        assertTrue(PhaseAiDiagnostics.snapshot().isEmpty());
    }

    private static class FakeStore implements SettingStore {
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

    private static final class FailingStore extends FakeStore {
        private boolean fail = true;

        @Override public void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues) {
            super.putAll(booleanValues, stringValues);
            if (fail) {
                fail = false;
                throw new IllegalStateException("Simulated store failure after writes");
            }
        }
    }
}
