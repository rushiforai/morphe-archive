package app.morphe.extension.syncforreddit.ui.expressive;

import android.app.Dialog;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Sync's sheets and dialogs in the Expressive style: a sheet rounded 28dp at its top on the low
 * container, Material's 32 by 4dp handle, and its rows as one segmented group, 2dp apart, with
 * the chosen row a pill; a dialog rounded 28dp on the high container.
 *
 * <p>Reached from the glass look's hooks, which hand over to this where the style is chosen. A
 * sheet is a window of its own and goes with its rows, so nothing has to be given back.
 */
public final class ExpressiveSheets {
    private ExpressiveSheets() {}

    private static final String SHEET = "design_bottom_sheet";
    private static final String HANDLE = "section_header_view_drag_button";
    private static final String ROW_TITLE = "view_material_row_title";
    /** The words of a row in one of Sync's lists to choose one thing from, beside its radio. */
    private static final String RADIO_ROW = "abstract_radio_selection_dialog_bottom_sheet_item_text_view";
    /** A sheet's two buttons at its foot, such as Change view's Cancel and Customize view. */
    private static final String NEGATIVE = "action_button_negative";
    private static final String POSITIVE = "action_button_positive";

    /** What Sync last set on each row, and what it was given in its place. */
    private static final Map<View, Drawable> syncs = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Drawable> given = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The window animation Sync gives a sheet dropping from the top, answered with none where
     * the sheet stands behind a dropdown: the dropdown makes its own entrance, and the window
     * sliding down from above carried it over the toolbar as it opened.
     */
    public static int windowAnimation(Object fragment, int sync) {
        try {
            return ToolbarMenu.took(fragment) ? 0 : sync;
        } catch (Throwable ex) {
            return sync;
        }
    }

    /**
     * Called as one of Sync's sheets is given its view.
     *
     * @return Whether the style took the sheet, so the glass look leaves it alone.
     */
    public static boolean sheet(Object fragment, @Nullable View view) {
        if (view == null) return false;
        boolean styled = ExpressiveConfig.styled();
        // Menus as dropdowns is a setting of its own, read in any style (issue #84): Stock and
        // Glass can have it too, and a sheet it does not take goes on to the style chosen.
        boolean drops = ExpressiveConfig.dropdowns();
        if (!styled && !drops) return false;
        try {
            boolean top = fromTheTop(fragment);
            if (drops) {
                // Opened from a button in the toolbar: a dropdown from that button stands in for
                // it. Or from a card's chevron, the trailing half of Expressive's split button.
                android.graphics.Rect chevron = Cards.lastChevron();
                if (chevron != null && ToolbarMenu.take(fragment, view, chevron)) return true;
                if (top && ToolbarMenu.take(fragment, view, null)) return true;
                // A sort, opened from anywhere: the feed's chip, a button of the bar, the
                // floating button, or the comment bar. A dropdown from the button pressed stands
                // in for it, rather than a sheet from the foot of the screen.
                if (isSort(fragment) || isMenu(fragment)) {
                    android.graphics.Rect pressed = ToolbarMenu.pressedAt(fragment, view);
                    if (pressed != null && ToolbarMenu.take(fragment, view, pressed)) return true;
                }
            }
            if (!styled) return false;
            if (!ExpressiveConfig.sheets) return true;
            if (!top) underTheHandle(fragment);
            later(view, top, 0);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not dress a sheet: " + ex);
        }
        return true;
    }

    /**
     * Whether the sheet is a menu: a list of things to choose from and nothing else, which is
     * what drops down from the button pressed. Every one of Sync's selection sheets (comment,
     * subreddit, link, and message options, Copy, Share, the flair list, and the rest), every
     * list to choose one thing from (Change view among them), the post's own menu, and the grids
     * of actions. Not a confirmation, a box to type in, a searchable list, the Explore panel, a
     * progress sheet, rules, a wiki page, or a table, which are not menus.
     */
    private static boolean isMenu(Object fragment) {
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            String name = type.getSimpleName();
            if (name.equals("AbstractSelectionDialogBottomSheet")
                    || name.equals("AbstractRadioSelectionDialogBottomSheet")
                    || name.equals("PostMoreBottomSheetFragment")
                    || name.equals("ActionsBottomSheetFragment")
                    || name.equals("CommentActionsBottomSheetFragment")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the sheet is one of Sync's sorts: posts by subreddit, profile, search, or
     * multireddit ({@code "Subreddit sort"} and its kin), comments ({@code "Comment sort"}), or
     * the span a sort is taken over, which is the one whose arguments carry {@code current_sort}.
     */
    private static boolean isSort(Object fragment) {
        try {
            Object title = fragment.getClass().getMethod("getTitle").invoke(fragment);
            if (title instanceof String && ((String) title).endsWith(" sort")) return true;
        } catch (Throwable ignored) {
            // Not a sheet with a heading.
        }
        android.os.Bundle arguments = argumentsOf(fragment);
        return arguments != null && arguments.containsKey("current_sort");
    }

    /** A fragment's arguments, found by shape: androidx's accessor is renamed. */
    @Nullable
    private static android.os.Bundle argumentsOf(Object fragment) {
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("androidx.fragment.app.Fragment")) continue;
            for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0
                        || method.getReturnType() != android.os.Bundle.class
                        || java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
                try {
                    method.setAccessible(true);
                    Object found = method.invoke(fragment);
                    if (found instanceof android.os.Bundle) return (android.os.Bundle) found;
                } catch (Throwable ignored) {
                    // requireArguments throws where there are none.
                }
            }
        }
        return null;
    }

    /**
     * Whether the sheet drops from the top, as a menu opened from the toolbar does: Sync's sheet
     * base notes where the last touch was and answers it through {@code d4()}. Such a sheet is
     * rounded at its foot rather than its top, which sits under the status bar.
     */
    private static boolean fromTheTop(Object fragment) {
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Method asked = type.getDeclaredMethod("d4");
                if (asked.getReturnType() != boolean.class) continue;
                asked.setAccessible(true);
                return (Boolean) asked.invoke(fragment);
            } catch (NoSuchMethodException ignored) {
                // Further up.
            } catch (Throwable ex) {
                return false;
            }
        }
        return false;
    }

    /** Dresses the sheet once its window holds it, asking again for a few frames if not yet. */
    /**
     * A sheet from the foot of the screen runs on under the gesture handle, as Material's does.
     * On a tablet Sync gives the sheet's window an opaque navigation bar, so the sheet stopped
     * flat above a band of another color across the whole screen, which read as cut off. Where
     * the bar is already clear, Material has the sheet under it and nothing is changed. Only the
     * foot is let go of: the sheet's container stops below the status bar.
     */
    private static void underTheHandle(Object fragment) {
        if (android.os.Build.VERSION.SDK_INT < 30) return;
        Dialog dialog = ToolbarMenu.dialogOf(fragment);
        if (dialog == null || dialog.getWindow() == null) return;
        android.view.Window window = dialog.getWindow();
        if (android.graphics.Color.alpha(window.getNavigationBarColor()) < 255) return;
        window.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        window.setDecorFitsSystemWindows(false);
        android.view.WindowManager.LayoutParams params = window.getAttributes();
        params.setFitInsetsTypes(0);
        window.setAttributes(params);
        // Clear of the status bar still: the window now runs the whole screen, and a sheet tall
        // enough to open all the way, a post's options held in a feed, ran on up under the clock
        // and the icons. The sheet's container is held below the status bar instead, since the
        // window's own fitting does not move its frame once it is laid out in the screen.
        View decor = window.getDecorView();
        decor.setOnApplyWindowInsetsListener((view, insets) -> {
            View container = view.findViewById(ExpressiveLook.id("container"));
            if (container != null
                    && container.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
                int top = insets.getInsets(android.view.WindowInsets.Type.statusBars()).top;
                android.view.ViewGroup.MarginLayoutParams at =
                        (android.view.ViewGroup.MarginLayoutParams) container.getLayoutParams();
                if (at.topMargin != top) {
                    at.topMargin = top;
                    container.setLayoutParams(at);
                }
            }
            return view.onApplyWindowInsets(insets);
        });
        decor.requestApplyInsets();
    }

    /**
     * Dresses the sheet before its first frame is drawn, from a pre-draw rather than a post: a
     * posted dressing ran after the sheet had begun sliding in, so its first frames were Sync's
     * own sheet, its rows floating over the feed with no pane behind them. The first two frames
     * wait for the dressing; after that the sheet is drawn whatever it is wearing.
     */
    private static void later(View view, boolean top, int tries) {
        int[] frames = {0};
        ViewTreeObserver.OnPreDrawListener[] listener = new ViewTreeObserver.OnPreDrawListener[1];
        listener[0] = () -> {
            boolean done;
            try {
                View root = view.getRootView();
                Spinners.dress(root, ExpressiveConfig.styled() && ExpressiveConfig.loading,
                        ExpressiveLook.dark(), root.getResources().getDisplayMetrics().density);
                done = dress(root, top);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not dress a sheet: " + ex);
                done = true;
            }
            frames[0]++;
            if (done || frames[0] >= 10) {
                view.getViewTreeObserver().removeOnPreDrawListener(listener[0]);
            }
            return done || frames[0] > 2;
        };
        view.getViewTreeObserver().addOnPreDrawListener(listener[0]);
    }

    private static final String COMMENT_RESULTS = "bottom_sheet_comment_search_recycler";
    private static final String COMMENT_RESULT = "comment_row_base";
    private static final String COMMENT_RESULT_RULE = "search_divider";

    /**
     * A thread's search results as the thread's own comments are: each a rounded segment on the
     * segment color, set in from the sides and a little apart, where they were flat rows under
     * rules. Asked each frame, since the results are bound again as the reader types.
     */
    private static void commentResults(View sheet, boolean dark, float density) {
        View list = sheet.findViewById(ExpressiveLook.id(COMMENT_RESULTS));
        if (!(list instanceof ViewGroup)) return;
        for (View rule : ExpressiveLook.all(list, COMMENT_RESULT_RULE)) {
            if (rule.getVisibility() != View.GONE) rule.setVisibility(View.GONE);
        }
        int fill = Colors.segment(dark);
        for (View result : ExpressiveLook.all(list, COMMENT_RESULT)) {
            if (result.getBackground() instanceof GradientDrawable
                    && Integer.valueOf(fill).equals(resultFills.get(result))) {
                continue;
            }
            GradientDrawable pane = new GradientDrawable();
            pane.setColor(fill);
            pane.setCornerRadius(20 * density);
            result.setBackground(pane);
            resultFills.put(result, fill);
            if (result.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams at =
                        (ViewGroup.MarginLayoutParams) result.getLayoutParams();
                int side = Math.round(8 * density);
                at.setMargins(side, Math.round(2 * density), side, Math.round(2 * density));
                result.setLayoutParams(at);
                // The words where a comment's are in the thread, 8dp inside its segment: the
                // margin is taken back out of the row's own padding, once.
                if (resultFills.get(result) != null && result.getTag(ExpressiveLook.id(COMMENT_RESULT)) == null
                        && result.getPaddingLeft() >= side) {
                    result.setTag(ExpressiveLook.id(COMMENT_RESULT), Boolean.TRUE);
                    result.setPadding(result.getPaddingLeft() - side, result.getPaddingTop(),
                            Math.max(0, result.getPaddingRight() - side), result.getPaddingBottom());
                }
            }
        }
    }

    /** The fill each search result was given, so it is set once rather than every frame. */
    private static final java.util.Map<View, Integer> resultFills =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The first view under this one whose class has this simple name, or null. */
    @androidx.annotation.Nullable
    private static View firstOfClass(View view, String name) {
        if (view.getClass().getSimpleName().equals(name)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                View found = firstOfClass(group.getChildAt(at), name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static final String SEARCH_LIST = "bottom_sheet_subreddits_recyclerview";
    private static final String SEARCH_ROW = "subreddit_textview";
    private static final java.util.Map<View, Boolean> searching = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The thin lines between the field, the button, and the results, and what they were. */
    private static final java.util.Map<View, Integer> rules = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The search panel's results as Material's grouped list: each section's subreddits, feeds,
     * and actions a group of segments under its heading, as the settings are. The list is
     * filled again on every key, so it is grouped on every frame it changes, from the list's own
     * pre-draw for as long as the sheet is open.
     */
    private static void searchResults(View sheet) {
        View found = sheet.findViewById(ExpressiveLook.id(SEARCH_LIST));
        if (!(found instanceof ViewGroup) || searching.containsKey(found)) return;
        ViewGroup list = (ViewGroup) found;
        searching.put(list, Boolean.TRUE);
        float density = list.getResources().getDisplayMetrics().density;
        list.getViewTreeObserver().addOnPreDrawListener(() -> {
            try {
                boolean on = ExpressiveConfig.styled() && ExpressiveConfig.sheets;
                boolean dark = ExpressiveLook.dark();
                Parts.group(list, child -> child.getHeight() > 32 * density
                        && child.findViewById(ExpressiveLook.id(SEARCH_ROW)) != null,
                        on, dark, density);
                underTheHandle(list, on);
                for (int at = 0; at < list.getChildCount(); at++) {
                    View child = list.getChildAt(at);
                    rule(child, list, on, density);
                    if (child instanceof ViewGroup) {
                        ViewGroup row = (ViewGroup) child;
                        for (int in = 0; in < row.getChildCount(); in++) {
                            rule(row.getChildAt(in), list, on, density);
                        }
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not group the search results: " + ex);
            }
            return true;
        });
    }

    /** Each view's bottom padding moved onto the list, and the list's own, to give back. */
    private static final Map<View, int[]> lowered = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The panel's list runs on under the gesture handle, as the feed does. The sheet runs to the
     * foot of the screen and a layout inside it holds the list above the navigation bar as
     * bottom padding, so the rows were cut off along a line over the handle as they scrolled,
     * with the sheet's plain ground showing below it: a band. That padding is moved onto the
     * list itself, which stops clipping to it, so the last row still comes to rest above the
     * handle and the others scroll under it.
     */
    private static void underTheHandle(ViewGroup list, boolean on) {
        View sheet = list.getRootView().findViewById(ExpressiveLook.id("design_bottom_sheet"));
        if (on) {
            // Worked out afresh each frame from what each holder had, so padding a holder is
            // given again (insets arrive more than once) is moved once and never added twice.
            int moved = 0;
            for (Object up = list.getParent(); up instanceof View; up = ((View) up).getParent()) {
                View holder = (View) up;
                if (holder.getPaddingBottom() > 0) {
                    lowered.put(holder, new int[] {holder.getPaddingBottom()});
                    holder.setPadding(holder.getPaddingLeft(), holder.getPaddingTop(),
                            holder.getPaddingRight(), 0);
                }
                int[] was = lowered.get(holder);
                if (was != null) moved += was[0];
                if (holder == sheet) break;
            }
            if (moved > 0 || lowered.containsKey(list)) {
                if (!lowered.containsKey(list)) {
                    lowered.put(list, new int[] {list.getPaddingBottom(), list.getClipToPadding() ? 1 : 0});
                }
                int wanted = lowered.get(list)[0] + moved;
                if (list.getPaddingBottom() != wanted) {
                    list.setPadding(list.getPaddingLeft(), list.getPaddingTop(),
                            list.getPaddingRight(), wanted);
                }
                if (list.getClipToPadding()) list.setClipToPadding(false);
            }
        } else {
            int[] own = lowered.remove(list);
            if (own != null) {
                list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), own[0]);
                list.setClipToPadding(own[1] == 1);
            }
            for (Object up = list.getParent(); up instanceof View; up = ((View) up).getParent()) {
                View holder = (View) up;
                int[] was = lowered.remove(holder);
                if (was != null) {
                    holder.setPadding(holder.getPaddingLeft(), holder.getPaddingTop(),
                            holder.getPaddingRight(), was[0]);
                }
                if (holder == sheet) break;
            }
        }
    }

    /**
     * Hides one of the thin lines Sync draws across the panel, which the groups' gaps stand in
     * for, or gives it back: a view with nothing in it, as wide as the list and no more than 2dp
     * tall. Sync's divider is a view of its own, so it is told by its shape rather than its class.
     */
    private static void rule(View view, View list, boolean on, float density) {
        if (view instanceof ViewGroup || view instanceof android.widget.TextView
                || view instanceof ImageView || view.getHeight() > 2 * density
                || view.getWidth() < list.getWidth() / 2) {
            return;
        }
        if (on && view.getVisibility() != View.INVISIBLE) {
            if (!rules.containsKey(view)) rules.put(view, view.getVisibility());
            view.setVisibility(View.INVISIBLE);
        } else if (!on && rules.containsKey(view)) {
            view.setVisibility(rules.remove(view));
        }
    }

    /** @return Whether there was a sheet to dress. */
    private static boolean dress(View root, boolean top) {
        View sheet = root.findViewById(ExpressiveLook.id(SHEET));
        if (sheet == null) return false;
        float density = sheet.getResources().getDisplayMetrics().density;
        boolean dark = ExpressiveLook.dark();
        float radius = 28 * density;
        GradientDrawable pane = new GradientDrawable();
        pane.setColor(Colors.containerLow(dark));
        pane.setCornerRadii(top ? new float[] {0, 0, 0, 0, radius, radius, radius, radius}
                : new float[] {radius, radius, radius, radius, 0, 0, 0, 0});
        clear(sheet, sheet.getWidth(), 5);
        sheet.setBackground(pane);
        sheet.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View of, Outline outline) {
                if (top) {
                    outline.setRoundRect(0, -Math.round(radius), of.getWidth(), of.getHeight(),
                            radius);
                } else {
                    outline.setRoundRect(0, 0, of.getWidth(),
                            of.getHeight() + Math.round(radius), radius);
                }
            }
        });
        sheet.setClipToOutline(true);
        // A subreddit's icon at the head of its About sheet, in the same shape as the header's.
        Avatars.dress(sheet, ExpressiveConfig.shapes, density);
        liftWhileDragged(sheet, dark, density);
        searchResults(sheet);
        View handle = sheet.findViewById(ExpressiveLook.id(HANDLE));
        // The thread's search draws its handle as a DragButton with no id of its own.
        if (handle == null) handle = firstOfClass(sheet, "DragButton");
        if (handle instanceof ImageView) {
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(Colors.onSurfaceVariant(dark));
            pill.setCornerRadius(2 * density);
            pill.setSize(Math.round(32 * density), Math.round(4 * density));
            ImageView drawn = (ImageView) handle;
            drawn.setImageDrawable(pill);
            drawn.setImageTintList(null);
            drawn.setColorFilter(null);
            drawn.setScaleType(ImageView.ScaleType.CENTER);
            // Sync centers its handle 23dp down, which left the pill 1dp off the heading's top.
            // Raised to 17dp, the heading has room under it, as in Material's sheets.
            drawn.setTranslationY(-6 * density);
            // Over a subreddit's banner, which Sync lays over it on the About sheet; drawn
            // above it with no shadow.
            drawn.setOutlineProvider(null);
            drawn.setTranslationZ(density);
            ViewGroup.LayoutParams params = drawn.getLayoutParams();
            int wide = Math.round(32 * density);
            if (params != null && params.width >= 0 && params.width < wide) {
                params.width = wide;
                drawn.setLayoutParams(params);
            }
        }
        sheet.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!sheet.isAttachedToWindow()) {
                    sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                try {
                    segments(sheet, dark, density);
                    buttons(sheet, dark, density);
                    commentResults(sheet, dark, density);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "expressive: could not lay a sheet's rows out: " + ex);
                    sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                return true;
            }
        });
        segments(sheet, dark, density);
        return true;
    }

    /** Takes away whatever Sync paints edge to edge in the sheet, so the pane shows. */
    private static void clear(View view, int width, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) return;
        // A list's items are bound and drawn by the list, and say which is chosen by what they
        // are drawn on, so nothing inside one is cleared.
        if (view.getClass().getName().endsWith("RecyclerView")) return;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child.getBackground() instanceof ColorDrawable && child.getWidth() >= width - 2
                    && child.findViewById(ExpressiveLook.id(ROW_TITLE)) != child) {
                if (!isRow(child)) child.setBackground(null);
            }
            clear(child, width, depth - 1);
        }
    }

    /**
     * The row an item of a list is, or holds: a list's items can be a holder wrapped around the
     * row itself, as in Sync's selection sheets.
     */
    @Nullable
    private static View rowIn(View item) {
        if (isRow(item)) return item;
        if (!(item instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) item;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (isRow(child) && child.getWidth() >= item.getWidth() * 0.9f) return child;
        }
        return null;
    }

    private static boolean isRow(View view) {
        // Clickable, or every wrapper around the rows would count as one: the words are found
        // anywhere beneath. A list to choose one thing from holds a radio and its words.
        return view instanceof ViewGroup && view.isClickable()
                && (view.findViewById(ExpressiveLook.id(ROW_TITLE)) != null
                    || view.findViewById(ExpressiveLook.id(RADIO_ROW)) != null);
    }

    /** The row whose radio is checked, in a list to choose one thing from, or null. */
    @Nullable
    private static View checkedIn(View[] rows, boolean[] row) {
        for (int at = 0; at < rows.length; at++) {
            if (!row[at] || !(rows[at] instanceof ViewGroup)) continue;
            if (hasChecked((ViewGroup) rows[at], 3)) return rows[at];
        }
        return null;
    }

    private static boolean hasChecked(ViewGroup group, int depth) {
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child instanceof android.widget.RadioButton
                    && ((android.widget.RadioButton) child).isChecked()) {
                return true;
            }
            if (child instanceof ViewGroup && depth > 0 && hasChecked((ViewGroup) child, depth - 1)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The sheet's buttons as Material's: pills, the one that goes on filled in the primary color
     * and the one that goes back in the high container. Sync draws them as rounded rectangles.
     */
    private static void buttons(View sheet, boolean dark, float density) {
        button(sheet.findViewById(ExpressiveLook.id(NEGATIVE)), Colors.containerHighest(dark),
                Colors.onSurface(dark), dark);
        button(sheet.findViewById(ExpressiveLook.id(POSITIVE)), Colors.primary(dark),
                Colors.onPrimary(dark), dark);
    }

    private static void button(@Nullable View button, int fill, int ink, boolean dark) {
        if (button == null || button.getHeight() == 0) return;
        Drawable now = button.getBackground();
        if (now != null && now == given.get(button)) return;
        float round = button.getHeight() / 2f;
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(round);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(round);
        Drawable made = new RippleDrawable(
                android.content.res.ColorStateList.valueOf(Colors.stateLayer(dark)), shape, mask);
        button.setBackgroundTintList(null);
        button.setBackground(made);
        given.put(button, made);
        if (button instanceof android.widget.TextView) {
            ((android.widget.TextView) button).setTextColor(ink);
        }
    }

    /**
     * Each run of rows side by side in one list as a segmented group: inset from the sheet's
     * sides, 2dp apart, the group's ends rounded 16dp and its inner corners 4dp, and the chosen
     * row a pill in the secondary container.
     */
    private static void segments(View sheet, boolean dark, float density) {
        List<ViewGroup> lists = new ArrayList<>();
        listsOf(sheet, 9, lists);
        int side = Math.round(12 * density);
        float outer = 16 * density;
        float inner = 4 * density;
        for (ViewGroup list : lists) {
            int count = list.getChildCount();
            boolean[] row = new boolean[count];
            View[] rows = new View[count];
            for (int at = 0; at < count; at++) {
                View child = list.getChildAt(at);
                View found = child.getVisibility() == View.VISIBLE ? rowIn(child) : null;
                rows[at] = found;
                row[at] = found != null && found.getWidth() >= list.getWidth() * 0.6f;
            }
            // The chosen row is the one Sync draws in a color unlike the rest's; where every row
            // is drawn alike, as in a menu, none is chosen.
            View theChosen = oddOneOut(rows, row);
            if (theChosen == null) theChosen = checkedIn(rows, row);
            for (int at = 0; at < count; at++) {
                if (!row[at]) continue;
                View child = rows[at];
                boolean first = previous(row, at) < 0;
                boolean last = next(row, at) < 0;
                Drawable now = child.getBackground();
                int shape = (first ? 1 : 0) | (last ? 2 : 0) | (child == theChosen ? 4 : 0);
                Integer had = shapes.get(child);
                if (now == given.get(child) && now != null && had != null && had == shape) continue;
                if (now != given.get(child)) syncs.put(child, now);
                shapes.put(child, shape);
                boolean chosen = child == theChosen;
                ViewGroup.LayoutParams params = child.getLayoutParams();
                if (params instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
                    if (around.leftMargin != side || around.rightMargin != side) {
                        around.leftMargin = side;
                        around.rightMargin = side;
                        child.setLayoutParams(around);
                    }
                }
                Drawable made;
                if (chosen) {
                    made = pill(Colors.secondaryContainer(dark), dark, density);
                } else {
                    made = Parts.segment(Colors.surfaceBright(dark), first ? outer : inner,
                            last ? outer : inner, Math.round(density), dark);
                }
                given.put(child, made);
                child.setBackground(made);
            }
        }
    }

    private static final Map<View, Integer> shapes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static int previous(boolean[] row, int at) {
        return at > 0 && row[at - 1] ? at - 1 : -1;
    }

    private static int next(boolean[] row, int at) {
        return at < row.length - 1 && row[at + 1] ? at + 1 : -1;
    }

    /**
     * The row Sync drew in a color of its own, as it marks the chosen one, or null where none or
     * several are. A row's color is read off what Sync last set behind it.
     */
    /** The row Sync marks as chosen among these, by its color, or null where none is. */
    @Nullable
    static View chosenAmong(List<View> rows) {
        View[] all = rows.toArray(new View[0]);
        boolean[] row = new boolean[all.length];
        java.util.Arrays.fill(row, true);
        return oddOneOut(all, row);
    }

    @Nullable
    private static View oddOneOut(View[] rows, boolean[] row) {
        java.util.Map<Integer, Integer> counts = new java.util.HashMap<>();
        Integer[] colors = new Integer[rows.length];
        for (int at = 0; at < rows.length; at++) {
            if (!row[at]) continue;
            View child = rows[at];
            Drawable sync = child.getBackground() == given.get(child) ? syncs.get(child)
                    : child.getBackground();
            colors[at] = colorOf(sync);
            Integer key = colors[at] == null ? Integer.valueOf(0) : colors[at];
            Integer seen = counts.get(key);
            counts.put(key, seen == null ? 1 : seen + 1);
        }
        if (counts.size() != 2) return null;
        View odd = null;
        for (int at = 0; at < rows.length; at++) {
            if (!row[at]) continue;
            Integer key = colors[at] == null ? Integer.valueOf(0) : colors[at];
            if (counts.get(key) == 1 && colors[at] != null && (colors[at] >>> 24) > 0) {
                if (odd != null) return null;
                odd = rows[at];
            }
        }
        return odd;
    }

    @Nullable
    private static Integer colorOf(@Nullable Drawable sync) {
        if (sync instanceof ColorDrawable) return ((ColorDrawable) sync).getColor();
        if (sync instanceof GradientDrawable && android.os.Build.VERSION.SDK_INT >= 24) {
            android.content.res.ColorStateList color = ((GradientDrawable) sync).getColor();
            return color == null ? null : color.getDefaultColor();
        }
        return null;
    }

    static Drawable pill(int fill, boolean dark, float density) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(100 * density);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(100 * density);
        RippleDrawable pressed = new RippleDrawable(
                android.content.res.ColorStateList.valueOf(Colors.stateLayer(dark)), shape, mask);
        int gap = Math.round(density);
        return new Gap(pressed, 0, gap, 0, gap);
    }

    private static void listsOf(View view, int depth, List<ViewGroup> into) {
        if (!(view instanceof ViewGroup) || depth == 0) return;
        ViewGroup group = (ViewGroup) view;
        int rows = 0;
        boolean list = group.getClass().getName().endsWith("RecyclerView");
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (list ? rowIn(child) != null : isRow(child)) rows++;
        }
        if (rows >= 2 || (rows == 1 && list)) {
            into.add(group);
            if (list) return;
        }
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (!isRow(child)) listsOf(child, depth - 1, into);
        }
    }

    /**
     * Called as one of Sync's dialogs or ours is made.
     *
     * @return Whether the style took the dialog, so the glass look leaves it alone.
     */
    public static boolean dialog(@Nullable Dialog dialog) {
        if (dialog == null || !ExpressiveConfig.styled()) return false;
        if (!ExpressiveConfig.dialogs) return true;
        try {
            Window window = dialog.getWindow();
            if (window == null) return true;
            WindowManager.LayoutParams at = window.getAttributes();
            if (at.width == ViewGroup.LayoutParams.MATCH_PARENT
                    && at.height == ViewGroup.LayoutParams.MATCH_PARENT) {
                return true;
            }
            float density = window.getDecorView().getResources().getDisplayMetrics().density;
            GradientDrawable pane = new GradientDrawable();
            pane.setCornerRadius(28 * density);
            pane.setColor(Colors.containerHigh(ExpressiveLook.dark()));
            window.setBackgroundDrawable(new InsetDrawable(pane, Math.round(24 * density)));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not dress a dialog: " + ex);
        }
        return true;
    }

    /** The preview a picture opens when held in a feed, as Sync makes it. */
    public static void peekDialog(@androidx.annotation.Nullable Dialog dialog) {
        if (dialog == null || !ExpressiveConfig.styled() || !ExpressiveConfig.dialogs) return;
        Window window = dialog.getWindow();
        if (window != null) peek(window);
    }

    private static final String PEEK_OPTIONS = "peek_options";
    private static final String PEEK_IMAGE = "dialog_fragment_image_preview_image";

    /**
     * The preview a picture opens when held in a feed, a dialog over the whole screen: its row
     * of buttons as a floating toolbar, a pill on the dark container set in from the edges, as
     * a comment's actions are, where it was a 96dp band of bare icons over whatever lay at the
     * foot of the feed; and the picture rounded where it is drawn, as a card's picture is. Its
     * views arrive after the dialog is made, and the picture after them, so it is looked for on
     * each frame while the preview is up.
     */
    private static void peek(Window window) {
        View decor = window.getDecorView();
        float density = decor.getResources().getDisplayMetrics().density;
        boolean[] dressed = {false};
        ViewTreeObserver.OnPreDrawListener[] listening = new ViewTreeObserver.OnPreDrawListener[1];
        int[] frames = {0};
        listening[0] = () -> {
            try {
                if (!decor.isAttachedToWindow() || (!dressed[0] && ++frames[0] > 30)) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(listening[0]);
                    return true;
                }
                Spinners.dress(decor, ExpressiveConfig.loading, true, density);
                View options = decor.findViewById(ExpressiveLook.id(PEEK_OPTIONS));
                View image = decor.findViewById(ExpressiveLook.id(PEEK_IMAGE));
                if (options == null) return true;
                if (!dressed[0]) {
                    dressed[0] = true;
                    if (options.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams place =
                                (ViewGroup.MarginLayoutParams) options.getLayoutParams();
                        int side = Math.round(16 * density);
                        place.height = Math.round(64 * density);
                        place.setMargins(side, 0, side, side);
                        options.setLayoutParams(place);
                    }
                    GradientDrawable pill = new GradientDrawable();
                    pill.setColor(Colors.containerHigh(true));
                    pill.setCornerRadius(100 * density);
                    options.setBackground(pill);
                    options.setClipToOutline(true);
                    if (image instanceof ImageView) {
                        float corner = 24 * density;
                        image.setOutlineProvider(new ViewOutlineProvider() {
                            @Override
                            public void getOutline(View of, Outline outline) {
                                ImageView drawn = (ImageView) of;
                                android.graphics.drawable.Drawable picture = drawn.getDrawable();
                                if (picture == null || picture.getIntrinsicWidth() <= 0) {
                                    outline.setEmpty();
                                    return;
                                }
                                android.graphics.RectF at = new android.graphics.RectF(0, 0,
                                        picture.getIntrinsicWidth(), picture.getIntrinsicHeight());
                                drawn.getImageMatrix().mapRect(at);
                                at.offset(drawn.getPaddingLeft(), drawn.getPaddingTop());
                                outline.setRoundRect(Math.round(at.left), Math.round(at.top),
                                        Math.round(at.right), Math.round(at.bottom), corner);
                            }
                        });
                        image.setClipToOutline(true);
                    }
                }
                // The picture arrives, and is fitted, after the preview opens.
                if (image != null) image.invalidateOutline();
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not dress a preview: " + ex);
                decor.getViewTreeObserver().removeOnPreDrawListener(listening[0]);
            }
            return true;
        };
        decor.getViewTreeObserver().addOnPreDrawListener(listening[0]);
    }

    private static final String ACCOUNTS = "fragment_account_picker_card";
    private static final String ACCOUNT_ROWS = "fragment_account_picker_accounts_wrapper";

    /**
     * The account switcher, a dialog of its own: its card rounded 28dp on the dialog's
     * container, its hairlines turned into gaps, and its rows as two groups of segments, the
     * accounts with Add account and then Profile with Settings, as Android's own account
     * switcher draws them. Accounts are added to it after it is built, so it is looked at again
     * on any frame its rows change.
     */
    public static boolean accounts(@Nullable View view) {
        if (view == null || !ExpressiveConfig.styled()) return false;
        if (!ExpressiveConfig.dialogs) return true;
        int[] seen = {-1};
        ViewTreeObserver.OnPreDrawListener[] listening = new ViewTreeObserver.OnPreDrawListener[1];
        listening[0] = () -> {
            try {
                if (!view.isAttachedToWindow()) {
                    view.getViewTreeObserver().removeOnPreDrawListener(listening[0]);
                    return true;
                }
                View card = view.findViewById(ExpressiveLook.id(ACCOUNTS));
                if (card == null) return true;
                int rows = countRows(card);
                if (rows == seen[0]) return true;
                seen[0] = rows;
                dressAccounts(card);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not dress the accounts: " + ex);
                view.getViewTreeObserver().removeOnPreDrawListener(listening[0]);
            }
            return true;
        };
        view.getViewTreeObserver().addOnPreDrawListener(listening[0]);
        return true;
    }

    private static int countRows(View card) {
        View wrapper = card.findViewById(ExpressiveLook.id(ACCOUNT_ROWS));
        return wrapper instanceof ViewGroup ? ((ViewGroup) wrapper).getChildCount() : 0;
    }

    private static void dressAccounts(View card) {
        boolean dark = ExpressiveLook.dark();
        float density = card.getResources().getDisplayMetrics().density;
        GradientDrawable pane = new GradientDrawable();
        pane.setCornerRadius(28 * density);
        pane.setColor(Colors.containerHigh(dark));
        card.setBackground(pane);
        card.setClipToOutline(true);
        ViewGroup column = columnOf(card);
        if (column == null) return;
        for (int at = 0; at < column.getChildCount(); at++) {
            View child = column.getChildAt(at);
            if (!(child instanceof ViewGroup) && child.getId() == View.NO_ID
                    && child.getHeight() <= 3 * density) {
                // A hairline between parts: a gap instead.
                child.setBackground(null);
                ViewGroup.LayoutParams params = child.getLayoutParams();
                params.height = Math.round(8 * density);
                child.setLayoutParams(params);
                continue;
            }
            if (!(child instanceof android.widget.LinearLayout)) continue;
            List<View> rows = new ArrayList<>();
            ViewGroup group = (ViewGroup) child;
            for (int inner = 0; inner < group.getChildCount(); inner++) {
                View row = group.getChildAt(inner);
                if (row.getVisibility() != View.VISIBLE) continue;
                if (row.getId() == ExpressiveLook.id(ACCOUNT_ROWS) && row instanceof ViewGroup) {
                    ViewGroup accounts = (ViewGroup) row;
                    for (int account = 0; account < accounts.getChildCount(); account++) {
                        if (accounts.getChildAt(account).getVisibility() == View.VISIBLE) {
                            rows.add(accounts.getChildAt(account));
                        }
                    }
                } else {
                    rows.add(row);
                }
            }
            ViewGroup.LayoutParams params = group.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
                around.leftMargin = Math.round(12 * density);
                around.rightMargin = Math.round(12 * density);
                group.setLayoutParams(around);
            }
            float outer = 20 * density;
            float inner = 4 * density;
            for (int at2 = 0; at2 < rows.size(); at2++) {
                rows.get(at2).setBackground(Parts.segment(Colors.surfaceBright(dark),
                        at2 == 0 ? outer : inner, at2 == rows.size() - 1 ? outer : inner,
                        Math.max(1, Math.round(density)), dark));
            }
        }
    }

    @Nullable
    private static ViewGroup columnOf(View card) {
        View at = card;
        for (int depth = 0; depth < 4 && at instanceof ViewGroup; depth++) {
            ViewGroup group = (ViewGroup) at;
            if (group instanceof android.widget.LinearLayout && group.getChildCount() > 3) {
                return group;
            }
            if (group.getChildCount() == 0) return null;
            at = group.getChildAt(0);
        }
        return null;
    }


    /** The grid of actions on More actions, which Sync lets the reader hold and drag. */
    private static final String ACTION_GRID = "recycler";

    /**
     * Sync's More actions grid moves a held action with the finger but draws nothing under it,
     * so it read as an icon sliding over its neighbors. While a cell is away from its place it
     * stands on a raised rounded container, as Material draws a dragged item,
     * and is put back as it lands.
     */
    private static void liftWhileDragged(View sheet, boolean dark, float density) {
        View found = sheet.findViewById(ExpressiveLook.id(ACTION_GRID));
        if (!(found instanceof ViewGroup) || lifting.containsKey(found)) return;
        ViewGroup grid = (ViewGroup) found;
        lifting.put(grid, Boolean.TRUE);
        Map<View, Drawable> under = new java.util.HashMap<>();
        grid.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!grid.isAttachedToWindow()) {
                    grid.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                app.morphe.extension.syncforreddit.ui.sheet.ActionNames.oneLine(sheet);
                for (int at = 0; at < grid.getChildCount(); at++) {
                    View cell = grid.getChildAt(at);
                    boolean away = cell.getTranslationX() != 0 || cell.getTranslationY() != 0;
                    // Sync's helper raises the held cell; a cell merely animating into a new
                    // place is not raised, and is left as it is.
                    boolean held = away && cell.getElevation() > 0;
                    if (held && !under.containsKey(cell)) {
                        under.put(cell, cell.getBackground());
                        GradientDrawable raised = new GradientDrawable();
                        raised.setColor(Colors.containerHighest(dark));
                        raised.setCornerRadius(24 * density);
                        cell.setBackground(raised);
                    } else if (!held && under.containsKey(cell)) {
                        cell.setBackground(under.remove(cell));
                    }
                }
                return true;
            }
        });
    }

    private static final Map<View, Boolean> lifting = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

}
