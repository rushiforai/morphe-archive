// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixWaveRStudioTest.java
package app.zaxor.extension.netflix;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class NetflixWaveRStudioTest {

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
    }

    @After
    public void tearDown() {
        NetflixSettings.clearTestState();
    }

    @Test
    public void testGrayscaleAndFontScaleNeverTouchPlayerActivity() {
        // Browse screens allow grayscale & scaled font; PlayerActivity ALWAYS stays untouched for Widevine L1 safety
        assertTrue(NetflixWaveRStudio.shouldApplyGrayscale(true, false));
        assertFalse(NetflixWaveRStudio.shouldApplyGrayscale(true, true));
        assertFalse(NetflixWaveRStudio.shouldApplyGrayscale(false, false));

        assertEquals(1.15f, NetflixWaveRStudio.resolveEffectiveFontScale(true, false, 115), 0.001f);
        assertEquals(1.0f, NetflixWaveRStudio.resolveEffectiveFontScale(true, true, 115), 0.001f);
        assertEquals(0.85f, NetflixWaveRStudio.resolveEffectiveFontScale(true, false, 50), 0.001f);
        assertEquals(1.25f, NetflixWaveRStudio.resolveEffectiveFontScale(true, false, 200), 0.001f);
        assertEquals(1.0f, NetflixWaveRStudio.resolveEffectiveFontScale(false, false, 120), 0.001f);
    }

    @Test
    public void testSettingsClampingAndBackupRoundTrip() {
        NetflixSettings.markApplied(NetflixPatchFeature.GRAYSCALE_BROWSE_MODE.id);
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE.id);
        NetflixSettings.markApplied(NetflixPatchFeature.STORAGE_ARTWORK_CLEANER.id);

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.GRAYSCALE_BROWSE_MODE, true);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE, true);
        NetflixSettings.setBrowseFontScalePct(120);
        assertEquals(120, NetflixSettings.getBrowseFontScalePct());

        NetflixSettings.setBrowseFontScalePct(999);
        assertEquals(125, NetflixSettings.getBrowseFontScalePct());
        NetflixSettings.setBrowseFontScalePct(10);
        assertEquals(85, NetflixSettings.getBrowseFontScalePct());
        NetflixSettings.setBrowseFontScalePct(115);

        String exported = NetflixSettings.exportJson();
        assertTrue(exported.contains("nf_grayscale_browse_mode"));
        assertTrue(exported.contains("nf_browse_font_scale_pct"));

        NetflixSettings.resetAllToDefaults();
        assertFalse(NetflixSettings.isActive(NetflixPatchFeature.GRAYSCALE_BROWSE_MODE));
        assertEquals(100, NetflixSettings.getBrowseFontScalePct());

        int restored = NetflixSettings.importJson(exported);
        assertTrue(restored >= 3);
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.GRAYSCALE_BROWSE_MODE));
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE));
        assertEquals(115, NetflixSettings.getBrowseFontScalePct());
    }

    @Test
    public void testArtworkCacheCleanerProtectsDrmOfflineAndLoginFiles() throws Exception {
        File tmpRoot = Files.createTempDirectory("nf-wave-r-cache").toFile();
        try {
            File artDir = new File(tmpRoot, "image_cache");
            assertTrue(artDir.mkdirs());
            File thumb = new File(artDir, "poster_01.webp");
            try (FileOutputStream fos = new FileOutputStream(thumb)) {
                fos.write(new byte[4096]);
            }

            File drmDir = new File(tmpRoot, "widevine_drm");
            assertTrue(drmDir.mkdirs());
            File license = new File(drmDir, "l1_cert.bin");
            try (FileOutputStream fos = new FileOutputStream(license)) {
                fos.write(new byte[2048]);
            }

            File offlineDir = new File(tmpRoot, "offline_downloads");
            assertTrue(offlineDir.mkdirs());
            File ep = new File(offlineDir, "ep01.nfv");
            try (FileOutputStream fos = new FileOutputStream(ep)) {
                fos.write(new byte[8192]);
            }

            assertEquals(4096L, NetflixWaveRStudio.measureCleanableCacheBytes(tmpRoot));
            long reclaimed = NetflixWaveRStudio.cleanSafeCacheDirs(tmpRoot);
            assertEquals(4096L, reclaimed);
            assertFalse("Artwork cache file should be cleaned", thumb.exists());
            assertTrue("Widevine DRM file must remain protected", license.exists());
            assertTrue("Offline download file must remain protected", ep.exists());
            assertEquals("4.0 KB", NetflixWaveRStudio.formatBytes(4096L));
        } finally {
            deleteRecursively(tmpRoot);
        }
    }

    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursively(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
