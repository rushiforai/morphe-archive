package app.morphe.extension.syncforreddit.ui.tablet;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * The panes of tablet mode, resized by dragging a handle: one between the feed and the post, and
 * one beside the side bar.
 *
 * <p>Sync lays its tablet screen out as one horizontal {@code LinearLayout}: the side bar and
 * the feed in the first child, and {@code TabletSecondPaneFrameLayout} beside it, both weighted
 * one, so the split is always down the middle. A drag gives the two weights of their own, out
 * of a share kept per orientation, with a gap between them for the handle to sit in. The side
 * bar is given a width of its own, and the feed beside it is moved over by as much; wide enough,
 * it is Material's expanded side bar, each button's name beside its icon. The handles are small
 * views laid over the screen, since nothing of Sync's can be touched there. Double-tapping one
 * puts back what Sync had. Nothing changes until a handle is dragged, apart from the gaps.
 */
public final class PaneSplit {
    /** Whether the handle between the panes is offered. Matches the patch. */
    static final String RESIZE = "sync_up_panes_resize";
    /** Whether the handle beside the side bar is offered. Matches the patch. */
    static final String RAIL_RESIZE = "sync_up_panes_rail_resize";
    /**
     * Whether the handles are drawn at rest: the dots, and the gaps they sit in. Off, the panes
     * sit as Sync draws them and a handle only shows while it is held. Matches the patch.
     */
    static final String SHOWN = "sync_up_panes_handles_shown";
    /**
     * Whether each handle's size is locked, chosen by holding it: a locked handle does not drag
     * or go back to Sync's size on a double tap until it is held again and unlocked.
     */
    static final String LOCKED = "sync_up_panes_locked";
    static final String RAIL_LOCKED = "sync_up_panes_rail_locked";
    /** The first pane's share of the width, per orientation, once dragged. */
    private static final String SHARE = "sync_up_panes_share_";
    /** How wide the side bar was dragged, in dp, once dragged. */
    private static final String RAIL = "sync_up_panes_rail";

    /** The narrowest the feed may be made, beside the side bar, and the thread beside it. */
    private static final int FEED_AT_LEAST_DP = 320;
    private static final int SECOND_AT_LEAST_DP = 320;

    /**
     * The gap between the panes, while the handles are offered: drawn in the app's background
     * so it reads as a gap, with the handle in it. Material spaces panes this far apart.
     */
    private static final int GUTTER_DP = 12;
    /** The gap beside the side bar its handle sits in. */
    private static final int RAIL_GUTTER_DP = 12;
    /** How wide the ghost of a handle where a drag would land is, gap or none. */
    private static final int HINT_WIDE_DP = 12;

    /** Whether the handles and their gaps are drawn at rest. */
    private static boolean shown() {
        return SyncUpSettings.flag(SHOWN, true);
    }

    /**
     * The gap between the panes: none where the handles are hidden, Material's 24dp in the
     * Expressive style, and 12dp otherwise.
     */
    private static int gutterDp() {
        if (!shown()) return 0;
        return app.morphe.extension.syncforreddit.ui.expressive.Bars.paneHandle() ? 24 : GUTTER_DP;
    }

    /** The gap beside the side bar: none where the handles are hidden. */
    private static int railGutterDp() {
        return shown() ? RAIL_GUTTER_DP : 0;
    }

    /** How wide the side bar may be dragged, and from what width it shows its names. */
    private static final int RAIL_WIDEST_DP = 320;
    private static final int RAIL_NAMED_FROM_DP = 160;
    /** The room between an expanded side bar's icons and their names. */
    private static final int NAME_GAP_DP = 8;

    /** The handle's touch area, and the dots drawn in it. */
    private static final int HANDLE_WIDE_DP = 24;
    private static final int HANDLE_TALL_DP = 96;
    private static final float DOT_DP = 3.5f;
    private static final float DOTS_APART_DP = 8f;

    private static final long DOUBLE_TAP_MS = 300;
    /** Where Sync's pop-up menus open from their anchor, as its sheets' menus do. */
    private static final int MENU_GRAVITY = 5;
    /** How tall the place the lock menu opens from is, around the finger holding the handle. */
    private static final int MENU_ANCHOR_DP = 48;

    /**
     * How close a drag has to be let go to a snap point to land on it. The drag itself follows
     * the finger; near a snap point, where the edge would land is lit instead.
     */
    private static final int SNAP_DP = 12;
    /** Where the panes snap to: the middle, as Sync has them. The side bar snaps to its own. */
    private static final float PANE_SNAP = 0.5f;
    /**
     * The spring the edge follows the finger on: stiff enough to keep up, with a little
     * overshoot (a damping ratio of about 0.7).
     */
    private static final float SPRING_STIFFNESS = 900f;
    private static final float SPRING_DAMPING = 42f;

    /** How the ghost of a handle where a drag would land is drawn: its band and its dots. */
    private static final int HINT_FILL_ALPHA = 0x8C;
    private static final int HINT_DOTS_ALPHA = 0x80;

    /** How strongly the dots are drawn at rest and while held, and how they change between. */
    private static final int RESTING_ALPHA = 0x59;
    private static final int HELD_ALPHA = 0xF2;
    private static final long LIGHT_MS = 120;
    private static final long FADE_MS = 600;
    private static final long FADE_AFTER_MS = 1200;

    /** What a name added to a side bar's button is tagged with. */
    private static final String NAME_TAG = "sync-up-rail-name";

    /** What each screen's two panes had before a share was given, to be given back. */
    private static final Map<View, float[]> had = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The second pane's own left margin, before a gap was made beside it. */
    private static final Map<View, Integer> marginHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /**
     * Per screen: the side bar's own layout width, the feed's own margin, the side bar's own
     * measured width, the margin last given the feed, and how much of it was ours.
     */
    private static final Map<View, int[]> railHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Handle> handles = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Handle> railHandles = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The feed's margin as each side bar's handle was taken hold of, kept while it is held. */
    private static final Map<View, Integer> railDragFrom = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Every tablet screen watched, so a change of setting can lay each out again. */
    private static final Map<View, Boolean> roots = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Which settings are being listened to, since changing account changes the file. */
    @Nullable
    private static android.content.SharedPreferences listeningTo;

    private PaneSplit() {}

    /**
     * Listens for this patch's settings. The split is only settled as a frame is drawn, and a
     * switch turned over draws nothing on the screen behind, so it waited for a drag.
     */
    private static void listen() {
        android.content.SharedPreferences store = SyncUpSettings.store();
        if (store == null || store == listeningTo) return;
        listeningTo = store;
        SyncUpSettings.whenChanged("sync_up_panes_", () ->
                app.morphe.extension.shared.Utils.runOnMainThread(PaneSplit::again));
    }

    /** Lays every screen out again, and redraws its handles. */
    private static void again() {
        for (View root : new java.util.ArrayList<>(roots.keySet())) {
            if (root == null) continue;
            root.requestLayout();
            root.invalidate();
            for (Map<View, Handle> map : java.util.Arrays.asList(handles, railHandles)) {
                Handle handle = map.get(root);
                if (handle != null) handle.invalidate();
            }
        }
    }

    /** Called as Sync builds its tablet screen. */
    public static void watch(View view) {
        try {
            if (!(view instanceof LinearLayout)) return;
            LinearLayout root = (LinearLayout) view;
            roots.put(root, Boolean.TRUE);
            ViewTreeObserver.OnPreDrawListener each = () -> {
                try {
                    return settle(root);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "panes: could not settle the split: " + ex);
                    return true;
                }
            };
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.getViewTreeObserver().addOnPreDrawListener(each);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    v.getViewTreeObserver().removeOnPreDrawListener(each);
                    // Never taken off here: the handles are siblings of the screen in the same
                    // frame, which is walking its children to detach them as this is called, and
                    // a child taken out of that walk leaves a hole it then calls into. That took
                    // the app down on every fold. Where the window is going they go with it;
                    // otherwise they are taken off once the walk has finished.
                    for (Map<View, Handle> map : java.util.Arrays.asList(handles, railHandles)) {
                        Handle handle = map.remove(v);
                        if (handle == null) continue;
                        new android.os.Handler(android.os.Looper.getMainLooper())
                                .post(handle::takeOff);
                    }
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "panes: could not watch the tablet screen: " + ex);
        }
    }

    @Nullable
    private static View secondOf(LinearLayout root) {
        for (int at = 0; at < root.getChildCount(); at++) {
            View child = root.getChildAt(at);
            if ("TabletSecondPaneFrameLayout".equals(child.getClass().getSimpleName())) {
                return child;
            }
        }
        return null;
    }

    @Nullable
    private static ViewGroup railIn(View first) {
        if (!(first instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) first;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child.getClass().getName().endsWith("SyncNavigationRailView")) {
                return (ViewGroup) child;
            }
        }
        return null;
    }

    /** The feed beside the side bar, which Sync moves in from the left by the rail's width. */
    @Nullable
    private static View feedBeside(View first, View rail) {
        ViewGroup group = (ViewGroup) first;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child != rail && child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                    && ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).leftMargin > 0) {
                return child;
            }
        }
        return null;
    }

    /**
     * Sync's thin line down the right of the feed, which the gap stands in for: a bare view two
     * pixels of density wide, in the feed's frame.
     */
    @Nullable
    private static View lineIn(View first, float density) {
        return lineIn(first, density, 2);
    }

    @Nullable
    private static View lineIn(View view, float density, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) return null;
        ViewGroup group = (ViewGroup) view;
        for (int at = group.getChildCount() - 1; at >= 0; at--) {
            View child = group.getChildAt(at);
            if (child.getClass() == View.class && child.getWidth() > 0
                    && child.getWidth() <= 3 * density) {
                return child;
            }
            View found = lineIn(child, density, depth - 1);
            if (found != null) return found;
        }
        return null;
    }

    private static boolean landscape(View root) {
        return root.getWidth() > root.getHeight();
    }

    private static String shareKey(View root) {
        return SHARE + (landscape(root) ? "landscape" : "portrait");
    }

    private static float kept(String key) {
        try {
            String word = SyncUpSettings.word(key, "");
            return word.isEmpty() ? Float.NaN : Float.parseFloat(word);
        } catch (Throwable ex) {
            return Float.NaN;
        }
    }

    private static void keep(String key, float value) {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null) return;
        SharedPreferences.Editor edit = store.edit();
        if (Float.isNaN(value)) {
            edit.remove(key);
        } else {
            edit.putString(key, String.format(java.util.Locale.US, "%.3f", value));
        }
        edit.apply();
    }

    private static float density(View view) {
        return view.getResources().getDisplayMetrics().density;
    }

    /** @return Whether the frame may be drawn, which it may not while the panes are resized. */
    private static boolean settle(LinearLayout root) {
        View first = root.getChildCount() > 0 ? root.getChildAt(0) : null;
        View second = secondOf(root);
        if (first == null || second == null || first == second || root.getWidth() == 0) {
            return true;
        }
        listen();
        float density = density(root);
        boolean offered = SyncUpSettings.flag(RESIZE, true);
        boolean dual = offered && second.getVisibility() == View.VISIBLE;
        // The content frame the tablet screen is the child of, so the handles are laid over it.
        ViewGroup over = root.getParent() instanceof FrameLayout ? (ViewGroup) root.getParent() : null;
        boolean changed = false;

        // The gap between the panes, where the handle sits, and Sync's line given back without.
        if (second.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams around =
                    (ViewGroup.MarginLayoutParams) second.getLayoutParams();
            if (!marginHad.containsKey(root)) marginHad.put(root, around.leftMargin);
            int own = marginHad.get(root);
            int wanted = dual ? own + Math.round(gutterDp() * density) : own;
            if (around.leftMargin != wanted) {
                around.leftMargin = wanted;
                second.setLayoutParams(around);
                changed = true;
            }
        }
        View line = lineIn(first, density);
        if (line != null) {
            // With no second pane the line divides nothing, and stood down the edge of the
            // screen: faint in Sync's own shadow, a plain gray line in Expressive.
            boolean alone = second.getVisibility() != View.VISIBLE;
            int shown = alone || (dual && shown()) ? View.INVISIBLE : View.VISIBLE;
            if (line.getVisibility() != shown) line.setVisibility(shown);
        }

        Handle handle = handles.get(root);
        if (dual && handle == null && over != null) {
            handle = new Handle(root.getContext(), root, false);
            over.addView(handle);
            handles.put(root, handle);
        }
        if (handle != null) {
            int wanted = dual ? View.VISIBLE : View.GONE;
            if (handle.getVisibility() != wanted) handle.setVisibility(wanted);
        }

        // While the handle is held, the drag decides, not what was kept before it.
        float share = !offered ? Float.NaN
                : handle != null && handle.following() && !Float.isNaN(handle.dragged)
                ? handle.dragged : kept(shareKey(root));
        changed |= share(root, first, second, share);
        if (dual && handle != null && over != null) {
            int[] seam = new int[2];
            int[] origin = new int[2];
            int[] top = new int[2];
            second.getLocationInWindow(seam);
            over.getLocationInWindow(origin);
            root.getLocationInWindow(top);
            ViewGroup.LayoutParams tall = handle.getLayoutParams();
            if (tall.height != root.getHeight()) {
                tall.height = root.getHeight();
                handle.setLayoutParams(tall);
            }
            place(handle, seam[0] - origin[0] - gutterDp() * density / 2f,
                    top[1] - origin[1] + root.getHeight() / 2f);
        }

        changed |= settleRail(root, first, over, SyncUpSettings.flag(RAIL_RESIZE, true), dual,
                density);
        // While a handle is held the layout follows the finger, and cancelling the frame for it
        // left every move a frame behind.
        Handle railHandle = railHandles.get(root);
        boolean held = (handle != null && handle.following())
                || (railHandle != null && railHandle.following());
        return held || !changed;
    }

    private static void place(Handle handle, float middleX, float middleY) {
        float x = middleX - handle.getWidth() / 2f;
        float y = middleY - handle.getHeight() / 2f;
        if (handle.getTranslationX() != x) handle.setTranslationX(x);
        if (handle.getTranslationY() != y) handle.setTranslationY(y);
    }

    /**
     * The side bar at the width it was dragged to, the feed moved over by as much, and the
     * handle beside it.
     *
     * @return Whether anything had to be laid out again.
     */
    private static boolean settleRail(LinearLayout root, View first, @Nullable ViewGroup over,
                                      boolean offered, boolean dual, float density) {
        ViewGroup rail = railIn(first);
        View feed = rail == null ? null : feedBeside(first, rail);
        if (rail == null || feed == null || rail.getVisibility() != View.VISIBLE
                || !(feed.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            return false;
        }
        ViewGroup.LayoutParams size = rail.getLayoutParams();
        ViewGroup.MarginLayoutParams beside = (ViewGroup.MarginLayoutParams) feed.getLayoutParams();
        int[] was = railHad.get(root);
        if (was == null) {
            if (rail.getWidth() == 0) return false;
            was = new int[] {size.width, beside.leftMargin, rail.getWidth(), beside.leftMargin, 0};
            railHad.put(root, was);
        } else if (beside.leftMargin != was[3]) {
            // Something else moved the feed, such as the floating bar settling the rail: that
            // is its own margin now, less whatever this had added.
            was[1] = beside.leftMargin - was[4];
        }
        int narrow = was[2];

        Handle handle = railHandles.get(root);
        if (offered && handle == null && over != null) {
            handle = new Handle(root.getContext(), root, true);
            over.addView(handle);
            railHandles.put(root, handle);
        }
        if (handle != null) {
            int wanted = offered ? View.VISIBLE : View.GONE;
            if (handle.getVisibility() != wanted) handle.setVisibility(wanted);
        }

        float keptDp = offered ? kept(RAIL) : Float.NaN;
        float wantedPx = handle != null && handle.following() && !Float.isNaN(handle.dragged)
                ? handle.dragged : Float.isNaN(keptDp) ? narrow : keptDp * density;
        int width = Math.round(clampRail(root, first, dual, narrow, was, wantedPx, density));
        int added = width - narrow;
        // A gap for the handle to sit in, where the side bar would be flush against the feed:
        // the room Sync leaves past the side bar's own width, made up to a gutter.
        int leftOfRail = rail.getLeft() - first.getPaddingLeft();
        int spare = was[1] - Math.max(0, leftOfRail) - narrow;
        int room = offered ? Math.max(0, Math.round(railGutterDp() * density) - spare) : 0;
        boolean changed = false;
        int widthWanted = added == 0 ? was[0] : width;
        if (size.width != widthWanted) {
            size.width = widthWanted;
            rail.setLayoutParams(size);
            changed = true;
        }
        int margin = was[1] + added + room;
        // While the handle is held the feed slides over rather than being laid out again at
        // every step: a new width reflows every post on the screen, which made the drag drop
        // to a few frames a second. It takes its new width once the handle is let go.
        boolean held = handle != null && handle.following();
        int laid = margin;
        if (held) {
            Integer from = railDragFrom.get(root);
            if (from == null) {
                from = beside.leftMargin;
                railDragFrom.put(root, from);
            }
            laid = from;
            float slide = margin - from;
            if (feed.getTranslationX() != slide) feed.setTranslationX(slide);
        } else {
            railDragFrom.remove(root);
            if (feed.getTranslationX() != 0f) feed.setTranslationX(0f);
        }
        if (beside.leftMargin != laid) {
            beside.leftMargin = laid;
            feed.setLayoutParams(beside);
            changed = true;
        }
        was[3] = laid;
        was[4] = laid - was[1];

        name(rail, narrow, width >= RAIL_NAMED_FROM_DP * density, density);

        if (offered && handle != null && over != null && rail.getWidth() > 0) {
            int[] at = new int[2];
            int[] origin = new int[2];
            int[] feedAt = new int[2];
            rail.getLocationInWindow(at);
            over.getLocationInWindow(origin);
            feed.getLocationInWindow(feedAt);
            float right = at[0] + rail.getWidth();
            place(handle, (right + feedAt[0]) / 2f - origin[0],
                    at[1] - origin[1] + rail.getHeight() / 2f);
        }
        return changed;
    }

    /**
     * Keeps the side bar between its own width and as wide as leaves the feed room. With two
     * panes, the first pane grows to hold a wider side bar, as far as leaves the thread its own.
     */
    private static float clampRail(View root, View first, boolean dual, int narrow, int[] was,
                                   float wanted, float density) {
        float widest = RAIL_WIDEST_DP * density;
        float across = dual
                ? root.getWidth() - (gutterDp() + SECOND_AT_LEAST_DP) * density
                : first.getWidth();
        float room = narrow + across - was[1] - (railGutterDp() + FEED_AT_LEAST_DP) * density;
        widest = Math.min(widest, room);
        if (widest < narrow) return narrow;
        return Math.max(narrow, Math.min(widest, wanted));
    }

    /**
     * Each button's name beside its icon, while the side bar is wide enough to show it, and every
     * part of the side bar kept in the column its icons stand in when it is narrow.
     */
    private static void name(ViewGroup rail, int narrow, boolean named, float density) {
        float column = narrow / 2f;
        boolean wide = rail.getWidth() > narrow;
        ViewGroup buttons = null;
        for (int at = 0; at < rail.getChildCount(); at++) {
            View child = rail.getChildAt(at);
            if (child instanceof ViewGroup
                    && child.getClass().getName().contains("NavigationRailMenuView")) {
                buttons = (ViewGroup) child;
            } else if (child.getWidth() > 0) {
                // The avatar and the floating button, which Material centers.
                float shift = wide ? column - (child.getLeft() + child.getWidth() / 2f) : 0f;
                if (child.getTranslationX() != shift) child.setTranslationX(shift);
            }
        }
        if (buttons == null) return;
        Menu menu;
        try {
            menu = ((com.google.android.material.navigation.NavigationBarView) rail).g();
        } catch (Throwable ex) {
            menu = null;
        }
        // A change of mode repaints Material's pill, so the copy under a name is drawn afresh.
        boolean dark = darkNow();
        boolean modeChanged = dark != wasDark;
        wasDark = dark;
        int iconId = idOf(rail, "navigation_bar_item_icon_container");
        int indicatorId = idOf(rail, "navigation_bar_item_active_indicator_view");
        int imageId = idOf(rail, "navigation_bar_item_icon_view");
        for (int at = 0; at < buttons.getChildCount(); at++) {
            View item = buttons.getChildAt(at);
            if (!(item instanceof ViewGroup) || item.getVisibility() != View.VISIBLE) continue;
            ViewGroup group = (ViewGroup) item;
            View icon = group.findViewById(iconId);
            if (icon == null || icon.getWidth() == 0) continue;
            float shift = wide ? column - (icon.getLeft() + icon.getWidth() / 2f) : 0f;
            if (icon.getTranslationX() != shift) icon.setTranslationX(shift);
            TextView label = group.findViewWithTag(NAME_TAG);
            View indicator = group.findViewById(indicatorId);
            if (!named) {
                if (label != null && label.getVisibility() != View.GONE) {
                    label.setVisibility(View.GONE);
                }
                if (indicator != null && indicator.getVisibility() == View.INVISIBLE) {
                    indicator.setVisibility(View.VISIBLE);
                }
                continue;
            }
            if (label == null) {
                label = new TextView(item.getContext());
                label.setTag(NAME_TAG);
                label.setSingleLine(true);
                label.setEllipsize(android.text.TextUtils.TruncateAt.END);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                label.setDuplicateParentStateEnabled(true);
                label.setGravity(Gravity.CENTER_VERTICAL);
                label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                // First, so the pill it draws when chosen is behind the icon.
                group.addView(label, 0, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.START));
            }
            int start = Math.round(column + icon.getWidth() / 2f + NAME_GAP_DP * density);
            if (label.getMinHeight() != icon.getHeight()) label.setMinHeight(icon.getHeight());
            // Expanded, the chosen button's pill runs under its icon and its name together, as
            // Material draws an expanded rail's, in the pill Material drew round the icon.
            boolean chosen = item.isSelected()
                    && !app.morphe.extension.syncforreddit.ui.nav.BottomNavigationItems.markedWrongly(item);
            if (indicator != null) {
                if (indicator.getVisibility() == View.VISIBLE) indicator.setVisibility(View.INVISIBLE);
                Drawable pill = label.getBackground();
                if (modeChanged && pill != null) {
                    label.setBackground(null);
                    pill = null;
                }
                if (chosen && pill == null) {
                    int color = colorOf(indicator);
                    if (color != 0) {
                        android.graphics.drawable.GradientDrawable shape =
                                new android.graphics.drawable.GradientDrawable();
                        shape.setColor(color);
                        shape.setCornerRadius(icon.getHeight() / 2f);
                        int from = Math.round(column - icon.getWidth() / 2f);
                        label.setBackground(new android.graphics.drawable.InsetDrawable(
                                shape, from, 0, from, 0));
                    }
                } else if (!chosen && pill != null) {
                    label.setBackground(null);
                }
            }
            if (label.getPaddingLeft() != start) {
                label.setPadding(start, 0, Math.round(12 * density), 0);
            }
            CharSequence title = titleOf(menu, item);
            if (title != null && !title.toString().contentEquals(label.getText())) {
                label.setText(title);
            }
            // Level with the icon, wherever Material laid the name out.
            if (label.getHeight() > 0) {
                float level = icon.getTop() + icon.getHeight() / 2f
                        - (label.getTop() + label.getHeight() / 2f);
                if (label.getTranslationY() != level) label.setTranslationY(level);
            }
            // In the bar's own icon color, which is what the icons beside them are drawn in
            // and follows a change of mode at once, where the icons' tint list lags it.
            int ink = inkOf(group.findViewById(imageId));
            if (label.getCurrentTextColor() != ink) label.setTextColor(ink);
            if (label.getVisibility() != View.VISIBLE) label.setVisibility(View.VISIBLE);
        }
    }

    /**
     * The color Material fills a button's pill with, read off its drawing, since the field
     * holding it is the minifier's.
     */
    private static int colorOf(View indicator) {
        Drawable drawn = indicator.getBackground();
        int wide = indicator.getWidth();
        int tall = indicator.getHeight();
        if (drawn == null || wide <= 0 || tall <= 0) return 0;
        try {
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(
                    wide, tall, android.graphics.Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            android.graphics.Rect was = new android.graphics.Rect(drawn.getBounds());
            drawn.setBounds(0, 0, wide, tall);
            drawn.draw(canvas);
            drawn.setBounds(was);
            int color = bitmap.getPixel(wide / 2, tall / 2);
            bitmap.recycle();
            return color;
        } catch (Throwable ex) {
            return 0;
        }
    }

    private static boolean wasDark;

    private static int inkOf(@Nullable View icon) {
        try {
            return gb.i.D();
        } catch (Throwable ex) {
            ColorStateList tint = icon instanceof ImageView
                    ? ((ImageView) icon).getImageTintList() : null;
            return tint == null ? 0xFF808080 : tint.getDefaultColor();
        }
    }

    private static boolean darkNow() {
        try {
            return t7.s.e();
        } catch (Throwable ex) {
            return false;
        }
    }

    private static final Map<String, Integer> ids = new java.util.HashMap<>();

    private static int idOf(View view, String name) {
        Integer id = ids.get(name);
        if (id == null) {
            id = view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
            ids.put(name, id);
        }
        return id;
    }

    @Nullable
    private static CharSequence titleOf(@Nullable Menu menu, View item) {
        MenuItem found = menu == null ? null : menu.findItem(item.getId());
        CharSequence title = found == null ? null : found.getTitle();
        if (title == null) title = item.getContentDescription();
        return title == null ? null : title.toString().replace('\n', ' ');
    }

    /**
     * Gives the two panes the share, or gives them back what they had where there is none.
     *
     * @return Whether anything had to change.
     */
    private static boolean share(LinearLayout root, View first, View second, float share) {
        if (!(first.getLayoutParams() instanceof LinearLayout.LayoutParams)
                || !(second.getLayoutParams() instanceof LinearLayout.LayoutParams)) {
            return false;
        }
        LinearLayout.LayoutParams a = (LinearLayout.LayoutParams) first.getLayoutParams();
        LinearLayout.LayoutParams b = (LinearLayout.LayoutParams) second.getLayoutParams();
        if (Float.isNaN(share)) {
            float[] was = had.remove(root);
            if (was == null) return false;
            a.width = (int) was[0];
            a.weight = was[1];
            b.width = (int) was[2];
            b.weight = was[3];
            first.setLayoutParams(a);
            second.setLayoutParams(b);
            return true;
        }
        if (!had.containsKey(root)) {
            had.put(root, new float[] {a.width, a.weight, b.width, b.weight});
        }
        share = clamp(root, share);
        if (a.width == 0 && b.width == 0 && Math.abs(a.weight - share) < 0.0005f
                && Math.abs(b.weight - (1f - share)) < 0.0005f) {
            return false;
        }
        // Weighted from nothing, so the weights alone decide the widths: with both panes asking
        // for the whole width as Sync's do, weights work backwards.
        a.width = 0;
        a.weight = share;
        b.width = 0;
        b.weight = 1f - share;
        first.setLayoutParams(a);
        second.setLayoutParams(b);
        return true;
    }

    /** Keeps each pane at least as wide as what it holds can be drawn in. */
    private static float clamp(View root, float share) {
        float density = density(root);
        float across = root.getWidth() - root.getPaddingLeft() - root.getPaddingRight();
        if (across <= 0) return Math.max(0.2f, Math.min(0.8f, share));
        // The first pane holds the side bar and the room beside it as well as the feed.
        View first = root instanceof ViewGroup ? ((ViewGroup) root).getChildAt(0) : null;
        ViewGroup rail = railIn(first);
        View feed = rail == null ? null : feedBeside(first, rail);
        int besideRail = feed == null ? 0
                : ((ViewGroup.MarginLayoutParams) feed.getLayoutParams()).leftMargin;
        float least = (besideRail + FEED_AT_LEAST_DP * density) / across;
        float most = 1f - SECOND_AT_LEAST_DP * density / across;
        // Sync's own split is always allowed, however narrow it leaves a pane on a dense screen.
        least = Math.min(least, PANE_SNAP);
        most = Math.max(most, PANE_SNAP);
        if (least >= most) return PANE_SNAP;
        return Math.max(least, Math.min(most, share));
    }

    /** The dots between two panes, and what a drag on them does. */
    private static final class Handle extends View {
        private final LinearLayout root;
        /** Whether this is the side bar's handle rather than the one between the panes. */
        private final boolean forRail;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int slop;
        boolean dragging;
        /** Where a drag has the seam: a share of the width, or the side bar's width in pixels. */
        float dragged = Float.NaN;
        private float downX;
        /** Where in the handle the finger came down, which the lock menu opens beside. */
        private float downY;
        /** How lit the dots are: dim at rest, bright while held, fading back once let go. */
        private float glow;
        @Nullable
        private android.animation.ValueAnimator lighting;
        private boolean moved;
        private long lastTap;
        /** Whether this touch has been held long enough to open the lock menu. */
        private boolean held;
        /** Whether this touch has already said the size is locked. */
        private boolean saidLocked;
        private final Runnable hold = this::openTheLockMenu;

        Handle(Context context, LinearLayout root, boolean forRail) {
            super(context);
            this.root = root;
            this.forRail = forRail;
            density = context.getResources().getDisplayMetrics().density;
            slop = ViewConfiguration.get(context).getScaledTouchSlop();
            setLayoutParams(new FrameLayout.LayoutParams(
                    Math.round(HANDLE_WIDE_DP * density),
                    Math.round(HANDLE_TALL_DP * density), Gravity.TOP | Gravity.START));
            setContentDescription(forRail ? "Resize the side bar" : "Resize the panes");
            if (forRail) setElevation(8 * density);
        }

        private int ink() {
            try {
                return gb.i.E(t7.s.e());
            } catch (Throwable ex) {
                return 0xFF808080;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            // Three dots down the seam, the mark that says a divider can be dragged.
            float radius = (DOT_DP + 0.5f * glow) / 2f * density;
            float apart = DOTS_APART_DP * density;
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            boolean atRest = shown();
            if (!forRail && atRest) {
                // The gap itself, in the app's background, so the panes read as two.
                try {
                    paint.setColor(gutterColor());
                    // Only the gap: the handle is wider than it, to be easy to take hold of.
                    float half = gutterDp() * density / 2f;
                    canvas.drawRect(getWidth() / 2f - half, 0, getWidth() / 2f + half,
                            getHeight(), paint);
                } catch (Throwable ex) {
                    // Left clear.
                }
            }
            if (app.morphe.extension.syncforreddit.ui.expressive.Bars.paneHandle()) {
                // Material's handle: a bar 4 by 48dp in the outline color, growing to 12 by 52dp
                // in the text's color while it is held. Hidden, it is drawn only while held.
                if (!atRest && glow <= 0f) return;
                float wide = (4 + 8 * glow) * density;
                float tall = (48 + 4 * glow) * density;
                paint.setColor(app.morphe.extension.syncforreddit.ui.expressive.Bars
                        .handleColor(glow));
                float round = Math.min(wide / 2f, 12 * density);
                canvas.drawRoundRect(cx - wide / 2f, cy - tall / 2f, cx + wide / 2f,
                        cy + tall / 2f, round, round, paint);
                return;
            }
            int ink = ink();
            // Hidden, the dots are drawn only as the handle is held, and fade out once let go.
            int resting = atRest ? RESTING_ALPHA : 0;
            int alpha = Math.round(resting + (HELD_ALPHA - resting) * glow);
            if (alpha == 0) return;
            paint.setColor((ink & 0x00FFFFFF) | (alpha << 24));
            for (int at = -1; at <= 1; at++) {
                canvas.drawCircle(cx, cy + at * apart, radius, paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    light(1f, LIGHT_MS, 0);
                    moved = false;
                    held = false;
                    saidLocked = false;
                    downX = event.getRawX();
                    removeCallbacks(hold);
                    downY = event.getY();
                    postDelayed(hold, ViewConfiguration.getLongPressTimeout());
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    if (locked()) {
                        invalidate();
                        return true;
                    }
                    dragging = true;
                    if (!springing) {
                        dragged = Float.NaN;
                        pos = Float.NaN;
                        velocity = 0f;
                    }
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (held) return true;
                    if (!moved && Math.abs(event.getRawX() - downX) < slop) return true;
                    moved = true;
                    removeCallbacks(hold);
                    if (locked()) {
                        if (!saidLocked) {
                            saidLocked = true;
                            say("The size is locked. Hold the handle to unlock it");
                        }
                        return true;
                    }
                    drag(event.getRawX());
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    boolean up = event.getActionMasked() == MotionEvent.ACTION_UP;
                    removeCallbacks(hold);
                    if (held || locked()) {
                        // The menu has the touch, or nothing moves while the size is locked.
                        dragging = false;
                        light(0f, FADE_MS, FADE_AFTER_MS);
                        return true;
                    }
                    dragging = false;
                    if (up && !moved) {
                        long now = event.getEventTime();
                        if (now - lastTap < DOUBLE_TAP_MS) {
                            lastTap = 0;
                            springing = false;
                            dragged = Float.NaN;
                            keep(forRail ? RAIL : shareKey(root), Float.NaN);
                            Logger.printDebug(() -> "panes: put back as Sync had them");
                        } else {
                            lastTap = now;
                        }
                    } else if (moved && !Float.isNaN(aim)) {
                        // Let go: the edge springs on to where it lands, and is kept once it is
                        // there.
                        letGo();
                    }
                    snapTo = Float.NaN;
                    showHint();
                    light(0f, FADE_MS, FADE_AFTER_MS);
                    root.requestLayout();
                    return true;
                default:
                    return super.onTouchEvent(event);
            }
        }

        private String lockKey() {
            return forRail ? RAIL_LOCKED : LOCKED;
        }

        private boolean locked() {
            return SyncUpSettings.flag(lockKey(), false);
        }

        /**
         * Held without moving: Sync's own pop-up menu, offering to lock the size where it is, or
         * to unlock it. A drag already under way is let go where it is first.
         */
        private void openTheLockMenu() {
            if (moved || !isAttachedToWindow()) return;
            held = true;
            if (dragging) {
                dragging = false;
                springing = false;
                root.requestLayout();
            }
            if (!(getParent() instanceof FrameLayout)) return;
            // The handle runs the height of the panes and is placed by its translation, so the
            // menu opened from it at the top of the screen. It opens from an empty view laid out
            // around where the finger is holding instead.
            FrameLayout over = (FrameLayout) getParent();
            int around = Math.round(MENU_ANCHOR_DP * density);
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(getWidth(), around,
                    Gravity.TOP | Gravity.START);
            at.leftMargin = Math.round(getX());
            at.topMargin = Math.max(0, Math.round(getY() + downY - around / 2f));
            if (anchor == null || anchor.getParent() != over) {
                if (anchor != null && anchor.getParent() instanceof ViewGroup) {
                    ((ViewGroup) anchor.getParent()).removeView(anchor);
                }
                anchor = new View(getContext());
                anchor.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                over.addView(anchor, at);
            } else {
                anchor.setLayoutParams(at);
            }
            View from = anchor;
            from.requestLayout();
            // Shown once the anchor has been laid out there, or the menu opens from where it was.
            from.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            from.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            showTheLockMenu(from);
                        }
                    });
        }

        /** Where the lock menu opens from, laid out where the handle is drawn. */
        @Nullable
        private View anchor;

        private void showTheLockMenu(View from) {
            if (!from.isAttachedToWindow()) return;
            try {
                boolean was = locked();
                m.e menu = gb.j.c(from, MENU_GRAVITY);
                MenuItem toggle = menu.a().add(was ? "Unlock size" : "Lock size");
                menu.d(chosen -> {
                    if (chosen == toggle) {
                        SharedPreferences store = SyncUpSettings.store();
                        if (store != null) store.edit().putBoolean(lockKey(), !was).apply();
                        say(was ? "Size unlocked" : "Size locked. Hold the handle again to unlock it");
                        Logger.printDebug(() -> "panes: " + (was ? "unlocked " : "locked ")
                                + (forRail ? "the side bar" : "the panes"));
                    }
                    return true;
                });
                menu.e();
            } catch (Throwable ex) {
                Logger.printInfo(() -> "panes: could not offer the lock: " + ex);
            }
        }

        /** Says something in passing, as Sync does. */
        private void say(String words) {
            try {
                gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(words));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "panes: could not say " + words + ": " + ex);
            }
        }

        /**
         * The gap's color: the app's background a step toward its text, so it still reads as a
         * gap where the panes are drawn in that same background, as Stock's are in dark mode.
         */
        private int gutterColor() {
            boolean dark = darkNow();
            int ground = gb.i.Q(dark) | 0xFF000000;
            int toward = dark ? ink() : 0xFF000000;
            float step = dark ? 0.08f : 0.05f;
            return android.graphics.Color.rgb(
                    Math.round(android.graphics.Color.red(ground)
                            + (android.graphics.Color.red(toward) - android.graphics.Color.red(ground)) * step),
                    Math.round(android.graphics.Color.green(ground)
                            + (android.graphics.Color.green(toward) - android.graphics.Color.green(ground)) * step),
                    Math.round(android.graphics.Color.blue(ground)
                            + (android.graphics.Color.blue(toward) - android.graphics.Color.blue(ground)) * step));
        }

        /** Brightens or dims the dots toward {@code to}, after {@code after} milliseconds. */
        private void light(float to, long over, long after) {
            if (lighting != null) lighting.cancel();
            lighting = android.animation.ValueAnimator.ofFloat(glow, to);
            lighting.setDuration(over);
            lighting.setStartDelay(after);
            lighting.addUpdateListener(animation -> {
                glow = (float) animation.getAnimatedValue();
                invalidate();
            });
            lighting.start();
        }

        /** Takes the handle and its ghost off the screen they were laid over, if still there. */
        void takeOff() {
            try {
                for (View view : new View[] {hint, anchor, this}) {
                    if (view != null && view.getParent() instanceof ViewGroup) {
                        ((ViewGroup) view.getParent()).removeView(view);
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "panes: could not take a handle off: " + ex);
            }
        }

        /** Where letting go now would snap to, or nothing. */
        private float snapTo = Float.NaN;
        @Nullable
        private View hint;
        /** Whether the hint has been asked to show, so its fade is started once per change. */
        private boolean hintShown;

        private void drag(float rawX) {
            int[] at = new int[2];
            float pull = SNAP_DP * density;
            float target = Float.NaN;
            if (forRail) {
                ViewGroup rail = railIn(root.getChildAt(0));
                if (rail == null) return;
                rail.getLocationOnScreen(at);
                float width = rawX - at[0];
                // Sync's own width.
                int[] was = railHad.get(root);
                if (was != null) width = railFits(width);
                if (was != null && Math.abs(width - was[2]) < pull) target = was[2];
                if (Float.isNaN(pos)) pos = rail.getWidth();
                aim = width;
            } else {
                root.getLocationOnScreen(at);
                float across = root.getWidth() - root.getPaddingLeft() - root.getPaddingRight();
                if (across > 0) {
                    float share = clamp(root, (rawX - at[0] - root.getPaddingLeft()) / across);
                    // The middle, as Sync has it, where the clamp allows it.
                    if (Math.abs(share - PANE_SNAP) * across < pull
                            && clamp(root, PANE_SNAP) == PANE_SNAP) {
                        target = PANE_SNAP * across;
                    }
                    if (Float.isNaN(pos)) {
                        float kept = kept(shareKey(root));
                        pos = (Float.isNaN(kept) ? PANE_SNAP : kept) * across;
                    }
                    aim = share * across;
                }
            }
            snapTo = target;
            showHint();
            spring();
        }

        /** The side bar's width kept between its own and as wide as leaves the feed room. */
        private float railFits(float width) {
            int[] was = railHad.get(root);
            View first = root.getChildAt(0);
            View second = secondOf(root);
            if (was == null || first == null) return width;
            boolean dual = second != null && second.getVisibility() == View.VISIBLE
                    && SyncUpSettings.flag(RESIZE, true);
            return clampRail(root, first, dual, was[2], was, width, density);
        }

        /** Where the finger, or where it was let go, would have the edge, in pixels. */
        private float aim = Float.NaN;
        /** Where the edge is drawn on its way there, and how fast it is going, in pixels. */
        private float pos = Float.NaN;
        private float velocity;
        boolean springing;
        private boolean landing;
        private long lastFrame;

        /** Whether the layout follows this handle: while it is held, and while it springs home. */
        boolean following() {
            return dragging || springing;
        }

        private float across() {
            return root.getWidth() - root.getPaddingLeft() - root.getPaddingRight();
        }

        /** Where the edge lands once let go: its snap point, or for the side bar its own width. */
        private void letGo() {
            if (!Float.isNaN(snapTo)) aim = snapTo;
            if (forRail) {
                int[] was = railHad.get(root);
                if (was != null && (aim <= was[2] || aim / density < RAIL_NAMED_FROM_DP)) {
                    aim = was[2];
                }
            }
            landing = true;
            spring();
        }

        private final android.view.Choreographer.FrameCallback tick = this::step;

        private void spring() {
            if (springing) return;
            springing = true;
            lastFrame = 0;
            android.view.Choreographer.getInstance().postFrameCallback(tick);
        }

        /**
         * One frame of a tight spring pulling the edge toward the finger: it catches up with a
         * fast move a moment later and overshoots by a little, rather than sitting under the
         * finger like a ruler.
         */
        private void step(long now) {
            if (!springing) return;
            float dt = lastFrame == 0 ? 1f / 60f : Math.min(1f / 30f, (now - lastFrame) / 1e9f);
            lastFrame = now;
            if (Float.isNaN(pos)) pos = aim;
            float pull = SPRING_STIFFNESS * (aim - pos) - SPRING_DAMPING * velocity;
            velocity += pull * dt;
            pos += velocity * dt;
            boolean resting = Math.abs(aim - pos) < 0.5f && Math.abs(velocity) < 8f;
            if (resting) {
                pos = aim;
                velocity = 0f;
            }
            dragged = forRail ? pos : clamp(root, pos / Math.max(1f, across()));
            root.requestLayout();
            if (resting && !dragging) {
                springing = false;
                if (landing) {
                    landing = false;
                    settleDrag();
                }
                return;
            }
            if (resting) {
                springing = false;
                return;
            }
            android.view.Choreographer.getInstance().postFrameCallback(tick);
        }

        /**
         * Shows where the edge would land if let go now: a ghost of the handle at that place, a
         * band the gap's width in the app's highlight with the dots faint inside it. It is the
         * edge being moved, so it is the edge that is shown, rather than either pane.
         */
        private void showHint() {
            if (!(getParent() instanceof ViewGroup)) return;
            ViewGroup over = (ViewGroup) getParent();
            if (Float.isNaN(snapTo)) {
                // Faded only as the drag leaves the snap: a real finger moves far more often
                // than an animation can start, and starting it again on every move meant it
                // never ran until the finger stopped.
                if (hint != null && hintShown) {
                    hintShown = false;
                    hint.animate().cancel();
                    hint.animate().alpha(0f).setDuration(LIGHT_MS).withEndAction(() -> {
                        if (hint != null && !hintShown) hint.setVisibility(View.GONE);
                    }).start();
                }
                return;
            }
            float wide = HINT_WIDE_DP * density;
            if (hint == null) {
                hint = new Ghost(getContext(), density, ink());
                hint.setAlpha(0f);
                hint.setVisibility(View.GONE);
                over.addView(hint, new FrameLayout.LayoutParams(Math.round(wide), 0,
                        Gravity.TOP | Gravity.START));
                // Over the screen and over the handle itself, whose gap it would otherwise sit
                // under while the finger is close enough to snap.
                hint.setOutlineProvider(null);
                hint.setElevation(getElevation() + 4 * density);
            }
            int[] origin = new int[2];
            int[] at = new int[2];
            over.getLocationInWindow(origin);
            float middle;
            float top;
            float tall;
            if (forRail) {
                ViewGroup rail = railIn(root.getChildAt(0));
                if (rail == null) return;
                rail.getLocationInWindow(at);
                middle = at[0] - origin[0] + snapTo + railGutterDp() * density / 2f;
                top = at[1] - origin[1];
                tall = rail.getHeight();
            } else {
                root.getLocationInWindow(at);
                float across = root.getWidth() - root.getPaddingLeft() - root.getPaddingRight();
                float gutter = gutterDp() * density;
                // The snap point is held in pixels along the width, as the spring is.
                middle = at[0] - origin[0] + root.getPaddingLeft()
                        + snapTo / Math.max(1f, across) * (across - gutter) + gutter / 2f;
                top = at[1] - origin[1];
                tall = root.getHeight();
            }
            ViewGroup.LayoutParams size = hint.getLayoutParams();
            if (size.width != Math.round(wide) || size.height != Math.round(tall)) {
                size.width = Math.round(wide);
                size.height = Math.round(tall);
                hint.setLayoutParams(size);
            }
            hint.setTranslationX(middle - wide / 2f);
            hint.setTranslationY(top);
            if (!hintShown) {
                hintShown = true;
                hint.setVisibility(View.VISIBLE);
                hint.animate().cancel();
                hint.animate().alpha(1f).setDuration(LIGHT_MS).withEndAction(null).start();
            }
        }

        /** Keeps where the drag ended: a side bar let go short of naming its buttons goes back. */
        private void settleDrag() {
            if (!forRail) {
                float share = dragged;
                keep(shareKey(root), share);
                Logger.printDebug(() -> "panes: kept a share of " + share);
                return;
            }
            float widthDp = dragged / density;
            int[] was = railHad.get(root);
            boolean narrow = was != null && dragged <= was[2];
            keep(RAIL, narrow || widthDp < RAIL_NAMED_FROM_DP ? Float.NaN : widthDp);
            Logger.printDebug(() -> "panes: the side bar let go at " + widthDp + "dp");
        }
    }

    /** A ghost of a handle where a drag would land: a band in the highlight, with faint dots. */
    private static final class Ghost extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int ink;
        private final android.graphics.RectF band = new android.graphics.RectF();

        Ghost(Context context, float density, int ink) {
            super(context);
            this.density = density;
            this.ink = ink;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int accent;
            try {
                accent = gb.i.q();
            } catch (Throwable ex) {
                accent = 0xFF6750A4;
            }
            band.set(0, 0, getWidth(), getHeight());
            paint.setColor((accent & 0x00FFFFFF) | (HINT_FILL_ALPHA << 24));
            canvas.drawRoundRect(band, getWidth() / 2f, getWidth() / 2f, paint);
            paint.setColor((ink & 0x00FFFFFF) | (HINT_DOTS_ALPHA << 24));
            float radius = DOT_DP / 2f * density;
            float apart = DOTS_APART_DP * density;
            for (int at = -1; at <= 1; at++) {
                canvas.drawCircle(getWidth() / 2f, getHeight() / 2f + at * apart, radius, paint);
            }
        }
    }
}
