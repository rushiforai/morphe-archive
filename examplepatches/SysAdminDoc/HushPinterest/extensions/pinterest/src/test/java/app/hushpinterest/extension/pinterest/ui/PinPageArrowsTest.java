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
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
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
import org.robolectric.shadows.ShadowToast;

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
        Settings.PIN_PAGE_FULL_SCREEN.resetToDefault();
        Settings.PLAIN_ARROWS.resetToDefault();
        PinPageArrows.PREVIOUS_SPOT.resetToDefault();
        PinPageArrows.NEXT_SPOT.resetToDefault();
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

    /** Lays the holder out, lets the arrows see it, and lays out where they went. */
    private void relay() {
        lay();
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        lay();
    }

    /** A finger on [view], raw screen spots, the way a drag reaches the arrow. */
    private static void touch(View view, int action, float x, float y) {
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action, x, y, 0);
        view.dispatchTouchEvent(event);
        event.recycle();
    }

    private static void drag(View view, float across, float down) {
        touch(view, MotionEvent.ACTION_DOWN, 100, 100);
        touch(view, MotionEvent.ACTION_MOVE, 100 + across / 2, 100 + down / 2);
        touch(view, MotionEvent.ACTION_MOVE, 100 + across, 100 + down);
        touch(view, MotionEvent.ACTION_UP, 100 + across, 100 + down);
    }

    @Test
    public void aDraggedArrowStaysWhereItWasLetGoAndDoesNotPage() {
        LockablePager pager = opened(holder, 3);
        lay();
        ArrowMark next = arrow(holder, 2);
        int side = next.getWidth(), left = next.getLeft(), top = next.getTop();
        assertTrue("laid out at its side first", side > 0 && left > 300);

        drag(next, -168, 200);
        assertEquals("a drag never pages", 0, pager.getCurrentItem());
        assertEquals(PinPageArrows.spot((left - 168 + side / 2f) / 400, (top + 200 + side / 2f) / 800),
                PinPageArrows.NEXT_SPOT.get());
        assertEquals("", PinPageArrows.PREVIOUS_SPOT.get());
        assertTrue(counted("pin page arrow dragged"));

        lay();
        assertEquals(0f, next.getTranslationX(), 0f);
        assertEquals(left - 168, next.getLeft());
        assertEquals(top + 200, next.getTop());
        assertTrue("the moved arrow still pages", next.performClick());
        assertEquals(1, pager.getCurrentItem());
    }

    @Test
    public void aTouchThatBarelyMovesIsStillATap() {
        LockablePager pager = opened(holder, 3);
        lay();
        ArrowMark next = arrow(holder, 2);
        drag(next, 2, 1);
        assertEquals(1, pager.getCurrentItem());
        assertEquals("a tap moves nothing", "", PinPageArrows.NEXT_SPOT.get());
    }

    @Test
    public void aDragStopsAtTheEdges() {
        opened(holder, 3);
        lay();
        ArrowMark next = arrow(holder, 2);
        drag(next, 5000, -5000);
        lay();
        assertEquals(400, next.getRight());
        assertEquals(0, next.getTop());
    }

    @Test
    public void theNextPinPageOpensWithTheArrowsWhereTheyWereLeft() {
        PinPageArrows.PREVIOUS_SPOT.save("0.2500,0.1000");
        opened(holder, 3);
        next(holder, 1);
        relay();
        ArrowMark back = arrow(holder, 1);
        assertEquals(Gravity.LEFT | Gravity.TOP, ((FrameLayout.LayoutParams) back.getLayoutParams()).gravity);
        int side = back.getWidth();
        assertEquals(Math.round(100 - side / 2f), back.getLeft());
        assertEquals(Math.round(80 - side / 2f), back.getTop());
        ArrowMark next = arrow(holder, 2);
        assertEquals("the other keeps its own side", Gravity.CENTER_VERTICAL | Gravity.END,
                ((FrameLayout.LayoutParams) next.getLayoutParams()).gravity);

        PinPageArrows.putBack();
        lay();
        assertEquals("", PinPageArrows.PREVIOUS_SPOT.get());
        assertEquals("back at its side on the open page", Gravity.CENTER_VERTICAL | Gravity.START,
                ((FrameLayout.LayoutParams) back.getLayoutParams()).gravity);
    }

    /** The first pin hides the previous arrow; a page later it shows, so its spot can be checked. */
    private static void next(ViewGroup holder, int times) {
        for (int i = 0; i < times; i++) arrow(holder, 2).performClick();
    }

    @Test
    public void plainArrowsLoseTheirCircleAndGetItBack() {
        opened(holder, 3);
        assertFalse(arrow(holder, 1).plain());
        Settings.PLAIN_ARROWS.save(true);
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        assertTrue(arrow(holder, 1).plain());
        assertTrue(arrow(holder, 2).plain());
        Settings.PLAIN_ARROWS.save(false);
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        assertFalse(arrow(holder, 2).plain());

        Settings.PLAIN_ARROWS.save(true);
        holder.removeAllViews();
        settle();
        opened(holder, 3);
        assertTrue("a new pin page opens plain", arrow(holder, 2).plain());
    }

    @Test
    public void aSavedSpotThatIsNotOneMeansTheArrowsOwnSide() {
        assertNull(PinPageArrows.spot(""));
        assertNull(PinPageArrows.spot("half,way"));
        assertNull(PinPageArrows.spot("1.5,0.2"));
        assertNull(PinPageArrows.spot("0.5"));
        assertArrayEquals(new float[] {0.5f, 0.25f}, PinPageArrows.spot("0.5000,0.2500"), 0f);
        assertEquals("0.5000,0.2500", PinPageArrows.spot(0.5f, 0.25f));

        PinPageArrows.NEXT_SPOT.save("half,way");
        opened(holder, 3);
        relay();
        assertEquals(Gravity.CENTER_VERTICAL | Gravity.END,
                ((FrameLayout.LayoutParams) arrow(holder, 2).getLayoutParams()).gravity);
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

    /** The build has the full screen button too, and its switch is on. */
    private static void withFullScreen() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_PAGE_ARROWS,
                PatchFamily.Capability.PIN_PAGE_FULL_SCREEN));
        Settings.PIN_PAGE_FULL_SCREEN.save(true);
    }

    @Test
    public void theFullScreenButtonSitsJustUnderTheNextArrow() {
        withFullScreen();
        opened(holder, 3);
        relay();
        assertEquals(4, holder.getChildCount());
        ArrowMark next = arrow(holder, 2);
        View full = holder.getChildAt(3);
        assertTrue(full instanceof FullScreenMark);
        assertEquals("Full screen", String.valueOf(full.getContentDescription()));
        assertEquals(View.VISIBLE, full.getVisibility());
        assertEquals("in line with the arrow", next.getLeft(), full.getLeft());
        assertEquals("a margin under it", next.getBottom() + 8, full.getTop());
        assertEquals(next.getHeight(), full.getHeight());
    }

    @Test
    public void theFullScreenButtonFollowsADraggedNextArrow() {
        withFullScreen();
        PinPageArrows.NEXT_SPOT.save("0.5000,0.2500");
        opened(holder, 3);
        relay();
        ArrowMark next = arrow(holder, 2);
        View full = holder.getChildAt(3);
        assertEquals(next.getLeft(), full.getLeft());
        assertEquals(next.getBottom() + 8, full.getTop());

        PinPageArrows.NEXT_SPOT.save("0.5000,1.0000");
        relay();
        assertEquals("the arrow is at the bottom edge", 800, next.getBottom());
        assertEquals("so the button goes above it", next.getTop() - 8, full.getBottom());

        PinPageArrows.putBack();
        lay();
        assertEquals(next.getBottom() + 8, full.getTop());
    }

    @Test
    public void onlyTheFullScreenButtonShowsWithTheArrowsOff() {
        withFullScreen();
        Settings.PIN_PAGE_ARROWS.save(false);
        opened(holder, 3);
        relay();
        assertEquals(View.GONE, arrow(holder, 1).getVisibility());
        assertEquals(View.GONE, arrow(holder, 2).getVisibility());
        View full = holder.getChildAt(3);
        assertEquals(View.VISIBLE, full.getVisibility());
        assertTrue("laid out where the hidden arrow would have it", full.getRight() > 380 && full.getTop() > 400);
    }

    @Test
    public void aSinglePinStillGetsTheFullScreenButton() {
        withFullScreen();
        opened(holder, 1);
        assertEquals(View.GONE, arrow(holder, 2).getVisibility());
        assertEquals(View.VISIBLE, holder.getChildAt(3).getVisibility());
    }

    @Test
    public void withoutItsSwitchOrItsHookThereIsNoFullScreenButton() {
        opened(holder, 3);
        assertEquals("the hook is missing", 3, holder.getChildCount());
        holder.removeAllViews();
        settle();
        withFullScreen();
        Settings.PIN_PAGE_FULL_SCREEN.save(false);
        opened(holder, 3);
        assertEquals("the switch is off", 3, holder.getChildCount());
        assertFalse(PinPageArrows.fullScreen());
    }

    @Test
    public void pausedAfterItShowedTheFullScreenButtonGoesToo() {
        withFullScreen();
        LockablePager pager = opened(holder, 3);
        View full = holder.getChildAt(3);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(View.GONE, full.getVisibility());
        assertFalse(PinPageArrows.fullScreen());

        PauseForTests.resume();
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(View.VISIBLE, full.getVisibility());
        holder.removeView(pager);
        settle();
        assertEquals("it leaves with the pager", 0, holder.getChildCount());
    }

    @Test
    public void plainArrowsDrawTheFullScreenButtonPlainToo() {
        withFullScreen();
        opened(holder, 3);
        FullScreenMark full = (FullScreenMark) holder.getChildAt(3);
        assertFalse(full.plain());
        Settings.PLAIN_ARROWS.save(true);
        holder.getViewTreeObserver().dispatchOnGlobalLayout();
        assertTrue(full.plain());
    }

    /** With no pin page to read, the tap says so and changes nothing. */
    @Test
    public void aTapOnTheFullScreenButtonReachesTheViewer() {
        withFullScreen();
        LockablePager pager = opened(holder, 3);
        assertTrue(holder.getChildAt(3).performClick());
        assertTrue(counted("full screen button tapped"));
        assertEquals("Couldn't open this pin.", ShadowToast.getTextOfLatestToast());
        assertEquals(0, pager.getCurrentItem());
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
