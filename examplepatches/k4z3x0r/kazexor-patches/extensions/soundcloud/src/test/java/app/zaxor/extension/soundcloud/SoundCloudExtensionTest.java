/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/test/java/app/zaxor/extension/soundcloud/SoundCloudExtensionTest.java

package app.zaxor.extension.soundcloud;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SoundCloudExtensionTest {

    @Before
    public void setUp() {
        SoundCloudSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(SoundCloudSettings.isFloatingPillEnabled());
        assertFalse(SoundCloudSettings.isApplied(SoundCloudPatchFeature.TELEMETRY_SHIELD));
        assertFalse(SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD));
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(SoundCloudSettings.isApplied(SoundCloudPatchFeature.TELEMETRY_SHIELD));
        assertTrue(SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = SoundCloudLinkSanitizer.sanitizeUrl("https://soundcloud.com/artist/track?si=abc123&utm_source=clipboard&fbclid=xyz");
        assertEquals("https://soundcloud.com/artist/track", clean);
        assertEquals("https://soundcloud.com/artist/track#t=2m05s",
                SoundCloudLinkSanitizer.appendPlaybackTimestampFragment(clean, 125_000L));
        assertTrue(SoundCloudLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(SoundCloudLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }

    @Test
    public void logarithmicSleepFadeCurveAndWaveformFilterBehaveCleanly() {
        assertEquals(1.0f, SoundCloudAudioStudio.computeLogarithmicFadeGain(25_000L, 20_000L), 0.0001f);
        assertEquals(0.0f, SoundCloudAudioStudio.computeLogarithmicFadeGain(0L, 20_000L), 0.0001f);
        float mid = SoundCloudAudioStudio.computeLogarithmicFadeGain(10_000L, 20_000L);
        assertTrue(mid > 0.1f && mid < 0.45f);

        java.util.List<String> comments = java.util.Arrays.asList("drop!", "fire!");
        assertEquals(2, SoundCloudHooks.filterWaveformComments(comments).size());
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.WAVEFORM_COMMENT_HIDER.id);
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.WAVEFORM_COMMENT_HIDER, true);
        assertTrue(SoundCloudHooks.filterWaveformComments(comments).isEmpty());
    }

    @Test
    public void newCleanRoomHooksAndSyncedLrcParserBehaveCleanly() {
        assertFalse(SoundCloudHooks.shouldSuppressConsentPopup());
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.CONSENT_POPUP_SUPPRESSOR.id);
        assertTrue(SoundCloudHooks.shouldSuppressConsentPopup());

        assertFalse(SoundCloudHooks.shouldHideCastIcon());
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.HIDE_CAST_ICON.id);
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.HIDE_CAST_ICON, true);
        assertTrue(SoundCloudHooks.shouldHideCastIcon());

        assertFalse(SoundCloudHooks.shouldHideMessageIcon());
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.HIDE_MESSAGE_ICON.id);
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.HIDE_MESSAGE_ICON, true);
        assertTrue(SoundCloudHooks.shouldHideMessageIcon());

        assertFalse(SoundCloudHooks.shouldEnableAndroidAutoHome());
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.ANDROID_AUTO_HOME.id);
        assertTrue(SoundCloudHooks.shouldEnableAndroidAutoHome());

        assertEquals(SoundCloudSettings.DEFAULT_ACCENT_ARGB, SoundCloudVisualStudio.resolveAccentColor(null));
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.CUSTOM_ACCENT_COLOR.id);
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.CUSTOM_ACCENT_COLOR, true);
        SoundCloudSettings.setCustomAccentArgb(0xFF00E5FF);
        assertEquals(0xFF00E5FF, SoundCloudVisualStudio.resolveAccentColor(null));

        assertEquals(2, SoundCloudLyricsOverlay.parseLrc("[00:12.34] First line\n[01:05.50] Second line\n[invalid] skip").size());
        assertTrue(SoundCloudLyricsOverlay.parseLrc("").isEmpty());

        assertEquals("https://on.soundcloud.com/abc123",
                SoundCloudLinkSanitizer.extractCleanUrlOnly(
                        "Listen to Track on SoundCloud: https://on.soundcloud.com/abc123?si=xyz&utm_source=clipboard"));
    }
}
