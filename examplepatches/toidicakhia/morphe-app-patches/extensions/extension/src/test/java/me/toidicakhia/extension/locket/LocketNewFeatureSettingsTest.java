package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketNewFeatureSettingsTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetSettingsState(prefs);
    }

    @AfterEach
    void tearDown() throws Exception {
        resetSettingsState(null);
    }

    @Test
    void testCustomWidgetDefaultsAndClamping() {
        assertFalse(LocketSettings.CUSTOM_WIDGET.isApplied());
        assertFalse(LocketSettings.CUSTOM_WIDGET.isActive());

        LocketSettings.markCustomWidgetPatchApplied();

        assertTrue(LocketSettings.CUSTOM_WIDGET.isApplied());
        assertTrue(LocketSettings.CUSTOM_WIDGET.isActive());
        assertFalse(LocketSettings.WIDGET_HIDE_CAPTIONS.get());
        assertTrue(LocketSettings.WIDGET_HIDE_BADGES.get());
        assertFalse(LocketSettings.WIDGET_HIDE_SENDER_AVATAR.get());
        assertFalse(LocketSettings.WIDGET_HIDE_FRAME.get());
        assertFalse(LocketSettings.WIDGET_PRIVACY_BLUR.get());
        assertEquals(70, LocketSettings.WIDGET_BLUR_STRENGTH.get());

        assertEquals(20, LocketSettings.clampWidgetBlurStrength(5));
        assertEquals(100, LocketSettings.clampWidgetBlurStrength(200));
        assertEquals(65, LocketSettings.clampWidgetBlurStrength(65));

        prefs.edit().putInt(LocketSettings.WIDGET_BLUR_STRENGTH.key(), 5).apply();
        assertEquals(20, LocketSettings.WIDGET_BLUR_STRENGTH.get());
        prefs.edit().putInt(LocketSettings.WIDGET_BLUR_STRENGTH.key(), 200).apply();
        assertEquals(100, LocketSettings.WIDGET_BLUR_STRENGTH.get());
        prefs.edit().putInt(LocketSettings.WIDGET_BLUR_STRENGTH.key(), 65).apply();
        assertEquals(65, LocketSettings.WIDGET_BLUR_STRENGTH.get());

        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        assertTrue(LocketSettings.isPaused());
        assertFalse(LocketSettings.CUSTOM_WIDGET.isActive());
    }

    @Test
    void testMotionPhotoStillOptionWinsOverVideo() {
        LocketSettings.markMotionPhotoVideoPatchApplied();
        LocketSettings.markMotionPhotoStillPatchApplied();
        try {
            assertFalse(LocketSettings.MOTION_PHOTO_STILL.get());
            assertFalse(LocketSettings.sendsMotionPhotosAsVideo());
            prefs.edit().putBoolean(LocketSettings.MOTION_PHOTO_VIDEO.key(), true).apply();
            assertTrue(LocketSettings.sendsMotionPhotosAsVideo());
            prefs.edit().putBoolean(LocketSettings.MOTION_PHOTO_STILL.key(), true).apply();
            assertFalse(LocketSettings.sendsMotionPhotosAsVideo());
        } finally {
            LocketSettings.unmarkApplied("motionPhotoVideo");
            LocketSettings.unmarkApplied("motionPhotoStill");
        }
    }

    @Test
    void testLevelLineFollowsItsSwitchAndPause() {
        assertFalse(LocketSettings.LEVEL_LINE.isActive());
        LocketSettings.markLevelLinePatchApplied();
        try {
            assertTrue(LocketSettings.LEVEL_LINE.isActive());
            prefs.edit().putBoolean(LocketSettings.LEVEL_LINE.key(), false).apply();
            assertFalse(LocketSettings.LEVEL_LINE.isActive());
            prefs.edit().putBoolean(LocketSettings.LEVEL_LINE.key(), true)
                    .putBoolean(LocketSettings.PAUSED.key(), true).apply();
            assertFalse(LocketSettings.LEVEL_LINE.isActive());
        } finally {
            LocketSettings.unmarkApplied("levelLine");
        }
    }

    @Test
    void testAvatarDraftsAndCustomCaptionsActiveGuards() {
        // Inactive when unapplied
        assertFalse(LocketSettings.FULL_RES_AVATAR.isApplied());
        assertFalse(LocketSettings.FULL_RES_AVATAR.isActive());
        assertFalse(LocketSettings.MOMENT_DRAFTS.isApplied());
        assertFalse(LocketSettings.MOMENT_DRAFTS.isActive());
        assertFalse(LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied());
        assertFalse(LocketSettings.CUSTOM_CAPTIONS_STUDIO.isActive());

        // Defaults before toggling
        assertTrue(LocketSettings.FULL_RES_AVATAR.get());
        assertTrue(LocketSettings.MOMENT_DRAFTS.get());
        assertTrue(LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get());
        assertTrue(LocketSettings.CUSTOM_CAPTIONS_STUDIO.get());
        assertEquals("", LocketSettings.CUSTOM_CAPTIONS_SPEC.get());

        // Active when applied and unpaused
        LocketSettings.markFullResAvatarPatchApplied();
        LocketSettings.markMomentDraftsPatchApplied();
        LocketSettings.markCustomCaptionsStudioPatchApplied();

        assertTrue(LocketSettings.FULL_RES_AVATAR.isApplied());
        assertTrue(LocketSettings.FULL_RES_AVATAR.isActive());
        assertTrue(LocketSettings.MOMENT_DRAFTS.isApplied());
        assertTrue(LocketSettings.MOMENT_DRAFTS.isActive());
        assertTrue(LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied());
        assertTrue(LocketSettings.CUSTOM_CAPTIONS_STUDIO.isActive());

        // Suppressed when disabled individually
        prefs.edit()
                .putBoolean(LocketSettings.FULL_RES_AVATAR.key(), false)
                .putBoolean(LocketSettings.MOMENT_DRAFTS.key(), false)
                .putBoolean(LocketSettings.MOMENT_DRAFTS_SHOW_PILL.key(), false)
                .putBoolean(LocketSettings.CUSTOM_CAPTIONS_STUDIO.key(), false)
                .putString(LocketSettings.CUSTOM_CAPTIONS_SPEC.key(), "[{\"id\":\"1\"}]")
                .apply();

        assertFalse(LocketSettings.FULL_RES_AVATAR.get());
        assertFalse(LocketSettings.FULL_RES_AVATAR.isActive());
        assertFalse(LocketSettings.MOMENT_DRAFTS.get());
        assertFalse(LocketSettings.MOMENT_DRAFTS.isActive());
        assertFalse(LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get());
        assertFalse(LocketSettings.CUSTOM_CAPTIONS_STUDIO.get());
        assertFalse(LocketSettings.CUSTOM_CAPTIONS_STUDIO.isActive());
        assertEquals("[{\"id\":\"1\"}]", LocketSettings.CUSTOM_CAPTIONS_SPEC.get());

        // Re-enable individually, then verify pause-mode suppression
        prefs.edit()
                .putBoolean(LocketSettings.FULL_RES_AVATAR.key(), true)
                .putBoolean(LocketSettings.MOMENT_DRAFTS.key(), true)
                .putBoolean(LocketSettings.CUSTOM_CAPTIONS_STUDIO.key(), true)
                .putBoolean(LocketSettings.PAUSED.key(), true)
                .apply();

        assertTrue(LocketSettings.isPaused());
        assertFalse(LocketSettings.FULL_RES_AVATAR.isActive());
        assertFalse(LocketSettings.MOMENT_DRAFTS.isActive());
        assertFalse(LocketSettings.CUSTOM_CAPTIONS_STUDIO.isActive());
    }

    @Test
    void testLogLevelAndStorageAutoDeleteDefaultsAndValidation() {
        // Defaults
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketSettings.getLogLevel());
        assertEquals(168, LocketSettings.getLogAutoDeleteHours());
        assertEquals(168, LocketSettings.getCacheAutoDeleteHours());
        assertEquals(0, LocketSettings.getDraftAutoDeleteHours());
        assertFalse(LocketSettings.isAutoCleanAppCacheEnabled());
        assertEquals(0L, LocketSettings.getLastAutoCleanupMs());

        // Log level setters & invalid fallback
        LocketSettings.setLogLevel(null, LocketLogger.LEVEL_MINIMAL);
        assertEquals(LocketLogger.LEVEL_MINIMAL, LocketSettings.getLogLevel());
        assertEquals(LocketLogger.LEVEL_MINIMAL, LocketLogger.getLevel());

        LocketSettings.setLogLevel(null, LocketLogger.LEVEL_DETAILED);
        assertEquals(LocketLogger.LEVEL_DETAILED, LocketSettings.getLogLevel());
        assertEquals(LocketLogger.LEVEL_DETAILED, LocketLogger.getLevel());

        prefs.edit().putString(LocketSettings.KEY_LOG_LEVEL, "bogus").apply();
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketSettings.getLogLevel());

        // Allowed presets for log & cache auto-delete
        int[] logCachePresets = {0, 24, 72, 168, 720};
        for (int hours : logCachePresets) {
            LocketSettings.setLogAutoDeleteHours(null, hours);
            assertEquals(hours, LocketSettings.getLogAutoDeleteHours());
            LocketSettings.setCacheAutoDeleteHours(null, hours);
            assertEquals(hours, LocketSettings.getCacheAutoDeleteHours());
        }
        // Invalid values fall back to default (168)
        LocketSettings.setLogAutoDeleteHours(null, 99);
        assertEquals(168, LocketSettings.getLogAutoDeleteHours());
        prefs.edit().putInt(LocketSettings.KEY_CACHE_AUTO_DELETE_HOURS, -5).apply();
        assertEquals(168, LocketSettings.getCacheAutoDeleteHours());

        // Allowed presets for drafts auto-delete (default 0 = Off)
        int[] draftPresets = {0, 168, 336, 720};
        for (int hours : draftPresets) {
            LocketSettings.setDraftAutoDeleteHours(null, hours);
            assertEquals(hours, LocketSettings.getDraftAutoDeleteHours());
        }
        LocketSettings.setDraftAutoDeleteHours(null, 24);
        assertEquals(0, LocketSettings.getDraftAutoDeleteHours());
        prefs.edit().putInt(LocketSettings.KEY_DRAFT_AUTO_DELETE_HOURS, 999).apply();
        assertEquals(0, LocketSettings.getDraftAutoDeleteHours());

        // Opt-in app cache & cleanup timestamp
        LocketSettings.setAutoCleanAppCacheEnabled(null, true);
        assertTrue(LocketSettings.isAutoCleanAppCacheEnabled());
        LocketSettings.setLastAutoCleanupMs(null, 123456789L);
        assertEquals(123456789L, LocketSettings.getLastAutoCleanupMs());
        LocketSettings.setLastAutoCleanupMs(null, -10L);
        assertEquals(0L, LocketSettings.getLastAutoCleanupMs());

        // Reset restores log level to normal
        LocketSettings.setLogLevel(null, LocketLogger.LEVEL_DETAILED);
        LocketSettings.resetToDefaults(null);
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketSettings.getLogLevel());
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketLogger.getLevel());
    }

    @Test
    void testTelemetryBlockedRequiresAppliedAndSpoofCoordinatesRemoveOnNaN() {
        // DISABLE_TELEMETRY defaults to true, but must not be blocked when patch is unapplied
        assertTrue(LocketSettings.DISABLE_TELEMETRY.get());
        assertFalse(LocketSettings.DISABLE_TELEMETRY.isApplied());
        assertFalse(LocketSettings.isTelemetryBlocked());

        LocketSettings.markApplied("telemetry");
        try {
            assertTrue(LocketSettings.isTelemetryBlocked());
            prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
            assertFalse(LocketSettings.isTelemetryBlocked());
            prefs.edit().putBoolean(LocketSettings.PAUSED.key(), false).apply();
        } finally {
            LocketSettings.unmarkApplied("telemetry");
        }

        LocketSettings.setSpoofCoordinates(null, 37.7749, -122.4194);
        assertTrue(LocketSettings.hasSpoofCoordinates());
        assertTrue(prefs.contains(LocketSettings.SPOOF_LATITUDE.key()));
        assertTrue(prefs.contains(LocketSettings.SPOOF_LONGITUDE.key()));

        LocketSettings.setSpoofCoordinates(null, Double.NaN, Double.NaN);
        assertFalse(LocketSettings.hasSpoofCoordinates());
        assertFalse(prefs.contains(LocketSettings.SPOOF_LATITUDE.key()));
        assertFalse(prefs.contains(LocketSettings.SPOOF_LONGITUDE.key()));
    }

    private static void resetSettingsState(SharedPreferences mockPrefs) throws Exception {
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", mockPrefs);
        LocketSettings.unmarkApplied("customWidget");
        LocketSettings.unmarkApplied("fullResAvatar");
        LocketSettings.unmarkApplied("momentDrafts");
        LocketSettings.unmarkApplied("customCaptionsStudio");
        LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
    }

    private static void setStaticField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
