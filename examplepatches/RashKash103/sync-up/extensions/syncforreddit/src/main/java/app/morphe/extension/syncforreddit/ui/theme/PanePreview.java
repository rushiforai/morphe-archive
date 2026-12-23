package app.morphe.extension.syncforreddit.ui.theme;

import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Lets Theme management's preview show the theme as a tablet in two panes draws it, as well as
 * as a phone does.
 *
 * <p>The preview is two of Sync's mock screens side by side, one light and one dark, each a
 * toolbar, three cards and a bottom bar coloured from the theme. Below it are Sync's own
 * *Automatic* and *Manual selection* buttons, and the patch puts a *One pane* and *Two panes*
 * pair beneath them, copied from those. With *Two panes* chosen, each mock screen trades its
 * bottom bar for a navigation rail down its left side, keeps the feed in the middle, and gains a
 * thread on the right behind the line between the panes, so the rail and divider colours can be
 * seen as they are set.
 *
 * <p>Everything added is drawn from what the mock screen has already been coloured with, after
 * Sync has coloured it, so it follows every colour Sync's and this bundle's alike. What is
 * changed is undone before it is done again, and undone entirely for one pane, so Sync's own
 * mock screen is what one pane shows, with only the navigation pill put on it.
 *
 * <p>Where the pill is in the build, each mock screen in either layout carries it upright
 * against its right-hand edge, in that mode's pill colors, so a color set for it can be seen.
 *
 * @noinspection unused
 */
public final class PanePreview {
    private PanePreview() {}

    private static final String ONE_PANE = "sync_up_preview_one_pane";

    private static final String TWO_PANES = "sync_up_preview_two_panes";

    /** Null until asked, then what was last chosen. Starts as the app's own tablet mode. */
    @Nullable
    private static Boolean twoPanes;

    /** Each mock screen that has been dressed, and whether it is the dark one. */
    private static final Map<View, Boolean> screens = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** What was added to or changed on each mock screen, so it can be undone. */
    private static final Map<View, Undo> done = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static final class Undo {
        final List<View> added = new ArrayList<>();
        final List<View> hidden = new ArrayList<>();
        final List<Object[]> margins = new ArrayList<>();
        /** Views whose whole layout was changed, with a copy of what it was. */
        final List<Object[]> layouts = new ArrayList<>();
    }

    private static boolean twoPanes(View any) {
        Boolean chosen = twoPanes;
        if (chosen == null) {
            boolean wide = any.getResources().getConfiguration().smallestScreenWidthDp >= 600;
            try {
                chosen = t7.z.g("PanePreview").getBoolean("tablet_mode", wide);
            } catch (Throwable ex) {
                chosen = wide;
            }
            twoPanes = chosen;
        }
        return chosen;
    }

    /**
     * Called as Sync finishes colouring a mock screen, with whether it is the dark one.
     */
    public static void dress(View screen, boolean dark) {
        // A Glass preview is arranged as Theme management's is, in Glass's colors, and glazed
        // once it is: as one pane straight away, and as two once it has been split.
        boolean glass = glassScreens.containsKey(screen);
        ThemeColours.previewing = glass ? ThemeColours.GLASS_PREVIEW : 0;
        try {
            screens.put(screen, dark);
            undo(screen);
            boolean two = twoPanes(screen);
            boolean moved = arrange(screen, two);
            if (glass && (!two || !(screen instanceof RelativeLayout))) {
                glaze(screen, dark);
                return;
            }
            if (!(screen instanceof RelativeLayout)) {
                return;
            }
            if (!two) {
                // Sync's own mock screen, with only the pill put on it.
                Undo undo = new Undo();
                done.put(screen, undo);
                pill((RelativeLayout) screen, undo, dark);
                return;
            }
            // Whichever of the two is dressed second finds the row already stacked and itself
            // not yet laid out at its new width, so it waits just as the first does.
            if (moved || !spansRow(screen)) {
                // The screen is being given a new size, so how wide each pane is can only be
                // worked out once it has been laid out at that size.
                screen.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View view, int left, int top, int right,
                                               int bottom, int oldLeft, int oldTop,
                                               int oldRight, int oldBottom) {
                        // Laid out at its new size only once it spans its row: a pass at
                        // the old, half width can come first, and splitting on that drew one
                        // of the two with a thread pane far narrower than the other's.
                        if (!spansRow(view)) {
                            return;
                        }
                        view.removeOnLayoutChangeListener(this);
                        view.post(() -> {
                            if (twoPanes(view) && !done.containsKey(view)) {
                                split((RelativeLayout) view, dark);
                            }
                        });
                    }
                });
                screen.requestLayout();
                return;
            }
            split((RelativeLayout) screen, dark);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not draw the two-pane preview: " + ex);
        } finally {
            ThemeColours.previewing = 0;
        }
    }

    /**
     * Called as the preview's row is bound, with the row's view, to ready the two buttons.
     */
    public static void bind(Object preference, View row) {
        if (preference != null && glassRows.containsKey(preference)) {
            showGlass(row);
        }
        try {
            View one = byName(row, ONE_PANE);
            View two = byName(row, TWO_PANES);
            if (one == null || two == null) {
                return;
            }
            boolean chosen = twoPanes(row);
            one.setSelected(!chosen);
            two.setSelected(chosen);
            one.setOnClickListener(tapped -> choose(row, one, two, false));
            two.setOnClickListener(tapped -> choose(row, one, two, true));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not ready the pane buttons: " + ex);
        }
    }

    /** Draws a preview's mock screen as glass, once Sync has colored it. */
    public interface Glazer {
        void glaze(View screen, boolean dark);
    }

    /** Set by the glass look, where it is in the build. */
    @Nullable
    public static volatile Glazer glazer;

    /** Draws the rail, the post, and the comment a two-pane preview adds, as glass. */
    public interface ThreadGlazer {
        void glaze(View rail, View post, View comment, boolean dark);
    }

    /** Set by the glass look, where it is in the build. */
    @Nullable
    public static volatile ThreadGlazer threadGlazer;

    /** The preview rows that show Glass rather than Stock, and the mock screens in them. */
    private static final Map<Object, Boolean> glassRows = new WeakHashMap<>();
    private static final Map<View, Boolean> glassScreens = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Makes a preview row show the Glass style's colors, whichever style is chosen. */
    public static void forGlass(@Nullable Object preference) {
        if (preference != null) glassRows.put(preference, true);
    }

    /**
     * Asked as a mock screen begins to color itself: Glass's colors for one in a Glass preview,
     * and Stock's for Theme management's own, so neither shows the other's while either style is
     * chosen.
     */
    public static void begin(View screen) {
        ThemeColours.previewing = glassScreens.containsKey(screen)
                ? ThemeColours.GLASS_PREVIEW : ThemeColours.STOCK_PREVIEW;
    }

    /**
     * Readies a Glass preview row: the mock screens and the *One pane* and *Two panes* pair are
     * kept, and Sync's own *Automatic* and *Manual selection* buttons are hidden, since those
     * choose Sync's own theme. Each screen is drawn again in Glass.
     */
    private static void showGlass(View row) {
        try {
            if (!(row instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup) row;
            // Sync's pair is what holds the gap under the preview, and ours sits after it, so
            // with Sync's hidden ours takes its gap, or it was drawn against the preview's foot.
            int gap = 0;
            View panesRow = null;
            for (int at = 1; at < group.getChildCount(); at++) {
                View child = group.getChildAt(at);
                boolean panes = byName(child, ONE_PANE) != null;
                if (panes) {
                    panesRow = child;
                } else if (child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    gap = Math.max(gap,
                            ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).topMargin);
                }
                child.setVisibility(panes ? View.VISIBLE : View.GONE);
            }
            if (panesRow != null
                    && panesRow.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams around =
                        (ViewGroup.MarginLayoutParams) panesRow.getLayoutParams();
                int wanted = Math.max(gap, dp(panesRow, 12));
                if (around.topMargin < wanted) {
                    around.topMargin = wanted;
                    panesRow.setLayoutParams(around);
                }
            }
            List<View> found = new ArrayList<>();
            mockScreens(group, found);
            for (View screen : found) {
                glassScreens.put(screen, true);
                screen.getClass().getMethod("b").invoke(screen);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not ready the Glass preview: " + ex);
        }
    }

    /** Draws every Glass preview again, after something they show has changed. */
    public static void redrawGlass() {
        for (View screen : new ArrayList<>(glassScreens.keySet())) {
            try {
                if (screen != null) screen.getClass().getMethod("b").invoke(screen);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "theme: could not redraw the Glass preview: " + ex);
            }
        }
    }

    private static void mockScreens(ViewGroup group, List<View> found) {
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child.getClass().getName().endsWith("SingleThemePreferencePreview")) {
                found.add(child);
            } else if (child instanceof ViewGroup) {
                mockScreens((ViewGroup) child, found);
            }
        }
    }

    private static void choose(View row, View one, View two, boolean chosen) {
        twoPanes = chosen;
        one.setSelected(!chosen);
        two.setSelected(chosen);
        for (Map.Entry<View, Boolean> each : new ArrayList<>(screens.entrySet())) {
            View screen = each.getKey();
            if (screen != null && screen.getRootView() == row.getRootView()) {
                dress(screen, each.getValue());
            }
        }
    }

    /** How tall each mock screen is when the two are stacked, which is less than Sync's 350dp. */
    private static final int STACKED_HEIGHT = 210;

    /** What the preview's own row of two looked like before it was stacked. */
    private static final Map<View, int[]> rows = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** And each view in it: its width, height, and weight. */
    private static final Map<View, float[]> sizes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Stacks the light and dark mock screens one above the other for two panes, each as wide as
     * the preview and shorter, since side by side each is half as wide again and the panes are
     * crowded. For one pane, puts back Sync's own row of two.
     *
     * @return Whether anything was moved.
     */
    private static boolean arrange(View screen, boolean two) {
        if (!(screen.getParent() instanceof LinearLayout)) {
            return false;
        }
        LinearLayout row = (LinearLayout) screen.getParent();
        boolean stacked = row.getOrientation() == LinearLayout.VERTICAL;
        if (stacked == two) {
            return false;
        }
        ViewGroup.LayoutParams rowSize = row.getLayoutParams();
        if (two) {
            // Each view's own size, kept so that one pane puts back exactly what Sync laid out.
            if (!rows.containsKey(row)) {
                rows.put(row, new int[]{rowSize.height});
                for (int at = 0; at < row.getChildCount(); at++) {
                    View child = row.getChildAt(at);
                    LinearLayout.LayoutParams size =
                            (LinearLayout.LayoutParams) child.getLayoutParams();
                    sizes.put(child, new float[]{size.width, size.height, size.weight});
                }
            }
            int each = dp(screen, STACKED_HEIGHT);
            int gap = 0;
            row.setOrientation(LinearLayout.VERTICAL);
            for (int at = 0; at < row.getChildCount(); at++) {
                View child = row.getChildAt(at);
                LinearLayout.LayoutParams size = (LinearLayout.LayoutParams) child.getLayoutParams();
                if (child instanceof RelativeLayout) {
                    size.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    size.height = each;
                } else {
                    // Sync's gap between the two, stood on its side.
                    float[] was = sizes.get(child);
                    gap = was == null ? dp(screen, 16) : (int) was[0];
                    size.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    size.height = gap;
                }
                size.weight = 0;
                child.setLayoutParams(size);
            }
            rowSize.height = each * 2 + gap;
        } else {
            int[] was = rows.get(row);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int at = 0; at < row.getChildCount(); at++) {
                View child = row.getChildAt(at);
                float[] kept = sizes.get(child);
                if (kept == null) {
                    continue;
                }
                LinearLayout.LayoutParams size = (LinearLayout.LayoutParams) child.getLayoutParams();
                size.width = (int) kept[0];
                size.height = (int) kept[1];
                size.weight = kept[2];
                child.setLayoutParams(size);
            }
            if (was != null) {
                rowSize.height = was[0];
            }
        }
        row.setLayoutParams(rowSize);
        return true;
    }

    /**
     * @return Whether the mock screen has been laid out across its row, as it is once stacked.
     *         A pass at the old, half width can come first, and splitting on that drew one of
     *         the two with a thread pane far narrower than the other's.
     */
    private static boolean spansRow(View screen) {
        if (!(screen.getParent() instanceof View)) {
            return screen.getWidth() > 0;
        }
        View row = (View) screen.getParent();
        return screen.getWidth() > 0 && screen.getWidth() >= row.getWidth() * 9 / 10;
    }

    private static void split(RelativeLayout screen, boolean dark) {
        boolean glass = glassScreens.containsKey(screen);
        // Split later, once laid out, as well as straight away, so the style is asked again.
        ThemeColours.previewing = glass ? ThemeColours.GLASS_PREVIEW : 0;
        try {
            split(screen, dark, glass);
        } finally {
            ThemeColours.previewing = 0;
        }
    }

    private static void split(RelativeLayout screen, boolean dark, boolean glass) {
        Undo undo = new Undo();
        done.put(screen, undo);

        TextView toolbar = field(screen, "toolbar", TextView.class);
        View bottomNav = field(screen, "bottomNav", View.class);
        View fab = field(screen, "fab", View.class);
        View card = field(screen, "contentOne", View.class);
        TextView title = field(screen, "contentOneTitle", TextView.class);
        TextView link = field(screen, "contentOneLink", TextView.class);
        TextView words = field(screen, "contentOneSelftext", TextView.class);
        if (toolbar == null || card == null || !(card.getParent() instanceof View)) {
            return;
        }
        View cards = (View) card.getParent();

        int width = screen.getWidth();
        int railWidth = dp(screen, 28);
        int paneWidth = (width - railWidth) * 48 / 100;

        int background = colourOf(screen.getBackground(), dark ? 0xFF111318 : 0xFFF5F5F5);
        if (glass) {
            // Glazed already, so the screen's background is the wash rather than a color.
            try {
                background = gb.i.Q(dark);
            } catch (Throwable ignored) {
                // Keep the fallback.
            }
        }
        int cardColour = colourOf(card.getBackground(), background);
        int primary = toolbar.getCurrentTextColor();

        if (bottomNav != null && bottomNav.getVisibility() == View.VISIBLE) {
            bottomNav.setVisibility(View.GONE);
            undo.hidden.add(bottomNav);
        }
        // The floating button stays, in the bottom right corner of the feed as a tablet draws
        // it: Sync puts it above the bottom bar, which two panes do not have.
        if (fab != null && fab.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams was = (RelativeLayout.LayoutParams) fab.getLayoutParams();
            undo.layouts.add(new Object[]{fab, new RelativeLayout.LayoutParams(was)});
            RelativeLayout.LayoutParams spot = new RelativeLayout.LayoutParams(was);
            spot.removeRule(RelativeLayout.ABOVE);
            spot.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            spot.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            spot.rightMargin = was.rightMargin + paneWidth;
            fab.setLayoutParams(spot);
        }
        for (View feed : new View[]{toolbar, cards}) {
            if (feed.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params =
                        (ViewGroup.MarginLayoutParams) feed.getLayoutParams();
                undo.margins.add(new Object[]{feed, params.leftMargin, params.rightMargin});
                params.leftMargin += railWidth;
                params.rightMargin += paneWidth;
                feed.setLayoutParams(params);
            }
        }

        // The rail, with the bottom bar's own icons stood on end.
        LinearLayout rail = new LinearLayout(screen.getContext());
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        rail.setPadding(0, dp(screen, 16), 0, 0);
        rail.setBackgroundColor(ThemeColours.railFor(dark));
        for (String name : new String[]{"bottomNavItemOne", "bottomNavItemTwo", "bottomNavItemThree"}) {
            ImageView item = field(screen, name, ImageView.class);
            Drawable drawn = item == null ? null : item.getDrawable();
            if (drawn == null || drawn.getConstantState() == null) {
                continue;
            }
            ImageView icon = new ImageView(screen.getContext());
            icon.setImageDrawable(drawn.getConstantState().newDrawable().mutate());
            icon.setImageTintList(ColorStateList.valueOf(primary));
            LinearLayout.LayoutParams spot =
                    new LinearLayout.LayoutParams(dp(screen, 15), dp(screen, 15));
            spot.bottomMargin = dp(screen, 18);
            rail.addView(icon, spot);
        }
        RelativeLayout.LayoutParams railSpot =
                new RelativeLayout.LayoutParams(railWidth, ViewGroup.LayoutParams.MATCH_PARENT);
        railSpot.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        add(screen, undo, rail, railSpot);

        // The thread: the post in a card reaching up behind the toolbar, as a thread's own pane
        // draws it, and a comment beneath on the background.
        LinearLayout pane = new LinearLayout(screen.getContext());
        pane.setOrientation(LinearLayout.VERTICAL);
        pane.setBackgroundColor(background);
        LinearLayout post = new LinearLayout(screen.getContext());
        post.setOrientation(LinearLayout.VERTICAL);
        post.setBackgroundColor(cardColour);
        int edge = dp(screen, 8);
        post.setPadding(edge, toolbar.getHeight() > 0 ? toolbar.getHeight() / 2 : edge, edge, edge);
        copy(post, title, 2);
        copy(post, link, 1);
        copy(post, words, 4);
        pane.addView(post, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout comment = new LinearLayout(screen.getContext());
        comment.setOrientation(LinearLayout.VERTICAL);
        comment.setBackgroundColor(cardColour);
        comment.setPadding(edge, edge, edge, edge);
        copy(comment, words, 3);
        LinearLayout.LayoutParams commentSpot = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        commentSpot.topMargin = dp(screen, 6);
        pane.addView(comment, commentSpot);
        RelativeLayout.LayoutParams paneSpot =
                new RelativeLayout.LayoutParams(paneWidth, ViewGroup.LayoutParams.MATCH_PARENT);
        paneSpot.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        add(screen, undo, pane, paneSpot);

        // The line between the panes: the colour chosen, or Sync's own shadow.
        View line = new View(screen.getContext());
        int chosen = ThemeColours.dividerFor(dark);
        if (chosen != 0) {
            line.setBackgroundColor(chosen);
        } else {
            line.setBackground(new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT,
                    new int[]{0x22212121, 0x00000000}));
        }
        RelativeLayout.LayoutParams lineSpot =
                new RelativeLayout.LayoutParams(dp(screen, 2), ViewGroup.LayoutParams.MATCH_PARENT);
        lineSpot.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        lineSpot.rightMargin = paneWidth;
        add(screen, undo, line, lineSpot);

        if (glass) {
            // No pill, as the one-pane Glass preview has none, and the thread's own panes are
            // glass over the wash.
            pane.setBackground(null);
            glaze(screen, dark);
            ThreadGlazer thread = threadGlazer;
            if (thread != null) {
                try {
                    thread.glaze(rail, post, comment, dark);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "theme: could not glaze the preview's thread: " + ex);
                }
            }
            return;
        }
        pill(screen, undo, dark);
    }

    private static void glaze(View screen, boolean dark) {
        try {
            Glazer glazing = glazer;
            if (glazing != null) glazing.glaze(screen, dark);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not glaze the preview: " + ex);
        }
    }

    /**
     * The navigation pill, upright against the right-hand edge halfway down, in the colors the
     * pill is drawn in for this mode: those chosen in Theme management, or Sync's callout's.
     */
    private static void pill(RelativeLayout screen, Undo undo, boolean dark) {
        View pill = app.morphe.extension.syncforreddit.ui.navigation.PillPreview.mock(
                screen.getContext(), ThemeColours.pillFor(true, dark),
                ThemeColours.pillFor(false, dark), dp(screen, 13));
        if (pill == null) {
            return;
        }
        RelativeLayout.LayoutParams spot = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spot.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        spot.addRule(RelativeLayout.CENTER_VERTICAL);
        spot.rightMargin = dp(screen, 6);
        add(screen, undo, pill, spot);
    }

    private static void add(RelativeLayout screen, Undo undo, View view,
                            RelativeLayout.LayoutParams spot) {
        screen.addView(view, spot);
        undo.added.add(view);
    }

    private static void undo(View screen) {
        Undo undo = done.remove(screen);
        if (undo == null) {
            return;
        }
        for (View view : undo.added) {
            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }
        }
        for (View view : undo.hidden) {
            view.setVisibility(View.VISIBLE);
        }
        for (Object[] each : undo.layouts) {
            ((View) each[0]).setLayoutParams((ViewGroup.LayoutParams) each[1]);
        }
        for (Object[] each : undo.margins) {
            View view = (View) each[0];
            if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params =
                        (ViewGroup.MarginLayoutParams) view.getLayoutParams();
                params.leftMargin = (Integer) each[1];
                params.rightMargin = (Integer) each[2];
                view.setLayoutParams(params);
            }
        }
    }

    /** A copy of one of the mock card's lines, a little smaller, for the thread pane. */
    private static void copy(LinearLayout into, @Nullable TextView like, int lines) {
        if (like == null) {
            return;
        }
        TextView copy = new TextView(into.getContext());
        copy.setText(like.getText());
        copy.setTextColor(like.getCurrentTextColor());
        copy.setTypeface(like.getTypeface());
        copy.setTextSize(TypedValue.COMPLEX_UNIT_PX, like.getTextSize() * 0.9f);
        copy.setMaxLines(lines);
        copy.setEllipsize(android.text.TextUtils.TruncateAt.END);
        into.addView(copy, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static int colourOf(@Nullable Drawable drawn, int otherwise) {
        return drawn instanceof ColorDrawable ? ((ColorDrawable) drawn).getColor() : otherwise;
    }

    private static int dp(View view, int dp) {
        return Math.round(dp * view.getResources().getDisplayMetrics().density);
    }

    @Nullable
    private static View byName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** One of the mock screen's views, which ButterKnife binds by name and so keep their names. */
    @Nullable
    private static <T> T field(Object owner, String name, Class<T> type) {
        try {
            Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(owner);
            return type.isInstance(value) ? type.cast(value) : null;
        } catch (Throwable ex) {
            return null;
        }
    }
}
