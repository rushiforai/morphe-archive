/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/test/java/app/zaxor/extension/threads/ThreadsExtensionTest.java

package app.zaxor.extension.threads;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ThreadsExtensionTest {

    @Before
    public void setUp() {
        ThreadsSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertEquals(66, ThreadsPatchFeature.values().length);
        assertFalse(ThreadsSettings.isFloatingPillEnabled());
        assertFalse(ThreadsSettings.isApplied(ThreadsPatchFeature.TELEMETRY_SHIELD));
        assertFalse(ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD));
        ThreadsSettings.markApplied(ThreadsPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(ThreadsSettings.isApplied(ThreadsPatchFeature.TELEMETRY_SHIELD));
        assertTrue(ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerUnwrapsThreadsShimsStripsXmtAndDetectsPunycode() {
        String shim = "https://l.threads.com/?u=https%3A%2F%2Fwww.threads.com%2F%40kazexor%2Fpost%2FC9abc%3Fxmt%3DAQGz123%26igshid%3Dxyz%26fbclid%3Dfb1&e=AT1";
        assertEquals("https://www.threads.com/@kazexor/post/C9abc", ThreadsLinkSanitizer.sanitizeUrl(shim));
        String netShim = "https://l.threads.net/?u=https%3A%2F%2Fexample.com%2Farticle%3Fid%3D7%26utm_source%3Dthreads";
        assertEquals("https://example.com/article?id=7", ThreadsLinkSanitizer.sanitizeUrl(netShim));
        String inline = "Read https://www.threads.com/@dev/post/1?xmt=secret123&slof=1 today";
        assertEquals("Read https://www.threads.com/@dev/post/1 today",
                ThreadsLinkSanitizer.sanitizeTextWithLinks(inline));
        assertTrue(ThreadsLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(ThreadsLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }

    @Test
    public void losslessExifScrubberStripsApp1AndPreservesScanPayload() {
        byte[] sampleJpeg = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xE0, 0x00, 0x04, 0x4A, 0x46,
                (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 0x45, 0x78, 0x69, 0x66,
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x02, 0x11, 0x22,
                (byte) 0xFF, (byte) 0xD9
        };
        byte[] expected = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xE0, 0x00, 0x04, 0x4A, 0x46,
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x02, 0x11, 0x22,
                (byte) 0xFF, (byte) 0xD9
        };
        assertArrayEquals(expected, ThreadsHooks.stripJpegExifMetadata(sampleJpeg));
    }

    @Test
    public void tigonFilterBlocksInjectedAdsWhenActive() {
        String adUrl = "https://i.instagram.com/api/v1/feed/text_post_app_injected_media/?reel_ids=1";
        assertEquals(adUrl, ThreadsHooks.filterTigonUrl(adUrl));
        ThreadsSettings.markApplied(ThreadsPatchFeature.META_AI_DECLUTTER.id);
        assertEquals("https://127.0.0.1:9/x0r-blocked", ThreadsHooks.filterTigonUrl(adUrl));
    }

    @Test
    public void expansionHooksHandleSimRegionMaxQualityAndScreenshotShield() {
        assertEquals("", ThreadsHooks.interceptSimCountryIso(null));
        assertFalse(ThreadsHooks.shouldSuppressAdvertisingId());
        assertFalse(ThreadsHooks.shouldBlockScreenshotDetection());

        ThreadsSettings.markApplied(ThreadsPatchFeature.ZERO_AD_ID.id);
        assertTrue(ThreadsHooks.shouldSuppressAdvertisingId());

        ThreadsSettings.markApplied(ThreadsPatchFeature.DISABLE_SCREENSHOT_DETECTION.id);
        assertTrue(ThreadsHooks.shouldBlockScreenshotDetection());

        String thumbUrl = "https://scontent.cdninstagram.com/v/t51.2885-19/s150x150/avatar.jpg";
        assertEquals("https://scontent.cdninstagram.com/v/t51.2885-19/avatar.jpg",
                ThreadsHooks.upgradeToFullResUrl(thumbUrl));
        ThreadsSettings.markApplied(ThreadsPatchFeature.MAX_IMAGE_QUALITY.id);
        assertEquals("https://scontent.cdninstagram.com/v/t51.2885-19/avatar.jpg",
                ThreadsHooks.filterTigonUrl(thumbUrl));
    }
}
