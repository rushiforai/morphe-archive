package app.ayham.extension.music.automix;

import app.ayham.extension.music.addons.AddonPrep;
import app.ayham.extension.music.addons.AddonSettings;
import app.ayham.extension.music.features.Features;
import app.ayham.extension.music.features.MusicVideoType;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.Locale;

import app.ayham.extension.music.features.PlayerTap;

/**
 * Automix, the YT Music Extension's (upstream web's AutoDJ) on the phone: the playing song and the
 * one the queue plays next are analysed, the mix between them is planned afresh every tick until
 * it is near (the loop mix when both have instrumental bars to loop, else the blend or filter mix of
 * Automix v2), and our own decks play it. A song too short, a repeat-one,
 * or a pair the planner can only crossfade is left to Morphe's crossfade (none when it is off).
 */
public final class Automix {
    static final String TAG = "AyhamAutomix";
    private static final String JAM = "app.morphe.extension.music.patches.jam.YouTubeMusicBridge";
    private static final String MORPHE_CROSSFADE = "app.morphe.extension.music.patches.CrossfadePatch";
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final long TICK_MS = 250;
    /** The mix is built this long before its takeover. */
    private static final double TAIL_LEAD = 14;
    /**
     * The earliest a mix may start, from the playhead: the takeover's lead and 2.5 s for the engine to get
     * the incoming player onto YT's clock. Per platform (the PC: 4.5 s); docs/phone-vs-spec.md.
     */
    private static final double EARLIEST_LEAD = Mix.HAND_LEAD + 2.5;

    private static Context app;
    private static boolean started;

    private Automix() {
    }

    public static Context context() {
        return app;
    }

    // ---------------------------------------------------------------------------------------------
    // Settings (Morphe's settings screen, its morphe_prefs file)

    static final String KEY_ENABLED = "ayham_automix_enabled",
            KEY_BARS = "ayham_automix_bars",
            KEY_APPLE = "ayham_automix_apple_analysis";

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
    }

    static boolean enabled() {
        return app != null && prefs(app).getBoolean(KEY_ENABLED, true);
    }

    /** apple-analysis.md rule 1: "Use Apple Music's analysis", on by default; off, every song goes through our models. */
    static boolean appleAnalysis() {
        return app != null && prefs(app).getBoolean(KEY_APPLE, true);
    }

    static Planner.Settings settings() {
        SharedPreferences p = prefs(app);
        Planner.Settings s = new Planner.Settings();
        String bars = p.getString(KEY_BARS, "auto");
        try {
            s.bars = "auto".equals(bars) ? 0 : Integer.parseInt(bars);
        } catch (NumberFormatException e) {
            s.bars = 8;
        }
        return s;
    }

    // ---------------------------------------------------------------------------------------------
    // Hooks

    /** Injection point (through Features): MusicActivity.onCreate. */
    public static void onActivityCreate(Activity activity) {
        app = activity.getApplicationContext();
        if (started) return;
        started = true;
        if (enabled()) {
            // the saved mixes and their parts are read before the first tick asks for them on the main thread
            Thread warm = new Thread(() -> {
                overrides();
                MixParts.warm(app);
            }, "Automix-warm");
            warm.start();
        }
        main.postDelayed(Automix::tick, 2000);
        AddonDirect.start(app);
        SungLyrics.setDefaultOrder(app);
        Log.i(TAG, "automix ready (" + (enabled() ? "on" : "off") + ")");
    }

    /** Injection point: the start of YT's ExoPlayer.setVolume(float). */
    public static float gate(Object player, float volume) {
        return Engine.gate(player, volume);
    }
    /** Injection point (through Features): Morphe's crossfade has a new player. True when a mix takes it. */
    public static boolean onIncomingPlayerReady(Object player) {
        Engine e = engine;
        return e != null && e.running() && e.onIncoming(player);
    }

    /** Injection point: Morphe's CrossfadePatch.holdPauseForFade (2.5.0): true = no pause fade now. */
    public static boolean mixRunning() {
        Engine e = engine;
        return e != null && e.running();
    }

    /** Injection point: Morphe's CrossfadePatch.seekCrossfadeBlocker (2.5.0): why a seek gets no crossfade, or null. */
    public static String seekCrossfadeBlocker() {
        return mixRunning() ? "automix mix running" : null;
    }

    /** Injection point: Morphe's CrossfadePatch.onPauseVideo (a pause, or the first step of a skip). */
    public static void onPauseVideo() {
        AddonDirect.onPause();
        Engine e = engine;
        if (e == null || !e.running()) return;
        // our own "next" pauses too, 10-50 ms before the stop, and the next song's load can: a pause
        // between our Next and the new song isn't the listener's (spec playback.md, the queue during
        // a mix, rule 3). The listener's stops the mix at once in every phase (rule 5): a tap on the
        // play button to pause, or YT's session reading paused (but for a slow load's own: loadsPause) for
        // PAUSED_READS checks in a row. Watched past the grace, plus YT's ~1 s lag after a tap.
        final long since = SystemClock.elapsedRealtime() - askedAt, from = SystemClock.elapsedRealtime();
        main.post(new Runnable() {
            int reads;

            @Override
            public void run() {
                if (engine != e || !e.running()) return;
                boolean loads = e.nextLoads();
                reads = Features.ytSessionPaused() && !loadsPause(since, loads) ? reads + 1 : 0;
                if (listenersPause(since, loads, Features.ytTapPaused(), reads)) {
                    e.stopNow("paused");
                    return;
                }
                if (SystemClock.elapsedRealtime() - from < Math.max(0, NEXT_GRACE_MS - since) + 1500) main.postDelayed(this, PAUSE_CHECK_MS);
            }
        });
    }

    /** Injection point: the system hands YT a pause (or stop) from the notification, a headset or the car. */
    public static void onSessionPause() {
        pausedWhileLoading(false);
    }

    /** Injection point: a media key on its way to YT's session. */
    public static void onSessionKey(android.content.Intent i) {
        try {
            android.view.KeyEvent k = i == null ? null : i.getParcelableExtra(android.content.Intent.EXTRA_KEY_EVENT);
            if (k == null || k.getAction() != android.view.KeyEvent.ACTION_DOWN || k.getRepeatCount() > 0) return;
            owed.pressed();
            int c = k.getKeyCode();
            if (pauseKey(c)) pausedWhileLoading(c == android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || c == android.view.KeyEvent.KEYCODE_HEADSETHOOK);
        } catch (Throwable t) {
            Log.w(TAG, "media key not read", t);
        }
    }

    /** The keys that pause a song that is heard. */
    static boolean pauseKey(int code) {
        return code == android.view.KeyEvent.KEYCODE_MEDIA_PAUSE || code == android.view.KeyEvent.KEYCODE_MEDIA_STOP
                || code == android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || code == android.view.KeyEvent.KEYCODE_HEADSETHOOK;
    }

    /**
     * The listener's pause while the next song loads and our copy of it is heard (rule 3): YT takes it (the
     * song stays paused once loaded) but shows it nowhere. [toggle]: a tap on the play button or a play/pause
     * key, which YT, paused in its own eyes, takes as play: it is told to pause.
     */
    static void pausedWhileLoading(boolean toggle) {
        Engine e = engine;
        if (e == null || !e.running() || !e.nextLoads()) return;
        main.post(() -> {
            if (engine != e || !e.running()) return;
            e.stopNow("paused while the next song loads");
            Context c = context();
            // (after YT's own handling of the key, which waits for a double press: that one is Next)
            if (toggle && c != null) {
                int mine = owed.owe();
                main.postDelayed(() -> {
                    if (owed.due(mine)) ytControls(c, t -> t.pause());
                }, 500);
            }
        });
    }

    /** The pause YT is told after a play/pause key; another key before it (a double press, Next) takes it back. */
    static final class PauseOwed {
        private int last, open;

        synchronized int owe() {
            return open = ++last;
        }

        synchronized void pressed() {
            open = 0;
        }

        synchronized boolean due(int id) {
            boolean d = open == id;
            if (d) open = 0;
            return d;
        }
    }

    private static final PauseOwed owed = new PauseOwed();

    /** Our Next's grace (rule 3), how often a pause in it is checked, and how many paused reads hold. */
    static final long NEXT_GRACE_MS = 3000, PAUSE_CHECK_MS = 120;
    static final int PAUSED_READS = 2;

    /** Our Next's own pause, which YT's session keeps saying while the next song loads slowly: no sign of the listener's. */
    static boolean loadsPause(long sinceNextMs, boolean loads) {
        return loads && sinceNextMs < NEXT_GRACE_MS;
    }

    /**
     * A YT pause [sinceNextMs] after our Next is the listener's: away from our Next with the next song
     * loaded ([loads]: it still loads, which can pause YT by itself), a tap on the play button to pause,
     * or YT's session paused [pausedReads] checks in a row.
     */
    static boolean listenersPause(long sinceNextMs, boolean loads, boolean tapPaused, int pausedReads) {
        return sinceNextMs >= NEXT_GRACE_MS && !loads || tapPaused || pausedReads >= PAUSED_READS;
    }

    /** Morphe's crossfade length while a mix plays: short, out of the way (our gate holds both players). */
    public static long crossfadeMs() {
        Engine e = engine;
        if (e != null && e.running()) return 300;
        // No transition for the pair coming up (editor.md §2): no crossfade either, -1 says so
        return noTransition && enabled() ? -1 : 0;
    }

    /** What Morphe's crossfade plays when a song ends by itself, in seconds; 0 when it is off (its default). */
    private static double morpheFadeSec() {
        if (app == null) return 0;
        SharedPreferences p = prefs(app);
        if (!p.getBoolean("morphe_music_crossfade_enabled", false) || !p.getBoolean("morphe_music_crossfade_on_auto_advance", true)) return 0;
        return fadeSec(p.getString("morphe_music_crossfade_duration", null));
    }

    /** Morphe's saved length, "MILLISECONDS_3000" (its default), in seconds. */
    static double fadeSec(String saved) {
        String digits = saved == null ? "" : saved.replaceAll("\\D", "");
        return digits.isEmpty() ? 3 : Integer.parseInt(digits) / 1000.0;
    }

    /** A fallback is played by Morphe, not by our decks: the plan shows Morphe's length, not the planner's 12 s. */
    static void morphesFade(Planner.Plan p, double dur, double fadeSec) {
        if (!p.fallback || p.handoff || p.bridge) return;
        p.noFade = !(fadeSec > 0);
        if (p.noFade || !(dur > fadeSec)) return;
        p.durationSec = fadeSec;
        p.mixOutTrackTime = dur - fadeSec;
    }

    /** The playing song's pair is set to No transition: A plays to its end, then B from its start. */
    private static volatile boolean noTransition;

    static volatile long askedAt;

    // ---------------------------------------------------------------------------------------------
    // The queue (Morphe's Jam bridge to YT's queue)

    private static volatile String curId, nextId, curTitle, curArtist, nextTitle, nextArtist;
    /** The same six as one read of the queue: {current id, title, artist, next id, title, artist}. */
    private static volatile String[] queueSnap = new String[6];
    private static volatile long queueAt;
    private static volatile boolean queueBusy;

    /** The song YT's queue plays next, or null. */
    public static String nextId() {
        return nextId;
    }

    public static String currentId() {
        return curId;
    }

    /**
     * The current song's id, only when the queue's title for it is [title]: the queue is read on
     * Automix's tick, so with Automix off it can still name the song before.
     */
    public static String currentIdFor(String title) {
        String[] q = queueSnap;
        String id = q[0], t = q[1];
        if (id == null || t == null || title == null) return null;
        return t.trim().equalsIgnoreCase(title.trim()) ? id : null;
    }

    static String nextIdNow() {
        return nextId;
    }

    /** The queue as last read: {current id, title, artist, next id, title, artist}. */
    static String[] queue() {
        return queueSnap.clone();
    }

    /** Reads the queue (main thread) when automix's tick hasn't lately: the addons need it with automix off. */
    static void pollQueue() {
        if (SystemClock.elapsedRealtime() - queueAt > 1400) readQueue();
    }

    /** The song version lookup reads the queue too (for the next song), with or without automix. */
    public static void refreshQueue() {
        main.postDelayed(Automix::readQueue, 1500);
    }

    /** Best Mix and Restore wrote the queue: read again now (it runs on YT's queue thread after the write). */
    static void refreshQueueNow() {
        main.post(Automix::readQueue);
    }

    private static void readQueue() {
        if (queueBusy) return;
        try {
            Object access = MorpheQueue.access();
            if (access == null) return;
            Class<?> type = Class.forName(JAM + "$QueueAccess");
            java.util.concurrent.Executor exec = (java.util.concurrent.Executor) type.getMethod("patch_jamExecutor").invoke(access);
            queueBusy = true;
            exec.execute(() -> {
                try {
                    int current = (int) type.getMethod("patch_jamCurrent").invoke(access);
                    Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
                    Method videoId = type.getMethod("patch_jamVideoId", Object.class);
                    Method title = type.getMethod("patch_jamTitle", Object.class), artist = type.getMethod("patch_jamArtist", Object.class);
                    Object curItem = items != null && current >= 0 && current < items.length ? items[current] : null;
                    Object nextItem = items != null && current + 1 < items.length ? items[current + 1] : null;
                    if (nextItem == null) {
                        Object[] auto = (Object[]) type.getMethod("patch_jamAutoplayItems").invoke(access);
                        if (auto != null && auto.length > 0) nextItem = auto[0];
                    }
                    String cur = curItem == null ? null : (String) videoId.invoke(access, curItem);
                    String next = nextItem == null ? null : (String) videoId.invoke(access, nextItem);
                    String ct = curItem == null ? null : (String) title.invoke(access, curItem), ca = curItem == null ? null : (String) artist.invoke(access, curItem);
                    String nt = nextItem == null ? null : (String) title.invoke(access, nextItem), na = nextItem == null ? null : (String) artist.invoke(access, nextItem);
                    if (curItem != null) remember(cur, ct, ca);
                    if (nextItem != null) remember(next, nt, na);
                    // all at once, before what may fail below: a tick never sees the new song with the old next one
                    queueSnap = new String[]{cur, ct, ca, next, nt, na};
                    curId = cur;
                    curTitle = ct;
                    curArtist = ca;
                    nextId = next;
                    nextTitle = nt;
                    nextArtist = na;
                    queueAt = SystemClock.elapsedRealtime();
                    MusicVideoType.request(cur);
                    MusicVideoType.request(next);
                    // the next two songs' canvas loops, fetched ahead
                    java.util.List<String[]> ahead = new java.util.ArrayList<>();
                    Object[] auto = null;
                    for (int k = 1; ahead.size() < 2 && k <= 4; k++) {
                        Object it = items != null && current + k < items.length ? items[current + k] : null;
                        if (it == null) {
                            if (auto == null) auto = (Object[]) type.getMethod("patch_jamAutoplayItems").invoke(access);
                            int ai = k - (items == null ? 0 : Math.max(0, items.length - current - 1)) - 1;
                            it = auto != null && ai >= 0 && ai < auto.length ? auto[ai] : null;
                        }
                        if (it == null) break;
                        ahead.add(new String[]{(String) videoId.invoke(access, it), (String) title.invoke(access, it), (String) artist.invoke(access, it)});
                    }
                    Features.canvasAhead(ahead);
                } catch (Throwable t) {
                    Log.w(TAG, "queue read failed", t);
                } finally {
                    queueBusy = false;
                }
            });
        } catch (Throwable t) {
            queueBusy = false;
            Log.w(TAG, "queue read failed", t);
        }
    }

    /** playNext's answer when YT's queue has no playing song to add after. */
    static final String NOTHING_PLAYING = "nothing playing";

    /**
     * Play these mixes (mix-file.md rule 7): a fresh queue of [ids]. The first starts on its own, as
     * a song opened from a link, so YT drops the queue before it (a playlist's parts still to load
     * too) and gives it the Autoplay a single song gets, which plays after the file's songs. The rest
     * are added behind it with YT's own "Play next" (each one right after it, so last first). When
     * the first is the playing song, it goes on from where it is. [done] gets null, or why not
     * (NOTHING_PLAYING when nothing is), on the main thread.
     */
    static void playNext(java.util.List<String> ids, java.util.function.Consumer<String> done) {
        // a queue of the file's own: Best Mix's run ends (crossfade.js queueSongs)
        if (QueueOrder.busy()) {
            // two writes at once would mix their songs in one queue
            main.post(() -> done.accept("Best Mix is writing the queue, try again in a moment"));
            return;
        }
        freshQueue(ids, false, QueueOrder.replacing("Play these mixes", done));
    }

    /** Best Mix (best-mix.md rule 7): the song now next asked for at once, also while paused. */
    static void askNext(String id) {
        if (id == null || !enabled() || app == null) return;
        Log.i(TAG, "Best Mix: the next song is now " + id + ": its download and analysis asked for");
        Analyzer.request(app, id, true);
    }

    /**
     * Best Mix's next block (best-mix.md rule 9.4): [ids] added at the end of YT's queue with its own
     * "Add to queue", one at a time in order, each waited for (3 s at most) until YT lists it last.
     * [done] gets how many were sent, on the main thread.
     */
    static void appendSongs(java.util.List<String> ids, java.util.function.Consumer<Integer> done) {
        try {
            Object access = MorpheQueue.access();
            if (access == null || ids.isEmpty()) {
                main.post(() -> done.accept(0));
                return;
            }
            Class<?> type = Class.forName(JAM + "$QueueAccess");
            Method encode = Class.forName(JAM.substring(0, JAM.lastIndexOf('.')) + ".QueueCommand").getMethod("encode", String.class, boolean.class);
            Method enqueue = type.getMethod("patch_jamEnqueue", byte[].class);
            java.util.concurrent.Executor exec = (java.util.concurrent.Executor) type.getMethod("patch_jamExecutor").invoke(access);
            appendInOrder(access, type, exec, enqueue, encode, ids, 0, 0, -1, n -> main.post(() -> done.accept(n)));
        } catch (Throwable t) {
            Log.w(TAG, "add to queue failed: " + t.getClass().getSimpleName());
            main.post(() -> done.accept(0));
        }
    }

    /**
     * Takes out the queue's songs at [places] after the playing one (0: the next song), each only while it is
     * still the song [after] had there; the last first, so the places before it stay. [done]: how many went.
     */
    static void removeAfterCurrent(java.util.List<Integer> places, java.util.List<String> after, java.util.function.Consumer<Integer> done) {
        try {
            Object access = MorpheQueue.access();
            if (access == null || places.isEmpty()) {
                done.accept(0);
                return;
            }
            Class<?> type = Class.forName(JAM + "$QueueAccess");
            java.util.concurrent.Executor exec = (java.util.concurrent.Executor) type.getMethod("patch_jamExecutor").invoke(access);
            exec.execute(() -> {
                int n = 0;
                try {
                    Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
                    int current = (int) type.getMethod("patch_jamCurrent").invoke(access);
                    Method videoId = type.getMethod("patch_jamVideoId", Object.class), remove = type.getMethod("patch_jamRemoveFrom", int.class, int.class);
                    java.util.List<Integer> desc = new java.util.ArrayList<>(places);
                    desc.sort(java.util.Collections.reverseOrder());
                    for (int p : desc) {
                        int at = current + 1 + p;
                        if (items == null || at >= items.length || !after.get(p).equals(videoId.invoke(access, items[at]))) continue;
                        remove.invoke(access, 0, at); // lane 0, the queue (Morphe 2.6.0 dropped patch_jamRemove(int))
                        n++;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "taking songs out of the queue failed", t);
                }
                int gone = n;
                main.post(() -> done.accept(gone));
            });
        } catch (Throwable t) {
            Log.w(TAG, "taking songs out of the queue failed", t);
            done.accept(0);
        }
    }

    /** Adds add[i] at the queue's end, then add[i + 1]; [then] gets how many songs went in, all of them or those before a failure. */
    private static void appendInOrder(Object access, Class<?> type, java.util.concurrent.Executor exec, Method enqueue, Method encode,
                                      java.util.List<String> add, int i, int tries, int run, java.util.function.IntConsumer then) {
        if (stale(run)) return;
        if (i >= add.size()) {
            then.accept(add.size());
            return;
        }
        if (!onQueueThread(exec, () -> then.accept(i), () -> {
            try {
                if (tries == 0) enqueue.invoke(access, (Object) encode.invoke(null, add.get(i), false));
                Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
                String last = items == null || items.length == 0 ? null : (String) type.getMethod("patch_jamVideoId", Object.class).invoke(access, items[items.length - 1]);
                if (add.get(i).equals(last) || tries >= 30) {
                    if (tries >= 30) Log.w(TAG, "add to queue: " + add.get(i) + " not listed last after 3 s");
                    appendInOrder(access, type, exec, enqueue, encode, add, i + 1, 0, run, then);
                } else main.postDelayed(() -> appendInOrder(access, type, exec, enqueue, encode, add, i, tries + 1, run, then), 100);
            } catch (Throwable t) {
                Log.w(TAG, "add to queue failed: " + t.getClass().getSimpleName());
                then.accept(i);
            }
        })) return;
    }

    /** Runs [work] on YT's queue thread; when the thread refuses it, [then] runs at once (nothing waits forever). */
    private static boolean onQueueThread(java.util.concurrent.Executor exec, Runnable then, Runnable work) {
        try {
            exec.execute(work);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "the queue thread refused the work: " + t.getClass().getSimpleName());
            then.run();
            return false;
        }
    }

    /**
     * playNext's fresh queue, also Best Mix's first block and Restore (best-mix.md rule 9.5). [append]: the rest
     * go in with "Add to queue", each at the end in order, so a song change while they are written (hundreds for
     * Restore) keeps their order and the next song stays the first of them; else with "Play next", last first
     * (a mix file's few songs).
     */
    /** The newest fresh queue (Play these mixes): an older one's song-by-song adds stop once a newer one starts. */
    private static volatile int freshRun;

    /** True for a fresh queue's add loop that a newer fresh queue replaced ([run] -1: Best Mix's own adds, never). */
    private static boolean stale(int run) {
        if (run < 0 || run == freshRun) return false;
        Log.i(TAG, "play next: a newer fresh queue took over, the older one stops adding");
        return true;
    }

    static void freshQueue(java.util.List<String> ids, boolean append, java.util.function.Consumer<String> done) {
        int run = ++freshRun; // an older fresh queue still adding its songs stops (they would land among these)
        try {
            Object access = MorpheQueue.access();
            if (access == null) {
                main.post(() -> done.accept(NOTHING_PLAYING));
                return;
            }
            Class<?> type = Class.forName(JAM + "$QueueAccess");
            java.util.concurrent.Executor exec = (java.util.concurrent.Executor) type.getMethod("patch_jamExecutor").invoke(access);
            exec.execute(() -> {
                try {
                    String cur = queuedAt(access, type, 0);
                    if (cur == null) {
                        main.post(() -> done.accept(NOTHING_PLAYING));
                        return;
                    }
                    Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
                    Object playing = items[(int) type.getMethod("patch_jamCurrent").invoke(access)];
                    main.post(() -> {
                        try {
                            long at = cur.equals(ids.get(0)) ? positionMs() : 0;
                            Context c = context();
                            c.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(MixFile.startUrl(ids.get(0), at)))
                                    .setPackage(c.getPackageName()).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
                        } catch (Throwable t) {
                            Log.w(TAG, "play these mixes: the first song didn't start: " + t.getClass().getSimpleName());
                            done.accept("YouTube Music didn't start the first song");
                            return;
                        }
                        whenFresh(ids, append, playing, 0, run, done);
                    });
                } catch (Throwable t) {
                    Log.w(TAG, "play next failed", t);
                    main.post(() -> done.accept("YouTube Music's queue refused the songs"));
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "play next failed", t);
            main.post(() -> done.accept(NOTHING_PLAYING));
        }
    }

    /**
     * Adds add[i] right after the playing song, waits (3 s at most) until YT lists it there, then
     * add[i - 1]; [then] gets how many went in, all of them or those before a failure. A song YT lists under
     * another id only costs the wait.
     */
    private static void addInOrder(Object access, Class<?> type, java.util.concurrent.Executor exec, Method enqueue, Method encode,
                                   java.util.List<String> add, int i, int tries, int run, java.util.function.IntConsumer then) {
        if (stale(run)) return;
        int in = add.size() - 1 - i;
        if (i < 0) {
            then.accept(in);
            return;
        }
        if (!onQueueThread(exec, () -> then.accept(in), () -> {
            try {
                if (tries == 0) enqueue.invoke(access, (Object) encode.invoke(null, add.get(i), true));
                String next = queuedAt(access, type, 1);
                if (add.get(i).equals(next) || tries >= 30) {
                    if (tries >= 30) Log.w(TAG, "play next: " + add.get(i) + " not listed after 3 s");
                    addInOrder(access, type, exec, enqueue, encode, add, i - 1, 0, run, then);
                } else main.postDelayed(() -> addInOrder(access, type, exec, enqueue, encode, add, i, tries + 1, run, then), 100);
            } catch (Throwable t) {
                Log.w(TAG, "play next failed: " + t.getClass().getSimpleName());
                then.accept(in);
            }
        })) return;
    }

    /**
     * Test: YT's queue as "N songs, playing at I, autoplay A": the Jam bridge's list, and the Autoplay
     * lane's size through Morphe's No automatic mix queue (found by type under the bridge's object).
     */
    static String queueLine() {
        try {
            Object access = MorpheQueue.access();
            if (access == null) return "no queue";
            Class<?> type = Class.forName(JAM + "$QueueAccess");
            Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
            String autoplay = "?";
            try {
                Class<?> nam = Class.forName("app.morphe.extension.music.patches.NoAutomaticMixPatch");
                Class<?> q = Class.forName("app.morphe.extension.music.patches.NoAutomaticMixPatch$Queue");
                java.lang.reflect.Field lane = nam.getDeclaredField("AUTOPLAY_LANE");
                lane.setAccessible(true);
                Object queue = holding(access, q, 3);
                if (queue != null) autoplay = String.valueOf(q.getMethod("patch_getLaneSize", int.class).invoke(queue, lane.getInt(null)));
            } catch (Throwable ignored) {
                // no Morphe queue to ask: "?"
            }
            StringBuilder first = new StringBuilder();
            Method vid = type.getMethod("patch_jamVideoId", Object.class);
            for (int k = 0; items != null && k < Math.min(8, items.length); k++) first.append(k == 0 ? "" : ",").append(vid.invoke(access, items[k]));
            return (items == null ? 0 : items.length) + " songs, playing at " + type.getMethod("patch_jamCurrent").invoke(access)
                    + ", autoplay " + autoplay + ", first " + first;
        } catch (Throwable t) {
            return "unreadable: " + t;
        }
    }

    /** The nearest [want] in what [o] holds, at most [depth] fields down (breadth first), or null. */
    static Object holding(Object o, Class<?> want, int depth) {
        java.util.List<Object> level = new java.util.ArrayList<>();
        java.util.Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        if (o != null) level.add(o);
        for (int d = 0; d <= depth && !level.isEmpty(); d++) {
            java.util.List<Object> next = new java.util.ArrayList<>();
            for (Object x : level) {
                if (!seen.add(x)) continue;
                if (want.isInstance(x)) return x;
                if (d == depth || x.getClass().getName().startsWith("java.")) continue;
                for (Class<?> c = x.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (java.lang.reflect.Field g : c.getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(g.getModifiers()) || g.getType().isPrimitive()) continue;
                        try {
                            g.setAccessible(true);
                            Object v = g.get(x);
                            if (v != null) next.add(v);
                        } catch (Throwable ignored) {
                            // a field we may not read: the next one
                        }
                    }
                }
            }
            level = next;
        }
        return null;
    }

    /** The video id [k] places after the playing song in YT's queue (0: the playing song), or null. */
    private static String queuedAt(Object access, Class<?> type, int k) throws Exception {
        int current = (int) type.getMethod("patch_jamCurrent").invoke(access);
        Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
        int i = current + k;
        if (items == null || current < 0 || i >= items.length) return null;
        return (String) type.getMethod("patch_jamVideoId", Object.class).invoke(access, items[i]);
    }

    /**
     * Once YT's fresh queue plays the file's first song (a new queue item, not [old]; 15 s at most),
     * the rest go in behind it with YT's own "Play next", and it plays.
     */
    private static void whenFresh(java.util.List<String> ids, boolean append, Object old, int tries, int run, java.util.function.Consumer<String> done) {
        main.postDelayed(() -> {
            if (stale(run)) return;
            try {
                Object access = MorpheQueue.access();
                Class<?> type = Class.forName(JAM + "$QueueAccess");
                if (access == null) {
                    again(ids, append, old, tries, run, done);
                    return;
                }
                Method encode = Class.forName(JAM.substring(0, JAM.lastIndexOf('.')) + ".QueueCommand").getMethod("encode", String.class, boolean.class);
                Method enqueue = type.getMethod("patch_jamEnqueue", byte[].class);
                java.util.concurrent.Executor exec = (java.util.concurrent.Executor) type.getMethod("patch_jamExecutor").invoke(access);
                exec.execute(() -> {
                    try {
                        Object[] items = (Object[]) type.getMethod("patch_jamItems").invoke(access);
                        int current = (int) type.getMethod("patch_jamCurrent").invoke(access);
                        Object now = items == null || current < 0 || current >= items.length ? null : items[current];
                        if (now == null || now == old || !ids.get(0).equals(type.getMethod("patch_jamVideoId", Object.class).invoke(access, now))) {
                            again(ids, append, old, tries, run, done);
                            return;
                        }
                        java.util.List<String> add = MixFile.freshAdds(ids);
                        java.util.function.IntConsumer then = n -> main.post(() -> {
                            ytControls(context(), t -> t.play());
                            done.accept(n >= add.size() ? null : "YouTube Music's queue took only " + n + " of " + add.size() + " songs");
                        });
                        // one at a time: YT adds each once its server answers, so songs sent together land
                        // in whatever order the answers come
                        if (append) appendInOrder(access, type, exec, enqueue, encode, add, 0, 0, run, then);
                        else addInOrder(access, type, exec, enqueue, encode, add, add.size() - 1, 0, run, then);
                    } catch (Throwable t) {
                        Log.w(TAG, "play next failed", t);
                        main.post(() -> done.accept("YouTube Music's queue refused the songs"));
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "play next failed", t);
                done.accept("YouTube Music's queue refused the songs");
            }
        }, 200);
    }

    private static void again(java.util.List<String> ids, boolean append, Object old, int tries, int run, java.util.function.Consumer<String> done) {
        if (tries < 75) main.post(() -> whenFresh(ids, append, old, tries + 1, run, done));
        else main.post(() -> done.accept("YouTube Music didn't start the first song in time"));
    }

    /**
     * YT Music's own transport controls (main thread), as the listener's own press: its media session,
     * reached through its MediaBrowserService. Not the system's media keys, which go to whichever app
     * played last (another player's, while YT is paused).
     */
    private static void ytControls(Context c, java.util.function.Consumer<android.media.session.MediaController.TransportControls> act) {
        android.content.ComponentName service = new android.content.ComponentName(c.getPackageName(),
                "com.google.android.apps.youtube.music.mediabrowser.MusicBrowserService");
        android.media.browse.MediaBrowser[] b = new android.media.browse.MediaBrowser[1];
        b[0] = new android.media.browse.MediaBrowser(c, service, new android.media.browse.MediaBrowser.ConnectionCallback() {
            @Override
            public void onConnected() {
                try {
                    act.accept(new android.media.session.MediaController(c, b[0].getSessionToken()).getTransportControls());
                } catch (Throwable t) {
                    Log.w(TAG, "YT's controls failed", t);
                } finally {
                    b[0].disconnect();
                }
            }

            @Override
            public void onConnectionFailed() {
                Log.w(TAG, "YT's media session not reached");
            }
        }, null);
        b[0].connect();
    }

    // ---------------------------------------------------------------------------------------------
    // The tick (crossfade.js's automix tick)

    private static final class Song {
        final String id;
        String state = "idle"; // idle | building | armed | mixing | done | off
        Planner.Plan plan;
        String shown;
        /** Why the loop mix or the blend plays (choiceWhy), or null. */
        String choice;
        double takeover;
        /** The song's length when planned (a skip changes it before the queue is read again). */
        double dur;
        boolean loopPending;
        /** Why this pair has no loop mix, for the label (its own pair's state, not another's), or null. */
        String noLoopWhy;
        /** The loop mix chosen for this song, or null (a blend or crossfade). */
        Planner.LoopPlan loop;
        /** A mix that couldn't be built: not tried again before this (elapsedRealtime ms). */
        long buildRetryAt;
        /** The last build begun: an older one still running is let go when it is ready. */
        int build;
        /** The queue plays this song again next (rule 6): said once. */
        boolean self;
        /** The last plan: when it was made (elapsedRealtime ms), where in the song, and for which next song. */
        long plannedAt;
        double planPos = Double.NaN;
        String planNext;

        Song(String id) {
            this.id = id;
        }
    }

    private static Song amx = new Song("");
    private static volatile Engine engine;

    /** A mix is on (from its build to its end). */
    static boolean mixing() {
        Engine e = engine;
        return e != null && e.running();
    }

    /** Mixes being built (counted on the main thread): the engine is set only once one is armed. */
    static volatile int building;

    /** A mix is being built, armed or playing: its next song is fixed (Best Mix and Restore wait). */
    static boolean mixAhead() {
        return building > 0 || mixing();
    }
    private static Object lastPlayer;
    private static double lastDur, lastPos;

    // the loop mix, prepared once per pair in the background
    private static volatile String loopKey = "", loopState = "idle";
    /** A pair whose decoded audio was not there yet (still being decoded again) is tried again from then. */
    private static volatile long loopRetryAt;
    private static volatile Planner.LoopPlan loopPlan;

    /**
     * playback.md "The queue during a mix" rule 6: the song the queue plays next is the playing song
     * (repeat all over a one-song queue, the same song twice in a row). No mix is planned for it.
     */
    static boolean selfPair(String id, String next) {
        return id != null && id.equals(next);
    }

    /** Is a saved mix planned before its songs were analysed planned again now (editor.md §6): both analysed, 6 s to spare before its hand-over. */
    static boolean replanUnanalysed(Planner.Plan p, boolean bothAnalysed, double pos) {
        return p != null && p.unanalysed && bothAnalysed && pos < p.mixOutTrackTime - Mix.HAND_LEAD - 6;
    }

    private static void tick() {
        try {
            step();
        } catch (Throwable t) {
            Log.e(TAG, "tick failed", t);
        }
        main.postDelayed(Automix::tick, TICK_MS);
    }

    /** What called the running mix off at the last tick (queueCallsOff), or null. */
    private static String callOff;
    /** The queue read that raised it: only another read confirms it. */
    private static String[] callOffSnap;

    /** Why a mix into [inId] is called off with [next] next in the queue (null: not known), or null. */
    static String queueCallsOff(String inId, String next, boolean repeatOne) {
        if (repeatOne) return "repeat one was turned on before the mix handed over";
        return next != null && !next.equals(inId) ? "the queue changed before the mix handed over" : null;
    }

    private static volatile GoOn goOn;
    /** The player of the song before it: YT may play the next one in the same player. */
    private static volatile java.lang.ref.WeakReference<Object> goOnOld;

    /** The mix ended before YT had a player for the next song: that song goes on from [ms], where the mix was, once it has one. */
    static void goOnAt(String id, long ms, Object old) {
        goOnOld = new java.lang.ref.WeakReference<>(old);
        goOn = new GoOn(id, ms, SystemClock.elapsedRealtime());
        Log.i(TAG, "the next song has no player yet: it goes on from " + ms + " ms once it has");
    }

    /** A place kept for a song still to come. */
    static final class GoOn {
        static final long KEPT_MS = 300_000, STARTS_MS = 10_000;
        static final int WAIT = 0, SEEK = 1, DROP = 2;
        final String id;
        final long ms, since;
        private String last;

        GoOn(String id, long ms, long since) {
            this.id = id;
            this.ms = ms;
            this.since = since;
        }

        /**
         * What to do with the song [playing] at [pos] ms. WAIT: the queue names the old song a while longer, or
         * the [old] player is still far into it. DROP: another song came after it, or the listener chose a place.
         */
        int read(String playing, long pos, boolean old, long now) {
            if (now - since > KEPT_MS) return DROP;
            if (playing == null || pos < 0) return WAIT;
            if (playing.equals(id)) return pos < STARTS_MS && pos < ms ? SEEK : old && pos >= STARTS_MS ? WAIT : DROP;
            if (last != null && !last.equals(playing)) return DROP;
            last = playing;
            return WAIT;
        }
    }

    private static void goOnStep(Object player, String id) {
        GoOn g = goOn;
        if (g == null) return;
        int r = g.read(id, position(player), goOnOld.get() == player, SystemClock.elapsedRealtime());
        if (r == GoOn.WAIT) return;
        goOn = null;
        if (r == GoOn.DROP || !(player instanceof app.ayham.extension.music.features.SeekAccess)) return;
        ((app.ayham.extension.music.features.SeekAccess) player).ayham_seekTo(g.ms);
        Log.i(TAG, "the next song has its player: on from " + g.ms + " ms, where the mix was");
    }

    private static void step() {
        if (!enabled()) {
            normalSpeed();
            return;
        }
        Object player;
        try {
            player = PlayerTap.current();
        } catch (Throwable t) {
            player = null;
        }
        if (player == null) {
            // no player has sound while the next song of a mix loads: the listener's skip shows in the queue only
            Engine e = engine;
            if (e != null && e.running() && e.askedNext()) pollQueue();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        double pos0 = position(player) / 1000.0, dur0 = duration(player) / 1000.0;
        // a skip: the length changes or the position jumps back, so the queue is read now
        boolean jumped = dur0 > 0 && (Math.abs(dur0 - lastDur) > 0.5 || pos0 < lastPos - 3);
        if (dur0 > 0) {
            lastDur = dur0;
            lastPos = pos0;
        }
        if (player != lastPlayer || jumped || now - queueAt > 1500) {
            lastPlayer = player;
            readQueue();
        }
        String[] q = queueSnap;
        String id = q[0], next = q[3];
        if (id == null) return;
        Engine e = engine;
        String hold = hold();
        if (!java.util.Objects.equals(hold, lastHold)) {
            if (hold != null) Log.i(TAG, "no mix: " + hold);
            lastHold = hold;
        }
        // a mix armed but not begun is let go (playback.md: the sleep timer plays the song to its end)
        if (hold != null && e != null && e.running() && amx.state.equals("armed") && id.equals(e.m.outId)) e.abort(hold, false);
        // a saved mix armed before its songs were analysed (Planner, unanalysed): planned again with beat
        // match once both are, while there is time before its hand-over (crossfade.js, extension 4de0bf3)
        if (e != null && e.running() && amx.state.equals("armed") && id.equals(e.m.outId) && id.equals(amx.id)
                && replanUnanalysed(amx.plan, Analyzer.get(app, id) != null && (next == null || Analyzer.get(app, next) != null), position(player) / 1000.0)) {
            Log.i(TAG, "both songs analysed now: the saved mix is planned again with beat match");
            e.abort("planned again with beat match", false);
            amx.state = "idle";
            amx.shown = null;
            e = engine;
        }
        // the queue changed, or repeat one came on, before our Next: the listener's (playback.md "The queue
        // during a mix" rule 2). The queue is read once more first, so one odd read calls nothing off.
        if (e != null && e.running() && !e.askedNext() && id.equals(e.m.outId)) {
            String off = queueCallsOff(e.m.inId, next, repeatOne());
            if (off == null) callOff = null;
            else if (off.equals(callOff) && q == callOffSnap && now - queueAt <= 1500) readQueue();   // that read isn't back yet
            else if (off.equals(callOff)) {
                callOff = null;
                e.callOff(off);
                return;
            } else {
                callOff = off;
                callOffSnap = q;
                readQueue();   // now, so the next tick compares a new read
            }
        } else callOff = null;
        previewStep(id, e);
        if (e != null && e.running()) return;
        goOnStep(player, id);
        playSpeed(player, id, next);
        double pos = position(player) / 1000.0, dur = duration(player) / 1000.0;
        if (pos < 0 || !(dur > 0)) return;
        if (!id.equals(amx.id)) {
            amx = new Song(id);
            noTransition = false;   // the last pair's; this one's is read below, when it is planned
        }
        // a song whose mix began and ended (or was cut short by going back) is played again from well
        // before its mix: planned again, or it stayed "done" and the overview said "Planning the mix…"
        // (phone, 2026-11-21: back three times during Vaina Loca > Si No Es Contigo). Its length too,
        // so YT's queue still naming it just after it moved on isn't taken for that.
        if (amx.state.equals("done") && pos < amx.takeover - 5 && Math.abs(amx.dur - dur) < 0.5) {
            Log.i(TAG, String.format(Locale.US, "%s is back at %.1f s, before its mix at %.1f s: planned again", id, pos, amx.takeover));
            amx.state = "idle";
            amx.shown = null;
        }
        if (dur < 30 || repeatOne() || hold != null) return;

        Analyzer.request(app, id, true);
        if (next != null && !next.equals(id)) Analyzer.request(app, next, false);
        // playback.md "The queue during a mix" rule 6: a song is never mixed into itself
        if (selfPair(id, next)) {
            if (!amx.self) Log.i(TAG, id + " is next after itself: no mix, it plays to its end and starts again");
            amx.self = true;
            // a mix being built for the pair before the queue changed is let go when it is ready
            if (amx.state.equals("building")) amx.state = "idle";
            amx.shown = null;
            amx.plan = null;
            amx.loop = null;
            noTransition = false;
            return;
        }
        amx.self = false;
        if (!amx.state.equals("idle")) {
            if (amx.state.equals("armed") && pos > amx.takeover + 1) {
                Log.i(TAG, missedLine(amx.takeover, "passed it", pos));
                amx.state = "idle";
            }
            return;
        }

        // the plan holds for a second: only near its takeover does every tick plan (the build is made from that one)
        long heldAt = SystemClock.elapsedRealtime();
        if (amx.shown != null && java.util.Objects.equals(next, amx.planNext) && !previewAsked(id) && heldAt - amx.plannedAt < 1000
                && pos >= amx.planPos && pos - amx.planPos < 1.5 && (pos == amx.planPos || pos < amx.takeover - TAIL_LEAD - 5)) return;

        Analysis from = Analyzer.get(app, id), to = next != null ? Analyzer.get(app, next) : null;
        // music videos (known from the song-version lookup): loops on their own downbeats, their vocal mask (planLoopMix)
        if (from != null) from.musicVideo = Features.isMusicVideo(id);
        if (to != null) to.musicVideo = Features.isMusicVideo(next);
        // where each song is sung, from its synced lyrics (the extension's first source; else the mask)
        SungLyrics.request(app, id, q[1], q[2], from != null ? from.durationSec : dur);
        if (to != null && next != null && !next.equals(id)) SungLyrics.request(app, next, q[4], q[5], to.durationSec);
        Planner.Sung sung = sung(id, next);
        boolean lyricsWait = (sung.out == null && SungLyrics.pending(id)) || (sung.in == null && SungLyrics.pending(next));
        Planner.Settings s = settings();
        // the editor's override for this pair: Loop asks for the loop mix (planned as Auto besides);
        // anything else means no loop mix (crossfade.js: loopPicked, noLoop)
        MixOverride whole = next == null ? null : override(id + ">" + next);
        // drawn with the songs' voice and drums, and those are here (MixParts): that drawing plays
        MixParts.Row drawnParts = MixParts.of(app, id + ">" + next, whole);
        MixOverride ov = drawnParts != null ? drawnParts.play.copy() : whole;
        noTransition = ov != null && ov.noTransition();
        // each song's playlist speed (spotify-mixes.md rule 10); the loop mix has its own tempo: none then
        double sOut = songSpeed(id, next), sIn = next == null ? 1 : MixOverride.songSpeed(ov, null);
        boolean speeds = Math.abs(sOut - 1) >= 1e-4 || Math.abs(sIn - 1) >= 1e-4;
        boolean noLoop = ov != null && !ov.loop() || speeds;
        MixOverride pick = ov != null && !ov.loop() ? ov : null;
        // a talking or silent end (SponsorBlock) is no part of the song: the mix comes before it
        double ends = songEnd(id, dur, ov);
        long planning = SystemClock.elapsedRealtime();
        Planner.Plan p = Planner.plan(s, id, next, from, to, ends, pos, pos + EARLIEST_LEAD, sung, pick, sOut, sIn);
        if (drawnParts != null && !MixParts.fits(p)) {
            drawnParts = null;
            p = Planner.plan(s, id, next, from, to, songEnd(id, dur, whole), pos, pos + EARLIEST_LEAD, sung, whole, sOut, sIn);
        }
        planning = SystemClock.elapsedRealtime() - planning;
        // a pair is looked at again when its lyrics arrive
        String pair = id + ">" + next + "|" + (sung.out != null ? "L" : "m") + (sung.in != null ? "L" : "m");
        if (!noLoop && next != null && from != null && to != null && !lyricsWait && (!pair.equals(loopKey)
                || (loopState.equals("missing") && SystemClock.elapsedRealtime() >= loopRetryAt))) prepareLoop(id, next, from, to, pos, loopSung(id, next, from, to), pair);
        boolean loopPending = !noLoop && (lyricsWait || pair.equals(loopKey) && (loopState.equals("loading") || loopState.equals("missing")));
        Planner.LoopPlan lp = !noLoop && pair.equals(loopKey) && loopState.equals("ready") ? loopPlan : null;
        amx.loopPending = loopPending;
        amx.noLoopWhy = noLoopWhy(noLoop, pair.equals(loopKey) ? loopState : null);
        // the loop mix plays whenever it found its bars
        boolean loopFound = lp != null && lp.none == null;
        morphesFade(p, dur, morpheFadeSec());
        boolean loop = loopFound && lp.out.loopStart > pos + EARLIEST_LEAD;
        amx.choice = loopFound ? choiceWhy(ov != null && ov.loop(), loop, lp.out.loopStart) : null;
        double takeover = loop ? lp.out.loopStart : p.mixOutTrackTime - Mix.HAND_LEAD * Mix.leadRate(p) - (p.style.equals("blend") ? p.rampSongSec : 0);
        String shown = (loop ? lp.toString() : p.toString()) + (amx.choice != null ? " [" + amx.choice + "]" : "");
        if (!shown.equals(amx.shown)) {
            amx.shown = shown;
            String waiting = from == null && Analyzer.busy(id) ? " (analysing this song)" : next != null && to == null && Analyzer.busy(next) ? " (analysing the next song)" : "";
            Log.i(TAG, String.format(Locale.US, "plan at %.1f s of %s (bars %s, %d ms): %s%s", pos, id,
                    s.bars == 0 ? "auto" : String.valueOf(s.bars), planning, shown, waiting));
        }
        amx.plan = p;
        amx.loop = loop ? lp : null;
        amx.takeover = takeover;
        amx.dur = dur;
        amx.plannedAt = heldAt;
        amx.planPos = pos;
        amx.planNext = next;
        if (noTransition) return;   // no mix and no crossfade (crossfadeMs)
        if (!loop && (p.fallback || next == null)) return;   // Morphe's crossfade, as the extension's plain one
        if (!loop && !Planner.longEnough(p)) return;
        if (!buildNow(pos, takeover, loopPending, previewAsked(id))) return;
        // a mix that couldn't be built (decoded audio not there yet): tried again after a pause
        if (SystemClock.elapsedRealtime() < amx.buildRetryAt) return;

        amx.state = "building";
        building++;
        MixParts.Row parts = drawnParts;
        Planner.Plan planned = p;
        Song me = amx;
        int build = ++me.build;
        Object outPlayer = player;
        String inId = next;
        new Thread(() -> {
            Mix mix;
            Engine built;
            try {
                mix = loop ? Mix.loop(lp, id, inId, dur) : Mix.blend(kickLocked(planned, id, inId), id, inId, dur);
                mix.parts = parts;
                built = Engine.build(app, mix, listener);
            } catch (Throwable t) {
                Log.w(TAG, "mix build failed", t);
                main.post(() -> {
                    building--;
                    if (amx == me && me.build == build && me.state.equals("building")) {
                        me.state = "idle";
                        me.buildRetryAt = SystemClock.elapsedRealtime() + 5000;
                        previewLate(me.id, "the mix build failed");
                    }
                });
                return;
            }
            main.post(() -> {
                building--;
                if (amx != me || me.build != build || !me.state.equals("building") || !inId.equals(nextId)) {
                    // (the queue changed while it was built: planned again for the new pair)
                    if (amx == me && me.build == build && me.state.equals("building")) me.state = "idle";
                    if (built != null) built.abort("stale", false);
                    return;
                }
                long at = position(outPlayer);
                if (built == null) {
                    // not "done": that read as going back before the mix, and it was planned and
                    // built again every tick (phone, 2026-11-26: 25 times in 6 s after a restart,
                    // while YT's decoded audio was being restored)
                    me.state = "idle";
                    boolean offline = Features.offline();
                    me.buildRetryAt = SystemClock.elapsedRealtime() + (offline ? 30_000 : 5000);
                    Log.w(TAG, "no mix for this pair yet; Morphe's crossfade unless it builds in time (trying again in " + (offline ? "30 s" : "5 s") + ")");
                    previewLate(me.id, "no mix built");
                } else if (at >= 0 && at < Math.round((mix.takeoverSong - 0.8) * 1000)) {
                    me.state = "armed";
                    engine = built;
                    built.arm(outPlayer);
                    Log.i(TAG, String.format(Locale.US, "mix armed: %s; takeover at %.2f s, YT moves on at mix %.2f s, its player takes over from mix %.2f s",
                            mix.note, mix.takeoverSong, mix.askAt, mix.elementAt));
                    previewStep(me.id, built);   // a waiting Preview seeks now
                } else {
                    me.state = "idle";
                    Log.i(TAG, missedLine(mix.takeoverSong, at < 0 ? "no position from YT's player" : "the decks still loading the songs' audio", at / 1000.0));
                    built.abort("built too late", false);
                }
            });
        }, "Automix-build").start();
    }

    // ---------------------------------------------------------------------------------------------
    // Non-music parts, Morphe's SponsorBlock (playback.md "With other features" rule 6)

    private static final String SPONSORBLOCK = "app.morphe.extension.shared.sponsorblock.SegmentPlaybackController";
    /** Where the last mix brought its song in, and where it left it (seconds of that song; NaN: still in the mix). */
    private static volatile double cameAt, cameTo = Double.NaN;

    /**
     * Injection point: Morphe's skip of a segment ([segment]: its SponsorSegment); true: not now. Nothing is
     * skipped during a mix (its decks are lined up on YT's player), nor the part a mix brought the song in at.
     */
    public static boolean holdSkip(Object segment) {
        try {
            if (!enabled()) return false;
            double start = segment.getClass().getField("start").getLong(segment) / 1000.0, end = segment.getClass().getField("end").getLong(segment) / 1000.0;
            boolean hold = heldPart(mixRunning() && !amx.state.equals("armed"), curId != null && curId.equals(cameId), cameAt, cameTo, start, end);
            if (hold) Log.i(TAG, String.format(Locale.US, "non-music part %.1f-%.1f s not skipped: a mix plays or brought the song in there", start, end));
            return hold;
        } catch (Throwable t) {
            missing("SponsorSegment.start, end", t);
            return false;
        }
    }

    static boolean heldPart(boolean mixing, boolean cameByMix, double from, double to, double start, double end) {
        return mixing || cameByMix && !Double.isNaN(to) && start <= to && end >= from;
    }

    /** Where song [id] ends for the plan: at the non-music part that runs to its end, unless [ov] goes out later. */
    private static double songEnd(String id, double dur, MixOverride ov) {
        try {
            Class<?> sb = Class.forName(SPONSORBLOCK);
            if (!id.equals(sb.getMethod("getCurrentVideoId").invoke(null))) return dur;
            Object[] segments = (Object[]) sb.getMethod("getSegments").invoke(null);
            if (segments == null) return dur;
            double end = dur;
            for (Object x : segments) {
                Object category = x.getClass().getField("category").get(x);
                Object does = category.getClass().getField("behaviour").get(category);
                if (!String.valueOf(does).startsWith("SKIP_AUTOMATICALLY")) continue;
                end = Math.min(end, endBefore(dur, x.getClass().getField("start").getLong(x) / 1000.0, x.getClass().getField("end").getLong(x) / 1000.0,
                        ov != null && ov.out != null ? ov.out.sec : Double.NaN));
            }
            return end;
        } catch (Throwable t) {
            missing("SegmentPlaybackController's segments", t);
            return dur;
        }
    }

    /** The song's end with one skipped part start..end (crossfade.js cutNonMusicEnd); [saved]: a saved mix-out (NaN: none). */
    static double endBefore(double dur, double start, double end, double saved) {
        return end >= dur - 2 && start > dur / 2 && start > 30 && !(saved >= start - 1) ? start : dur;
    }

    // ---------------------------------------------------------------------------------------------
    // For the player screen

    /**
     * The playing song's mix region in song ms {start, end, running (1/0)}, or null when no mix is
     * planned for it. Start is the takeover (where the decks take over from YT), end the song's end.
     */
    public static long[] zone() {
        try {
            Engine e = engine;
            String id = curId;
            if (id == null || !enabled()) return null;
            // a running mix keeps its band after YT has moved on to the next song (its midpoint)
            boolean running = mixShown(e);
            Object p = PlayerTap.current();
            long dur = p == null ? -1 : duration(p);
            if (dur <= 0) return null;
            if (running) return new long[]{Math.round(e.m.takeoverSong * 1000), dur, 1};
            Song s = amx;
            if (!id.equals(s.id) || s.shown == null || !(s.takeover > 0)) return null;
            if (s.plan != null && (s.plan.fallback || nextId == null) && !s.shown.startsWith("loop")) return null;
            return new long[]{Math.round(s.takeover * 1000), dur, 0};
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * The seek bar during a mix: {how far the mix is (0-1), brightness on the beat (0.1-1)}, or null
     * when no mix is heard.
     */
    public static float[] mixUi() {
        Engine e = engine;
        if (!mixShown(e)) return null;
        double t = e.mixNow();
        if (Double.isNaN(t)) return null;
        double end = e.m.pulseEnd();
        float cover = (float) Math.max(0, Math.min(1, end > 0 ? t / end : 1));
        return new float[]{cover, (float) Mix.pulse(e.m.beats, t)};
    }

    /**
     * The incoming song's second heard now, in ms, while YT already shows it but its player is still
     * held silent (YT moved on, before the handover): the song plays on our deck, and YT's position
     * (Morphe's lyric clock) is not where the singing is. -1 otherwise.
     */
    public static long incomingHeardMs() {
        Engine e = engine;
        if (e == null || !e.running() || !e.askedNext() || e.handedOver()) return -1;
        double t = e.mixNow();
        if (Double.isNaN(t)) return -1;
        // a late entry (mix-file.md rule 2): B is silent and not started until its entry
        if (e.m.inStart > 0 && t < e.m.inStart) return -1;
        double s = e.m.in.trackAt(t);
        return s >= 0 ? Math.round(s * 1000) : -1;
    }

    /** The video id of the song a running mix goes into, or null. */
    public static String incomingId() {
        Engine e = engine;
        return e == null || !e.running() ? null : e.m.inId;
    }

    /**
     * The mix is shown (editor.md §6 [all], ruled 2026-12-15): our decks took over and its window isn't
     * over (a blend's t0 + D, a loop mix's elementAt). The hand-back of B to YT's player after the
     * window is no part of the mix: no "Mixing", no pulse, no overview mix (crossfade.js mixShown).
     */
    static boolean mixShown(Engine e) {
        if (e == null || !e.running() || !e.tookOverOnce()) return false;
        return windowOpen(e.mixNow(), e.m.pulseEnd());
    }

    /** Mix second t still inside a window ending at [end] (NaN t: not known yet, still shown). */
    static boolean windowOpen(double t, double end) {
        return Double.isNaN(t) || !(end > 0) || t < end;
    }

    /** A mix is heard now (our decks took over): a loop mix holds YT's player paused meanwhile. */
    public static boolean mixHeard() {
        Engine e = engine;
        return e != null && e.running() && e.tookOverOnce();
    }

    /**
     * The overview's ■ (editor.md §14 rule 6) while a mix is heard: YT's player pauses, and the mix
     * stops as the listener's pause stops it once YT's session reads paused (PAUSE_STOP_MS at most).
     * Stopped first, the mix gave YT's still playing player its volume back, heard at full volume
     * until YT's pause came through. A loop mix holds YT paused, so it stops at once (pausing YT
     * alone would leave the loop playing). False when no mix is heard.
     */
    public static boolean pauseMix() {
        Engine e = engine;
        if (e == null || !e.running() || !e.tookOverOnce()) return false;
        ourPauseAt = SystemClock.uptimeMillis();
        Context c = context();
        if (c == null || e.loopHolding()) {
            // YT's pause asked first, so YT's volume given back by the stop never meets a playing player (audit B2-03)
            if (c != null) ytControls(c, t -> t.pause());
            e.stopNow("paused");
            return true;
        }
        long from = SystemClock.elapsedRealtime();
        ytControls(c, t -> {
            t.pause();
            main.post(new Runnable() {
                @Override
                public void run() {
                    if (engine != e || !e.running()) return;
                    if (Features.ytSessionPaused() || SystemClock.elapsedRealtime() - from >= PAUSE_STOP_MS) e.stopNow("paused");
                    else main.postDelayed(this, PAUSE_CHECK_MS);
                }
            });
        });
        // YT's session not reached: the mix stops all the same
        main.postDelayed(() -> {
            if (engine == e && e.running()) e.stopNow("paused");
        }, PAUSE_STOP_MS + 500);
        return true;
    }

    /**
     * Why the loop mix or the blend plays, as the overview's note shows it: the loop mix picked for
     * these two, or found but its loop too close (or passed) from where the song stands; else null.
     */
    static String choiceWhy(boolean picked, boolean loopPlays, double loopStart) {
        if (!loopPlays) return String.format(Locale.US, "the loop mix starts at %.1f s, too soon from here", loopStart);
        return picked ? "Loop picked for these two" : null;
    }

    /** The longest the overview's ■ waits for YT's session to read paused before it stops the mix. */
    static final long PAUSE_STOP_MS = 1500;

    /**
     * The overview's own ■ (uptime), until YT's session reads it or its ▶; 0 for none. The mix it
     * stopped is planned and armed again before the session says paused (phone, 2026-11-29: armed at
     * 40.878, the session paused at 41.300), so the arm started the engine on a paused player.
     */
    private static volatile long ourPauseAt;

    /** How long the overview's ■ counts as a pause before YT's session confirms it. */
    static final long OUR_PAUSE_MS = 3000;

    /** The overview's ■ is pressed and YT's session has not read paused yet. Engine.arm's pause check. */
    static boolean ourPause() {
        boolean session = Features.ytSessionPaused();
        long at = ourPauseAt;
        if (session && at != 0) ourPauseAt = 0; // confirmed: the session says it from here
        return ourPauseHolds(at, SystemClock.uptimeMillis(), session);
    }

    /** ourPause's rule: a ■ at [at] holds for OUR_PAUSE_MS until the session reads paused. */
    static boolean ourPauseHolds(long at, long now, boolean sessionPaused) {
        return at > 0 && !sessionPaused && now - at < OUR_PAUSE_MS;
    }

    /** The overview's ▶ and ■ with no mix heard: YT's own play or pause, as the listener's press. */
    public static void playerPlay(boolean play) {
        ourPauseAt = play ? 0 : SystemClock.uptimeMillis();
        Context c = context();
        if (c != null) ytControls(c, t -> {
            if (play) t.play();
            else t.pause();
        });
    }

    /** True while a loop mix runs (takeover to handover): the lyric line holds, as the extension's. */
    public static boolean holdLyrics() {
        Engine e = engine;
        return e != null && e.running() && e.loopHolding();
    }

    // ---------------------------------------------------------------------------------------------
    // The Automix overview (the extension's automix-overview.js reads crossfade.js the same way)

    /** The editor's overrides (editor.md §1), the same key the overview's picks had: old picks migrate as read. */
    private static final String KEY_PICKS = "ayham_automix_pair_picks";
    /** "a>b" → the user's override for that pair; oldest saved first. */
    private static java.util.LinkedHashMap<String, MixOverride> overrides;
    private static final java.util.Map<String, String[]> names = new java.util.LinkedHashMap<String, String[]>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<String, String[]> e) {
            return size() > 20;
        }
    };

    private static void remember(String id, String title, String artist) {
        if (id == null || title == null) return;
        synchronized (names) {
            names.put(id, new String[]{title, artist});
        }
    }

    /** {title, artist} of a song seen in the queue, or null. */
    public static String[] names(String id) {
        if (id == null) return null;
        synchronized (names) {
            return names.get(id);
        }
    }

    /** The saved mixes couldn't be read: nothing is written over them (playback.md "With other features" rule 8). */
    private static boolean overridesUnreadable;
    private static final String UNREADABLE = "Your saved mixes can't be read, so nothing was changed.";

    private static synchronized java.util.LinkedHashMap<String, MixOverride> overrides() {
        if (overrides != null) return overrides;
        overrides = new java.util.LinkedHashMap<>();
        if (app == null) return overrides;
        try {
            Object o = Json.parse(prefs(app).getString(KEY_PICKS, "{}"));
            if (o instanceof java.util.Map) {
                for (java.util.Map.Entry<?, ?> e : ((java.util.Map<?, ?>) o).entrySet()) {
                    MixOverride ov = MixOverride.fromJson(e.getValue());
                    if (ov != null) overrides.put(String.valueOf(e.getKey()), ov);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "pair overrides unreadable", t);
            overridesUnreadable = true;
        }
        return overrides;
    }

    /** Every saved override by pair, copies (the mix files' import and export, MixFilesPreference). */
    public static synchronized java.util.LinkedHashMap<String, MixOverride> savedOverrides() {
        java.util.LinkedHashMap<String, MixOverride> m = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<String, MixOverride> e : overrides().entrySet()) m.put(e.getKey(), e.getValue().copy());
        return m;
    }

    /** Whether the overrides can be read and saved (the app's activity has started). */
    public static boolean ready() {
        return app != null;
    }

    /** The user's override for a pair ("a>b"), or null: Auto. */
    public static synchronized MixOverride override(String pairKey) {
        MixOverride o = overrides().get(pairKey);
        return o == null ? null : o.copy();
    }

    /**
     * Saves a pair's override (null, or nothing but Auto: removed), kept for the next time the pair
     * plays; returns why it was refused, or null. The pair playing now is planned again, unless its
     * mix has begun (editor.md §8). Every override is kept, locked or not (editor.md §1, no cap).
     */
    public static String setOverride(String pairKey, MixOverride ov) {
        synchronized (Automix.class) {
            java.util.LinkedHashMap<String, MixOverride> m = overrides();
            if (overridesUnreadable) return UNREADABLE;
            String refused = MixOverride.saveInto(m, pairKey, ov, System.currentTimeMillis());
            if (refused != null) return refused;
            ov = m.get(pairKey);
            writeOverrides(m);
        }
        Log.i(TAG, "override for " + pairKey + ": " + (ov == null ? "auto" : Json.write(ov.toJson())));
        replanIfPlaying(pairKey);
        return null;
    }

    /** The open editor's: an import replaced the playing pair's edit (the pair, the edit it had). Main thread. */
    public static java.util.function.BiConsumer<String, MixOverride> replaced;

    /**
     * Many pairs' overrides saved at once (a mix file's import, mix-file.md): each as setOverride
     * takes it (the locked cap, the oldest unlocked out), the saved edits written once and one log
     * line. Off the main thread is fine. Returns why each was refused, null where saved.
     */
    public static java.util.List<String> setOverrides(java.util.List<String> pairKeys, java.util.List<MixOverride> ovs) {
        java.util.List<String> why;
        String playing = curId + ">" + nextId;
        boolean replan = false;
        int saved = 0;
        synchronized (Automix.class) {
            java.util.LinkedHashMap<String, MixOverride> m = overrides();
            if (overridesUnreadable) return new java.util.ArrayList<>(java.util.Collections.nCopies(pairKeys.size(), UNREADABLE));
            MixOverride was = pairKeys.contains(playing) ? m.get(playing) : null;
            MixOverride before = was == null ? null : was.copy();
            why = MixOverride.saveAllInto(m, pairKeys, ovs, System.currentTimeMillis());
            for (int i = 0; i < why.size(); i++) {
                if (why.get(i) != null) continue;
                saved++;
                if (!pairKeys.get(i).equals(playing)) continue;
                if (!replan && before != null) main.post(() -> {
                    if (replaced != null) replaced.accept(playing, before);
                });
                replan = true;
            }
            if (saved > 0) writeOverrides(m);
        }
        Log.i(TAG, "overrides imported: " + saved + " saved, " + (why.size() - saved) + " refused");
        if (replan) main.post(() -> replanIfPlaying(playing));
        return why;
    }

    /** The saved overrides into the app's storage (holding Automix.class). */
    private static void writeOverrides(java.util.LinkedHashMap<String, MixOverride> m) {
        try {
            java.util.Map<String, Object> o = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<String, MixOverride> e : m.entrySet()) o.put(e.getKey(), e.getValue().toJson());
            if (app != null) prefs(app).edit().putString(KEY_PICKS, Json.write(o)).apply();
        } catch (Throwable t) {
            Log.w(TAG, "pair overrides not saved", t);
        }
    }

    /** The pair playing now is planned afresh after its override changed (editor.md §8). */
    private static void replanIfPlaying(String pairKey) {
        // planned afresh (an armed mix, not started yet, is dropped for the new plan)
        if (pairKey.equals(curId + ">" + nextId)) {
            Engine e = engine;
            if (e != null && e.running() && !e.tookOverOnce()) e.abort("replanned", false);
            if (!amx.state.equals("mixing")) {
                amx.state = "idle";
                amx.shown = null;
            }
        }
    }

    /** The playing song jumps to [sec] (the overview's preview: just before the mix). */
    public static boolean seekTo(double sec) {
        try {
            Object p = PlayerTap.current();
            if (!(p instanceof app.ayham.extension.music.features.SeekAccess)) return false;
            ((app.ayham.extension.music.features.SeekAccess) p).ayham_seekTo(Math.round(sec * 1000));
            Log.i(TAG, String.format(Locale.US, "overview preview: jump to %.1f s", sec));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // The overview's Preview (editor.md §6)

    /** Preview waits this long for its mix to be built, then makes the old jump. */
    static final long PREVIEW_WAIT_MS = 5000;
    /** The song a Preview press waits on (its mix being built), or null; and when it was pressed (uptime ms). */
    private static String previewId;
    private static long previewAskedAt;

    /**
     * The overview's ▶ Preview: seeks to 10 s before the mix is heard. Our decks need the mix built
     * and armed before its takeover (the takeover is only 6 s after that point), and the tick builds
     * it only 14 s ahead: so the press asks the tick to build it now, and the seek waits for it to
     * be armed. Not armed within 5 s, or not built: the old jump, which leaves the tick its time.
     */
    public static void preview(Overview s) {
        if (s == null || s.why != null || !s.editable || !(s.previewAt > 0)) return;
        if (!s.previewWaits()) {
            seekTo(s.previewLateAt > 0 ? s.previewLateAt : s.previewAt);
            return;
        }
        previewId = s.fromId;
        previewAskedAt = SystemClock.uptimeMillis();
        Log.i(TAG, "overview preview: building the mix first");
        // already armed (the press came within the tick's own lead): seeks at once
        previewStep(curId, engine);
    }

    /** A Preview press waits on [id]'s mix: the tick builds it now rather than at its usual lead. */
    private static boolean previewAsked(String id) {
        return previewId != null && previewId.equals(id);
    }

    /**
     * The tick builds the mix now: from TAIL_LEAD before its takeover, or at once for a waiting
     * Preview; while a loop mix may still come, not before 8 s ahead (a Preview then waits, then jumps).
     */
    /**
     * A takeover missed, said with why (the PC's missed hand-over, crossfade.js tick, 2026-12-14): the
     * decks still loading (built under 0.8 s before it), or passed it (a seek, the engine not up).
     */
    static String missedLine(double takeover, String why, double pos) {
        return String.format(Locale.US, "the takeover at %.2f s was missed (%s): planned again from %.2f s", takeover, why, pos);
    }

    static boolean buildNow(double pos, double takeover, boolean loopPending, boolean previewAsked) {
        if (loopPending && pos < takeover - 8) return false;
        return previewAsked || pos >= takeover - TAIL_LEAD;
    }

    /** previewStep's move: "seek" once the mix is armed, "late" once it waited too long, else "" (wait on). */
    static String previewMove(boolean armed, long waitedMs) {
        if (armed) return "seek";
        return waitedMs >= PREVIEW_WAIT_MS ? "late" : "";
    }

    /** Each tick, while a Preview press waits: seeks once the mix is armed, or the old jump. */
    private static void previewStep(String id, Engine e) {
        if (previewId == null) return;
        if (!previewId.equals(id) || !previewId.equals(amx.id)) {
            previewId = null;   // another song plays now
            return;
        }
        boolean armed = e != null && e.running() && !e.tookOverOnce() && amx.state.equals("armed") && id.equals(e.m.outId);
        String move = previewMove(armed, SystemClock.uptimeMillis() - previewAskedAt);
        if (move.equals("seek")) {
            previewId = null;
            if (amx.loop == null && amx.plan == null) return;
            double at = Overview.previewAt(amx.plan, amx.loop);
            Log.i(TAG, String.format(Locale.US, "overview preview: mix armed %d ms after the press, takeover at %.1f s",
                    SystemClock.uptimeMillis() - previewAskedAt, amx.takeover));
            // never back past where it plays now: the armed mix stays ahead
            if (at > lastPos) seekTo(at);
        } else if (move.equals("late")) {
            previewLate(id, "not armed within " + PREVIEW_WAIT_MS / 1000 + " s");
        }
    }

    /** The mix for [id] wasn't built for a waiting Preview: the old jump, which gives the tick time to build it. */
    private static void previewLate(String id, String why) {
        if (!previewAsked(id) || !id.equals(amx.id)) return;
        previewId = null;
        if (amx.loop == null && amx.plan == null) return;
        Log.i(TAG, "overview preview: " + why + ", the old jump");
        seekTo(Overview.previewLateAt(amx.plan, amx.loop, TAIL_LEAD));
    }

    private static double curDur() {
        try {
            Object p = PlayerTap.current();
            return p == null ? -1 : duration(p) / 1000.0;
        } catch (Throwable t) {
            return -1;
        }
    }

    /** A song's grid as the editor snaps to it (automix.js editorGrid): its end grid for the mix-out, its opening for the mix-in. */
    static double[] editorGrid(Analysis a, boolean out) {
        Planner.Grid g = a == null ? null : Planner.gridOf(out ? Planner.asOutgoing(a) : a);
        return g == null ? null : new double[]{g.downbeatSec, g.beatSec, g.bpm};
    }

    /** The coming mix, or the one playing, for the overview (crossfade.js overviewSnapshot). */
    public static Overview overview() {
        Overview o = new Overview();
        if (!enabled()) {
            o.why = "Automix v2 is off";
            return o;
        }
        Engine e = engine;
        boolean live = mixShown(e);
        String id = curId, next = nextId;
        if (!live && id == null) {
            o.why = "Nothing is playing";
            return o;
        }
        Planner.Plan plan = null;
        Planner.LoopPlan loop = null;
        boolean done = false;
        if (live) {
            plan = e.m.plan;
            loop = e.m.loopPlan;
            o.fromId = e.m.outId;
            o.toId = e.m.inId;
        } else {
            Song s = amx;
            if (next == null || next.equals(id)) {
                o.why = "Nothing queued after this song";
                return o;
            }
            done = id.equals(s.id) && "done".equals(s.state) && (!(s.dur > 0) || Math.abs(s.dur - curDur()) < 0.5);
            if (id.equals(s.id) && s.shown != null && !"done".equals(s.state) && (!(s.dur > 0) || Math.abs(s.dur - curDur()) < 0.5)) {
                loop = s.loop;
                plan = loop == null ? s.plan : null;
                o.choice = s.choice;
            }
            o.fromId = id;
            o.toId = next;
        }
        o.pairKey = o.fromId + ">" + o.toId;
        o.override = override(o.pairKey);
        if (!live && o.override != null && o.override.noTransition()) {
            o.why = "No transition: this song plays to its end, then the next from its start";
            return o;
        }
        if (app != null) {
            Analysis fa = Analyzer.get(app, o.fromId), ta = Analyzer.get(app, o.toId);
            o.outGrid = editorGrid(fa, true);
            o.inGrid = editorGrid(ta, false);
            // the editor shows and saves the override on this app's grid (mix-file.md rule 4)
            if (o.override != null && o.outGrid != null) o.override = MixOverride.fold(o.override, o.outGrid[2]).ov;
            o.outDur = fa != null ? fa.durationSec : Double.NaN;
            o.inDur = ta != null ? ta.durationSec : Double.NaN;
        }
        if (!live) {
            // editor.md §11: one row, this song before the next, then this song's addon copy (rule 6); hidden during a live mix
            String[] ids = {o.fromId, o.toId}, names = {"this song", "the next song"};
            for (int k = 0; k < 2 && o.waiting == null; k++) {
                Object[] pr = Analyzer.progress(ids[k]);
                String[] out = pr == null ? Analyzer.outcome(ids[k]) : null;
                if (pr != null) {
                    o.waiting = "Analysing " + names[k] + ": " + pr[0];
                    o.waitDone = (Float) pr[1];
                } else if (out != null && "tooLong".equals(out[0])) {
                    o.waiting = (k == 0 ? "This song" : "The next song") + " is over 15 minutes: not analysed, so no mix";
                    o.waitNoBar = true;
                } else if (out != null) {
                    o.waiting = "Analysis of " + names[k] + " failed: " + out[1];
                    o.waitNoBar = true;
                } else continue;
                o.waitingFor = ids[k];
            }
            // rule 6: this song's addon copy, after the analysis lines; never the next song's
            if (o.waiting == null && o.fromId.equals(id) && AddonSettings.on()) {
                String[] prep = AddonPrep.stageOf(id);
                boolean switching = AddonDirect.switching(id);
                o.waiting = addonStage(prep, switching, AddonPrep.losslessCopy(id));
                // paused: the copy is ready and waits, no moving bar (the PC's "Switching…" spun forever)
                if (o.waiting != null && prep == null && switching && AddonDirect.switchWaitsForPlay(id)) {
                    o.waiting = readyWhenPlays(AddonPrep.losslessCopy(id));
                    o.waitNoBar = true;
                } else if (o.waiting != null) o.waitDone = -1;
            }
            if (o.waiting == null && o.fromId.equals(id) && amx.loopPending) {
                o.waiting = "Looking for a loop mix";
                o.waitDone = -1;
            }
        }
        if (plan == null && loop == null) {
            o.why = noPlanWhy(live, done);
            return o;
        }
        o.live = live;
        o.plan = plan;
        o.loop = loop;
        if (loop != null) {
            o.x = Planner.loopSchedule(loop, 0);
            o.D = o.x.elementAt;
            o.curves = loop.curves;
        } else {
            o.D = plan.durationSec;
            o.curves = plan.curves;
        }
        String[] a = names(o.fromId), b = names(o.toId);
        if (a != null) {
            o.fromTitle = a[0];
            o.fromArtist = a[1];
        }
        if (b != null) {
            o.toTitle = b[0];
            o.toArtist = b[1];
        }
        double start = loop != null ? loop.out.loopStart : plan.mixOutTrackTime;
        double takeover = loop != null ? loop.out.loopStart : plan.mixOutTrackTime - Mix.HAND_LEAD * Mix.leadRate(plan) - ("blend".equals(plan.style) ? plan.rampSongSec : 0);
        if (live) {
            double t = e.mixNow();
            o.at = Double.isNaN(t) ? Double.NaN : t - e.m.t0;
        } else {
            try {
                Object player = PlayerTap.current();
                double pos = player == null ? -1 : position(player) / 1000.0;
                if (pos >= 0) {
                    o.at = pos - start;
                    o.left = takeover - pos;
                    o.earliest = pos + EARLIEST_LEAD;
                }
            } catch (Throwable ignored) {
            }
        }
        o.editable = !live && o.fromId.equals(id);
        // a fade planned because the analysis isn't there yet, with time left for it: only for now
        o.provisional = !live && loop == null && plan.fallback && o.waiting != null && !o.waitNoBar && o.waitingFor != null
                && (Double.isNaN(o.left) || o.left > TAIL_LEAD);
        // Morphe's crossfade is off and no mix of ours: no fade to draw
        if (!live && loop == null && plan.noFade) o.why = o.describe();
        o.previewAt = Overview.previewAt(plan, loop);
        o.previewLateAt = Overview.previewLateAt(plan, loop, TAIL_LEAD);
        if (loopKey.startsWith(o.pairKey + "|")) {
            Planner.LoopPlan lp = loopPlan;
            if ("ready".equals(loopState) && lp != null && lp.none != null) o.loopNone = lp.none;
        }
        return o;
    }

    /**
     * What the overview says with no plan to draw: a live mix with none is a plain crossfade; a song
     * whose mix is over ("done": played, or cut short by going back, playback.md rule 1) plays on with
     * no mix until it is played again from before its mix point (rule 2); else the plan is being made.
     * "Planning the mix…" only then: it stood for good over a song left "done" (rule 2).
     */
    static String noPlanWhy(boolean live, boolean done) {
        if (live) return "A plain crossfade is playing";
        if (done) return "No mix from here: this song plays to its end, then the next one";
        return "Planning the mix…";
    }

    /** Why [status] last returned null (the final phone pass looks for the line vanishing, item 6). */
    public static volatile String noStatusWhy;

    /**
     * Automix's stats-for-nerds line, as upstream's (CrossfadeController describeAutomix): the mix
     * running now, else the one planned for this song, else both songs' analysis.
     */
    public static String status() {
        if (!enabled()) {
            noStatusWhy = "automix switched off";
            return null;
        }
        String id = curId, next = nextId;
        if (id == null) {
            noStatusWhy = "no current song known";
            return null;
        }
        noStatusWhy = null;
        Engine e = engine;
        if (mixShown(e)) {
            Mix m = e.m;
            if (m.loopPlan != null) return "Automix v2 · " + (e.handedOver() ? "letting go" : "looping") + " · " + describeLoop(m.loopPlan);
            if (m.plan != null) return "Automix v2 · " + describePlan(m.plan, 0, null);
            return "Automix v2 · mixing now";
        }
        if (repeatOne()) return "Automix v2 · no mix while this song repeats";
        Song s = amx;
        Object player;
        try {
            player = PlayerTap.current();
        } catch (Throwable t) {
            player = null;
        }
        double pos = player == null ? -1 : position(player) / 1000.0, dur = player == null ? -1 : duration(player) / 1000.0;
        if (id.equals(s.id) && next != null && pos >= 0 && Math.abs(dur - s.dur) < 0.5 && !"done".equals(s.state)) {
            double in = Math.max(0, s.takeover - pos);
            if (s.loop != null) return "Automix v2 · loop mix in " + (int) Math.ceil(in) + " s · " + describeLoop(s.loop);
            Planner.Plan p = s.plan;
            if (p != null && !p.fallback && Planner.longEnough(p)) {
                return "Automix v2 · " + describePlan(p, in, s.noLoopWhy);
            }
        }
        return "Automix v2 · this song: " + label(id) + " · next: " + (next == null || next.equals(id) ? "none" : label(next));
    }

    /**
     * Why a pair has no loop mix, for the label: a saved edit other than Loop turns it off; else only
     * this pair's own loop check ([state], null when the check running is another pair's) may say
     * its audio isn't decoded yet.
     */
    static String noLoopWhy(boolean savedEdit, String state) {
        if (savedEdit) return "your saved edit (pick Loop for a loop mix)";
        return "missing".equals(state) ? "audio not decoded yet" : null;
    }

    /** Upstream's describeLoop: "out 8-bar, clear by lyrics · in 4-bar, clear by mask · 94 → 100 BPM over 3 bars". */
    static String describeLoop(Planner.LoopPlan p) {
        long from = Math.round(p.out.bpm), to = Math.round(p.in.bpm / (p.fold > 0 ? p.fold : 1));
        String tempo = from == to ? from + " BPM" : from + " → " + to + " BPM over " + p.rampBars + " bars";
        String fold = p.fold > 1 ? " (next in double time)" : p.fold < 1 ? " (next in half time)" : "";
        return "out " + side(p.out) + " · in " + side(p.in) + " · " + tempo + fold;
    }

    private static String side(Planner.LoopSide s) {
        return s.bars + "-bar, clear by " + ("lyrics".equals(s.checkedBy) ? "lyrics" : "mask");
    }

    /**
     * Upstream's line for a planned mix: "crossfading in 12 s · 12 s", "filter mix in 8 s · 4 bars",
     * "mixing now · 8 bars · next at 1.034×", with its reason and why there is no loop mix.
     */
    static String describePlan(Planner.Plan p, double inSec, String noLoop) {
        String when = inSec > 0 ? "in " + (int) Math.ceil(inSec) + " s" : "now";
        String length = p.bars > 0 ? p.bars + " bars" : String.format(Locale.ROOT, "%.1f s", p.durationSec);
        String why = p.reason != null ? " · " + p.reason : "";
        String no = noLoop != null ? " · no loop: " + noLoop : "";
        if (p.handoff) return "hand-over " + when + " · " + String.format(Locale.ROOT, "%.1f s", p.durationSec) + why + no;
        if (p.bridge) return "beatless bridge " + when + " · " + String.format(Locale.ROOT, "%.1f s", p.durationSec) + why + no;
        if (p.noFade) return "no mix: plays to its end, then the next song" + why + no;
        if ("crossfade".equals(p.style)) return "crossfading " + when + " · " + String.format(Locale.ROOT, "%.0f s", p.durationSec) + why + no;
        if ("filter".equals(p.style)) return "filter mix " + when + " · " + length + why + no;
        String stretch = Math.abs(p.rate - 1) < 0.0005 ? "same tempo" : String.format(Locale.ROOT, "next at %.3f×", p.rate);
        return "mixing " + when + " · " + length + " · " + stretch + no;
    }

    /** Upstream's per-song label: analysing… / failed / analysed (94 BPM F# major, dsp grid 0.82). */
    private static String label(String id) {
        Analysis a = app == null ? null : Analyzer.get(app, id);
        if (a == null) return Analyzer.busy(id) ? "analysing…" : "waiting";
        if (!(a.bpm > 0)) return "failed";
        String key = a.keyName != null && !a.keyName.isEmpty() ? " " + a.keyName : "";
        return String.format(Locale.ROOT, "analysed (%d BPM%s, dsp grid %.2f)", Math.round(a.bpm), key, a.gridConfidence);
    }

    private static final Engine.Listener listener = new Engine.Listener() {
        @Override
        public void onMixStarted(Engine e) {
            if (amx.id.equals(e.m.outId)) amx.state = "mixing";
            // the song this mix brings in keeps the speed it gives it (spotify-mixes.md rule 10)
            cameId = e.m.inId;
            cameFrom = e.m.outId;
            cameAt = e.m.loopPlan == null && e.m.plan != null ? e.m.plan.mixInTrackTime : 0;
            cameTo = Double.NaN;
        }

        @Override
        public void onFinished(Engine e, boolean ok, String why) {
            boolean current = engine == e;
            if (current) engine = null;
            if (e.m.inId.equals(cameId) && !e.askedNext()) cameId = cameFrom = "";   // it never came in
            else if (e.m.inId.equals(cameId)) cameTo = Math.max(cameAt, positionMs() / 1000.0);
            if (why != null && !why.equals("stale") && !why.equals("built too late")) Log.i(TAG, "mix ended" + (ok ? "" : ": " + why));
            // the moves heard, for "no effect three times running": only a mix that played to its end counts
            Planner.ended(e.m.plan, e.m.loopPlan != null, ok, e.handedOver());
            // a build thrown away changes nothing: a newer one for the same song may be under way
            if (current && amx.id.equals(e.m.outId)) {
                amx.state = stateAfterMix(e.tookOverOnce(), ok, e.calledOffByListener(), e.askedNext());
                if (amx.state.equals("idle") && e.tookOverOnce()) Log.i(TAG, "the listener called the mix off on " + amx.id + ": planned again from where it is");
            }
        }
    };

    /**
     * The song's state once its mix ends: "done" (no mix planned for it again until rule 2 sees it
     * played from before its mix point) or "idle" (planned again from where it is now).
     * <ul>
     * <li>not taken over (a seek past its takeover): planned again from here;</li>
     * <li>played to its end, or cut short by the queue (going back, rule 1; a skip): done;</li>
     * <li>called off by the listener on the playing song, before our Next (their pause, rule 5; their
     * seek): not marked (rule 2, "a mix the listener calls off never marks the outgoing song"), so
     * planned again from where the player is. It had stayed "done" past its mix point, and the
     * overview said "Planning the mix…" for good (2026-11-29, ■ 7 s into Vaina Loca's loop mix).</li>
     * </ul>
     */
    static String stateAfterMix(boolean tookOver, boolean ok, boolean byListener, boolean askedNext) {
        if (!tookOver) return "idle";
        if (!ok && byListener && !askedNext) return "idle";
        return "done";
    }

    /** Each song's sung spans from synced lyrics, or null (the vocal mask) when it has none. */
    private static Planner.Sung sung(String id, String next) {
        Planner.Sung s = new Planner.Sung();
        double[][] a = SungLyrics.cached(app, id), b = next != null ? SungLyrics.cached(app, next) : null;
        s.out = a != null && a.length > 0 ? a : null;
        s.in = b != null && b.length > 0 ? b : null;
        return s;
    }

    /**
     * The loop mix's sung spans: the same lyrics read as the baseline reads them (loopSpansFromLines). A music
     * video's lyrics aren't timed on its audio: its vocal mask (null) instead (the extension's loopSungSpans).
     */
    private static Planner.Sung loopSung(String id, String next, Analysis from, Analysis to) {
        Planner.Sung s = new Planner.Sung();
        double[][] a = SungLyrics.cachedLoop(app, id), b = next != null ? SungLyrics.cachedLoop(app, next) : null;
        s.out = a != null && a.length > 0 && !from.musicVideo ? a : null;
        s.in = b != null && b.length > 0 && !to.musicVideo ? b : null;
        return s;
    }

    /**
     * Automix v2's kick lock (crossfade.js kickLockFor): the next song's cue moved so both songs' kicks
     * land together, a few ms, or up to half a beat where its measured beats say so; read from the decoded end and opening. The plan as it was when
     * there is nothing to move or the audio is missing.
     */
    private static Planner.Plan kickLocked(Planner.Plan p, String id, String next) {
        if (p.windowIn && "blend".equals(p.style)) {
            Log.i(TAG, "kick lock: none (the mix-in was placed in the editor)");
            return p;
        }
        if (!Planner.kickLockAllowed(p) || !(p.beatSec > 0)) return p;
        try {
            long t = SystemClock.elapsedRealtime();
            double b = p.beatSec, span = p.durationSec * 1.2 + 10 * b + 1;
            Analyzer.Pcm tail = Analyzer.tail(app, id), head = Analyzer.head(app, next);
            if (tail == null || head == null) {
                Log.i(TAG, "kick lock: no decoded audio");
                return p;
            }
            double oFrom = Math.max(0, p.mixOutTrackTime - 10 * b - 1), iFrom = Math.max(0, p.mixInTrackTime - 10 * b - 1);
            float[][] o = tail.read(oFrom, p.mixOutTrackTime + span), i = head.read(iFrom, p.mixInTrackTime + span);
            if (o[0].length == 0 || i[0].length == 0) {
                Log.i(TAG, "kick lock: no decoded audio there");
                return p;
            }
            KickLock.Side os = KickLock.kickSource(o, tail.rate, tail.fromSec((long) Math.floor(oFrom * tail.rate)), 0, Double.POSITIVE_INFINITY);
            KickLock.Side is = KickLock.kickSource(i, head.rate, head.fromSec((long) Math.floor(iFrom * head.rate)), 0, Double.POSITIVE_INFINITY);
            KickLock.Result k = KickLock.kickLock(p, os, is);
            Log.i(TAG, (k == null ? "kick lock: not a blend" : k.toString()) + " (" + (SystemClock.elapsedRealtime() - t) + " ms)");
            if (k == null || k.none != null) return p;
            Planner.Plan q = p.copy();
            q.mixInTrackTime += k.shift;
            // Auto's own cue to B's hook moves with it (versions.md "Auto's tools" rule 6); a mix file's stays as written
            if (p.tools != null && p.tools.cue && p.cuesIn != null) {
                q.cuesIn = new double[p.cuesIn.length][];
                for (int c = 0; c < p.cuesIn.length; c++) {
                    q.cuesIn[c] = p.cuesIn[c].clone();
                    q.cuesIn[c][1] += k.shift;
                }
            }
            q.kick = k;
            return q;
        } catch (Throwable e) {
            Log.w(TAG, "kick lock failed", e);
            return p;
        }
    }

    private static void prepareLoop(String id, String next, Analysis from, Analysis to, double pos, Planner.Sung sung, String key) {
        loopKey = key;
        loopState = "loading";
        loopPlan = null;
        new Thread(() -> {
            String state = "none";
            Planner.LoopPlan plan = null;
            long retryAt = 0;
            try {
                Analysis cur = Planner.asOutgoing(from);
                if (!Planner.gridOk(cur) || !Planner.gridOk(to)) {
                    Log.i(TAG, "no loop mix for this pair: beat grid too weak");
                } else {
                    Planner.Audio outAudio = audio(Analyzer.tail(app, id), cur.durationSec - Planner.OUT_REGION_SEC, cur.durationSec, cur.durationSec);
                    Planner.Audio inAudio = audio(Analyzer.head(app, next), 0, Planner.IN_REGION_SEC, to.durationSec);
                    if (outAudio == null || inAudio == null) {
                        // offline the audio can't be fetched: ask again every 30 s instead (crossfade meanwhile)
                        boolean offline = Features.offline();
                        Log.i(TAG, "no loop mix for this pair yet: decoded audio missing, trying again in " + (offline ? "30 s (offline)" : "5 s"));
                        state = "missing";
                        retryAt = SystemClock.elapsedRealtime() + (offline ? 30_000 : 5000);
                    } else {
                        Log.i(TAG, "sung parts from " + (sung.out != null ? "synced lyrics" : "the vocal mask") + " (playing song) and "
                                + (sung.in != null ? "synced lyrics" : "the vocal mask") + " (next song)");
                        plan = Planner.planLoopMix(cur, outAudio, to, inAudio, pos + Planner.LOOP_SETUP_SEC, sung);
                        if (plan == null || plan.none != null) {
                            Log.i(TAG, "no loop mix for this pair: " + (plan == null ? "no beat grid to loop on" : plan.none));
                            if (plan != null && plan.none.contains("opening of the next song")) Log.i(TAG, Planner.openingWhy(to, inAudio, sung.in));
                            plan = null;
                        } else {
                            state = "ready";
                            Log.i(TAG, "loop mix ready: " + plan);
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "loop mix preparation failed", t);
            }
            if (key.equals(loopKey)) {
                // Set only for the pair still wanted: a late thread of an earlier pair would move
                // the current pair's retry time.
                loopRetryAt = retryAt;
                loopPlan = plan;
                loopState = state;
            }
        }, "Automix-loop").start();
    }

    /** A song's decoded stretch for the loop search: its left channel's loudness (automix.js rms). */
    private static Planner.Audio audio(Analyzer.Pcm pcm, double from, double to, double duration) throws Exception {
        if (pcm == null) return null;
        short[] left = pcm.left(from, to);
        double sr = pcm.rate;
        long first = Math.max(pcm.firstFrame, (long) Math.floor(from * sr));
        return new Planner.Audio() {
            @Override
            public double duration() {
                return duration;
            }

            @Override
            public double rms(double a, double b) {
                long i0 = Math.max(0, (long) Math.floor(a * sr)), i1 = (long) Math.floor(b * sr);
                double ss = 0;
                int n = 0;
                for (long i = i0; i < i1; i += 16) {
                    long k = i - first;
                    if (k < 0 || k >= left.length) continue;
                    double x = left[(int) k] / 32768f;
                    ss += x * x;
                    n++;
                }
                return n > 0 ? Math.sqrt(ss / n) : 0;
            }
        };
    }

    // ---------------------------------------------------------------------------------------------
    // YT's player and the screen

    private static volatile Method posMethod, durMethod, stateMethod;

    /** The length of the song YT's player has now, or -1 (no player yet). */
    public static long durationMs() {
        try {
            Object p = PlayerTap.current();
            return p == null ? -1 : duration(p);
        } catch (Throwable t) {
            return -1;
        }
    }

    /** YT's player position now, or -1 (no player yet). */
    public static long positionMs() {
        try {
            Object p = PlayerTap.current();
            return p == null ? -1 : position(p);
        } catch (Throwable t) {
            return -1;
        }
    }

    static long position(Object player) {
        try {
            // read once: another thread may swap the cache for another player's class meanwhile
            Method m = posMethod;
            if (m == null || m.getDeclaringClass() != player.getClass()) posMethod = m = player.getClass().getMethod("patch_getCurrentPosition");
            return (long) m.invoke(player);
        } catch (Throwable t) {
            return -1;
        }
    }

    /** The player has the song's data to play from here (its own state: READY). True when it can't be read. */
    static boolean hasData(Object player) {
        try {
            Method m = stateMethod;
            if (m == null || m.getDeclaringClass() != player.getClass()) stateMethod = m = player.getClass().getMethod("patch_getPlaybackState");
            return (int) m.invoke(player) == 3;
        } catch (Throwable t) {
            return true;
        }
    }

    static long duration(Object player) {
        try {
            Method m = durMethod;
            if (m == null || m.getDeclaringClass() != player.getClass()) durMethod = m = player.getClass().getMethod("patch_getDuration");
            return (long) m.invoke(player);
        } catch (Throwable t) {
            return -1;
        }
    }

    private static String lastHold;

    /**
     * Why no mix is made now, or null (playback.md): the sleep timer set to "end of song" (Morphe's
     * crossfade hears it, CrossfadePatch.onSleepTimerStateChanged), or a playback speed other than x1
     * (Morphe's "Playback speed"; the phone's plans aren't converted by the speed, so it mixes nothing).
     */
    private static String hold() {
        try {
            java.lang.reflect.Field f = Class.forName(MORPHE_CROSSFADE).getDeclaredField("sleepTimerEndOfTrack");
            f.setAccessible(true);
            if (f.getBoolean(null)) return "the sleep timer stops at the end of this song";
        } catch (Throwable t) {
            missing("CrossfadePatch.sleepTimerEndOfTrack", t);
        }
        int pct = morpheSpeedPct();
        if (pct < 0) return "Morphe's pitch is changed (mixes are planned at x1)";
        if (pct != 100) return String.format(Locale.US, "playback speed x%.2f (mixes are planned at x1)", pct / 100f);
        return null;
    }

    /** Morphe targets read by reflection that this Morphe lacks: each logged once. */
    private static final java.util.Set<String> missingLogged = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    /** A Morphe class or field automix reads is missing (renamed in a new Morphe): logged once, its fallback used. */
    private static void missing(String what, Throwable t) {
        if (missingLogged.add(what)) Log.w(TAG, "Morphe's " + what + " can't be read (" + t + "): automix goes on without it");
    }

    // ---------------------------------------------------------------------------------------------
    // each song's playlist speed (spotify-mixes.md rule 10)

    /**
     * The progress row's addon line (editor.md §11 rule 6), without its ellipsis (the row adds it to
     * an indeterminate bar), or null. [prep]: AddonPrep.stageOf; [switching]: our player started and
     * not heard yet; [lossless]: the copy it switches to.
     */
    static String addonStage(String[] prep, boolean switching, boolean lossless) {
        if (prep != null) {
            String copy = "lossless".equals(prep[1]) ? "the lossless copy" : "the addon's copy";
            switch (prep[0]) {
                case AddonPrep.FETCHING:
                    return "Getting " + copy;
                case AddonPrep.FITTING:
                    return "Lining up " + copy + " with YouTube's";
                default:
                    return "Asking your addons";
            }
        }
        return switching ? "Switching to " + (lossless ? "the lossless copy" : "the addon's copy") : null;
    }

    /** The take-over's line while paused (editor.md §11 rule 6 [all]): a still row, no bar. */
    static String readyWhenPlays(boolean lossless) {
        return (lossless ? "The lossless copy" : "The addon's copy") + " is ready: it takes over when the song plays";
    }

    /** The song the last mix brought in, and the one it came from. */
    private static volatile String cameId = "", cameFrom = "";
    /** The speed this code put on YT's player for a song's playlist speed (0: none). */
    private static float speedSet;

    /** A song's speed while it plays: the one the mix that brought it in gives it, else the one the mix taking it out gives it, else 1. */
    static double songSpeed(String id, String next) {
        MixOverride in = id.equals(cameId) ? override(cameFrom + ">" + id) : null;
        return MixOverride.songSpeed(in, next != null ? override(id + ">" + next) : null);
    }

    /**
     * Between mixes, YT's player plays the song at its playlist speed, pitch kept; never over a speed
     * the user set in Morphe's Playback speed (that song isn't mixed either, hold()).
     */
    private static void playSpeed(Object player, String id, String next) {
        if (morpheSpeedPct() != 100) return;
        double want = songSpeed(id, next);
        float now = Engine.speedOf(player);
        boolean off = Math.abs(want - 1) >= 1e-4;
        if (off && Math.abs(now - want) > 1e-6) {
            Engine.speed(player, (float) want);
            speedSet = (float) want;
            Log.i(TAG, String.format(Locale.US, "%s plays at its playlist speed x%.5f", id, want));
        } else if (off) {
            speedSet = (float) want; // the mix that brought it in left it at that speed: ours to undo too
        } else if (!off && speedSet != 0 && Math.abs(now - 1) > 1e-6 && Math.abs(now - speedSet) < 1e-6) {
            Engine.speed(player, 1f);
            speedSet = 0;
        }
    }

    /** Automix switched off while a song plays at its playlist speed: back to x1 (playback.md, crossfade switched off). */
    private static void normalSpeed() {
        if (speedSet == 0 || mixRunning()) return;
        Object player;
        try {
            player = PlayerTap.current();
        } catch (Throwable t) {
            return;
        }
        if (player == null) return;
        if (Math.abs(Engine.speedOf(player) - speedSet) < 1e-6) {
            Engine.speed(player, 1f);
            Log.i(TAG, "automix is off: the song goes back from its playlist speed to x1");
        }
        speedSet = 0;
    }

    /**
     * Morphe's Playback speed in percent (100: x1, also when it can't be read or is turned off).
     * Morphe 2.6.0 keeps it as a factor (FloatSetting, 1.0) behind PLAYBACK_SPEED_ENABLED, with a
     * pitch of its own (PLAYBACK_PITCH); up to 2.5.0 it was a percent (IntegerSetting, 100). A pitch
     * other than x1 counts like a set speed: Morphe is shaping the sound, so automix leaves it alone (-1).
     */
    private static int morpheSpeedPct() {
        try {
            Class<?> settings = Class.forName("app.morphe.extension.music.settings.Settings");
            Boolean on = (Boolean) setting(settings, "PLAYBACK_SPEED_ENABLED");
            if (on != null && !on) return 100;
            Object speed = setting(settings, "PLAYBACK_SPEED");
            if (speed == null) return 100;
            int pct = speed instanceof Float || speed instanceof Double
                    ? Math.round(((Number) speed).floatValue() * 100) : ((Number) speed).intValue();
            if (pct == 100) {
                Object pitch = setting(settings, "PLAYBACK_PITCH");
                if (pitch instanceof Number && Math.abs(((Number) pitch).floatValue() - 1f) > 1e-3) return -1;
            }
            return pct;
        } catch (Throwable t) {
            missing("Settings.PLAYBACK_SPEED", t);
            return 100;
        }
    }

    /** A Morphe setting's value, or null when this Morphe has no such field. */
    private static Object setting(Class<?> settings, String name) throws ReflectiveOperationException {
        Object s;
        try {
            s = settings.getField(name).get(null);
        } catch (NoSuchFieldException e) {
            return null;
        }
        return s.getClass().getMethod("get").invoke(s);
    }

    private static boolean repeatOne() {
        try {
            java.lang.reflect.Field f = Class.forName(MORPHE_CROSSFADE).getDeclaredField("repeatSingleActive");
            f.setAccessible(true);
            return f.getBoolean(null);
        } catch (Throwable t) {
            missing("CrossfadePatch.repeatSingleActive", t);
            return false;
        }
    }

    static void toast(String text) {
        main.post(() -> {
            try {
                Toast.makeText(app, text, Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        });
    }

    /** YT's player from silent to full over [sec] (through the gate, which lets it pass). */
    static void rampVolume(Object player, double sec) {
        long t0 = SystemClock.elapsedRealtime();
        // about 6 steps for a short rise (30 ms: 5 ms apart), never under 5 ms or over 30 ms apart
        long tick = Math.max(5L, Math.min(30L, Math.round(sec * 1000 / 6)));
        main.post(new Runnable() {
            @Override
            public void run() {
                double f = Math.min(1, (SystemClock.elapsedRealtime() - t0) / (sec * 1000));
                Engine.setVolume(player, (float) Math.sin(f * Math.PI / 2) * Engine.ytVolume(player));
                if (f < 1) main.postDelayed(this, tick);
            }
        });
    }
}
