package app.morphe.extension.syncforreddit.ui.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.haptics.Haptics;

/**
 * A floating pill that is enough to use Sync without touching anything else: arrows that move a
 * post at a time on a feed, a comment at a time in a post (in Sync's own navigation mode), and a
 * picture at a time in an album, with Open and Back to go in and out.
 *
 * <p>Like the recording button it is a view added to each of the app's screens rather than a
 * window of its own, so it needs no permission and goes wherever the screen goes, including the
 * predictive back peek. It can be dragged anywhere, keeps its place from one screen to the next
 * and across restarts, and settles against the nearer side when let go.
 *
 * <p>Each button has a switch of its own, and the pill is always open or one button that opens
 * into it, stacked or side by side. A stacked pill keeps its bottom still and one side by side
 * the end nearer its side, so the button there does not move from screen to screen.
 * {@link #draw} builds every form, and is what the settings preview draws with too, so the
 * preview cannot show something the pill does not.
 *
 * @noinspection unused
 */
public final class NavigationPill {
    static final String ON = "sync_up_pill";
    static final String STYLE = "sync_up_pill_style";
    static final String SIZE = "sync_up_pill_size";
    static final String DIRECTION = "sync_up_pill_direction";
    static final String ON_FEEDS = "sync_up_pill_feeds";
    static final String ON_POSTS = "sync_up_pill_posts";
    static final String ON_ALBUMS = "sync_up_pill_albums";
    static final String FADE = "sync_up_pill_fade";
    static final String SNAP = "sync_up_pill_snap";
    /** Whether the one-button style closes itself a few seconds after it was last touched. */
    static final String AUTO_CLOSE = "sync_up_pill_close";
    /** Whether the pill blurs what is behind it, where Android can (17 QPR2 and later). */
    static final String FROST = "sync_up_pill_frost";
    /** How opaque the pill is while in use, as a percentage. Faded is a share of this. */
    static final String OPACITY = "sync_up_pill_opacity";
    /**
     * Whose colors the pill wears: {@code auto} follows the style (the floating button's in
     * Expressive, a pane in Glass, Sync's callout in Stock), {@code button} the floating
     * button's in every style, and {@code theme} Sync's own whatever the style.
     */
    static final String COLORS = "sync_up_pill_colors";
    /** Where it was left, in thousandths of the room: Sync's restore drops a float. */
    static final String ACROSS = "sync_up_pill_across";
    static final String DOWN = "sync_up_pill_down";

    /** Always open; anything stored before the one-button style was the only other is too. */
    static final String ALWAYS = "always";
    static final String BUTTON = "button";

    static final String VERTICAL = "vertical";
    static final String HORIZONTAL = "horizontal";

    /**
     * Each button's own switch, and whether it is on until the reader says otherwise: the
     * arrows, Open, Comments, and Back are, which is enough to use Sync from the pill alone.
     */
    static final String SHOW = "sync_up_pill_show_";
    static final String REFRESH = "refresh";
    static final String TOP = "top";
    static final String PREVIOUS = "previous";
    static final String POSITION = "position";
    static final String OPEN = "open";
    static final String NEXT = "next";
    static final String END = "end";
    static final String COMMENTS = "comments";
    static final String BACK = "back";

    /** Every button, in the order the pill carries them until the reader moves one. */
    static final String[] BUTTONS = {REFRESH, TOP, PREVIOUS, POSITION, OPEN, NEXT, END,
            COMMENTS, BACK};

    /**
     * The order the buttons stand in, every button once. Written by the buttons' editor, and
     * absent until it is first used, which is the order above. A button the order does not
     * hold, such as one added by a later build, takes its place from that order: after the last
     * of the buttons that come before it there.
     */
    static final String ORDER = SHOW + "order";

    static List<String> order() {
        List<String> order = new ArrayList<>();
        List<String> known = java.util.Arrays.asList(BUTTONS);
        for (String word : SyncUpSettings.word(ORDER, "").split(",")) {
            String button = word.trim();
            if (known.contains(button) && !order.contains(button)) order.add(button);
        }
        for (int at = 0; at < BUTTONS.length; at++) {
            if (order.contains(BUTTONS[at])) continue;
            int place = 0;
            for (int before = 0; before < at; before++) {
                int found = order.indexOf(BUTTONS[before]);
                if (found >= 0) place = found + 1;
            }
            order.add(place, BUTTONS[at]);
        }
        return order;
    }

    static boolean shows(String button) {
        boolean fallback = !(REFRESH.equals(button) || TOP.equals(button) || END.equals(button));
        return SyncUpSettings.flag(SHOW + button, fallback);
    }

    /** How long the one-button style takes to open and close. */
    private static final long GROW_MS = 240;

    /**
     * The length the one-button style is opening from, which the pill built for it grows out
     * of, or nought where nothing is opening.
     */
    private static int growFrom;

    /**
     * Whether the pill has faded. Kept for the app rather than per screen, as {@link #opened}
     * is, so a pill that faded in a post is still faded on the feed it goes back to, and a
     * closed button built for a pill that closed itself after fading does not come back bright.
     * Only a touch brings it back up.
     */
    private static boolean faded;

    /** How often a screen is looked at again, to follow a tab switched or a post opened. */
    private static final long EVERY_MS = 400;
    private static final long FADE_AFTER_MS = 3000;
    private static final long CLOSE_AFTER_MS = 5000;
    private static final float FADED = 0.6f;

    /** How opaque the pill is while in use, as the reader chose it. */
    static float bright() {
        try {
            int percent = Integer.parseInt(SyncUpSettings.word(OPACITY, "100"));
            return Math.max(20, Math.min(100, percent)) / 100f;
        } catch (NumberFormatException ex) {
            return 1f;
        }
    }

    /** How opaque it is once faded: the same share of the chosen opacity as before. */
    static float dimmed() {
        return bright() * FADED;
    }

    /** Where a pill starts before the reader has moved one: the right side, a little low. */
    private static final int STARTS_ACROSS = 1000;
    private static final int STARTS_DOWN = 700;

    private static final Map<Activity, Pill> PILLS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<Activity, Runnable> TICKS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** When each screen was opened, so one still loading can borrow the last screen's pill. */
    private static final Map<Activity, Long> OPENED_AT = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** How long a screen just opened shows the last screen's pill while its own loads. */
    private static final long BORROW_MS = 2500;

    /** The pill last shown, which a screen just opened shows until it knows its own. */
    @Nullable
    private static Spec lastShown;

    /** What each screen was opened from, by class name, so a viewer knows where it came from. */
    private static final Map<Activity, String> OPENED_FROM = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    @Nullable
    private static WeakReference<Activity> lastResumed;

    /**
     * Whether the one-button style is open. Kept for the app rather than per screen, so a pill
     * opened to go into a post is still open in the post.
     */
    private static boolean opened;

    private static boolean watching;

    private NavigationPill() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** Called as the app starts, before any of its windows exist. */
    public static synchronized void watch(@Nullable Application app) {
        if (app == null || watching || !isPatchIncluded()) {
            return;
        }
        watching = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
                Activity before = lastResumed == null ? null : lastResumed.get();
                if (before != null && before != activity) {
                    OPENED_FROM.put(activity, before.getClass().getName());
                }
                OPENED_AT.put(activity, android.os.SystemClock.uptimeMillis());
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
                firstFrame(activity);
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                lastResumed = new WeakReference<>(activity);
                Pill pill = PILLS.get(activity);
                if (pill != null) {
                    // Back where it was moved to on another screen since, faded or not as it was
                    // last left on any screen, with its clocks running again: they only run on
                    // the screen in front.
                    pill.shell.post(() -> {
                        pill.place();
                        pill.resume();
                    });
                }
                startLooking(activity);
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
                TICKS.remove(activity);
                Pill pill = PILLS.get(activity);
                if (pill != null) {
                    // A screen left behind does not close or fade its pill while another is in
                    // front; both clocks start again when it is back.
                    pill.shell.removeCallbacks(pill.close);
                    pill.shell.removeCallbacks(pill.fade);
                }
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                TICKS.remove(activity);
                PILLS.remove(activity);
                OPENED_FROM.remove(activity);
                OPENED_AT.remove(activity);
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity,
                                                    @NonNull Bundle state) {}
        });
    }

    /**
     * Turns the choices an earlier build offered into today's, so the rows say what is chosen
     * rather than nothing: the arrows and the bar were both always open, and the pill was
     * stacked unless it was set side by side.
     */
    private static void adoptOldChoices() {
        try {
            SharedPreferences store = SyncUpSettings.store();
            if (store == null) {
                return;
            }
            SharedPreferences.Editor edit = store.edit();
            boolean changed = false;
            String style = store.getString(STYLE, null);
            if ("arrows".equals(style) || "bar".equals(style)) {
                edit.putString(STYLE, ALWAYS);
                changed = true;
            }
            String direction = store.getString(DIRECTION, null);
            if ("across".equals(direction)) {
                edit.putString(DIRECTION, HORIZONTAL);
                changed = true;
            } else if ("automatic".equals(direction) || "stacked".equals(direction)) {
                edit.putString(DIRECTION, VERTICAL);
                changed = true;
            }
            if (changed) {
                edit.apply();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: could not adopt older choices: " + ex);
        }
    }

    /** Called as a post's comments are given their view. */
    public static void commentsShown(@Nullable Object fragment, @Nullable View view) {
        if (fragment instanceof com.laurencedawson.reddit_sync.ui.fragments.CommentsFragment
                && view != null) {
            PillTarget.commentsShown(fragment, view);
        }
    }

    /**
     * Puts the pill on a screen before its first frame is drawn, rather than after it has
     * loaded, so that the screen arrives with its pill: as a post slides in, its pill slides in
     * with it, instead of the old pill being covered and the new one appearing once the post
     * has finished. Each screen is a window of its own that Android animates, and a view can
     * only be drawn in one window, so nothing short of a window over every app could keep one
     * pill still through the change.
     */
    private static void firstFrame(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            decor.getViewTreeObserver().addOnPreDrawListener(
                    new android.view.ViewTreeObserver.OnPreDrawListener() {
                        @Override
                        public boolean onPreDraw() {
                            decor.getViewTreeObserver().removeOnPreDrawListener(this);
                            boolean had = PILLS.containsKey(activity);
                            update(activity);
                            // Drawn again once the pill is laid out, so it is in the very
                            // first frame rather than the one after.
                            return had || !PILLS.containsKey(activity);
                        }
                    });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: could not wait for a first frame: " + ex);
        }
    }

    private static void startLooking(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    if (TICKS.get(activity) != this || activity.isFinishing()) {
                        return;
                    }
                    update(activity);
                    // Turned off, there is nothing to keep in step. It is turned on in the
                    // settings, and coming back from there starts this again.
                    if (!SyncUpSettings.flag(ON, false)) {
                        TICKS.remove(activity);
                        return;
                    }
                    decor.postDelayed(this, EVERY_MS);
                }
            };
            TICKS.put(activity, tick);
            // At once rather than after a frame, so a screen just opened has its pill as soon
            // as there is anything to put one over.
            update(activity);
            decor.post(tick);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: could not watch a screen: " + ex);
        }
    }

    /** Shows, hides, or builds again this screen's pill, to match the screen and the settings. */
    private static void update(Activity activity) {
        Pill pill = PILLS.get(activity);
        try {
            if (!SyncUpSettings.flag(ON, false) || inPictureInPicture(activity)) {
                if (pill != null) {
                    pill.remove();
                    PILLS.remove(activity);
                }
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup) || decor.getWidth() == 0) {
                return;
            }
            if (pill != null && pill.shell.dragging) {
                // Not while it is being carried from one pane to another.
                return;
            }

            float x;
            if (pill != null && pill.shell.getVisibility() == View.VISIBLE) {
                x = pill.shell.getX() + pill.shell.getWidth() / 2f;
            } else {
                x = decor.getWidth() * SyncUpSettings.number(ACROSS, STARTS_ACROSS) / 1000f;
            }
            PillTarget found = findTarget(decor, x);
            if (found == null && isViewer(activity)) {
                // A single picture or video: nothing to move through, but the ways out.
                found = new PillTarget.Viewer(decor);
            }
            PillTarget target = found;

            if (target == null && lastShown != null && !keyboardUp(decor)
                    && justOpened(activity) && mayHavePill(activity)) {
                // Still loading: the last screen's pill meanwhile, so there is never a moment
                // with none. Its buttons find nothing to act on until the screen is ready.
                Spec borrowed = lastShown;
                borrowed.leaves = canLeave(activity);
                if (pill == null || !borrowed.key().equals(pill.spec.key())) {
                    if (pill != null) {
                        pill.remove();
                    }
                    PILLS.put(activity, new Pill(activity, (ViewGroup) decor, borrowed));
                }
                return;
            }

            if (target == null || keyboardUp(decor)) {
                if (pill != null) {
                    pill.shell.setVisibility(View.GONE);
                }
                return;
            }

            Spec spec = Spec.of(target, canLeave(activity), commentsOf(activity) != null);
            if (!hasButtons(spec)) {
                // Every button that means something here is turned off.
                if (pill != null) {
                    pill.shell.setVisibility(View.GONE);
                }
                return;
            }
            if (pill == null || !spec.key().equals(pill.spec.key())) {
                if (pill != null) {
                    pill.remove();
                }
                pill = new Pill(activity, (ViewGroup) decor, spec);
                PILLS.put(activity, pill);
                Logger.printInfo(() -> "navigation pill: " + spec.key() + " on "
                        + activity.getClass().getSimpleName());
            } else if (pill.shell.getVisibility() != View.VISIBLE) {
                pill.shell.setVisibility(View.VISIBLE);
                pill.place();
            }
            pill.refreshState(target);
            lastShown = spec;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: could not update: " + ex);
        }
    }

    /**
     * Whether a screen can carry a pill once it has loaded: a feed, a post, or the viewer. Any
     * other, such as each page of the settings, has none from its first frame, rather than
     * showing the last screen's for the seconds a screen still loading is allowed.
     */
    private static boolean mayHavePill(Activity activity) {
        String name = activity.getClass().getName();
        return name.endsWith(".MainActivity") || name.endsWith(".CasualActivity")
                || name.endsWith(".CommentsActivity") || isViewer(activity);
    }

    private static boolean justOpened(Activity activity) {
        Long at = OPENED_AT.get(activity);
        return at != null && android.os.SystemClock.uptimeMillis() - at < BORROW_MS;
    }

    @Nullable
    private static PillTarget findTarget(View decor, float x) {
        return PillTarget.find(decor, x, -1,
                SyncUpSettings.flag(ON_FEEDS, true),
                SyncUpSettings.flag(ON_POSTS, true),
                SyncUpSettings.flag(ON_ALBUMS, true));
    }

    private static boolean isViewer(Activity activity) {
        String name = activity.getClass().getName();
        return name.endsWith(".SingleImageActivity") || name.endsWith(".MultiImageActivity");
    }

    /**
     * The address of the post a viewer was opened for, which Sync hands it as
     * {@code comments_url}, or nothing anywhere else.
     */
    @Nullable
    private static String commentsOf(Activity activity) {
        if (!isViewer(activity) || activity.getIntent() == null) {
            return null;
        }
        try {
            String url = activity.getIntent().getStringExtra("comments_url");
            return url == null || url.trim().isEmpty() ? null : url;
        } catch (Throwable ex) {
            return null;
        }
    }

    /**
     * Whether Back belongs on the pill: everywhere but the main feed, where it would leave the
     * app rather than go back to anything in it.
     */
    private static boolean canLeave(Activity activity) {
        return !activity.getClass().getName().endsWith(".MainActivity");
    }

    private static boolean inPictureInPicture(Activity activity) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && activity.isInPictureInPictureMode();
    }

    /**
     * Whether a keyboard is up. The window does not shrink for one, so what the system takes at
     * the bottom now is set against what it always takes.
     */
    @SuppressWarnings("deprecation")
    private static boolean keyboardUp(View decor) {
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets == null) {
            return false;
        }
        int taken = insets.getSystemWindowInsetBottom() - insets.getStableInsetBottom();
        return taken > dp(decor.getContext(), 80);
    }

    // ------------------------------------------------------------------------------------------

    /** What a pill carries, decided from the screen and the settings. */
    static final class Spec {
        String style;
        String size;
        boolean vertical;
        /** Kept to the left: a pill side by side then closes to its left end rather than its right. */
        boolean atStart;
        boolean open;
        PillTarget.Kind kind;
        boolean sideways;
        boolean canOpen;
        boolean hasEnd;
        boolean canRefresh;
        boolean leaves;
        boolean comments;
        /** The buttons turned on, as {@code |name|name|}. */
        String shown;

        static Spec of(PillTarget target, boolean leaves, boolean comments) {
            Spec spec = settings();
            spec.kind = target.kind;
            spec.sideways = target.sideways();
            spec.canOpen = target.canOpen();
            spec.hasEnd = target.hasEnd();
            spec.canRefresh = target.canRefresh();
            spec.leaves = leaves;
            spec.comments = comments;
            return spec;
        }

        /** The chosen style, size, direction, and buttons, for a feed. */
        static Spec settings() {
            // Read each time rather than once, since each account has its own settings.
            adoptOldChoices();
            Spec spec = new Spec();
            spec.style = BUTTON.equals(SyncUpSettings.word(STYLE, ALWAYS)) ? BUTTON : ALWAYS;
            spec.size = SyncUpSettings.word(SIZE, "medium");
            spec.vertical = !HORIZONTAL.equals(SyncUpSettings.word(DIRECTION, VERTICAL));
            spec.atStart = SyncUpSettings.number(ACROSS, STARTS_ACROSS) < 500;
            spec.open = opened;
            spec.kind = PillTarget.Kind.FEED;
            spec.canOpen = true;
            spec.canRefresh = true;
            spec.leaves = true;
            StringBuilder shown = new StringBuilder("|");
            for (String button : order()) {
                if (shows(button)) {
                    shown.append(button).append('|');
                }
            }
            spec.shown = shown.toString();
            return spec;
        }

        /**
         * What the settings draw for one kind of screen: a feed (the main one, so no Back), a
         * post, an album, or a single picture, each with the buttons it would carry there.
         */
        static Spec preview(PillTarget.Kind kind) {
            Spec spec = settings();
            spec.kind = kind;
            spec.atStart = false;
            spec.leaves = kind != PillTarget.Kind.FEED;
            spec.canRefresh = kind == PillTarget.Kind.FEED;
            spec.canOpen = kind == PillTarget.Kind.FEED || kind == PillTarget.Kind.COMMENTS;
            spec.hasEnd = kind == PillTarget.Kind.COMMENTS || kind == PillTarget.Kind.ALBUM;
            spec.sideways = kind == PillTarget.Kind.ALBUM;
            spec.comments = kind == PillTarget.Kind.VIEWER;
            return spec;
        }

        boolean on(String button) {
            return shown.contains("|" + button + "|");
        }

        boolean closed() {
            return BUTTON.equals(style) && !open;
        }

        /** Whether it carries the button that closes it again. */
        boolean closes() {
            return BUTTON.equals(style) && open;
        }

        String key() {
            // Which end it closes to only matters to a pill side by side that closes.
            boolean side = !vertical && BUTTON.equals(style) && atStart;
            return style + "|" + size + "|" + vertical + "|" + side + "|" + open + "|" + kind
                    + "|" + sideways + "|" + canOpen + "|" + hasEnd + "|" + canRefresh + "|"
                    + leaves + "|" + comments + shown;
        }
    }

    /** What the buttons of a pill do; nothing, in the settings preview. */
    interface Controls {
        boolean step(Step step);

        boolean leave();

        boolean comments();

        void setOpen(boolean open);

        void touched();
    }

    interface Step {
        boolean on(PillTarget target);
    }

    /** The views a live pill goes on changing after it is drawn. */
    static final class Parts {
        @Nullable
        ImageView back;
        @Nullable
        ImageView forward;
        @Nullable
        ImageView opens;
        @Nullable
        TextView position;
        /** The button the pill is opened or closed with, whose icon turns into the other's. */
        @Nullable
        PillIcon toggle;
    }

    /** One button, added in its place. */
    private interface Entry {
        void add(Adder add);
    }

    /**
     * The buttons a pill carries when open, in order from the top, or from the left: those turned
     * on, of those that mean something here. Refresh is first, at the far end from where the
     * pill closes, because it gives up the reader's place.
     */
    private static List<Entry> entries(Spec spec, @Nullable Controls controls, Parts parts) {
        java.util.Map<String, Entry> byName = new java.util.HashMap<>();
        Action comments = () -> controls != null && controls.comments();
        Action back = () -> controls != null && controls.leave();
        if (spec.kind == PillTarget.Kind.VIEWER) {
            // A single picture or video: nothing to move through, only the ways out.
            if (spec.comments && spec.on(COMMENTS)) {
                byName.put(COMMENTS, add -> add.icon(PillIcon.Shape.COMMENTS, "Comments", comments, null));
            }
            if (spec.leaves && spec.on(BACK)) {
                byName.put(BACK, add -> add.icon(PillIcon.Shape.BACK, "Back", back, null));
            }
            return inOrder(spec, byName);
        }

        boolean album = spec.kind == PillTarget.Kind.ALBUM;
        boolean thread = spec.kind == PillTarget.Kind.COMMENTS;
        // Side by side for something that runs down the screen, the arrows still point up and
        // down; stacked for an album, they still point left and right.
        PillIcon.Shape backShape = spec.sideways ? PillIcon.Shape.LEFT : PillIcon.Shape.UP;
        PillIcon.Shape forwardShape = spec.sideways ? PillIcon.Shape.RIGHT : PillIcon.Shape.DOWN;
        String backWords = album ? "Previous picture" : thread ? "Previous comment"
                : "Previous post";
        String forwardWords = album ? "Next picture" : thread ? "Next comment" : "Next post";
        String openWords = thread ? "Open the post's media" : "Open the post";

        if (spec.canRefresh && spec.on(REFRESH)) {
            byName.put(REFRESH, add -> add.icon(PillIcon.Shape.REFRESH, "Refresh",
                    step(controls, target -> {
                        target.start();
                        return target.refresh();
                    }), null));
        }
        if (spec.on(TOP)) {
            byName.put(TOP, add -> add.icon(spec.sideways ? PillIcon.Shape.FIRST : PillIcon.Shape.TOP,
                    album ? "First picture" : "Top", step(controls, PillTarget::start), null));
        }
        // A long press on either arrow goes to that end, which is the way there with Top and
        // End turned off.
        if (spec.on(PREVIOUS)) {
            byName.put(PREVIOUS, add -> parts.back = add.icon(backShape, backWords,
                    step(controls, PillTarget::back), step(controls, PillTarget::start)));
        }
        if (album && spec.on(POSITION)) {
            byName.put(POSITION, add -> parts.position = add.words(spec.vertical));
        }
        if (spec.canOpen && spec.on(OPEN)) {
            byName.put(OPEN, add -> parts.opens = add.icon(PillIcon.Shape.ENTER, openWords,
                    step(controls, PillTarget::open), null));
        }
        if (spec.on(NEXT)) {
            byName.put(NEXT, add -> parts.forward = add.icon(forwardShape, forwardWords,
                    step(controls, PillTarget::forward),
                    spec.hasEnd ? step(controls, PillTarget::end) : null));
        }
        if (spec.hasEnd && spec.on(END)) {
            byName.put(END, add -> add.icon(spec.sideways ? PillIcon.Shape.LAST : PillIcon.Shape.END,
                    album ? "Last picture" : "End", step(controls, PillTarget::end), null));
        }
        if (spec.comments && spec.on(COMMENTS)) {
            byName.put(COMMENTS, add -> add.icon(PillIcon.Shape.COMMENTS, "Comments", comments, null));
        }
        if (spec.leaves && spec.on(BACK)) {
            byName.put(BACK, add -> add.icon(PillIcon.Shape.BACK, "Back", back, null));
        }
        return inOrder(spec, byName);
    }

    /** The buttons made for this screen, in the order the reader put them in. */
    private static List<Entry> inOrder(Spec spec, java.util.Map<String, Entry> byName) {
        List<Entry> list = new ArrayList<>();
        for (String button : spec.shown.split("\\|")) {
            Entry entry = byName.get(button);
            if (entry != null) list.add(entry);
        }
        return list;
    }

    /** Whether the pill has anything to show here, with the buttons that are turned on. */
    static boolean hasButtons(Spec spec) {
        return !entries(spec, null, new Parts()).isEmpty();
    }

    /** The size of each button. */
    private static int buttonSize(Context context, Spec spec) {
        return dp(context, "small".equals(spec.size) ? 36 : "large".equals(spec.size) ? 52 : 44);
    }

    private static int padOf(Context context) {
        return dp(context, 2);
    }

    /** How long the one-button style is closed, which it opens out of and closes into. */
    static int closedLength(Context context, Spec spec) {
        return buttonSize(context, spec) + 2 * padOf(context);
    }

    /**
     * The end a pill keeps still. A stacked pill keeps its bottom, so the button at the bottom
     * does not move from one screen to the next however many are above it, and the one-button
     * style opens upwards out of it. A pill side by side keeps the end nearer its side.
     */
    static int anchorGravity(Spec spec) {
        if (spec.vertical) {
            return Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        }
        return (spec.atStart ? Gravity.LEFT : Gravity.RIGHT) | Gravity.CENTER_VERTICAL;
    }

    /**
     * Draws a pill into the layout given. Everything a pill looks like is decided here, for the
     * live pill and the settings preview alike.
     *
     * @param room How much space the pill has along its length, to shrink the buttons into
     *             rather than run off the screen, or nothing to leave them at their size.
     */
    static Parts draw(Context context, LinearLayout shell, Spec spec,
                      @Nullable Controls controls, int room) {
        Parts parts = new Parts();
        List<Entry> entries = entries(spec, controls, parts);
        int button = buttonSize(context, spec);
        int pad = padOf(context);

        // However many buttons it carries, it fits: at the large size, ten across a narrow
        // phone would not, so each is made smaller rather than cut off.
        int count = spec.closed() ? 1 : entries.size() + (spec.closes() ? 1 : 0);
        if (room > 0 && count * button > room - 2 * pad) {
            button = Math.max(dp(context, 28), (room - 2 * pad) / count);
        }
        float stroke = Math.max(2f, button / 17f);

        shell.setOrientation(spec.vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        // Against its kept end, so that while it opens or closes, the buttons there stay put
        // and the rest come and go at the far end.
        shell.setGravity(anchorGravity(spec));
        shell.setPadding(pad, pad, pad, pad);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius((button + 2 * pad) / 2f);
        shape.setColor(color(true));
        boolean glassPane = glass()
                && app.morphe.extension.syncforreddit.ui.theme.ThemeColours.pill(true) == 0;
        // As glass, a fine edge and a soft shadow: a full one shows through the pane as a dark
        // shape inside it.
        shell.setElevation(dp(context, glassPane ? 2 : 6));
        if (glassPane) {
            try {
                int edge = app.morphe.extension.syncforreddit.ui.glass.GlassLook
                        .paneEdge(t7.s.e());
                if ((edge >>> 24) != 0) {
                    shape.setStroke(Math.max(1,
                            Math.round(context.getResources().getDisplayMetrics().density)), edge);
                }
            } catch (Throwable ignored) {
                // Without an edge.
            }
        }
        shell.setBackground(shape);
        Frost.over(shell, shape, color(true));

        Adder add = new Adder(context, shell, button, color(false), stroke, controls);

        if (spec.closed()) {
            parts.toggle = (PillIcon) add.icon(PillIcon.Shape.OPEN, "Open navigation", () -> {
                if (controls != null) {
                    controls.setOpen(true);
                }
                return true;
            }, null).getDrawable();
            return parts;
        }

        // The button that closes it is where the closed one was, at the kept end, so a second
        // tap in the same place closes it again.
        Entry close = adder -> parts.toggle = (PillIcon) adder.icon(PillIcon.Shape.CLOSE,
                "Close navigation", () -> {
                    if (controls != null) {
                        controls.setOpen(false);
                    }
                    return true;
                }, null).getDrawable();
        boolean closeFirst = spec.closes() && !spec.vertical && spec.atStart;
        if (closeFirst) {
            close.add(add);
        }
        for (Entry entry : entries) {
            entry.add(add);
        }
        if (spec.closes() && !closeFirst) {
            close.add(add);
        }
        return parts;
    }

    private static Action step(@Nullable Controls controls, Step step) {
        return () -> controls != null && controls.step(step);
    }

    /** What a button feels like, by what it does. */
    static int feltAs(PillIcon.Shape shape) {
        switch (shape) {
            case UP:
            case LEFT:
                return Haptics.TICK_UP;
            case DOWN:
            case RIGHT:
                return Haptics.TICK_DOWN;
            case TOP:
            case FIRST:
                return Haptics.RISE;
            case END:
            case LAST:
                return Haptics.FALL;
            case OPEN:
            case ENTER:
            case COMMENTS:
                return Haptics.OPENING;
            case CLOSE:
            case BACK:
                return Haptics.CLOSING;
            case REFRESH:
                return Haptics.SPIN;
            default:
                return Haptics.TICK;
        }
    }

    private interface Action {
        boolean run();
    }

    /** Adds buttons to a pill, all the same size and colors. */
    private static final class Adder {
        final Context context;
        final LinearLayout shell;
        final int size;
        final int color;
        final float stroke;
        @Nullable
        final Controls controls;

        Adder(Context context, LinearLayout shell, int size, int color, float stroke,
              @Nullable Controls controls) {
            this.context = context;
            this.shell = shell;
            this.size = size;
            this.color = color;
            this.stroke = stroke;
            this.controls = controls;
        }

        ImageView icon(PillIcon.Shape icon, String words, Action tap, @Nullable Action hold) {
            ImageView view = new ImageView(context);
            view.setImageDrawable(new PillIcon(icon, color, stroke));
            view.setContentDescription(words);
            if (controls != null) {
                GradientDrawable mask = new GradientDrawable();
                mask.setShape(GradientDrawable.OVAL);
                mask.setColor(Color.WHITE);
                view.setBackground(new RippleDrawable(
                        ColorStateList.valueOf((color & 0x00FFFFFF) | 0x33000000), null, mask));
                view.setOnClickListener(v -> {
                    controls.touched();
                    boolean moved = tap.run();
                    // Each button is felt as what it does: a step up rises and a step down falls,
                    // opening rises and closing falls. Nowhere further to go is a refusal.
                    Haptics.performOr(v, moved ? feltAs(icon) : Haptics.REJECT,
                            moved ? HapticFeedbackConstants.VIRTUAL_KEY
                                    : HapticFeedbackConstants.LONG_PRESS, Haptics.PILL);
                });
                if (hold != null) {
                    view.setOnLongClickListener(v -> {
                        controls.touched();
                        hold.run();
                        Haptics.performOr(v, Haptics.LONG_PRESS,
                                HapticFeedbackConstants.LONG_PRESS, Haptics.PILL);
                        return true;
                    });
                }
            }
            shell.addView(view, new LinearLayout.LayoutParams(size, size));
            return view;
        }

        TextView words(boolean stacked) {
            TextView position = new TextView(context);
            position.setTextColor(color);
            position.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * 0.3f);
            position.setGravity(Gravity.CENTER);
            position.setMinWidth(size);
            // Stacked, the counter has a button's width, which "18 / 20" does not fit: it is
            // written as the page over the count instead.
            position.setMaxLines(stacked ? 2 : 1);
            if (stacked) {
                position.setLineSpacing(0f, 0.9f);
                position.setIncludeFontPadding(false);
            }
            position.setPadding(dp(context, 4), 0, dp(context, 4), 0);
            shell.addView(position, new LinearLayout.LayoutParams(
                    stacked ? size : ViewGroup.LayoutParams.WRAP_CONTENT, size));
            return position;
        }
    }

    // ------------------------------------------------------------------------------------------

    /** One screen's pill. */
    private static final class Pill implements Controls {
        final Activity activity;
        final ViewGroup decor;
        final Spec spec;
        final Shell shell;
        final Parts parts;

        final Runnable fade;
        final Runnable close;

        /** Opening or closing, where the one-button style is. */
        @Nullable
        ValueAnimator growing;

        Pill(Activity activity, ViewGroup decor, Spec spec) {
            this.activity = activity;
            this.decor = decor;
            this.spec = spec;
            this.shell = new Shell(activity, this);
            this.fade = () -> {
                faded = true;
                shell.animate().alpha(dimmed()).setDuration(300).start();
            };
            this.close = () -> setOpen(false);
            int room = spec.vertical
                    ? decor.getHeight() - dp(activity, 24) - topAndBottom(decor)
                    : decor.getWidth() - dp(activity, 24);
            this.parts = draw(activity, shell, spec, this, room);
            decor.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.LEFT));
            // Placed before it is first drawn, where its size is already known, so it arrives
            // where it belongs instead of appearing a frame later.
            shell.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int from = growFrom;
            growFrom = 0;
            // As faded as the pill everywhere else, from its first frame.
            shell.setAlpha(faded ? dimmed() : bright());
            int full = length();
            if (from > 0 && from < full) {
                // Opening: out of the closed button, from the end it was at.
                resize(from, null, full);
            } else {
                place();
            }
            shell.post(() -> {
                if (growing == null) {
                    place();
                }
                resume();
            });
        }

        void remove() {
            if (growing != null) {
                growing.cancel();
            }
            shell.removeCallbacks(fade);
            shell.removeCallbacks(close);
            if (shell.getParent() instanceof ViewGroup) {
                ((ViewGroup) shell.getParent()).removeView(shell);
            }
        }

        @Override
        public boolean step(Step step) {
            try {
                PillTarget target = findTarget(decor, shell.getX() + width() / 2f);
                if (target == null) {
                    return false;
                }
                boolean moved = step.on(target);
                shell.postDelayed(() -> refreshState(target), 350);
                return moved;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "navigation pill: could not move: " + ex);
                return false;
            }
        }

        /** Goes back, as the back gesture would: closes the post, the viewer, or the window. */
        @Override
        @SuppressWarnings("deprecation")
        public boolean leave() {
            try {
                activity.onBackPressed();
                return true;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "navigation pill: could not go back: " + ex);
                return false;
            }
        }

        /**
         * The comments of the post a viewer is showing. Where the viewer was opened from those
         * comments, going back is the way there; otherwise they are opened by their address, as
         * a link to them would be, and the viewer closes, so Back from them goes where it was
         * going to.
         */
        @Override
        public boolean comments() {
            try {
                String from = OPENED_FROM.get(activity);
                if (from != null && from.endsWith(".CommentsActivity")) {
                    return leave();
                }
                String url = commentsOf(activity);
                if (url == null) {
                    return false;
                }
                y7.b.b(activity, url);
                activity.finish();
                return true;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "navigation pill: could not open the comments: " + ex);
                return false;
            }
        }

        /** Opens out of the button, or closes back into it, keeping that button still. */
        @Override
        public void setOpen(boolean open) {
            shell.removeCallbacks(close);
            if (open) {
                growFrom = length();
                opened = true;
                update(activity);
                growFrom = 0;
                return;
            }
            if (spec.closes() && growing == null) {
                resize(length(), () -> {
                    opened = false;
                    update(activity);
                }, closedLength(activity, spec));
                return;
            }
            opened = false;
            update(activity);
        }

        /**
         * Grows or shrinks it along its length from one length to the other, with its kept end
         * still, then lets it be its own length again or does what was asked instead.
         */
        private void resize(int from, @Nullable Runnable then, int to) {
            if (growing != null) {
                growing.cancel();
            }
            ValueAnimator animator = ValueAnimator.ofInt(from, to);
            animator.setDuration(GROW_MS);
            animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
            // The button it opens and closes with turns from the arrows into the X as it grows,
            // and back as it shrinks, over the same curve.
            boolean opening = to > from;
            animator.addUpdateListener(a -> {
                setLength((Integer) a.getAnimatedValue());
                if (parts.toggle != null) {
                    float along = a.getAnimatedFraction();
                    parts.toggle.setMorph(opening ? 1f - along : along);
                }
            });
            animator.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;

                @Override
                public void onAnimationCancel(Animator animation) {
                    cancelled = true;
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    if (growing == animation) {
                        growing = null;
                    }
                    if (cancelled) {
                        return;
                    }
                    if (then != null) {
                        then.run();
                    } else {
                        setLength(-1);
                    }
                }
            });
            growing = animator;
            setLength(from);
            if (parts.toggle != null) {
                parts.toggle.setMorph(opening ? 1f : 0f);
            }
            animator.start();
        }

        /** Sets its length, or lets it be its own with -1, and keeps its kept end where it is. */
        private void setLength(int length) {
            ViewGroup.LayoutParams params = shell.getLayoutParams();
            int want = length < 0 ? ViewGroup.LayoutParams.WRAP_CONTENT : length;
            if (spec.vertical) {
                params.height = want;
            } else {
                params.width = want;
            }
            shell.setLayoutParams(params);
            if (length < 0) {
                shell.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                place(spec.vertical ? shell.getMeasuredHeight() : shell.getMeasuredWidth());
            } else {
                place(length);
            }
        }

        /** Brings it back up, and starts the clocks for fading and for closing again. */
        @Override
        public void touched() {
            faded = false;
            resume();
        }

        /**
         * Shows it as faded or not as the pill is everywhere, and starts its clocks: the one for
         * fading only where it is not faded already, and the one for closing where it is open.
         */
        void resume() {
            shell.removeCallbacks(fade);
            shell.animate().cancel();
            if (faded && SyncUpSettings.flag(FADE, true)) {
                shell.setAlpha(dimmed());
                shell.removeCallbacks(close);
                if (spec.open && closesItself()) {
                    shell.postDelayed(close, CLOSE_AFTER_MS);
                }
                return;
            }
            faded = false;
            shell.setAlpha(bright());
            if (SyncUpSettings.flag(FADE, true)) {
                shell.postDelayed(fade, FADE_AFTER_MS);
            }
            shell.removeCallbacks(close);
            if (spec.open && closesItself()) {
                shell.postDelayed(close, CLOSE_AFTER_MS);
            }
        }

        /** Read each time, so turning it off stops a pill that is already counting down. */
        private boolean closesItself() {
            return SyncUpSettings.flag(AUTO_CLOSE, true);
        }

        /** The count in an album, and an arrow dimmed where there is nowhere further to go. */
        /** The count under the page, smaller and fainter, as a fraction is written. */
        private CharSequence overLine(String says) {
            int split = says.indexOf('\n');
            if (split < 0) return says;
            android.text.SpannableString text = new android.text.SpannableString(says);
            text.setSpan(new android.text.style.RelativeSizeSpan(0.8f), split + 1, says.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new android.text.style.ForegroundColorSpan(
                    (parts.position.getCurrentTextColor() & 0x00FFFFFF) | 0x99000000),
                    split + 1, says.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new android.text.style.UnderlineSpan(), 0, split,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return text;
        }

        void refreshState(PillTarget target) {
            dim(parts.opens, target.opensNow());
            dim(parts.back, target.canGoBack());
            dim(parts.forward, target.canGoForward());
            if (parts.position != null) {
                String says = target.position();
                if (says != null && parts.position.getMaxLines() > 1) {
                    says = says.replace(" / ", "\n");
                }
                if (says != null && !says.contentEquals(parts.position.getText().toString())) {
                    parts.position.setText(overLine(says));
                }
            }
        }

        private static void dim(@Nullable View view, boolean can) {
            if (view != null) {
                float want = can ? 1f : 0.35f;
                if (view.getAlpha() != want) {
                    view.setAlpha(want);
                }
            }
        }

        private int width() {
            return shell.getWidth() > 0 ? shell.getWidth() : shell.getMeasuredWidth();
        }

        private int height() {
            return shell.getHeight() > 0 ? shell.getHeight() : shell.getMeasuredHeight();
        }

        private int length() {
            return spec.vertical ? height() : width();
        }

        void place() {
            place(length());
        }

        /**
         * Puts it where it was last left, or where it starts, with its kept end there: its bottom,
         * and the side it is nearer. Only where the screen is too small for it does it move.
         */
        void place(int length) {
            Room room = room();
            float width = spec.vertical ? width() : length;
            float height = spec.vertical ? length : height();
            float across = SyncUpSettings.number(ACROSS, STARTS_ACROSS) / 1000f;
            float down = SyncUpSettings.number(DOWN, STARTS_DOWN) / 1000f;
            float side = room.left + across * (room.right - room.left);
            float x = across < 0.5f ? side : side - width;
            float y = room.top + down * (room.bottom - room.top) - height;
            shell.setX(within(x, room.left, room.right - width));
            shell.setY(within(y, room.top, room.bottom - height));
        }

        void moveTo(float x, float y) {
            Room room = room();
            shell.setX(within(x, room.left, room.right - width()));
            shell.setY(within(y, room.top, room.bottom - height()));
        }

        /** Settles against the nearer side if asked to, and remembers where it was left. */
        void letGo() {
            Room room = room();
            float width = width();
            float x = shell.getX();
            boolean left = x + width / 2f < (room.left + room.right) / 2f;
            if (SyncUpSettings.flag(SNAP, true)) {
                x = left ? room.left : room.right - width;
                shell.animate().x(x).setDuration(180)
                        .withEndAction(() -> Haptics.perform(shell, Haptics.SETTLED,
                                Haptics.PILL)).start();
            }
            // Kept by its bottom, and by the edge on the side it is nearer.
            float side = left ? x : x + width;
            float wide = room.right - room.left;
            float tall = room.bottom - room.top;
            int across = wide > 0 ? Math.round(1000 * (side - room.left) / wide) : 0;
            across = left ? Math.max(0, Math.min(499, across)) : Math.max(500, Math.min(1000, across));
            int down = tall > 0 ? Math.round(1000 * (shell.getY() + height() - room.top) / tall)
                    : STARTS_DOWN;
            SharedPreferences store = SyncUpSettings.store();
            if (store != null) {
                // Sync's own list settings are stored as text, so these are too.
                store.edit()
                        .putString(ACROSS, Integer.toString(across))
                        .putString(DOWN, Integer.toString(Math.max(0, Math.min(1000, down))))
                        .apply();
            }
        }

        /** Where it may be: the window, less its bars and a margin. */
        @SuppressWarnings("deprecation")
        private Room room() {
            int margin = dp(activity, 12);
            int left = 0;
            int right = 0;
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                left = insets.getStableInsetLeft();
                right = insets.getStableInsetRight();
            }
            int[] topAndBottom = insetsOf(decor);
            Room room = new Room();
            room.left = left + margin;
            room.top = topAndBottom[0] + margin;
            room.right = Math.max(room.left, decor.getWidth() - right - margin);
            room.bottom = Math.max(room.top, decor.getHeight() - topAndBottom[1] - margin);
            return room;
        }
    }

    /** Within the two, or at the first where there is no room between them. */
    private static float within(float value, float least, float most) {
        return Math.max(least, Math.min(Math.max(least, most), value));
    }

    @SuppressWarnings("deprecation")
    private static int[] insetsOf(View decor) {
        WindowInsets insets = decor.getRootWindowInsets();
        return insets == null ? new int[2]
                : new int[] {insets.getStableInsetTop(), insets.getStableInsetBottom()};
    }

    private static int topAndBottom(View decor) {
        int[] insets = insetsOf(decor);
        return insets[0] + insets[1];
    }

    private static final class Room {
        float left;
        float top;
        float right;
        float bottom;
    }

    /**
     * The pill's own layout, which takes a press over for dragging once it has moved further
     * than a tap would, so the buttons keep their taps and long presses and the whole pill can
     * still be picked up by any part of it.
     */
    @SuppressLint("ViewConstructor")
    private static final class Shell extends LinearLayout {
        private final Pill pill;
        private final int slop;
        private float downX;
        private float downY;
        private float startX;
        private float startY;
        boolean dragging;

        Shell(Context context, Pill pill) {
            super(context);
            this.pill = pill;
            this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                pill.touched();
            }
            return super.dispatchTouchEvent(event);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = getX();
                    startY = getY();
                    dragging = false;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (Math.hypot(event.getRawX() - downX, event.getRawY() - downY) > slop) {
                        dragging = true;
                        Haptics.perform(this, Haptics.DRAG_START, Haptics.PILL);
                        animate().cancel();
                        return true;
                    }
                    return false;
                default:
                    return false;
            }
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    // Between the buttons: still the pill's to pick up.
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = getX();
                    startY = getY();
                    dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (!dragging && Math.hypot(dx, dy) > slop) {
                        dragging = true;
                        Haptics.perform(this, Haptics.DRAG_START, Haptics.PILL);
                    }
                    if (dragging) {
                        pill.moveTo(startX + dx, startY + dy);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (dragging) {
                        pill.letGo();
                    }
                    dragging = false;
                    return true;
                default:
                    return false;
            }
        }
    }

    /**
     * The colors chosen for the pill in Theme management, or else Sync's own callout colors,
     * which follow its theme and Monet; plain ones otherwise.
     */
    static int color(boolean background) {
        String whose = app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(COLORS, "auto");
        // Drawn as the floating button is, so on opening a post the button reads as having
        // turned into the pill's buttons.
        if ("button".equals(whose)) {
            int button = buttonColor(background);
            if (button != 0) return button;
        }
        if ("auto".equals(whose)) {
            // Expressive draws it as its floating button, as Material's toolbars do, unless a
            // pill color has been picked in Theme management.
            int expressive = background
                    ? app.morphe.extension.syncforreddit.ui.expressive.Bars.fabFill()
                    : app.morphe.extension.syncforreddit.ui.expressive.Bars.fabInk();
            if (expressive != 0) {
                int picked = app.morphe.extension.syncforreddit.ui.theme.ThemeColours.pillPicked(background);
                return picked != 0 ? picked : expressive;
            }
        }
        int chosen = app.morphe.extension.syncforreddit.ui.theme.ThemeColours.pill(background);
        if (chosen != 0) {
            return chosen;
        }
        // In the Glass style the pill is a pane of glass like the panes around it, with its
        // icons in the text color, unless a pill color has been chosen.
        if ("auto".equals(whose) && glass()) {
            try {
                boolean dark = t7.s.e();
                return background
                        ? app.morphe.extension.syncforreddit.ui.glass.GlassLook.paneFill(dark)
                        : gb.i.E(dark);
            } catch (Throwable ex) {
                // Sync's own below.
            }
        }
        try {
            return background ? gb.i.m() : gb.i.z();
        } catch (Throwable ex) {
            return background ? 0xFF2B2B2B : Color.WHITE;
        }
    }

    /**
     * The floating button's fill or icon color as it is drawn: Expressive's own, the bar's where
     * Glass or the floating bar repaints the button in it, or Sync's.
     */
    static int buttonColor(boolean background) {
        int expressive = background
                ? app.morphe.extension.syncforreddit.ui.expressive.Bars.fabFill()
                : app.morphe.extension.syncforreddit.ui.expressive.Bars.fabInk();
        if (expressive != 0) return expressive;
        try {
            // Glass, and the floating bar, repaint the button in the bar's colors.
            if (glass() || app.morphe.extension.syncforreddit.ui.nav.FloatingBar.floating()) {
                return background ? gb.i.F() : gb.i.D();
            }
            return background ? gb.i.b() : gb.i.v();
        } catch (Throwable ex) {
            return 0;
        }
    }

    private static boolean glass() {
        try {
            return app.morphe.extension.syncforreddit.ui.glass.GlassConfig.styled();
        } catch (Throwable ex) {
            return false;
        }
    }

    static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
