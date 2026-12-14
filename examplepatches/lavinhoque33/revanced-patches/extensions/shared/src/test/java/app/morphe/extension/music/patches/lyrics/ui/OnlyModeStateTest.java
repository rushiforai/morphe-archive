/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.lyrics.ui;

import static app.morphe.extension.music.patches.lyrics.ui.LyricsPanelView.OnlyMode.BOTH;
import static app.morphe.extension.music.patches.lyrics.ui.LyricsPanelView.OnlyMode.NONE;
import static app.morphe.extension.music.patches.lyrics.ui.LyricsPanelView.OnlyMode.ROMA;
import static app.morphe.extension.music.patches.lyrics.ui.LyricsPanelView.OnlyMode.TRANS;
import static app.morphe.extension.music.patches.lyrics.ui.OnlyModeState.Side.ROMANIZE;
import static app.morphe.extension.music.patches.lyrics.ui.OnlyModeState.Side.TRANSLATE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OnlyModeStateTest {
    @Test
    public void translationSkipBeforeRomanizationLeavesOnlyRomanizationVisible() {
        OnlyModeState state = new OnlyModeState();

        assertEquals(NONE, state.skip(TRANSLATE, true, false));
        assertEquals(ROMA, state.afterSuccess(ROMANIZE, true));
        assertEquals(ROMA, state.enterDual(false, true));
    }

    @Test
    public void romanizationSkipAfterTranslationRestoresTranslationOnly() {
        OnlyModeState state = new OnlyModeState();

        assertEquals(TRANS, state.skip(ROMANIZE, true, true));
        assertEquals(NONE, state.afterClear(TRANSLATE, true));
    }

    @Test
    public void activeModesCanResumeAfterBothSkippedThePreviousTrack() {
        OnlyModeState state = new OnlyModeState();
        state.skip(TRANSLATE, true, false);
        assertEquals(NONE, state.skip(ROMANIZE, true, false));
        assertEquals(NONE, state.enterDual(false, false));

        state.reset();

        assertEquals(BOTH, state.afterSuccess(TRANSLATE, true));
        assertEquals(BOTH, state.afterSuccess(ROMANIZE, true));
    }

    @Test
    public void otherSidesFailureDoesNotClearModeWaitingForTheNextTrack() {
        OnlyModeState state = new OnlyModeState();
        state.skip(ROMANIZE, true, false);

        assertFalse(state.dualClaimed(true, true));
        assertEquals(NONE, state.afterClear(TRANSLATE, true));

        state.reset();

        assertEquals(ROMA, state.afterSuccess(ROMANIZE, false));
    }

    @Test
    public void retryOnSameTrackCanRejoinTheOtherMode() {
        OnlyModeState state = new OnlyModeState();
        state.skip(TRANSLATE, true, true);

        state.begin(TRANSLATE);

        assertTrue(state.dualClaimed(true, true));
        assertEquals(BOTH, state.afterSuccess(TRANSLATE, true));
    }
}
