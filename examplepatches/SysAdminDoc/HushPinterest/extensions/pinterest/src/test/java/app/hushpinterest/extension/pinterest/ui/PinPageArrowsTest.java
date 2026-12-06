/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.*;

import android.app.Activity;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.fragment.app.FragmentContainerView;
import androidx.viewpager.widget.ViewPager;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.EnumSet;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Arrows on pin pages (#48): with the switch on, the pager a pin page's screen builds gets an arrow
 * on each side once it's on the screen, each showing only while there's a pin its way, and a tap
 * pages the pager the way a sideways swipe does.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PinPageArrowsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Pinterest's own pager, which extends the library's. */
    static final class LockablePager extends ViewPager {
        LockablePager(Activity activity, int pins) {
            super(activity);
            pages(pins);
        }
    }

    private Activity activity;
    private FrameLayout holder;

    @Before public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_PAGE_ARROWS));
        Settings.PIN_PAGE_ARROWS.save(true);
        holder = new FrameLayout(activity);
        activity.setContentView(holder);
        HookStatus.snapshotAndClear();
    }

    @After public void tearDown() {
        Settings.PIN_PAGE_ARROWS.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.snapshotAndClear();
    }

    private static void settle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static boolean counted(String what) {
        return String.join("\n", HookStatus.report()).contains(what);
    }

    /** The screen's view goes to the hook before it's on the screen, the way onViewCreated sees it. */
    private LockablePager opened(ViewGroup into, int pins) {
        LockablePager pager = new LockablePager(activity, pins);
        PinPageArrows.pager(pager);
        into.addView(pager, 0);
        settle();
        return pager;
    }

    /** Measures and lays out the holder the size of a phone screen, which settles its layout direction. */
    private void lay() {
        holder.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        holder.layout(0, 0, 400, 800);
    }

    private static ArrowMark arrow(ViewGroup holder, int at) {
        return (ArrowMark) holder.getChildAt(at);
    }

    @Test
    public void thePagerGetsAnArrowOnEachSideRightAboveIt() {
        View top = new View(activity);
        holder.addView(top);
        LockablePager pager = opened(holder, 3);

        assertEquals(4, holder.getChildCount());
        assertSame(pager, holder.getChildAt(0));
        ArrowMark back = arrow(holder, 1), next = arrow(holder, 2);
        assertSame("a screen Pinterest puts on top still covers them", top, holder.getChildAt(3));
        assertEquals("Previous pin", back.getContentDescription());
        assertEquals("Next pin", next.getContentDescription());
        assertEquals(Gravity.CENTER_VERTICAL | Gravity.START, ((FrameLayout.LayoutParams) back.getLayoutParams()).gravity);
        assertEquals(Gravity.CENTER_VERTICAL | Gravity.END, ((FrameLayout.LayoutParams) next.getLayoutParams()).gravity);
        next.performClick();
        lay();
        assertTrue("previous on the left", back.getRight() < next.getLeft());
        assertTrue(back.pointsLeft());
        assertFalse(next.pointsLeft());
        assertTrue(counted("pin page arrows added"));
    }

    @Test
    public void eachArrowShowsWhileThereIsAPinItsWayAndATapPages() {
        LockablePager pager = opened(holder, 3);
        ArrowMark back = arrow(holder, 1), next = arrow(holder, 2);
        assertEquals("the first pin has none before it", View.GONE, back.getVisibility());
        assertEquals(View.VISIBLE, next.getVisibility());

        assertTrue(next.performClick());
        assertEquals(1, pager.getCurrentItem());
        assertEquals(View.VISIBLE, back.getVisibility());
        assertEquals(View.VISIBLE, next.getVisibility());

        next.performClick();
        assertEquals(2, pager.getCurrentItem());
        assertEquals("the last pin loaded has none after it", View.GONE, next.getVisibility());

        back.performClick();
        assertEquals(1, pager.getCurrentItem());
        assertTrue(counted("pin page arrow moved"));
    }

    @Test
    public void aPagerWithOnePinShowsNoArrow() {
        opened(holder, 1);
        assertEquals(View.GONE, arrow(holder, 1).getVisibility());
        assertEquals(View.GONE, arrow(holder, 2).getVisibility());
    }

    @Test
    public void theArrowsLeaveWithThePagerAndComeBackWithIt() {
        LockablePager pager = opened(holder, 3);
        ArrowMark back = arrow(holder, 1);
        holder.removeView(pager);
        assertEquals("hidden at once", View.GONE, back.getVisibility());
        settle();
        assertEquals("and taken out a moment later", 0, holder.getChildCount());

        holder.addView(pager, 0);
        settle();
        assertEquals(3, holder.getChildCount());
        assertTrue(holder.getChildAt(1) instanceof ArrowMark);
        assertNotSame(back, holder.getChildAt(1));
    }

    @Test
    public void aSecondCallForTheSamePagerAddsNothing() {
        LockablePager pager = opened(holder, 3);
        PinPageArrows.pager(pager);
        holder.removeView(pager);
        settle();
        holder.addView(pager, 0);
        settle();
        assertEquals(3, holder.getChildCount());
    }

    @Test
    public void thePagerIsFoundUnderTheScreensView() {
        FrameLayout screen = new FrameLayout(activity);
        LockablePager pager = new LockablePager(activity, 3);
        LinearLayout middle = new LinearLayout(activity);
        FrameLayout inner = new FrameLayout(activity);
        inner.addView(pager);
        middle.addView(inner);
        screen.addView(middle);
        assertSame(pager, PinPageArrows.find(screen));

        PinPageArrows.pager(screen);
        holder.addView(screen);
        settle();
        assertEquals("the arrows go beside the pager, in its own holder", 3, inner.getChildCount());
        assertTrue(inner.getChildAt(1) instanceof ArrowMark);
    }

    @Test
    public void aScreenWithoutAPagerIsLeftAlone() {
        FrameLayout screen = new FrameLayout(activity);
        screen.addView(new View(activity));
        PinPageArrows.pager(screen);
        holder.addView(screen);
        settle();
        assertEquals(1, screen.getChildCount());
        assertTrue(counted("pin page without a pager"));
    }

    @Test
    public void aHolderThatTakesOnlyFragmentsOrIsNoFrameGetsNoArrows() {
        FragmentContainerView fragments = new FragmentContainerView(activity);
        holder.addView(fragments);
        opened(fragments, 3);
        assertEquals(1, fragments.getChildCount());

        LinearLayout row = new LinearLayout(activity);
        holder.addView(row);
        opened(row, 3);
        assertEquals(1, row.getChildCount());
        assertTrue(counted("pin page arrows found no place beside the pager"));
    }

    @Test
    public void offOrPausedNothingShows() {
        Settings.PIN_PAGE_ARROWS.save(false);
        opened(holder, 3);
        assertEquals(1, holder.getChildCount());
        assertFalse(PinPageArrows.on());

        Settings.PIN_PAGE_ARROWS.save(true);
        holder.removeAllViews();
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        opened(holder, 3);
        assertEquals(1, holder.getChildCount());
        assertFalse(PinPageArrows.on());
    }

    @Test
    public void pausedAfterTheyShowedHidesThemOnTheNextLayout() {
        opened(holder, 3);
        ArrowMark next = arrow(holder, 2);
        assertEquals(View.VISIBLE, next.getVisibility());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(View.GONE, next.getVisibility());
    }

    @Test
    public void aBuildWithoutTheHookShowsNoArrows() {
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        opened(holder, 3);
        assertEquals(1, holder.getChildCount());
    }

    @Test
    public void rightToLeftTheNextArrowSitsLeftAndPointsLeft() {
        holder.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        opened(holder, 3);
        ArrowMark back = arrow(holder, 1), next = arrow(holder, 2);
        next.performClick();
        lay();
        assertTrue("next on the left", next.getRight() < back.getLeft());
        assertFalse(back.pointsLeft());
        assertTrue(next.pointsLeft());
    }
}
