package app.morphe.extension.syncforreddit.ui.glass;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.ui.navigation.Frost;

/**
 * The glass look: the feed and its header laid over a soft wash of the accent, with every post a
 * rounded pane of glass floating over it, the header's buttons in round glass bubbles, and its
 * chips as glass pills.
 *
 * <p>Nothing of Sync's is replaced. The two screens that show a feed — the main one and a
 * subreddit's own window — are watched, and on every frame the views that make up the look are
 * found by their ids and given what they should be wearing where they are not wearing it yet. A
 * row is recycled with whatever it was given, so in practice each row is dressed once, and Sync
 * putting a color back is answered on the next frame. Everything taken away is remembered and
 * given back when the look is turned off.
 */
public final class GlassLook {
    static final String ON = "sync_up_look_glass";
    static final String FROSTED = "sync_up_look_frosted";
    static final String MOTION = "sync_up_look_motion";

    /** The screens that carry a feed or a post, by the names their classes keep. */
    private static final Set<String> FEEDS = new HashSet<>(
            Arrays.asList("MainActivity", "CasualActivity", "CommentsActivity",
                    "SingleImageActivity", "MultiImageActivity", "PreferencesActivity"));

    /** The picture and video viewers, and the album, which are dressed in dark glass. */
    private static final Set<String> MEDIA = new HashSet<>(
            Arrays.asList("SingleImageActivity", "MultiImageActivity"));

    /**
     * Ids of Sync's own views, looked up by name, since they have no constant to compile
     * against. A screen holds those of a feed, of a post, or in tablet mode both at once.
     */
    private static final String[] BACKDROPS = {"coordinator", "fragment_comments_coordinator"};
    private static final String[] CLEAR = {
            "appbar", "toolbar", "collapsing_toolbar", "toolbar_large_header_view",
            "content_wrapper", "swipeRefresh", "recyclerView",
            "fragment_comments_app_bar", "fragment_comments_swipe_refresh_layout",
            "fragment_comments_recycler_view", "fragment_messages_str",
            "fragment_messages_recycler",
    };
    private static final String FEED = "recyclerView";

    /** The inbox's list of messages, whose rows are cards as a feed's are. */
    private static final String INBOX = "fragment_messages_recycler";
    /** Settings: the list of rows, and what tells a row from a category's heading. */
    private static final String SETTINGS = "recycler_view";
    private static final String[] SETTINGS_CLEAR = {"content", "list_container", "recycler_view"};
    private static final String HEADING = "title_textview";
    private static final String ROW_TITLE = "title";
    private static final String PAGE_TITLE = "title_wrapper";
    /** The bottom bar's and the rail's buttons, which sink as they are pressed. */
    private static final String[] BAR_BUTTONS = {
            "menu_posts", "menu_explore", "menu_messages", "menu_actions", "menu_settings",
    };
    private static final String THREAD = "fragment_comments_recycler_view";

    /** The pull-to-refresh layouts, whose spinner circle is drawn as glass. */
    private static final String[] REFRESHING = {
            "swipeRefresh", "fragment_comments_swipe_refresh_layout", "fragment_messages_str"};

    /** The shadow each spinner circle had, given back where the look is off. */
    private static final Map<View, Float> lifted = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final String[] BUBBLES = {
            "menu_search", "menu_sort", "menu_more", "menu_comments_more",
    };

    /**
     * What Sync rounds inside a post by painting its corners over in the card's color, which on
     * glass shows as white corners. Cut to their shape instead, which cuts the painted corners
     * away with the rest.
     */
    private static final String[] ROUNDED = {"image", "thumbnail"};
    private static final String[] ROUND = {"subview"};

    /** The vote and comment chips under a post, given glass of their own. */
    private static final String[] SMALL_PANES = {"voting", "comments"};


    /**
     * The corners of a picture, rounded where the picture is drawn rather than at the edges of
     * its view. Sync fits a picture inside a view a little taller than it, so rounding the view
     * rounded the band above and below the picture and left the picture's own corners square.
     */
    /** What each rounded picture's outline was last worked out from. */
    private static final Map<View, Integer> outlined =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Everything a rounded picture's outline is worked out from, as one number. */
    private static int outlineFrom(View view) {
        int hash = 31 * view.getWidth() + view.getHeight();
        hash = 31 * hash + view.getPaddingLeft();
        hash = 31 * hash + view.getPaddingTop();
        if (view instanceof android.widget.ImageView) {
            android.widget.ImageView image = (android.widget.ImageView) view;
            Drawable picture = image.getDrawable();
            hash = 31 * hash + System.identityHashCode(picture);
            if (picture != null) {
                hash = 31 * hash + picture.getIntrinsicWidth();
                hash = 31 * hash + picture.getIntrinsicHeight();
            }
            float[] values = new float[9];
            image.getImageMatrix().getValues(values);
            hash = 31 * hash + java.util.Arrays.hashCode(values);
        }
        return hash;
    }

    private static final ViewOutlineProvider ROUNDED_OUTLINE = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            android.graphics.RectF drawn =
                    new android.graphics.RectF(0, 0, view.getWidth(), view.getHeight());
            if (view instanceof android.widget.ImageView) {
                android.widget.ImageView image = (android.widget.ImageView) view;
                Drawable picture = image.getDrawable();
                if (picture != null && picture.getIntrinsicWidth() > 0
                        && picture.getIntrinsicHeight() > 0) {
                    android.graphics.RectF where = new android.graphics.RectF(0, 0,
                            picture.getIntrinsicWidth(), picture.getIntrinsicHeight());
                    image.getImageMatrix().mapRect(where);
                    where.offset(image.getPaddingLeft(), image.getPaddingTop());
                    if (!drawn.intersect(where)) {
                        drawn.set(0, 0, view.getWidth(), view.getHeight());
                    }
                }
            }
            outline.setRoundRect(Math.round(drawn.left), Math.round(drawn.top),
                    Math.round(drawn.right), Math.round(drawn.bottom),
                    GlassConfig.innerDp() * view.getResources().getDisplayMetrics().density);
        }
    };

    /**
     * A thumbnail's box, rounded at its own bounds rather than where a picture is drawn in it:
     * a link's thumbnail is a small icon on a dark box, and rounding the icon left the box square.
     */
    private static final String[] ROUNDED_BOXES = {
            "holder_card_link_thumbnail_wrapper", "holder_card_link_thumbnail",
            // What a gif plays in over the picture in Cards, and the thumbnails of List,
            // Compact, and Smaller cards.
            "holder_card_image_preview_wrapper", "holder_list_preview_wrapper",
            "holder_list_preview",
    };

    private static final ViewOutlineProvider ROUNDED_BOX = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                    GlassConfig.innerDp() * view.getResources().getDisplayMetrics().density);
        }
    };

    /** What Sync puts behind a picture, a band above and below it that is cleared. */
    private static final String[] BEHIND_PICTURES = {"image_wrapper"};

    private static final ViewOutlineProvider ROUND_OUTLINE = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setOval(0, 0, view.getWidth(), view.getHeight());
        }
    };

    static final float EDGE_DP = 1;

    /** Every screen being watched, so none is watched twice. */
    private static final Set<Activity> watched = Collections.newSetFromMap(new WeakHashMap<>());

    /** What each view had behind it before the look, to be given back. */
    private static final Map<View, Drawable> backgrounds = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** What each row's layout asked for around it before the look. */
    private static final Map<View, int[]> margins = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Which drawing each view was given, so a view that has been given another can be told. */
    private static final Map<View, Drawable> given = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Drawings given before a setting changed, to be drawn again in what it says now. */
    private static final Map<View, Drawable> stale = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static boolean watching;

    /** @return Whether the glass look is in this build and watching the screens. */
    static boolean isWatching() {
        return watching;
    }

    /** Whether a failure to dress a screen has been said already. */
    private static boolean said;

    private GlassLook() {}

    /** Called as the app starts, before any screen exists. */
    public static synchronized void watch(@Nullable Application app) {
        if (app == null || watching) {
            return;
        }
        watching = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                follow(activity);
                inFront = new java.lang.ref.WeakReference<>(activity);
                GlassTilt.resumed(activity);
            }

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {}

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
                GlassTilt.paused(activity);
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity,
                    @NonNull Bundle state) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }

    private static void follow(Activity activity) {
        // Every screen's touches are noted, so a sheet opened from any of them opens from the
        // touch.
        if (GlassConfig.on) {
            GlassTouch.follow(activity);
        }
        if (!FEEDS.contains(Ids.className(activity)) || watched.contains(activity)) {
            return;
        }
        watched.add(activity);
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (activity.isDestroyed()) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                // A failure is said once and the next frame tries again: taking the listener off
                // took every part of the look off that screen for good, buttons, panes and all.
                try {
                    dress(activity);
                } catch (Throwable ex) {
                    if (!said) {
                        said = true;
                        Logger.printInfo(() -> "glass: could not dress " + activity + ": " + ex);
                    }
                }
                return true;
            }
        });
    }

    static boolean motion() {
        return GlassConfig.motion;
    }

    static boolean on() {
        return GlassConfig.on;
    }

    /** The generation of the settings everything on the screen was last dressed for. */
    private static int dressedFor = -1;

    /** The palette everything on the screen was last dressed in. */
    @Nullable
    private static Palette dressedIn;

    /** The glass's hue in a mode, opaque. */
    static int tintColor(boolean dark) {
        return Palette.tint(dark);
    }

    /** The glass's fill in a mode. */
    static int fillColor(boolean dark) {
        return Palette.fill(dark);
    }

    /** The screen in front, for anything that starts or stops with a setting. */
    @Nullable
    static java.lang.ref.WeakReference<Activity> inFront;

    /** Asked when a setting changes: starts or stops what depends on it for the screen in front. */
    static void settingsChanged() {
        Activity front = inFront == null ? null : inFront.get();
        if (front != null) GlassTilt.resumed(front);
    }

    /** A glass pane's fill and edge, for things of ours drawn outside Sync's views. */
    public static int paneFill(boolean dark) {
        return Palette.fill(dark);
    }

    public static int paneEdge(boolean dark) {
        return Palette.edge(dark);
    }

    /** The light edge's color, or nothing where it is turned off. */
    static int edgeColor(boolean dark) {
        return Palette.edge(dark);
    }

    /** Has everything of ours dressed afresh on the next frame, as a change of mode needs. */
    static void dressAgain() {
        stale.clear();
        stale.putAll(given);
    }

    /** One frame's worth: puts on whatever has come off, or takes the look away. */
    private static void dress(Activity activity) {
        if (dressedFor != GlassConfig.generation) {
            // A setting changed: everything is dressed afresh, in what it says now.
            dressedFor = GlassConfig.generation;
            stale.clear();
            stale.putAll(given);
            Palette.last = null;
        }
        String screen = Ids.className(activity);
        boolean on = on() && (!"PreferencesActivity".equals(screen) || GlassConfig.settings);
        float density = activity.getResources().getDisplayMetrics().density;
        // Glass has not been worn since the app started and is not to be: nothing to take away
        // either, so Stock and Expressive pay for one check a frame rather than for a walk of the
        // window for every part Glass dresses.
        if (!on && !everWorn) return;
        if (on) everWorn = true;
        View root = activity.getWindow().getDecorView();
        index.begin(root);
        try {
            if (MEDIA.contains(screen)) {
                GlassMedia.dress(root, on && GlassConfig.media, density);
            } else {
                dress(activity, root, on, density);
            }
        } finally {
            index.end();
        }
    }

    /** Whether Glass has dressed anything since the app started. */
    private static boolean everWorn;

    /** The frame's views by id. A row of a list holds none of them, and there can be many rows. */
    private static final app.morphe.extension.syncforreddit.ui.ViewIndex index =
            new app.morphe.extension.syncforreddit.ui.ViewIndex(true);

    private static void dress(Activity activity, View root, boolean on, float density) {
        boolean header = on && GlassConfig.header;
        boolean feeds = on && GlassConfig.feed;
        boolean comments = on && GlassConfig.comments;
        Palette palette = null;
        for (String name : BACKDROPS) {
            for (View backdrop : all(root, name)) {
                if (palette == null) palette = Palette.of(backdrop, backgrounds);
                // A wash of its own for each: one drawing shared between two views takes the
                // bounds of whichever was drawn last, so in tablet mode the feed's wash stopped
                // where the post beside it stops, above its tabs, and left a band at the foot.
                Palette inUse = palette;
                if (on) wear(backdrop, () -> new Aurora(inUse.background, inUse.accent, inUse.dark));
                else giveBack(backdrop);
            }
        }
        if (palette == null) {
            return;
        }
        if (palette != dressedIn) {
            // Dark mode or Sync's theme changed under the screen. Sync paints its own views again,
            // which is noticed by itself, but the wash and every other drawing of ours on a view
            // Sync leaves alone would keep the old mode's colors, so all of it is dressed again.
            if (dressedIn != null) {
                stale.clear();
                stale.putAll(given);
                for (Map.Entry<View, Boolean> chip : new java.util.ArrayList<>(chips.entrySet())) {
                    dressChip(chip.getKey(), chip.getValue());
                }
            }
            dressedIn = palette;
        }
        // Behind the whole screen as well, which in tablet mode is what the rail floats over.
        // Where Sync swipes the screen away to show the one beneath, the wash goes on what is
        // swiped rather than behind it, or it stays put and hides the screen being uncovered.
        View content = activity.findViewById(android.R.id.content);
        View swiped = swipedPart(content, 4);
        View washed = swiped != null ? swiped : content;
        if (content != null && washed != content) {
            giveBack(content);
        }
        if (washed != null) {
            Palette inUse = palette;
            if (on) wear(washed, () -> new Aurora(inUse.background, inUse.accent, inUse.dark));
            else giveBack(washed);
            // A subreddit's own window in tablet mode lays its panes out in layouts Sync paints
            // solid, which covered the wash wherever no pane drew over it: down the rail's
            // column, and as a band along the foot under the tabs of open posts, where each
            // pane's contents stop short. Every solid layer between the wash and a pane is
            // cleared.
            for (String name : BACKDROPS) {
                for (View backdrop : all(root, name)) {
                    for (android.view.ViewParent up = backdrop.getParent();
                            up instanceof View && up != washed; up = up.getParent()) {
                        View layer = (View) up;
                        // Solid, or already cleared here; never a drawing of ours on the layer.
                        boolean painted = layer.getBackground() instanceof ColorDrawable
                                || (given.containsKey(layer) && given.get(layer) == null);
                        if (!painted) continue;
                        if (on) wear(layer, (Drawable) null); else giveBack(layer);
                    }
                }
            }
        }
        for (String name : CLEAR) {
            // The comments list wears the thread panes instead, where they are chosen.
            if (comments && GlassConfig.threadPanes && THREAD.equals(name)) continue;
            for (View view : all(root, name)) {
                if (on) wear(view, (Drawable) null); else giveBack(view);
            }
        }
        for (String name : BUBBLES) {
            for (View view : all(root, name)) {
                if (header) {
                    Palette inUse = palette;
                    wear(view, () -> inUse.bubble(density));
                    GlassMotion.pressable(view);
                } else {
                    giveBack(view);
                    GlassMotion.unpressable(view);
                }
            }
        }
        for (String name : BAR_BUTTONS) {
            for (View view : all(root, name)) {
                if (on) GlassMotion.pressable(view); else GlassMotion.unpressable(view);
            }
        }
        for (String name : SETTINGS_CLEAR) {
            for (View view : all(root, name)) {
                if (on) wear(view, (Drawable) null); else giveBack(view);
            }
        }
        for (View list : all(root, SETTINGS)) {
            if (list instanceof ViewGroup) {
                group((ViewGroup) list, palette, density, on);
            }
        }
        for (View inbox : all(root, INBOX)) {
            if (!(inbox instanceof ViewGroup)) continue;
            ViewGroup rows = (ViewGroup) inbox;
            if (feeds) GlassMotion.arrive(rows, density); else GlassMotion.forget(rows);
            for (int at = 0; at < rows.getChildCount(); at++) {
                View row = rows.getChildAt(at);
                if (feeds) card(row, palette, density, false); else uncard(row);
            }
        }
        for (View feed : all(root, FEED)) {
            if (!(feed instanceof ViewGroup)) continue;
            ViewGroup rows = (ViewGroup) feed;
            if (feeds) GlassMotion.arrive(rows, density); else GlassMotion.forget(rows);
            for (int at = 0; at < rows.getChildCount(); at++) {
                View row = rows.getChildAt(at);
                if (feeds) card(row, palette, density, false); else uncard(row);
            }
        }
        // Pull to refresh: androidx's spinner circle, a disc of glass rather than a solid one.
        for (String name : REFRESHING) {
            for (View layout : all(root, name)) {
                if (!(layout instanceof ViewGroup)) continue;
                ViewGroup parts = (ViewGroup) layout;
                for (int at = 0; at < parts.getChildCount(); at++) {
                    View circle = parts.getChildAt(at);
                    if (!(circle instanceof android.widget.ImageView)) continue;
                    if (on) {
                        Palette inUse = palette;
                        if (wear(circle, () -> inUse.spinnerDisc(density))) {
                            if (!lifted.containsKey(circle)) lifted.put(circle, circle.getElevation());
                            circle.setElevation(0);
                        }
                    } else {
                        giveBack(circle);
                        Float was = lifted.remove(circle);
                        if (was != null) circle.setElevation(was);
                    }
                }
            }
        }
        for (View thread : all(root, THREAD)) {
            if (!(thread instanceof ViewGroup)) continue;
            ViewGroup rows = (ViewGroup) thread;
            // One pane per thread is drawn behind the whole list, and the comments go clear.
            boolean threads = comments && GlassConfig.threadPanes;
            if (threads) {
                Palette inUse = palette;
                wear(thread, () -> new ThreadPanes(inUse, density));
                ThreadPanes.follow(rows);
            }
            for (int at = 0; at < rows.getChildCount(); at++) {
                View row = rows.getChildAt(at);
                if (threads && ThreadPanes.isComment(row)) {
                    inThread(rows, row, palette, density);
                    continue;
                }
                // A spacer Sync puts between the post and the comments is a row of its own,
                // holding nothing to read. Carded, it drew a thin pane under the post.
                if (isSpacer(row, density)) {
                    if (margins.containsKey(row)) uncard(row);
                    if (feeds || comments) wear(row, (Drawable) null); else giveBack(row);
                    continue;
                }
                boolean post = holdsThePost(row);
                if (post ? feeds : comments) card(row, palette, density, !post); else uncard(row);
            }
        }
    }

    /**
     * Every view under this one carrying the id, since a screen can hold more than one: a
     * subreddit's own window has a second list by the same name beside its feed.
     */
    static java.util.List<View> all(View root, String name) {
        return index.all(root, id(name));
    }

    /**
     * Gathers the rows of a settings screen into glass cards, one per category: a heading and
     * the thin spacer before it stay clear, and the run of rows between two of them is one card,
     * rounded at its first row's top and its last row's foot.
     */
    private static void group(ViewGroup list, Palette palette, float density, boolean on) {
        int count = list.getChildCount();
        boolean[] row = new boolean[count];
        for (int at = 0; at < count; at++) {
            View child = list.getChildAt(at);
            // A row is one with a title of its own and some height: the thin spacer between
            // two categories holds a title it never shows, and the page's own big title is in
            // a wrapper of its own.
            row[at] = child.findViewById(id(HEADING)) == null
                    && child.findViewById(id(PAGE_TITLE)) == null
                    && child.getHeight() > 32 * density
                    && (child.findViewById(id(ROW_TITLE)) != null
                        || child.findViewById(android.R.id.title) != null);
        }
        float radius = GlassConfig.cornerDp * density;
        for (int at = 0; at < count; at++) {
            View child = list.getChildAt(at);
            if (!on || !row[at]) {
                if (margins.containsKey(child) || backgrounds.containsKey(child)) {
                    uncard(child);
                }
                unpadRow(child);
                app.morphe.extension.syncforreddit.ui.RoundedHighlight.giveBack("glass", child);
                continue;
            }
            padRow(child);
            boolean first = at == 0 || !row[at - 1];
            boolean last = at == count - 1 || !row[at + 1];
            int shape = (first ? 1 : 0) | (last ? 2 : 0);
            Integer had = shapes.get(child);
            if (had == null || had != shape) {
                shapes.put(child, shape);
                given.remove(child);
            }
            ViewGroup.LayoutParams params = child.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
                int side = Math.round(GlassConfig.sideDp * density);
                if (around.leftMargin != side) {
                    if (!margins.containsKey(child)) {
                        margins.put(child, new int[] {around.leftMargin, around.topMargin,
                                around.rightMargin, around.bottomMargin});
                    }
                    around.leftMargin = side;
                    around.rightMargin = side;
                    child.setLayoutParams(around);
                }
            }
            float top = first ? radius : 0f;
            float foot = last ? radius : 0f;
            wear(child, () -> palette.piece(top, foot, density));
            GlassMotion.pressable(child);
            // Sync's highlight of a searched row, in the piece's shape rather than square.
            app.morphe.extension.syncforreddit.ui.RoundedHighlight.round("glass", child, top, foot, 0);
        }
    }

    /** Each settings row's own top and bottom padding, kept while it is padded on glass. */
    private static final Map<View, int[]> rowPadding = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Gives a settings row room above and below its words in proportion to them. Sync's rows have
     * no padding of their own, only a minimum height with the words centered in it, so once a
     * larger font or a two-line summary is taller than that, one row's words ran straight into
     * the next row's, which a card around them made plain. Proportional to the title's size, so it
     * holds at any font size and typeface, and scaled by the Spacing chosen. Where the words are
     * short, the minimum height still decides and nothing moves.
     */
    private static void padRow(View row) {
        View title = row.findViewById(id(ROW_TITLE));
        if (!(title instanceof android.widget.TextView)) title = row.findViewById(android.R.id.title);
        if (!(title instanceof android.widget.TextView)) return;
        int[] own = rowPadding.get(row);
        if (own == null) {
            own = new int[] {row.getPaddingTop(), row.getPaddingBottom()};
            rowPadding.put(row, own);
        }
        // Tight, Normal, and Roomy give 0.35, 0.55, and 0.8 of the title's size.
        float share = GlassConfig.gapDp <= 3 ? 0.35f : GlassConfig.gapDp >= 10 ? 0.8f : 0.55f;
        int room = Math.round(((android.widget.TextView) title).getTextSize() * share);
        int top = Math.max(own[0], room);
        int bottom = Math.max(own[1], room);
        if (row.getPaddingTop() != top || row.getPaddingBottom() != bottom) {
            row.setPadding(row.getPaddingLeft(), top, row.getPaddingRight(), bottom);
        }
    }

    private static void unpadRow(View row) {
        int[] own = rowPadding.remove(row);
        if (own != null) {
            row.setPadding(row.getPaddingLeft(), own[0], row.getPaddingRight(), own[1]);
        }
    }

    /** A post's buttons whose change sends a ripple across the card: voting and saving. */
    private static final String[] RIPPLING = {
            "voting", "save", "holder_card_buttons_up", "holder_card_buttons_down",
            "holder_card_buttons_save", "comment_actions_upvote", "comment_actions_downvote",
            "comment_actions_save",
    };

    /** What each of those buttons looked like on the last frame. */
    private static final Map<View, Integer> looked = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Sends a ripple across the card from a vote or save button that has just changed, which
     * is a vote cast or taken back, or a post saved or unsaved. A row being given another post
     * changes its buttons too, so a change only counts straight after a touch inside the card.
     */
    /**
     * Sync's own vote flash: a view as wide as the card and as tall as the button strip, behind
     * the buttons, revealed as a growing circle of the vote's color as a vote lands. A circle
     * revealed in a view cannot reach past it, so it was cut flat at the strip's top and bottom.
     * The ripple takes its place where ripples are on: it starts as that disc and carries on
     * across the whole card.
     */
    private static final String VOTE_FLASH = "holder_card_generic_buttons_expand";

    /** The flashes hidden, so they are shown again when the ripples are turned off. */
    private static final Map<View, Float> hiddenFlashes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void hideTheFlash(View row) {
        View flash = row.findViewById(id(VOTE_FLASH));
        if (flash == null) return;
        boolean hide = GlassConfig.motion && GlassConfig.waves;
        if (hide) {
            if (!hiddenFlashes.containsKey(flash)) hiddenFlashes.put(flash, flash.getAlpha());
            if (flash.getAlpha() != 0f) flash.setAlpha(0f);
        } else {
            Float had = hiddenFlashes.remove(flash);
            if (had != null) flash.setAlpha(had);
        }
    }

    private static void ripples(View row) {
        hideTheFlash(row);
        for (String name : RIPPLING) {
            View button = row.findViewById(id(name));
            if (button == null) continue;
            // A press ripple bounded to the button was cut flat at its top and bottom. An
            // unbounded one is drawn on the card's own background instead.
            unbound(button);
            int now = look(button);
            Integer before = looked.put(button, now);
            if (before == null || before == now || !GlassConfig.motion || !GlassConfig.waves) {
                continue;
            }
            // One ripple per vote: a vote changes how its button looks more than once, as it is
            // colored and again as Sync draws the row afresh, and a ripple already sent on the
            // tap covers both.
            Long sent = rippledAt.get(row);
            if (sent != null && android.os.SystemClock.uptimeMillis() - sent < AGAIN_MS) continue;
            float[] touch = GlassTouch.recent();
            if (touch == null) continue;
            int[] rowAt = new int[2];
            row.getLocationOnScreen(rowAt);
            if (touch[0] < rowAt[0] || touch[0] > rowAt[0] + row.getWidth()
                    || touch[1] < rowAt[1] || touch[1] > rowAt[1] + row.getHeight()) {
                continue;
            }
            int[] at = new int[2];
            button.getLocationOnScreen(at);
            // Only the button that was pressed: a vote rebinds the whole row, which changes how
            // the save button looks as well.
            float slop = 16 * button.getResources().getDisplayMetrics().density;
            if (touch[0] < at[0] - slop || touch[0] > at[0] + button.getWidth() + slop
                    || touch[1] < at[1] - slop || touch[1] > at[1] + button.getHeight() + slop) {
                continue;
            }
            rippledAt.put(row, android.os.SystemClock.uptimeMillis());
            Wave.across(row, at[0] - rowAt[0] + button.getWidth() / 2f,
                    at[1] - rowAt[1] + button.getHeight() / 2f, colorOf(button));
        }
    }

    /** The buttons whose ripple has been let out, and what they had before. */
    private static final Map<View, Drawable> unbounded = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void unbound(View button) {
        Drawable had = button.getBackground();
        if (!(had instanceof android.graphics.drawable.RippleDrawable)
                || unbounded.containsKey(button) || button.getHeight() <= 0) {
            return;
        }
        android.content.res.ColorStateList color = rippleColor(
                (android.graphics.drawable.RippleDrawable) had);
        if (color == null) {
            color = android.content.res.ColorStateList.valueOf(t7.s.e() ? 0x33FFFFFF : 0x1F000000);
        }
        android.graphics.drawable.RippleDrawable free =
                new android.graphics.drawable.RippleDrawable(color, null, null);
        free.setRadius(Math.round(button.getHeight() * 1.1f));
        unbounded.put(button, had);
        button.setBackground(free);
    }

    /** @return The color a ripple was given, read from its state, or nothing. */
    @androidx.annotation.Nullable
    private static android.content.res.ColorStateList rippleColor(
            android.graphics.drawable.RippleDrawable ripple) {
        try {
            Object state = ripple.getConstantState();
            for (Class<?> type = state.getClass(); type != null; type = type.getSuperclass()) {
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    if (field.getType() == android.content.res.ColorStateList.class) {
                        field.setAccessible(true);
                        Object value = field.get(state);
                        if (value != null) return (android.content.res.ColorStateList) value;
                    }
                }
            }
        } catch (Throwable ignored) {
            // Read below instead.
        }
        return null;
    }

    /** When each row last sent a ripple. */
    private static final Map<View, Long> rippledAt = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** How long after a ripple a row's buttons changing again is the same vote. */
    private static final long AGAIN_MS = 1500;

    /** @return Whether a button is drawn in a color rather than in grays. */
    static boolean isColorful(View button) {
        int color = drawnColor(button);
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        return color != 0 && hsv[1] >= 0.25f;
    }

    /** Sends a ripple across a button's card at once, for a vote shown on the tap. */
    static void rippleFrom(View button) {
        rippleFrom(button, 0);
    }

    /** The same, in a color given, or in the button's own where none is. */
    static void rippleFrom(View button, int color) {
        if (!GlassConfig.motion || !GlassConfig.waves) return;
        View row = button;
        while (row.getParent() instanceof View
                && !row.getParent().getClass().getName().endsWith("RecyclerView")) {
            row = (View) row.getParent();
        }
        looked.put(button, look(button));
        rippledAt.put(row, android.os.SystemClock.uptimeMillis());
        int[] rowAt = new int[2];
        row.getLocationOnScreen(rowAt);
        int[] at = new int[2];
        button.getLocationOnScreen(at);
        Wave.across(row, at[0] - rowAt[0] + button.getWidth() / 2f,
                at[1] - rowAt[1] + button.getHeight() / 2f, color != 0 ? color : colorOf(button));
    }

    /** What a button looks like, as one number: its color, its picture, and its state. */
    private static int look(View button) {
        int look = (button.isSelected() ? 1 : 0) | (button.isActivated() ? 2 : 0);
        if (button instanceof android.widget.TextView) {
            look = look * 31 + ((android.widget.TextView) button).getCurrentTextColor();
        }
        if (button instanceof android.widget.ImageView) {
            android.widget.ImageView image = (android.widget.ImageView) button;
            look = look * 31 + System.identityHashCode(image.getDrawable());
            if (image.getImageTintList() != null) {
                look = look * 31 + image.getImageTintList().getDefaultColor();
            }
            look = look * 31 + System.identityHashCode(image.getColorFilter());
        }
        return look;
    }

    /** The color the button has just taken on, or the accent where it is only gray. */
    private static int colorOf(View button) {
        int color = 0;
        if (button instanceof android.widget.TextView) {
            color = ((android.widget.TextView) button).getCurrentTextColor();
        } else if (button instanceof android.widget.ImageView
                && ((android.widget.ImageView) button).getImageTintList() != null) {
            color = ((android.widget.ImageView) button).getImageTintList().getDefaultColor();
        }
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (color == 0 || hsv[1] < 0.25f) {
            // A button that draws itself says its color only in what it draws, so the most
            // colorful of that is taken.
            color = drawnColor(button);
            Color.colorToHSV(color, hsv);
        }
        if (color == 0 || hsv[1] < 0.25f) {
            try {
                return gb.i.q();
            } catch (Throwable ex) {
                return 0xFF6750A4;
            }
        }
        return color;
    }

    /** @return The most colorful thing the view draws, or nothing where it draws only grays. */
    private static int drawnColor(View view) {
        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) return 0;
        int side = 24;
        try {
            android.graphics.Bitmap small = android.graphics.Bitmap.createBitmap(side, side,
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(small);
            canvas.scale(side / (float) w, side / (float) h);
            view.draw(canvas);
            int best = 0;
            float most = 0f;
            float[] hsv = new float[3];
            for (int y = 0; y < side; y++) {
                for (int x = 0; x < side; x++) {
                    int pixel = small.getPixel(x, y);
                    if (Color.alpha(pixel) < 128) continue;
                    Color.colorToHSV(pixel, hsv);
                    float colorful = hsv[1] * hsv[2];
                    if (colorful > most) {
                        most = colorful;
                        best = pixel | 0xFF000000;
                    }
                }
            }
            small.recycle();
            return best;
        } catch (Throwable ex) {
            return 0;
        }
    }

    /** Which corners each settings row was last given. */
    private static final Map<View, Integer> shapes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void clearSpacers(View view, int width, float thinner, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0 || width <= 0) return;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child.getBackground() != null && child.getWidth() >= width * 0.9f
                    && child.getHeight() > 0 && child.getHeight() < thinner
                    && !(child instanceof android.widget.TextView)) {
                wear(child, (Drawable) null);
            }
            clearSpacers(child, width, thinner, depth - 1);
        }
    }

    /** Sync's swipe-back layout, which moves its first child sideways as it is dragged. */
    private static final String SWIPE_BACK = "ac.a";

    /** @return What Sync's swipe back moves, under this view, or nothing. */
    @androidx.annotation.Nullable
    private static View swipedPart(View view, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) return null;
        ViewGroup group = (ViewGroup) view;
        if (group.getClass().getName().equals(SWIPE_BACK) && group.getChildCount() > 0) {
            return group.getChildAt(0);
        }
        for (int at = 0; at < group.getChildCount(); at++) {
            View found = swipedPart(group.getChildAt(at), depth - 1);
            if (found != null) return found;
        }
        return null;
    }

    /** @return Whether this row holds nothing to read or press: a spacer, or the room left at the foot. */
    private static boolean isSpacer(View row, float density) {
        return row.getHeight() > 0 && row.getHeight() < 120 * density && !holdsWords(row, 6);
    }

    private static boolean holdsWords(View view, int depth) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof android.widget.TextView) {
            CharSequence text = ((android.widget.TextView) view).getText();
            return text != null && text.length() > 0;
        }
        if (view instanceof android.widget.ImageView || view.isClickable()) return true;
        if (!(view instanceof ViewGroup) || depth == 0) return false;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            if (holdsWords(group.getChildAt(at), depth - 1)) return true;
        }
        return false;
    }

    /** @return Whether this row of a thread is the post at its head rather than a comment. */
    private static boolean holdsThePost(View row) {
        return row.findViewById(id(POST_CARD)) != null;
    }

    /** The card a post is drawn in in Slides, inside its row. */
    private static final String SLIDE_CARD = "root";

    /** The card the post at the head of a thread is drawn in, which has a background of its own. */
    private static final String POST_CARD = "holder_card_generic_wrapper";

    /**
     * Called as Sync colors one of its chips, which it does as each is built and whenever the
     * theme changes. A chip draws its own shape and ignores a background given from outside, so
     * it is given glass through its own color and outline instead, straight after Sync's.
     */
    public static void chip(View view) {
        dressChip(view, false);
    }

    /**
     * The same, for a chip Sync draws as the one chosen, in the colors of its callouts. It keeps
     * that color, as glass, so the chosen one still stands out.
     */
    public static void chosenChip(View view) {
        dressChip(view, true);
    }

    /**
     * Sync's floating button in the Glass style: the bottom bar's color, whatever it is, with the
     * icon in the text's color so it reads on it. Stock keeps Sync's own.
     */
    public static void fab(View button) {
        try {
            if (!on()) return;
            button.setBackgroundTintList(ColorStateList.valueOf(gb.i.F()));
            // The bar's own icon color, and as the image's tint rather than a filter, since the
            // surface of more actions over the button reads the tint for its icons. Read as a
            // filter, Sync's own tint, its accent, went on coloring those icons.
            if (button instanceof android.widget.ImageView) {
                android.widget.ImageView image = (android.widget.ImageView) button;
                image.clearColorFilter();
                image.setImageTintList(ColorStateList.valueOf(gb.i.D()));
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not color the floating button: " + ex);
        }
    }

    /** Whether glass has made a comment's own fill clear, to draw a pane behind it. */
    public static boolean clearsComments() {
        return on() && GlassConfig.comments;
    }

    private static final android.graphics.Paint ETCH = new android.graphics.Paint();
    private static final android.graphics.Paint GLOW =
            new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

    /**
     * One of the lines Sync draws down a reply's indent, a flat bar in its own color. On glass it
     * is etched instead: a fine groove in the line's color with a light hairline beside it, and
     * the color glowing softly into the glass to its right.
     */
    public static void indentLine(android.graphics.Canvas canvas, float left, float top,
                                  float right, float bottom, android.graphics.Paint paint) {
        // Expressive steps a reply's row in instead, so the line is not drawn at all.
        try {
            if (app.morphe.extension.syncforreddit.ui.expressive.Threads.stepped()) return;
        } catch (Throwable ex) {
            // Expressive is not in the build.
        }
        // Expressive keeps the line inside its comment's rounded segment.
        boolean clipped = false;
        try {
            clipped = app.morphe.extension.syncforreddit.ui.expressive.Threads.clipLine(canvas);
        } catch (Throwable ex) {
            // Expressive is not in the build.
        }
        try {
            drawIndentLine(canvas, left, top, right, bottom, paint);
        } finally {
            if (clipped) canvas.restore();
        }
    }

    private static void drawIndentLine(android.graphics.Canvas canvas, float left, float top,
                                       float right, float bottom, android.graphics.Paint paint) {
        if (!on() || !GlassConfig.comments) {
            canvas.drawRect(left, top, right, bottom, paint);
            return;
        }
        float density = android.content.res.Resources.getSystem().getDisplayMetrics().density;
        boolean dark = t7.s.e();
        int color = paint.getColor();
        int rgb = color & 0x00FFFFFF;
        int alpha = color >>> 24;
        float hair = Math.max(1f, density * 0.75f);
        float glow = 8 * density;
        GLOW.setShader(new android.graphics.LinearGradient(left + hair, 0, left + hair + glow, 0,
                rgb | ((alpha * (dark ? 0x66 : 0x59) / 0xFF) << 24), rgb,
                android.graphics.Shader.TileMode.CLAMP));
        canvas.drawRect(left + hair, top, left + hair + glow, bottom, GLOW);
        ETCH.setColor(rgb | (Math.min(0xFF, alpha * 3 / 2) << 24));
        canvas.drawRect(left, top, left + hair, bottom, ETCH);
        ETCH.setColor(dark ? 0x1AFFFFFF : 0xB3FFFFFF);
        canvas.drawRect(left + hair, top, left + hair * 2, bottom, ETCH);
    }

    /** The color each flair was last handed, since Sync reuses the register it arrives in. */
    private static final Map<View, String> flairColors = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The pill each flair was given, so it is never read back as Sync's color. */
    private static final Map<View, Drawable> flairPills = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The color Sync painted a flair's box in, where it was not handed through the method that
     * notes it: its color at part strength, or Sync's flair gray, which means it has none. Reading
     * a box's color needs Android 7, so below that the flair is a plain glass chip.
     */
    private static int paintedColor(View flair) {
        if (android.os.Build.VERSION.SDK_INT < 24) return 0;
        Drawable box = flair.getBackground();
        if (!(box instanceof GradientDrawable) || box == flairPills.get(flair)) return 0;
        ColorStateList painted = ((GradientDrawable) box).getColor();
        if (painted == null) return 0;
        int color = painted.getDefaultColor();
        try {
            if (color == gb.i.h()) return 0;
        } catch (Throwable ignored) {
            // Sync's gray could not be asked, so the color is taken as it is.
        }
        return color | 0xFF000000;
    }

    /** Notes the color a flair is about to be given. */
    public static void flairColor(View flair, String color) {
        flairColors.put(flair, color == null ? "" : color);
    }

    /**
     * A post's flair as a pill of glass, once Sync has colored it: its own color kept, at part
     * strength with a sheen from the top, and a fine edge in the same color, or a plain glass
     * chip where it has no color. Sync's text color is kept, which it works out to read on the
     * color.
     */
    public static void flair(View flair) {
        try {
            if (!on() || !GlassConfig.feed) return;
            boolean dark = t7.s.e();
            float density = flair.getResources().getDisplayMetrics().density;
            String named = flairColors.get(flair);
            int color = 0;
            if (named != null && !named.isEmpty() && !"user_flair".equalsIgnoreCase(named)) {
                try {
                    color = Color.parseColor(named);
                } catch (IllegalArgumentException notAColor) {
                    color = 0;
                }
            } else if (named == null) {
                color = paintedColor(flair);
            }
            GradientDrawable pill;
            if (color != 0) {
                int rgb = color & 0x00FFFFFF;
                int lighter = app.morphe.extension.syncforreddit.ui.theme.ThemeColours
                        .towardsWhite(color, 0.3f) & 0x00FFFFFF;
                pill = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {
                        lighter | (dark ? 0x80000000 : 0x73000000),
                        rgb | (dark ? 0x59000000 : 0x4D000000)});
                pill.setStroke(Math.max(1, Math.round(density)), rgb | 0x99000000);
            } else {
                pill = new GradientDrawable();
                pill.setColor(Palette.fill(dark));
                int edge = Palette.edge(dark);
                if ((edge >>> 24) != 0) pill.setStroke(Math.max(1, Math.round(density)), edge);
            }
            pill.setCornerRadius(999 * density);
            flair.setBackground(pill);
            flairPills.put(flair, pill);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not dress a flair: " + ex);
        }
    }

    /**
     * Every chip dressed, and whether it was the chosen one. Sync colors a chip as it binds it,
     * which a change of dark mode does not always do again, so a mode change left the chips under
     * a feed's title in the old mode's glass; they are dressed again from here instead.
     */
    private static final Map<View, Boolean> chips = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void dressChip(View view, boolean chosen) {
        try {
            if (!on() || !GlassConfig.header
                    || !(view instanceof com.google.android.material.chip.Chip)) {
                return;
            }
            com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) view;
            chips.put(chip, chosen);
            boolean dark = t7.s.e();
            float density = view.getResources().getDisplayMetrics().density;
            int fill = Palette.fill(dark);
            if (chosen) {
                fill = (gb.i.m() & 0x00FFFFFF) | (dark ? 0x99000000 : 0xB3000000);
            }
            chip.N(ColorStateList.valueOf(fill));
            inTheMode(chip, dark);
            GlassMotion.pressable(chip);
            chip.S(ColorStateList.valueOf(Palette.edge(dark)));
            chip.T(Math.max(1f, EDGE_DP * density));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not dress a chip: " + ex);
        }
    }

    /** Material's surface and text on it, light and dark, which Sync's chips are inflated with. */
    private static final int LIGHT_SURFACE = 0xFFFFFBFE;
    private static final int DARK_SURFACE = 0xFF1C1B1F;
    private static final int LIGHT_ON_SURFACE = 0xFF1C1B1F;
    private static final int DARK_ON_SURFACE = 0xFFE6E1E5;

    /**
     * A chip's surface and words in the mode the app is in. Material draws a chip's surface under
     * its fill, and both it and the words are read from the theme once, as the chip is inflated;
     * Sync's screens are not built again when the phone changes mode, so after a switch to dark
     * the glass fill, which is see-through, lay over the light surface with the light theme's
     * dark words on it. Only Material's own two values are swapped, so a color Sync chose stays.
     */
    private static void inTheMode(com.google.android.material.chip.Chip chip, boolean dark) {
        int words = chip.getCurrentTextColor() | 0xFF000000;
        int wantedWords = dark ? DARK_ON_SURFACE : LIGHT_ON_SURFACE;
        if (words != wantedWords && (words == LIGHT_ON_SURFACE || words == DARK_ON_SURFACE)) {
            chip.setTextColor(wantedWords);
        }
        Object drawing = chipDrawingOf(chip);
        if (!(drawing instanceof Drawable)) return;
        int surface = dark ? DARK_SURFACE : LIGHT_SURFACE;
        int other = dark ? LIGHT_SURFACE : DARK_SURFACE;
        boolean changed = false;
        for (java.lang.reflect.Field field : drawing.getClass().getDeclaredFields()) {
            if (field.getType() != ColorStateList.class
                    || java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            try {
                field.setAccessible(true);
                ColorStateList held = (ColorStateList) field.get(drawing);
                if (held != null && held.getDefaultColor() == other) {
                    field.set(drawing, ColorStateList.valueOf(surface));
                    changed = true;
                }
            } catch (Throwable ex) {
                // Left as Sync built it.
            }
        }
        if (changed) {
            // The color drawn is worked out as the state changes, so the state is changed.
            Drawable drawn = (Drawable) drawing;
            int[] state = drawn.getState();
            drawn.setState(new int[] {android.R.attr.state_window_focused, -1});
            drawn.setState(state);
            chip.invalidate();
        }
    }

    @Nullable
    private static java.lang.reflect.Field chipDrawing;

    @Nullable
    private static Object chipDrawingOf(View chip) {
        try {
            if (chipDrawing == null) {
                for (Class<?> type = chip.getClass(); type != null && chipDrawing == null;
                        type = type.getSuperclass()) {
                    for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                        if (field.getType().getName().endsWith("chip.ChipDrawable")) {
                            field.setAccessible(true);
                            chipDrawing = field;
                            break;
                        }
                    }
                }
            }
            return chipDrawing == null ? null : chipDrawing.get(chip);
        } catch (Throwable ex) {
            return null;
        }
    }

    /** How much of the band Sync draws under the status bar is kept, so the wash shows through. */
    private static final int STATUS_BAND_KEPT = 0xA8;

    /**
     * Called each time Sync's coordinator colors the band it draws under the status bar, or
     * fades it in or out as the header scrolls away. The band is drawn with two paints of its
     * own, found by their type since their names are the minifier's, and is turned down to a
     * strip of glass rather than a solid bar. Sync sets their opacity afresh every time before
     * this is called, so it is never turned down twice.
     */
    public static void statusBand(View coordinator) {
        try {
            if (!on()) {
                return;
            }
            for (Class<?> type = coordinator.getClass(); type != null && type != View.class;
                    type = type.getSuperclass()) {
                if (!type.getName().startsWith("com.laurencedawson")) {
                    continue;
                }
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    if (field.getType() != android.graphics.Paint.class) {
                        continue;
                    }
                    field.setAccessible(true);
                    android.graphics.Paint paint = (android.graphics.Paint) field.get(coordinator);
                    if (paint != null) {
                        paint.setAlpha(paint.getAlpha() * STATUS_BAND_KEPT / 0xFF);
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not turn the status bar band down: " + ex);
        }
    }

    /** Gives a row the shape of a pane of glass, inset from the sides and from its neighbours. */
    private static void card(View row, Palette palette, float density, boolean comment) {
        if (!comment) quietTheRipple(row);
        // The card a post is drawn in has a background of its own, under the glass. In some view
        // types the card is the row itself, which then wears the glass instead.
        View inner = row.findViewById(id(POST_CARD));
        // In Slides the card is a view called root inside the row, painted in Sync's card color,
        // with a spacer under it, so the glass showed only as a strip beneath the post.
        if (inner == null) {
            View slide = row.findViewById(id(SLIDE_CARD));
            if (slide != null && slide != row && slide.getParent() == row) {
                inner = slide;
            }
        }
        if (inner != null && inner != row) {
            wear(inner, (Drawable) null);
            // Beside the card, the row holds a spacer Sync paints in its gray, which drew a band
            // across the foot of the glass under a post at the head of a thread.
            if (row instanceof ViewGroup) {
                ViewGroup parts = (ViewGroup) row;
                for (int at = 0; at < parts.getChildCount(); at++) {
                    View part = parts.getChildAt(at);
                    if (part != inner && part.getBackground() != null) {
                        wear(part, (Drawable) null);
                    }
                }
            }
            // And anything else as wide as the row but thin, at any depth: the layouts Sync
            // draws a thread's post in put their spacer in different places.
            clearSpacers(row, row.getWidth(), 48 * density, 5);
        }
        if (row.getElevation() != 0) {
            row.setElevation(0);
        }
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
            int side = Math.round(GlassConfig.sideDp * density);
            int gap = Math.round((comment ? GlassConfig.commentGapDp : GlassConfig.gapDp) * density);
            if (around.leftMargin != side || around.topMargin != gap) {
                if (!margins.containsKey(row)) {
                    margins.put(row, new int[] {around.leftMargin, around.topMargin,
                            around.rightMargin, around.bottomMargin});
                }
                around.setMargins(side, gap, side, gap);
                row.setLayoutParams(around);
            }
        }
        for (String name : ROUNDED) {
            View inside = row.findViewById(id(name));
            if (inside == null) continue;
            if (inside.getOutlineProvider() != ROUNDED_OUTLINE) {
                inside.setOutlineProvider(ROUNDED_OUTLINE);
                inside.setClipToOutline(true);
            }
            // The picture arrives after the row is laid out, and a recycled row is given
            // another, so where it is drawn is asked again each frame. Only asked where it has
            // changed: asking redraws the view, and asking every frame kept a thread, whose post
            // shows its picture in a view of this name, redrawing for as long as it was open.
            int drawn = outlineFrom(inside);
            Integer was = outlined.put(inside, drawn);
            if (was == null || was != drawn) inside.invalidateOutline();
        }
        for (String name : ROUNDED_BOXES) {
            View inside = row.findViewById(id(name));
            if (inside != null && inside.getOutlineProvider() != ROUNDED_BOX) {
                inside.setOutlineProvider(ROUNDED_BOX);
                inside.setClipToOutline(true);
            }
        }
        for (String name : BEHIND_PICTURES) {
            View inside = row.findViewById(id(name));
            if (inside != null) {
                wear(inside, (Drawable) null);
                // A gif or a video plays in a view of its own laid over the picture, which the
                // picture's rounding does not reach, so its square corners showed round a
                // rounded picture. The whole of what holds the picture is rounded as well.
                if (inside.getOutlineProvider() != ROUNDED_OUTLINE) {
                    inside.setOutlineProvider(ROUNDED_OUTLINE);
                    inside.setClipToOutline(true);
                }
            }
        }
        ripples(row);
        // A video playing in the row, whose buttons morph as the viewer's do.
        View controls = row.findViewById(id("controls"));
        if (controls != null) {
            GlassMorph.follow(controls, MorphIcon.PAUSE_TO_PLAY, GlassMorph.PLAY);
        }
        View volume = row.findViewById(id("volume"));
        if (volume != null) {
            GlassMorph.follow(volume, MorphIcon.SOUND_TO_MUTE, GlassMorph.MUTED);
        }
        for (String name : ROUND) {
            View inside = row.findViewById(id(name));
            if (inside != null && inside.getOutlineProvider() != ROUND_OUTLINE) {
                inside.setOutlineProvider(ROUND_OUTLINE);
                inside.setClipToOutline(true);
            }
        }
        for (String name : SMALL_PANES) {
            View inside = row.findViewById(id(name));
            if (inside != null) {
                wear(inside, () -> palette.smallPane(density));
            }
        }
        if (!comment) {
            GlassMotion.pressable(row);
        }
        if (wear(row, () -> palette.pressablePane(
                (comment ? GlassConfig.innerDp() : GlassConfig.cornerDp) * density, density))) {
            row.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            row.setClipToOutline(true);
            Frost.behind(row, GlassConfig.frosted);
        }
    }

    /**
     * A comment drawn on its thread's pane: clear, with a press ripple, inset from the sides, and
     * set apart from the one above only where it begins a thread.
     */
    private static void inThread(ViewGroup list, View row, Palette palette, float density) {
        if (row.getElevation() != 0) row.setElevation(0);
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
            int side = Math.round(GlassConfig.sideDp * density);
            int gap = ThreadPanes.beginsAThread(list, row)
                    ? Math.round(GlassConfig.gapDp * 2 * density) : 0;
            if (around.leftMargin != side || around.rightMargin != side
                    || around.topMargin != gap || around.bottomMargin != 0) {
                if (!margins.containsKey(row)) {
                    margins.put(row, new int[] {around.leftMargin, around.topMargin,
                            around.rightMargin, around.bottomMargin});
                }
                around.setMargins(side, gap, side, 0);
                row.setLayoutParams(around);
            }
        }
        if (wear(row, () -> palette.pressRipple())) {
            if (row.getClipToOutline()) row.setClipToOutline(false);
            Frost.behind(row, false);
        }
    }

    /** The card ripples made clear, so they can be given their color back. */
    private static final Map<android.graphics.drawable.RippleDrawable, Boolean> quieted =
            new WeakHashMap<>();

    /**
     * Opening a post sends a heavy wave across its card, so the card's own press ripple, a
     * flat gray flash, is made clear while ripples are on: the press sinks the card, and the
     * wave is what answers the tap.
     */
    private static void quietTheRipple(View row) {
        boolean quiet = on() && GlassConfig.motion && GlassConfig.waves;
        for (View card : new View[] {row, row.findViewById(id(POST_CARD))}) {
            if (card == null) continue;
            android.graphics.drawable.RippleDrawable ripple = rippleIn(card.getForeground());
            if (ripple == null) continue;
            if (quiet && !quieted.containsKey(ripple)) {
                quieted.put(ripple, true);
                ripple.setColor(ColorStateList.valueOf(Color.TRANSPARENT));
            } else if (!quiet && quieted.remove(ripple) != null) {
                ripple.setColor(ColorStateList.valueOf(t7.s.e() ? 0x33FFFFFF : 0x1F000000));
            }
        }
    }

    @Nullable
    private static android.graphics.drawable.RippleDrawable rippleIn(@Nullable Drawable drawable) {
        if (drawable instanceof android.graphics.drawable.RippleDrawable) {
            return (android.graphics.drawable.RippleDrawable) drawable;
        }
        // Material's card wraps its ripple in an inset of its own.
        if (drawable instanceof android.graphics.drawable.DrawableWrapper) {
            return rippleIn(((android.graphics.drawable.DrawableWrapper) drawable).getDrawable());
        }
        if (drawable instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable layers =
                    (android.graphics.drawable.LayerDrawable) drawable;
            for (int at = 0; at < layers.getNumberOfLayers(); at++) {
                android.graphics.drawable.RippleDrawable found = rippleIn(layers.getDrawable(at));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Called as Sync opens a post from a feed: sends a heavy wave across the post's card from
     * where it was tapped, in the highlight color.
     */
    public static void opening(@Nullable android.content.Context context) {
        try {
            if (!on() || !GlassConfig.motion || !GlassConfig.waves) return;
            Activity activity = activityOf(context);
            float[] touch = GlassTouch.recent();
            if (activity == null || touch == null || activity.getWindow() == null) return;
            View row = rowAt(activity.getWindow().getDecorView(), touch[0], touch[1]);
            if (row == null) return;
            int[] at = new int[2];
            row.getLocationOnScreen(at);
            // In the highlight color, as a vote's is in the vote's.
            int color;
            try {
                color = gb.i.r(t7.s.e());
            } catch (Throwable ex) {
                color = Color.WHITE;
            }
            Wave.heavy(row, touch[0] - at[0], touch[1] - at[1], color);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not send a post's wave: " + ex);
        }
    }

    @Nullable
    private static Activity activityOf(@Nullable android.content.Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** The row of a list under a point on the screen. */
    @Nullable
    private static View rowAt(View view, float x, float y) {
        if (!view.isShown()) return null;
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        if (x < at[0] || y < at[1] || x > at[0] + view.getWidth() || y > at[1] + view.getHeight()) {
            return null;
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        boolean list = group.getClass().getName().endsWith("RecyclerView");
        for (int child = group.getChildCount() - 1; child >= 0; child--) {
            View inside = group.getChildAt(child);
            if (list) {
                int[] where = new int[2];
                inside.getLocationOnScreen(where);
                if (inside.isShown() && x >= where[0] && y >= where[1]
                        && x <= where[0] + inside.getWidth()
                        && y <= where[1] + inside.getHeight()) {
                    return inside;
                }
                continue;
            }
            View found = rowAt(inside, x, y);
            if (found != null) return found;
        }
        return null;
    }

    private static void uncard(View row) {
        View inner = row.findViewById(id(POST_CARD));
        // In Slides the card is a view called root inside the row, painted in Sync's card color,
        // with a spacer under it, so the glass showed only as a strip beneath the post.
        if (inner == null) {
            View slide = row.findViewById(id(SLIDE_CARD));
            if (slide != null && slide != row && slide.getParent() == row) {
                inner = slide;
            }
        }
        if (inner != null && inner != row) {
            giveBack(inner);
            if (row instanceof ViewGroup) {
                ViewGroup parts = (ViewGroup) row;
                for (int at = 0; at < parts.getChildCount(); at++) {
                    giveBack(parts.getChildAt(at));
                }
            }
        }
        for (String name : BEHIND_PICTURES) {
            View inside = row.findViewById(id(name));
            if (inside != null) {
                giveBack(inside);
            }
        }
        int[] was = margins.remove(row);
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (was != null && params instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) params).setMargins(was[0], was[1], was[2], was[3]);
            row.setLayoutParams(params);
        }
        if (backgrounds.containsKey(row)) {
            row.setClipToOutline(false);
            Frost.behind(row, false);
        }
        giveBack(row);
        GlassMotion.unpressable(row);
    }

    /**
     * Puts a drawing behind a view where it is not already wearing it, remembering what it had.
     *
     * @return Whether the view was given it just now.
     */
    static boolean wear(View view, @Nullable Drawable drawing) {
        return wear(view, () -> drawing);
    }

    /** The same, building the drawing only where it is needed, since a drawing is the view's own. */
    static boolean wear(View view, Making making) {
        Drawable now = view.getBackground();
        boolean ours = given.containsKey(view) && now == given.get(view);
        if (ours && !stale.containsKey(view)) {
            return false;
        }
        stale.remove(view);
        Drawable drawing = making.make();
        // Whatever the view is wearing that is not ours is Sync's latest, which is what is given
        // back, and what the look's colors are worked out from: a change of theme or of dark
        // mode is Sync painting the view again. One of ours from before a setting changed is
        // only replaced.
        if (!ours) {
            backgrounds.put(view, now);
        }
        given.put(view, drawing);
        view.setBackground(drawing);
        return true;
    }


    /** Builds a drawing. Not {@code Supplier}, which is not there before Android 7. */
    interface Making {
        Drawable make();
    }

    static void giveBack(View view) {
        if (!backgrounds.containsKey(view)) {
            return;
        }
        Drawable was = backgrounds.remove(view);
        given.remove(view);
        view.setBackground(was);
    }

    @Nullable
    private static View find(Activity activity, String name) {
        int id = id(name);
        return id == 0 ? null : activity.findViewById(id);
    }

    /** Ids looked up once each. */
    private static final Map<String, Integer> ids = new java.util.HashMap<>();

    static int id(String name) {
        Integer known = ids.get(name);
        if (known == null) {
            known = Ids.id(name);
            ids.put(name, known);
        }
        return known;
    }

    /** The look's colors, worked out from what Sync painted the screen and from its accent. */
    static final class Palette {
        final int background;
        final boolean dark;
        final int accent;

        private Palette(int background, int accent) {
            this.background = background;
            this.accent = accent;
            this.dark = luminance(background) < 0.4;
        }

        /** Built afresh only when Sync's own colors change, which a theme or a mode change does. */
        @Nullable
        static Palette last;

        static Palette of(View coordinator, Map<View, Drawable> was) {
            int background;
            try {
                // Sync's own background, as it paints the screen, which follows the color chosen
                // for it in Theme management.
                background = gb.i.Q(t7.s.e());
            } catch (Throwable ex) {
                Drawable painted = was.get(coordinator);
                background = painted instanceof ColorDrawable
                        ? ((ColorDrawable) painted).getColor() : Color.WHITE;
            }
            int accent = GlassConfig.hue;
            if (accent == 0) {
                try {
                    accent = gb.i.q();
                } catch (Throwable ex) {
                    accent = 0xFF6750A4;
                }
            }
            Palette palette = last;
            if (palette == null || palette.background != background || palette.accent != accent) {
                palette = new Palette(background, accent);
                last = palette;
            }
            return palette;
        }

        int fill() {
            return fill(dark);
        }

        int edge() {
            return edge(dark);
        }

        static int fill(boolean dark) {
            int fill = dark ? GlassConfig.darkFill : GlassConfig.lightFill;
            // The glass keeps the opacity chosen for it and takes its hue from the palette.
            return (fill & 0xFF000000) | (tint(dark) & 0x00FFFFFF);
        }

        /** The glass's hue: the color chosen for posts and comments, or the wallpaper's. */
        static int tint(boolean dark) {
            try {
                return app.morphe.extension.syncforreddit.ui.theme.ThemeColours.glassTint(dark);
            } catch (Throwable ex) {
                return 0xFFFFFFFF;
            }
        }

        static int edge(boolean dark) {
            if (!GlassConfig.edge) return Color.TRANSPARENT;
            // A little lighter than the glass, so the edge still reads as light catching it.
            int light = app.morphe.extension.syncforreddit.ui.theme.ThemeColours
                    .towardsWhite(tint(dark), 0.6f) & 0x00FFFFFF;
            return light | (dark ? 0x24000000 : 0xCC000000);
        }

        /** One row of a card of settings, rounded at the top, the foot, both, or neither. */
        Drawable piece(float top, float foot, float density) {
            GradientDrawable pane = new GradientDrawable();
            pane.setCornerRadii(new float[] {top, top, top, top, foot, foot, foot, foot});
            pane.setColor(fill());
            GradientDrawable mask = new GradientDrawable();
            mask.setCornerRadii(new float[] {top, top, top, top, foot, foot, foot, foot});
            mask.setColor(Color.WHITE);
            return new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1F000000), pane, mask);
        }

        /** A pane that answers a touch with a ripple, as the row it replaces did. */
        Drawable pressablePane(float radius, float density) {
            Drawable pane = pane(radius, density);
            GradientDrawable mask = new GradientDrawable();
            mask.setCornerRadius(radius);
            mask.setColor(Color.WHITE);
            return new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1F000000), pane, mask);
        }

        /**
         * The disc behind the pull-to-refresh spinner: the glass's own tint, nearly opaque so the
         * arc reads over whatever it is pulled across, and the light edge. No shadow.
         */
        Drawable spinnerDisc(float density) {
            int base = dark ? background : tint(false);
            int fill = (base & 0x00FFFFFF) | 0xCC000000;
            int rim = edge();
            boolean darkMode = dark;
            return new Drawable() {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

                @Override
                public void draw(Canvas canvas) {
                    android.graphics.Rect bounds = getBounds();
                    float cx = bounds.exactCenterX();
                    float cy = bounds.exactCenterY();
                    float radius = Math.min(bounds.width(), bounds.height()) / 2f;
                    float hair = Math.max(1f, EDGE_DP * density);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(fill);
                    canvas.drawCircle(cx, cy, radius - hair, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(hair);
                    // A fine dark line outside the light edge, so the disc reads on a light wash.
                    paint.setColor(darkMode ? 0x33000000 : 0x1F000000);
                    canvas.drawCircle(cx, cy, radius - hair / 2f, paint);
                    if ((rim >>> 24) != 0) {
                        paint.setColor(rim);
                        canvas.drawCircle(cx, cy, radius - hair * 1.5f, paint);
                    }
                    // The groove the arc runs in: androidx draws it at 8.75dp, 2.5dp wide.
                    paint.setStrokeWidth(2.5f * density);
                    paint.setColor(darkMode ? 0x24FFFFFF : 0x17000000);
                    canvas.drawCircle(cx, cy, 8.75f * density, paint);
                }

                @Override public void setAlpha(int alpha) {}
                @Override public void setColorFilter(android.graphics.ColorFilter filter) {}
                @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
            };
        }

        /** A press ripple and nothing else, for a row drawn on a pane behind it. */
        Drawable pressRipple() {
            return new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1F000000), null,
                    new android.graphics.drawable.ColorDrawable(Color.WHITE));
        }

        Drawable smallPane(float density) {
            return pane(GlassConfig.innerDp() * density, density);
        }

        Drawable card(float density) {
            return pane(GlassConfig.cornerDp * density, density);
        }

        Drawable bubble(float density) {
            Bubble round = new Bubble(fill(), edge(), Math.max(1f, EDGE_DP * density),
                    6 * density, 24 * density);
            return new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1F000000), round, null);
        }

        private Drawable pane(float radius, float density) {
            GradientDrawable pane = new GradientDrawable();
            pane.setCornerRadius(radius);
            pane.setColor(fill());
            pane.setStroke(Math.max(1, Math.round(EDGE_DP * density)), edge());
            return pane;
        }

        private static double luminance(int color) {
            return (0.2126 * Color.red(color) + 0.7152 * Color.green(color)
                    + 0.0722 * Color.blue(color)) / 255.0;
        }
    }
}
