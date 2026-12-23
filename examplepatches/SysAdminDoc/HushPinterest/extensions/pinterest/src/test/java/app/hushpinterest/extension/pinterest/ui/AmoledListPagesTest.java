/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;
import app.hushpinterest.extension.shared.settings.Setting;

/**
 * #56: Home, the Search page and search results under Transparent status bar. The pages here are
 * built the way 14.47.0 builds them, with plain frames for Pinterest's own and a list that keeps
 * its place through a layout the way a RecyclerView does.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "night")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AmoledListPagesTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private static final int CLOCK = 63, GREETING = 100, TABS = 80, BAR = 120;
    private static final int WIDTH = 400, HEIGHT = 800;
    private static final int PAGER = 0x7f0b0001, LIST = 0x7f0b0002, ROWS = 0x7f0b0003, HOME_LIST = 0x7f0b0004,
            GREETING_HEADER = 0x7f0b0005, TAB_ROW = 0x7f0b0006, HEADER_BAR = 0x7f0b0007, RESULTS_HEADER = 0x7f0b0008, RESULTS_LIST = 0x7f0b0009;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int PAGE = 0xFF101010, PIN = 0xFFFF0000, HEADER = 0xFF222226;

    private Activity main;

    @Before public void start() {
        AmoledListPages.pager = PAGER;
        AmoledListPages.scroller = ROWS;
        AmoledListPages.listIds = new int[] {HOME_LIST, RESULTS_LIST, LIST};
        AmoledListPages.headerIds = new int[] {GREETING_HEADER, TAB_ROW, HEADER_BAR, RESULTS_HEADER};
        AmoledPinPage.pinWindowTopForTests = CLOCK;
        main = Robolectric.buildActivity(Activity.class).setup().get();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.TRANSPARENT_STATUS_BAR.resetToDefault();
        HookStatus.clear();
        AmoledListPages.pager = -1;
        AmoledListPages.scroller = -1;
        AmoledListPages.listIds = null;
        AmoledListPages.headerIds = null;
        AmoledPinPage.pinWindowTopForTests = -1;
        AmoledSystemBars.statusStrip = -1;
        AmoledStrip.gestureStrip = -1;
    }

    /** A list of pins that keeps each row where it was through a layout, closes a gap above the first and draws past its padding. */
    private static final class Rows extends FrameLayout {
        /** Where the first row starts inside this view. */
        int first;
        int touches;

        Rows(Context context, int padding) {
            super(context);
            setId(ROWS);
            setPadding(0, padding, 0, 0);
            first = padding;
            setClipToPadding(false);
            View pins = new View(context);
            pins.setBackgroundColor(PIN);
            addView(pins, new FrameLayout.LayoutParams(MATCH, 5000));
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            if (first > getPaddingTop()) first = getPaddingTop();
            getChildAt(0).layout(0, first, right - left, first + 5000);
        }

        @Override public boolean canScrollVertically(int direction) {
            return direction > 0 || first < getPaddingTop();
        }

        @Override public void scrollBy(int x, int y) {
            first = Math.min(getPaddingTop(), first - y);
            getChildAt(0).offsetTopAndBottom(first - getChildAt(0).getTop());
        }

        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            touches++;
            return true;
        }
    }

    /** Pinterest's frames around a list of pins: pull to refresh, the empty state, the list view, the rows. */
    private FrameLayout feed(int id, int padding) {
        FrameLayout refresh = new FrameLayout(main), empty = new FrameLayout(main);
        LinearLayout list = new LinearLayout(main);
        list.setId(id);
        list.setBackgroundColor(PAGE);
        list.addView(new Rows(main, padding), new LinearLayout.LayoutParams(MATCH, MATCH));
        empty.addView(list, new FrameLayout.LayoutParams(MATCH, MATCH));
        refresh.addView(empty, new FrameLayout.LayoutParams(MATCH, MATCH));
        return refresh;
    }

    /** Home: the pager first, laid out below the greeting and the row of tabs, the whole page padded for the clock. */
    private RelativeLayout home() {
        RelativeLayout page = new RelativeLayout(main);
        page.setBackgroundColor(PAGE);
        FrameLayout pager = new FrameLayout(main);
        pager.setId(PAGER);
        pager.addView(feed(HOME_LIST, 0));
        FrameLayout second = feed(LIST, 10);
        second.setVisibility(View.INVISIBLE);
        pager.addView(second);
        RelativeLayout.LayoutParams under = new RelativeLayout.LayoutParams(MATCH, MATCH);
        under.addRule(RelativeLayout.BELOW, TAB_ROW);
        page.addView(pager, under);
        View greeting = new View(main);
        greeting.setId(GREETING_HEADER);
        page.addView(greeting, new RelativeLayout.LayoutParams(MATCH, GREETING));
        View tabs = new View(main);
        tabs.setId(TAB_ROW);
        RelativeLayout.LayoutParams row = new RelativeLayout.LayoutParams(MATCH, TABS);
        row.addRule(RelativeLayout.BELOW, GREETING_HEADER);
        page.addView(tabs, row);
        page.setPadding(0, CLOCK, 0, 0);
        return page;
    }

    /** The Search page: the list fills the page under the clock, and the header bar floats over it. */
    private FrameLayout search() {
        FrameLayout page = new FrameLayout(main);
        page.setBackgroundColor(PAGE);
        page.addView(feed(LIST, BAR));
        View bar = new View(main);
        bar.setId(HEADER_BAR);
        bar.setBackgroundColor(HEADER);
        page.addView(bar, new FrameLayout.LayoutParams(MATCH, BAR));
        page.setPadding(0, CLOCK, 0, 0);
        return page;
    }

    /** Search results: a column of the solid header and the list. */
    private FrameLayout results() {
        FrameLayout page = new FrameLayout(main);
        page.setBackgroundColor(PAGE);
        LinearLayout column = new LinearLayout(main);
        column.setOrientation(LinearLayout.VERTICAL);
        View header = new View(main);
        header.setId(RESULTS_HEADER);
        header.setBackgroundColor(HEADER);
        column.addView(header, new LinearLayout.LayoutParams(MATCH, BAR));
        column.addView(feed(RESULTS_LIST, 0), new LinearLayout.LayoutParams(MATCH, 0, 1f));
        page.addView(column, new FrameLayout.LayoutParams(MATCH, MATCH));
        page.setPadding(0, CLOCK, 0, 0);
        return page;
    }

    /** Hands [page] over as its fragment does, before it's in the window, and shows its first frame. */
    private <T extends View> T open(T page) {
        AmoledBlack.windowStarting(main);
        AmoledBlack.listPage(page);
        root().addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));
        frame();
        return page;
    }

    private FrameLayout root() {
        return (FrameLayout) main.getWindow().getDecorView();
    }

    private void layoutPass(int width, int height) {
        View window = root();
        window.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        window.layout(0, 0, width, height);
    }

    /** One frame: Pinterest's layout, then everything that runs before it's drawn. */
    private void frame() {
        layoutPass(WIDTH, HEIGHT);
        assertFalse("no frame is held back", root().getViewTreeObserver().dispatchOnPreDraw());
    }

    private static int top(View view, View page) {
        int top = 0;
        for (View at = view; at != page; at = (View) at.getParent()) top += at.getTop();
        return top;
    }

    /** Where the first row of the list [id] is on the page. */
    private static int firstRow(View page, int id) {
        View rows = page.findViewById(id).findViewById(ROWS);
        return top(rows, page) + ((ViewGroup) rows).getChildAt(0).getTop();
    }

    private static Rows rows(View page, int id) {
        return page.findViewById(id).findViewById(ROWS);
    }

    /** The color at [y] as [page] draws itself. */
    private static int drawn(View page, int y) {
        Bitmap screen = Bitmap.createBitmap(page.getWidth(), page.getHeight(), Bitmap.Config.ARGB_8888);
        page.draw(new Canvas(screen));
        return screen.getPixel(page.getWidth() / 2, y);
    }

    private static void near(String what, int expected, int actual) {
        for (int shift : new int[] {0, 8, 16}) {
            assertEquals(what + " " + Integer.toHexString(actual), expected >> shift & 0xFF, actual >> shift & 0xFF, 3f);
        }
    }

    /** What the page's color at [alpha] of 255 over [under] looks like. */
    private static int washed(int under, int alpha) {
        int mixed = 0xFF000000;
        for (int shift : new int[] {0, 8, 16}) {
            mixed |= Math.round(((PAGE >> shift & 0xFF) * alpha + (under >> shift & 0xFF) * (255 - alpha)) / 255f) << shift;
        }
        return mixed;
    }

    private static void tap(View page, int y) {
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, WIDTH / 2f, y, 0);
        page.dispatchTouchEvent(down);
        down.recycle();
        MotionEvent gone = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, WIDTH / 2f, y, 0);
        page.dispatchTouchEvent(gone);
        gone.recycle();
    }

    /**
     * With the switch on, Home's first row rests where Pinterest puts it, below the greeting and the
     * tabs, and scrolled pins show through behind both and under the clock. The header keeps its
     * place and takes the taps there, and the list the ones below it.
     */
    @Test @Config(sdk = {29, 30, 36})
    public void homeScrollsUnderTheHeaderAndTheClock() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        RelativeLayout page = open(home());
        int header = CLOCK + GREETING + TABS;
        assertEquals("the first row's place", header, firstRow(page, HOME_LIST));
        assertEquals("the second tab's first row", header + 10, firstRow(page, LIST));
        assertEquals("the list reaches the top of the page", 0, top(page.findViewById(HOME_LIST), page));
        assertEquals("and still ends where it did", HEIGHT, page.findViewById(HOME_LIST).getHeight());
        assertEquals("the greeting stays under the clock", CLOCK, page.findViewById(GREETING_HEADER).getTop());
        assertEquals("the page keeps its inset", CLOCK, page.getPaddingTop());
        near("nothing under the clock at rest", PAGE, drawn(page, 20));
        rows(page, HOME_LIST).scrollBy(0, 300);
        frame();
        near("a pin under the clock", washed(PIN, AmoledListPages.NIGHT_VEIL), drawn(page, 20));
        near("a pin behind the tabs", washed(PIN, AmoledListPages.NIGHT_VEIL), drawn(page, header - 5));
        near("a pin in the clear below", PIN, drawn(page, header + 5));

        boolean[] tabbed = {false};
        page.findViewById(TAB_ROW).setOnTouchListener((view, event) -> tabbed[0] = true);
        tap(page, header - 5);
        assertTrue("the tabs take their own taps", tabbed[0]);
        tap(page, 20);
        assertEquals("nothing behind the header or the clock is tapped", 0, rows(page, HOME_LIST).touches);
        tap(page, header + 5);
        assertTrue("a pin right below the tabs is", rows(page, HOME_LIST).touches > 0);
    }

    /**
     * Turned off or paused, Home is laid out and drawn as Pinterest's and its frames stop being
     * watched. Home lives as long as Pinterest does, so turned on again it follows with no new page.
     */
    @Test @Config(sdk = {29, 36})
    public void offOrPausedHomeIsPinterestsAndItsFramesArentWatched() {
        RelativeLayout page = open(home());
        assertPinterests(page);
        for (String reason : new String[] {"off", "paused"}) {
            Settings.TRANSPARENT_STATUS_BAR.save(true);
            AmoledBlack.windowStarting(main);
            frame();
            assertEquals(reason + ": on first", 0, top(page.findViewById(HOME_LIST), page));
            assertTrue(reason + ": watched while on", AmoledListPages.watching(page));
            if (reason.equals("off")) Settings.TRANSPARENT_STATUS_BAR.save(false);
            else PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            frame();
            frame();
            assertPinterests(page);
            PauseForTests.resume();
        }
    }

    /** Off, a page's frames aren't watched even once, and it's still known for when the switch goes on. */
    @Test public void aPageBuiltWhileItsOffIsntWatchedUntilTheSwitchIsOn() {
        RelativeLayout page = home();
        AmoledBlack.windowStarting(main);
        AmoledBlack.listPage(page);
        root().addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));
        assertFalse(AmoledListPages.watching(page));
        // The settings page stores the switch first, and the hooks can hear of it before its new value is read.
        Setting.preferences.preferences.edit().putBoolean(Settings.TRANSPARENT_STATUS_BAR.key, true).commit();
        assertFalse(Settings.TRANSPARENT_STATUS_BAR.get());
        assertTrue("watched again", AmoledListPages.watching(page));
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledBlack.windowStarting(main);
        frame();
        assertEquals(0, top(page.findViewById(HOME_LIST), page));
    }

    private static void assertPinterests(View page) {
        int header = CLOCK + GREETING + TABS;
        View list = page.findViewById(HOME_LIST);
        assertEquals("the list starts below the tabs", header, top(list, page));
        assertEquals("the first row", header, firstRow(page, HOME_LIST));
        assertEquals("the rows' own padding", 0, rows(page, HOME_LIST).getPaddingTop());
        assertEquals("the second tab's own padding", 10, rows(page, LIST).getPaddingTop());
        for (View at = (View) list.getParent(); ; at = (View) at.getParent()) {
            assertTrue("clips its children", ((ViewGroup) at).getClipChildren());
            assertTrue("clips to its padding", ((ViewGroup) at).getClipToPadding());
            if (at == page) break;
        }
        rows(page, HOME_LIST).scrollBy(0, 300);
        near("no pin under the clock", PAGE, drawn(page, 20));
        rows(page, HOME_LIST).scrollBy(0, -300);
        assertFalse("its frames aren't watched", AmoledListPages.watching(page));
    }

    /**
     * The list follows what Pinterest does above it: a greeting that folds away and comes back, a
     * taller clock after a turn of the phone, a tab row that goes. A list at its top rests under
     * the header each time, one scrolled down keeps its place, and a Home whose list already
     * starts at the top of the page is left alone.
     */
    @Test public void theListFollowsPinterestsHeader() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        RelativeLayout page = open(home());
        View greeting = page.findViewById(GREETING_HEADER);
        for (int height : new int[] {40, 1, GREETING}) {
            greeting.getLayoutParams().height = height;
            greeting.requestLayout();
            frame();
            assertEquals("resting under a " + height + " greeting", CLOCK + height + TABS, firstRow(page, HOME_LIST));
            assertEquals(0, top(page.findViewById(HOME_LIST), page));
        }
        page.setPadding(0, 90, 0, 0);
        frame();
        assertEquals("a taller clock", 90 + GREETING + TABS, firstRow(page, HOME_LIST));
        rows(page, HOME_LIST).scrollBy(0, 500);
        int scrolled = firstRow(page, HOME_LIST);
        greeting.getLayoutParams().height = 1;
        greeting.requestLayout();
        frame();
        assertEquals("a scrolled list keeps its place as the greeting folds", scrolled, firstRow(page, HOME_LIST));
        rows(page, HOME_LIST).scrollBy(0, -5000);
        assertEquals("and still comes back to rest under the tabs", 90 + 1 + TABS, firstRow(page, HOME_LIST));

        // Pinterest's own see-through Home: the pager starts at the top and its rows are padded instead.
        greeting.setVisibility(View.GONE);
        page.findViewById(TAB_ROW).setVisibility(View.GONE);
        page.setPadding(0, 0, 0, 0);
        rows(page, HOME_LIST).setPadding(0, 70, 0, 0);
        frame();
        assertEquals(0, top(page.findViewById(HOME_LIST), page));
        assertEquals("Pinterest's padding alone", 70, rows(page, HOME_LIST).getPaddingTop());
        assertEquals(70, firstRow(page, HOME_LIST));
        assertTrue("nothing left open", page.getClipChildren());
    }

    /** Pinterest pads its rows and turns their clipping on as it likes, and each is kept: on, under what's added, and given back off. */
    @Test public void pinterestsOwnPaddingAndClippingAreKept() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        RelativeLayout page = home();
        Rows rows = rows(page, HOME_LIST);
        rows.setClipToPadding(true);
        open(page);
        int header = CLOCK + GREETING + TABS;
        assertFalse("rows show behind the header", rows.getClipToPadding());
        rows.setPadding(0, 25, 0, 40);
        frame();
        assertEquals("Pinterest's new padding on top", header + 25, firstRow(page, HOME_LIST));
        assertEquals(40, rows.getPaddingBottom());
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        frame();
        frame();
        assertEquals(25, rows.getPaddingTop());
        assertEquals(40, rows.getPaddingBottom());
        assertEquals(header + 25, firstRow(page, HOME_LIST));
        assertTrue("Pinterest's clipping", rows.getClipToPadding());
    }

    /** A window with nothing at its top, full screen or the lower half of a split screen, keeps Pinterest's layout. */
    @Test public void aWindowWithNoClockKeepsPinterestsLayout() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledPinPage.pinWindowTopForTests = 0;
        RelativeLayout page = open(home());
        assertEquals(CLOCK + GREETING + TABS, top(page.findViewById(HOME_LIST), page));
        assertTrue(page.getClipChildren());
        AmoledPinPage.pinWindowTopForTests = CLOCK;
        frame();
        assertEquals("back in a full window", 0, top(page.findViewById(HOME_LIST), page));
    }

    /** A page that leaves its window stops being watched, and one that comes back is watched once more. */
    @Test public void aPageThatLeavesItsWindowIsLetGoUntilItsBack() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        RelativeLayout page = open(home());
        root().removeView(page);
        assertFalse(AmoledListPages.watching(page));
        root().addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));
        assertTrue(AmoledListPages.watching(page));
        frame();
        assertEquals(CLOCK + GREETING + TABS, firstRow(page, HOME_LIST));
        assertEquals(0, top(page.findViewById(HOME_LIST), page));
    }

    /**
     * Search results: their solid header comes before the list in a column, so the pins go under it
     * and its fill gives way to the veil, in light pages too. Pinterest coloring the header again is
     * caught on the next frame, and off gives back its latest color.
     */
    @Test @Config(sdk = {30, 36}, qualifiers = "notnight")
    public void searchResultsShowThroughTheirHeader() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        FrameLayout page = open(results());
        View header = page.findViewById(RESULTS_HEADER);
        assertEquals("the first row's place", CLOCK + BAR, firstRow(page, RESULTS_LIST));
        rows(page, RESULTS_LIST).scrollBy(0, 300);
        frame();
        near("a pin under the clock", washed(PIN, AmoledListPages.DAY_VEIL), drawn(page, 20));
        near("a pin behind the header", washed(PIN, AmoledListPages.DAY_VEIL), drawn(page, CLOCK + 20));
        near("a pin in the clear below", PIN, drawn(page, CLOCK + BAR + 5));
        header.setBackgroundColor(0xFF334455);
        frame();
        near("recolored and faded again", washed(PIN, AmoledListPages.DAY_VEIL), drawn(page, CLOCK + 20));
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        frame();
        frame();
        assertEquals("Pinterest's latest color", 0xFF334455, ((ColorDrawable) header.getBackground()).getColor());
        assertEquals("the list beside its header again", 0f, ((View) page.findViewById(RESULTS_LIST).getParent().getParent()).getTranslationZ(), 0f);
        near("Pinterest's header", 0xFF334455, drawn(page, CLOCK + 20));
        near("the clock's strip is the page", PAGE, drawn(page, 20));
    }

    /**
     * The Search page's bar floats over its list, so the bar's own fill is the veil there and the
     * strip under the clock matches it. Where Pinterest fades the bar further, both do.
     */
    @Test public void theSearchPagesBarAndTheClockFadeTogether() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        FrameLayout page = open(search());
        View bar = page.findViewById(HEADER_BAR);
        assertEquals("the first row's place", CLOCK + BAR, firstRow(page, LIST));
        rows(page, LIST).scrollBy(0, 300);
        frame();
        assertEquals(AmoledListPages.NIGHT_VEIL, Color.alpha(((ColorDrawable) bar.getBackground()).getColor()));
        near("a pin under the clock", washed(PIN, AmoledListPages.NIGHT_VEIL), drawn(page, 20));
        bar.getBackground().setAlpha(0);
        frame();
        near("Pinterest's clear bar", PIN, drawn(page, CLOCK + 20));
        near("and a clear strip over it", PIN, drawn(page, 20));
        bar.setBackgroundColor(HEADER);
        frame();
        near("the bar's own color back", washed(PIN, AmoledListPages.NIGHT_VEIL), drawn(page, 20));
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        frame();
        frame();
        assertEquals(HEADER, ((ColorDrawable) bar.getBackground()).getColor());
        near("Pinterest's bar", HEADER, drawn(page, CLOCK + 20));
    }

    /** A page with none of the lists known here, or one too far down the page to be under a header, is left as it is. */
    @Test public void aPageBuiltAnotherWayIsLeftAlone() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        FrameLayout bare = new FrameLayout(main);
        bare.setPadding(0, CLOCK, 0, 0);
        bare.addView(new View(main));
        open(bare);
        assertTrue(bare.getClipChildren());
        RelativeLayout page = home();
        page.findViewById(GREETING_HEADER).getLayoutParams().height = HEIGHT / 2;
        open(page);
        assertEquals(CLOCK + HEIGHT / 2 + TABS, top(page.findViewById(HOME_LIST), page));
        assertTrue(page.getClipChildren());
        AmoledBlack.listPage(null);
        AmoledBlack.listPage(new View(main));
    }
}
