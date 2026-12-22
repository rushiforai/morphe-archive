package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;

class TdtuExtensionHooksTest {

    private static class BaseChannelDetails {
        @SuppressWarnings("unused")
        private String name;
        @SuppressWarnings("unused")
        private String description;

        BaseChannelDetails(String name, String description) {
            this.name = name;
            this.description = description;
        }

        String getName() {
            return name;
        }

        String getDescription() {
            return description;
        }
    }

    private static final class SubChannelDetails extends BaseChannelDetails {
        SubChannelDetails(String name, String description) {
            super(name, description);
        }
    }

    private static final class FinalFieldChannelDetails {
        public final String name;
        public final String description;

        FinalFieldChannelDetails(String name, String description) {
            this.name = name;
            this.description = description;
        }
    }

    private static final class MalformedDetails {
        @SuppressWarnings("unused")
        private final int name = 42;
        @SuppressWarnings("unused")
        private final Object description = new Object();
    }

    @BeforeEach
    void setUp() {
        TdtuRuntimeConfig.resetDefaults();
        TdtuM3eSession.resetForTest();
    }

    @AfterEach
    void tearDown() {
        TdtuM3eSession.resetForTest();
        TdtuRuntimeConfig.resetDefaults();
    }

    @Test
    void runtimeConfigDefaultsAndReset() {
        assertDoesNotThrow(TdtuRuntimeConfig::init);
        assertFalse(TdtuRuntimeConfig.keepScreenOn);
        assertFalse(TdtuRuntimeConfig.disableUpdatePrompts);
        assertEquals("TDTU Notifications", TdtuRuntimeConfig.notificationChannelName);
        assertEquals("Notifications from TDTU Student", TdtuRuntimeConfig.notificationChannelDescription);
        assertFalse(TdtuRuntimeConfig.settingsMenuEnabled);
        assertFalse(TdtuRuntimeConfig.m3eUiEnabled);
        assertFalse(TdtuRuntimeConfig.lastSystemNight);

        TdtuRuntimeConfig.keepScreenOn = true;
        TdtuRuntimeConfig.disableUpdatePrompts = true;
        TdtuRuntimeConfig.notificationChannelName = "Custom";
        TdtuRuntimeConfig.notificationChannelDescription = "Custom Desc";
        TdtuRuntimeConfig.settingsMenuEnabled = true;
        TdtuRuntimeConfig.m3eUiEnabled = true;
        TdtuRuntimeConfig.lastSystemNight = true;

        TdtuRuntimeConfig.resetDefaults();

        assertFalse(TdtuRuntimeConfig.keepScreenOn);
        assertFalse(TdtuRuntimeConfig.disableUpdatePrompts);
        assertEquals("TDTU Notifications", TdtuRuntimeConfig.notificationChannelName);
        assertEquals("Notifications from TDTU Student", TdtuRuntimeConfig.notificationChannelDescription);
        assertFalse(TdtuRuntimeConfig.settingsMenuEnabled);
        assertFalse(TdtuRuntimeConfig.m3eUiEnabled);
        assertFalse(TdtuRuntimeConfig.lastSystemNight);
    }

    @Test
    void runtimeConfigIsSystemNightFallsBackOnNullContext() {
        TdtuRuntimeConfig.lastSystemNight = false;
        assertFalse(TdtuRuntimeConfig.isSystemNight(null));

        TdtuRuntimeConfig.lastSystemNight = true;
        assertTrue(TdtuRuntimeConfig.isSystemNight(null));
    }

    @Test
    void prefsHookHandlesNullAndPrefixFiltering() {
        assertDoesNotThrow(() -> TdtuPrefsHook.onGetAll("flutter.", null));
        assertDoesNotThrow(() -> TdtuPrefsHook.onSetString(null, null));
        assertDoesNotThrow(() -> TdtuPrefsHook.onSetString("flutter.other", "val"));
        assertDoesNotThrow(() -> TdtuPrefsHook.onSetString("flutter.token", ""));

        TdtuRuntimeConfig.disableUpdatePrompts = true;
        TdtuRuntimeConfig.m3eUiEnabled = true;
        TdtuM3eSession.initForTest("jwt-test-token", "device-123", "52100001", "Student", "s@tdtu.edu.vn");

        HashMap<String, Object> unrelatedPrefix = new HashMap<>();
        TdtuPrefsHook.onGetAll("other.", unrelatedPrefix);
        assertTrue(unrelatedPrefix.isEmpty());

        for (String prefix : new String[]{null, "", "flu", "flutter."}) {
            HashMap<String, Object> map = new HashMap<>();
            TdtuPrefsHook.onGetAll(prefix, map);
            assertEquals("99.99.99", map.get("flutter.userIgnoredVersion"));
            assertEquals("2099-01-01T00:00:00.000Z", map.get("flutter.lastTimeAlerted"));
            assertEquals("jwt-test-token", map.get("flutter.token"));
            assertEquals("jwt-test-token", map.get("flutter.id_token"));
            assertEquals("jwt-test-token", map.get("flutter.Token"));
            assertEquals("device-123", map.get("flutter.DeviceID"));
            assertEquals("device-123", map.get("flutter.deviceid"));
            assertEquals("52100001", map.get("flutter.username"));
        }

        // Specific prefix injects ONLY matching key(s)
        HashMap<String, Object> updatePrefix = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.userIgnored", updatePrefix);
        assertEquals("99.99.99", updatePrefix.get("flutter.userIgnoredVersion"));
        assertFalse(updatePrefix.containsKey("flutter.lastTimeAlerted"));
        assertFalse(updatePrefix.containsKey("flutter.token"));

        // Existing non-null token values are preserved during M3E auth overlay
        HashMap<String, Object> existingToken = new HashMap<>();
        existingToken.put("flutter.token", "flutter-existing-token");
        TdtuPrefsHook.onGetAll("flutter.", existingToken);
        assertEquals("flutter-existing-token", existingToken.get("flutter.token"));

        // onSetString mirrors external token & device ID writes to M3E session
        TdtuPrefsHook.onSetString("flutter.token", "updated-token");
        assertEquals("updated-token", TdtuM3eSession.getToken());
        TdtuPrefsHook.onSetString("flutter.DeviceID", "updated-device");
        assertEquals("updated-device", TdtuM3eSession.getDeviceId());
        TdtuPrefsHook.onSetString("flutter.token", "");
        assertFalse(TdtuM3eSession.isLoggedInFast());
    }

    @Test
    void prefsHookOverlayUsesSnapshotWithoutLeakingFallbackDeviceId() {
        TdtuRuntimeConfig.m3eUiEnabled = true;

        // Logged out snapshot returns null and overlays nothing
        HashMap<String, Object> loggedOutMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", loggedOutMap);
        assertTrue(loggedOutMap.isEmpty());

        // Blank stored deviceId must not leak fallback ANDROID_ID hash into Flutter prefs
        TdtuM3eSession.initForTest("  jwt-snapshot-token  ", "   ", "  52100009  ", "Snapshot User", "s@tdtu.edu.vn");
        TdtuM3eSession.AuthOverlaySnapshot snapshot = TdtuM3eSession.getAuthOverlaySnapshot();
        assertEquals("jwt-snapshot-token", snapshot.token);
        assertEquals("52100009", snapshot.username);
        assertNull(snapshot.deviceId);

        HashMap<String, Object> map = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", map);
        assertEquals("jwt-snapshot-token", map.get("flutter.token"));
        assertEquals("jwt-snapshot-token", map.get("flutter.id_token"));
        assertEquals("jwt-snapshot-token", map.get("flutter.Token"));
        assertEquals("52100009", map.get("flutter.username"));
        assertFalse(map.containsKey("flutter.DeviceID"));
        assertFalse(map.containsKey("flutter.deviceid"));
    }

    @Test
    void notificationHookSanitizesPlaceholderStringsAcrossHierarchy() {
        assertDoesNotThrow(() -> TdtuNotificationHook.sanitizeChannelDetails(null));

        SubChannelDetails placeholder = new SubChannelDetails("  Your Channel Name ", "your channel description");
        TdtuNotificationHook.sanitizeChannelDetails(placeholder);
        assertEquals("TDTU Notifications", placeholder.getName());
        assertEquals("Notifications from TDTU Student", placeholder.getDescription());

        FinalFieldChannelDetails finalPlaceholder =
                new FinalFieldChannelDetails("your channel name", "YOUR CHANNEL DESCRIPTION");
        TdtuNotificationHook.sanitizeChannelDetails(finalPlaceholder);
        assertEquals("TDTU Notifications", finalPlaceholder.name);
        assertEquals("Notifications from TDTU Student", finalPlaceholder.description);

        BaseChannelDetails custom = new BaseChannelDetails("Exam Alerts", "Important exam schedule");
        TdtuNotificationHook.sanitizeChannelDetails(custom);
        assertEquals("Exam Alerts", custom.getName());
        assertEquals("Important exam schedule", custom.getDescription());

        TdtuRuntimeConfig.notificationChannelName = "";
        TdtuRuntimeConfig.notificationChannelDescription = "";
        BaseChannelDetails emptyReplacement = new BaseChannelDetails("your channel name", "your channel description");
        TdtuNotificationHook.sanitizeChannelDetails(emptyReplacement);
        assertEquals("your channel name", emptyReplacement.getName());
        assertEquals("your channel description", emptyReplacement.getDescription());

        assertDoesNotThrow(() -> TdtuNotificationHook.sanitizeChannelDetails(new MalformedDetails()));
        assertDoesNotThrow(() -> TdtuNotificationHook.sanitizeChannelDetails("not-a-details-object"));
    }

    @Test
    void windowHookIsNullSafeAndTracksAppliedM3eBars() {
        TdtuWindowHook.resetForTest();
        assertFalse(TdtuWindowHook.isM3eBarsAppliedForTest());
        TdtuWindowHook.markM3eBarsApplied();
        assertTrue(TdtuWindowHook.isM3eBarsAppliedForTest());
        TdtuWindowHook.resetForTest();
        assertFalse(TdtuWindowHook.isM3eBarsAppliedForTest());

        TdtuRuntimeConfig.lastSystemNight = false;
        assertDoesNotThrow(() -> TdtuWindowHook.onCreateStart(null));
        assertFalse(TdtuRuntimeConfig.lastSystemNight);
        TdtuRuntimeConfig.lastSystemNight = true;
        assertDoesNotThrow(() -> TdtuWindowHook.onCreateStart(null));
        assertTrue(TdtuRuntimeConfig.lastSystemNight);
        assertDoesNotThrow(() -> TdtuWindowHook.applyOnCreate(null));
        assertDoesNotThrow(() -> TdtuWindowHook.applyOnResume(null));
        assertDoesNotThrow(() -> TdtuWindowHook.applyWindowPreferences(null));
        assertDoesNotThrow(() -> TdtuWindowHook.onSystemUiOverlayStyleApplied(null));
    }
}
