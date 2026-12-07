// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave7FeaturesTest.java
// Java / JUnit 4 (JVM) / Unit tests for Wave 7 features (GPU uRgbMatrix, AMOLED Theme, App Icons, Camera Pro, Spoofer, VIP, Wrapped Stats)

package app.zaxor.extension.locket;

import org.junit.After;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketWave7FeaturesTest {

    @After
    public void tearDown() {
        LocketVipStore.resetForTesting();
        LocketCameraProController.setFrontCameraForTesting(false);
    }

    @Test
    public void openGlRgbMatrix4x4MatchesAndroidColorMatrixMath() {
        float[] bwNoir = LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_BW_NOIR);
        assertNotNull(bwNoir);
        float[] gl = LocketPhotoProcessor.toOpenGlRgbMatrix4x4(bwNoir);
        assertEquals(16, gl.length);

        // Verify column-major multiplication on an arbitrary RGB pixel (0.8, 0.4, 0.2).
        float r = 0.8f;
        float g = 0.4f;
        float b = 0.2f;
        float expectedR = bwNoir[0] * r + bwNoir[1] * g + bwNoir[2] * b + bwNoir[4] / 255f;
        float expectedG = bwNoir[5] * r + bwNoir[6] * g + bwNoir[7] * b + bwNoir[9] / 255f;
        float expectedB = bwNoir[10] * r + bwNoir[11] * g + bwNoir[12] * b + bwNoir[14] / 255f;

        float glR = gl[0] * r + gl[4] * g + gl[8] * b + gl[12];
        float glG = gl[1] * r + gl[5] * g + gl[9] * b + gl[13];
        float glB = gl[2] * r + gl[6] * g + gl[10] * b + gl[14];
        float glW = gl[3] * r + gl[7] * g + gl[11] * b + gl[15];

        assertEquals(expectedR, glR, 1e-5f);
        assertEquals(expectedG, glG, 1e-5f);
        assertEquals(expectedB, glB, 1e-5f);
        assertEquals(1.0f, glW, 1e-5f);
        // Monochrome parity: R == G == B
        assertEquals(glR, glG, 1e-5f);
        assertEquals(glG, glB, 1e-5f);
    }

    @Test
    public void openGlRgbMatrix4x4HandlesNullWithIdentity() {
        float[] id = LocketPhotoProcessor.toOpenGlRgbMatrix4x4(null);
        assertEquals(16, id.length);
        assertEquals(1f, id[0], 1e-6f);
        assertEquals(1f, id[5], 1e-6f);
        assertEquals(1f, id[10], 1e-6f);
        assertEquals(1f, id[15], 1e-6f);
        assertEquals(0f, id[12], 1e-6f);
    }

    @Test
    public void backdropThemeNormalizesAndFormatsHexCorrectly() {
        assertEquals(LocketBackdropTheme.PRESET_AMOLED_BLACK, LocketBackdropTheme.normalizePreset(null));
        assertEquals(LocketBackdropTheme.PRESET_AMOLED_BLACK, LocketBackdropTheme.normalizePreset("unknown"));
        assertEquals(LocketBackdropTheme.PRESET_MIDNIGHT_NAVY, LocketBackdropTheme.normalizePreset("MIDNIGHT_NAVY"));
        assertEquals("#000000", LocketBackdropTheme.formatHexRgb(LocketBackdropTheme.resolveOpaqueColor("amoled_black")));
        assertEquals("#070d19", LocketBackdropTheme.formatHexRgb(LocketBackdropTheme.resolveOpaqueColor("midnight_navy")));
        assertEquals("#170910", LocketBackdropTheme.formatHexRgb(LocketBackdropTheme.resolveOpaqueColor("rose_noir")));
        assertEquals("#07140e", LocketBackdropTheme.formatHexRgb(LocketBackdropTheme.resolveOpaqueColor("emerald_night")));
    }

    @Test
    public void appIconManagerExtractsFormatsAndCategorizesAliases() {
        assertNull(LocketAppIconManager.extractIconName("com.locket.Locket.MainActivity"));
        assertEquals("Default", LocketAppIconManager.extractIconName("com.locket.Locket.MainActivityDefault"));
        assertEquals("BlackOnGold", LocketAppIconManager.extractIconName("com.locket.Locket.MainActivityBlackOnGold"));
        assertEquals("YearOfTheHorse", LocketAppIconManager.extractIconName("com.locket.Locket.MainActivityYearOfTheHorse"));

        assertEquals("Gold On Black Outline", LocketAppIconManager.formatDisplayLabel("GoldOnBlackOutline"));
        assertEquals("Pastel 3D Blue", LocketAppIconManager.formatDisplayLabel("Pastel3dBlue"));
        assertEquals("Gem Candy", LocketAppIconManager.formatDisplayLabel("GemBgCandy"));
        assertEquals("Year of the Horse", LocketAppIconManager.formatDisplayLabel("YearOfTheHorse"));

        assertEquals("Gold & Classic", LocketAppIconManager.categorizeIcon("BlackOnGold"));
        assertEquals("3D Pastel", LocketAppIconManager.categorizeIcon("Pastel3dPink"));
        assertEquals("Neon & Waves", LocketAppIconManager.categorizeIcon("WavesBlue"));
        assertEquals("Flowers & Gems", LocketAppIconManager.categorizeIcon("FlowersMagenta"));
        assertEquals("Minimal Flat", LocketAppIconManager.categorizeIcon("FlatYellow"));
        assertEquals("Special", LocketAppIconManager.categorizeIcon("YearOfTheHorse"));
    }

    @Test
    public void cameraProControllerCyclesClampsAndFormatsExposure() {
        assertEquals(5, LocketCameraProController.cycleNextExposureTenths(0));
        assertEquals(10, LocketCameraProController.cycleNextExposureTenths(5));
        assertEquals(15, LocketCameraProController.cycleNextExposureTenths(10));
        assertEquals(-5, LocketCameraProController.cycleNextExposureTenths(15));
        assertEquals(-10, LocketCameraProController.cycleNextExposureTenths(-5));
        assertEquals(0, LocketCameraProController.cycleNextExposureTenths(-10));

        assertEquals("0.0 EV", LocketCameraProController.formatEvLabel(0));
        assertEquals("+1.5 EV", LocketCameraProController.formatEvLabel(15));
        assertEquals("-0.5 EV", LocketCameraProController.formatEvLabel(-5));
        assertEquals("EV", LocketCameraProController.formatEvCompact(0));
        assertEquals("+1.0", LocketCameraProController.formatEvCompact(10));

        assertEquals(-1.5d, LocketCameraProController.clampExposureEv(-3.0d, -1.5d, 1.5d), 1e-6d);
        assertEquals(1.5d, LocketCameraProController.clampExposureEv(4.0d, -1.5d, 1.5d), 1e-6d);
        assertEquals(0.5d, LocketCameraProController.clampExposureEv(0.5d, -2.0d, 2.0d), 1e-6d);
    }

    @Test
    public void vipStorePersistsFiltersAndDeduplicatesMoments() throws Exception {
        File tmpDir = Files.createTempDirectory("locket_vip_test").toFile();
        tmpDir.deleteOnExit();
        LocketVipStore.initDir(tmpDir);

        LocketVipStore.setVip(null, "uid_crush", true);
        assertTrue(LocketVipStore.isVip("uid_crush"));
        assertFalse(LocketVipStore.isVip("uid_other"));
        assertEquals(1, LocketVipStore.getVipCount());

        LocketBulkSaveManager.MomentItem m1 = new LocketBulkSaveManager.MomentItem(
                "m_1", "uid_crush", "", "https://cdn.example/1.jpg", 1_700_000_000_000L, ""
        );
        LocketBulkSaveManager.MomentItem m2 = new LocketBulkSaveManager.MomentItem(
                "m_2", "uid_other", "", "https://cdn.example/2.jpg", 1_700_000_001_000L, ""
        );
        LocketBulkSaveManager.MomentItem m3 = new LocketBulkSaveManager.MomentItem(
                "m_3", "uid_crush", "https://cdn.example/3.mp4", "", 1_700_000_002_000L, ""
        );

        List<LocketBulkSaveManager.MomentItem> pending = LocketVipStore.selectPendingVipMoments(Arrays.asList(m1, m2, m3));
        assertEquals(2, pending.size());
        assertEquals("m_1", pending.get(0).uid);
        assertEquals("m_3", pending.get(1).uid);

        // Reload from disk to verify JSON persistence.
        LocketVipStore.resetForTesting();
        LocketVipStore.initDir(tmpDir);
        assertTrue(LocketVipStore.isVip("uid_crush"));
        assertEquals("Nguyen_An", LocketVipStore.sanitizeFileTag("Nguyen An!!"));
    }

    @Test
    public void wrappedStatsComputesStreakPeakHourAndLeaderboard() {
        Calendar base = Calendar.getInstance();
        base.set(2026, Calendar.DECEMBER, 1, 21, 15, 0);
        base.set(Calendar.MILLISECOND, 0);
        long day1 = base.getTimeInMillis();
        long day2 = day1 + 86_400_000L;
        long day3 = day1 + 2L * 86_400_000L;
        long day5 = day1 + 4L * 86_400_000L;

        List<LocketBulkSaveManager.MomentItem> items = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("1", "me", "", "https://a/1.jpg", day1, ""),
                new LocketBulkSaveManager.MomentItem("2", "friend_a", "", "https://a/2.jpg", day2, ""),
                new LocketBulkSaveManager.MomentItem("3", "friend_a", "https://a/3.mp4", "", day3, ""),
                new LocketBulkSaveManager.MomentItem("4", "friend_b", "", "https://a/4.jpg", day5, "")
        );

        LocketStatsDialog.WrappedSummary summary = LocketStatsDialog.computeSummary(items, "me");
        assertEquals(4, summary.totalMoments);
        assertEquals(3, summary.photoCount);
        assertEquals(1, summary.videoCount);
        assertEquals(1, summary.sentByMe);
        assertEquals(3, summary.receivedFromFriends);
        assertEquals(4, summary.activeDays);
        assertEquals(3, summary.longestStreakDays); // day1, day2, day3 consecutive
        assertEquals(21, summary.peakHour);
        assertEquals(2, summary.topFriends.size());
        assertEquals("friend_a", summary.topFriends.get(0).uid);
        assertEquals(2, summary.topFriends.get(0).count);
        assertEquals("friend_b", summary.topFriends.get(1).uid);
        assertEquals(1, summary.topFriends.get(1).count);
    }

    @Test
    public void wrappedStatsHandlesEmptyListSafely() {
        LocketStatsDialog.WrappedSummary summary = LocketStatsDialog.computeSummary(Collections.emptyList(), "me");
        assertEquals(0, summary.totalMoments);
        assertEquals(0, summary.longestStreakDays);
        assertTrue(summary.topFriends.isEmpty());
    }

    @Test
    public void playerViewTextureSurfaceModeResolvesSafely() {
        // Non-SurfaceView types (0=none, 2=TextureView, 3=spherical, 4=decoderGL) are preserved unchanged.
        assertEquals(0, LocketVideoHelper.resolvePlayerSurfaceType(0));
        assertEquals(2, LocketVideoHelper.resolvePlayerSurfaceType(2));
        assertEquals(3, LocketVideoHelper.resolvePlayerSurfaceType(3));
        assertEquals(4, LocketVideoHelper.resolvePlayerSurfaceType(4));
        // Without patches marked applied, stock SurfaceView (1) stays 1.
        assertEquals(1, LocketVideoHelper.resolvePlayerSurfaceType(1));
        // Null-safe no-op on setPlayer callback.
        LocketVideoHelper.onPlayerViewSetPlayer(null, null);
    }

    @SuppressWarnings("unused")
    public static final class FakeMeteringPoint {
        private final double rx, ry, nx, ny;

        FakeMeteringPoint(double rx, double ry, double nx, double ny) {
            this.rx = rx;
            this.ry = ry;
            this.nx = nx;
            this.ny = ny;
        }

        public double getRelativeX() { return rx; }
        public double getRelativeY() { return ry; }
        public double getNormalizedX() { return nx; }
        public double getNormalizedY() { return ny; }
    }

    @SuppressWarnings("unused")
    public static final class FakeReverseGeocodeResponse {
        String name = "Real Street";
        String city = "Ho Chi Minh";
        String district = "Thu Duc";
        String subregion = "HCMC";
        String region = "HCMC";
        String country = "Vietnam";
        String street = "123 Real St";
        String streetNumber = "123";
        String postalCode = "700000";
        String formattedAddress = "123 Real St, HCMC";

        public void setName(String v) { name = v; }
        public void setCity(String v) { city = v; }
        public void setDistrict(String v) { district = v; }
        public void setSubregion(String v) { subregion = v; }
        public void setRegion(String v) { region = v; }
        public void setCountry(String v) { country = v; }
        public void setStreet(String v) { street = v; }
        public void setStreetNumber(String v) { streetNumber = v; }
        public void setPostalCode(String v) { postalCode = v; }
        public void setFormattedAddress(String v) { formattedAddress = v; }
    }

    @Test
    public void focusReticlePrefersViewRelativeCoordinatesOverSensorNormalized() {
        // PreviewView local pixels (> 1.0) are preserved un-clamped with isPixels flag = 1.0
        FakeMeteringPoint pxPt = new FakeMeteringPoint(420.0d, 469.0d, 0.38d, 0.65d);
        float[] pxOut = LocketCameraProController.extractFocusCoordinates(pxPt);
        assertNotNull(pxOut);
        assertEquals(420.0f, pxOut[0], 1e-4f);
        assertEquals(469.0f, pxOut[1], 1e-4f);
        assertEquals(1.0f, pxOut[2], 1e-4f);

        // Normalized [0..1] relative coords keep isPixels flag = 0.0
        FakeMeteringPoint normPt = new FakeMeteringPoint(0.50d, 0.46d, 0.46d, 0.50d);
        float[] normOut = LocketCameraProController.extractFocusCoordinates(normPt);
        assertNotNull(normOut);
        assertEquals(0.50f, normOut[0], 1e-5f);
        assertEquals(0.46f, normOut[1], 1e-5f);
        assertEquals(0.0f, normOut[2], 1e-5f);
    }

    @Test
    public void reverseGeocodeSpooferRewritesAllAddressFieldsAndClearsRealStreet() {
        FakeReverseGeocodeResponse resp = new FakeReverseGeocodeResponse();
        assertTrue(LocketOverlayFallback.applySpoofedReverseGeocodeFields(resp, "Đà Lạt", "Lâm Đồng, Việt Nam"));
        assertEquals("Đà Lạt", resp.name);
        assertEquals("Đà Lạt", resp.city);
        assertEquals("Đà Lạt", resp.district);
        assertEquals("Đà Lạt", resp.subregion);
        assertEquals("Lâm Đồng", resp.region);
        assertEquals("Việt Nam", resp.country);
        assertNull(resp.street);
        assertNull(resp.streetNumber);
        assertNull(resp.postalCode);
        assertEquals("Đà Lạt, Lâm Đồng, Việt Nam", resp.formattedAddress);
    }
}
