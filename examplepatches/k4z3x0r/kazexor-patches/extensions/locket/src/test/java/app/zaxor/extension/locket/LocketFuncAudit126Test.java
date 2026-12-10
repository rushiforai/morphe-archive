// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketFuncAudit126Test.java
// Java / JUnit 4 (Pure JVM) / Comprehensive functional regression tests for LCK-FUNC-126 (Batches 1-5)

package app.zaxor.extension.locket;

import org.json.JSONObject;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class LocketFuncAudit126Test {

    // -------------------------------------------------------------------------
    // Batch 1: Camera Hardware Pro, Smooth Zoom & Horizon Wraparound
    // -------------------------------------------------------------------------

    @Test
    public void torchPercentMapsLinearlyToHardwareRange() {
        assertEquals(1.0d, LocketCameraHardwarePro.mapTorchPercentToHardwareLevel(10, 1.0d, 5.0d), 0.01d);
        assertEquals(3.0d, LocketCameraHardwarePro.mapTorchPercentToHardwareLevel(55, 1.0d, 5.0d), 0.01d);
        assertEquals(5.0d, LocketCameraHardwarePro.mapTorchPercentToHardwareLevel(100, 1.0d, 5.0d), 0.01d);
        assertEquals(1.0d, LocketCameraHardwarePro.mapTorchPercentToHardwareLevel(50, 1.0d, 1.0d), 0.01d);
    }

    @Test
    public void zoomActiveStopIndexHighlightsSingleNearestStop() {
        double[] stops = {0.5d, 1.0d, 2.0d, 3.0d};
        assertEquals(0, LocketCameraHardwarePro.findActiveStopIndex(stops, 0.51d));
        assertEquals(1, LocketCameraHardwarePro.findActiveStopIndex(stops, 0.98d));
        assertEquals(2, LocketCameraHardwarePro.findActiveStopIndex(stops, 2.02d));
        assertEquals(3, LocketCameraHardwarePro.findActiveStopIndex(stops, 3.0d));
        assertEquals(-1, LocketCameraHardwarePro.findActiveStopIndex(stops, 6.5d));
        assertArrayEquals(
                new double[]{0.5d, 1.0d, 2.0d, 3.0d},
                LocketCameraHardwarePro.parseQuickZoomStops("0.5x, 1x, 2x, 3x"),
                0.001d
        );
    }

    @Test
    public void horizonRollStepHandlesPlusMinus45DegreeWraparoundContinuously() {
        float next = LocketHorizonSensor.smoothRollStep(-44.0f, 44.0f, 0.25f);
        // Shortest modular step from -44° to +44° on [-45°, +45°) is -2° -> -44.5° (never jumps across 0°!)
        assertTrue("Expected wraparound near -44.5°, got " + next, Math.abs(next - (-44.5f)) < 0.2f);
        float back = LocketHorizonSensor.smoothRollStep(44.0f, -44.0f, 0.25f);
        assertTrue("Expected wraparound near +44.5°, got " + back, Math.abs(back - 44.5f) < 0.2f);
    }

    // -------------------------------------------------------------------------
    // Batch 2: Photo Pipeline Anti-Double-Grading & Multi-Shot State
    // -------------------------------------------------------------------------

    @Test
    public void studioExportPrefixGuardPreventsDoubleGradingOnGalleryReimport() {
        assertTrue(LocketPhotoProcessor.isStudioExportFileName("locket_photobooth_1700000.jpg"));
        assertTrue(LocketPhotoProcessor.isStudioExportFileName("locket_dualcam_1700000.jpg"));
        assertTrue(LocketPhotoProcessor.isStudioExportFileName("locket_halfframe_1700000.jpg"));
        assertTrue(LocketPhotoProcessor.isStudioExportFileName("locket_edit_1700000.jpg"));
        assertTrue(LocketPhotoProcessor.isStudioExportFileName("locket_story_1700000.jpg"));
        assertTrue(LocketPhotoProcessor.isStudioExportFileName("locket_storycard_1700000.jpg"));
        assertFalse(LocketPhotoProcessor.isStudioExportFileName("IMG_20261207_120000.jpg"));
    }

    @Test
    public void burstPhotoboothIdleStateStartsAtNone() {
        assertEquals(LocketBurstPhotoboothEngine.STATE_NONE, LocketBurstPhotoboothEngine.consumeLastShotState());
    }

    // -------------------------------------------------------------------------
    // Batch 3: Video GL Matrix Composition, Stage-1 Isolation & Audio Pitch
    // -------------------------------------------------------------------------

    @Test
    public void videoGlMatrixCompositionPreservesStockTransformAndStageIsolation() {
        float[] identity = {
                1f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, 1f, 0f,
                0f, 0f, 0f, 1f
        };
        float[] scale = {
                0.5f, 0f, 0f, 0f,
                0f, 2.0f, 0f, 0f,
                0f, 0f, 1.5f, 0f,
                0f, 0f, 0f, 1f
        };
        float[] composed = LocketVideoHelper.multiplyGlMat4(scale, identity);
        assertArrayEquals(scale, composed, 0.0001f);

        // Unregistered Stage-2 shader program must always receive stockMatrix untouched.
        Object stage1 = new Object();
        Object stage2 = new Object();
        LocketVideoHelper.registerStageOneShaderProgram(stage1);
        LocketVideoHelper.clearVideoRgbMatrix();
        assertSame(identity, LocketVideoHelper.resolveVideoRgbMatrix(stage2, identity));
    }

    @Test
    public void videoAudioPitchPassthroughWhenFeatureInactive() {
        assertEquals(1.5f, LocketVideoHelper.resolveAudioPitchForSpeed(1.5f), 0.0001f);
    }

    // -------------------------------------------------------------------------
    // Batch 4A & 4B: Own Streak Filter, Lossless JPEG XMP Strip, Group Ghost Unread,
    //                Storage Segment Guard, Username __NEXT_DATA__, Flag Emojis
    // -------------------------------------------------------------------------

    @Test
    public void streakGuardCountsOnlyOwnPostsNotFriendPosts() {
        ZoneId utc = ZoneId.of("UTC");
        LocalDate today = LocalDate.of(2026, 12, 7);
        long todayMs = ZonedDateTime.of(2026, 12, 7, 14, 0, 0, 0, utc).toInstant().toEpochMilli();
        long yesterdayMs = ZonedDateTime.of(2026, 12, 6, 18, 0, 0, 0, utc).toInstant().toEpochMilli();
        long twoDaysAgoMs = ZonedDateTime.of(2026, 12, 5, 18, 0, 0, 0, utc).toInstant().toEpochMilli();

        List<LocketBulkSaveManager.MomentItem> moments = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("m1", "friend_uid", "", "https://a/1.jpg", todayMs, "hi"),
                new LocketBulkSaveManager.MomentItem("m2", "my_uid", "", "https://a/2.jpg", yesterdayMs, "yest"),
                new LocketBulkSaveManager.MomentItem("m3", "my_uid", "", "https://a/3.jpg", twoDaysAgoMs, "2d")
        );

        LocketStreakGuard.StreakStatus ownStatus =
                LocketStreakGuard.computeStreakStatus(moments, today, utc, "my_uid");
        assertFalse("Friend post today must NOT satisfy own postedToday", ownStatus.postedToday);
        assertEquals(0, ownStatus.todayMomentsCount);
        assertEquals(2, ownStatus.currentStreakDays);

        List<LocketBulkSaveManager.MomentItem> withOwnToday = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("m1", "friend_uid", "", "https://a/1.jpg", todayMs, "hi"),
                new LocketBulkSaveManager.MomentItem("m4", "my_uid", "", "https://a/4.jpg", todayMs, "mine"),
                new LocketBulkSaveManager.MomentItem("m2", "my_uid", "", "https://a/2.jpg", yesterdayMs, "yest")
        );
        LocketStreakGuard.StreakStatus postedStatus =
                LocketStreakGuard.computeStreakStatus(withOwnToday, today, utc, "my_uid");
        assertTrue(postedStatus.postedToday);
        assertEquals(1, postedStatus.todayMomentsCount);
        assertEquals(2, postedStatus.currentStreakDays);
    }

    @Test
    public void exifScrubberLosslesslyDropsXmpIptcComWhilePreservingExifAndScanData() throws Exception {
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        // SOI
        jpeg.write(0xFF);
        jpeg.write(0xD8);
        // APP1 Exif (must be kept)
        byte[] exifPayload = "Exif\0\0MM\0*".getBytes(StandardCharsets.ISO_8859_1);
        jpeg.write(0xFF);
        jpeg.write(0xE1);
        jpeg.write(((exifPayload.length + 2) >> 8) & 0xFF);
        jpeg.write((exifPayload.length + 2) & 0xFF);
        jpeg.write(exifPayload);
        // APP1 XMP (must be stripped)
        byte[] xmpPayload = "http://ns.adobe.com/xap/1.0/\0<x:xmpmeta/>".getBytes(StandardCharsets.ISO_8859_1);
        jpeg.write(0xFF);
        jpeg.write(0xE1);
        jpeg.write(((xmpPayload.length + 2) >> 8) & 0xFF);
        jpeg.write((xmpPayload.length + 2) & 0xFF);
        jpeg.write(xmpPayload);
        // APP13 IPTC (must be stripped)
        byte[] iptcPayload = "Photoshop 3.0\0secret".getBytes(StandardCharsets.ISO_8859_1);
        jpeg.write(0xFF);
        jpeg.write(0xED);
        jpeg.write(((iptcPayload.length + 2) >> 8) & 0xFF);
        jpeg.write((iptcPayload.length + 2) & 0xFF);
        jpeg.write(iptcPayload);
        // COM comment (must be stripped)
        byte[] comPayload = "secret-comment".getBytes(StandardCharsets.ISO_8859_1);
        jpeg.write(0xFF);
        jpeg.write(0xFE);
        jpeg.write(((comPayload.length + 2) >> 8) & 0xFF);
        jpeg.write((comPayload.length + 2) & 0xFF);
        jpeg.write(comPayload);
        // SOS + entropy payload + EOI
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x11, 0x22, 0x33, (byte) 0xFF, (byte) 0xD9});

        byte[] cleaned = LocketExifScrubber.stripSensitiveJpegSegments(jpeg.toByteArray());
        assertNotNull(cleaned);
        String asLatin1 = new String(cleaned, StandardCharsets.ISO_8859_1);
        assertTrue("Exif segment should be preserved", asLatin1.contains("Exif\0\0MM"));
        assertFalse("XMP segment must be removed", asLatin1.contains("xmpmeta"));
        assertFalse("IPTC segment must be removed", asLatin1.contains("Photoshop 3.0"));
        assertFalse("COM comment must be removed", asLatin1.contains("secret-comment"));
        assertEquals((byte) 0xFF, cleaned[0]);
        assertEquals((byte) 0xD8, cleaned[1]);
        assertEquals((byte) 0xFF, cleaned[cleaned.length - 2]);
        assertEquals((byte) 0xD9, cleaned[cleaned.length - 1]);
    }

    @Test
    public void autoSaveSentUsesSegmentMatchingSoLogSubstringInUidIsNotRejected() {
        assertTrue(LocketAutoSaveSent.isMomentStorageTarget("gs://locket-bucket/users/blogger123/moments/m99.jpg"));
        assertTrue(LocketAutoSaveSent.isMomentStorageTarget("gs://locket-bucket/users/u1/moment_videos/v1.mp4"));
        assertFalse(LocketAutoSaveSent.isMomentStorageTarget("gs://locket-bucket/users/u1/logs/crash.txt"));
        assertFalse(LocketAutoSaveSent.isMomentStorageTarget("gs://locket-bucket/users/u1/profile_pictures/av.jpg"));
    }

    @Test
    public void groupGhostUnreadJsonPersistsClearsAndBoundsEntries() throws Exception {
        String s = LocketBridgeDispatcher.updateGroupGhostUnreadJson("{}", "grpA", 1700000100000L);
        s = LocketBridgeDispatcher.updateGroupGhostUnreadJson(s, "grpB", 1700000200000L);
        JSONObject obj = new JSONObject(s);
        assertEquals(1700000100000L, obj.getLong("grpA"));
        assertEquals(1700000200000L, obj.getLong("grpB"));

        // Clearing grpA via ts == 0 removes it cleanly while preserving grpB.
        s = LocketBridgeDispatcher.updateGroupGhostUnreadJson(s, "grpA", 0L);
        JSONObject cleared = new JSONObject(s);
        assertFalse(cleared.has("grpA"));
        assertEquals(1700000200000L, cleared.getLong("grpB"));

        // Corrupt JSON recovers safely to valid "{}" object.
        assertEquals("{}", LocketBridgeDispatcher.sanitizeGroupGhostUnreadJson("{bad json"));
    }

    @Test
    public void usernameLookupPrefersNextDataJsonAndAcceptsDashUnderscoreUids() throws Exception {
        String html = "<html><script id=\"__NEXT_DATA__\" type=\"application/json\">"
                + "{\"props\":{\"pageProps\":{\"user\":{\"user_uid\":\"Abc_123-XYZ_98765\"}}}}"
                + "</script><img src=\"https://cdn/users/OtherFallbackUid123/av.jpg\"/></html>";
        assertEquals("Abc_123-XYZ_98765", LocketUsernameLookup.extractUidFromHtml(html));

        String urlOnlyHtml = "<meta property=\"og:image\" content=\"https://firebasestorage/users%2FUid_With-Dash99/pic.jpg\"/>";
        assertEquals("Uid_With-Dash99", LocketUsernameLookup.extractUidFromHtml(urlOnlyHtml));

        JSONObject resultEnv = new JSONObject("{\"result\":{\"status\":200,\"data\":{\"uid\":\"u1\"}}}");
        assertNotNull(LocketUsernameLookup.extractFetchUserPayload(resultEnv));
        JSONObject dataEnv = new JSONObject("{\"data\":{\"status\":200,\"data\":{\"uid\":\"u2\"}}}");
        assertNotNull(LocketUsernameLookup.extractFetchUserPayload(dataEnv));
    }

    @Test
    public void emojiParserPreservesRegionalIndicatorFlagPairsAndPipeDelimiters() {
        List<String> parsed = LocketEmojiParser.parse("🇻🇳|🇺🇸 🇯🇵,❤️🔥");
        assertEquals(5, parsed.size());
        assertEquals("🇻🇳", parsed.get(0));
        assertEquals("🇺🇸", parsed.get(1));
        assertEquals("🇯🇵", parsed.get(2));
        assertEquals("❤️", parsed.get(3));
        assertEquals("🔥", parsed.get(4));
    }

    // -------------------------------------------------------------------------
    // Batch 5: Backup 14 Studio Extras, DST-Safe Stats & Empty Peak, RC Double, UploadDebug
    // -------------------------------------------------------------------------

    @Test
    public void backupManagerRoundTripsStudioExtrasAndPreservesLegacyCompatibility() {
        Map<String, String> extras = new LinkedHashMap<>();
        extras.put(LocketAppIconManager.PREF_LOCKED_CUSTOM_ICON, "BlackOnGold");
        extras.put(LocketStoryCardRenderer.PREF_STORY_HANDLE, "@kazexor");
        extras.put(LocketMusicSpoofer.PREF_TITLE, "Midnight City");
        extras.put(LocketDynamicBadgeEngine.PREF_LOVE_START_DATE, "2024-02-14");
        extras.put("lp_selfie_flash_custom_hex", "#FFE5B4");

        String json = LocketBackupManager.buildBackupJson(
                "1.46.0",
                "2026-12-07T00:00:00Z",
                false,
                "standard",
                "vi",
                "",
                true,
                0,
                Collections.singletonMap(LocketPatchFeature.BACKGROUND_BLUR, Boolean.TRUE),
                Collections.emptyMap(),
                Collections.emptyMap(),
                null,
                null,
                null,
                null,
                extras
        );
        LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(json);
        assertNotNull(plan.extras);
        assertEquals("BlackOnGold", plan.extras.get(LocketAppIconManager.PREF_LOCKED_CUSTOM_ICON));
        assertEquals("@kazexor", plan.extras.get(LocketStoryCardRenderer.PREF_STORY_HANDLE));
        assertEquals("Midnight City", plan.extras.get(LocketMusicSpoofer.PREF_TITLE));
        assertEquals("2024-02-14", plan.extras.get(LocketDynamicBadgeEngine.PREF_LOVE_START_DATE));
        assertEquals("#FFE5B4", plan.extras.get("lp_selfie_flash_custom_hex"));

        // Older backup without "extras" field yields plan.extras == null (preserves local Studio extras).
        String legacyJson = LocketBackupManager.buildBackupJson(
                "1.45.0",
                "2026-12-06T00:00:00Z",
                false,
                "standard",
                true,
                0,
                Collections.singletonMap(LocketPatchFeature.BACKGROUND_BLUR, Boolean.TRUE),
                Collections.emptyMap(),
                Collections.emptyMap(),
                null
        );
        LocketBackupManager.ImportPlan legacyPlan = LocketBackupManager.parseBackupJson(legacyJson);
        assertNull("Legacy backup without extras must keep plan.extras == null", legacyPlan.extras);
    }

    @Test
    public void statsDialogHandlesEmptyPeakHourAndConsecutiveDays() {
        LocketStatsDialog.WrappedSummary empty = LocketStatsDialog.computeSummary(Collections.emptyList(), "me");
        assertEquals(0, empty.totalMoments);
        assertEquals(-1, empty.peakHour);
        assertEquals("--:--", LocketStatsDialog.formatPeakHour(empty.peakHour));
        assertEquals("14:00", LocketStatsDialog.formatPeakHour(14));

        ZoneId z = ZoneId.systemDefault();
        long d1 = ZonedDateTime.of(2026, 3, 7, 10, 0, 0, 0, z).toInstant().toEpochMilli();
        long d2 = ZonedDateTime.of(2026, 3, 8, 10, 0, 0, 0, z).toInstant().toEpochMilli();
        long d3 = ZonedDateTime.of(2026, 3, 9, 10, 0, 0, 0, z).toInstant().toEpochMilli();
        List<LocketBulkSaveManager.MomentItem> acrossDst = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("a", "me", "", "https://x/1.jpg", d1, ""),
                new LocketBulkSaveManager.MomentItem("b", "me", "", "https://x/2.jpg", d2, ""),
                new LocketBulkSaveManager.MomentItem("c", "me", "", "https://x/3.jpg", d3, "")
        );
        LocketStatsDialog.WrappedSummary sum = LocketStatsDialog.computeSummary(acrossDst, "me");
        assertEquals(3, sum.longestStreakDays);
        assertEquals(10, sum.peakHour);
    }

    @Test
    public void remoteConfigDoubleOverrideReturnsNullWhenInactiveAndBackdropPreservesAlpha() {
        assertNull(LocketRemoteConfigStore.getDoubleOverride("some_double_key"));
        Integer stock = Integer.valueOf(0x80AABBCC);
        assertEquals(stock, LocketBackdropTheme.overrideColorInt(null, stock));
    }
}
