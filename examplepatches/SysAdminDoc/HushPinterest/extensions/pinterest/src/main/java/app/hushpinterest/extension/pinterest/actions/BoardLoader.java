/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.HushDialogs;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Loads the rest of a board for {@link BoardDownloads} by scrolling Pinterest's own list of it to
 * its end, the way a person would. Pinterest asks for each next page itself, from the scroll, and
 * {@code FeedFilter} hands every page to {@link BoardDownloads#record}, so nothing here talks to
 * Pinterest's servers. The list goes back to where the person had it afterwards.
 *
 * <p>Everything runs on the main thread, a screen at a time, so the app stays usable and no single
 * step has to build a thousand cells. A list has ended when a scroll no longer moves it and no page
 * comes for a few seconds: a grid can say it scrolls further at its very end, so what it says isn't
 * asked. Loading also ends at the count Pinterest prints for the board, at the most pins a board
 * keeps, when the person stops it, or after a few minutes. It ends with nothing opened when the
 * board's screen goes, the switch goes off or HushPinterest is paused.
 */
final class BoardLoader implements Runnable {
    /** How loading ended. */
    enum End {
        /** Every pin Pinterest lists for the board is kept. */
        WHOLE,
        /** The board's list ended with fewer pins than Pinterest prints for the board. */
        ENDED,
        /** The board has more pins than one board keeps. */
        FULL,
        /** Loading was stopped, ran out of time or had no list to scroll. */
        PART
    }

    /** Told once how loading ended, on the main thread, unless the board's screen went first. */
    interface Done {
        void loaded(End end);
    }

    /** Between two scrolls, enough for a frame or two of the app's own. */
    private static final long STEP = 60;
    /** While Pinterest isn't on screen, when its list takes no new pages. */
    private static final long HIDDEN = 500;
    /** A board that's already loaded, or small, is through by then and never shows the dialog. */
    static final long SHOW = 700;
    /** How long a list that no longer moves is given to bring another page. */
    static final long SETTLE = 5_000;
    /** The same for a list that never moved, so the person was at its end or it fits the screen. */
    private static final long STILL = 500;
    /** How often a list at its end is moved up and back, which has Pinterest ask for the next page again. */
    private static final long NUDGE = 1_000;
    /** How long the list may show only other boards' pins, as it does in the ideas under a board. */
    private static final long OTHERS = 8_000;
    /** The longest loading goes on. */
    static final long CEILING = 5 * 60_000;
    /** How many views the search for the board's list looks at. */
    private static final int VIEWS = 512;

    /** The board being loaded, or null. Main thread only. */
    private static BoardLoader current;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final WeakReference<Activity> activity;
    private final String board;
    private final int printed;
    private final ViewGroup list;
    private final Done done;
    private final SparseArray<Parcelable> place = new SparseArray<>();
    private final long began = SystemClock.uptimeMillis();

    private AlertDialog dialog;
    /** How many pins the dialog last said. */
    private int said;
    private int kept;
    /** When the list last got further into the board: a new page of it, or one of its pins shown for the first time. */
    private long ours = began;
    /** The board's kept pins the grid has shown on this run. */
    private final Set<String> shown = new HashSet<>();
    /** When the list stopped moving, or 0 while it moves. */
    private long still;
    private long nudged, ticked = began;
    /** Whether the list moved at all, and whether its last move was a nudge's way up. */
    private boolean moved, up;

    private BoardLoader(Activity activity, String board, int printed, ViewGroup list, Done done) {
        this.activity = new WeakReference<>(activity);
        this.board = board;
        this.printed = printed;
        this.list = list;
        this.done = done;
    }

    static boolean running() {
        return current != null;
    }

    /**
     * Starts loading the rest of [board], whose screen is showing. [printed] is how many pins
     * Pinterest says it has, or 0. Answers how it ended when there was nothing to load or no list to
     * scroll, or null when it goes on and [done] will be told.
     */
    static End begin(Activity activity, String board, int printed, Done done) {
        int kept = BoardDownloads.count(board);
        End already = reached(printed, kept);
        if (already != null) {
            trace(already == End.FULL ? "board limit" : "already loaded", kept, printed, 0, false);
            return already;
        }
        ViewGroup list = list(activity, board);
        if (list == null) {
            trace("no list", kept, printed, 0, false);
            return End.PART;
        }
        BoardLoader loader = new BoardLoader(activity, board, printed, list, done);
        list.saveHierarchyState(loader.place);
        current = loader;
        loader.handler.post(loader);
        return null;
    }

    /** The end [kept] pins amount to by themselves, or null when there can be more. */
    private static End reached(int printed, int kept) {
        return printed > 0 && kept >= printed ? End.WHOLE : kept >= BoardDownloads.PINS ? End.FULL : null;
    }

    @Override public void run() {
        if (current != this) return;
        try {
            step();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "load the rest of a board", failure);
            trace("failed");
            finish(End.PART);
        }
    }

    private void step() {
        Activity host = activity.get();
        if (host == null || host.isFinishing() || host.isDestroyed() || !list.isAttachedToWindow() || !BoardDownloads.active()) {
            trace(BoardDownloads.active() ? "screen closed" : "switched off");
            close();
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now - began >= CEILING) {
            trace("timed out");
            finish(End.PART);
            return;
        }
        if (list.getRootView().getVisibility() != View.VISIBLE || list.getWindowVisibility() != View.VISIBLE) {
            // Another app or the lock screen is in front. Waiting for a page doesn't count meanwhile.
            ours += now - ticked;
            if (still != 0) still += now - ticked;
            ticked = now;
            handler.postDelayed(this, HIDDEN);
            return;
        }
        ticked = now;
        if (!list.isShown()) {
            trace("screen closed");
            close();
            return;
        }
        // Pins that loaded before the switch went on, or that made way for another board, are on screen again.
        List<Object> visible = GridDownloads.snapshot(list);
        BoardDownloads.record(visible);
        // Only getting further counts: a kept pin of the board the grid hasn't shown on this run yet,
        // or a screen with no pin before any of the board's showed (a board opening on its sections).
        // The ideas under a board can show its last pins again for as long as they go on loading.
        if (fresh(visible) || visible.isEmpty() && shown.isEmpty()) ours = now;
        int before = kept;
        kept = BoardDownloads.count(board);
        if (kept > before) {
            // A page of the board came in, whatever the grid shows meanwhile: Pinterest can go on
            // bringing pages while its grid sits at the end with its loading dots and no new pin in view.
            ours = now;
            if (still != 0) still = now;
        }
        End end = reached(printed, kept);
        String why = end == null ? null : end == End.FULL ? "board limit" : "every pin Pinterest counts";
        if (end == null && now - ours >= OTHERS) why = "only other boards' pins";
        else if (end == null && ended(now)) why = "list ended";
        if (end == null && why != null) end = printed > kept ? End.ENDED : End.WHOLE;
        if (end != null) {
            trace(why);
            finish(end);
            return;
        }
        show(host, now);
        handler.postDelayed(this, STEP);
    }

    /** Whether [visible] holds a kept pin of the board the grid hasn't shown before on this run, noting each. */
    private boolean fresh(List<Object> visible) {
        boolean fresh = false;
        for (Object pin : visible) {
            String id = PinMedia.id(pin);
            if (id != null && board.equals(BoardDownloads.boardOf(pin)) && BoardDownloads.holds(board, id) && shown.add(id)) {
                fresh = true;
            }
        }
        return fresh;
    }

    /** Counts why loading ended, and with Debug logging on, says how far it got. */
    private void trace(String why) {
        trace(why, kept, printed, SystemClock.uptimeMillis() - ours, moved);
    }

    /**
     * Counts one board load's end by [why], and with Debug logging on says so with the [kept] pins of
     * the [printed] ones Pinterest counts, how long ago, [since], the list last showed one of the
     * board's pins for the first time or brought a page of it, and whether the list [moved] at all.
     */
    private static void trace(String why, int kept, int printed, long since, boolean moved) {
        HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "board load ended: " + why);
        Logger.printDebug(() -> "Download board: loading ended (" + why + "), kept " + kept + " of "
                + (printed > 0 ? String.valueOf(printed) : "an unknown count") + ", " + since
                + " ms since a board pin, list moved " + moved);
    }

    /** Scrolls on, and answers whether the list has come to its end and stayed there. */
    private boolean ended(long now) {
        // Less than a screen, so every row is on screen once.
        if (scroll(Math.max(1, list.getHeight() * 9 / 10))) {
            // Coming back down from a nudge isn't getting any further.
            if (!up) still = 0;
            up = false;
            moved = true;
            return false;
        }
        up = false;
        if (still == 0) {
            still = nudged = now;
        } else if (now - still >= (moved ? SETTLE : STILL)) {
            return true;
        } else if (now - nudged >= NUDGE) {
            nudged = now;
            up = scroll(-Math.max(1, list.getHeight() / 2));
        }
        return false;
    }

    /** Scrolls the list by [distance] and answers whether that moved its rows. */
    private boolean scroll(int distance) {
        long before = rows();
        list.scrollBy(0, distance);
        return rows() != before;
    }

    /** Which rows the list holds and where, as one number to compare. */
    private long rows() {
        long rows = list.getScrollY();
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            rows = (rows * 31 + System.identityHashCode(row)) * 31 + row.getTop();
        }
        return rows;
    }

    private void show(Activity host, long now) {
        if (dialog == null && now - began >= SHOW) {
            dialog = HushDialogs.builder(host)
                    .setTitle(L10n.t("Download board"))
                    .setMessage(progress())
                    .setNegativeButton(L10n.t("Stop loading"), (shown, which) -> stop()).create();
            // Back stops loading too. A stray tap beside the dialog doesn't.
            dialog.setCanceledOnTouchOutside(false);
            dialog.setOnCancelListener(shown -> stop());
            // The screen going dark would hold the board up.
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            dialog.show();
            HushDialogs.paint(dialog);
        } else if (dialog != null && said != kept) {
            dialog.setMessage(progress());
        }
    }

    private String progress() {
        said = kept;
        return L10n.quantity(kept, "Loading the rest of this board. One pin loaded so far.",
                "Loading the rest of this board. %1$d pins loaded so far.", kept);
    }

    /** The person stopped loading. */
    private void stop() {
        if (current != this) return;
        trace("stopped");
        finish(End.PART);
    }

    private void finish(End end) {
        if (current != this) return;
        close();
        done.loaded(end);
    }

    /** Ends loading: puts the list back and takes the dialog away. */
    private void close() {
        current = null;
        handler.removeCallbacks(this);
        try {
            if (moved && list.isAttachedToWindow()) list.restoreHierarchyState(place);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "put the board's list back", failure);
        }
        AlertDialog shown = dialog;
        dialog = null;
        try {
            if (shown != null) shown.dismiss();
        } catch (RuntimeException gone) {
            // Its window already went with the screen.
        }
    }

    /**
     * The list on screen that shows [board]: the one with a pin of it in view, or, for a board that
     * opens on its sections, the biggest one that scrolls up and down and shows no pin at all. Null
     * when there's neither. A list of other boards' pins is never it.
     */
    static ViewGroup list(Activity activity, String board) {
        ArrayDeque<View> pending = new ArrayDeque<>();
        pending.add(activity.getWindow().getDecorView());
        ViewGroup plain = null;
        for (int examined = 0; !pending.isEmpty() && examined < VIEWS; examined++) {
            View view = pending.removeFirst();
            if (!(view instanceof ViewGroup) || !view.isAttachedToWindow() || !view.isShown()) continue;
            ViewGroup group = (ViewGroup) view;
            if (GridDownloads.isList(group)) {
                List<Object> pins = GridDownloads.snapshot(group);
                if (names(pins, board)) return group;
                boolean scrolls = group.canScrollVertically(1) || group.canScrollVertically(-1);
                if (pins.isEmpty() && scrolls && (plain == null || area(group) > area(plain))) plain = group;
                // Pages side by side are a list too, and the board's own can be in one of them.
                if (scrolls || !pins.isEmpty()) continue;
            }
            for (int i = 0; i < group.getChildCount(); i++) pending.addLast(group.getChildAt(i));
        }
        return plain;
    }

    private static long area(View view) {
        return (long) view.getWidth() * view.getHeight();
    }

    /** Whether any of [pins] is on [board]. */
    private static boolean names(List<Object> pins, String board) {
        for (Object pin : pins) if (board.equals(BoardDownloads.boardOf(pin))) return true;
        return false;
    }
}
