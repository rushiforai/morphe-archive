/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Shuffle boards: a row in a board's own menu that puts the pins loaded so far in a random order,
 * and back.
 *
 * <p>The board screen keeps its pins in one of Pinterest's own paged lists. Shuffling moves them
 * inside that list one at a time through the list's own move, the one a dragged pin takes, so the
 * grid follows, nothing is asked of Pinterest's servers and the board's saved order stays as it
 * is. A row that isn't one of the board's pins keeps its place. A page Pinterest loads later joins
 * the end of the list as always, in its own order. While a list is shuffled its pins' first order
 * is kept here as their ids, for as long as Pinterest keeps that list, and Original order puts them
 * back in it.
 */
public final class BoardShuffle {
    private BoardShuffle() {}

    /** The most pins one shuffle moves, the first ones loaded, so the main thread isn't held long. */
    static final int MOST = BoardDownloads.PINS;

    /** Each shuffled list, and its pins' ids in the order they had before. Gone with the list. */
    private static final Map<Object, List<String>> ORIGINAL = new WeakHashMap<>();

    private static final Random RANDOM = new Random();

    /** Rewritten by the patch: a copy of [list]'s rows when it's one of Pinterest's paged lists, else null. */
    private static List<?> rows(Object list) { return null; }

    /** Rewritten: how many of [list]'s own changes are still waiting to be made. */
    private static int waiting(Object list) { return 0; }

    /** Rewritten: moves [list]'s row at [from] to [to] through the list's own move. */
    private static void move(Object list, int from, int to) {}

    /** The menu row: its own switch, which needs nothing else on. */
    public static boolean active() {
        return Utils.settingsReady() && PatchFamily.Capability.BOARD_SHUFFLE.installed() && Settings.SHUFFLE_BOARDS.get();
    }

    /**
     * The list the board [screen] shows [board]'s pins in: of the lists it keeps, the one holding
     * the most of them. Null when none holds any yet.
     */
    static Object list(Object screen, String board) {
        Object best = null;
        int most = 0;
        for (Class<?> at = screen == null ? null : screen.getClass(); at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(screen);
                    if (value == null || value instanceof View || value instanceof Context || value instanceof CharSequence) continue;
                    List<?> rows = rows(value);
                    int pins = rows == null ? 0 : spots(rows, board).size();
                    if (pins > most) {
                        most = pins;
                        best = value;
                    }
                } catch (ReflectiveOperationException | RuntimeException unreadable) {
                    // Not a list of the board's, then.
                }
            }
        }
        return best;
    }

    /** How many steps from the board's grid, or a screen over it, the search for its list goes. */
    private static final int STEPS = 4;
    /** How many objects one search looks at, and how many items of one collection. */
    private static final int LOOKED_AT = 3000, ITEMS = 16;

    /** The id androidx tags a screen's own view with, pointing at the screen. Its name stays. */
    private static final String SCREEN_TAG = "fragment_container_view_tag";

    /** The tag's id for a test, whose resources don't have it. */
    static int tagForTests;

    /**
     * The list [board]'s pins are shown from, for a menu whose screen doesn't keep it: of the paged
     * lists the screens holding the board's grid reach in a few steps, nearest screen first, and then
     * the grid itself through its adapter, the one showing the most of the pins in view. Null when
     * there's no grid or no such list.
     */
    static Object shown(String board) {
        Activity activity = Utils.getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        ViewGroup grid = BoardLoader.list(activity, board);
        if (grid == null) return null;
        Set<String> visible = new HashSet<>();
        for (Object pin : GridDownloads.snapshot(grid)) if (board.equals(BoardDownloads.boardOf(pin))) visible.add(PinMedia.id(pin));
        List<Object> starts = screens(grid);
        starts.add(grid);
        for (Object start : starts) {
            Object list = near(start, board, visible);
            if (list != null) return list;
        }
        return null;
    }

    /** The screens [grid] sits in, nearest first: each one androidx tagged on the grid or a view over it. */
    private static List<Object> screens(View grid) {
        List<Object> screens = new ArrayList<>();
        int tag = tagForTests != 0 ? tagForTests : ResourceUtils.getIdentifier(grid.getContext(), ResourceType.ID, SCREEN_TAG);
        if (tag == 0) return screens;
        for (View at = grid; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            Object screen = at.getTag(tag);
            if (screen != null && !(screen instanceof View) && !screens.contains(screen)) screens.add(screen);
        }
        return screens;
    }

    /**
     * [list] for what [start] holds, up to [STEPS] away: the one with the most of the board's pins
     * that are in [visible], then the most of the board's pins.
     */
    static Object near(Object start, String board, Set<String> visible) {
        Object best = null;
        long most = 0;
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        seen.add(start);
        List<Object> step = Collections.singletonList(start);
        for (int steps = 0; steps <= STEPS && !step.isEmpty(); steps++) {
            List<Object> next = new ArrayList<>();
            for (Object at : step) {
                List<?> rows = at == start ? null : rows(at);
                if (rows != null) {
                    long fit = fit(rows, board, visible);
                    if (fit > most) {
                        most = fit;
                        best = at;
                    }
                    continue;
                }
                for (Object value : held(at)) if (seen.size() < LOOKED_AT && seen.add(value)) next.add(value);
            }
            step = next;
        }
        return best;
    }

    /** How well [rows] fits the grid: the board's pins it holds that are in [visible] first, then all the board's it holds. */
    private static long fit(List<?> rows, String board, Set<String> visible) {
        List<Integer> spots = spots(rows, board);
        long inView = 0;
        for (int spot : spots) if (visible.contains(PinMedia.id(rows.get(spot)))) inView++;
        return inView * (MOST + 1L) + spots.size();
    }

    /** What the search goes on into from [owner]: a collection's first items, or its fields' objects of the app's own. */
    private static List<Object> held(Object owner) {
        List<Object> out = new ArrayList<>();
        try {
            if (owner instanceof Collection<?> && platform(owner.getClass())) {
                int items = 0;
                for (Object item : (Collection<?>) owner) {
                    if (items++ >= ITEMS) break;
                    if (searched(item)) out.add(item);
                }
                return out;
            }
        } catch (RuntimeException changing) {
            // A collection changing while it's read is passed over.
            return out;
        }
        for (Class<?> at = owner.getClass(); at != null && !platform(at); at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(owner);
                    if (searched(value)) out.add(value);
                } catch (ReflectiveOperationException | RuntimeException unreadable) {
                    // Nothing to follow there, then.
                }
            }
        }
        return out;
    }

    /** Whether the search looks at [value]: an object of the app's own or a plain collection, never a view or a value. */
    private static boolean searched(Object value) {
        if (value == null || value instanceof View || value instanceof Context || value instanceof CharSequence
                || value instanceof Number || value instanceof Boolean || value instanceof Enum || value instanceof Class
                || value.getClass().isArray()) return false;
        return value instanceof Collection<?> || !platform(value.getClass());
    }

    /** Whether [type] is the platform's or a language runtime's, which the search doesn't open. */
    private static boolean platform(Class<?> type) {
        String name = type.getName();
        return name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("android.")
                || name.startsWith("dalvik.") || name.startsWith("kotlin.") || name.startsWith("kotlinx.");
    }

    /** What the row reads for [list]: Shuffle, or Original order while it's shuffled. */
    static String label(Object list) {
        synchronized (ORIGINAL) {
            return ORIGINAL.containsKey(list) ? L10n.t("Original order") : L10n.t("Shuffle");
        }
    }

    /**
     * The board page menu's row was tapped: shuffles [board]'s list, or puts it back, looking for the
     * list now when the menu opened without it, as it does before the board's pins show.
     */
    static void pageChosen(Object list, String board) {
        if (!active()) return;
        Object found = list != null ? list : shown(board);
        if (found == null) {
            HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "board to shuffle not found");
            Utils.showToastShort(L10n.t("This board has no pins to shuffle yet."));
            return;
        }
        chosen(found, board);
    }

    /** The row was tapped: shuffles [list]'s pins of [board], or puts them back when they're shuffled. */
    static void chosen(Object list, String board) {
        try {
            if (list == null || !active()) return;
            List<?> rows = rows(list);
            if (rows == null) return;
            if (waiting(list) > 0) {
                Utils.showToastShort(L10n.t("This board is still loading. Try again in a moment."));
                return;
            }
            List<String> before;
            synchronized (ORIGINAL) {
                before = ORIGINAL.remove(list);
            }
            if (before != null) {
                arrange(list, rows, restored(rows, before));
                HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "board order put back");
                Utils.showToastShort(L10n.t("The pins are back in the board's order."));
                return;
            }
            List<Integer> spots = spots(rows, board);
            if (spots.size() < 2) {
                Utils.showToastShort(L10n.t("This board has no pins to shuffle yet."));
                return;
            }
            List<Object> pins = new ArrayList<>(spots.size());
            List<String> order = new ArrayList<>(spots.size());
            for (int spot : spots) {
                pins.add(rows.get(spot));
                order.add(PinMedia.id(rows.get(spot)));
            }
            List<Object> mixed = new ArrayList<>(pins);
            // A shuffle that lands where it started would look like nothing happened.
            for (int tries = 0; tries < 8 && same(mixed, pins); tries++) Collections.shuffle(mixed, RANDOM);
            List<Object> target = new ArrayList<>(rows);
            for (int k = 0; k < spots.size(); k++) target.set(spots.get(k), mixed.get(k));
            arrange(list, rows, target);
            synchronized (ORIGINAL) {
                ORIGINAL.put(list, order);
            }
            HookStatus.counted(FamilyNames.DOWNLOAD_BOARD, "board shuffled");
            Utils.showToastShort(L10n.t("Shuffled the pins loaded so far."));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "shuffle a board", failure);
        }
    }

    /** Where in [rows] [board]'s pins are, the first [MOST] of them. */
    static List<Integer> spots(List<?> rows, String board) {
        List<Integer> spots = new ArrayList<>();
        for (int i = 0; i < rows.size() && spots.size() < MOST; i++) {
            Object row = rows.get(i);
            if (PinMedia.id(row) != null && board.equals(BoardDownloads.boardOf(row))) spots.add(i);
        }
        return spots;
    }

    /**
     * [rows] with the pins [order] names put back in that order, in the places those pins hold now.
     * A pin loaded since the shuffle isn't in [order] and stays where it is.
     */
    private static List<Object> restored(List<?> rows, List<String> order) {
        Map<String, Integer> rank = new HashMap<>();
        for (int k = 0; k < order.size(); k++) rank.put(order.get(k), k);
        List<Integer> spots = new ArrayList<>();
        List<Object> pins = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String id = PinMedia.id(rows.get(i));
            if (id != null && rank.containsKey(id)) {
                spots.add(i);
                pins.add(rows.get(i));
            }
        }
        Collections.sort(pins, (a, b) -> Integer.compare(rank.get(PinMedia.id(a)), rank.get(PinMedia.id(b))));
        List<Object> target = new ArrayList<>(rows);
        for (int k = 0; k < spots.size(); k++) target.set(spots.get(k), pins.get(k));
        return target;
    }

    /** Moves [list]'s rows, [rows] now, into [target]'s order through the list's own move, a row at a time. */
    private static void arrange(Object list, List<?> rows, List<Object> target) {
        List<Object> now = new ArrayList<>(rows);
        for (int i = 0; i < target.size() && i < now.size(); i++) {
            Object wanted = target.get(i);
            if (now.get(i) == wanted) continue;
            int from = -1;
            for (int j = i + 1; j < now.size(); j++) {
                if (now.get(j) == wanted) {
                    from = j;
                    break;
                }
            }
            if (from < 0) return;
            move(list, from, i);
            now.add(i, now.remove(from));
        }
    }

    /** Whether [a] and [b] hold the same rows in the same order. */
    private static boolean same(List<Object> a, List<Object> b) {
        for (int i = 0; i < a.size(); i++) if (a.get(i) != b.get(i)) return false;
        return true;
    }
}
