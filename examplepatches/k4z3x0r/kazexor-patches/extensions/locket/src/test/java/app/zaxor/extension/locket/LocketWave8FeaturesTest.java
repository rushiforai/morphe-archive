// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave8FeaturesTest.java
// Java / JUnit 4 / Comprehensive JVM unit tests for Wave 8 (3D LUT, EXIF, Drafts, Favorites, Streak Guard, Gestures, I18N)

package app.zaxor.extension.locket;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public final class LocketWave8FeaturesTest {

    @Rule
    public final TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void cubeParserParses3DIdentityAndInversionAccurately() throws IOException {
        String invertCube = ""
                + "TITLE \"Invert 2x2x2\"\n"
                + "# comment line\n"
                + "LUT_3D_SIZE 2\n"
                + "1.0 1.0 1.0\n"
                + "0.0 1.0 1.0\n"
                + "1.0 0.0 1.0\n"
                + "0.0 0.0 1.0\n"
                + "1.0 1.0 0.0\n"
                + "0.0 1.0 0.0\n"
                + "1.0 0.0 0.0\n"
                + "0.0 0.0 0.0\n";
        LocketLutEngine.LutTable table = LocketLutEngine.parseCubeText(invertCube, "Fallback");
        assertEquals("Invert 2x2x2", table.title);
        assertTrue(table.is3D);
        assertEquals(2, table.size);

        // Pure red (255,0,0) -> cyan (0,255,255); black (0,0,0) -> white (255,255,255)
        int[] pixels = new int[]{0xFFFF0000, 0xFF000000, 0xFF808080};
        LocketLutEngine.applyTableToPixels(pixels, table, 1.0f);
        assertEquals(0xFF00FFFF, pixels[0]);
        assertEquals(0xFFFFFFFF, pixels[1]);
        assertEquals(0xFF7F7F7F, pixels[2]);
    }

    @Test
    public void cubeParserParses1DLutAndRejectsCorruptFiles() throws IOException {
        String lut1d = "TITLE \"Half\"\nLUT_1D_SIZE 2\n0.0 0.0 0.0\n0.5 0.5 0.5\n";
        LocketLutEngine.LutTable table = LocketLutEngine.parseCubeText(lut1d, "Fallback");
        assertFalse(table.is3D);
        assertEquals(2, table.size);

        int[] px = new int[]{0xFFFFFFFF};
        LocketLutEngine.applyTableToPixels(px, table, 1.0f);
        assertEquals(0xFF808080, px[0]);

        boolean threw = false;
        try {
            LocketLutEngine.parseCubeText("LUT_3D_SIZE 17\n0 0 0\n", "Bad");
        } catch (IOException expected) {
            threw = true;
        }
        assertTrue("Incomplete .cube must fail cleanly", threw);
    }

    @Test
    public void allFourBuiltinCinema3DLutsSynthesizeAndTransformPixels() {
        String[] presets = {
                LocketLutEngine.LUT_KODAK_2383,
                LocketLutEngine.LUT_FUJI_ETERNA,
                LocketLutEngine.LUT_TOKYO_NEON,
                LocketLutEngine.LUT_PASTEL_DREAM,
        };
        for (String p : presets) {
            LocketLutEngine.LutTable table = LocketLutEngine.resolveTable(p);
            assertNotNull("Built-in LUT missing: " + p, table);
            assertTrue(table.is3D);
            assertEquals(17, table.size);

            int[] px = new int[]{0xFF3A6EA5, 0xFFD99A6C, 0xFF202024};
            int before0 = px[0];
            LocketLutEngine.applyTableToPixels(px, table, 0.85f);
            assertNotEquals("LUT " + p + " must visibly shift pixels", before0, px[0]);
        }
    }

    @Test
    public void exifOpticalSpecFormatsRealCameraTagsCleanly() {
        String full = LocketExifMetadata.formatOpticalSpec("23", "540/100", "17/10", "0.0083333", "100");
        assertEquals("23mm  f/1.7  1/120s  ISO 100", full);

        String fallbackFocal = LocketExifMetadata.formatOpticalSpec(null, "600/100", "1.8", "1/60", "400");
        assertEquals("25mm  f/1.8  1/60s  ISO 400", fallbackFocal);

        String empty = LocketExifMetadata.formatOpticalSpec(null, null, null, null, null);
        assertEquals("", empty);
    }

    @Test
    public void favoritesStorePersistsSearchAndToggleAcrossReloads() throws IOException {
        File dir = tempFolder.newFolder("fav_store");
        LocketFavoritesStore.initDir(dir);

        LocketBulkSaveManager.MomentItem m1 = new LocketBulkSaveManager.MomentItem(
                "mom_001", "uid_alice", "", "", 1765000000000L, "Cà phê Đà Lạt chill"
        );
        LocketBulkSaveManager.MomentItem m2 = new LocketBulkSaveManager.MomentItem(
                "mom_002", "uid_bob", "", "", 1765003600000L, "Tokyo night"
        );

        assertTrue(LocketFavoritesStore.toggleFavorite(null, m1, "Thủy Vũ"));
        assertTrue(LocketFavoritesStore.toggleFavorite(null, m2, "Minh Anh"));
        assertTrue(LocketFavoritesStore.isFavorite("mom_001"));

        // Force fresh reload from disk
        File dummy = tempFolder.newFolder("dummy_dir");
        LocketFavoritesStore.initDir(dummy);
        LocketFavoritesStore.initDir(dir);

        List<LocketFavoritesStore.FavoriteItem> all = LocketFavoritesStore.listFavorites(null, "");
        assertEquals(2, all.size());
        assertEquals("mom_002", all.get(0).uid); // newest first

        List<LocketFavoritesStore.FavoriteItem> filtered = LocketFavoritesStore.listFavorites(null, "đà lạt");
        assertEquals(1, filtered.size());
        assertEquals("Thủy Vũ", filtered.get(0).authorName);

        assertFalse(LocketFavoritesStore.toggleFavorite(null, m1, "Thủy Vũ"));
        assertFalse(LocketFavoritesStore.isFavorite("mom_001"));
    }

    @Test
    public void streakGuardComputesActiveAndOpenStreaksCorrectly() {
        ZoneId utc = ZoneId.of("UTC");
        LocalDate today = LocalDate.of(2026, 12, 6);
        long t0 = today.atTime(10, 0).atZone(utc).toInstant().toEpochMilli();
        long t1 = today.minusDays(1).atTime(18, 0).atZone(utc).toInstant().toEpochMilli();
        long t2 = today.minusDays(2).atTime(20, 0).atZone(utc).toInstant().toEpochMilli();
        long t4 = today.minusDays(4).atTime(12, 0).atZone(utc).toInstant().toEpochMilli();

        List<LocketBulkSaveManager.MomentItem> active = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("a", "u", "", "", t0, ""),
                new LocketBulkSaveManager.MomentItem("b", "u", "", "", t1, ""),
                new LocketBulkSaveManager.MomentItem("c", "u", "", "", t2, ""),
                new LocketBulkSaveManager.MomentItem("d", "u", "", "", t4, "")
        );
        LocketStreakGuard.StreakStatus s1 = LocketStreakGuard.computeStreakStatus(active, today, utc);
        assertTrue(s1.postedToday);
        assertEquals(3, s1.currentStreakDays);
        assertEquals(1, s1.todayMomentsCount);

        // Today not posted yet, but yesterday & day before posted -> open 2-day streak warning!
        List<LocketBulkSaveManager.MomentItem> openStreak = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("b", "u", "", "", t1, ""),
                new LocketBulkSaveManager.MomentItem("c", "u", "", "", t2, "")
        );
        LocketStreakGuard.StreakStatus s2 = LocketStreakGuard.computeStreakStatus(openStreak, today, utc);
        assertFalse(s2.postedToday);
        assertEquals(2, s2.currentStreakDays);

        LocketStreakGuard.StreakStatus empty = LocketStreakGuard.computeStreakStatus(Collections.emptyList(), today, utc);
        assertFalse(empty.postedToday);
        assertEquals(0, empty.currentStreakDays);

        // Self-post optimistic streak progression
        assertEquals(1, LocketStreakGuard.computeNextStreakAfterSelfPost("", 0, today));
        assertEquals(5, LocketStreakGuard.computeNextStreakAfterSelfPost(today.toString(), 5, today));
        assertEquals(6, LocketStreakGuard.computeNextStreakAfterSelfPost(today.minusDays(1).toString(), 5, today));
        assertEquals(1, LocketStreakGuard.computeNextStreakAfterSelfPost(today.minusDays(3).toString(), 5, today));
    }

    @Test
    public void cameraGesturesThresholdsScaleMonotonically() {
        float light = LocketCameraGestures.resolveThresholdG(LocketCameraGestures.SENS_LIGHT);
        float medium = LocketCameraGestures.resolveThresholdG(LocketCameraGestures.SENS_MEDIUM);
        float strong = LocketCameraGestures.resolveThresholdG(LocketCameraGestures.SENS_STRONG);
        assertTrue(light < medium && medium < strong);

        // At rest (~1.0G) must NEVER trigger any sensitivity
        assertFalse(LocketCameraGestures.isShakeExceedingThreshold(0f, 9.81f, 0f, LocketCameraGestures.SENS_LIGHT));
        // Strong wrist flick (~3.6G) triggers all sensitivities
        assertTrue(LocketCameraGestures.isShakeExceedingThreshold(28f, 22f, 5f, LocketCameraGestures.SENS_STRONG));
    }

    @Test
    public void wave8FeaturesAndOptionsHaveFullVietnameseI18nCoverage() {
        Locale prev = Locale.getDefault();
        Locale.setDefault(new Locale("vi", "VN"));
        try {
            LocketPatchFeature[] wave8 = {
                    LocketPatchFeature.CUSTOM_LUT_3D_STUDIO,
                    LocketPatchFeature.EXIF_WATERMARK_SIGNATURE,
                    LocketPatchFeature.LOCAL_DRAFTS_VAULT,
                    LocketPatchFeature.DOODLE_BLUR_EDITOR,
                    LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES,
                    LocketPatchFeature.VIP_WIDGET_STUDIO,
                    LocketPatchFeature.CAMERA_GESTURES_REMOTE,
            };
            for (LocketPatchFeature f : wave8) {
                assertNotEquals("Missing VI title for " + f.id, f.title, LocketI18n.featureTitle(f));
                assertNotEquals("Missing VI subtitle for " + f.id, f.subtitle, LocketI18n.featureSubtitle(f));
                for (LocketPatchOption opt : LocketPatchOption.forFeature(f)) {
                    assertNotEquals("Missing VI option title for " + opt.id, opt.title, LocketI18n.optionTitle(opt));
                    assertNotEquals("Missing VI option subtitle for " + opt.id, opt.subtitle, LocketI18n.optionSubtitle(opt));
                }
            }
        } finally {
            Locale.setDefault(prev);
        }
    }
}
