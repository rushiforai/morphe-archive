/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.*;
import android.app.Activity;
import android.os.Looper;
import android.view.View;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {BoardShuffleTest.Menus.class, BoardShuffleTest.Lists.class, BoardDownloadsTest.Cells.class},
        instrumentedPackages = "app.hushpinterest.extension.pinterest.actions")
public class BoardShuffleTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** One of Pinterest's paged lists as the stubs see it: its rows, its waiting changes and the moves made. */
    static final class Pages {
        final List<Object> rows = new ArrayList<>();
        int waiting;
        int moves;
    }

    /** The board screen: a list of something else, the list of its pins, and the sheets it closed. */
    static final class Board {
        final Pages sections = new Pages();
        final Pages pins = new Pages();
        final String name = "Recipes";
        int dismissed;
    }

    /** What the patch writes into the menu stubs, for the classes above. */
    @Implements(value = BoardDownloads.class, isInAndroidSdk = false)
    public static class Menus {
        @Implementation protected static List<?> menuItems(Object menu) { return ((BoardDownloadsTest.Group) menu).items; }
        @Implementation protected static Object menuHandler(Object menu) { return ((BoardDownloadsTest.Group) menu).handler; }
        @Implementation protected static Object menuCopy(Object menu, List<?> items, Object handler) { return new BoardDownloadsTest.Group(items, handler); }
        @Implementation protected static Object menuRow(Object like, int title, int index, String text) {
            likes.add(like);
            return Arrays.asList(title, index, text);
        }
        /** The row of Pinterest's each row of ours was built like. */
        static final List<Object> likes = new ArrayList<>();
        @Implementation protected static int title() { return 7; }
        @Implementation protected static String boardId(Object screen) { return "4242"; }
        @Implementation protected static void dismissMenu(Object screen) { ((Board) screen).dismissed++; }
        @Implementation protected static void dismissPage(Object bus) { ((Bus) bus).dismissed++; }
    }

    /** The board page's event bus, counting the sheets it was asked to close. */
    static final class Bus {
        int dismissed;
    }

    /** Whatever Pinterest's grid adapter holds the board's lists in. */
    static final class Source {
        final Board board;

        Source(Board board) {
            this.board = board;
        }
    }

    /** The screen a board page's grid sits in, as androidx tags it on its view: it keeps a presenter holding the board's lists. */
    static final class Screen {
        final Source presenter;

        Screen(Board board) {
            presenter = new Source(board);
        }
    }

    /** The id androidx tags a screen's view with, which the test's resources don't have. */
    private static final int SCREEN_TAG = 0x7f0a0988;

    /** The board page's grid on screen: a cell per pin, and an adapter that reaches the board's lists. */
    private static final class PageGrid extends androidx.recyclerview.widget.RecyclerView {
        private final Object adapter;

        PageGrid(Activity activity, Board board) {
            this(activity, board, new Source(board), null);
        }

        /** A grid whose adapter holds [adapter], in a view androidx tagged with [screen] when there's one. */
        PageGrid(Activity activity, Board board, Object adapter, Screen screen) {
            super(activity);
            this.adapter = adapter;
            setOrientation(VERTICAL);
            if (screen == null) {
                activity.setContentView(this);
            } else {
                android.widget.FrameLayout view = new android.widget.FrameLayout(activity);
                view.setTag(SCREEN_TAG, screen);
                view.addView(this);
                activity.setContentView(view);
            }
            for (Object row : board.pins.rows) {
                if (PinMedia.id(row) == null) continue;
                View cell = new View(activity);
                cell.setTag(row);
                addView(cell, new LayoutParams(LayoutParams.MATCH_PARENT, 100));
            }
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    /** What the patch writes into Shuffle's stubs: Pinterest's list, its queue and its move. */
    @Implements(value = BoardShuffle.class, isInAndroidSdk = false)
    public static class Lists {
        @Implementation protected static List<?> rows(Object list) { return list instanceof Pages ? new ArrayList<>(((Pages) list).rows) : null; }
        @Implementation protected static int waiting(Object list) { return ((Pages) list).waiting; }
        @Implementation protected static void move(Object list, int from, int to) {
            Pages pages = (Pages) list;
            pages.rows.add(to, pages.rows.remove(from));
            pages.moves++;
        }
    }

    @Before public void prepare() {
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.BOARD_MENU, PatchFamily.Capability.BOARD_SHUFFLE));
        Settings.SHUFFLE_BOARDS.save(true);
    }

    @After public void reset() {
        Settings.SHUFFLE_BOARDS.save(false);
        Settings.DOWNLOAD_BOARD.save(false);
        Settings.DOWNLOAD_PINS.save(false);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
    }

    private static Map<String, Object> pin(String id, String board) {
        return Map.of("id", id, "images", Map.of("orig", Map.of("url", "https://i.pinimg.com/originals/" + id + ".jpg")),
                "board", Map.of("id", board));
    }

    private static Board board(int pins) {
        Board board = new Board();
        board.sections.rows.addAll(Arrays.asList("Breakfast", "Dinner"));
        board.pins.rows.add("the board's header");
        for (int n = 0; n < pins; n++) board.pins.rows.add(pin(String.valueOf(100 + n), "4242"));
        return board;
    }

    @Test public void shuffleMixesTheLoadedPinsAndTheSameRowPutsThemBack() throws Exception {
        Board board = board(30);
        // A pin of another board on the list keeps its place, as does anything that isn't a pin.
        board.pins.rows.add(10, pin("999", "77"));
        List<Object> before = new ArrayList<>(board.pins.rows);

        // Shuffle needs nothing else on: Download board is off, so its row is the only one added.
        BoardDownloadsTest.Group copy = menu(board);
        assertEquals(Arrays.asList("edit", "share", Arrays.asList(7, 2, "Shuffle")), copy.items);
        invoke(copy.handler, 2);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, board.dismissed);
        assertEquals("Shuffled the pins loaded so far.", ShadowToast.getTextOfLatestToast());
        assertTrue(board.pins.moves > 0);
        assertEquals("the header stays first", before.get(0), board.pins.rows.get(0));
        assertSame("the other board's pin stays put", before.get(10), board.pins.rows.get(10));
        assertNotEquals(before, board.pins.rows);
        assertEquals(new java.util.HashSet<>(before), new java.util.HashSet<>(board.pins.rows));
        assertEquals("the sections list isn't touched", Arrays.asList("Breakfast", "Dinner"), board.sections.rows);

        // Pinterest loads another page, which joins at the end in its own order.
        List<Object> page = new ArrayList<>();
        for (int n = 0; n < 5; n++) page.add(pin(String.valueOf(500 + n), "4242"));
        board.pins.rows.addAll(page);

        copy = menu(board);
        assertEquals(Arrays.asList(7, 2, "Original order"), copy.items.get(2));
        invoke(copy.handler, 2);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("The pins are back in the board's order.", ShadowToast.getTextOfLatestToast());
        List<Object> back = new ArrayList<>(before);
        back.addAll(page);
        assertEquals(back, board.pins.rows);
        assertEquals(Arrays.asList(7, 2, "Shuffle"), menu(board).items.get(2));
    }

    @Test public void shuffleWaitsForPinterestsOwnChangesAndStaysOutWhenItShould() throws Exception {
        Board board = board(12);
        List<Object> before = new ArrayList<>(board.pins.rows);

        // With Download board on too, its row comes first and Shuffle takes the next index.
        Settings.DOWNLOAD_PINS.save(true);
        Settings.DOWNLOAD_BOARD.save(true);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS,
                PatchFamily.Capability.BOARD_MENU, PatchFamily.Capability.BOARD_SHUFFLE));
        BoardDownloadsTest.Group copy = menu(board);
        assertEquals(Arrays.asList("edit", "share", Arrays.asList(7, 2, "Download board"), Arrays.asList(7, 3, "Shuffle")),
                copy.items);

        // A change of Pinterest's own still waiting goes first: nothing moves, and the toast says why.
        board.pins.waiting = 1;
        invoke(copy.handler, 3);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("This board is still loading. Try again in a moment.", ShadowToast.getTextOfLatestToast());
        assertEquals(0, board.pins.moves);
        assertEquals(before, board.pins.rows);
        assertEquals("still offers Shuffle", Arrays.asList(7, 3, "Shuffle"), menu(board).items.get(3));

        // One pin is nothing to shuffle.
        Board single = board(1);
        invoke(menu(single).handler, 3);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("This board has no pins to shuffle yet.", ShadowToast.getTextOfLatestToast());
        assertEquals(0, single.pins.moves);

        // Without its switch, its capability or while paused there's no Shuffle row.
        Settings.DOWNLOAD_BOARD.save(false);
        BoardDownloadsTest.Group menu = pinterests();
        Settings.SHUFFLE_BOARDS.save(false);
        assertSame(menu, BoardDownloads.menu(menu, board));
        Settings.SHUFFLE_BOARDS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.BOARD_MENU));
        assertSame("a build without Shuffle", menu, BoardDownloads.menu(menu, board));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.BOARD_MENU, PatchFamily.Capability.BOARD_SHUFFLE));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(menu, BoardDownloads.menu(menu, board));
        PauseForTests.resume();
        // A board with no pins loaded yet doesn't get the row either.
        assertSame(menu, BoardDownloads.menu(menu, new Board()));
        assertEquals("only the tap that waited closed the sheet", 1, board.dismissed);
    }

    /**
     * The board page's own menu has no presenter: its board comes from the event that opens it, a
     * tap closes it through the page's event bus, and Shuffle reaches the board's list through the
     * grid on screen.
     */
    @Test public void theBoardPageMenuGetsBothRowsForTheBoardItWasOpenedFor() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        Utils.setActivity(activity);
        try {
            Board board = board(6);
            new PageGrid(activity, board);
            Bus bus = new Bus();
            Settings.DOWNLOAD_PINS.save(true);
            Settings.DOWNLOAD_BOARD.save(true);
            PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS,
                    PatchFamily.Capability.BOARD_MENU, PatchFamily.Capability.BOARD_SHUFFLE));
            List<Object> before = new ArrayList<>(board.pins.rows);

            BoardDownloads.pageBoard(Map.of("id", "4242", "name", "Recipes", "pin_count", 6));
            BoardDownloadsTest.Group copy = (BoardDownloadsTest.Group) BoardDownloads.pageMenu(pinterests(), bus);
            assertEquals(Arrays.asList("edit", "share", Arrays.asList(7, 2, "Download board"), Arrays.asList(7, 3, "Shuffle")),
                    copy.items);
            invoke(copy.handler, 3);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("the page's own bus closed the menu", 1, bus.dismissed);
            assertEquals("Shuffled the pins loaded so far.", ShadowToast.getTextOfLatestToast());
            assertNotEquals(before, board.pins.rows);
            assertEquals("the sections list isn't touched", Arrays.asList("Breakfast", "Dinner"), board.sections.rows);

            // A menu no board was read for stays Pinterest's, and so does one with both switches off.
            BoardDownloadsTest.Group menu = pinterests();
            assertSame(menu, BoardDownloads.pageMenu(menu, bus));
            Settings.DOWNLOAD_BOARD.save(false);
            Settings.SHUFFLE_BOARDS.save(false);
            BoardDownloads.pageBoard(Map.of("id", "4242"));
            assertSame(menu, BoardDownloads.pageMenu(menu, bus));
            assertEquals(1, bus.dismissed);
        } finally {
            Utils.setActivity(null);
        }
    }

    /**
     * The board page offers Shuffle whenever its switch is on, like Download board, and finds the
     * board's list when the row is tapped: through the screen androidx tagged over the grid when the
     * grid's adapter doesn't lead to it. With nothing loaded yet the tap says so. A row of ours is
     * built like Pinterest's last row, which gives it the same text size.
     */
    @Test public void theBoardPageOffersShuffleBeforeItsListIsFoundAndLooksAgainWhenTapped() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        Utils.setActivity(activity);
        BoardShuffle.tagForTests = SCREEN_TAG;
        try {
            Bus bus = new Bus();
            Menus.likes.clear();
            BoardDownloads.pageBoard(Map.of("id", "4242", "name", "Recipes", "pin_count", 6));
            BoardDownloadsTest.Group copy = (BoardDownloadsTest.Group) BoardDownloads.pageMenu(pinterests(), bus);
            assertEquals(Arrays.asList("edit", "share", Arrays.asList(7, 2, "Shuffle")), copy.items);
            assertEquals("built like Pinterest's last row", Arrays.asList("share"), Menus.likes);
            invoke(copy.handler, 2);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(1, bus.dismissed);
            assertEquals("This board has no pins to shuffle yet.", ShadowToast.getTextOfLatestToast());

            // The board's pins show now, in a grid whose adapter doesn't lead to the list. The screen over it does.
            Board board = board(6);
            List<Object> before = new ArrayList<>(board.pins.rows);
            new PageGrid(activity, board, new Object(), new Screen(board));
            invoke(copy.handler, 2);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(2, bus.dismissed);
            assertEquals("Shuffled the pins loaded so far.", ShadowToast.getTextOfLatestToast());
            assertNotEquals(before, board.pins.rows);
            assertEquals("the sections list isn't touched", Arrays.asList("Breakfast", "Dinner"), board.sections.rows);

            // Opened again, the menu finds the list straight away and offers to put it back.
            BoardDownloads.pageBoard(Map.of("id", "4242", "name", "Recipes", "pin_count", 6));
            copy = (BoardDownloadsTest.Group) BoardDownloads.pageMenu(pinterests(), bus);
            assertEquals(Arrays.asList(7, 2, "Original order"), copy.items.get(2));
        } finally {
            BoardShuffle.tagForTests = 0;
            Utils.setActivity(null);
        }
    }

    private static BoardDownloadsTest.Group pinterests() throws Exception {
        return new BoardDownloadsTest.Group(Arrays.asList("edit", "share"), function());
    }

    private static BoardDownloadsTest.Group menu(Board board) throws Exception {
        Object answered = BoardDownloads.menu(pinterests(), board);
        assertTrue(answered instanceof BoardDownloadsTest.Group);
        return (BoardDownloadsTest.Group) answered;
    }

    /** A Kotlin Function1 like Pinterest's row handler. */
    private static Object function() throws Exception {
        Class<?> face = Class.forName("kotlin.jvm.functions.Function1");
        return Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, (proxy, method, args) -> {
            if (method.getName().equals("equals")) return proxy == args[0];
            if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
            return "pinterest answered";
        });
    }

    private static void invoke(Object handler, int index) throws Exception {
        Method invoke = Class.forName("kotlin.jvm.functions.Function1").getMethod("invoke", Object.class);
        invoke.invoke(handler, index);
    }
}
