/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * How far Expand board list opens the Save to sheet (#33, #48): the whole screen, just tall enough
 * for your boards and Profile, never past the screen, or where Pinterest opens it.
 *
 * <p>The list sheet people with more than three boards get sits in a box as tall as the sheet, and
 * the sheet already fills the screen when it's all the way up. Both sizes make the box the screen's
 * height so the sheet sits at the bottom whatever its height. Full screen then makes the sheet the
 * box's height. Fit your boards makes it as tall as the header plus every row the list holds, Create
 * board's space included, each time the list lays out. While the search box holds text it only
 * grows, so typing doesn't make it jump around. With the box empty and every row in view it takes
 * the rows' real height, so a row that went away (the loading row once the last boards came) leaves
 * no gap above Create board (#67), and it drops a guess the list made before it held every row
 * (see {@link Fitter}). Pinterest's own height leaves the sheet alone, for people who want the
 * switch's other rows without the taller sheet.
 *
 * <p>The grid sheet people with three boards or fewer get opens where Pinterest opens it at Fit
 * your boards too, then rests at the height of its boards, so Create new board sits right under the
 * last one, and keeps Pinterest's height above that, so it still goes up when dragged (see
 * {@link GridFitter}).
 */
public final class BoardSheet {
    private BoardSheet() {}

    public static final String OWN = "own";
    public static final String FIT = "fit";
    public static final String FULL = "full";
    /** Every size, in the order the choice lists them, shortest first. */
    public static final String[] SIZES = {OWN, FIT, FULL};

    /** The size Expand board list opens the sheet at. Full screen, the switch's old behavior, until another is picked. */
    public static final StringSetting SIZE = new StringSetting("hushpinterest_expand_board_list_size", FULL, false, false);

    /** BottomSheetBehavior's state for all the way up. */
    static final int EXPANDED = 3;
    /** BottomSheetBehavior's state for part way up, at the height Pinterest picks. */
    static final int COLLAPSED = 4;

    /** The list sheet's own view, the one its bottom sheet behavior moves. */
    static final String SHEET = "board_picker_bottom_sheet_view";

    /** The sheet's id in a test's views, which have no Pinterest resources to name it. */
    static volatile Integer sheetIdForTests;

    /** The sheets being fitted, so a sheet shown again doesn't get a second fitter. */
    private static final Map<View, Fitter> FITTERS = new WeakHashMap<>();

    /**
     * The grid Save to sheet's own view, the one its bottom sheet behavior moves, and its footer, the
     * row with Create new board that Pinterest pins to the bottom of the screen over the sheet.
     */
    static final String GRID_SHEET = "draggable_sheet", GRID_FOOTER = "gestalt_sheet_footer";

    /** The grid sheet's and its footer's ids in a test's views, which have no Pinterest resources to name them. */
    static volatile int[] gridIdsForTests;

    /** The grid sheets being fitted. */
    private static final Map<View, GridFitter> GRID_FITTERS = new WeakHashMap<>();

    /** The material library's bottom sheet behavior, which moves the grid sheet. Its name stays. */
    static final String BEHAVIOR = "com.google.android.material.bottomsheet.BottomSheetBehavior";

    /** Rewritten by the patch to answer the bottom sheet [behavior]'s peek height: where it rests, from the bottom. 0 without the patch. */
    private static int peekOf(Object behavior) { return 0; }

    /** Rewritten to set [behavior]'s peek height to [peek], and the one Pinterest's sheet controller keeps to put back. */
    private static void peekTo(Object behavior, int peek) {}

    /** The picked size, Full screen for anything else. */
    public static String size() {
        try {
            String saved = Utils.settingsReady() ? SIZE.get() : FULL;
            return OWN.equals(saved) || FIT.equals(saved) ? saved : FULL;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "sheet size read", failure);
            return FULL;
        }
    }

    /**
     * Sizes the list sheet the fragment shows, on its way all the way up. Nothing changes when the
     * fragment has no view yet or the sheet isn't in it.
     */
    static void open(Object fragment, String size) {
        View sheet = sheet(fragment);
        if (sheet == null) {
            HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "list sheet not found, opened at its own height");
            return;
        }
        ViewParent parent = sheet.getParent();
        if (!(parent instanceof View)) return;
        View box = (View) parent;
        height(box, ViewGroup.LayoutParams.MATCH_PARENT);
        if (FIT.equals(size)) {
            fit(sheet, box);
            return;
        }
        Fitter fitter = FITTERS.remove(sheet);
        if (fitter != null) sheet.removeOnLayoutChangeListener(fitter);
        height(sheet, ViewGroup.LayoutParams.MATCH_PARENT);
        HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "list sheet full screen");
    }

    private static void fit(View sheet, View box) {
        Fitter fitter = FITTERS.get(sheet);
        if (fitter == null) {
            fitter = new Fitter(sheet, box);
            FITTERS.put(sheet, fitter);
            sheet.addOnLayoutChangeListener(fitter);
        }
        fitter.run();
        HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "list sheet fitted to the boards");
    }

    /**
     * Fits the grid Save to sheet, the one people with three boards or fewer get, to its boards: its
     * fragment's view [root] holds the sheet and its footer. The sheet rests where Pinterest opens it
     * until its boards are laid out, then at their height (see {@link GridFitter}).
     */
    static void gridSheet(View root) {
        int[] forced = gridIdsForTests;
        View sheet = find(root, GRID_SHEET, forced == null ? null : forced[0]);
        if (sheet == null) {
            HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "grid sheet not found, opened at its own height");
            return;
        }
        if (GRID_FITTERS.containsKey(sheet)) return;
        GridFitter fitter = new GridFitter(sheet, find(root, GRID_FOOTER, forced == null ? null : forced[1]));
        GRID_FITTERS.put(sheet, fitter);
        sheet.addOnLayoutChangeListener(fitter);
        HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "grid sheet fitted to the boards");
    }

    /** The bottom sheet behavior moving [sheet], which its layout params hold, or null. */
    @Nullable
    static Object behavior(View sheet) {
        ViewGroup.LayoutParams params = sheet.getLayoutParams();
        for (Class<?> at = params == null ? null : params.getClass(); at != null && !at.getName().startsWith("android."); at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(params);
                    for (Class<?> type = value == null ? null : value.getClass(); type != null; type = type.getSuperclass()) {
                        if (type.getName().equals(BEHAVIOR)) return value;
                    }
                } catch (ReflectiveOperationException | RuntimeException unreadable) {
                    // Not the behavior, then.
                }
            }
        }
        return null;
    }

    /** The view under [root] Pinterest names [name], or the one with [forced] as its id in a test. */
    @Nullable
    private static View find(View root, String name, @Nullable Integer forced) {
        int id = forced != null ? forced : ResourceUtils.getIdentifier(root.getContext(), ResourceType.ID, name);
        return id == 0 ? null : root.findViewById(id);
    }

    /** The fragment's list sheet, or null. */
    @Nullable
    static View sheet(Object fragment) {
        if (fragment == null) return null;
        try {
            Method getter = fragment.getClass().getMethod("getView");
            Object root = getter.invoke(fragment);
            if (!(root instanceof View)) return null;
            View view = (View) root;
            Integer forced = sheetIdForTests;
            int id = forced != null ? forced : ResourceUtils.getIdentifier(view.getContext(), ResourceType.ID, SHEET);
            return id == 0 ? null : view.findViewById(id);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "list sheet lookup", failure);
            return null;
        }
    }

    /**
     * The height that shows the sheet's header and every row of its list, or 0 while the list holds
     * nothing yet. The list's scroll range is the height of all its rows, measured once they all fit
     * and estimated from the rows it laid out before that.
     */
    static int needed(View sheet) {
        View list = list(sheet);
        if (list == null || list.getHeight() <= 0) return 0;
        int range = range(list);
        if (range <= 0) return 0;
        return sheet.getHeight() - list.getHeight() + list.getPaddingTop() + range + list.getPaddingBottom();
    }

    /** The first list in the sheet, the one Pinterest's boards are rows of. */
    @Nullable
    static View list(View root) {
        if (isList(root)) return root;
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) root;
        for (int index = 0; index < group.getChildCount(); index++) {
            View found = list(group.getChildAt(index));
            if (found != null) return found;
        }
        return null;
    }

    private static boolean isList(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return true;
        }
        return false;
    }

    /** The list's whole scroll range in pixels, which RecyclerView makes public, or -1. */
    private static int range(View list) {
        try {
            Object range = list.getClass().getMethod("computeVerticalScrollRange").invoke(list);
            return range instanceof Integer ? (Integer) range : -1;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "list height", failure);
            return -1;
        }
    }

    private static void height(View view, int height) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null || params.height == height) return;
        params.height = height;
        view.setLayoutParams(params);
    }

    /**
     * Keeps one sheet as tall as its rows, up to the box it sits in. Until the list holds every row,
     * its scroll range is an estimate (the rows it laid out times how many there are), and with rows
     * of mixed heights it can run past the real one, as far as the whole screen (#48). So the layout
     * right after the sheet grew, once the list holds every row, takes the rows' real height even
     * when it's lower. So does any layout that shows every row with the search box empty: a sheet
     * kept at a height its rows no longer fill shows the difference as a gap between the last board
     * and Create board, which Pinterest pins to the bottom of the screen (#67). While a search
     * narrows the list the sheet only grows.
     */
    static final class Fitter implements View.OnLayoutChangeListener, Runnable {
        private final View sheet;
        private final View box;
        /** The tallest the rows have needed while this sheet was open. */
        private int tallest;
        private boolean posted;

        Fitter(View sheet, View box) {
            this.sheet = sheet;
            this.box = box;
        }

        @Override
        public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            // A size change inside a layout pass waits for the next one, so it goes after this pass.
            if (posted) return;
            posted = true;
            Utils.runOnMainThread(this);
        }

        @Override
        public void run() {
            posted = false;
            try {
                int need = needed(sheet);
                boolean exact = holdsEveryRow(sheet) && !searching(scope(box));
                if (need > 0) tallest = exact ? need : Math.max(tallest, need);
                if (tallest <= 0) return;
                int room = box.getHeight() - box.getPaddingTop() - box.getPaddingBottom() - margins(sheet);
                if (room <= 0) return;
                int height = Math.min(tallest, room);
                Logger.printDebug(() -> "List sheet fit: sheet " + sheet.getHeight() + ", rows need " + need
                        + (exact ? " (measured)" : " (kept the tallest)") + ", room " + room + ", now " + height
                        + ", rows end " + rowsEnd(sheet) + " above the sheet's bottom");
                height(sheet, height);
            } catch (RuntimeException failure) {
                HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "list sheet fit", failure);
            }
        }

        /** The sheet's fragment view, which holds the search box as well as the sheet. */
        private static View scope(View box) {
            ViewParent parent = box.getParent();
            return parent instanceof View ? (View) parent : box;
        }

        /** Whether a text field under [view] holds text, so the list shows only the boards that match. */
        static boolean searching(View view) {
            if (view instanceof EditText) return ((EditText) view).length() > 0;
            if (!(view instanceof ViewGroup)) return false;
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                if (searching(group.getChildAt(index))) return true;
            }
            return false;
        }

        /** How far the list's lowest row ends above the sheet's bottom, for the debug log, or -1. */
        private static int rowsEnd(View sheet) {
            View list = list(sheet);
            if (!(list instanceof ViewGroup)) return -1;
            ViewGroup rows = (ViewGroup) list;
            int lowest = 0;
            for (int index = 0; index < rows.getChildCount(); index++) {
                lowest = Math.max(lowest, rows.getChildAt(index).getBottom());
            }
            int[] at = new int[2];
            rows.getLocationInWindow(at);
            int[] sheetAt = new int[2];
            sheet.getLocationInWindow(sheetAt);
            return sheetAt[1] + sheet.getHeight() - (at[1] + lowest);
        }

        /** Whether the sheet's list shows every row, with nothing to scroll either way, so its range is measured. */
        private static boolean holdsEveryRow(View sheet) {
            View list = list(sheet);
            return list != null && !list.canScrollVertically(1) && !list.canScrollVertically(-1);
        }

        private static int margins(View view) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (!(params instanceof ViewGroup.MarginLayoutParams)) return 0;
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            return margins.topMargin + margins.bottomMargin;
        }
    }

    /**
     * Has the grid sheet rest as high as its header and boards plus the room its footer takes, so
     * Create new board sits right under the last board. Pinterest sets the sheet a fixed height,
     * sized for three boards, and pins the footer to the bottom of the screen over it, so with
     * fewer boards there was a gap between the last one and Create new board.
     *
     * <p>The sheet keeps Pinterest's height and its bottom sheet's peek height, how much of it shows
     * at rest, is lowered instead, along with the peek Pinterest's sheet controller keeps to put
     * back, as Pinterest's own clamp does. A sheet cut to its boards' height (#67) ended up as high
     * at rest as all the way up, so an upward drag had nowhere to go, and Pinterest's sheet takes
     * that as a drag down and closes while the finger is still down. The extra height above lets it
     * go up and snap back, as at Pinterest's own height. Never higher at rest than Pinterest has it.
     */
    static final class GridFitter implements View.OnLayoutChangeListener, Runnable {
        private final View sheet;
        @Nullable private final View footer;
        /** Pinterest's own peek height, the most it's given here, or 0 until Pinterest has set one. */
        private int limit;
        /** The peek height last set here, or 0. */
        private int ours;
        private boolean posted, missing;

        GridFitter(View sheet, @Nullable View footer) {
            this.sheet = sheet;
            this.footer = footer;
        }

        @Override
        public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            if (posted) return;
            posted = true;
            Utils.runOnMainThread(this);
        }

        @Override
        public void run() {
            posted = false;
            try {
                if (!FIT.equals(size())) return;
                Object behavior = behavior(sheet);
                if (behavior == null) {
                    if (!missing) HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "grid sheet has no bottom sheet behavior, left at its own height");
                    missing = true;
                    return;
                }
                // A peek that isn't the one set here is Pinterest's.
                int current = peekOf(behavior);
                if (current > 0 && current != ours) limit = current;
                int need = needed();
                if (limit <= 0 || need <= 0) return;
                int peek = Math.min(need, limit);
                if (peek == current) return;
                Logger.printDebug(() -> "Grid sheet fit: sheet " + sheet.getHeight() + ", boards and footer need " + need
                        + ", Pinterest's peek " + limit + ", now " + peek);
                ours = peek;
                peekTo(behavior, peek);
            } catch (RuntimeException failure) {
                HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "grid sheet fit", failure);
            }
        }

        /**
         * The height that ends the sheet's boards where its footer starts, or 0 while the list holds
         * nothing yet: the header and whatever else is above the list, the list's rows, and from the
         * footer's top down to the bottom of the screen the sheet rests on. Laid-out positions, not
         * window ones: a sheet being dragged or a footer sliding in moves on screen without changing
         * what the sheet needs.
         */
        private int needed() {
            View list = list(sheet);
            ViewParent parent = sheet.getParent();
            if (list == null || list.getHeight() <= 0 || !(parent instanceof View)) return 0;
            int range = range(list);
            int above = topWithin(list, sheet);
            if (range <= 0 || above < 0) return 0;
            View bottom = (View) parent;
            int covered = 0;
            if (footer != null && footer.getVisibility() == View.VISIBLE && footer.getHeight() > 0) {
                int footerTop = topWithin(footer, bottom);
                if (footerTop >= 0) covered = Math.max(0, bottom.getHeight() - footerTop);
            }
            return above + list.getPaddingTop() + range + covered;
        }

        /** How far [view]'s top is laid out below [ancestor]'s, or -1 when it isn't inside it. */
        private static int topWithin(View view, View ancestor) {
            int top = 0;
            for (View at = view; at != ancestor; ) {
                top += at.getTop();
                ViewParent up = at.getParent();
                if (!(up instanceof View)) return -1;
                at = (View) up;
            }
            return top;
        }
    }
}
