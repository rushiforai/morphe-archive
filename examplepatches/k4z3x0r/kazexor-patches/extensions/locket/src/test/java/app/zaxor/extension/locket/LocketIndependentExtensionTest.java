/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketIndependentExtensionTest.java
// Java / JUnit 4 / Verification suite for independent KazeXor Locket 2.6.0 extension

package app.zaxor.extension.locket;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LocketIndependentExtensionTest {

    @Before
    public void setUp() {
        LocketSettings.resetAllForTests();
    }

    @Test
    public void selectedMarkersAndStaticChangesDoNotInflateLiveControls() {
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            assertFalse(LocketSettings.hasLiveControl(feature));
            LocketSettings.markApplied(feature.id);
            LocketSettings.setEnabled(feature, true);
        }
        assertFalse(LocketSettings.hasLiveControl(null));
        for (LocketPatchFeature restored : new LocketPatchFeature[] {
                LocketPatchFeature.GHOST_MODE, LocketPatchFeature.CHAT_PEEK,
                LocketPatchFeature.AUTO_SAVE, LocketPatchFeature.PRIVATE_UPLOAD, LocketPatchFeature.APP_LOCK}) {
            assertTrue(LocketSettings.hasLiveControl(restored));
            assertFalse(restored.defaultEnabled);
        }
        assertFalse(LocketSettings.hasLiveControl(LocketPatchFeature.TLS_INTEGRITY));
        assertTrue(LocketSettings.hasLiveControl(LocketPatchFeature.GALLERY_IMPORT));
        assertFalse(LocketSettings.hasLiveControl(LocketPatchFeature.MULTI_WINDOW));
        assertTrue(LocketSettings.hasLiveControl(LocketPatchFeature.FLAG_LAB));
        assertTrue(LocketSettings.hasLiveControl(LocketPatchFeature.VOLUME_TIMER));
        assertTrue(LocketSettings.hasLiveControl(LocketPatchFeature.WIDGET_PRIVACY));
        assertTrue(LocketSettings.hasLiveControl(LocketPatchFeature.GRID_HORIZON));
        assertEquals(150, LocketSettings.appliedCount());
        assertFalse(LocketSettings.isActiveById("lk_kx_screenshot_pii"));
        assertFalse(LocketSettings.isActiveById("lk_kx_torch_mic"));
        assertTrue(LocketSettings.isActiveById(LocketPatchFeature.GALLERY_IMPORT.id));
        assertEquals(143, LocketSettings.liveControlCount());
        assertEquals(143, LocketSettings.activeCount());
        LocketSettings.setMasterPaused(true);
        assertTrue(LocketSettings.isActive(LocketPatchFeature.APP_LOCK));
        assertEquals(1, LocketSettings.activeCount());
        assertEquals(143, LocketSettings.liveControlCount());
    }

    @Test
    public void captionActionsRespectSelectionSwitchesAndPause() {
        LocketPatchFeature captions = LocketPatchFeature.CAPTION_PACKS;
        LocketPatchFeature stamps = LocketPatchFeature.TIMESTAMPS_COPY;
        LocketSettings.setEnabled(stamps, true);
        assertEquals(0, LocketStudioSheets.captionItems(false, "12:34:56").length);
        LocketSettings.markApplied(stamps.id);
        String[] onlyStamp = LocketStudioSheets.captionItems(false, "12:34:56");
        assertEquals(1, onlyStamp.length);
        assertEquals("◷ 12:34:56", onlyStamp[0]);
        LocketSettings.markApplied(captions.id);
        LocketSettings.setEnabled(captions, true);
        int combined = LocketStudioSheets.captionItems(true, "12:34:56").length;
        assertTrue(combined > 1);
        LocketSettings.setEnabled(stamps, false);
        assertEquals(combined - 1, LocketStudioSheets.captionItems(true, "12:34:56").length);
        LocketSettings.setMasterPaused(true);
        assertEquals(0, LocketStudioSheets.captionItems(true, "12:34:56").length);
    }

    @Test
    public void privateUploadOnlyRewritesTheSendWhileOn() {
        java.util.List<String> friends = java.util.Arrays.asList("a");
        Object group = new Object();
        LocketSettings.markApplied(LocketPatchFeature.PRIVATE_UPLOAD.id);
        assertFalse(LocketHooks.privateUploadSelfOnly(false));
        assertTrue(LocketHooks.privateUploadAllSelected(true));
        assertEquals(friends, LocketHooks.privateUploadRecipients(friends));
        assertEquals(group, LocketHooks.privateUploadGroup(group));
        LocketSettings.setEnabled(LocketPatchFeature.PRIVATE_UPLOAD, true);
        assertTrue(LocketHooks.privateUploadSelfOnly(false));
        assertFalse(LocketHooks.privateUploadAllSelected(true));
        assertTrue(LocketHooks.privateUploadRecipients(friends).isEmpty());
        assertEquals(null, LocketHooks.privateUploadGroup(group));
    }

    @Test
    public void startupAndCaptionHooksFollowTheirSwitches() {
        java.time.Instant noon = java.time.Instant.parse("2026-01-01T12:00:00Z");
        LocketPatchFeature[] used = {LocketPatchFeature.DEFAULT_BACK_CAMERA, LocketPatchFeature.TIME_OFFSET,
                LocketPatchFeature.WEATHER_LOCATION};
        for (LocketPatchFeature feature : used) LocketSettings.markApplied(feature.id);
        assertTrue(LocketHooks.openToSelfie(true));
        assertEquals(noon, LocketHooks.captionInstant(noon));
        assertEquals(1.5, LocketHooks.captionLatitude(1.5), 0);
        for (LocketPatchFeature feature : used) LocketSettings.setEnabled(feature, true);
        assertFalse(LocketHooks.openToSelfie(true));
        assertEquals(Boolean.FALSE, LocketHooks.startupSelfie(Boolean.TRUE));
        assertTrue(LocketSettings.setTimeShiftMinutes("-90"));
        assertEquals(noon.minusSeconds(5400), LocketHooks.captionInstant(noon));
        assertFalse(LocketSettings.setTimeShiftMinutes("soon"));
        assertEquals(1.5, LocketHooks.captionLatitude(1.5), 0);
        assertFalse(LocketSettings.setWeatherLocation("91,0"));
        assertTrue(LocketSettings.setWeatherLocation("21.5, 105.25"));
        assertEquals(21.5, LocketHooks.captionLatitude(1.5), 0);
        assertEquals(105.25, LocketHooks.captionLongitude(1.5), 0);
        assertEquals("10:00", LocketHooks.timeCaption("10:00"));
    }

    @Test
    public void eachFailedSendIsReportedOnce() {
        assertTrue(LocketSettings.firstFailureReport("a"));
        assertFalse(LocketSettings.firstFailureReport("a"));
        for (int i = 0; i < 500; i++) assertTrue(LocketSettings.firstFailureReport("send-" + i));
        assertFalse(LocketSettings.firstFailureReport("send-499"));
    }

    @Test
    public void motionStillDefaultsOffAndPersists() {
        assertFalse(LocketSettings.isMotionPhotoStill());
        LocketSettings.setMotionPhotoStill(true);
        assertTrue(LocketSettings.isMotionPhotoStill());
    }

    @Test
    public void accentAndStreakStayStockUntilSet() {
        for (LocketPatchFeature feature : new LocketPatchFeature[] {
                LocketPatchFeature.GOLD_ACCENT, LocketPatchFeature.STREAK_DISPLAY}) {
            LocketSettings.markApplied(feature.id);
            LocketSettings.setEnabled(feature, true);
        }
        assertEquals(0xFFFFD566L, LocketHooks.accentColour(0xFFFFD566L));
        assertEquals(7, LocketHooks.streakCount(7));
        assertFalse(LocketSettings.setAccentColour("blue"));
        assertTrue(LocketSettings.setAccentColour("#38BDF8"));
        assertEquals(0xFF38BDF8L, LocketHooks.accentColour(0xFFFFD566L));
        assertEquals(0xFF000000L, LocketHooks.accentColour(0xFF000000L));
        assertFalse(LocketSettings.setStreakDisplay("-1"));
        assertTrue(LocketSettings.setStreakDisplay("100"));
        assertEquals(100, LocketHooks.streakCount(7));
    }

    @Test
    public void tuningRequiresAtLeastOneInstalledConsumer() {
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            LocketSettings.resetAllForTests();
            assertFalse(LocketSettings.hasProTuning());
            LocketSettings.markApplied(feature.id);
            boolean supported = feature == LocketPatchFeature.HQ_MEDIA
                    || feature == LocketPatchFeature.WIDGET_BATTERY
                    || feature == LocketPatchFeature.CUSTOM_FONT
                    || feature == LocketPatchFeature.REFRESH_AWAKE
                    || feature == LocketPatchFeature.FRIEND_DND;
            assertEquals(feature.id, supported, LocketSettings.hasProTuning());
        }
    }

    @Test
    public void floatingPillDefaultsStrictlyFalse() {
        assertFalse(LocketSettings.isFloatingPillEnabled());
        LocketSettings.setFloatingPillEnabled(true);
        assertTrue(LocketSettings.isFloatingPillEnabled());
    }

    @Test
    public void strictIsAppliedGatingWorks() {
        assertFalse(LocketSettings.isApplied(LocketPatchFeature.AD_SHIELD));
        assertFalse(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));
        LocketSettings.markApplied(LocketPatchFeature.AD_SHIELD.id);
        assertTrue(LocketSettings.isApplied(LocketPatchFeature.AD_SHIELD));
        assertFalse(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));
        LocketSettings.setEnabled(LocketPatchFeature.AD_SHIELD, true);
        assertTrue(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));

        LocketSettings.setMasterPaused(true);
        assertFalse(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));
    }

    @Test
    public void featureIdsAndLocalizedStringsArePresent() {
        assertEquals(150, LocketPatchFeature.values().length);
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            assertTrue(f.id.startsWith("lk_kx_"));
            assertNotNull(LocketPatchFeature.fromId(f.id));
            assertFalse(f.getTitle().trim().isEmpty());
            assertFalse(f.getDescription().trim().isEmpty());
        }
    }

    @Test
    public void profileJsonRoundTripPreservesSettings() {
        LocketSettings.markApplied(LocketPatchFeature.HQ_MEDIA.id);
        LocketSettings.setJpegQualityPct(95);
        LocketSettings.setAccentHex("#00E5FF");
        LocketSettings.setPreferredRefreshHz(90);

        String json = LocketSettings.exportProfileJson();
        LocketSettings.resetAllForTests();
        LocketSettings.markApplied(LocketPatchFeature.HQ_MEDIA.id);

        assertTrue(LocketSettings.importProfileJson(json));
        assertEquals(95, LocketSettings.getJpegQualityPct());
        assertEquals("#00E5FF", LocketSettings.getAccentHex());
        assertEquals(90, LocketSettings.getPreferredRefreshHz());
    }

    @Test
    public void jpegExifScrubberStripsApp1SegmentLosslessly() {
        byte[] sample = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 'E', 'x', 'i', 'f',
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x11, 0x22,
                (byte) 0xFF, (byte) 0xD9
        };
        byte[] cleaned = LocketCameraStudioEngine.stripJpegMetadata(sample);
        assertEquals(10, cleaned.length);
        assertEquals((byte) 0xFF, cleaned[0]);
        assertEquals((byte) 0xD8, cleaned[1]);
        assertEquals((byte) 0xFF, cleaned[2]);
        assertEquals((byte) 0xDA, cleaned[3]);
    }

    @Test public void scrubberRejectsBrokenHeadersAndDoesNotRetryPartialWrites() {
        byte[] photo = {-1,-40, -1,-31,0,3,7, -1,-19,0,3,9, -1,-2,0,3,11,
                -1,-30,0,3,12, -1,-38,0,4,1,2, 9,-1,0,8,-1,-39};
        byte[] expected = {-1,-40, -1,-30,0,3,12, -1,-38,0,4,1,2, 9,-1,0,8,-1,-39};
        org.junit.Assert.assertArrayEquals(expected, LocketCameraStudioEngine.stripJpegMetadata(photo));
        for (int size = 0; size < photo.length; size++) {
            assertTrue(LocketCameraStudioEngine.stripJpegMetadata(java.util.Arrays.copyOf(photo, size)) == null);
        }
        LocketCameraStudioEngine.PrivateJpeg sink = new LocketCameraStudioEngine.PrivateJpeg();
        sink.write(photo, 0, photo.length);
        final int[] writes = {0};
        assertFalse(sink.deliver(new java.io.OutputStream() {
            @Override public void write(int value) throws java.io.IOException {
                if (++writes[0] == 3) throw new java.io.IOException("full");
            }
        }));
        assertEquals(3, writes[0]);
        photo[4] = 127;
        assertTrue(LocketCameraStudioEngine.stripJpegMetadata(photo) == null);
    }

    @Test
    public void zoomStopsAndReactionsParsersHandleDefaultsAndCustomValues() {
        List<Float> stops = LocketCameraStudioEngine.parseZoomStops("0.5x, 1, 2.5, 5x");
        assertEquals(4, stops.size());
        assertEquals(0.5f, stops.get(0), 0.001f);
        assertEquals(2.5f, stops.get(2), 0.001f);

        List<String> reactions = LocketCameraStudioEngine.parseQuickReactions("🔥,💯,✨");
        assertEquals(3, reactions.size());
        assertEquals("💯", reactions.get(1));
    }

    @Test
    public void uiFlagsRespectSelectionPauseAndStockFallback() {
        java.util.Set<String> keys = new java.util.HashSet<>();
        for (LocketSettings.UiFlag flag : LocketSettings.UiFlag.values()) {
            assertTrue(keys.add(flag.key));
            assertTrue(LocketSettings.supportsUiFlag(flag.key));
        }
        assertEquals(26, keys.size());
        assertEquals(9, LocketSettings.UiFlag.group(false).length);
        assertEquals(17, LocketSettings.UiFlag.group(true).length);
        assertFalse(LocketSettings.supportsUiFlag("gold"));
        String key = "android_camera_quality_setting_enabled";
        LocketSettings.setRemoteFlagOverride(key, "true");
        LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, true);
        assertEquals("false", LocketHooks.resolveUiFlag(key, "false"));
        LocketSettings.markApplied(LocketPatchFeature.FLAG_LAB.id);
        assertEquals("true", LocketHooks.resolveUiFlag(key, null));
        LocketSettings.setMasterPaused(true);
        assertEquals("false", LocketHooks.resolveUiFlag(key, "false"));
        LocketSettings.setMasterPaused(false);
        LocketSettings.setRemoteFlagOverride("feature_gates", "true");
        assertEquals("original", LocketHooks.resolveUiFlag("feature_gates", "original"));
        LocketSettings.setRemoteFlagOverride(key, "invalid");
        assertEquals("false", LocketHooks.resolveUiFlag(key, "false"));
        LocketSettings.setRemoteFlagOverride(key, null);
        assertEquals(null, LocketHooks.resolveUiFlag(key, null));
    }

    @Test
    public void hooksRespectQuietHoursAndIgnoreDisconnectedOverrides() {
        LocketSettings.setDndWindow(23, 7);
        assertTrue(LocketHooks.isWithinQuietHours(23));
        assertTrue(LocketHooks.isWithinQuietHours(3));
        assertFalse(LocketHooks.isWithinQuietHours(12));

        LocketSettings.markApplied(LocketPatchFeature.FLAG_LAB.id);
        LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, true);
        LocketSettings.setRemoteFlagOverride("custom_flag", "true");
        assertEquals("true", LocketSettings.getRemoteFlagOverrides().get("custom_flag"));
        assertFalse(LocketHooks.overrideRemoteBoolean("custom_flag", false));
        assertTrue(LocketHooks.overrideRemoteBoolean("custom_flag", true));
    }

    @Test public void profileRestoresQuietHoursAndSupportedFlagsWithoutPin() {
        for (LocketPatchFeature f : LocketPatchFeature.values()) LocketSettings.markApplied(f.id);
        String key = LocketSettings.UiFlag.values()[0].key;
        LocketSettings.setRemoteFlagOverride(key, "false");
        LocketSettings.setRemoteFlagOverride("unknown_flag", "true");
        LocketSettings.setDndWindow(21, 5);
        LocketSettings.setString("lk_kx_lock_pin", "482971");
        String json = LocketSettings.exportProfileJson();
        assertFalse(json.contains("482971"));
        assertFalse(json.contains("unknown_flag"));
        LocketSettings.resetAllForTests();
        for (LocketPatchFeature f : LocketPatchFeature.values()) LocketSettings.markApplied(f.id);
        assertTrue(LocketSettings.importProfileJson(json));
        assertEquals(21, LocketSettings.getDndStartHour());
        assertEquals(5, LocketSettings.getDndEndHour());
        assertEquals("false", LocketSettings.getRemoteFlagOverrides().get(key));
    }

    @Test public void badProfileCannotTurnOffExistingControls() {
        LocketPatchFeature f = LocketPatchFeature.GRID_HORIZON;
        LocketSettings.markApplied(f.id);
        LocketSettings.setEnabled(f, true);
        LocketSettings.setFloatingPillEnabled(true);
        for (String raw : new String[]{
                "{'app':'other','floating_pill':false}",
                "{'schema':'unknown','floating_pill':false}",
                "{'floating_pill':false,'features':{'"+f.id+"':null}}",
                "{'floating_pill':false,'dnd_start_hour':99,'dnd_end_hour':5}",
                "{'floating_pill':false,'refresh_hz':'invalid'}"}) {
            assertFalse(LocketSettings.importProfileJson(raw));
            assertTrue(LocketSettings.isEnabled(f));
            assertTrue(LocketSettings.isFloatingPillEnabled());
        }
    }
}
