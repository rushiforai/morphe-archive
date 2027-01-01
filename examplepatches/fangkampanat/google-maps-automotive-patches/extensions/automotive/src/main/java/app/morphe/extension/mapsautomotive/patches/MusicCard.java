package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;

import app.morphe.extension.shared.Utils;

/**
 * The song that plays, on the map (patch "Music card", switch "music_card"): its cover, name and artist with previous,
 * play or pause, and next, as one low card in the corner the owner chose: at the top or bottom away from Maps' cards, beside
 * the edge or the speed and battery pill there, or at the bottom on the side of Maps' cards, clear of them. All change sides
 * with Maps' cards.
 * Off until the owner turns it on in Settings.
 * <p>
 * Only on MapsActivity, while Maps is full screen on the car's main display or in a launcher's frame ({@link MapLayer#inFrame}):
 * beside Maps in split screen the music app shows its own. In a frame, which has less room, the card is narrower and keeps
 * clear of Maps' cards in every corner. A tap on the cover folds the card to the cover and back, a tap on the name opens the music app. While no
 * app has a song open the card offers the owner's music app, else the one that played last, with a play button that starts it ({@link MusicPlayer});
 * before the first song it says to play one. Without Android's access, which an update of the car or of Maps may drop, the card asks for it.
 * <p>
 * Android's notification access is needed to see what plays. Head units have no screen to give it to one app, so
 * Settings offers to do it through the car's own ADB ({@link CarAdb}), as for MicroG-RE's battery whitelist, or shows the
 * command.
 * <p>
 * Nothing runs while the switch is off or Maps is not in front. While it is on, the songs come by callbacks, and a tick
 * each second keeps the card in its place beside Maps' own boxes and in Maps' colors.
 */
@SuppressWarnings("unused")
public final class MusicCard {
    static final String TAG = "MorpheMusicCard";
    static final String PREFERENCES = "morphe_music_card";
    private static final String KEY_ON = "on", KEY_FOLDED = "folded", KEY_TOP = "top", KEY_TWO_ROWS = "two_rows",
            KEY_WITH_CARDS = "with_cards";
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final long TICK_MS = 1000, BACK_MS = 2000;
    /** A card that comes finds its place before it is seen: the pill comes up to 0.25 s after it (on the Dolphin). */
    private static final long SETTLE_MS = 350, FADE_MS = 200;
    /** The smallest share of the display Maps has while it is full screen (the system's bars take the rest). */
    private static final float FULL_WIDTH = .9f, FULL_HEIGHT = .6f;
    /** The card's largest share of the map's width: a long name is cut short. Less in a launcher's frame, so it fits beside Maps' cards. */
    private static final float MAX_WIDTH = .45f, FRAME_MAX_WIDTH = .36f;
    /** The smallest frame with a card. */
    private static final int FRAME_WIDTH_DP = 530, FRAME_HEIGHT_DP = 300;
    /** A button is about 15 mm wide on the Dolphin, to be hit while driving; 11 mm was too small. */
    private static final int PICTURE_DP = 80, BUTTON_DP = 76, DISC_DP = 70, ICON_DP = 44, PAD_DP = 8, CORNER_DP = 20;
    /** The text's width beside three buttons and beside fewer, its least, and the space after it that takes no touch. */
    private static final int TEXT_DP = 212, WIDE_TEXT_DP = 256, MIN_TEXT_DP = 120, GAP_DP = 8;
    /** The card's distance to the map's edges, to a view beside it, and to a text or picture in a card of Maps above or below. */
    private static final int MARGIN_DP = 16, BESIDE_DP = 8, AROUND_DP = 16;
    /** The cover's corner radius as a share of its size. */
    static final float PICTURE_RADIUS = 14f / PICTURE_DP;
    private static final Runnable TICK = MusicCard::tick, APPEAR = MusicCard::appear;

    // Main thread.
    private static boolean installed, ticking;
    private static Application application;
    private static Handler main;
    private static WeakReference<Activity> front = new WeakReference<>(null);
    private static int lastTask = -1;
    private static WeakReference<Card> card = new WeakReference<>(null);
    /** The card shows folded for now: beside Maps' cards there is no room for the whole one. */
    private static volatile boolean tight;
    /** Maps is in a launcher's frame, as {@link #hideReason} last saw it. */
    private static boolean framed;
    // For the report.
    private static volatile String hidden = "not started", layer, position, cameBack;
    private static volatile boolean shownNow;
    private static volatile int shows, opened, rows;
    private static volatile CarAdb.Attempt asked;

    private MusicCard() {
    }

    /** Injection point: the start of MapsActivity's onCreate. Follows Maps' screens from then on. */
    public static void install(Activity activity) {
        try {
            if (installed || !SafeMode.on(activity, SafeMode.MUSIC_CARD)) return;
            installed = true;
            application = activity.getApplication();
            main = new Handler(Looper.getMainLooper());
            application.registerActivityLifecycleCallbacks(new Lifecycle());
            if (!chosen(activity)) hidden = "switched off";
            ReportLog.i(TAG, "music card " + (chosen(activity) ? "on" : "off in Settings"));
        } catch (Throwable error) {
            ReportLog.w(TAG, "music card not installed", error);
        }
    }

    /** The owner's choice; off until turned on. */
    private static boolean chosen(Context context) {
        try {
            return preferences(context).getBoolean(KEY_ON, false);
        } catch (RuntimeException error) {
            return false;
        }
    }

    private static boolean folded(Context context) {
        return preferences(context).getBoolean(KEY_FOLDED, false);
    }

    /** The top corner (the default) or the bottom one, away from Maps' cards. */
    private static boolean atTop(Context context) {
        return preferences(context).getBoolean(KEY_TOP, true);
    }

    /** The bottom corner on the side of Maps' cards instead. Maps' search box and turn card have the top one. */
    private static boolean withCards(Context context) {
        return preferences(context).getBoolean(KEY_WITH_CARDS, false);
    }

    /** The buttons below the name (the default), a narrower card, or beside it. */
    private static boolean twoRows(Context context) {
        return preferences(context).getBoolean(KEY_TWO_ROWS, true);
    }

    /** The card's largest share of the map's width where [host], Maps' screen, is now. */
    private static float share(Activity host) {
        return MapLayer.elsewhere(host.getWindowManager().getDefaultDisplay()) ? FRAME_MAX_WIDTH : MAX_WIDTH;
    }

    /** Whether one row fits on a map [width] px wide; else the card has two, whatever was chosen. */
    private static boolean oneRowFits(Activity context, int width) {
        return Math.round(width * share(context)) >= M3.px(context, PICTURE_DP) + 2 * M3.px(context, PAD_DP) + 3 * M3.px(context, BUTTON_DP)
                + M3.px(context, MIN_TEXT_DP);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (!isMaps(activity)) return;
            try {
                front = new WeakReference<>(activity);
                lastTask = activity.getTaskId();
                if (chosen(activity)) start();
            } catch (Throwable error) {
                ReportLog.w(TAG, "music card not started", error);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (front.get() != activity) return;
            front = new WeakReference<>(null);
            if (ticking) stop("Maps paused");
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Card view = card.get();
            if (view != null && view.getContext() == activity) card = new WeakReference<>(null);
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    }

    private static boolean isMaps(Activity activity) {
        return MAPS_ACTIVITY.equals(activity.getClass().getName());
    }

    private static void start() {
        Activity activity = front.get();
        if (ticking || activity == null) return;
        ticking = true;
        MusicPlayer.begin(application, M3.px(activity, PICTURE_DP));
        main.post(TICK);
    }

    private static void stop(String reason) {
        if (ticking) MusicPlayer.end();
        ticking = false;
        main.removeCallbacks(TICK);
        hide(reason);
    }

    // Main thread, each second while the switch is on and MapsActivity is resumed.
    private static void tick() {
        if (!ticking) return;
        main.postDelayed(TICK, TICK_MS);
        show();
    }

    /** From MusicPlayer, main thread: another song, state or app. */
    static void changed() {
        if (ticking) show();
    }

    /** From MapChip after the pill moved, came or went, main thread: the card keeps clear of it. */
    static void pillMoved() {
        if (ticking && shownNow) show();
    }

    /** Why the card is hidden now, or null to show it. */
    private static String hideReason(Activity activity, MusicPlayer.Shown music) {
        if (!SafeMode.on(activity, SafeMode.MUSIC_CARD)) return "safe mode";
        if (music == null) return "songs not read yet";
        Display display = activity.getWindowManager().getDefaultDisplay();
        if (display == null) return "no display";
        framed = MapLayer.elsewhere(display);
        if (framed && !MapLayer.inFrame(activity, display)) return "other display";
        if (activity.isInPictureInPictureMode()) return "picture in picture";
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout) || content.getWidth() == 0) return "no content view";
        // A frame's display is no larger than the frame.
        if (framed) {
            return content.getWidth() < M3.px(activity, FRAME_WIDTH_DP) || content.getHeight() < M3.px(activity, FRAME_HEIGHT_DP) ? "small frame" : null;
        }
        // Each time: BYD's screen turns without a new activity.
        DisplayMetrics real = new DisplayMetrics();
        display.getRealMetrics(real);
        if (content.getWidth() < real.widthPixels * FULL_WIDTH || content.getHeight() < real.heightPixels * FULL_HEIGHT) return "not full screen";
        return null;
    }

    private static void show() {
        Activity activity = front.get();
        if (activity == null || activity.isFinishing()) return;
        try {
            MusicPlayer.Shown music = MusicPlayer.shown();
            String reason = hideReason(activity, music);
            if (reason != null) {
                hide(reason);
                return;
            }
            Card view = card.get();
            if (view == null || view.getContext() != activity) {
                view = new Card(activity);
                card = new WeakReference<>(view);
            }
            String now = MapLayer.place(activity, view, activity.findViewById(android.R.id.content),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), M3.px(activity, 3));
            if (now == null) {
                hide("no map layer");
                return;
            }
            layer = now;
            boolean folded = folded(activity);
            view.set(music, folded || tight, MapChip.night(activity), UiDensityPatch.language(activity));
            Place where = find(activity, view, folded);
            boolean little = where == null && !folded;
            if (little) where = find(activity, view, true);
            if (where == null) {
                hide("no room beside Maps' cards");
                return;
            }
            if (little != tight) {
                tight = little;
                ReportLog.i(TAG, little ? "card folded for now, little room beside Maps' cards" : "room for the whole card again");
                view.set(music, folded || tight, MapChip.night(activity), UiDensityPatch.language(activity));
            }
            boolean moved = place(activity, view, where);
            rows = view.rows();
            boolean came = view.getVisibility() != View.VISIBLE;
            if (came) {
                view.setAlpha(0);
                view.setVisibility(View.VISIBLE);
                // Again after its layout: the system bars are known only then.
                view.post(MusicCard::pillMoved);
                main.removeCallbacks(APPEAR);
                main.postDelayed(APPEAR, SETTLE_MS);
            }
            if (moved || came) view.post(TripProgressBar::pillMoved);
            hidden = null;
            if (!shownNow) {
                shownNow = true;
                shows++;
                ReportLog.i(TAG, "card shown, " + position);
            }
        } catch (Throwable error) {
            hide("failed");
            ReportLog.w(TAG, "card not shown", error);
        }
    }

    // Main thread: the card is in its place now.
    private static void appear() {
        Card view = card.get();
        if (view == null || !shownNow) return;
        show();
        if (shownNow) view.animate().alpha(1).setDuration(FADE_MS);
    }

    private static void hide(String reason) {
        main.removeCallbacks(APPEAR);
        Card view = card.get();
        if (view != null && view.getVisibility() != View.GONE) {
            view.animate().cancel();
            view.setVisibility(View.GONE);
            view.post(TripProgressBar::pillMoved);
        }
        if (shownNow || !reason.equals(hidden)) ReportLog.i(TAG, "card hidden: " + reason);
        shownNow = false;
        hidden = reason;
    }

    /** A place for the card: its corner, the margin from the parent's top or bottom, and the rule behind it. */
    private static final class Place {
        final boolean withCards, top, right;
        final int edge;
        final String rule;

        Place(boolean withCards, boolean top, boolean right, int edge, String rule) {
            this.withCards = withCards;
            this.top = top;
            this.right = right;
            this.edge = edge;
            this.rule = rule;
        }
    }

    // The chosen corner. On the speed and battery pill's side: clear of the pill while it is there too, else by its rules.
    // On the side of Maps' cards, and in a launcher's frame: clear of them, or null while they leave no room. For the card [folded] or whole.
    private static Place find(Activity activity, Card view, boolean folded) {
        boolean withCards = withCards(activity), top = !withCards && atTop(activity), right = MapChip.onRight() != withCards;
        ViewGroup parent = (ViewGroup) view.getParent();
        view.limit(Math.round(parent.getWidth() * share(activity)), twoRows(activity));
        int[] where = new int[2];
        parent.getLocationInWindow(where);
        WindowInsets insets = view.getRootWindowInsets();
        int highest = M3.px(activity, MARGIN_DP) + (insets == null ? 0 : Math.max(0, insets.getSystemWindowInsetTop() - where[1]));
        int edge = highest;
        String rule = "top";
        if (!top) {
            MapChip.Corner corner = MapChip.corner(activity, view, right, view.width(folded));
            edge = corner.edge;
            rule = corner.rule;
        }
        if (withCards) {
            int clear = clear(activity, parent, view.width(folded), view.height(folded), right, false, edge, highest);
            if (clear < 0) return null;
            return new Place(true, false, right, clear, clear == edge ? rule : "above_maps_cards");
        }
        int[] pill = MapChip.inWindow(parent);
        int farthest = top ? M3.px(activity, MARGIN_DP) : highest;
        if (pill != null) {
            int pillTop = pill[0] - where[1], pillBottom = pill[1] - where[1];
            boolean pillAtTop = pillTop + pillBottom <= parent.getHeight();
            int past = (top ? pillBottom : parent.getHeight() - pillTop) + M3.px(activity, BESIDE_DP);
            if (pillAtTop == top && past > edge) {
                edge = past;
                rule = top ? "below_pill" : "above_pill";
            }
            if (pillAtTop != top) farthest = Math.max(farthest, (top ? parent.getHeight() - pillTop : pillBottom) + M3.px(activity, BESIDE_DP));
        }
        if (framed) {
            int clear = clear(activity, parent, view.width(folded), view.height(folded), right, top, edge, farthest);
            if (clear < 0) return null;
            if (clear != edge) return new Place(false, top, right, clear, top ? "below_maps_cards" : "above_maps_cards");
        }
        return new Place(false, top, right, edge, rule);
    }

    /**
     * The margin from the bottom of [parent], or from its [top], [edge] or more, at which a card of this size is clear of all that
     * Maps draws over it, or below 0 when that leaves less than [farthest] at the other end. Our layer is under Maps' cards, and more of them than the trip card come
     * and go on their side: alerts above it, a route's preview, the search page. They are found by what they show.
     */
    private static int clear(Activity activity, ViewGroup parent, int width, int height, boolean right, boolean top, int edge, int farthest) {
        Rect area = new Rect(0, 0, parent.getWidth(), parent.getHeight());
        List<Rect> over = new ArrayList<>();
        for (int i = 0; i < parent.getChildCount(); i++) shown(parent.getChildAt(i), 0, 0, area, over);
        boolean withCards = right != MapChip.onRight();
        if (withCards) {
            // A narrow frame: the pill in the other corner may reach this one.
            View pill = MapChip.shownIn(parent);
            if (pill != null) over.add(new Rect(pill.getLeft(), pill.getTop(), pill.getRight(), pill.getBottom()));
        }
        // What comes later in the views around the parent is drawn over it too.
        int x = 0, y = 0;
        for (View group = parent; group.getId() != android.R.id.content && group.getParent() instanceof ViewGroup; group = (View) group.getParent()) {
            ViewGroup around = (ViewGroup) group.getParent();
            x -= group.getLeft() - around.getScrollX();
            y -= group.getTop() - around.getScrollY();
            for (int i = around.indexOfChild(group) + 1; i < around.getChildCount(); i++) {
                shown(around.getChildAt(i), x - around.getScrollX(), y - around.getScrollY(), area, over);
            }
        }
        // From the top: the same with all of it upside down.
        if (top) for (Rect one : over) one.set(one.left, area.bottom - one.bottom, one.right, area.bottom - one.top);
        int margin = M3.px(activity, MARGIN_DP), beside = M3.px(activity, BESIDE_DP), above = M3.px(activity, AROUND_DP);
        // Beside a card of Maps: to what it shows, so its own edge is nearer.
        int side = withCards ? beside : above;
        int left = right ? area.right - margin - width : margin, bottom = area.bottom - edge, start = bottom;
        for (boolean moved = true; moved; ) {
            if (bottom - height < farthest) return -1;
            moved = false;
            for (Rect one : over) {
                // Not a view over the whole map: the map itself, or a shade.
                if (one.equals(area) || one.right <= left - side || one.left >= left + width + side) continue;
                // Away from Maps' cards [edge] is clear of what is behind it already: Maps' logo and speed limit sign.
                if (!withCards && one.top >= start) continue;
                if (one.bottom <= bottom - height - above || one.top >= bottom + beside) continue;
                bottom = one.top - above;
                moved = true;
            }
        }
        return area.bottom - bottom;
    }

    /** Adds the places of all that [view] shows within [area] to [all]; [x], [y]: where its parent's content starts. Not ours. */
    private static void shown(View view, int x, int y, Rect area, List<Rect> all) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() == 0) return;
        if (view instanceof Card || view instanceof MapChip.Chip || view instanceof TripProgressBar) return;
        int left = x + view.getLeft(), top = y + view.getTop();
        Rect at = new Rect(left, top, left + view.getWidth(), top + view.getHeight());
        if (at.isEmpty() || !at.intersect(area)) return;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) shown(group.getChildAt(i), left - group.getScrollX(), top - group.getScrollY(), at, all);
        } else if (view.getClass() != View.class || view.getBackground() != null) {
            all.add(at);
        }
    }

    // Whether it moved.
    private static boolean place(Activity activity, Card view, Place where) {
        boolean top = where.top, right = where.right;
        int margin = M3.px(activity, MARGIN_DP);
        view.withCards = where.withCards;
        String now = (right ? "right " : "left ") + where.rule;
        if (!now.equals(position)) {
            position = now;
            if (shownNow) ReportLog.i(TAG, "card at the " + now);
        }
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        int gravity = (top ? Gravity.TOP : Gravity.BOTTOM) | (right ? Gravity.RIGHT : Gravity.LEFT);
        int above = top ? where.edge : margin, below = top ? margin : where.edge;
        if (params.gravity == gravity && params.topMargin == above && params.bottomMargin == below
                && params.leftMargin == margin && params.rightMargin == margin) return false;
        params.gravity = gravity;
        params.setMargins(margin, above, margin, below);
        view.setLayoutParams(params);
        return true;
    }

    /**
     * The card's top and bottom edge in window coordinates while it shows in the same window as [other], the trip bar, and
     * on its side, else null (the bar keeps clear of it). Main thread.
     */
    static int[] inWindow(View other) {
        Card view = card.get();
        // The bar is at the edge away from Maps' cards.
        return view == null || view.withCards ? null : MapChip.inWindow(view, other);
    }

    /**
     * From MusicPlayer, main thread: the music app's screen was opened to start it, and it plays. Maps, or the launcher with
     * Maps in its frame, comes back to the front. Android 10 lets an app behind another do that only with "Display over other apps"; else the app's screen
     * stays, and the owner goes back.
     */
    static void comeBack() {
        try {
            if (framed) {
                launcherBack();
                return;
            }
            if (front.get() != null) {
                cameBack = "in front";
                return;
            }
            ActivityManager activities = application.getSystemService(ActivityManager.class);
            for (ActivityManager.AppTask task : activities.getAppTasks()) {
                if (task.getTaskInfo().taskId != lastTask) continue;
                task.moveToFront();
                main.postDelayed(() -> {
                    cameBack = front.get() != null ? "yes" : "no";
                    ReportLog.i(TAG, "Maps back in front after the music app's screen: " + cameBack);
                }, BACK_MS);
                return;
            }
            cameBack = "no task";
        } catch (Throwable error) {
            cameBack = "failed";
            ReportLog.w(TAG, "Maps not brought back to the front", error);
        }
    }

    // Home for a launcher that is the car's Home, else as a tap on its icon.
    private static void launcherBack() {
        PackageManager packages = application.getPackageManager();
        String launcher = MapLayer.launcher();
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo now = packages.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
        boolean isHome = launcher == null || now != null && launcher.equals(now.activityInfo.packageName);
        Intent back = isHome ? home : packages.getLaunchIntentForPackage(launcher);
        cameBack = back == null ? "no launcher" : isHome ? "home" : "launcher";
        if (back != null) application.startActivity(back.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        ReportLog.i(TAG, "Maps is in a launcher's frame, back after the music app's screen: " + cameBack);
    }

    // ---- The card ----

    /**
     * In the pill's colors, 96 dp high: the cover, the song's name over its artist, and three buttons, play or pause on a
     * disc. The buttons go below by the owner's choice, or where the map has no room for one row. Folded, the cover alone. Without an open
     * song: the app's icon and name, and a play button; before the first song and without the access, only what to do.
     */
    private static final class Card extends LinearLayout {
        private final Activity activity;
        private final GradientDrawable box = new GradientDrawable(), tile = new GradientDrawable();
        private final ImageView picture;
        private final LinearLayout texts, buttons;
        private final TextView title, artist;
        private final Button previous, play, next;
        private MusicPlayer.Shown shown;
        private AppLanguage.Language language;
        private boolean folded, night, drawn;
        private int most = Integer.MAX_VALUE, textWidth;
        /** Two rows are chosen; [stacked]: the buttons are below the text now. */
        private boolean twoRows, stacked;
        /** It is on the side of Maps' cards now. */
        private boolean withCards;

        Card(Activity activity) {
            super(activity);
            this.activity = activity;
            setGravity(Gravity.CENTER_VERTICAL);
            int pad = px(PAD_DP);
            setPadding(pad, pad, pad, pad);
            box.setCornerRadius(px(CORNER_DP));
            setBackground(box);
            // A touch beside a button does not reach the map.
            setClickable(true);
            setVisibility(GONE);

            LinearLayout song = new LinearLayout(activity);
            addView(song, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            tile.setCornerRadius(px(PICTURE_DP) * PICTURE_RADIUS);
            picture = new ImageView(activity);
            picture.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            picture.setOnClickListener(view -> fold());
            song.addView(picture, new LayoutParams(px(PICTURE_DP), px(PICTURE_DP)));

            texts = new LinearLayout(activity);
            texts.setOrientation(VERTICAL);
            texts.setGravity(Gravity.CENTER_VERTICAL);
            texts.setPadding(px(14), 0, px(2), 0);
            texts.setOnClickListener(view -> open());
            title = line(20, true);
            artist = line(16, false);
            song.addView(texts, new LayoutParams(0, px(PICTURE_DP)));

            buttons = new LinearLayout(activity);
            addView(buttons, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            previous = button(Icon.PREVIOUS, MusicPlayer.PREVIOUS);
            play = button(Icon.PLAY, null);
            next = button(Icon.NEXT, MusicPlayer.NEXT);
        }

        private int px(float dp) {
            return M3.px(activity, dp);
        }

        private TextView line(float sp, boolean medium) {
            TextView line = M3.text(activity, sp, 0, medium);
            line.setSingleLine(true);
            line.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(line, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            return line;
        }

        private Button button(int icon, String command) {
            Button button = new Button(activity, icon);
            button.setOnClickListener(view -> {
                if (shown == null) return;
                MusicPlayer.command(command != null ? command : shown.playing ? MusicPlayer.PAUSE : MusicPlayer.PLAY);
            });
            buttons.addView(button, new LayoutParams(px(BUTTON_DP), px(PICTURE_DP)));
            return button;
        }

        private void fold() {
            preferences(activity).edit().putBoolean(KEY_FOLDED, !folded).apply();
            ReportLog.i(TAG, folded ? "card unfolded" : "card folded");
            show();
        }

        private void open() {
            if (shown == MusicPlayer.Shown.NO_ACCESS) {
                allow(activity, () -> { });
                return;
            }
            opened++;
            MusicPlayer.openApp(activity);
        }

        /** What to show; views change only where something is new. */
        void set(MusicPlayer.Shown now, boolean fold, boolean isNight, AppLanguage.Language speaks) {
            if (drawn && now == shown && fold == folded && isNight == night && speaks == language) return;
            boolean colors = !drawn || isNight != night;
            drawn = true;
            shown = now;
            folded = fold;
            night = isNight;
            language = speaks;
            if (colors) {
                M3.Colors scheme = night ? M3.NIGHT : M3.DAY;
                box.setColor(night ? MapChip.Chip.NIGHT_FILL : MapChip.Chip.DAY_FILL);
                box.setStroke(Math.max(1, px(1)), night ? MapChip.Chip.NIGHT_LINE : MapChip.Chip.DAY_LINE);
                tile.setColor(night ? scheme.surface : scheme.container);
                title.setTextColor(night ? MapChip.Chip.NIGHT_TEXT : MapChip.Chip.DAY_TEXT);
                artist.setTextColor(night ? MapChip.Chip.NIGHT_UNIT : MapChip.Chip.DAY_UNIT);
                texts.setBackground(M3.ripple(scheme, null, px(12)));
                int text = night ? MapChip.Chip.NIGHT_TEXT : MapChip.Chip.DAY_TEXT;
                previous.color(text, 0, scheme);
                play.color(scheme.onSecondaryContainer, scheme.secondaryContainer, scheme);
                next.color(text, 0, scheme);
            }
            boolean asks = now == MusicPlayer.Shown.NO_ACCESS, waits = now == MusicPlayer.Shown.WAITING;
            String name = asks || waits ? getSettingsTitle(activity) : now.title;
            if (now.picture != null) picture.setImageBitmap(now.picture);
            else picture.setImageDrawable(new Icon(Icon.NOTE, px(ICON_DP), night ? MapChip.Chip.NIGHT_UNIT : MapChip.Chip.DAY_UNIT));
            picture.setBackground(now.cover ? null : tile);
            title.setText(name);
            String second = asks ? language.choose("Tap to allow it again", "แตะเพื่อให้สิทธิ์อีกครั้ง", "Toca para volver a permitirlo")
                    : waits ? language.choose("Play a song once to start", "เล่นเพลงหนึ่งครั้งเพื่อเริ่มใช้", "Reproduce una canción para empezar")
                    : now.song ? now.artist : now.starting ? language.choose("Starting…", "กำลังเปิดเพลง…", "Iniciando…")
                    : language.choose("Tap play to listen", "แตะปุ่มเล่นเพื่อฟังเพลง", "Toca reproducir para escuchar");
            // What to do is never cut short; an artist's name may be.
            artist.setSingleLine(now.song);
            if (!now.song) artist.setMaxLines(2);
            artist.setText(second);
            artist.setVisibility(second.isEmpty() ? GONE : VISIBLE);
            play.icon(now.playing ? Icon.PAUSE : Icon.PLAY);
            play.setEnabled(!now.starting);
            previous.setEnabled(now.previous);
            next.setEnabled(now.next);
            texts.setVisibility(folded ? GONE : VISIBLE);
            // Before the first song there is no app to open.
            texts.setClickable(!waits);
            int count = buttons(folded);
            buttons.setVisibility(count == 0 ? GONE : VISIBLE);
            previous.setVisibility(count == 3 ? VISIBLE : GONE);
            next.setVisibility(count == 3 ? VISIBLE : GONE);
            arrange();
            picture.setContentDescription(folded ? language.choose("Unfold the music card", "ขยายการ์ดเพลง", "Desplegar la tarjeta de música")
                    : language.choose("Fold the music card", "ย่อการ์ดเพลง", "Plegar la tarjeta de música"));
            texts.setContentDescription(asks || waits ? name + ", " + second : name + (now.artist.isEmpty() ? "" : ", " + now.artist)
                    + language.choose(". Opens the music app", " แตะเพื่อเปิดแอปเพลง", ". Abre la app de música"));
            play.setContentDescription(now.playing ? language.choose("Pause", "หยุดชั่วคราว", "Pausar") : language.choose("Play", "เล่น", "Reproducir"));
            previous.setContentDescription(language.choose("Previous song", "เพลงก่อนหน้า", "Canción anterior"));
            next.setContentDescription(language.choose("Next song", "เพลงถัดไป", "Canción siguiente"));
        }

        /** How many buttons it shows, [folded] or not. */
        private int buttons(boolean folded) {
            if (folded || shown == null || shown == MusicPlayer.Shown.NO_ACCESS || shown == MusicPlayer.Shown.WAITING) return 0;
            return shown.song ? 3 : 1;
        }

        /** At most [now] px wide: the text gives way, then the buttons go below it; [below]: they always do. */
        void limit(int now, boolean below) {
            if (now == most && below == twoRows) return;
            most = now;
            twoRows = below;
            arrange();
        }

        /** The width left for the text and the buttons beside the cover. */
        private int rest() {
            return most - px(PICTURE_DP) - 2 * px(PAD_DP);
        }

        /** Whether [count] buttons go below the text. */
        private boolean below(int count) {
            return count > 0 && (twoRows || rest() - count * px(BUTTON_DP) < px(MIN_TEXT_DP));
        }

        /** The text's width with [count] buttons. */
        private int textWidth(int count) {
            int row = count * px(BUTTON_DP), wide = px(count == 3 || twoRows ? TEXT_DP : WIDE_TEXT_DP);
            boolean below = below(count);
            int width = Math.max(px(MIN_TEXT_DP), Math.min(wide, below ? rest() : rest() - row));
            // Three buttons may need more than the text above them.
            return below ? Math.max(width, row - px(PICTURE_DP)) : width;
        }

        // The buttons keep their size: only the text's width and their row change.
        private void arrange() {
            int count = buttons(folded), width = textWidth(count);
            boolean below = below(count);
            if (width == textWidth && below == stacked) return;
            textWidth = width;
            stacked = below;
            setOrientation(below ? VERTICAL : HORIZONTAL);
            LayoutParams text = (LayoutParams) texts.getLayoutParams();
            text.width = width - px(GAP_DP);
            text.rightMargin = px(GAP_DP);
            texts.setLayoutParams(text);
            buttons.setLayoutParams(new LayoutParams(below ? LayoutParams.MATCH_PARENT : LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            for (Button button : new Button[]{previous, play, next}) {
                button.setLayoutParams(below ? new LayoutParams(0, px(PICTURE_DP), 1) : new LayoutParams(px(BUTTON_DP), px(PICTURE_DP)));
            }
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            super.onSizeChanged(width, height, oldWidth, oldHeight);
            // Folded, unfolded or with other rows: the trip bar on the same side starts elsewhere.
            if (height != oldHeight) post(TripProgressBar::pillMoved);
        }

        /** The width it takes with what it shows now, [folded] or whole, before its layout too. */
        int width(boolean folded) {
            int width = px(PICTURE_DP) + 2 * px(PAD_DP), count = buttons(folded);
            if (!folded) width += textWidth(count) + (below(count) ? 0 : count * px(BUTTON_DP));
            return width;
        }

        /** The height the same way. */
        int height(boolean folded) {
            return (below(buttons(folded)) ? 2 : 1) * px(PICTURE_DP) + 2 * px(PAD_DP);
        }

        int rows() {
            return stacked && !folded ? 2 : 1;
        }
    }

    /** One of the card's icons; its whole area takes the touch, a press shows on a disc in its middle. */
    private static final class Button extends ImageView {
        private int icon, color;

        Button(Context context, int icon) {
            super(context);
            this.icon = icon;
            setScaleType(ScaleType.CENTER);
        }

        void icon(int now) {
            if (icon == now) return;
            icon = now;
            draw();
        }

        /** The icon's color, and its disc's; 0 for no disc. */
        void color(int now, int disc, M3.Colors scheme) {
            color = now;
            int size = M3.px(getContext(), DISC_DP);
            setBackground(new RippleDrawable(ColorStateList.valueOf(M3.alpha(now, 0x33)), disc == 0 ? null : new Icon(Icon.DISC, size, disc),
                    new Icon(Icon.DISC, size, scheme.onSurface)));
            draw();
        }

        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setImageAlpha(enabled ? 0xFF : 0x61);
        }

        private void draw() {
            setImageDrawable(new Icon(icon, M3.px(getContext(), ICON_DP), color));
        }
    }

    /** The player's icons, drawn in a box of 24 in the middle of their bounds, with round corners. */
    private static final class Icon extends Drawable {
        static final int PLAY = 0, PAUSE = 1, NEXT = 2, PREVIOUS = 3, NOTE = 4, DISC = 5;
        /** The line around the shapes, with round joins, makes their corners. */
        private static final float BOX = 24, LINE = 1.8f;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int size;

        Icon(int kind, int size, int color) {
            this.size = size;
            paint.setColor(color);
            if (kind != DISC) {
                paint.setStyle(Paint.Style.FILL_AND_STROKE);
                paint.setStrokeWidth(LINE);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setStrokeCap(Paint.Cap.ROUND);
            }
            switch (kind) {
                case PLAY:
                    triangle(8.6f, 17.8f, 6, 18);
                    break;
                case PAUSE:
                    bar(6.2f, 5, 10.2f, 19);
                    bar(13.8f, 5, 17.8f, 19);
                    break;
                case NEXT:
                    triangle(6.1f, 13.9f, 6.8f, 17.2f);
                    bar(16.2f, 5.9f, 18.8f, 18.1f);
                    break;
                case PREVIOUS:
                    triangle(17.9f, 10.1f, 6.8f, 17.2f);
                    bar(5.2f, 5.9f, 7.8f, 18.1f);
                    break;
                case NOTE:
                    path.addCircle(9, 17, 3.2f - LINE / 2, Path.Direction.CW);
                    path.moveTo(11.3f, 17);
                    path.lineTo(11.3f, 5.4f);
                    bar(10.4f, 4.5f, 17.6f, 8);
                    break;
                default:
                    path.addCircle(BOX / 2, BOX / 2, BOX / 2, Path.Direction.CW);
            }
        }

        // From its flat side at [from] to its point at [to], between [top] and [bottom]; the line comes on top.
        private void triangle(float from, float to, float top, float bottom) {
            // Clockwise both ways: the other way the line would cut a gap into the fill.
            boolean right = to > from;
            path.moveTo(from, right ? top : bottom);
            path.lineTo(to, (top + bottom) / 2);
            path.lineTo(from, right ? bottom : top);
            path.close();
        }

        // Its edges with the line.
        private void bar(float left, float top, float right, float bottom) {
            float half = LINE / 2;
            path.addRect(left + half, top + half, right - half, bottom - half, Path.Direction.CW);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - size / 2f, getBounds().exactCenterY() - size / 2f);
            canvas.scale(size / BOX, size / BOX);
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // ---- Settings row ----

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Music card", "การ์ดเพลง", "Tarjeta de música");
    }

    /** Injection point: the row subtitle. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!SafeMode.on(context, SafeMode.MUSIC_CARD)) return offForNow(context, language);
        if (!chosen(context)) return off(language);
        if (Boolean.FALSE.equals(MusicPlayer.access())) return needsAccess(language);
        return language.choose("The song that plays, on the map", "เพลงที่กำลังเล่นบนแผนที่", "La canción que suena, en el mapa");
    }

    private static String offForNow(Context context, AppLanguage.Language language) {
        return language.choose("Off for now (back on in ", "ปิดชั่วคราว (เปิดคืนใน ", "Desactivado por ahora (se reactiva en ")
                + ReportPatch.reportPlace(context, language) + ")";
    }

    private static String off(AppLanguage.Language language) {
        return language.choose("Off", "ปิดอยู่", "Desactivado");
    }

    private static String needsAccess(AppLanguage.Language language) {
        return language.choose("Needs permission again", "ต้องให้สิทธิ์อีกครั้ง", "Necesita permiso de nuevo");
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        String[] subtitle = {getSettingsSummary(context)};
        return () -> {
            Activity activity = UiDensityPatch.findActivity(context);
            if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
            if (activity == null || activity.isFinishing()) {
                ReportLog.w(TAG, "no activity for the music card's settings: " + context);
                return;
            }
            new Settings(activity, container, subtitle).dialog.show();
        };
    }

    /** The row's dialog: the switch, the card's corner and rows, its music app, and what the card does. */
    private static final class Settings {
        final M3.Dialog dialog;
        private final Activity host;
        private final AppLanguage.Language language;
        private final M3.Colors colors;
        private final M3.Switch toggle;
        private final TextView status, player;
        private final LinearLayout places, styles, players;
        /** The list of music apps is being read or is open. */
        private boolean choosing;

        Settings(Activity host, View container, String[] subtitle) {
            this.host = host;
            language = UiDensityPatch.language(host);
            M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
            Context themed = builder.getContext();
            M3.Colors colors = builder.colors();

            LinearLayout row = new LinearLayout(themed);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(M3.px(themed, 64));
            row.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
            M3.selectable(row, colors);
            LinearLayout texts = new LinearLayout(themed);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = M3.text(themed, 18, colors.onSurface, false);
            title.setText(language.choose("Show the song on the map", "แสดงเพลงบนแผนที่", "Mostrar la canción en el mapa"));
            texts.addView(title);
            status = M3.text(themed, 14, colors.onSurfaceVariant, false);
            status.setLineSpacing(0, 1.2f);
            texts.addView(status);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            toggle = new M3.Switch(themed, colors);
            toggle.setClickable(false);
            toggle.setFocusable(false);
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(view -> {
                if (toggle.isChecked()) turn(host, false, this::update);
                else allow(host, this::update);
            });

            this.colors = colors;
            // Its corner, two away from Maps' cards and one on their side, and its rows; the default first.
            boolean right = MapChip.onRight();
            places = choice(themed, picked -> {
                preferences(host).edit().putBoolean(KEY_TOP, picked == 0).putBoolean(KEY_WITH_CARDS, picked == 2).apply();
                ReportLog.i(TAG, "corner chosen: " + corner(host));
            }, MapChip.cornerLabel(true, right, language), MapChip.cornerLabel(false, right, language), MapChip.cornerLabel(false, !right, language));
            styles = choice(themed, picked -> {
                preferences(host).edit().putBoolean(KEY_TWO_ROWS, picked == 0).apply();
                ReportLog.i(TAG, "rows chosen: " + (picked == 0 ? 2 : 1));
            }, language.choose("Two rows", "สองแถว", "Dos filas"), language.choose("One row", "แถวเดียว", "Una fila"));

            // The app the play button is for while nothing plays.
            players = new LinearLayout(themed);
            players.setGravity(Gravity.CENTER_VERTICAL);
            players.setMinimumHeight(M3.px(themed, 64));
            players.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
            M3.selectable(players, colors);
            TextView heading = M3.text(themed, 18, colors.onSurface, false);
            heading.setText(musicApp());
            player = M3.text(themed, 14, colors.onSurfaceVariant, false);
            LinearLayout app = new LinearLayout(themed);
            app.setOrientation(LinearLayout.VERTICAL);
            app.addView(heading);
            app.addView(player);
            players.addView(app, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            ImageView opens = new ImageView(themed);
            opens.setImageDrawable(new M3.Chevron(M3.px(themed, 24), colors.onSurfaceVariant, false));
            players.addView(opens);
            players.setOnClickListener(view -> chooseApp());

            String with = MapChip.cornerLabel(false, !right, language);
            if (!language.isThai() && !language.isSpanish()) with = with.toLowerCase(Locale.ROOT);
            TextView help = M3.text(themed, 14, colors.onSurfaceVariant, false);
            help.setLineSpacing(0, 1.2f);
            help.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
            help.setText(language.choose("Tap the picture to fold or unfold the card, and the song's name to open the music app. While nothing"
                            + " plays, such as after starting the car, the play button starts the music app chosen above."
                            + "\n\nThe card changes sides with Driver side. In the " + with + " corner, on the side of Maps' own cards, and in a"
                            + " launcher's frame, it moves to stay clear of them, and folds or hides while there is too little room.",
                    "แตะรูปเพื่อย่อหรือขยายการ์ด แตะชื่อเพลงเพื่อเปิดแอปเพลง ตอนยังไม่มีเพลงเล่น เช่นหลังสตาร์ทรถ ปุ่มเล่นจะเปิดเพลงในแอปเพลงที่เลือกไว้ด้านบน"
                            + "\n\nการ์ดสลับฝั่งเมื่อเปลี่ยนฝั่งพวงมาลัย ถ้าเลือก" + with + "ซึ่งอยู่ฝั่งเดียวกับการ์ดของ Maps หรือเมื่อ Maps อยู่ในกรอบของ launcher การ์ดเพลงจะเลื่อนหลบ และย่อหรือซ่อนเมื่อที่ว่างไม่พอ",
                    "Toca la imagen para plegar o desplegar la tarjeta, y el nombre de la canción para abrir la app de música. Si no"
                            + " suena nada, por ejemplo al arrancar el coche, el botón de reproducir inicia la app de música elegida arriba."
                            + "\n\nLa tarjeta cambia de lado con Lado del conductor. " + with + ", en el lado de las tarjetas de Maps, y en un marco del lanzador, se mueve para no"
                            + " quedar debajo de ellas, y se pliega o se oculta si no hay sitio."));

            LinearLayout content = new LinearLayout(themed);
            content.setOrientation(LinearLayout.VERTICAL);
            content.addView(row);
            content.addView(places);
            content.addView(styles);
            content.addView(players);
            content.addView(help);
            ScrollView scroll = new ScrollView(themed);
            scroll.addView(content);
            update();
            dialog = builder.setView(scroll)
                    .setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null)
                    .setOnDismissListener(closed -> {
                        // Maps keeps its Settings screen, so the row's subtitle is changed in place.
                        String now = getSettingsSummary(host);
                        View name = PositionArrow.findText(container != null ? container : host.getWindow().getDecorView(), getSettingsTitle(host));
                        TextView below = ZoomButtons.subtitleBeside(name, subtitle[0]);
                        if (below == null) return;
                        below.setText(now);
                        subtitle[0] = now;
                    })
                    .create();
        }

        private void update() {
            boolean can = SafeMode.on(host, SafeMode.MUSIC_CARD) && installed;
            boolean on = chosen(host) && !Boolean.FALSE.equals(MusicPlayer.access());
            toggle.setChecked(on);
            toggle.setEnabled(can);
            ((View) toggle.getParent()).setEnabled(can);
            if (!can) status.setText(offForNow(host, language));
            else if (on) status.setText(language.choose("While Maps is full screen or in a launcher's frame",
                    "เมื่อ Maps เต็มจอหรืออยู่ในกรอบของ launcher", "Con Maps a pantalla completa o en un marco del lanzador"));
            else status.setText(chosen(host) ? needsAccess(language) : off(language));
            // The choices only while the card can show, the rows only where one row fits.
            places.setVisibility(can && on ? View.VISIBLE : View.GONE);
            DisplayMetrics real = new DisplayMetrics();
            host.getWindowManager().getDefaultDisplay().getRealMetrics(real);
            styles.setVisibility(can && on && oneRowFits(host, real.widthPixels) ? View.VISIBLE : View.GONE);
            mark(places, withCards(host) ? 2 : atTop(host) ? 0 : 1);
            mark(styles, twoRows(host) ? 0 : 1);
            players.setVisibility(can && on ? View.VISIBLE : View.GONE);
            String chosen = MusicPlayer.chosenApp(host);
            player.setText(chosen != null ? MusicPlayer.name(host, chosen) : lastPlayed());
        }

        private String musicApp() {
            return language.choose("Music app", "แอปเพลง", "App de música");
        }

        private String lastPlayed() {
            return language.choose("The one that played last", "แอปที่เล่นล่าสุด", "La última que sonó");
        }

        // The car's music apps are read off the main thread: their names come from each app.
        private void chooseApp() {
            if (choosing) return;
            choosing = true;
            Context app = host.getApplicationContext();
            Utils.runOnBackgroundThread(() -> {
                Map<String, String> apps;
                try {
                    apps = MusicPlayer.apps(app);
                } catch (RuntimeException error) {
                    ReportLog.w(TAG, "music apps not read", error);
                    main.post(() -> choosing = false);
                    return;
                }
                main.post(() -> {
                    if (dialog.isShowing() && !host.isFinishing() && !host.isDestroyed()) chooseApp(apps);
                    else choosing = false;
                });
            });
        }

        private void chooseApp(Map<String, String> apps) {
            List<String> ids = new ArrayList<>(apps.keySet()), names = new ArrayList<>(apps.values());
            ids.add(0, null);
            names.add(0, lastPlayed());
            int current = Math.max(0, ids.indexOf(MusicPlayer.chosenApp(host)));
            new M3.Builder(host)
                    .setTitle(musicApp())
                    .setMessage(language.choose("While nothing plays, the card's play button starts this app, also when it is closed.",
                            "ตอนไม่มีเพลงเล่น ปุ่มเล่นบนการ์ดจะเปิดเพลงในแอปนี้ แม้แอปจะปิดอยู่",
                            "Si no suena nada, el botón de reproducir de la tarjeta inicia esta app, aunque esté cerrada."))
                    .setSingleChoiceItems(names.toArray(new String[0]), current, (chooser, which) -> {
                        chooser.dismiss();
                        if (which == current) return;
                        MusicPlayer.choose(host.getApplicationContext(), ids.get(which));
                        update();
                        ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
                    })
                    .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                    .setOnDismissListener(chooser -> choosing = false)
                    .show();
        }

        // A segment for each of [names]; [choose] saves the one that was tapped.
        private LinearLayout choice(Context themed, IntConsumer choose, String... names) {
            LinearLayout row = new LinearLayout(themed);
            row.setPadding(M3.px(themed, 24), 0, M3.px(themed, 24), M3.px(themed, 8));
            for (int i = 0; i < names.length; i++) {
                int picked = i;
                TextView segment = M3.text(themed, 15, colors.onSurface, false);
                segment.setGravity(Gravity.CENTER);
                segment.setMinHeight(M3.px(themed, 48));
                segment.setPadding(M3.px(themed, 8), M3.px(themed, 4), M3.px(themed, 8), M3.px(themed, 4));
                segment.setText(names[i]);
                segment.setOnClickListener(view -> {
                    if (view.isSelected()) return;
                    choose.accept(picked);
                    changed();
                    update();
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
                params.setMargins(i == 0 ? 0 : -Math.max(1, M3.px(themed, 1)), M3.px(themed, 4), 0, M3.px(themed, 4));
                row.addView(segment, params);
            }
            return row;
        }

        private void mark(LinearLayout row, int chosen) {
            int count = row.getChildCount();
            for (int i = 0; i < count; i++) M3.segment((TextView) row.getChildAt(i), colors, i == chosen, i == 0, i == count - 1);
        }
    }

    // Main thread.
    private static void turn(Activity host, boolean on, Runnable done) {
        preferences(host).edit().putBoolean(KEY_ON, on).apply();
        ReportLog.i(TAG, "music card turned " + (on ? "on" : "off"));
        stop("switched off");
        if (on) start();
        ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
        done.run();
    }

    // Main thread: on at once when Android gives the sessions, else the owner gives the access first.
    private static void allow(Activity host, Runnable done) {
        Context app = host.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            boolean allowed = MusicPlayer.allowed(app), carAdb = !allowed && CarAdb.portOpen();
            main.post(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                if (allowed) turn(host, true, done);
                else ask(host, carAdb, done);
            });
        });
    }

    /** The command that gives the access; no Android screen offers it for a service that is switched off. */
    private static String command(Context context) {
        return "cmd notification allow_listener " + MusicPlayer.component(context).flattenToString();
    }

    private static void ask(Activity host, boolean carAdb, Runnable done) {
        AppLanguage.Language language = UiDensityPatch.language(host);
        boolean on = chosen(host);
        Context app = host.getApplicationContext();
        String command = command(host), adbCommand = "adb shell " + command;
        String why = language.choose("Maps first needs permission to see what plays. Android calls it notification access. Maps uses it for this card"
                        + " only and does not read your notifications.",
                "Maps ต้องได้สิทธิ์ดูเพลงที่กำลังเล่นก่อน Android เรียกสิทธิ์นี้ว่า การเข้าถึงการแจ้งเตือน Maps ใช้กับการ์ดเพลงเท่านั้น และไม่อ่านการแจ้งเตือนของคุณ",
                "Maps necesita primero permiso para ver qué suena. Android lo llama acceso a las notificaciones. Maps lo usa solo"
                        + " para esta tarjeta y no lee tus notificaciones.");
        ReportLog.i(TAG, "asking for the access, the car's ADB " + (carAdb ? "answers" : "is closed"));
        try {
            M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
            if (carAdb) {
                builder.setMessage(why + language.choose("\n\nTap Do it now. When Android asks \"Allow USB debugging?\", tick \"Always allow\" and tap Allow.",
                                "\n\nกด ทำให้เลย เมื่อ Android ถามเรื่องการแก้ไขข้อบกพร่องผ่าน USB ให้ติ๊ก อนุญาตเสมอ แล้วกด อนุญาต",
                                "\n\nToca Hacerlo ahora. Cuando Android pregunte \"¿Permitir depuración USB?\", marca \"Permitir siempre\" y toca Permitir."))
                        .setPositiveButton(language.choose("Do it now", "ทำให้เลย", "Hacerlo ahora"), (dialog, which) -> CarAdb.run(host, new CarAdb.Job("music access",
                                command, adbCommand, () -> MusicPlayer.allowed(app), getSettingsTitle(host),
                                language.choose("Done. The music card is on.", "เรียบร้อย การ์ดเพลงเปิดแล้ว", "Hecho. La tarjeta de música está activada."),
                                language.choose("Maps does not have the permission yet.", "Maps ยังไม่ได้สิทธิ์ดูเพลง", "Maps aún no tiene el permiso."),
                                language.choose("To retry, turn the music card on in Settings", "เปิดการ์ดเพลงใน Settings เพื่อลองใหม่",
                                        "Para reintentar, activa la tarjeta de música en Ajustes")), null, attempt -> {
                            asked = attempt;
                            if (attempt.done) turn(host, true, done);
                            else ReportBuilder.saveSnapshot(app, true);
                        }));
                if (!on) builder.setNegativeButton(language.choose("Later", "ไว้ทีหลัง", "Más tarde"), null);
            } else {
                builder.setMessage(why + language.choose("\n\nRun this once over ADB, then turn the switch on again:\n",
                                "\n\nสั่งครั้งเดียวผ่าน ADB แล้วเปิดสวิตช์นี้อีกครั้ง:\n",
                                "\n\nEjecuta esto una vez por ADB y vuelve a activar el interruptor:\n") + adbCommand)
                        .setPositiveButton(language.choose("OK", "ตกลง", "Aceptar"), null);
            }
            // The card was on and lost its access.
            if (on) builder.setNegativeButton(language.choose("Turn the card off", "ปิดการ์ดเพลง", "Desactivar la tarjeta"), (dialog, which) -> turn(host, false, done));
            builder.show();
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "the access was not asked for", error);
        }
    }

    /** The chosen corner, for the log and the report. */
    private static String corner(Context context) {
        return withCards(context) ? "bottom, with Maps' cards" : atTop(context) ? "top" : "bottom";
    }

    /** For the problem report (main process). No song names. */
    static JSONObject report(Context context) throws JSONException {
        String reason = hidden, where = position, how = layer, back = cameBack;
        CarAdb.Attempt attempt = asked;
        JSONObject json = new JSONObject()
                .put("on", chosen(context))
                .put("installed", installed)
                .put("shown", shownNow)
                .put("hidden", reason != null ? reason : JSONObject.NULL)
                .put("shows", shows)
                .put("folded", folded(context))
                .put("folded_for_room", tight)
                .put("rows", rows)
                .put("two_rows_chosen", twoRows(context))
                .put("corner", corner(context))
                .put("layer", how != null ? how : JSONObject.NULL)
                .put("position", where != null ? where : JSONObject.NULL)
                .put("app_opened", opened)
                .put("back_in_front", back != null ? back : JSONObject.NULL)
                .put("asked", attempt == null ? JSONObject.NULL : new JSONObject()
                        .put("result", attempt.result)
                        .put("auth", attempt.auth)
                        .put("reconnects", attempt.reconnects)
                        .put("output", attempt.output.length() <= 200 ? attempt.output : attempt.output.substring(0, 200)));
        MusicPlayer.report(json, context);
        return json;
    }
}
