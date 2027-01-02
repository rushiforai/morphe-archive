package app.spotifybyd.extension.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentCallbacks;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import app.spotifybyd.extension.SpotifyPlayer;
import app.spotifybyd.extension.livecard.SpotifyLyrics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * "Music widgets": YouTube Music's and Spotify's home screen widgets in the look of the BYD Destroyer apps' widgets.
 * <p>
 * Runs in the music app's own process. While at least one widget is placed it stays connected to the app's own player
 * ([Player]), draws each widget for the size the launcher gives it ([Layouts]) and passes taps on to the player. A
 * widget is sent only when its picture changed; the progress is a small picture of its own, sent every second while a
 * song plays and the screen is on.
 * <p>
 * Logcat tag: {@code BydMusicWidgets}.
 */
public final class MusicWidgets {
    static final String TAG = "BydMusicWidgets";
    private static final String CONNECT_AS = "com.waze";
    private static final String[] WIDGETS = {"SongStrip", "Player", "BigCover", "TallCover", "SongAndKeys", "LyricsAndKeys",
            "KaraokeBar", "UpNext", "PlayerAndUpNext", "QuickPicks", "Dashboard"};
    /** A widget's picture has at most this many pixels; a larger widget's is drawn a little coarser. */
    private static final float MOST_PIXELS = 1_600_000;
    private static final int MOST_PICKS = 60;
    private static final long TICK_MS = 1_000, DRAW_SOON_MS = 40, AGAIN_MS = 60_000;

    private static volatile MusicWidgets instance;
    private static volatile String self;
    static volatile boolean spotify;
    /** Spotify's player service; null in YouTube Music. */
    static volatile String spotifyService;

    /** A widget on the home screen, and what was sent for it last. */
    private static final class Placed {
        final int id;
        final String kind;
        long mark, barMark;
        RectF bar;
        boolean times, lyrics, dark;
        float width, scale;
        Look look;
        /** Its colours when day and night change, where Android can change them by itself; or null. */
        Look other;

        Placed(int id, String kind) {
            this.id = id;
            this.kind = kind;
        }
    }

    final Context context;
    /** Everything below happens on this thread. */
    final Handler work;
    private final AppWidgetManager manager;
    private final PowerManager power;
    private final Player player;
    private final Images images;
    private final Saved saved;
    private final Lyrics lyrics = new Lyrics(this::redraw);
    private final LauncherLook launcher = new LauncherLook();
    private final Map<Integer, Placed> placed = new HashMap<>();
    private volatile boolean active;
    private boolean begun;
    private int layout, zoneLayout, root, ground, picture, barPlace, bar, zones, zonePlace, zone;
    private int lastLine = -2;
    private String[] lastLines;

    private final Runnable draw = this::draw;
    private final Runnable tick = this::tick;
    /** The launcher's colours and covers that couldn't be loaded, again; nothing is sent when all is the same. */
    private final Runnable again = this::drawAgain;

    private MusicWidgets(Context context) {
        this.context = context;
        HandlerThread thread = new HandlerThread("BydMusicWidgets", Process.THREAD_PRIORITY_DEFAULT);
        thread.start();
        work = new Handler(thread.getLooper());
        manager = AppWidgetManager.getInstance(context);
        power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        images = new Images(context, this::redraw);
        saved = new Saved(context);
        player = new Player(context, work, saved, this::redraw);
    }

    /** With the app's process (main thread). */
    static void start(Context context) {
        if (instance != null || context == null) return;
        self = context.getPackageName();
        spotifyService = SpotifyPlayer.service(context);
        spotify = spotifyService != null;
        MusicWidgets w = new MusicWidgets(context);
        w.player.now.appName = spotify ? "Spotify" : "YouTube Music";
        instance = w;
        // Only after the app itself has started: this runs before its Application.onCreate(), and Morphe's classes, which
        // the lyrics come from, break for good (and YouTube Music with them) when they are touched before that.
        new Handler(Looper.getMainLooper()).post(() -> w.work.post(w::begin));
    }

    /**
     * Injection point: YouTube Music's player allowlist also lets in YouTube Music itself (these widgets). [caller]'s
     * toString() is the calling package's name.
     */
    public static boolean allowCaller(Object caller) {
        try {
            return caller != null && self != null && self.equals(caller.toString());
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Injection point (Spotify): the start of onGetRoot (package, user id). Spotify gives no player root to itself, so
     * these widgets ask as Waze, an app on its list.
     */
    public static String callerName(String name, int uid) {
        return uid == Process.myUid() ? CONNECT_AS : name;
    }

    /**
     * Injection point (Spotify): the start of Spotify's player caller check (user id, package). True for Spotify itself
     * (these widgets).
     */
    public static boolean trusted(int uid, String name) {
        return uid == Process.myUid();
    }

    /** Injection point (Spotify 8.9): the same, asked after Spotify's caller check said no. */
    public static boolean trustedCaller(String name, int uid) {
        return trusted(uid, name);
    }

    /**
     * The name Spotify sends commands under (SpotifyCommandCaller): {@value #CONNECT_AS} for these widgets while active.
     */
    public static String commandName(String name, int uid) {
        MusicWidgets w = instance;
        return spotify && w != null && w.active && uid == Process.myUid() ? CONNECT_AS : name;
    }

    /** {@link #commandName(String, int)} for a package name Android reported (no user id to check). */
    public static String commandName(String name) {
        MusicWidgets w = instance;
        return spotify && w != null && w.active && self != null && self.equals(name) ? CONNECT_AS : name;
    }

    /** A widget was added, resized, removed, or asks to be drawn again. */
    static void changed(Context context, boolean fresh) {
        start(context.getApplicationContext());
        MusicWidgets w = instance;
        if (w == null) return;
        w.work.post(() -> {
            if (!w.begun) return;   // begin() finds and draws them all
            w.find();
            w.launcher.forget();   // a new widget may be on BYD Destroyer Launcher
            if (fresh) for (Placed p : w.placed.values()) p.mark = 0;
            w.draw();
        });
    }

    static void tapped(Context context, String action, String value) {
        start(context.getApplicationContext());
        MusicWidgets w = instance;
        if (w != null) w.work.post(() -> w.player.tap(action, value));
    }

    /** Whether the home page is worth reading (always: a widget may be added later, and it is small work). */
    static boolean wantsPicks() {
        return instance != null;
    }

    /** The home page's covers; [more]: from a further part of the page. */
    static void picks(List<Now.Item> found, boolean more) {
        MusicWidgets w = instance;
        if (w == null) return;
        w.work.post(() -> {
            List<Now.Item> items = found;
            if (more) {
                items = new ArrayList<>(w.player.now.picks);
                for (Now.Item i : found) {
                    boolean known = false;
                    for (Now.Item k : items) known |= java.util.Objects.equals(i.video, k.video) && java.util.Objects.equals(i.list, k.list);
                    if (!known && items.size() < MOST_PICKS) items.add(i);
                }
            }
            w.saved.picks(items);
            w.player.now.picks = items;
            w.redraw();
        });
    }

    // ---- On the work thread ----

    private void begin() {
        try {
            String folder = "byd-widgets/google_sans_";
            Card.regular = Typeface.createFromAsset(context.getAssets(), folder + "400.ttf");
            Card.medium = Typeface.createFromAsset(context.getAssets(), folder + "500.ttf");
            Card.bold = Typeface.createFromAsset(context.getAssets(), folder + "700.ttf");
        } catch (Throwable t) {
            Log.w(TAG, "The widgets' font is missing", t);
        }
        layout = id("byd_widget", "layout");
        zoneLayout = id("byd_widget_zone", "layout");
        root = id("byd_widget", "id");
        ground = id("byd_widget_ground", "id");
        picture = id("byd_widget_picture", "id");
        barPlace = id("byd_widget_bar_place", "id");
        bar = id("byd_widget_bar", "id");
        zones = id("byd_widget_zones", "id");
        zonePlace = id("byd_widget_zone_place", "id");
        zone = id("byd_widget_zone", "id");
        if (layout == 0 || zoneLayout == 0) Log.e(TAG, "The widgets' layout is missing");
        saved.load(player.now);
        begun = true;
        find();
        draw();
    }

    private int id(String name, String type) {
        Resources r = context.getResources();
        int found = r.getIdentifier(name, type, context.getPackageName());
        if (found == 0) {
            try {
                found = r.getIdentifier(name, type, r.getResourcePackageName(context.getApplicationInfo().icon));
            } catch (Throwable ignored) {
            }
        }
        return found;
    }

    /** Which widgets are on the home screen now. */
    private void find() {
        Map<Integer, Placed> now = new HashMap<>();
        for (String kind : WIDGETS) {
            try {
                int[] ids = manager.getAppWidgetIds(new ComponentName(context, MusicWidget.class.getName() + "$" + kind));
                if (ids != null) for (int id : ids) {
                    Placed p = placed.get(id);
                    now.put(id, p != null ? p : new Placed(id, kind));
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not find the widgets", t);
            }
        }
        placed.clear();
        placed.putAll(now);
        if (!placed.isEmpty() && !active) activate();
        else if (placed.isEmpty() && active) deactivate();
    }

    private void activate() {
        active = true;
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(LauncherLook.CHANGED);
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(events, filter, null, work, Context.RECEIVER_EXPORTED);
        else context.registerReceiver(events, filter, null, work);
        context.registerComponentCallbacks(configuration);
        if (spotify) {
            try {
                SpotifyLyrics.start();
            } catch (Throwable t) {
                Log.w(TAG, "Could not start Spotify lyrics", t);
            }
        }
        player.connect();
        Log.i(TAG, placed.size() + " widgets on the home screen");
    }

    private void deactivate() {
        active = false;
        work.removeCallbacks(tick);
        work.removeCallbacks(again);
        context.unregisterReceiver(events);
        context.unregisterComponentCallbacks(configuration);
        player.disconnect();
    }

    private final BroadcastReceiver events = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent intent) {
            if (LauncherLook.CHANGED.equals(intent.getAction())) launcher.forget();
            if (!Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) redraw();
        }
    };

    /** Day or night, and the screen's direction. */
    private final ComponentCallbacks configuration = new ComponentCallbacks() {
        @Override
        public void onConfigurationChanged(Configuration c) {
            redraw();
        }

        @Override
        public void onLowMemory() {
        }
    };

    /** Soon, once for several changes (any thread). */
    private void redraw() {
        work.removeCallbacks(draw);
        work.postDelayed(draw, DRAW_SOON_MS);
    }

    private void draw() {
        work.removeCallbacks(draw);
        if (!active) return;
        boolean lit = power.isInteractive();
        player.now.position = player.position();
        player.findCover(images);
        long next = -1;
        if (anyLyrics()) next = readLyrics();
        for (Placed p : new ArrayList<>(placed.values())) {
            // With the screen off nothing is sent, except to a widget that shows nothing yet.
            if (!lit && p.mark != 0) continue;
            try {
                draw(p);
            } catch (Throwable t) {
                Log.w(TAG, "Could not draw " + p.kind, t);
            }
        }
        again(next);
        work.removeCallbacks(again);
        if (lit) work.postDelayed(again, launcher.shares() ? LauncherLook.KEEP_MS : AGAIN_MS);
    }

    private void drawAgain() {
        player.check();
        draw();
    }

    private boolean anyLyrics() {
        for (Placed p : placed.values()) {
            if (p.lyrics || p.kind.equals("LyricsAndKeys") || p.kind.equals("KaraokeBar")) return true;
        }
        return false;
    }

    private long readLyrics() {
        long next = lyrics.read(player.now, player.extras(), spotify);
        lastLine = player.now.line;
        lastLines = player.now.lines;
        return next;
    }

    /** The next second, or sooner when a line of the lyrics starts before that. */
    private void again(long nextLine) {
        work.removeCallbacks(tick);
        if (!active || !player.now.playing || !power.isInteractive()) return;
        boolean needed = false;
        for (Placed p : placed.values()) needed |= p.bar != null || p.lyrics;
        if (needed) work.postDelayed(tick, nextLine >= 0 ? Math.max(60, Math.min(TICK_MS, nextLine + 15)) : TICK_MS);
    }

    private void tick() {
        if (!active || !power.isInteractive()) return;
        Now now = player.now;
        now.position = player.position();
        long next = -1;
        if (anyLyrics()) {
            int line = lastLine;
            String[] lines = lastLines;
            String note = now.lyricsNote;
            next = readLyrics();
            if (line != now.line || lines != now.lines || !java.util.Objects.equals(note, now.lyricsNote)) {
                draw();
                return;
            }
        }
        for (Placed p : placed.values()) {
            if (p.bar == null || p.look == null) continue;
            long mark = Card.barMark(now, p.bar, p.scale, p.times);
            if (mark == p.barMark) continue;
            p.barMark = mark;
            try {
                RemoteViews v = new RemoteViews(context.getPackageName(), layout);
                show(v, bar, Card.barPicture(now, p.bar, p.scale, p.times, p.look),
                        p.other == null ? null : Card.barPicture(now, p.bar, p.scale, p.times, p.other), p.dark);
                manager.partiallyUpdateAppWidget(p.id, v);
            } catch (Throwable t) {
                Log.w(TAG, "Could not send the progress", t);
            }
        }
        again(next);
    }

    private void draw(Placed p) {
        Bundle o = manager.getAppWidgetOptions(p.id);
        Configuration c = Resources.getSystem().getConfiguration();
        boolean upright = c.orientation == Configuration.ORIENTATION_PORTRAIT;
        float width = o == null ? 0 : o.getInt(upright ? AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH);
        float height = o == null ? 0 : o.getInt(upright ? AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT);
        if (width < 40 || height < 40) {
            // The launcher doesn't say: the size it was made for.
            android.appwidget.AppWidgetProviderInfo info = manager.getAppWidgetInfo(p.id);
            float density = context.getResources().getDisplayMetrics().density;
            width = info == null ? 370 : info.minWidth / density;
            height = info == null ? 200 : info.minHeight / density;
        }
        float density = Resources.getSystem().getDisplayMetrics().density;
        float scale = (float) Math.min(density, Math.sqrt(MOST_PIXELS / (width * height)));
        boolean dark = (c.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Look look = launcher.of(context, p.id, dark);
        Card card = Layouts.draw(p.kind, width, height, scale, look, player.now, images);
        // Android 11 and newer freeze the app while no music plays, so from Android 12 on it gets both pictures and
        // changes them itself when day and night change.
        Look other = Build.VERSION.SDK_INT >= 31 ? launcher.of(context, p.id, !dark) : null;
        long mark = other == null ? card.mark : card.mark * 31 + other.hash();
        if (mark == p.mark) return;

        RemoteViews v = new RemoteViews(context.getPackageName(), layout);
        if (other == null) v.setInt(ground, "setColorFilter", look.frame);
        else v.setColorInt(ground, "setColorFilter", dark ? other.frame : look.frame, dark ? look.frame : other.frame);
        show(v, picture, card.picture, other == null ? null : Layouts.draw(p.kind, width, height, scale, other, player.now, images).picture, dark);
        int w = Math.round(width * density), h = Math.round(height * density);
        if (card.bar == null) {
            v.setViewVisibility(barPlace, View.GONE);
        } else {
            v.setViewVisibility(barPlace, View.VISIBLE);
            pad(v, barPlace, card.bar, density, w, h);
            show(v, bar, Card.barPicture(player.now, card.bar, scale, card.times, look),
                    other == null ? null : Card.barPicture(player.now, card.bar, scale, card.times, other), dark);
        }
        v.removeAllViews(zones);
        for (Card.Zone z : card.zones) {
            if (z.action.equals(Layouts.OPEN)) {
                v.setOnClickPendingIntent(root, open());
                continue;
            }
            RemoteViews one = new RemoteViews(context.getPackageName(), zoneLayout);
            pad(one, zonePlace, z.at, density, w, h);
            one.setContentDescription(zone, z.label);
            one.setOnClickPendingIntent(zone, tap(z.action, z.value));
            v.addView(zones, one);
        }
        manager.updateAppWidget(p.id, v);
        p.mark = mark;
        p.bar = card.bar;
        p.times = card.times;
        p.lyrics = card.usesLyrics;
        p.scale = scale;
        p.look = look;
        p.other = other;
        p.dark = dark;
        p.barMark = card.bar == null ? 0 : Card.barMark(player.now, card.bar, scale, card.times);
    }

    /** [other]: the same by night when it is day now, and the other way round; or null. */
    private static void show(RemoteViews v, int view, Bitmap now, Bitmap other, boolean dark) {
        if (other == null) {
            v.setImageViewBitmap(view, now);
        } else {
            Icon a = Icon.createWithBitmap(now), b = Icon.createWithBitmap(other);
            v.setIcon(view, "setImageIcon", dark ? b : a, dark ? a : b);
        }
    }

    private static void pad(RemoteViews v, int view, RectF at, float density, int width, int height) {
        v.setViewPadding(view, Math.round(at.left * density), Math.round(at.top * density),
                Math.max(0, width - Math.round(at.right * density)), Math.max(0, height - Math.round(at.bottom * density)));
    }

    private static int flags() {
        return PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
    }

    private PendingIntent tap(String action, String value) {
        Intent i = new Intent(context, WidgetTap.class);
        i.setData(new Uri.Builder().scheme("bydwidget").authority(action).appendQueryParameter("value", value == null ? "" : value).build());
        i.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        return PendingIntent.getBroadcast(context, 0, i, flags());
    }

    private PendingIntent open() {
        Intent i = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (i == null) i = new Intent(Intent.ACTION_MAIN).setPackage(context.getPackageName());
        return PendingIntent.getActivity(context, 0, i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags());
    }

    static long now() {
        return SystemClock.elapsedRealtime();
    }
}
