// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketCleanRoomTest.java
// Java / Pure JVM JUnit 4 / Behavioral unit tests for KazeXor clean-room Locket AccentColorEngine, UsernameLookup, and MediaListenerService

package app.zaxor.extension.locket;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public final class LocketCleanRoomTest {

    @Before
    public void setUp() {
        LocketUsernameLookup.clearUidCacheForTest();
    }

    @After
    public void tearDown() {
        LocketUsernameLookup.clearUidCacheForTest();
    }

    @Test
    public void accentColorEngine_wcagContrastAndReadableInkSelection() {
        assertEquals(21.0, LocketAccentColorEngine.contrastRatio(0xFFFFFFFF, 0xFF000000), 0.05);
        assertEquals(1.0, LocketAccentColorEngine.contrastRatio(0xFFFFD871, 0xFFFFD871), 0.001);

        // Bright surfaces pick dark ink; obsidian picks white ink
        assertEquals(LocketAccentColorEngine.INK_DARK_ARGB, LocketAccentColorEngine.pickReadableOnColor(0xFFFFD871));
        assertEquals(LocketAccentColorEngine.INK_DARK_ARGB, LocketAccentColorEngine.pickReadableOnColor(0xFF19F1FF));
        assertEquals(LocketAccentColorEngine.INK_LIGHT_ARGB, LocketAccentColorEngine.pickReadableOnColor(0xFF000000));

        // Every swatch achieves WCAG AA (>= 4.5:1) with its automatically selected ink
        for (LocketAccentColorEngine.PaletteSwatch swatch : LocketAccentColorEngine.PaletteSwatch.values()) {
            int ink = LocketAccentColorEngine.pickReadableOnColor(swatch.argb);
            double ratio = LocketAccentColorEngine.contrastRatio(ink, swatch.argb);
            assertTrue("Swatch " + swatch.hex + " contrast too low: " + ratio, ratio >= 4.5);
        }

        // Alpha & midpoint linear interpolation
        assertEquals(0x26FF2D65, LocketAccentColorEngine.withAlpha(0xFFFF2D65, 0x26));
        assertEquals(0xFF808080, LocketAccentColorEngine.lerpColor(0xFF000000, 0xFFFFFFFF, 0.5f));
    }

    @Test
    public void usernameLookup_jsonTreeExtractionLruTtlCacheAndHostAllowlist() {
        // Deep nested __NEXT_DATA__ JSON extraction
        String nestedNextData = "<html><script id=\"__NEXT_DATA__\" type=\"application/json\">"
                + "{\"props\":{\"pageProps\":{\"profile\":{\"meta\":{\"userUid\":\"KazeXorUid_2026_99\"}}}}}"
                + "</script></html>";
        assertEquals("KazeXorUid_2026_99", LocketUsernameLookup.extractUidFromHtml(nestedNextData));

        // TTL LRU cache hit and expiration
        LocketUsernameLookup.cachePutUid("KazeLab", "UidAlpha12345", 1_000L);
        assertEquals("UidAlpha12345", LocketUsernameLookup.cacheGetUid("kazelab", 500_000L));
        assertNull(LocketUsernameLookup.cacheGetUid("kazelab", 700_000L));

        // Strict HTTPS allowlist blocks arbitrary hosts while trusting Locket & Firebase APIs
        assertTrue(LocketUsernameLookup.isAllowedLocketApiHost("api.locketcamera.com"));
        assertTrue(LocketUsernameLookup.isAllowedLocketApiHost("us-central1-locket.cloudfunctions.net"));
        assertFalse(LocketUsernameLookup.isAllowedLocketApiHost("evil-locketcamera.com"));
        assertFalse(LocketUsernameLookup.isAllowedLocketApiHost("127.0.0.1"));
        assertFalse(LocketUsernameLookup.isAllowedLocketApiHost(""));
    }

    @Test
    public void mediaListenerService_unifiedNotificationAccessMatchingAndMusicPackages() {
        String enabled = "com.other/foo.Bar:com.locket.Locket/app.zaxor.extension.locket.LocketMediaListenerService";
        assertTrue(LocketMediaListenerService.matchesEnabledListeners(enabled, "com.locket.Locket"));
        assertFalse(LocketMediaListenerService.matchesEnabledListeners("com.other/foo.Bar", "com.locket.Locket"));

        assertTrue(LocketMediaListenerService.isLikelyMusicPackage("com.google.android.apps.youtube.music"));
        assertTrue(LocketMediaListenerService.isLikelyMusicPackage("app.rvx.android.apps.youtube.music"));
        assertTrue(LocketMediaListenerService.isLikelyMusicPackage("com.spotify.music"));
        assertTrue(LocketMediaListenerService.isLikelyMusicPackage("com.zing.mp3"));
        assertFalse(LocketMediaListenerService.isLikelyMusicPackage("com.android.settings"));
    }
}
