/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class FloatingMenuEntranceTest {
    private static final float DELTA = 0.0001f;

    /** Stands in for the animator: the tests have no frames, so they end the motion by hand. */
    private static final class FakeMotion implements FloatingMenuEntrance.Motion {
        int plays;
        int cancels;
        private Runnable onEnd;

        @Override
        public void play(View target, float alpha, float scaleX, float scaleY, Runnable onEnd) {
            plays++;
            this.onEnd = onEnd;
        }

        @Override
        public void cancel() {
            cancels++;
            complete();
        }

        void complete() {
            Runnable end = onEnd;
            onEnd = null;
            if (end != null) end.run();
        }
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }

    /** A popup of the feed menu: the view that fills the window, a wrapper below it, and the glass panel. */
    private static final class Menu {
        final FrameLayout target = new FrameLayout(context());
        final FrameLayout wrapper = new FrameLayout(context());
        final View panel = new View(context());

        Menu() {
            target.addView(wrapper);
            wrapper.addView(panel);
        }
    }

    @Test
    public void menuIsHiddenAndSmallFromTheStartAndPlaysOnlyAfterItsFirstFrameHasBeenChecked() {
        View target = new View(context());
        FakeMotion motion = new FakeMotion();

        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(target, motion);

        assertEquals(0f, target.getAlpha(), DELTA);
        assertEquals(FloatingMenuEntrance.START_SCALE, target.getScaleX(), DELTA);
        assertEquals(FloatingMenuEntrance.START_SCALE, target.getScaleY(), DELTA);
        assertEquals(0, motion.plays);
        assertEquals(FloatingMenuEntrance.State.ARMED, entrance.getState());

        entrance.onFrameChecked();

        assertEquals(1, motion.plays);
        assertEquals(FloatingMenuEntrance.State.RUNNING, entrance.getState());

        // A frame that is checked twice never plays the entrance twice.
        entrance.onFrameChecked();
        assertEquals(1, motion.plays);

        motion.complete();

        assertEquals(FloatingMenuEntrance.State.DONE, entrance.getState());
        assertEquals(1f, target.getAlpha(), DELTA);
        assertEquals(1f, target.getScaleX(), DELTA);
        assertEquals(1f, target.getScaleY(), DELTA);
    }

    @Test
    public void viewEndsWithTheStockAlphaAndScaleItHadBeforeTheEntrance() {
        View target = new View(context());
        target.setAlpha(0.8f);
        target.setScaleX(1.1f);
        target.setScaleY(1.2f);
        FakeMotion motion = new FakeMotion();

        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(target, motion);

        assertEquals(0.99f, target.getScaleX(), DELTA);
        assertEquals(1.08f, target.getScaleY(), DELTA);

        entrance.onFrameChecked();
        motion.complete();

        assertEquals(0.8f, target.getAlpha(), DELTA);
        assertEquals(1.1f, target.getScaleX(), DELTA);
        assertEquals(1.2f, target.getScaleY(), DELTA);
    }

    @Test
    public void glassHoldParksTheEntranceAndTheMenuFadesInOnlyWhenItsBlurHasLanded() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);
        SnapshotHold hold = new SnapshotHold(menu.panel);

        assertTrue(hold.update(true, false));
        // The entrance hides the whole menu, so the hold writes no alpha of its own.
        assertEquals(1f, menu.panel.getAlpha(), DELTA);
        assertEquals(0f, menu.target.getAlpha(), DELTA);
        assertEquals(1, entrance.getHolds());

        entrance.onFrameChecked();
        assertEquals(0, motion.plays);

        // A first open on a busy main thread: the copy stays in flight for many frames.
        for (int frame = 0; frame < 100; frame++) {
            assertTrue(hold.update(true, false));
        }
        assertEquals(0, motion.plays);
        assertEquals(0f, menu.target.getAlpha(), DELTA);

        assertFalse(hold.update(false, true));

        assertEquals(1, motion.plays);
        assertEquals(0, entrance.getHolds());
        assertEquals(1f, menu.panel.getAlpha(), DELTA);
        motion.complete();
        assertEquals(1f, menu.target.getAlpha(), DELTA);
        assertEquals(1f, menu.target.getScaleX(), DELTA);
    }

    @Test
    public void hungCopyThatIsGivenUpStillLetsTheMenuFadeIn() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);
        SnapshotHold hold = new SnapshotHold(menu.panel);

        assertTrue(hold.update(true, false));
        entrance.onFrameChecked();
        assertEquals(0, motion.plays);

        // The copy never landed, and the region has given it up.
        assertFalse(hold.update(false, false));

        assertEquals(1, motion.plays);
        assertEquals(1f, menu.panel.getAlpha(), DELTA);
    }

    @Test
    public void holdThatEndsBeforeTheFirstFrameCheckStillWaitsForTheFrame() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);
        SnapshotHold hold = new SnapshotHold(menu.panel);

        assertTrue(hold.update(true, false));
        assertFalse(hold.update(false, true));
        assertEquals(0, motion.plays);

        entrance.onFrameChecked();

        assertEquals(1, motion.plays);
    }

    @Test
    public void menuWithoutGlassStartsRightAfterItsFirstFrame() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);

        // No hold took place on the first frame.
        entrance.onFrameChecked();

        assertEquals(1, motion.plays);
    }

    @Test
    public void menuClosedWhileItWaitsForItsBlurIsRestoredAndNeverStartsLater() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);
        SnapshotHold hold = new SnapshotHold(menu.panel);
        assertTrue(hold.update(true, false));
        entrance.onFrameChecked();

        entrance.onDetached();

        assertEquals(FloatingMenuEntrance.State.DONE, entrance.getState());
        assertEquals(1f, menu.target.getAlpha(), DELTA);
        assertEquals(1f, menu.target.getScaleX(), DELTA);
        assertEquals(1f, menu.target.getScaleY(), DELTA);
        assertNull(FloatingMenuEntrance.park(menu.panel));

        // The glass lets go of the menu afterwards, as it does when the window goes away.
        hold.reset();
        entrance.unpark();

        assertEquals(0, motion.plays);
        assertEquals(0, motion.cancels);
        assertEquals(1f, menu.target.getAlpha(), DELTA);
    }

    @Test
    public void menuClosedDuringItsEntranceStopsTheMotionAndLeavesNoStaleAlphaOrScale() {
        View target = new View(context());
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(target, motion);
        entrance.onFrameChecked();
        target.setAlpha(0.3f);
        target.setScaleX(0.95f);
        target.setScaleY(0.95f);

        entrance.onDetached();

        assertEquals(1, motion.cancels);
        assertEquals(FloatingMenuEntrance.State.DONE, entrance.getState());
        assertEquals(1f, target.getAlpha(), DELTA);
        assertEquals(1f, target.getScaleX(), DELTA);
        assertEquals(1f, target.getScaleY(), DELTA);
    }

    @Test
    public void reopenedMenuAfterAnInterruptedEntranceStartsFromTheStockValuesNotTheStaleOnes() {
        View target = new View(context());
        FakeMotion first = new FakeMotion();
        FloatingMenuEntrance interrupted = FloatingMenuEntrance.arm(target, first);
        interrupted.onFrameChecked();
        target.setAlpha(0.3f);
        target.setScaleX(0.95f);
        target.setScaleY(0.95f);
        interrupted.onDetached();

        FakeMotion second = new FakeMotion();
        FloatingMenuEntrance reopened = FloatingMenuEntrance.arm(target, second);

        assertEquals(0f, target.getAlpha(), DELTA);
        assertEquals(FloatingMenuEntrance.START_SCALE, target.getScaleX(), DELTA);

        reopened.onFrameChecked();
        second.complete();

        assertEquals(1, second.plays);
        assertEquals(1f, target.getAlpha(), DELTA);
        assertEquals(1f, target.getScaleX(), DELTA);
        assertEquals(1f, target.getScaleY(), DELTA);
    }

    @Test
    public void reopenedMenuAfterAShowThatNeverReachedItsFirstFrameIsNotLeftHidden() {
        View target = new View(context());
        FloatingMenuEntrance abandoned = FloatingMenuEntrance.arm(target, new FakeMotion());
        assertEquals(0f, target.getAlpha(), DELTA);

        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance reopened = FloatingMenuEntrance.arm(target, motion);

        assertEquals(FloatingMenuEntrance.State.DONE, abandoned.getState());

        reopened.onFrameChecked();
        motion.complete();

        assertEquals(1f, target.getAlpha(), DELTA);
        assertEquals(1f, target.getScaleX(), DELTA);
    }

    @Test
    public void entranceThatAlreadyRunsIsNotParkedAndTheHoldHidesThePanelItself() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);
        entrance.onFrameChecked();
        SnapshotHold hold = new SnapshotHold(menu.panel);

        assertNull(FloatingMenuEntrance.park(menu.panel));
        assertTrue(hold.update(true, false));
        assertEquals(0f, menu.panel.getAlpha(), DELTA);

        assertFalse(hold.update(false, true));

        assertEquals(1f, menu.panel.getAlpha(), DELTA);
        assertEquals(1, motion.plays);
        assertEquals(0, motion.cancels);
    }

    @Test
    public void holdOnTheViewThatTheRunningEntranceAnimatesEndsTheEntranceBeforeItTakesTheAlpha() {
        View view = new View(context());
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(view, motion);
        entrance.onFrameChecked();
        view.setAlpha(0.4f);
        SnapshotHold hold = new SnapshotHold(view);

        assertTrue(hold.update(true, false));

        assertEquals(1, motion.cancels);
        assertEquals(FloatingMenuEntrance.State.DONE, entrance.getState());
        assertEquals(0f, view.getAlpha(), DELTA);

        assertFalse(hold.update(false, true));

        // The hold gives back the stock alpha, not the value that the entrance had reached.
        assertEquals(1f, view.getAlpha(), DELTA);
    }

    @Test
    public void entranceOnThePanelItselfIsParkedAndGlassWritesNoAlphaOverIt() {
        View panel = new View(context());
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(panel, motion);
        SnapshotHold hold = new SnapshotHold(panel);

        assertTrue(hold.update(true, false));
        entrance.onFrameChecked();

        assertEquals(0f, panel.getAlpha(), DELTA);
        assertEquals(0, motion.plays);

        assertFalse(hold.update(false, true));

        assertEquals(1, motion.plays);
        motion.complete();
        assertEquals(1f, panel.getAlpha(), DELTA);
    }

    @Test
    public void parkFindsTheEntranceAboveAPanelSeveralLevelsDeepAndOnlyWhileItWaits() {
        Menu menu = new Menu();
        FakeMotion motion = new FakeMotion();
        FloatingMenuEntrance entrance = FloatingMenuEntrance.arm(menu.target, motion);

        assertSame(entrance, FloatingMenuEntrance.park(menu.panel));
        assertEquals(1, entrance.getHolds());
        entrance.unpark();

        entrance.onFrameChecked();

        assertNull(FloatingMenuEntrance.park(menu.panel));
        assertNull(FloatingMenuEntrance.park(new View(context())));
    }

    @Test
    public void menuWithoutAnEntranceKeepsTheClassicHoldOnThePanel() {
        Menu menu = new Menu();
        SnapshotHold hold = new SnapshotHold(menu.panel);

        assertTrue(hold.update(true, false));
        assertEquals(0f, menu.panel.getAlpha(), DELTA);

        assertFalse(hold.update(false, true));
        assertEquals(1f, menu.panel.getAlpha(), DELTA);
    }

    @Test
    public void entranceViewIsTheTopmostViewBelowTheWindowDecor() {
        FrameLayout decor = new FrameLayout(context());
        FrameLayout background = new FrameLayout(context());
        View content = new View(context());
        decor.addView(background);
        background.addView(content);

        assertSame(background, FloatingMenuEntrance.entranceTarget(content));

        // A popup without a background has its content view right below the decor.
        FrameLayout bareDecor = new FrameLayout(context());
        View bareContent = new View(context());
        bareDecor.addView(bareContent);

        assertSame(bareContent, FloatingMenuEntrance.entranceTarget(bareContent));
    }
}
