package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What plays on the car, for the music card ({@link MusicCard}): Android's media sessions, which music apps open for the
 * steering wheel's buttons, and the commands back to them.
 * <p>
 * Asking for the sessions needs Android's notification access, which {@link MusicAccess} holds. All of it runs on one
 * background thread and only while the card can show: a song or a state comes by the session's own callback, nothing is
 * polled. The card gets finished values. A song's name goes to the screen only, never into the log or the report.
 * <p>
 * While nothing plays, as after the car started, the card is for one app: the one the owner chose, else the one that
 * played last. Its play button starts that app when it is closed ({@link Start}). A paused song that another app keeps
 * open does not take the card; one that was heard a moment ago does ({@link #KEEP_MS}).
 */
final class MusicPlayer {
    private static final String TAG = MusicCard.TAG;
    /** The app that played last; the one the owner chose, absent for the last; those that played since the card is there. */
    private static final String KEY_APP = "app", KEY_CHOSEN = "chosen_app", KEY_HEARD = "heard_apps";
    static final String PLAY = "play", PAUSE = "pause", NEXT = "next", PREVIOUS = "previous";
    private static final long STEP_MS = 500, KEY_UP_MS = 50;
    /** The longest an app may say "paused" between two songs, seen on the Dolphin for 1.0 s, while the card keeps its pause button. */
    private static final long SKIP_MS = 2500;
    /** How long the card stays with another app after it paused, to go on there. */
    private static final long KEEP_MS = 10 * 60_000;
    /** Sessions followed at once, more than any car should have. */
    private static final int MAX_SESSIONS = 8, MAX_TEXT = 200;
    private static final String[] PICTURES = {MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_ART,
            MediaMetadata.METADATA_KEY_DISPLAY_ICON};
    /** Pictures an app gives only as a link: not loaded, the card shows the app's icon. */
    private static final String[] PICTURE_LINKS = {MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_ART_URI,
            MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI};

    /** What the card shows; made on the reading thread, never changed after. */
    static final class Shown {
        /** A song is open in [app]; else [app] is the chosen one or the one that played last, with its name as the title. */
        final boolean song;
        /** The play button is starting [app]. */
        final boolean starting;
        final String app, title, artist;
        /** The cover, else the app's icon; null for neither. */
        final Bitmap picture;
        /** [picture] is the song's cover. */
        final boolean cover;
        final boolean playing, next, previous;
        /** The access is missing: the card asks for it. */
        static final Shown NO_ACCESS = new Shown(false, false, "", "", "", null, false, false, false, false);
        /** No app has had a song open since the card was turned on: the card says what to do. */
        static final Shown WAITING = new Shown(false, false, "", "", "", null, false, false, false, false);

        Shown(boolean song, boolean starting, String app, String title, String artist, Bitmap picture, boolean cover,
              boolean playing, boolean next, boolean previous) {
            this.song = song;
            this.starting = starting;
            this.app = app;
            this.title = title;
            this.artist = artist;
            this.picture = picture;
            this.cover = cover;
            this.playing = playing;
            this.next = next;
            this.previous = previous;
        }

        boolean same(Shown other) {
            // The two without an app differ only in what the card says.
            if (this == NO_ACCESS || this == WAITING || other == NO_ACCESS || other == WAITING) return this == other;
            return other != null && song == other.song && starting == other.starting && playing == other.playing && next == other.next
                    && previous == other.previous && picture == other.picture && app.equals(other.app) && title.equals(other.title)
                    && artist.equals(other.artist);
        }
    }

    /**
     * From the play button to music, for an app without an open song: what to do at each look. Plain Java, no Android
     * calls. BYD keeps an app closed that another app calls, unless the owner allowed its automatic start, and says
     * nothing; so only music that plays counts. The app gets "play" at once and again every few seconds, since one that
     * has just started ignores it. When nothing answers its screen is opened, which BYD allows.
     */
    static final class Start {
        static final int WAIT = 0, SEND_PLAY = 1, OPEN = 2, PLAYS = 3, GAVE_UP = 4;
        static final long PLAY_EVERY_MS = 2500, OPEN_MS = 4000, OPEN_ANSWERED_MS = 9000, GIVE_UP_MS = 30_000, BACK_MS = 15_000;
        final long since;
        /** Whether a closed app may be called. From Android 12 on that can end the app with an error: its screen instead. */
        final boolean calls;
        int sent;
        private long lastTry, openedAt;

        Start(long since, boolean calls) {
            this.since = since;
            this.calls = calls;
        }

        /** [answers]: the app has a session, so it runs; [loads]: it gets a song ready. */
        int next(long now, boolean answers, boolean loads, boolean playing) {
            if (playing) return PLAYS;
            long passed = now - since;
            if (passed >= GIVE_UP_MS) return GAVE_UP;
            if (openedAt == 0 && passed >= (answers ? OPEN_ANSWERED_MS : calls ? OPEN_MS : 0)) {
                openedAt = lastTry = now;
                return OPEN;
            }
            if (loads || !answers && !calls || sent > 0 && now - lastTry < PLAY_EVERY_MS) return WAIT;
            lastTry = now;
            sent++;
            return SEND_PLAY;
        }

        /** Music soon after its screen came is the start's; later the owner is at home there. */
        boolean back(long now) {
            return openedAt != 0 && now - openedAt <= BACK_MS;
        }
    }

    /**
     * From next or previous in a song that plays to the song after it. Apps say "paused" in between, or have no song for a
     * moment: the card goes on as if it played. Over with the new song's start, a tap on pause, or the time. Plain Java.
     */
    static final class Skip {
        final String app;
        private final long until;
        private boolean paused;

        Skip(String app, long now) {
            this.app = app;
            until = now + SKIP_MS;
        }

        /** Whether it still goes on, with the app's state now. */
        boolean goesOn(long now, boolean playing) {
            if (now >= until || playing && paused) return false;
            if (!playing) paused = true;
            return true;
        }
    }

    /** One app's session; its fields belong to the reading thread, where Android calls it back. */
    private static final class Session extends MediaController.Callback {
        final MediaController controller;
        final String app;
        PlaybackState state;
        MediaMetadata metadata;
        /** The metadata [picture] was made from, and its song. */
        private MediaMetadata pictured;
        private String picturedTitle = "";
        private Bitmap picture;
        String pictureKind = "none";

        Session(MediaController controller) {
            this.controller = controller;
            app = controller.getPackageName();
        }

        @Override
        public void onPlaybackStateChanged(PlaybackState now) {
            guarded(() -> heard(this));
            state = now;
            guarded(MusicPlayer::update);
        }

        @Override
        public void onMetadataChanged(MediaMetadata now) {
            guarded(() -> heard(this));
            metadata = now;
            guarded(MusicPlayer::update);
        }

        @Override
        public void onSessionDestroyed() {
            guarded(() -> heard(this));
            sessions.values().remove(this);
            guarded(MusicPlayer::update);
        }

        /** The song and its place: the same as long as a paused song stays paused. */
        String mark() {
            return (state != null ? state.getPosition() : 0) + " " + title();
        }

        String title() {
            return text(metadata, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        }

        String artist() {
            return text(metadata, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                    MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        }

        // The cover at the card's size. Apps often send a song first without its cover: the one before stays while the
        // title is the same.
        Bitmap picture() {
            if (metadata == pictured) return picture;
            pictured = metadata;
            String title = title();
            Bitmap made = null;
            String kind = "none";
            for (String key : PICTURES) {
                Bitmap from = metadata != null ? metadata.getBitmap(key) : null;
                if (from == null) continue;
                made = cover(from, pictureSize);
                kind = key.substring(key.lastIndexOf('.') + 1).toLowerCase(java.util.Locale.ROOT);
                if (made != null) break;
            }
            if (made == null) {
                for (String key : PICTURE_LINKS) if (metadata != null && metadata.getString(key) != null) kind = "link";
            }
            if (made != null || !title.equals(picturedTitle)) {
                picture = made;
                pictureKind = kind;
            }
            picturedTitle = title;
            return picture;
        }
    }

    /** An app's name and icon, for the card. */
    private static final class Label {
        final String app, name;
        final Bitmap icon;

        Label(String app, String name, Bitmap icon) {
            this.app = app;
            this.name = name;
            this.icon = icon;
        }
    }

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final MediaSessionManager.OnActiveSessionsChangedListener CHANGED = now -> guarded(() -> follow(now));
    private static Handler thread;

    // The reading thread.
    private static Context context;
    private static int pictureSize;
    private static MediaSessionManager manager;
    /** The card wants songs; [open]: Android's callbacks are registered (also while a start goes on behind the app's screen). */
    private static boolean wanted, open;
    /** In Android's order, the app that played last first. */
    private static Map<MediaSession.Token, Session> sessions = new LinkedHashMap<>();
    private static Label label;
    private static Start start;
    private static String startApp;
    private static Skip skip;
    /** Each app's last moment of play while the card followed it, or while Maps was away. */
    private static final Map<String, Long> heard = new HashMap<>();
    /** The sessions' marks when the card stopped following them, at [leftAt]; only until it follows them again, else null. */
    private static Map<MediaSession.Token, String> left;
    private static long leftAt;
    private static final Runnable EXPIRED = () -> guarded(MusicPlayer::update);

    /** For the card, main thread; null for nothing to show. */
    private static volatile Shown shown;
    /** Whether Android gives the sessions: null before the first look. */
    private static volatile Boolean access;
    // For the report.
    private static volatile String state = "", startResult, startWay, problem;
    private static volatile long startTook;
    private static volatile int starts, startsSent, commands;
    private static volatile boolean startOpened;
    private static volatile JSONArray found = new JSONArray();

    private MusicPlayer() {
    }

    static Shown shown() {
        return shown;
    }

    static Boolean access() {
        return access;
    }

    /** The one that gets Android's notification access. */
    static ComponentName component(Context context) {
        return new ComponentName(context, MusicAccess.class);
    }

    /** Whether Android lets Maps ask for the sessions now. Not on the main thread. */
    static boolean allowed(Context context) {
        try {
            context.getSystemService(MediaSessionManager.class).getActiveSessions(component(context));
            access = true;
        } catch (Throwable refused) {
            access = false;
        }
        return Boolean.TRUE.equals(access);
    }

    /** From the card, main thread: songs from now on, covers [size] px wide. Again after the access was given. */
    static void begin(Context app, int size) {
        post(() -> {
            context = app;
            pictureSize = size;
            wanted = true;
            if (!open) open();
        });
    }

    /** From the card, main thread: no songs until the next {@link #begin}. A start goes on to its end. */
    static void end() {
        if (thread == null) return;
        post(() -> {
            wanted = false;
            if (start == null) close();
        });
    }

    /** From the card's buttons, main thread. "play" without an open song starts the card's own app. */
    static void command(String what) {
        post(() -> {
            if (!open) return;
            commands++;
            // Between two songs the buttons stay with the app that was skipped, whatever it says of its song.
            Session skips = skips(), session = skips != null ? skips : song();
            if (session == null) {
                if (PLAY.equals(what)) start();
                return;
            }
            MediaController.TransportControls controls = session.controller.getTransportControls();
            boolean skipped = skips != null, played = plays(session.state) || skipped;
            skip = null;
            if (played && (NEXT.equals(what) || PREVIOUS.equals(what))) {
                skip = new Skip(session.app, SystemClock.elapsedRealtime());
                // A little later: this clock and the one of the delay round apart.
                thread().postDelayed(() -> guarded(MusicPlayer::update), SKIP_MS + 50);
            }
            switch (what) {
                case PLAY: controls.play(); break;
                case PAUSE: controls.pause(); break;
                case NEXT: controls.skipToNext(); break;
                default: controls.skipToPrevious();
            }
            ReportLog.i(TAG, what + " sent to " + session.app);
            // Paused between two songs: the app may have nothing new to say, so the card shows its state now.
            if (skipped && skip == null) update();
        });
    }

    /** From a tap on the song's name, main thread: the app's screen for the song, else its launcher entry. */
    static void openApp(Activity activity) {
        post(() -> {
            Shown now = shown;
            if (now == null || now.app.isEmpty()) return;
            Session session = song();
            PendingIntent screen = session != null ? session.controller.getSessionActivity() : null;
            main.post(() -> {
                try {
                    if (screen != null) {
                        // From Android 14 on an app must say that it opens another one's screen.
                        ActivityOptions options = ActivityOptions.makeBasic();
                        if (Build.VERSION.SDK_INT >= 34) {
                            options.setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
                        }
                        screen.send(activity, 0, null, null, null, null, options.toBundle());
                        ReportLog.i(TAG, now.app + " opened from the card");
                        return;
                    }
                } catch (Throwable error) {
                    ReportLog.w(TAG, now.app + "'s own screen not opened, its launcher entry instead", error);
                }
                if (launch(activity, now.app)) ReportLog.i(TAG, now.app + " opened from the card (launcher entry)");
            });
        });
    }

    private static boolean launch(Context from, String app) {
        try {
            Intent entry = from.getPackageManager().getLaunchIntentForPackage(app);
            if (entry == null) {
                note(app + " has no launcher entry", null);
                return false;
            }
            from.startActivity(entry.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            return true;
        } catch (Throwable error) {
            note(app + " not opened", error);
            return false;
        }
    }

    // ---- The reading thread ----

    private static synchronized Handler thread() {
        if (thread == null) {
            HandlerThread reading = new HandlerThread("MorpheMusic", Process.THREAD_PRIORITY_BACKGROUND);
            reading.start();
            thread = new Handler(reading.getLooper());
        }
        return thread;
    }

    private static void post(Runnable work) {
        thread().post(() -> guarded(work));
    }

    private static void guarded(Runnable work) {
        try {
            work.run();
        } catch (Throwable error) {
            note("music card failed", error);
        }
    }

    private static void note(String what, Throwable error) {
        problem = what + (error != null ? ": " + error.getClass().getSimpleName() : "");
        if (error != null) ReportLog.w(TAG, what, error);
        else ReportLog.w(TAG, what);
    }

    private static void open() {
        manager = context.getSystemService(MediaSessionManager.class);
        if (manager == null) {
            note("no media sessions on this system", null);
            return;
        }
        try {
            manager.addOnActiveSessionsChangedListener(CHANGED, component(context), thread());
            open = true;
            look();
            left = null;
        } catch (SecurityException refused) {
            noAccess();
        }
    }

    private static void close() {
        if (open) {
            open = false;
            manager.removeOnActiveSessionsChangedListener(CHANGED);
            thread().removeCallbacks(EXPIRED);
            left = new HashMap<>();
            leftAt = SystemClock.elapsedRealtime();
            for (Map.Entry<MediaSession.Token, Session> one : sessions.entrySet()) {
                Session session = one.getValue();
                session.controller.unregisterCallback(session);
                heard(session);
                // Found paused later, one that plays now has played on, wherever it says it is: a radio is always at 0.
                left.put(one.getKey(), is(session, PlaybackState.STATE_PLAYING) ? "" : session.mark());
            }
            sessions = new LinkedHashMap<>();
        }
        skip = null;
        publish(null);
    }

    // The access was never given, or Android dropped it.
    private static void noAccess() {
        boolean lost = !Boolean.FALSE.equals(access);
        access = false;
        if (start != null) finish("no_access");
        close();
        publish(Shown.NO_ACCESS);
        if (!lost) return;
        ReportLog.w(TAG, "Android gives no media sessions: the access is missing");
        ReportBuilder.saveSnapshot(context, true);
    }

    private static void look() {
        List<MediaController> now = manager.getActiveSessions(component(context));
        access = true;
        follow(now);
    }

    private static void follow(List<MediaController> now) {
        if (!open) return;
        Map<MediaSession.Token, Session> before = sessions, after = new LinkedHashMap<>();
        if (now != null) {
            for (MediaController controller : now) {
                MediaSession.Token token = controller.getSessionToken();
                if (after.size() >= MAX_SESSIONS || after.containsKey(token) || context.getPackageName().equals(controller.getPackageName())) continue;
                Session session = before.remove(token);
                if (session == null) {
                    session = new Session(controller);
                    controller.registerCallback(session, thread());
                    session.state = controller.getPlaybackState();
                    session.metadata = controller.getMetadata();
                    // Paused, but not as the card left it: it played while Maps was away. A session that is new says
                    // nothing: apps bring an old song back paused when they start.
                    String was = left != null ? left.get(token) : null;
                    if (was != null && is(session, PlaybackState.STATE_PAUSED) && !session.title().isEmpty() && !session.mark().equals(was)) {
                        long at = session.state.getLastPositionUpdateTime(), present = SystemClock.elapsedRealtime();
                        // Without a time of its own: Android has the last one first.
                        heard.put(session.app, at > leftAt && at <= present ? at : present - after.size());
                    }
                }
                after.put(token, session);
            }
        }
        for (Session gone : before.values()) {
            gone.controller.unregisterCallback(gone);
            heard(gone);
        }
        sessions = after;
        update();
    }

    private static boolean plays(PlaybackState state) {
        if (state == null) return false;
        switch (state.getState()) {
            case PlaybackState.STATE_PLAYING:
            case PlaybackState.STATE_BUFFERING:
            case PlaybackState.STATE_CONNECTING:
            case PlaybackState.STATE_FAST_FORWARDING:
            case PlaybackState.STATE_REWINDING:
            case PlaybackState.STATE_SKIPPING_TO_NEXT:
            case PlaybackState.STATE_SKIPPING_TO_PREVIOUS:
            case PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM:
                return true;
            default:
                return false;
        }
    }

    // Plays up to now. One that only loads a song may bring back an old one.
    private static void heard(Session session) {
        if (is(session, PlaybackState.STATE_PLAYING) && !session.title().isEmpty()) heard.put(session.app, SystemClock.elapsedRealtime());
    }

    private static long heardAt(String app) {
        Long at = heard.get(app);
        return at != null ? at : 0;
    }

    // The session the card shows: the first that plays a song. Else a paused one: of another app when that was heard within
    // KEEP_MS and after the card's own app, else of the card's own. BYD's own player keeps a session without a song.
    private static Session song() {
        String home = home();
        long now = SystemClock.elapsedRealtime();
        Session own = null, other = null;
        for (Session session : sessions.values()) {
            if (session.title().isEmpty()) continue;
            if (plays(session.state)) return session;
            if (!is(session, PlaybackState.STATE_PAUSED)) continue;
            if (home == null || session.app.equals(home)) {
                if (own == null) own = session;
            } else if (heard.containsKey(session.app) && now - heardAt(session.app) < KEEP_MS && heardAt(session.app) > heardAt(home)
                    && (other == null || heardAt(session.app) > heardAt(other.app))) other = session;
        }
        return other != null ? other : own;
    }

    // The session between two of its songs now, else null: its new song plays, the time is over, it is gone or another app
    // plays.
    private static Session skips() {
        if (skip == null) return null;
        Session own = null, plays = song();
        for (Session one : sessions.values()) {
            if (one.app.equals(skip.app) && (own == null || own.title().isEmpty() && !one.title().isEmpty())) own = one;
        }
        boolean other = plays != null && plays(plays.state) && !plays.app.equals(skip.app);
        if (own != null && !other && skip.goesOn(SystemClock.elapsedRealtime(), plays(own.state) && !own.title().isEmpty())) return own;
        skip = null;
        return null;
    }

    private static boolean is(Session session, int state) {
        return session != null && session.state != null && session.state.getState() == state;
    }

    private static void update() {
        if (!open) return;
        Session skips = skips(), session = skips != null ? skips : song();
        for (Session one : sessions.values()) heard(one);
        thread().removeCallbacks(EXPIRED);
        // No song for a moment: what the card shows stays.
        if (skips != null && (skips.title().isEmpty() || skips.state == null)) return;
        Shown now;
        if (session != null) {
            boolean plays = plays(session.state) || skips != null;
            // Paused: it may have played while Maps was away.
            String last = lastApp();
            if (is(session, PlaybackState.STATE_PLAYING) || skips != null || last == null || !plays && heardAt(session.app) > heardAt(last)) {
                remember(session.app);
            }
            if (!plays && !session.app.equals(home())) {
                thread().postDelayed(EXPIRED, Math.max(0, heardAt(session.app) + KEEP_MS - SystemClock.elapsedRealtime()) + 50);
            }
            long can = session.state.getActions();
            Bitmap picture = session.picture();
            boolean cover = picture != null;
            if (!cover) {
                Label of = label(session.app);
                picture = of != null ? of.icon : null;
            }
            now = new Shown(true, false, session.app, session.title(), session.artist(), picture, cover, plays,
                    can == 0 || (can & PlaybackState.ACTION_SKIP_TO_NEXT) != 0,
                    can == 0 || (can & PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0);
        } else {
            String app = home();
            Label of = app != null ? label(app) : null;
            now = of != null ? new Shown(false, start != null, app, of.name, "", of.icon, false, false, false, false) : Shown.WAITING;
        }
        remember();
        publish(now);
    }

    // The sessions for the report, without their songs.
    private static void remember() {
        JSONArray all = new JSONArray();
        try {
            for (Session session : sessions.values()) {
                all.put(new JSONObject()
                        .put("app", session.app)
                        .put("state", session.state != null ? session.state.getState() : JSONObject.NULL)
                        .put("actions", session.state != null ? session.state.getActions() : JSONObject.NULL)
                        .put("title", !session.title().isEmpty())
                        .put("artist", !session.artist().isEmpty())
                        .put("picture", session.pictureKind));
            }
        } catch (JSONException error) {
            return;
        }
        found = all;
    }

    private static void publish(Shown now) {
        Shown before = shown;
        if (now == null ? before == null : now.same(before)) return;
        shown = now;
        String text = now == null ? "none" : now == Shown.NO_ACCESS ? "no access" : now == Shown.WAITING ? "no app yet" : now.song ? now.app + (now.playing ? " plays" : " paused")
                : now.app + (now.starting ? " starting" : " without a song");
        if (!text.equals(state)) {
            state = text;
            ReportLog.i(TAG, "music: " + text);
        }
        main.post(MusicCard::changed);
    }

    private static SharedPreferences preferences() {
        return context.getSharedPreferences(MusicCard.PREFERENCES, Context.MODE_PRIVATE);
    }

    private static String lastApp() {
        return preferences().getString(KEY_APP, null);
    }

    private static void remember(String app) {
        String last = lastApp();
        if (app.equals(last)) return;
        Set<String> all = new HashSet<>(preferences().getStringSet(KEY_HEARD, new HashSet<>()));
        all.add(app);
        if (last != null) all.add(last);
        preferences().edit().putString(KEY_APP, app).putStringSet(KEY_HEARD, all).apply();
    }

    private static String chosenApp() {
        return chosenApp(context);
    }

    /** The app the owner chose, while the car has it; else null: the one that played last. */
    static String chosenApp(Context context) {
        String app = context.getSharedPreferences(MusicCard.PREFERENCES, Context.MODE_PRIVATE).getString(KEY_CHOSEN, null);
        return app != null && has(context, app) ? app : null;
    }

    // The card's own app: null before the first song, and when it is gone.
    private static String home() {
        String app = chosenApp();
        if (app != null) return app;
        app = lastApp();
        return app != null && has(context, app) ? app : null;
    }

    private static boolean has(Context context, String app) {
        try {
            return context.getPackageManager().getApplicationInfo(app, 0).enabled;
        } catch (PackageManager.NameNotFoundException gone) {
            return false;
        }
    }

    /** From Settings, main thread: [app] is the card's own from now on; null for the one that played last. */
    static void choose(Context from, String app) {
        from.getSharedPreferences(MusicCard.PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY_CHOSEN, app).apply();
        ReportLog.i(TAG, "music app chosen: " + (app != null ? app : "the last"));
        post(() -> {
            // A paused song of another app makes room at once.
            heard.clear();
            if (start != null) finish("another_app_chosen");
            else update();
        });
    }

    /** An app's name for the owner; null when the car does not have it. */
    static String name(Context context, String app) {
        try {
            PackageManager packages = context.getPackageManager();
            ApplicationInfo info = packages.getApplicationInfo(app, 0);
            return info.enabled ? cut(String.valueOf(packages.getApplicationLabel(info))) : null;
        } catch (PackageManager.NameNotFoundException gone) {
            return null;
        }
    }

    /**
     * The apps to choose from, package to name: those that played on the card first, then every app with a screen that
     * takes Android's play button or opens its music to other apps. Not on the main thread.
     */
    static Map<String, String> apps(Context context) {
        PackageManager packages = context.getPackageManager();
        SharedPreferences preferences = context.getSharedPreferences(MusicCard.PREFERENCES, Context.MODE_PRIVATE);
        Set<String> played = new HashSet<>(preferences.getStringSet(KEY_HEARD, new HashSet<>())), able = new LinkedHashSet<>();
        for (String one : new String[]{preferences.getString(KEY_APP, null), preferences.getString(KEY_CHOSEN, null)}) if (one != null) played.add(one);
        for (ResolveInfo one : packages.queryBroadcastReceivers(new Intent(Intent.ACTION_MEDIA_BUTTON), 0)) {
            if (one.activityInfo != null) able.add(one.activityInfo.packageName);
        }
        for (ResolveInfo one : packages.queryIntentServices(new Intent("android.media.browse.MediaBrowserService"), 0)) {
            if (one.serviceInfo != null) able.add(one.serviceInfo.packageName);
        }
        able.removeAll(played);
        Map<String, String> all = new LinkedHashMap<>();
        for (Set<String> group : Arrays.asList(played, able)) {
            List<String[]> named = new ArrayList<>();
            for (String app : group) {
                if (app.equals(context.getPackageName()) || packages.getLaunchIntentForPackage(app) == null) continue;
                String name = name(context, app);
                if (name != null) named.add(new String[]{app, name});
            }
            Collator order = Collator.getInstance();
            named.sort((one, two) -> order.compare(one[1], two[1]));
            for (String[] one : named) all.put(one[0], one[1]);
        }
        return all;
    }

    /** The app's name and icon; null when it is gone. */
    private static Label label(String app) {
        if (label != null && label.app.equals(app)) return label;
        try {
            PackageManager packages = context.getPackageManager();
            ApplicationInfo info = packages.getApplicationInfo(app, 0);
            Bitmap icon = null;
            try {
                icon = icon(packages.getApplicationIcon(info), pictureSize);
            } catch (Throwable error) {
                ReportLog.w(TAG, app + "'s icon not drawn", error);
            }
            label = new Label(app, cut(String.valueOf(packages.getApplicationLabel(info))), icon);
            return label;
        } catch (PackageManager.NameNotFoundException gone) {
            return null;
        }
    }

    private static String text(MediaMetadata metadata, String... keys) {
        if (metadata == null) return "";
        for (String key : keys) {
            CharSequence value = metadata.getText(key);
            String text = value != null ? value.toString().trim() : "";
            if (!text.isEmpty()) return cut(text);
        }
        return "";
    }

    private static String cut(String text) {
        return text.length() <= MAX_TEXT ? text : text.substring(0, MAX_TEXT);
    }

    /** [from] filling a square of [size] px with round corners. */
    private static Bitmap cover(Bitmap from, int size) {
        // A bitmap in graphics memory cannot be drawn here.
        Bitmap source = from.getConfig() == Bitmap.Config.HARDWARE ? from.copy(Bitmap.Config.ARGB_8888, false) : from;
        if (source == null || size <= 0) return null;
        // By halves first: one large step down looks grainy.
        while (source.getWidth() >= 2 * size && source.getHeight() >= 2 * size) {
            source = Bitmap.createScaledBitmap(source, source.getWidth() / 2, source.getHeight() / 2, true);
        }
        float width = source.getWidth(), height = source.getHeight(), scale = Math.max(size / width, size / height);
        Matrix place = new Matrix();
        place.setScale(scale, scale);
        place.postTranslate((size - width * scale) / 2, (size - height * scale) / 2);
        BitmapShader shader = new BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        shader.setLocalMatrix(place);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setShader(shader);
        Bitmap made = square(size);
        float radius = size * MusicCard.PICTURE_RADIUS;
        new Canvas(made).drawRoundRect(0, 0, size, size, radius, radius, paint);
        return made;
    }

    // Drawn pixel for pixel: Maps' screen has another density than the car's.
    private static Bitmap square(int size) {
        Bitmap made = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        made.setDensity(Bitmap.DENSITY_NONE);
        return made;
    }

    /** An app's icon in the cover's place, smaller: the card puts it on a tile. */
    private static Bitmap icon(Drawable from, int size) {
        if (from == null || size <= 0) return null;
        Bitmap made = square(size);
        int inset = size / 6;
        from.setBounds(inset, inset, size - inset, size - inset);
        from.draw(new Canvas(made));
        return made;
    }

    // ---- Starting the card's own app ----

    private static void start() {
        String app = home();
        if (start != null || app == null) return;
        start = new Start(SystemClock.elapsedRealtime(), Build.VERSION.SDK_INT < Build.VERSION_CODES.S);
        startApp = app;
        starts++;
        startsSent = 0;
        startResult = null;
        startWay = null;
        startOpened = false;
        ReportLog.i(TAG, "starting " + app);
        update();
        step();
    }

    private static void step() {
        if (start == null) return;
        try {
            if (goOn(start)) thread().postDelayed(() -> guarded(MusicPlayer::step), STEP_MS);
        } catch (Throwable error) {
            // Ended, so the play button works again.
            note("start failed", error);
            if (start != null) finish("failed");
        }
    }

    // One look at the app that starts; false when the start is over.
    private static boolean goOn(Start going) {
        try {
            // Asked again: a session that comes and goes quickly may not reach the callback in time.
            look();
        } catch (SecurityException refused) {
            noAccess();
            return false;
        }
        Session own = null;
        for (Session session : sessions.values()) if (own == null && session.app.equals(startApp)) own = session;
        boolean plays = is(own, PlaybackState.STATE_PLAYING) || is(song(), PlaybackState.STATE_PLAYING);
        switch (going.next(SystemClock.elapsedRealtime(), own != null, own != null && plays(own.state), plays)) {
            case Start.PLAYS:
                finish("plays");
                return false;
            case Start.GAVE_UP:
                finish("gave_up");
                main.post(MusicPlayer::sayGaveUp);
                return false;
            case Start.OPEN:
                if (!wanted) {
                    // The owner went on to something else: no screen over it.
                    finish("left");
                    return false;
                }
                startOpened = launch(context, startApp);
                ReportLog.i(TAG, startApp + (own != null ? " does not play" : " does not answer") + ", its screen " + (startOpened ? "opened" : "not opened"));
                break;
            case Start.SEND_PLAY:
                startsSent = going.sent;
                String way = sendPlay(own, going);
                if (startWay == null) startWay = way;
                ReportLog.i(TAG, "play sent to " + startApp + " (" + way + ")");
                break;
            default:
        }
        return true;
    }

    private static void finish(String result) {
        long now = SystemClock.elapsedRealtime();
        startTook = now - start.since;
        startResult = result;
        boolean back = startOpened && "plays".equals(result) && start.back(now);
        start = null;
        ReportLog.i(TAG, "start of " + startApp + ": " + result + " after " + startTook + " ms");
        update();
        // The owner pressed play on the map: back to it from the app's screen.
        if (back) main.postDelayed(MusicCard::comeBack, STEP_MS);
        if (!wanted) close();
        ReportBuilder.saveSnapshot(context, true);
    }

    // "play" to the app's session and to its button receiver in turn: a session without a song may do nothing with it,
    // while the receiver starts the app's service, which plays its last queue.
    private static String sendPlay(Session session, Start going) {
        ComponentName receiver = going.calls && (session == null || going.sent % 2 == 0) ? buttonReceiver(startApp) : null;
        if (receiver != null) {
            sendKey(receiver, KeyEvent.ACTION_DOWN);
            thread().postDelayed(() -> guarded(() -> sendKey(receiver, KeyEvent.ACTION_UP)), KEY_UP_MS);
            return "button";
        }
        if (session == null) return "nothing to send it to";
        session.controller.getTransportControls().play();
        return "session";
    }

    private static ComponentName buttonReceiver(String app) {
        List<ResolveInfo> receivers = context.getPackageManager()
                .queryBroadcastReceivers(new Intent(Intent.ACTION_MEDIA_BUTTON).setPackage(app), 0);
        for (ResolveInfo receiver : receivers) {
            if (receiver.activityInfo != null) return new ComponentName(receiver.activityInfo.packageName, receiver.activityInfo.name);
        }
        return null;
    }

    // To the app by name: BYD's system sends a media key of ours to the app that has the sound now.
    private static void sendKey(ComponentName receiver, int action) {
        long now = SystemClock.uptimeMillis();
        context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_BUTTON).setComponent(receiver)
                .addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES | Intent.FLAG_RECEIVER_FOREGROUND)
                .putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(now, now, action, KeyEvent.KEYCODE_MEDIA_PLAY, 0)));
    }

    private static void sayGaveUp() {
        try {
            Context app = context;
            Toast.makeText(app, UiDensityPatch.language(app).choose("The music did not start. Open the music app and press play there.",
                    "เพลงยังไม่เล่น เปิดแอปเพลงแล้วกดเล่นเอง",
                    "La música no ha empezado. Abre la app de música y pulsa reproducir allí."), Toast.LENGTH_LONG).show();
        } catch (Throwable error) {
            ReportLog.w(TAG, "start's result not shown", error);
        }
    }

    /** For the problem report (main process): apps and states, no songs. */
    static void report(JSONObject into, Context app) throws JSONException {
        String result = startResult, way = startWay, trouble = problem;
        String last = app.getSharedPreferences(MusicCard.PREFERENCES, Context.MODE_PRIVATE).getString(KEY_APP, null);
        String chosen = app.getSharedPreferences(MusicCard.PREFERENCES, Context.MODE_PRIVATE).getString(KEY_CHOSEN, null);
        into.put("access", access != null ? access : JSONObject.NULL)
                .put("last_app", last != null ? last : JSONObject.NULL)
                .put("chosen_app", chosen != null ? chosen : JSONObject.NULL)
                .put("sessions", found)
                .put("commands", commands)
                .put("starts", starts)
                .put("last_start", starts == 0 ? JSONObject.NULL : new JSONObject()
                        .put("result", result != null ? result : "going_on")
                        .put("first_way", way != null ? way : JSONObject.NULL)
                        .put("screen_opened", startOpened)
                        .put("play_sent", startsSent)
                        .put("took_ms", result != null ? startTook : JSONObject.NULL))
                .put("problem", trouble != null ? trouble : JSONObject.NULL);
    }
}
