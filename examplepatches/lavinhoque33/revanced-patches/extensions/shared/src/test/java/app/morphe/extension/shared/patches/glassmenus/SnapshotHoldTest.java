/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class SnapshotHoldTest {
    @Test
    public void menuIsHiddenWhileTheFirstCopyIsInFlightAndShownTheMomentABackdropIsReady() {
        View menu = new View(RuntimeEnvironment.getApplication());
        SnapshotHold hold = new SnapshotHold(menu);

        assertTrue(hold.update(true, false));
        assertEquals(0f, menu.getAlpha(), 0f);
        assertTrue(hold.update(true, false));
        assertEquals(0f, menu.getAlpha(), 0f);

        assertFalse(hold.update(false, true));
        assertEquals(1f, menu.getAlpha(), 0f);
    }

    @Test
    public void slowCopyNeverShowsTheMenuWithoutItsBlurBecauseTheHoldHasNoTimerOfItsOwn() {
        View menu = new View(RuntimeEnvironment.getApplication());
        SnapshotHold hold = new SnapshotHold(menu);

        // A busy main thread can delay the first copy by a second; every update in between keeps the menu hidden.
        for (int update = 0; update < 100; update++) {
            assertTrue(hold.update(true, false));
            assertEquals(0f, menu.getAlpha(), 0f);
        }

        assertFalse(hold.update(false, true));
        assertEquals(1f, menu.getAlpha(), 0f);
    }

    @Test
    public void wakeUpComesAfterTheLongestWaitForACopyWhoseCallbackNeverCame() {
        assertTrue(SnapshotHold.WAKE_DELAY_MS > BlurRegion.MAX_SNAPSHOT_WAIT_MS);
        assertFalse(BlurRegion.isAwaitingSnapshot(true, 0, SnapshotHold.WAKE_DELAY_MS));
    }

    @Test
    public void lostCopyReleasesTheMenuAndAReadyBackdropNeverHoldsItAgain() {
        View lost = new View(RuntimeEnvironment.getApplication());
        SnapshotHold lostHold = new SnapshotHold(lost);
        assertTrue(lostHold.update(true, false));
        assertFalse(lostHold.update(false, false));
        assertEquals(1f, lost.getAlpha(), 0f);
        assertFalse(lostHold.update(true, false));

        View shown = new View(RuntimeEnvironment.getApplication());
        SnapshotHold shownHold = new SnapshotHold(shown);
        assertFalse(shownHold.update(false, true));
        // A later re-copy (for example the window changed size) must not hide a menu that is already on screen.
        assertFalse(shownHold.update(true, false));
        assertEquals(1f, shown.getAlpha(), 0f);
    }

    @Test
    public void releaseGivesBackTheAlphaItSetAndNeverOverwritesAValueTheAppSetMeanwhile() {
        Context context = RuntimeEnvironment.getApplication();
        View dimmed = new View(context);
        dimmed.setAlpha(0.6f);
        SnapshotHold dimmedHold = new SnapshotHold(dimmed);
        assertTrue(dimmedHold.update(true, false));
        dimmedHold.release();
        assertEquals(0.6f, dimmed.getAlpha(), 0f);

        // A restore releases the menu; the next update holds it again while its copy is in flight.
        assertTrue(dimmedHold.update(true, false));
        assertEquals(0f, dimmed.getAlpha(), 0f);

        View taken = new View(context);
        SnapshotHold takenHold = new SnapshotHold(taken);
        assertTrue(takenHold.update(true, false));
        taken.setAlpha(0.3f);
        takenHold.release();
        assertEquals(0.3f, taken.getAlpha(), 0f);
    }

    @Test
    public void menuThatIsShownAgainStartsWithAFreshHold() {
        View menu = new View(RuntimeEnvironment.getApplication());
        SnapshotHold hold = new SnapshotHold(menu);
        assertFalse(hold.update(false, true));

        hold.reset();
        assertTrue(hold.update(true, false));
        assertEquals(0f, menu.getAlpha(), 0f);

        hold.reset();
        assertEquals(1f, menu.getAlpha(), 0f);
    }
}
