/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosWave24SovereignTest.java

package app.zaxor.extension.photos;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public final class PhotosWave24SovereignTest {

    private static final int[] IJG_LUMA_50 = {
            16, 11, 10, 16, 24, 40, 51, 61,
            12, 12, 14, 19, 26, 58, 60, 55,
            14, 13, 16, 24, 40, 57, 69, 56,
            14, 17, 22, 29, 51, 87, 80, 62,
            18, 22, 37, 56, 68, 109, 103, 77,
            24, 35, 55, 64, 81, 104, 113, 92,
            49, 64, 78, 87, 103, 121, 120, 101,
            72, 92, 95, 98, 112, 100, 103, 99
    };

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(null);
        PhotosDeviceProfileEngine.resetForTesting();
    }

    @After
    public void tearDown() {
        PhotosSettings.resetForTesting(null);
        PhotosDeviceProfileEngine.resetForTesting();
    }

    // ---- 1. Trip Story Timeline (Haversine + ST-DBSCAN + KML) ----

    @Test
    public void stDbscanClustersTripsByDistanceAndTimeAndExportsKml() {
        double hanoiToDaNang = PhotosTripAndBurstEngine.haversineKm(21.0285, 105.8542, 16.0544, 108.2022);
        assertTrue("Hanoi->Da Nang should be ~600km", hanoiToDaNang > 570.0 && hanoiToDaNang < 640.0);
        assertEquals(0.0, PhotosTripAndBurstEngine.haversineKm(10.86, 106.81, 10.86, 106.81), 0.001);

        long t0 = 1796000000000L;
        List<PhotosTripAndBurstEngine.GeoMediaItem> media = Arrays.asList(
                // Trip 1: Ho Chi Minh City (2 photos + 1 video ~2 km apart)
                new PhotosTripAndBurstEngine.GeoMediaItem(null, "HCM_1.jpg", false, 2_000_000L, t0, 10.7769, 106.7009),
                new PhotosTripAndBurstEngine.GeoMediaItem(null, "HCM_2.mp4", true, 12_000_000L, t0 + 1800_000L, 10.7950, 106.7050),
                // Trip 2: Da Lat (235 km away, next day)
                new PhotosTripAndBurstEngine.GeoMediaItem(null, "DL_1.jpg", false, 3_000_000L, t0 + 86_400_000L, 11.9404, 108.4583),
                new PhotosTripAndBurstEngine.GeoMediaItem(null, "DL_2.jpg", false, 2_500_000L, t0 + 86_400_000L + 3600_000L, 11.9600, 108.4700)
        );
        List<PhotosTripAndBurstEngine.TripCluster> trips = PhotosTripAndBurstEngine.clusterTripsStDbscan(
                media, PhotosTripAndBurstEngine.DEFAULT_TRIP_SPLIT_KM, PhotosTripAndBurstEngine.DEFAULT_TRIP_SPLIT_MS);
        assertEquals(2, trips.size());
        // Newest trip first -> Da Lat
        assertEquals(2, trips.get(0).photoCount);
        assertEquals(0, trips.get(0).videoCount);
        assertTrue(trips.get(0).totalDistanceKm > 1.5);
        // Older trip -> HCMC
        assertEquals(1, trips.get(1).photoCount);
        assertEquals(1, trips.get(1).videoCount);
        assertEquals(14_000_000L, trips.get(1).totalBytes);

        trips.get(0).destinationLabel = "Da Lat & Highlands";
        String kml = PhotosTripAndBurstEngine.exportTripKmlXml(trips.get(0));
        assertTrue(kml.contains("<kml"));
        assertTrue(kml.contains("Da Lat &amp; Highlands"));
        assertTrue(kml.contains("<LineString>"));
        assertTrue(kml.contains("DL_1.jpg"));
    }

    // ---- 2. Smart Burst Best-Shot Picker ----

    @Test
    public void burstPickerCrownsSharpestShotAndComputesReclaimableBytes() {
        // Sharp checkerboard vs flat blurry gray image
        int w = 24, h = 24;
        int[] sharpGray = new int[w * h];
        int[] blurryGray = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                sharpGray[y * w + x] = ((x + y) % 2 == 0) ? 230 : 20;
                blurryGray[y * w + x] = 128;
            }
        }
        double sharpVar = PhotosTripAndBurstEngine.computeCenterWeightedLaplacian(sharpGray, w, h);
        double blurVar = PhotosTripAndBurstEngine.computeCenterWeightedLaplacian(blurryGray, w, h);
        assertTrue("Sharp center must far outscore blurry frame", sharpVar > 5000.0 && blurVar < 1.0);

        long baseTs = 1796950000000L;
        long baseHash = 0x0F0F0F0F0F0F0F0FL;
        List<PhotosTripAndBurstEngine.BurstShot> shots = Arrays.asList(
                new PhotosTripAndBurstEngine.BurstShot(null, "BURST_1_blur.jpg", 3_100_000L, baseTs, baseHash, 180.0, 5.0),
                new PhotosTripAndBurstEngine.BurstShot(null, "BURST_2_best.jpg", 3_400_000L, baseTs + 1500L, baseHash ^ 0x3L, 840.0, 2.0),
                new PhotosTripAndBurstEngine.BurstShot(null, "BURST_3_over.jpg", 3_200_000L, baseTs + 3000L, baseHash ^ 0x5L, 520.0, 45.0),
                // Separate later single shot -> should NOT be grouped
                new PhotosTripAndBurstEngine.BurstShot(null, "LATER_SINGLE.jpg", 4_000_000L, baseTs + 120_000L, ~baseHash, 600.0, 1.0)
        );
        List<PhotosTripAndBurstEngine.BurstGroup> groups = PhotosTripAndBurstEngine.groupBurstSequences(
                shots, PhotosTripAndBurstEngine.DEFAULT_BURST_MAX_GAP_MS, PhotosTripAndBurstEngine.DEFAULT_BURST_MAX_HAMMING);
        assertEquals(1, groups.size());
        assertEquals("BURST_2_best.jpg", groups.get(0).bestShot.displayName);
        assertEquals(2, groups.get(0).redundantShots.size());
        assertEquals(6_300_000L, groups.get(0).reclaimableBytes);
    }

    // ---- 3. JPEG DQT Quality Estimator & ELA Forensics ----

    @Test
    public void dqtParserEstimatesExactIjgQualityAndElaComputesDeltas() {
        byte[] jpg95 = buildSyntheticJpegWithIjgDqt(95, "");
        PhotosReceiptAndForensicEngine.DqtForensicReport r95 = PhotosReceiptAndForensicEngine.analyzeJpegDqt(jpg95);
        assertTrue(r95.validJpeg);
        assertTrue("Expected ~95, got " + r95.estimatedQuality, Math.abs(r95.estimatedQuality - 95) <= 2);
        assertFalse(r95.likelySocialRecompressed);
        assertEquals(1, r95.dqtTableCount);

        byte[] jpg75 = buildSyntheticJpegWithIjgDqt(75, "Adobe Photoshop 25.0");
        PhotosReceiptAndForensicEngine.DqtForensicReport r75 = PhotosReceiptAndForensicEngine.analyzeJpegDqt(jpg75);
        assertTrue(r75.validJpeg);
        assertTrue("Expected ~75, got " + r75.estimatedQuality, Math.abs(r75.estimatedQuality - 75) <= 2);
        assertTrue(r75.likelySocialRecompressed);
        assertEquals("Adobe Photoshop", r75.editSoftwareTag);

        // ELA pixel difference check
        int[] orig = {0xFF102030, 0xFF405060, 0xFF708090, 0xFFA0B0C0};
        int[] recomp = {0xFF102030, 0xFF405060, 0xFF7A8A9A, 0xFFA0B0C0}; // pixel[2] differs by +10 on R/G/B
        int[] heat = new int[4];
        double[] m = PhotosReceiptAndForensicEngine.computeElaMetricsAndPixels(orig, recomp, heat, 10);
        assertEquals(2.5, m[0], 0.01);
        assertEquals(10.0, m[1], 0.01);
        assertEquals(0xFF000000, heat[0]);
        assertEquals(0xFF646464, heat[2]); // 10 * 10 = 100 = 0x64
    }

    // ---- 4. Receipt & Warranty Vault ----

    @Test
    public void receiptClassifierWarrantyAlertsAndLedgerJsonRoundTrip() {
        assertTrue(PhotosReceiptAndForensicEngine.isLikelyReceiptOrBillCandidate("MBBank_Transfer_01.png", "Screenshots", 1080, 2400));
        assertTrue(PhotosReceiptAndForensicEngine.isLikelyReceiptOrBillCandidate("Screenshot_20261211.png", "Screenshots", 1080, 2340));
        assertFalse(PhotosReceiptAndForensicEngine.isLikelyReceiptOrBillCandidate("IMG_20261211_074001.jpg", "Camera", 4000, 3000));

        long now = 1796950000000L; // 2026-12-11
        assertTrue(PhotosReceiptAndForensicEngine.daysUntilWarrantyExpiry("2026-12-25", now) <= 30);
        assertTrue(PhotosReceiptAndForensicEngine.daysUntilWarrantyExpiry("2026-11-01", now) < 0);
        assertEquals(Integer.MIN_VALUE, PhotosReceiptAndForensicEngine.daysUntilWarrantyExpiry("invalid", now));

        List<PhotosReceiptAndForensicEngine.ReceiptEntry> orig = Arrays.asList(
                new PhotosReceiptAndForensicEngine.ReceiptEntry("Bill_1.png", "CellphoneS", "12,500,000d", "2026-12-20", now),
                new PhotosReceiptAndForensicEngine.ReceiptEntry("Bill_2.png", "GearVN", "4,200,000d", "2028-06-01", now)
        );
        String json = PhotosReceiptAndForensicEngine.serializeReceiptLedgerJson(orig);
        List<PhotosReceiptAndForensicEngine.ReceiptEntry> parsed = PhotosReceiptAndForensicEngine.parseReceiptLedgerJson(json);
        assertEquals(2, parsed.size());
        assertEquals("CellphoneS", parsed.get(0).merchant);
        assertEquals("12,500,000d", parsed.get(0).amountText);
        assertEquals(1, PhotosReceiptAndForensicEngine.countExpiringWarranties(parsed, now));
    }

    // ---- 5. Lossless Video Merger PTS & 8 Film Color-Grade Matrices ----

    @Test
    public void monotonicPtsAndAllEightFilmPresetsAreValid() {
        assertEquals(100_000L, PhotosCreativeCollageAndMergerEngine.computeNextMonotonicPtsUs(100_000L, 0L, 90_000L));
        assertEquals(101_000L, PhotosCreativeCollageAndMergerEngine.computeNextMonotonicPtsUs(100_000L, 0L, 100_000L));
        for (int i = 0; i < 8; i++) {
            float[] mat = PhotosCreativeCollageAndMergerEngine.getFilmPresetMatrixCoefficients(i);
            assertNotNull(mat);
            assertEquals(20, mat.length);
            assertEquals(1.0f, mat[18], 0.0001f); // Alpha preserved
            assertFalse(PhotosCreativeCollageAndMergerEngine.getFilmPresetName(i, true).isEmpty());
            assertFalse(PhotosCreativeCollageAndMergerEngine.getFilmPresetName(i, false).isEmpty());
        }
    }

    // ---- 6. Folder Mover Sanitizer, Watchdog 0-MB Lock & Zero Dead Hub Controls ----

    @Test
    public void folderSanitizerAndQuotaWatchdogVerifyHybridZeroMbLock() {
        assertEquals("Pictures/CongViec", PhotosViewerMoverAndWatchdogEngine.sanitizeTargetRelativeFolder("CongViec", false));
        assertEquals("Pictures/HoaDon", PhotosViewerMoverAndWatchdogEngine.sanitizeTargetRelativeFolder("Pictures/HoaDon/", false));
        assertEquals("Pictures/safe", PhotosViewerMoverAndWatchdogEngine.sanitizeTargetRelativeFolder("../safe", false));

        // Zero Dead Hub Controls: quota_watchdog hidden when DEVICE_PROFILE_SPOOF not applied
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("quota_watchdog"));
        PhotosSettings.markApplied(PhotosPatchFeature.DEVICE_PROFILE_SPOOF.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("quota_watchdog"));

        // Hybrid 4K + Pixel 10 AI -> Backup identity locked to Pixel XL / marlin -> quotaLockVerified = true!
        PhotosSettings.setBuildDefault(PhotosSettings.KEY_DEVICE_PROFILE, PhotosDeviceProfileEngine.PROFILE_HYBRID_4K_AI);
        PhotosDeviceProfileEngine.invalidateCache();
        PhotosViewerMoverAndWatchdogEngine.WatchdogReport okRep =
                PhotosViewerMoverAndWatchdogEngine.evaluateWatchdogHealth(null);
        assertTrue("Hybrid 4K must verify 0-MB Quota Lock", okRep.quotaLockVerified);
        assertEquals("Pixel XL", okRep.backupModel);
        assertEquals("marlin", okRep.backupBoard);
        assertTrue(okRep.pixel2016Granted);
        assertTrue(okRep.pixel2017Suppressed);

        // Switching to non-hybrid Pixel 10 Pro XL -> Watchdog MUST immediately warn (quotaLockVerified = false)!
        PhotosSettings.setBuildDefault(PhotosSettings.KEY_DEVICE_PROFILE, PhotosDeviceProfileEngine.PROFILE_PIXEL_10_PRO_XL);
        PhotosDeviceProfileEngine.invalidateCache();
        PhotosViewerMoverAndWatchdogEngine.WatchdogReport warnRep =
                PhotosViewerMoverAndWatchdogEngine.evaluateWatchdogHealth(null);
        assertFalse("Non-hybrid Pixel 10 Pro XL must trigger quota warning", warnRep.quotaLockVerified);
    }

    // ---- 7. Photos 8.4.0 Deep Structural Upgrades (BackupQueue, AuraTab, BottomNav, ExoPlayer, Cast/Memories) ----

    private static final class SyntheticQueueItem {
        final boolean imgFlag;
        final long byteSize;
        final android.net.Uri uri;

        SyntheticQueueItem(boolean imgFlag, long byteSize) {
            this.imgFlag = imgFlag;
            this.byteSize = byteSize;
            this.uri = null;
        }
    }

    private static final class SyntheticTitleRef {
        final int resId;

        SyntheticTitleRef(int resId) {
            this.resId = resId;
        }
    }

    private static final class SyntheticAuraShortcut {
        final SyntheticTitleRef title;
        final String label;

        SyntheticAuraShortcut(int resId, String label) {
            this.title = new SyntheticTitleRef(resId);
            this.label = label;
        }
    }

    public static final class SyntheticMinifiedExoPlayer {
        public boolean lastPlayWhenReady = true;
        public int pauseCalls = 0;

        public void customPwr(boolean playWhenReady) {
            this.lastPlayWhenReady = playWhenReady;
            if (!playWhenReady) pauseCalls++;
        }
    }

    @Test
    public void photos840BackupQueueAuraTabBottomNavExoBridgeAndWindowGuardsWork() {
        // 1. BackupQueue item filter: keeps photos, filters oversize or all videos per cap
        PhotosSettings.resetForTesting(new TestMapPrefs());
        PhotosSettings.markApplied(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP.id);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, true);
        SyntheticQueueItem photo40Mb = new SyntheticQueueItem(true, 40L * 1024L * 1024L);
        SyntheticQueueItem smallVid20Mb = new SyntheticQueueItem(false, 20L * 1024L * 1024L);
        SyntheticQueueItem bigVid120Mb = new SyntheticQueueItem(false, 120L * 1024L * 1024L);
        List<SyntheticQueueItem> batch = Arrays.asList(photo40Mb, smallVid20Mb, bigVid120Mb);
        String spec = "imgFlag|byteSize|uri";

        PhotosSettings.setVideoBackupCapMb(50);
        List<?> cap50 = PhotosHooks.filterBackupQueueListWithSpec(batch, spec);
        assertEquals(2, cap50.size());
        assertTrue(cap50.contains(photo40Mb));
        assertTrue(cap50.contains(smallVid20Mb));
        assertFalse(cap50.contains(bigVid120Mb));

        PhotosSettings.setVideoBackupCapMb(0); // Photos Only
        List<?> photosOnly = PhotosHooks.filterBackupQueueListWithSpec(batch, spec);
        assertEquals(1, photosOnly.size());
        assertTrue(photosOnly.contains(photo40Mb));

        PhotosSettings.setVideoBackupCapMb(-1); // Unlimited
        List<?> unlimited = PhotosHooks.filterBackupQueueListWithSpec(batch, spec);
        assertEquals(3, unlimited.size());

        // 2. AuraTab 1-hop nested shortcut title ID filtering (Photos 8.4.0 Ltho->Lthz structure)
        PhotosSettings.markApplied(PhotosPatchFeature.HIDE_AI_TOOLS.id);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_AI_TOOLS, true);
        SyntheticAuraShortcut remix = new SyntheticAuraShortcut(2132018551, "Remix");
        SyntheticAuraShortcut tryOn = new SyntheticAuraShortcut(2132018550, "Outfit");
        SyntheticAuraShortcut gif = new SyntheticAuraShortcut(2132018549, "GIF");
        List<Object> filteredTools = PhotosHooks.filterCreateTools(
                Arrays.asList(remix, tryOn, gif), "2132018550,2132018551");
        assertEquals(1, filteredTools.size());
        assertEquals(gif, filteredTools.get(0));

        // 3. Bottom Nav 8.4.0 resource IDs & Ask-over-Search-FAB priority
        assertEquals(PhotosBottomNavController.TAB_CREATE,
                PhotosBottomNavController.classifyTabKey("tab_aura", "", -1, null));
        assertEquals(PhotosBottomNavController.TAB_CREATE,
                PhotosBottomNavController.classifyTabKey("tab_creations", "", -1, null));
        assertEquals(PhotosBottomNavController.TAB_UPDATES,
                PhotosBottomNavController.classifyTabKey("tab_updates_hub", "", -1, null));
        assertEquals(PhotosBottomNavController.TAB_SEARCH,
                PhotosBottomNavController.classifyTabKey("search_destination", "Search", -1, null));
        assertEquals(PhotosBottomNavController.TAB_ASK,
                PhotosBottomNavController.classifyTabKey("search_fab", "Ask", -1, null));
        assertEquals(null, PhotosBottomNavController.classifyTabKey("tab_photos", "Photos", -1, null));

        // 4. R8-minified ExoPlayer bridge & headphone-disconnect auto-pause
        PhotosVideoPlaybackController.resetForTesting();
        PhotosVideoPlaybackController.configureExoBridge("com.example.Params", "mP", "mR", "mV", "customPwr");
        assertEquals("customPwr", PhotosVideoPlaybackController.getResolvedSetPlayWhenReadyMethod());
        SyntheticMinifiedExoPlayer stubExo = new SyntheticMinifiedExoPlayer();
        PhotosVideoPlaybackController.onExoSetPlayWhenReady(stubExo, true);
        assertTrue(PhotosVideoPlaybackController.pauseActiveVideoForHeadphoneDisconnect());
        assertFalse(stubExo.lastPlayWhenReady);
        assertEquals(1, stubExo.pauseCalls);
        PhotosVideoPlaybackController.resetForTesting();

        // 5. Photos 8.4.0 Cast action_bar_cast & Memories gridhighlights_carousel IDs
        assertTrue(PhotosWindowController.isCastButtonCandidate("action_bar_cast", null, "ActionMenuItemView"));
        assertTrue(PhotosWindowController.isMemoriesCarouselCandidate(
                "photos_memories_gridhighlights_carousel_month_highlight_view_type", null, "FrameLayout"));

        // 6. Issue #174: Days / Weeks / Months pinch & floating grid zoom pill protection
        assertTrue(PhotosWindowController.isProtectedGridZoomPillCandidate(
                "grid_controls_floating_pill_inflated", null, "LinearLayout"));
        assertTrue(PhotosWindowController.isProtectedGridZoomPillCandidate(
                "zoom_fab_layout", null, "FrameLayout"));
        assertTrue(PhotosWindowController.isProtectedGridZoomPillCandidate(
                "pill_btn", "Months", "MaterialButton"));
        assertFalse(PhotosWindowController.isMemoriesCarouselCandidate(
                "grid_controls_floating_pill_inflated", "Memories spotlight", "FrameLayout"));
        assertEquals(null, PhotosBottomNavController.classifyTabKey(
                "grid_controls_floating_pill_inflated", "Days", -1, null));
    }

    private static final class TestMapPrefs implements android.content.SharedPreferences {
        private final java.util.Map<String, Object> data = new java.util.HashMap<>();
        @Override public java.util.Map<String, ?> getAll() { return new java.util.HashMap<>(data); }
        @Override public String getString(String k, String d) { Object v = data.get(k); return v instanceof String ? (String) v : d; }
        @Override @SuppressWarnings("unchecked") public java.util.Set<String> getStringSet(String k, java.util.Set<String> d) { Object v = data.get(k); return v instanceof java.util.Set ? (java.util.Set<String>) v : d; }
        @Override public int getInt(String k, int d) { Object v = data.get(k); return v instanceof Integer ? (Integer) v : d; }
        @Override public long getLong(String k, long d) { Object v = data.get(k); return v instanceof Long ? (Long) v : d; }
        @Override public float getFloat(String k, float d) { Object v = data.get(k); return v instanceof Float ? (Float) v : d; }
        @Override public boolean getBoolean(String k, boolean d) { Object v = data.get(k); return v instanceof Boolean ? (Boolean) v : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public Editor edit() {
            return new Editor() {
                @Override public Editor putString(String k, String v) { data.put(k, v); return this; }
                @Override public Editor putStringSet(String k, java.util.Set<String> v) { data.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { data.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { data.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { data.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { data.put(k, v); return this; }
                @Override public Editor remove(String k) { data.remove(k); return this; }
                @Override public Editor clear() { data.clear(); return this; }
                @Override public boolean commit() { return true; }
                @Override public void apply() {}
            };
        }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
    }

    private static byte[] buildSyntheticJpegWithIjgDqt(int quality, String softwareTag) {
        int scale = (quality < 50) ? (5000 / quality) : (200 - 2 * quality);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xFF); out.write(0xD8);
        if (softwareTag != null && !softwareTag.isEmpty()) {
            byte[] sw = ("http://ns.adobe.com/xap/1.0/\0" + softwareTag).getBytes(StandardCharsets.ISO_8859_1);
            int sl = sw.length + 2;
            out.write(0xFF); out.write(0xE1);
            out.write((sl >>> 8) & 0xFF); out.write(sl & 0xFF);
            out.write(sw, 0, sw.length);
        }
        // DQT segment: 2-byte length (67) + 1-byte PqTq (0x00) + 64-byte luma table
        out.write(0xFF); out.write(0xDB);
        out.write(0x00); out.write(67);
        out.write(0x00);
        for (int i = 0; i < 64; i++) {
            int val = (IJG_LUMA_50[i] * scale + 50) / 100;
            if (val < 1) val = 1;
            if (val > 255) val = 255;
            out.write(val);
        }
        out.write(0xFF); out.write(0xDA); out.write(0x00); out.write(0x08);
        out.write(0x01); out.write(0x01); out.write(0x00); out.write(0x00); out.write(0x3F); out.write(0x00);
        out.write(0x42);
        out.write(0xFF); out.write(0xD9);
        return out.toByteArray();
    }
}
