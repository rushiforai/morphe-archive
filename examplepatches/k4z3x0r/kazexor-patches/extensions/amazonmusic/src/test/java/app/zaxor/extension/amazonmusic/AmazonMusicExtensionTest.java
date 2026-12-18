/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/test/java/app/zaxor/extension/amazonmusic/AmazonMusicExtensionTest.java

package app.zaxor.extension.amazonmusic;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AmazonMusicExtensionTest {

    @Before
    public void setUp() {
        AmazonMusicSettings.resetForTesting();
    }

    @Test
    public void linkSanitizerStripsAmazonTrackingParamsAndPreservesTrackPath() {
        String dirty = "https://music.amazon.com/albums/B0EXAMPLE?marketplaceId=ATVPDKIKX0DER&ref=dm_sh_abc&tag=amzn-20&utm_source=share&trackAsin=B0TRACK123";
        String clean = AmazonMusicLinkSanitizer.sanitizeUrl(dirty);
        assertEquals("https://music.amazon.com/albums/B0EXAMPLE?trackAsin=B0TRACK123", clean);
    }

    @Test
    public void phishingGuardDetectsPunycodeAndRawPublicIp() {
        assertTrue(AmazonMusicLinkSanitizer.isSuspiciousPhishingUrl("https://xn--amzon-9sa.com/login"));
        assertTrue(AmazonMusicLinkSanitizer.isSuspiciousPhishingUrl("http://203.0.113.42/claim"));
        assertFalse(AmazonMusicLinkSanitizer.isSuspiciousPhishingUrl("https://music.amazon.com/home"));
    }

    @Test
    public void strictIsAppliedGatingAndFloatingPillDefaultOff() {
        assertFalse(AmazonMusicSettings.isFloatingPillEnabled());
        assertFalse(AmazonMusicSettings.isActive(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO));
        AmazonMusicSettings.markApplied(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO.id);
        assertTrue(AmazonMusicSettings.isActive(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO));
        AmazonMusicSettings.setFeatureEnabled(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO, false);
        assertFalse(AmazonMusicSettings.isActive(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO));
    }
}
