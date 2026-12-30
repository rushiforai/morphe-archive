package app.morphe.extension.syncforreddit.ui.expressive;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.syncforreddit.ui.theme.Tones;

/**
 * What the Expressive style dresses on each frame, surface by surface. Each part is gated on the
 * style and on its own switch, and gives back what it changed when either is off.
 */
final class Parts {
    private Parts() {}

    /** Settings: the list of rows, and what tells a row from a heading or the page's title. */
    private static final String SETTINGS = "recycler_view";
    private static final String HEADING = "title_textview";
    private static final String ROW_TITLE = "title";
    private static final String PAGE_TITLE = "title_wrapper";
    /**
     * Rows of Sync's own with layouts of their own and no title view: the two push notification
     * rows on Messaging, which were left bare among grouped rows.
     */
    private static final String[] OWN_ROWS = {"preference_push_check",
            "preference_push_access_upper_wrapper"};

    /** The side margins each settings row had before it was made a segment. */
    private static final Map<View, int[]> margins = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Which corners each segment was given, so a row moved within its group is made again. */
    private static final Map<View, Integer> shapes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** @return Whether nothing of the style's is on any view, so Stock can skip the frame. */
    static boolean nothingWorn() {
        return margins.isEmpty() && callouts.isEmpty() && Press.nothingWorn() && Votes.nothingWorn()
                && Spinners.nothingWorn() && Bars.nothingWorn() && Viewer.nothingWorn()
                && Avatars.nothingWorn() && Type.nothingWorn() && SplitSort.nothingWorn()
                && AppBars.nothingWorn() && Cards.nothingWorn() && Rows.nothingWorn()
                && Threads.nothingWorn() && Composer.nothingWorn();
    }

    static void dress(Activity activity, View root, boolean on, boolean dark, float density,
            boolean fresh) {
        if (fresh) shapes.clear();
        for (View list : ExpressiveLook.all(root, SETTINGS)) {
            if (list instanceof ViewGroup) {
                settings((ViewGroup) list, on && ExpressiveConfig.settings, dark, density);
            }
        }
        Press.dress(root, on && ExpressiveConfig.press, dark, density);
        Votes.dress(root, on && ExpressiveConfig.votes, dark, density);
        Spinners.dress(root, on && ExpressiveConfig.loading, dark, density);
        Bars.dress(activity, root, on, dark, density);
        Viewer.dress(activity, root, on, dark, density);
        Avatars.dress(root, on && ExpressiveConfig.shapes, density);
        Type.dress(root, on && ExpressiveConfig.type);
        SplitSort.dress(root, on && ExpressiveConfig.splitSort, dark, density);
        AppBars.dress(activity, root, on, dark);
        Cards.dress(root, on, dark, density);
        Rows.dress(root, on, dark, density);
        Cards.slides(root, on, dark, density);
        Cards.threadHeader(root, on, dark, density);
        Cards.profileComments(root, on, dark, density);
        Cards.swipeBar(activity, root, on && ExpressiveConfig.viewSlides, dark, density);
        Threads.dress(root, on, dark, density);
        Composer.dress(root, on && ExpressiveConfig.writing, dark, density);
    }

    /**
     * A settings page as Android 16's own: each category a group of segments, 2dp apart, the
     * group's ends rounded large and its inner corners small.
     */
    private static void settings(ViewGroup list, boolean on, boolean dark, float density) {
        group(list, child -> child.findViewById(ExpressiveLook.id(HEADING)) == null
                && child.findViewById(ExpressiveLook.id(PAGE_TITLE)) == null
                && child.getHeight() > 32 * density
                && (child.findViewById(ExpressiveLook.id(ROW_TITLE)) != null
                    || child.findViewById(android.R.id.title) != null
                    || ownRow(child)), on, dark, density, true);
        callouts(list, on);
    }

    private static final String CALLOUT = "tooltip_card";
    /** The width each layer of a callout had before it was made as wide as the groups. */
    private static final Map<View, Integer> callouts = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Sync's callouts at the top of the settings, and ours drawn the same way: each layer from
     * the list's row down to the card is laid out only as wide as the card wants, which left
     * the card ending well short of the groups beneath. Each is made as wide as the list.
     */
    private static void callouts(ViewGroup list, boolean on) {
        for (int at = 0; at < list.getChildCount(); at++) {
            View top = list.getChildAt(at);
            View card = top.findViewById(ExpressiveLook.id(CALLOUT));
            if (card == null) continue;
            for (View layer = card; layer != null; ) {
                ViewGroup.LayoutParams params = layer.getLayoutParams();
                if (params != null) {
                    if (on) {
                        if (!callouts.containsKey(layer)) callouts.put(layer, params.width);
                        if (params.width != ViewGroup.LayoutParams.MATCH_PARENT) {
                            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            layer.setLayoutParams(params);
                        }
                    } else {
                        Integer had = callouts.remove(layer);
                        if (had != null && params.width != had) {
                            params.width = had;
                            layer.setLayoutParams(params);
                        }
                    }
                }
                if (layer == top || !(layer.getParent() instanceof View)) break;
                layer = (View) layer.getParent();
            }
        }
    }

    /** Which of a list's children are rows to be grouped, and which stand between groups. */
    interface IsRow {
        boolean is(View child);
    }

    /**
     * A list's rows as groups of segments, 2dp apart, each run of rows between two things that
     * are not rows one group, its ends rounded large and its inner corners small.
     */
    static void group(ViewGroup list, IsRow isRow, boolean on, boolean dark, float density) {
        group(list, isRow, on, dark, density, false);
    }

    /** As above, with {@code roomy} giving each row room above and below its words. */
    static void group(ViewGroup list, IsRow isRow, boolean on, boolean dark, float density,
                      boolean roomy) {
        int count = list.getChildCount();
        boolean[] row = new boolean[count];
        for (int at = 0; at < count; at++) {
            row[at] = isRow.is(list.getChildAt(at));
        }
        for (int at = 0; at < count; at++) {
            View child = list.getChildAt(at);
            if (!on || !row[at]) {
                unsegment(child);
                continue;
            }
            boolean first = at == 0 || !row[at - 1];
            boolean last = at == count - 1 || !row[at + 1];
            int shape = (first ? 1 : 0) | (last ? 2 : 0);
            Integer had = shapes.get(child);
            if (had == null || had != shape) {
                shapes.put(child, shape);
                ExpressiveLook.giveBack(child);
            }
            ViewGroup.LayoutParams params = child.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
                int side = Math.round(16 * density);
                if (around.leftMargin != side || around.rightMargin != side) {
                    if (!margins.containsKey(child)) {
                        margins.put(child, new int[] {around.leftMargin, around.rightMargin});
                    }
                    around.leftMargin = side;
                    around.rightMargin = side;
                    child.setLayoutParams(around);
                }
            }
            if (roomy) roomAround(child, Math.round(12 * density));
            float outer = 20 * density;
            float inner = 4 * density;
            float top = first ? outer : inner;
            float foot = last ? outer : inner;
            ExpressiveLook.wear(child, () -> segment(Colors.segment(dark), top, foot,
                    Math.round(density), dark));
            // Sync's highlight of a searched row, in the segment's shape rather than square.
            app.morphe.extension.syncforreddit.ui.RoundedHighlight.round("expressive", child, top, foot,
                    Math.round(density));
        }
    }


    /**
     * Room above and below a row's words. Sync's rows rely on a minimum height, so with a large
     * font the title ran against the segment's top and the summary against its foot. Only what
     * is missing is added, measured from where the words actually are: padding every row by a
     * fixed amount stacked on rows that already had room, from their own padding or a minimum
     * height, and made them half as tall again. Asked every frame, so it settles as the words
     * move, and gives back what is no longer needed.
     */
    private static void roomAround(View child, int room) {
        if (child.getHeight() == 0) return;
        int[] words = wordsWithin(child);
        if (words == null) return;
        int[] was = paddings.get(child);
        int baseTop = was == null ? child.getPaddingTop() : was[0];
        int baseFoot = was == null ? child.getPaddingBottom() : was[1];
        int addedTop = child.getPaddingTop() - baseTop;
        int addedFoot = child.getPaddingBottom() - baseFoot;
        int wantTop = Math.max(0, addedTop + room - words[0]);
        int wantFoot = Math.max(0, addedFoot + room - (child.getHeight() - words[1]));
        if (Math.abs(wantTop - addedTop) <= 1 && Math.abs(wantFoot - addedFoot) <= 1) return;
        if (was == null) paddings.put(child, new int[] {baseTop, baseFoot});
        child.setPadding(child.getPaddingLeft(), baseTop + wantTop,
                child.getPaddingRight(), baseFoot + wantFoot);
    }

    /** The top of the highest line of words in a row and the foot of the lowest, in its terms. */
    @androidx.annotation.Nullable
    private static int[] wordsWithin(View row) {
        int[] span = {Integer.MAX_VALUE, Integer.MIN_VALUE};
        collectWords(row, row, span);
        return span[0] == Integer.MAX_VALUE ? null : span;
    }

    private static void collectWords(View view, View row, int[] span) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view instanceof android.widget.TextView
                && !(view instanceof android.widget.CompoundButton)
                && !(view instanceof android.widget.EditText)) {
            android.widget.TextView text = (android.widget.TextView) view;
            if (text.length() == 0 || text.getLayout() == null) return;
            int top = 0;
            for (View at = view; at != row && at != null; ) {
                top += at.getTop();
                if (!(at.getParent() instanceof View)) return;
                at = (View) at.getParent();
            }
            int first = top + text.getTotalPaddingTop();
            int last = first + text.getLayout().getHeight();
            span[0] = Math.min(span[0], first);
            span[1] = Math.max(span[1], last);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                collectWords(group.getChildAt(at), row, span);
            }
        }
    }

    private static boolean ownRow(View child) {
        for (String name : OWN_ROWS) {
            if (child.findViewById(ExpressiveLook.id(name)) != null) return true;
        }
        return false;
    }

    /** Each row's padding above and below before it was given room, given back off the style. */
    private static final java.util.Map<View, int[]> paddings =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void unsegment(View child) {
        ExpressiveLook.giveBack(child);
        app.morphe.extension.syncforreddit.ui.RoundedHighlight.giveBack("expressive", child);
        int[] was = paddings.remove(child);
        if (was != null) {
            child.setPadding(child.getPaddingLeft(), was[0], child.getPaddingRight(), was[1]);
        }
        int[] had = margins.remove(child);
        if (had == null) return;
        ViewGroup.LayoutParams params = child.getLayoutParams();
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
            around.leftMargin = had[0];
            around.rightMargin = had[1];
            child.setLayoutParams(around);
        }
    }

    /**
     * One segment of a group: a fill rounded at its top and foot, inset by half the gap above and
     * below so neighbors stand 2dp apart, and pressed with Material's state layer.
     */
    static Drawable segment(int fill, float top, float foot, int halfGap, boolean dark) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadii(new float[] {top, top, top, top, foot, foot, foot, foot});
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadii(new float[] {top, top, top, top, foot, foot, foot, foot});
        RippleDrawable pressed = new RippleDrawable(
                ColorStateList.valueOf(Colors.stateLayer(dark)), shape, mask);
        return new Gap(pressed, 0, halfGap, 0, halfGap);
    }

    /** @return A color as an opaque one, used where Tones has nothing below Android 12. */
    static int or(int color, int fallback) {
        return color != 0 ? color : fallback;
    }

    static int dp(float dp, float density) {
        return Math.round(dp * density);
    }

    /** @return Whether the palette is light or dark, to choose ink that reads on a fill. */
    static boolean isLight(int color) {
        return Tones.luminance(color) > 0.5;
    }
}
