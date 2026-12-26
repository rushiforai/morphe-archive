package app.morphe.extension.syncforreddit.ui.navigation;

import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.ScreenMap;

/**
 * Sync's comment navigation bar, the row along the foot of a thread (issue #82): which of its
 * buttons show, Top and Refresh beside Sync's own, one pill or Sync's separate pieces,
 * horizontal or vertical, its size, and whose colors it wears.
 *
 * <p>The bar is Sync's {@code CommentsNavigationView}, whose parts keep their ButterKnife ids:
 * {@code nav_collapse}, {@code inner_wrapper} holding {@code nav_previous}, {@code nav_icon} and
 * {@code nav_next}, and {@code nav_reply}. Nothing is moved out of it: Sync's own listeners and
 * animations keep the views they were bound to. Sync colors the bar in its {@code e()}, which
 * calls this at its end, and calls {@code e()} again where its theme changes; a change of a
 * setting here has {@code e()} run again, so Sync's colors come back before ours are laid on.
 */
public final class CommentBar {
    private static final String PREFIX = "sync_up_comment_bar";
    static final String SHAPE = PREFIX + "_shape";
    static final String DIRECTION = PREFIX + "_direction";
    static final String SIZE = PREFIX + "_size";
    static final String COLORS = PREFIX + "_colors";
    static final String SHOW = PREFIX + "_show_";
    static final String SEPARATORS = PREFIX + "_separators";
    static final String ORDER = PREFIX + "_order";
    static final String ENTRANCE = PREFIX + "_entrance";
    static final String HORIZONTAL = "horizontal";
    static final String VERTICAL = "vertical";

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    private CommentBar() {}

    /** Each thread's fragment by the view it was given, for Top and Refresh. */
    private static final Map<View, Object> threads = new ScreenMap<>();

    /** Called as a thread is given its view. */
    public static void commentsShown(Object fragment, View view) {
        if (view != null) threads.put(view, fragment);
    }

    /** What each part had before it was changed, to be given back. */
    private static final Map<View, int[]> sizes = new ScreenMap<>();
    private static final Map<View, int[]> margins = new ScreenMap<>();
    private static final Map<View, int[]> paddings = new ScreenMap<>();
    private static final Map<View, ViewOutlineProvider> outlines = new ScreenMap<>();
    private static final Map<View, Integer> orientations = new ScreenMap<>();
    /** What each bar was last dressed for, so it is only dressed again when that changes. */
    private static final Map<View, String> dressedFor = new ScreenMap<>();
    /** Bars already watched. */
    private static final Map<View, Boolean> watched = new ScreenMap<>();

    private static boolean dressing;

    /** Called at the end of the bar's {@code e()}, where Sync has just colored it. */
    public static void dress(LinearLayout bar) {
        if (!isPatchIncluded() || bar == null || dressing) return;
        dressing = true;
        try {
            dressedFor.put(bar, key());
            apply(bar);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "comment bar: could not dress the bar: " + ex);
        } finally {
            dressing = false;
        }
        watch(bar);
    }

    /** A change of a setting or of light and dark has Sync color the bar again, and this after. */
    private static void watch(LinearLayout bar) {
        if (watched.put(bar, Boolean.TRUE) != null) return;
        bar.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!bar.isAttachedToWindow()) {
                    bar.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                foot(bar);
                String now = key();
                if (!now.equals(dressedFor.get(bar))) {
                    try {
                        ((com.laurencedawson.reddit_sync.ui.views.comments.CommentsNavigationView) bar).e();
                    } catch (Throwable ex) {
                        dress(bar);
                    }
                }
                return true;
            }
        });
    }

    private static String key() {
        StringBuilder key = new StringBuilder();
        for (String name : new String[] {SHAPE, DIRECTION, SIZE, COLORS, ORDER}) {
            key.append(SyncUpSettings.word(name, "")).append('/');
        }
        for (String part : PARTS) key.append(shown(part) ? '1' : '0');
        key.append(SyncUpSettings.flag(SEPARATORS, false) ? 'l' : '-');
        key.append('/').append(fill()).append('/').append(ink());
        try {
            key.append('/').append(com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x()
                    .commentNavigationPosition);
        } catch (Throwable ignored) {
            // Sync's settings are not loaded yet.
        }
        return key.toString();
    }

    /** Sync's parts and ours, in the order they stand unless the reader orders them. */
    private static final String[] PARTS = {"collapse", "top", "previous", "mode", "next",
            "sort", "refresh", "reply"};

    /**
     * The order chosen, every part in it once. A part the saved order does not name, such as
     * one added by a later build, takes its place from the default order: after the last of
     * the parts that come before it there.
     */
    static java.util.List<String> order() {
        java.util.List<String> order = new java.util.ArrayList<>();
        for (String word : SyncUpSettings.word(ORDER, "").split(",")) {
            String part = word.trim();
            if (java.util.Arrays.asList(PARTS).contains(part) && !order.contains(part)) {
                order.add(part);
            }
        }
        for (int at = 0; at < PARTS.length; at++) {
            if (order.contains(PARTS[at])) continue;
            int place = 0;
            for (int before = 0; before < at; before++) {
                int found = order.indexOf(PARTS[before]);
                if (found >= 0) place = found + 1;
            }
            order.add(place, PARTS[at]);
        }
        return order;
    }

    /**
     * Puts the parts in the order chosen. In one pill every part stands in the middle, in that
     * order. As Sync's separate pieces, Collapse and Reply keep their own round pieces at the two
     * ends, whichever of them comes first in the order on the left, and the rest stand in the
     * middle piece in order. Views are only moved where they are not already in place, and they
     * stay inside the bar, so Sync's listeners and fields keep them.
     */
    private static void arrange(LinearLayout row, LinearLayout middle, boolean pill,
            View[] byPart) {
        java.util.List<String> order = order();
        java.util.List<View> inMiddle = new java.util.ArrayList<>();
        java.util.List<View> ends = new java.util.ArrayList<>();
        for (String part : order) {
            View view = byPart[java.util.Arrays.asList(PARTS).indexOf(part)];
            if (view == null) continue;
            boolean end = "collapse".equals(part) || "reply".equals(part);
            if (end && !pill) ends.add(view);
            else inMiddle.add(view);
        }
        java.util.List<View> outer = new java.util.ArrayList<>();
        if (!ends.isEmpty()) outer.add(ends.get(0));
        outer.add(middle);
        if (ends.size() > 1) outer.add(ends.get(1));
        place(row, outer);
        place(middle, inMiddle);
    }

    /** Puts views at the start of a layout in this order, moving only what is out of place. */
    private static void place(LinearLayout parent, java.util.List<View> wanted) {
        for (int at = 0; at < wanted.size(); at++) {
            View view = wanted.get(at);
            if (view.getParent() == parent && parent.indexOfChild(view) == at) continue;
            if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            parent.addView(view, Math.min(at, parent.getChildCount()));
        }
    }

    /**
     * Wires the buttons' row as a settings screen loads, where the screen holds it, and says
     * which buttons are shown under its title.
     */
    public static void settle(pa.d screen) {
        try {
            androidx.preference.Preference row = screen.y(ORDER);
            if (row == null) return;
            row.D0(summary());
            row.A0(tapped -> {
                android.app.Activity activity = activityOf(tapped.k());
                if (activity != null) editButtons(activity, tapped);
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "comment bar: could not settle the buttons' row: " + ex);
        }
    }

    /** The buttons shown, in order, as the row's summary says them. */
    private static String summary() {
        StringBuilder said = new StringBuilder();
        for (String part : order()) {
            if (!shown(part)) continue;
            if (said.length() > 0) said.append(", ");
            said.append(nameOf(part));
        }
        return said.length() == 0 ? "None, so the bar is not shown" : said.toString();
    }

    @Nullable
    private static android.app.Activity activityOf(android.content.Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof android.app.Activity) return (android.app.Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static void editButtons(android.app.Activity activity,
            androidx.preference.Preference row) {
        float density = activity.getResources().getDisplayMetrics().density;
        java.util.List<app.morphe.extension.syncforreddit.settings.ButtonsEditor.Choice> all =
                new java.util.ArrayList<>();
        java.util.List<String> shown = new java.util.ArrayList<>();
        for (String part : order()) {
            all.add(new app.morphe.extension.syncforreddit.settings.ButtonsEditor.Choice(
                    part, nameOf(part), iconOf(activity, part, density)));
            if (shown(part)) shown.add(part);
        }
        // The list always runs down the screen, and the bar may run across it, so it says which
        // way it reads for the bar as it is set now.
        boolean vertical = VERTICAL.equals(SyncUpSettings.word(DIRECTION, HORIZONTAL));
        java.util.List<String> defaults = new java.util.ArrayList<>();
        for (String part : PARTS) {
            if (!"top".equals(part) && !"refresh".equals(part) && !"sort".equals(part)) {
                defaults.add(part);
            }
        }
        app.morphe.extension.syncforreddit.settings.ButtonsEditor.show(activity,
                new app.morphe.extension.syncforreddit.settings.ButtonsEditor.Spec()
                        .title("Comment navigation bar buttons")
                        .note("Drag a button by its handle, and turn one on or off with its "
                                + "switch. As separate pieces, Collapse and Reply keep the two "
                                + "ends.")
                        .ends(vertical ? "Top" : "Left", vertical ? "Bottom" : "Right"),
                all, shown, defaults, chosen -> {
                    android.content.SharedPreferences.Editor edit =
                            SyncUpSettings.store().edit();
                    // Every part keeps a place in the order, the ones turned off after the rest,
                    // so a part turned on again later comes back at the end rather than nowhere.
                    java.util.List<String> order = new java.util.ArrayList<>(chosen);
                    for (String part : order()) if (!order.contains(part)) order.add(part);
                    edit.putString(ORDER, android.text.TextUtils.join(",", order));
                    for (String part : PARTS) edit.putBoolean(SHOW + part, chosen.contains(part));
                    edit.apply();
                    row.D0(summary());
                });
    }

    private static String nameOf(String part) {
        switch (part) {
            case "collapse": return "Collapse";
            case "top": return "Top";
            case "previous": return "Previous";
            case "mode": return "Navigation mode";
            case "next": return "Next";
            case "sort": return "Sort";
            case "refresh": return "Refresh";
            default: return "Reply";
        }
    }

    /** The icon each part wears on the bar, for the order's list. */
    @Nullable
    private static Drawable iconOf(android.content.Context context, String part, float density) {
        float stroke = Math.max(2f, 2 * density);
        int ink = 0xFF000000;
        try {
            switch (part) {
                case "top": return new PillIcon(PillIcon.Shape.TOP, ink, stroke);
                case "previous": return new PillIcon(PillIcon.Shape.UP, ink, stroke);
                case "next": return new PillIcon(PillIcon.Shape.DOWN, ink, stroke);
                case "sort":
                case "refresh": {
                    int icon = iconFor("sort".equals(part) ? PillIcon.Shape.SORT
                            : PillIcon.Shape.REFRESH);
                    return icon == 0 ? null : context.getDrawable(icon).mutate();
                }
                default: {
                    String name = "collapse".equals(part) ? "arrow_collapse"
                            : "mode".equals(part) ? "outline_explore_24" : "outline_reply";
                    int id = context.getResources().getIdentifier(name, "drawable",
                            context.getPackageName());
                    return id == 0 ? null : context.getDrawable(id).mutate();
                }
            }
        } catch (Throwable ex) {
            return null;
        }
    }

    private static boolean shown(String part) {
        boolean fallback = !"top".equals(part) && !"refresh".equals(part)
                && !"sort".equals(part);
        return SyncUpSettings.flag(SHOW + part, fallback);
    }

    private static final String TOP_TAG = "sync-up-comment-bar-top";
    private static final String REFRESH_TAG = "sync-up-comment-bar-refresh";
    private static final String SORT_TAG = "sync-up-comment-bar-sort";

    private static void apply(LinearLayout bar) {
        float density = bar.getResources().getDisplayMetrics().density;
        View collapse = part(bar, "nav_collapse");
        View inner = part(bar, "inner_wrapper");
        View previous = part(bar, "nav_previous");
        View mode = part(bar, "nav_icon");
        View next = part(bar, "nav_next");
        View reply = part(bar, "nav_reply");
        if (!(inner instanceof LinearLayout) || !(inner.getParent() instanceof LinearLayout)) {
            return;
        }
        LinearLayout middle = (LinearLayout) inner;
        // The row Sync's layout holds the pieces in. The bar around it is fitted to the system
        // bars, so it carries their heights as padding: anything drawn on the bar runs from
        // under the status bar's height above the buttons to the bottom of the screen.
        LinearLayout row = (LinearLayout) middle.getParent();

        int fill = fill();
        int ink = ink();
        boolean pill = "pill".equals(SyncUpSettings.word(SHAPE, "pieces"));
        boolean vertical = VERTICAL.equals(SyncUpSettings.word(DIRECTION, HORIZONTAL));
        float scale = scale();

        // Ours, made once, in the middle beside Sync's arrows: Top first, then Sort and Refresh
        // last.
        View top = ours(middle, TOP_TAG, PillIcon.Shape.TOP, 0, ink, density,
                () -> toTheTop(bar));
        View sort = ours(middle, SORT_TAG, PillIcon.Shape.SORT, -1, ink, density,
                () -> app.morphe.extension.syncforreddit.ui.sort.Sorts.comments(bar));
        View refresh = ours(middle, REFRESH_TAG, PillIcon.Shape.REFRESH, -1, ink, density,
                () -> refresh(bar));
        arrange(row, middle, pill, new View[] {collapse, top, previous, mode, next, sort,
                refresh, reply});
        // Every button felt alike as it is tapped, Sync's and ours (issue #87).
        for (View button : new View[] {collapse, top, previous, mode, next, sort, refresh,
                reply}) {
            app.morphe.extension.syncforreddit.ui.haptics.Haptics.feltAsAButton(button);
        }

        show(collapse, shown("collapse"));
        show(top, shown("top"));
        show(previous, shown("previous"));
        show(mode, shown("mode"));
        show(next, shown("next"));
        show(sort, shown("sort"));
        show(refresh, shown("refresh"));
        show(reply, shown("reply"));
        // The middle goes where everything in it has.
        // In one pill Collapse and Reply stand inside the middle as well.
        boolean any = shown("top") || shown("previous") || shown("mode") || shown("next")
                || shown("sort") || shown("refresh")
                || (pill && (shown("collapse") || shown("reply")));
        show(middle, any);
        if (vertical) scale = Math.min(scale, roomFor(bar, pill));

        int orientation = vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL;
        orient(row, orientation);
        orient(middle, orientation);
        int centered = vertical ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL;
        // Lays out again only where it changes (getGravity is API 24).
        row.setGravity(centered);
        middle.setGravity(centered);

        for (View button : new View[] {collapse, top, previous, mode, next, sort, refresh, reply}) {
            size(button, scale, vertical, pill);
        }

        // Colors: Sync has just painted its own, so only ours are laid on.
        if (fill != 0 && !pill) {
            for (View piece : new View[] {middle, collapse, reply}) {
                if (piece != null) piece.setBackgroundColor(fill);
            }
        }
        // One pill in Sync's colors is all the middle's color, so every icon takes its ink.
        if (ink == 0 && pill) ink = sOwnInk(middle);
        if (ink != 0) {
            for (View button : new View[] {collapse, previous, mode, next, reply}) {
                if (button instanceof ImageView) {
                    ((ImageView) button).setImageTintList(ColorStateList.valueOf(ink));
                }
            }
        }

        // One pill: the pieces lose their own grounds, corners, and gaps, and the row wears one.
        int barFill = fill != 0 ? fill : sOwnFill(middle);
        for (View piece : new View[] {middle, collapse, reply}) {
            if (piece == null) continue;
            if (!outlines.containsKey(piece)) outlines.put(piece, piece.getOutlineProvider());
            if (pill) {
                piece.setBackground(null);
                piece.setOutlineProvider(null);
                piece.setClipToOutline(false);
                margin(piece, NONE);
            } else {
                piece.setOutlineProvider(outlines.get(piece));
                piece.setClipToOutline(true);
                // Sync's layout gives Collapse its gap on its right and Reply its gap on its
                // left, so an order that swaps the ends would leave each gap facing the edge and
                // the pieces touching. The gap goes by place instead: after the first piece and
                // before the last, as wide as Sync's own, and down rather than across vertically.
                gapByPlace(row, piece, middle, collapse, reply, vertical);
            }
        }
        place(row, pill, vertical, scale, density);
        if (pill) {
            Drawable now = row.getBackground();
            GradientDrawable ground = now instanceof PillGround ? (GradientDrawable) now
                    : new PillGround();
            ground.setColor(barFill);
            if (now != ground) row.setBackground(ground);
            row.setOutlineProvider(ROUND_ENDS);
            row.setClipToOutline(true);
            // Lifted as the floating button is, so a pill the color of the page still has an
            // edge; a see-through one would show its shadow through itself.
            float lift = (barFill >>> 24) == 0xFF ? 3 * density : 0;
            if (row.getElevation() != lift) row.setElevation(lift);
        } else if (row.getBackground() instanceof PillGround) {
            row.setBackground(null);
            row.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            row.setClipToOutline(false);
            row.setElevation(0);
        }
        // Lines between the buttons, as the floating button's extra actions can have: drawn by
        // the layouts themselves, so a button that is hidden leaves no line behind it.
        boolean lines = pill && SyncUpSettings.flag(SEPARATORS, false);
        int lineInk = ink != 0 ? ink : sOwnInk(middle);
        divide(row, lines, lineInk, vertical, scale, density);
        divide(middle, lines, lineInk, vertical, scale, density);

        // An earlier build put the pill on the bar itself.
        if (bar.getBackground() instanceof GradientDrawable) {
            bar.setBackground(null);
            bar.setClipToOutline(false);
        }
    }

    /**
     * The largest scale a column of the buttons shown fits at, below the toolbar and clear of
     * the foot, so a larger column with every button in landscape does not run up over the
     * toolbar.
     */
    private static float roomFor(View bar, boolean pill) {
        int shown = 0;
        for (String part : PARTS) if (shown(part)) shown++;
        if (shown == 0) return 1f;
        // Each button is 56dp long; in pieces the mode button is 40 and the three pieces have
        // two 16dp gaps between them.
        float length = shown * 56f;
        if (!pill) length += 32 - (shown("mode") ? 16 : 0);
        float edge = BUTTON_MARGIN_DP + (BUTTON_DP - PILL_DP) / 2f;
        float room = bar.getResources().getConfiguration().screenHeightDp - 24 - 64 - 2 * edge;
        return room <= 0 ? 1f : Math.max(0.6f, room / length);
    }

    /** How thick the pill is at the regular size: a button's 40dp and 8dp either side. */
    private static final int PILL_DP = 56;
    /** Sync's floating button in a thread: 64dp across, 24dp in from the side and the foot. */
    private static final int BUTTON_DP = 64;
    private static final int BUTTON_MARGIN_DP = 24;

    /**
     * Where the row sits and what room it leaves round its buttons. A pill, and the pieces
     * standing in a column, are lined up on the middle of where Sync's floating button sits, at
     * the side Sync's position puts the bar and as far above the foot; the pieces in a row are
     * Sync's own.
     */
    private static void place(LinearLayout row, boolean pill, boolean vertical, float scale,
            float density) {
        if (!(row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
        if (!margins.containsKey(row)) {
            margins.put(row, new int[] {params.leftMargin, params.topMargin,
                    params.rightMargin, params.bottomMargin});
            paddings.put(row, new int[] {row.getPaddingLeft(), row.getPaddingTop(),
                    row.getPaddingRight(), row.getPaddingBottom()});
        }
        int[] margin;
        int[] padding;
        if (!pill && !vertical) {
            feet.remove(row);
            margin = margins.get(row);
            padding = paddings.get(row);
        } else {
            float thickness = pill ? PILL_DP * scale : 40 * scale;
            int edge = Math.round((BUTTON_MARGIN_DP + (BUTTON_DP - thickness) / 2) * density);
            int position = 2;
            try {
                position = com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x()
                        .commentNavigationPosition;
            } catch (Throwable ex) {
                // Sync's default is the middle, and the right is where the button is.
            }
            margin = new int[] {position == 0 ? edge : 0, 0, position == 2 ? edge : 0, edge};
            feet.put(row, edge);
            // The pill's ends are the buttons' own room; only its sides need any.
            int across = pill ? Math.round((PILL_DP - 40) / 2f * scale * density) : 0;
            padding = vertical ? new int[] {across, 0, across, 0}
                    : new int[] {0, across, 0, across};
        }
        if (params.leftMargin != margin[0] || params.topMargin != margin[1]
                || params.rightMargin != margin[2] || params.bottomMargin != margin[3]) {
            params.setMargins(margin[0], margin[1], margin[2], margin[3]);
            row.setLayoutParams(params);
        }
        if (row.getPaddingLeft() != padding[0] || row.getPaddingTop() != padding[1]
                || row.getPaddingRight() != padding[2] || row.getPaddingBottom() != padding[3]) {
            row.setPadding(padding[0], padding[1], padding[2], padding[3]);
        }
    }

    /** Each row standing on its own, and how far it stands from the screen's sides. */
    private static final Map<View, Integer> feet = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * As far from the foot of the screen as from its side. The bar Sync draws it in fits the
     * system's windows, so it holds the navigation bar's height as bottom padding, and a page
     * that stops above the navigation bar leaves a band under the bar as well: measured from
     * either, the gap under the pill was the side gap and the navigation bar's height more.
     * The margin is what is left once whatever lies below is counted, never less than 4dp, so
     * it clears the gesture handle and three-button navigation alike. Asked each frame, since
     * where the bar sits is only known once it is laid out.
     */
    private static void foot(LinearLayout bar) {
        for (int at = 0; at < bar.getChildCount(); at++) {
            View row = bar.getChildAt(at);
            Integer edge = feet.get(row);
            if (edge == null || !(row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                    || bar.getHeight() == 0) {
                continue;
            }
            int[] on = new int[2];
            bar.getLocationOnScreen(on);
            View root = bar.getRootView();
            int[] rootOn = new int[2];
            root.getLocationOnScreen(rootOn);
            int below = Math.max(0, rootOn[1] + root.getHeight() - (on[1] + bar.getHeight()))
                    + bar.getPaddingBottom();
            float density = bar.getResources().getDisplayMetrics().density;
            int wanted = Math.max(Math.round(4 * density), edge - below);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
            if (params.bottomMargin != wanted) {
                params.bottomMargin = wanted;
                row.setLayoutParams(params);
            }
        }
    }

    /** The pill's ground, told from anything else on the row. */
    private static final class PillGround extends GradientDrawable {
        @Override
        protected void onBoundsChange(android.graphics.Rect bounds) {
            super.onBoundsChange(bounds);
            setCornerRadius(Math.min(bounds.width(), bounds.height()) / 2f);
        }
    }

    /** Round at both ends, along whichever side is the longer. */
    private static final ViewOutlineProvider ROUND_ENDS = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                    Math.min(view.getWidth(), view.getHeight()) / 2f);
        }
    };

    /** The middle piece's own color as Sync painted it, for a pill in Sync's colors. */
    private static int sOwnFill(View middle) {
        Drawable drawn = middle.getBackground();
        if (drawn instanceof android.graphics.drawable.ColorDrawable) {
            return ((android.graphics.drawable.ColorDrawable) drawn).getColor();
        }
        try {
            return gb.i.b();
        } catch (Throwable ex) {
            return 0xFF2B2B2B;
        }
    }

    /** Each button of ours by the drawable it was last given, so it is set only on a change. */
    private static final Map<View, Integer> icons = new ScreenMap<>();

    /**
     * The icon the floating button draws the same action with, so the two match and both follow
     * the icon set: Sync's own for Refresh (15), and the toolbar's sort for Sort. Nought where it
     * cannot be had, and the button is drawn by hand instead. Top keeps its own, a chevron under
     * a line: Sync's Scroll to top is a bare up chevron in most sets, the same as Previous beside
     * it.
     */
    private static int iconFor(PillIcon.Shape shape) {
        try {
            if (shape == PillIcon.Shape.REFRESH) return t7.b.d(15);
            if (shape == PillIcon.Shape.SORT) {
                return app.morphe.extension.syncforreddit.ui.actions.SyncUpActions.iconOf(
                        app.morphe.extension.syncforreddit.ui.actions.SyncUpActions.SORT_POSTS);
            }
        } catch (Throwable ex) {
            // Drawn by hand.
        }
        return 0;
    }

    /** Gives one of ours its icon and ink, setting only what has changed. */
    private static void dressOurs(ImageView image, PillIcon.Shape shape, int color, float density) {
        int icon = iconFor(shape);
        if (icon != 0) {
            Integer had = icons.get(image);
            if (had == null || had != icon) {
                image.setImageResource(icon);
                icons.put(image, icon);
            }
            ColorStateList tint = image.getImageTintList();
            if (tint == null || tint.getDefaultColor() != color) {
                image.setImageTintList(ColorStateList.valueOf(color));
            }
            return;
        }
        Drawable now = image.getDrawable();
        if (!(now instanceof PillIcon) || ((PillIcon) now).color() != color) {
            image.setImageTintList(null);
            image.setImageDrawable(new PillIcon(shape, color, Math.max(2f, 2 * density)));
            icons.remove(image);
        }
    }

    /** One of ours, made where it is not there yet, or given its ink again where it is. */
    private static View ours(LinearLayout middle, String tag, PillIcon.Shape shape, int at,
            int ink, float density, Runnable tap) {
        View found = middle.findViewWithTag(tag);
        int color = ink != 0 ? ink : sOwnInk(middle);
        if (found instanceof ImageView) {
            dressOurs((ImageView) found, shape, color, density);
            return found;
        }
        ImageView made = new ImageView(middle.getContext());
        made.setTag(tag);
        made.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dressOurs(made, shape, color, density);
        made.setContentDescription(shape == PillIcon.Shape.TOP ? "Top"
                : shape == PillIcon.Shape.SORT ? "Sort" : "Refresh");
        android.util.TypedValue ripple = new android.util.TypedValue();
        if (middle.getContext().getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            made.setBackgroundResource(ripple.resourceId);
        }
        made.setOnClickListener(view -> tap.run());
        // Sync's arrows: 56 by 40dp, the icon 24dp in the middle.
        made.setPadding(Math.round(16 * density), Math.round(8 * density),
                Math.round(16 * density), Math.round(8 * density));
        int width = Math.round(56 * density);
        int height = Math.round(40 * density);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        if (at < 0) middle.addView(made, params);
        else middle.addView(made, at, params);
        return made;
    }

    /** The icons' color as Sync painted the arrows, for ours where nothing else is chosen. */
    private static int sOwnInk(View middle) {
        try {
            return gb.i.v();
        } catch (Throwable ex) {
            return 0xFFFFFFFF;
        }
    }

    /** What each layout's dividers were last set to, so they are set again only on a change. */
    private static final Map<View, String> dividers = new ScreenMap<>();

    /**
     * Turns a layout's dividers on or off: a line of 1dp at half a button's length, in the icons'
     * ink at the floating button's separators' weight.
     */
    private static void divide(LinearLayout layout, boolean on, int ink, boolean vertical,
            float scale, float density) {
        String key = on ? ink + "/" + vertical + "/" + scale : "off";
        if (key.equals(dividers.get(layout))) return;
        dividers.put(layout, key);
        if (!on) {
            if (layout.getShowDividers() != LinearLayout.SHOW_DIVIDER_NONE) {
                layout.setShowDividers(LinearLayout.SHOW_DIVIDER_NONE);
            }
            return;
        }
        int thickness = Math.max(1, Math.round(density));
        GradientDrawable line = new GradientDrawable();
        line.setColor(android.graphics.Color.argb(60, android.graphics.Color.red(ink),
                android.graphics.Color.green(ink), android.graphics.Color.blue(ink)));
        // The layout draws a divider across its whole depth, less this padding at each end, so
        // a quarter of a button's depth off each end leaves the line half the button.
        line.setSize(thickness, thickness);
        int across = Math.round((vertical ? 56 : 40) * scale * density);
        layout.setDividerDrawable(line);
        layout.setDividerPadding(across / 4);
        layout.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
    }

    /**
     * Sync's entrance for the bar as a thread opens, stood in for: Sync grows each piece from
     * nothing and slides the arrows in from above and below, so in one pill only Reply could be
     * seen popping on its own. The bar comes in whole instead, rising and growing as it fades in,
     * on Material's emphasized curve.
     *
     * @return Whether it was answered here, so Sync's own is not run.
     */
    public static boolean animateIn(LinearLayout bar) {
        try {
            if (!isPatchIncluded()) return false;
            // Sync's does nothing unless the bar is away and meant to be shown at all.
            if (bar.getVisibility() != View.GONE) return true;
            com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                    com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
            if (settings == null || !settings.commentNavBar) return true;
            bar.setVisibility(View.VISIBLE);
            // Every piece where it rests: what Sync's entrance would have left them at.
            for (String name : new String[] {"nav_collapse", "inner_wrapper", "nav_previous",
                    "nav_next", "nav_reply"}) {
                View piece = part(bar, name);
                if (piece == null) continue;
                piece.animate().cancel();
                piece.setScaleX(1f);
                piece.setScaleY(1f);
                piece.setTranslationY(0f);
            }
            if (!bar.isAttachedToWindow()) return true;
            float density = bar.getResources().getDisplayMetrics().density;
            if ("button".equals(SyncUpSettings.word(ENTRANCE, "rise"))) {
                fromTheButton(bar);
                return true;
            }
            bar.animate().cancel();
            bar.setAlpha(0f);
            bar.post(() -> {
                // Grown from the foot of the buttons, the middle across, once laid out.
                bar.setPivotX(bar.getWidth() / 2f);
                bar.setPivotY(bar.getHeight() - bar.getPaddingBottom());
                bar.setScaleX(0.85f);
                bar.setScaleY(0.85f);
                bar.setTranslationY(16 * density);
                bar.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                        .setDuration(350)
                        .setInterpolator(new android.view.animation.PathInterpolator(
                                0.05f, 0.7f, 0.1f, 1f))
                        .start();
            });
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "comment bar: could not bring the bar in: " + ex);
            return false;
        }
    }

    /**
     * The bar opening out of where the floating button stands: revealed as a circle the size of
     * the bar's own thickness, at the end of it the button sits at, widening into the whole bar.
     * The button stands at the side Sync's Navigation bar position names, or in the middle for
     * the center; a column opens upwards from its foot, where the button is.
     */
    private static void fromTheButton(LinearLayout bar) {
        View inner = part(bar, "inner_wrapper");
        View row = inner == null || !(inner.getParent() instanceof View) ? bar
                : (View) inner.getParent();
        row.setAlpha(0f);
        row.post(() -> {
            try {
                int wide = row.getWidth();
                int tall = row.getHeight();
                if (wide <= 0 || tall <= 0 || !row.isAttachedToWindow()) {
                    row.setAlpha(1f);
                    return;
                }
                boolean column = VERTICAL.equals(SyncUpSettings.word(DIRECTION, HORIZONTAL));
                int side = 2;
                try {
                    side = com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x()
                            .commentNavigationPosition;
                } catch (Throwable ignored) {
                    // On the right, as Sync puts it unless told otherwise.
                }
                float thick = column ? wide : tall;
                float cx;
                float cy;
                if (column) {
                    cx = wide / 2f;
                    cy = tall - thick / 2f;
                } else {
                    cy = tall / 2f;
                    cx = side == 0 ? thick / 2f : side == 1 ? wide / 2f : wide - thick / 2f;
                }
                float reach = (float) Math.hypot(Math.max(cx, wide - cx), Math.max(cy, tall - cy));
                android.animation.Animator reveal = android.view.ViewAnimationUtils
                        .createCircularReveal(row, Math.round(cx), Math.round(cy), thick / 2f, reach);
                reveal.setDuration(420);
                reveal.setInterpolator(new android.view.animation.PathInterpolator(
                        0.05f, 0.7f, 0.1f, 1f));
                row.setAlpha(1f);
                reveal.start();
            } catch (Throwable ex) {
                row.setAlpha(1f);
                Logger.printInfo(() -> "comment bar: could not grow the bar from the button: " + ex);
            }
        });
    }

    private static void show(@Nullable View view, boolean shown) {
        if (view == null) return;
        int wanted = shown ? View.VISIBLE : View.GONE;
        if (view.getVisibility() != wanted) view.setVisibility(wanted);
    }

    private static void orient(LinearLayout layout, int orientation) {
        if (!orientations.containsKey(layout)) orientations.put(layout, layout.getOrientation());
        if (layout.getOrientation() != orientation) layout.setOrientation(orientation);
    }

    /**
     * A button at the chosen size, with the room round its icon scaled alike. Vertical, each is
     * turned on end, Sync's 56 by 40dp becoming 40 by 56, so the column is as thick as the row.
     * In a pill every button takes the same length, Sync's narrower mode button among them, so
     * the icons stand evenly along it.
     */
    private static void size(@Nullable View button, float scale, boolean vertical, boolean even) {
        if (button == null || button.getLayoutParams() == null) return;
        ViewGroup.LayoutParams params = button.getLayoutParams();
        if (!sizes.containsKey(button)) {
            sizes.put(button, new int[] {params.width, params.height, button.getPaddingLeft(),
                    button.getPaddingTop(), button.getPaddingRight(), button.getPaddingBottom()});
        }
        int[] was = sizes.get(button);
        int length = was[0];
        if (even && was[1] > 0) length = Math.max(length, Math.round(was[1] * 1.4f));
        int across = Math.round((vertical ? was[1] : length) * scale);
        int down = Math.round((vertical ? length : was[1]) * scale);
        int[] room = vertical ? new int[] {was[3], was[2], was[5], was[4]}
                : new int[] {was[2], was[3], was[4], was[5]};
        for (int at = 0; at < 4; at++) room[at] = Math.round(room[at] * scale);
        if (params.width != across || params.height != down) {
            params.width = across;
            params.height = down;
            button.setLayoutParams(params);
        }
        if (button.getPaddingLeft() != room[0] || button.getPaddingTop() != room[1]
                || button.getPaddingRight() != room[2] || button.getPaddingBottom() != room[3]) {
            button.setPadding(room[0], room[1], room[2], room[3]);
        }
    }

    private static final int NONE = 0;
    private static final int SYNCS = 1;
    private static final int TURNED = 2;

    /** A piece's margins: none, Sync's, or Sync's turned to run down rather than across. */
    /**
     * Gives an end piece Sync's gap on the side that faces the middle, and the middle none of
     * its own on either side, keeping each piece's margins across the bar as Sync set them.
     */
    private static void gapByPlace(LinearLayout row, View piece, View middle,
            @Nullable View collapse, @Nullable View reply, boolean vertical) {
        if (!(piece.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) piece.getLayoutParams();
        if (!margins.containsKey(piece)) {
            margins.put(piece, new int[] {params.leftMargin, params.topMargin,
                    params.rightMargin, params.bottomMargin});
        }
        int[] was = margins.get(piece);
        int gap = Math.max(syncsGap(collapse), syncsGap(reply));
        int at = row.indexOfChild(piece);
        int middleAt = row.indexOfChild(middle);
        int before = piece != middle && at > middleAt ? gap : 0;
        int after = piece != middle && at < middleAt ? gap : 0;
        // Across the bar, what Sync set: top and bottom in a row, turned to the sides in a column.
        int[] want = vertical
                ? new int[] {was[1], before, was[3], after}
                : new int[] {before, was[1], after, was[3]};
        if (params.leftMargin != want[0] || params.topMargin != want[1]
                || params.rightMargin != want[2] || params.bottomMargin != want[3]) {
            params.setMargins(want[0], want[1], want[2], want[3]);
            piece.setLayoutParams(params);
        }
    }

    /** The gap Sync's layout puts beside an end piece, from the margins it first had. */
    private static int syncsGap(@Nullable View piece) {
        if (piece == null) return 0;
        int[] was = margins.get(piece);
        if (was == null && piece.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) piece.getLayoutParams();
            was = new int[] {params.leftMargin, params.topMargin, params.rightMargin,
                    params.bottomMargin};
            margins.put(piece, was);
        }
        return was == null ? 0 : Math.max(was[0], was[2]);
    }

    private static void margin(View piece, int which) {
        if (!(piece.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) piece.getLayoutParams();
        if (!margins.containsKey(piece)) {
            margins.put(piece, new int[] {params.leftMargin, params.topMargin,
                    params.rightMargin, params.bottomMargin});
        }
        int[] was = margins.get(piece);
        int[] want;
        if (which == NONE) want = new int[] {0, 0, 0, 0};
        else if (which == SYNCS) want = was;
        else want = new int[] {was[1], was[0], was[3], was[2]};
        if (params.leftMargin != want[0] || params.topMargin != want[1]
                || params.rightMargin != want[2] || params.bottomMargin != want[3]) {
            params.setMargins(want[0], want[1], want[2], want[3]);
            piece.setLayoutParams(params);
        }
    }

    private static float scale() {
        switch (SyncUpSettings.word(SIZE, "regular")) {
            case "smaller": return 0.85f;
            // A pill as thick as Sync's floating button is across.
            case "larger": return (float) BUTTON_DP / PILL_DP;
            default: return 1f;
        }
    }

    /** The fill this bar wears, or 0 for Sync's own. */
    private static int fill() {
        return color(true);
    }

    private static int ink() {
        return color(false);
    }

    private static int color(boolean background) {
        String whose = SyncUpSettings.word(COLORS, "auto");
        if ("button".equals(whose)) {
            int button = NavigationPill.buttonColor(background);
            if (!background || button == 0) return button;
            // As see-through as the button is drawn, where the floating bar's glass clears it.
            int kept = 0xFF;
            try {
                kept = app.morphe.extension.syncforreddit.ui.nav.FloatingBar.buttonAlpha();
            } catch (Throwable ignored) {
                // The floating bar is not in the build.
            }
            return ((button >>> 24) * kept / 0xFF) << 24 | (button & 0x00FFFFFF);
        }
        if ("auto".equals(whose)) {
            // Expressive draws it as its floating button, and Glass as a pane of its glass with
            // its icons in the text color, as each draws the navigation pill.
            int expressive = background
                    ? app.morphe.extension.syncforreddit.ui.expressive.Bars.fabFill()
                    : app.morphe.extension.syncforreddit.ui.expressive.Bars.fabInk();
            if (expressive != 0) return expressive;
            try {
                if (app.morphe.extension.syncforreddit.ui.glass.GlassConfig.styled()) {
                    boolean dark = t7.s.e();
                    if (!background) return gb.i.E(dark);
                    // Solid, as the pane reads laid over the page's background: a bar of
                    // buttons over the comments' words cannot be read through a pane as clear as
                    // the panes behind it, and the pane's own color made nearly opaque is far
                    // lighter than it ever looks.
                    int pane = app.morphe.extension.syncforreddit.ui.glass.GlassLook.paneFill(dark);
                    return over(pane, gb.i.Q(dark));
                }
            } catch (Throwable ignored) {
                // Sync's own.
            }
        }
        return 0;
    }

    /** One color laid over another, as it is seen. */
    private static int over(int top, int under) {
        int a = top >>> 24;
        int r = (((top >> 16) & 0xFF) * a + ((under >> 16) & 0xFF) * (0xFF - a)) / 0xFF;
        int g = (((top >> 8) & 0xFF) * a + ((under >> 8) & 0xFF) * (0xFF - a)) / 0xFF;
        int b = ((top & 0xFF) * a + (under & 0xFF) * (0xFF - a)) / 0xFF;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    @Nullable
    private static View part(View bar, String name) {
        int id = bar.getResources().getIdentifier(name, "id", bar.getContext().getPackageName());
        return id == 0 ? null : bar.findViewById(id);
    }

    /** The thread the bar belongs to, found among the threads by the view it sits in. */
    @Nullable
    private static Object threadOf(View bar) {
        for (ViewParent up = bar.getParent(); up instanceof View; up = up.getParent()) {
            Object fragment = threads.get((View) up);
            if (fragment != null) return fragment;
        }
        return null;
    }

    private static void toTheTop(View bar) {
        Object fragment = threadOf(bar);
        if (fragment instanceof com.laurencedawson.reddit_sync.ui.fragments.CommentsFragment) {
            ((com.laurencedawson.reddit_sync.ui.fragments.CommentsFragment) fragment)
                    .previousLongPressed();
        }
    }

    private static void refresh(View bar) {
        for (ViewParent up = bar.getParent(); up instanceof View; up = up.getParent()) {
            if (!threads.containsKey((View) up)) continue;
            View list = PillTarget.firstOfClass((View) up, "CommentsRecyclerView");
            SwipeRefreshLayout.j listener = list == null ? null : PillTarget.refreshListener(list);
            if (listener != null) listener.i0();
            return;
        }
    }
}
