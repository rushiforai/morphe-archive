/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/test/java/app/zaxor/extension/spotify/SpotifyHiddenLabTest.java

package app.zaxor.extension.spotify;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class SpotifyHiddenLabTest {

    @Before
    public void resetState() {
        SpotifySettings.setMasterPaused(false);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_KARAOKE, false);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_TRANSCRIPT_PIP, false);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_PLAYBACK_UX, false);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_DJ_CAR, false);
    }

    @Test
    public void hiddenLabFlagsDefaultOffAndToggleLive() {
        assertFalse(SpotifyHooks.isLabKaraokeVocalRemovalEnabled());
        assertFalse(SpotifyHooks.isLabTranscriptAndPipEnabled());
        assertFalse(SpotifyHooks.isLabPlaybackUxEnabled());
        assertFalse(SpotifyHooks.isLabDjAndCarSignifiersEnabled());

        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_KARAOKE, true);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_TRANSCRIPT_PIP, true);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_PLAYBACK_UX, true);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_DJ_CAR, true);

        assertTrue(SpotifyHooks.isLabKaraokeVocalRemovalEnabled());
        assertTrue(SpotifyHooks.isLabTranscriptAndPipEnabled());
        assertTrue(SpotifyHooks.isLabPlaybackUxEnabled());
        assertTrue(SpotifyHooks.isLabDjAndCarSignifiersEnabled());
    }

    @Test
    public void masterPauseOverridesAllHiddenLabFlags() {
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_KARAOKE, true);
        SpotifySettings.setLabEnabled(SpotifySettings.KEY_LAB_PLAYBACK_UX, true);
        SpotifySettings.setMasterPaused(true);

        assertFalse(SpotifyHooks.isLabKaraokeVocalRemovalEnabled());
        assertFalse(SpotifyHooks.isLabPlaybackUxEnabled());
    }
}
