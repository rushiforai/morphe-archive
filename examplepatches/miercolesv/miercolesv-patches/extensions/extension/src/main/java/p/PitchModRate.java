package p;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Drives libpmshim.so (vinyl-style song speed). Fed by every PlayerState Spotify builds
 * (track changes, preview, queue), so it works with the app in the background too.
 *
 *  - setRatio: speed of what is audible now: the song's item.speed, the preview speed
 *    while a speed preview runs, otherwise 1.0. Native resamples by it.
 *  - addSongSpeed: saved speeds of the current, previous and next tracks. Native tells
 *    the engine 1.0 instead of these speeds; podcast speeds never match.
 *  - setPreview: a speed preview is about to start; its engine requests are neutralized.
 *
 * Preview (v11): the ratio follows the slider as soon as SpeedPreview.q runs. On the
 * phone (v10 logs) the preview's PlayerState is not in "spotify:speed-control:preview"
 * and its track has no item.pitch, so v10 set the ratio to 1.0 and the preview played
 * unchanged. Now, once a preview starts, it is considered running until a playing state
 * shows the real song again: its track has item.pitch (saved speed), or the context
 * differs from the one the preview played in.
 *
 * Any song (v12): speeds set with the slider (PitchModMenu) are stored on the phone in
 * SharedPreferences "pitchmod": "song:<uri>" per song, "global" for all songs. The audible
 * song plays at, in order: its own speed, its playlist speed (item.speed), the global speed
 * (songs only, never podcasts), 1.0. These speeds never reach the engine: it plays at 1.0
 * and the resampler does the rest.
 *
 * Vocals (v14): per song ("vox:<uri>") or for all songs ("voxall"): 0 normal, 1 remove
 * (instrumental), 2 only vocals. Native center cut; its stage runs while any song or the
 * all-songs setting uses it (it adds ~43 ms latency, so it is not switched per track).
 *
 * Update resistance: no compile-time references to Spotify's obfuscated classes. PlayerState
 * and ContextTrack (kept names) are read by reflection; callbacks and settings rows use the
 * names the patch found in this build (PitchModNames).
 */
public final class PitchModRate {
    private static final String PREVIEW_PREFIX = "spotify:speed-control";
    private static final long GUARD_NS = 500_000_000L;   // ignore song states this soon after a slider move
    private static boolean loaded;
    private static float previewSpeed = 1f;
    private static boolean previewActive;
    private static String previewCtx;                    // context of the first playing state of the preview
    private static long previewAt;
    private static long lastTimestamp;
    private static float current = -1f;
    private static String lastLog;
    private static WeakReference<Activity> activity;
    private static SharedPreferences prefs;
    private static final HashMap<String, Float> own = new HashMap<String, Float>();
    private static float global = 1f;
    private static final HashMap<String, Integer> ownVox = new HashMap<String, Integer>();
    private static int globalVox;
    private static int curVox = -1;
    private static boolean curStage;
    private static boolean triedEarly;
    private static String curUri;             // last playing track and its metadata
    private static Map<?, ?> curMeta;

    static {
        try { System.loadLibrary("pmshim"); loaded = true; }
        catch (Throwable t) { Log.w("PitchMod", "libpmshim not loaded", t); }
    }

    private static native void setRatio(float ratio);
    private static native void setPreview();
    private static native void addSongSpeed(float speed);
    private static native void setVocals(int on, int mode);

    /** Called from SpeedPreview.q, before the preview request reaches the engine. */
    public static synchronized void onPreview(double speed) {
        if (!loaded) return;
        previewSpeed = (float) speed;
        if (!previewActive) previewCtx = null;
        previewActive = true;
        previewAt = System.nanoTime();
        setPreview();
        apply(previewSpeed);
    }

    /** Called at the end of the AutoValue_PlayerState constructor. */
    public static synchronized void onState(Object s) {
        if (!loaded || s == null) return;
        if (prefs == null && !triedEarly) { triedEarly = true; loadEarly(); }
        try {
            Object track = unwrap(call(s, "track"));
            register(track);
            registerAll(call(s, "nextTracks"), 3);
            registerAll(call(s, "prevTracks"), 2);
            String ctx = (String) call(s, "contextUri");
            Map<?, ?> m = metadata(track);
            boolean playing = (Boolean) call(s, "isPlaying") && !(Boolean) call(s, "isPaused") && track != null;
            boolean hasPitch = m != null && m.get("item.pitch") != null;
            logState(ctx, playing, m);
            if (!playing) return;
            long ts = (Long) call(s, "timestamp");
            if (ts < lastTimestamp) return;         // stale copy of an older state
            lastTimestamp = ts;
            if (ctx != null && ctx.startsWith(PREVIEW_PREFIX)) { previewActive = true; apply(previewSpeed); return; }
            curUri = (String) call(track, "uri");
            curMeta = m;
            if (previewActive) {
                boolean early = System.nanoTime() - previewAt < GUARD_NS;
                if (previewCtx == null && !hasPitch) previewCtx = String.valueOf(ctx);
                boolean ended = hasPitch ? !early : previewCtx != null && !previewCtx.equals(String.valueOf(ctx));
                if (!ended) { apply(previewSpeed); return; }
                previewActive = false;
                Log.d("PitchMod", "preview ended");
            }
            apply(speedFor(curUri, m));
            applyVox(voxFor(curUri), false);
        } catch (Throwable t) {
            Log.w("PitchMod", "onState failed", t);
        }
    }

    // ---- PlayerState / ContextTrack by reflection -----------------------------------

    private static final HashMap<String, Method> methods = new HashMap<String, Method>();
    private static Method optionalValue;

    /** Public no-argument method [name] of o (PlayerState and ContextTrack keep their names). */
    private static Object call(Object o, String name) throws Exception {
        String key = o.getClass().getName() + "." + name;
        Method m = methods.get(key);
        if (m == null) {
            m = o.getClass().getMethod(name);
            m.setAccessible(true);
            methods.put(key, m);
        }
        return m.invoke(o);
    }

    private static boolean isTrack(Object o) {
        return o != null && o.getClass().getName().contains("ContextTrack");
    }

    /**
     * The ContextTrack inside track()'s optional (an obfuscated Guava-style Optional): its
     * no-argument method returning Object that yields a ContextTrack; null when absent.
     */
    private static Object unwrap(Object opt) {
        if (opt == null || isTrack(opt)) return opt;
        try {
            if (optionalValue != null && optionalValue.getDeclaringClass().isInstance(opt)) return optionalValue.invoke(opt);
        } catch (Throwable absent) {
            return null;
        }
        for (Method m : opt.getClass().getMethods()) {
            if (m.getParameterTypes().length != 0 || m.getReturnType() != Object.class || m.getDeclaringClass() == Object.class) continue;
            try {
                m.setAccessible(true);
                Object v = m.invoke(opt);
                if (isTrack(v)) { optionalValue = m; return v; }
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static Map<?, ?> metadata(Object track) {
        try { return track == null ? null : (Map<?, ?>) call(track, "metadata"); }
        catch (Throwable t) { return null; }
    }

    /** Speed of a track: own speed, playlist speed, global speed (songs only), 1.0. */
    private static float speedFor(String uri, Map<?, ?> m) {
        Float s = uri != null ? own.get(uri) : null;
        if (s != null) return s;
        Object item = m != null && m.get("item.pitch") != null ? m.get("item.speed") : null;
        if (item != null) return Float.parseFloat(item.toString());
        return isSong(uri) ? global : 1f;
    }

    private static boolean isSong(String uri) {
        return uri != null && (uri.startsWith("spotify:track:") || uri.startsWith("spotify:local:"));
    }

    // ---- slider (PitchModMenu) -------------------------------------------------------

    /** Called from SpotifyMainActivity.onResume. */
    public static void onActivity(Activity a) {
        activity = new WeakReference<Activity>(a);
        load(a);
    }

    static Activity activity() {
        return activity != null ? activity.get() : null;
    }

    private static final ThreadLocal<Object> pendingMenu = new ThreadLocal<Object>();

    /**
     * Click callback of the song menu item for a track's TrackMetadata, or null to leave the
     * item out (not a song). Also kept for pendingMenu(): where Spotify builds the item in a
     * separate factory, the factory takes it from there.
     */
    public static Object menuFor(Object meta) {
        Class<?> fn = PitchModNames.cls("menuFn");
        String link = protoString(meta, "getLink", "link_");
        if (!loaded || !isSong(link) || fn == null) { pendingMenu.remove(); return null; }
        final PitchModMenu sheet = new PitchModMenu(link, protoString(meta, "getName", "name_"));
        Object cb = PitchModNames.callback(new PitchModNames.Call() {
            public Object call(Object[] args) { sheet.open(); return PitchModNames.unit(); }
        }, fn);
        pendingMenu.set(cb);
        return cb;
    }

    /** The callback menuFor() just made on this thread, or null (then the item keeps Spotify's). */
    public static Object pendingMenu() {
        Object cb = pendingMenu.get();
        pendingMenu.remove();
        return cb;
    }

    /** A string field of a protobuf message: its getter, else the field itself. */
    private static String protoString(Object msg, String getter, String field) {
        if (msg == null) return null;
        try { return (String) msg.getClass().getMethod(getter).invoke(msg); } catch (Throwable ignored) { }
        for (Class<?> k = msg.getClass(); k != null; k = k.getSuperclass()) {
            try { Field f = k.getDeclaredField(field); f.setAccessible(true); return (String) f.get(msg); }
            catch (Throwable ignored) { }
        }
        return null;
    }

    static synchronized float speedForLink(String link) {
        return speedFor(link, link != null && link.equals(curUri) ? curMeta : null);
    }

    static synchronized float globalSpeed() {
        return global;
    }

    /**
     * Slider moved: heard at once if it applies to the playing song. link == null is the
     * global speed: heard if the playing song is a song without its own or playlist speed.
     */
    static synchronized void preview(String link, float s) {
        if (previewActive || curUri == null) return;
        if (link != null ? link.equals(curUri) : usesGlobal(curUri, curMeta)) apply(s);
    }

    private static boolean usesGlobal(String uri, Map<?, ?> m) {
        return isSong(uri) && !own.containsKey(uri) && (m == null || m.get("item.pitch") == null);
    }

    // ---- Settings > Playback row -----------------------------------------------------

    /**
     * Called with the Playback section's rows (gapless, automix, crossfade) just before the
     * section is built; returns them plus a "Song speed" row. The
     * rows are Spotify's own row type with the action component the Equalizer row uses: no
     * URI to open, the click runs our action. Types come from the patch (PitchModNames,
     * found from the Equalizer row); if they do not have the expected shape, no rows are added.
     */
    public static Object[] settingsRows(Object[] rows) {
        try {
            Constructor<?> rowC = PitchModNames.ctor("row");
            Constructor<?> actionC = PitchModNames.ctor("rowAction");
            Constructor<?> analyticsC = PitchModNames.ctor("rowAnalytics");
            Constructor<?> callbacksC = PitchModNames.ctor("rowCallbacks");
            if (rowC == null || actionC == null || analyticsC == null || callbacksC == null) {
                Log.w("PitchMod", "settings rows: types not found in this build", null);
                return rows;
            }
            Class<?>[] p = rowC.getParameterTypes();
            Class<?>[] c = callbacksC.getParameterTypes();
            Class<?>[] a = analyticsC.getParameterTypes();
            boolean shape = p.length == 13 && p[0] == String.class && p[1] == Integer.class && p[2] == String.class
                    && p[3] == Integer.class && p[5] == Integer.class && p[11] == Map.class && p[12] == int.class
                    && p[10].isAssignableFrom(actionC.getDeclaringClass())
                    && c.length == 3 && c[0] == boolean.class && a.length == 2 && a[0] == int.class && a[1] == boolean.class;
            if (!shape) { Log.w("PitchMod", "settings rows: unexpected row type " + rowC, null); return rows; }
            Object group = null;
            for (Object r : rows) if (group == null) group = fieldOfType(r, p[8]);
            if (group == null) { Log.w("PitchMod", "settings rows: no group", null); return rows; }

            String title = !loaded ? "Song speed: inactive (native library missing, reinstall normally)"
                    : String.format(java.util.Locale.US, "Song speed: %.2f\u00d7", global)
                    + (globalVox == 1 ? " \u00b7 no vocals" : globalVox == 2 ? " \u00b7 vocals only" : "");
            final PitchModMenu sheet = new PitchModMenu(null, null);
            // defaults mask: no icon (2), no keyword (16), no description (64, 256, 512),
            // no extra (2048), always visible (4096), default badge (16384), no extras map (65536)
            int mask = 2 | 16 | 64 | 256 | 512 | 2048 | 4096 | 16384 | 65536;
            Object speedRow = rowC.newInstance("pitchmodSongSpeed", null, title, null, null, null, null, null,
                    group, null, action(actionC, analyticsC, callbacksC, new Runnable() { public void run() { sheet.open(); } }), null, mask);
            Object[] out = (Object[]) Array.newInstance(rows.getClass().getComponentType(), rows.length + 1);
            System.arraycopy(rows, 0, out, 0, rows.length);
            out[rows.length] = speedRow;
            Log.d("PitchMod", "settings row added (" + title + ")");
            return out;
        } catch (Throwable t) {
            Log.w("PitchMod", "settings row failed", t);
            return rows;
        }
    }

    /** Settings action component: callbacks object answers "URI to open" with null, clicks run [r]. */
    private static Object action(Constructor<?> actionC, Constructor<?> analyticsC, Constructor<?> callbacksC,
                                 final Runnable r) throws Exception {
        Class<?>[] c = callbacksC.getParameterTypes();
        Object callbacks = PitchModNames.callback(new PitchModNames.Call() {
            public Object call(Object[] args) {
                if (args.length <= 1) return null;          // URI to open: none
                r.run();                                     // click (row, id, view, continuation)
                return PitchModNames.unit();
            }
        }, c[1] == c[2] ? new Class<?>[]{c[1]} : new Class<?>[]{c[1], c[2]});
        Object analytics = analyticsC.newInstance(0x1f, false);
        return actionC.newInstance(analytics, callbacksC.newInstance(false, callbacks, callbacks));
    }

    /** Saves speed and vocals. A song's vocals are stored only when they differ from all songs'. */
    static synchronized void save(String link, boolean all, float s, int vox) {
        if (all) { global = s; globalVox = vox; } else own.put(link, s);
        store(all ? "global" : "song:" + link, all && Math.abs(s - 1f) < 1e-4f ? null : Float.valueOf(s));
        if (all) storeInt("voxall", vox == 0 ? null : Integer.valueOf(vox));
        else {
            if (vox == globalVox) ownVox.remove(link); else ownVox.put(link, vox);
            storeInt("vox:" + link, vox == globalVox ? null : Integer.valueOf(vox));
        }
        Log.d("PitchMod", "speed saved: " + (all ? "all songs" : link) + " x" + s + " vocals " + vox);
    }

    static synchronized void reset(String link, boolean all) {
        if (all) { global = 1f; globalVox = 0; } else { own.remove(link); ownVox.remove(link); }
        store(all ? "global" : "song:" + link, null);
        storeInt(all ? "voxall" : "vox:" + link, null);
        Log.d("PitchMod", "speed reset: " + (all ? "all songs" : link));
    }

    /** Dialog closed: back to the playing song's stored speed and vocals. */
    static synchronized void refresh() {
        if (previewActive || curUri == null) return;
        apply(speedFor(curUri, curMeta));
        applyVox(voxFor(curUri), false);
    }

    static synchronized int voxForLink(String link) {
        return voxFor(link);
    }

    static synchronized int globalVox() {
        return globalVox;
    }

    /** Vocals choice moved in the sheet: heard at once if it applies to the playing song. */
    static synchronized void previewVox(String link, int mode) {
        if (curUri == null) return;
        if (link != null ? link.equals(curUri) : isSong(curUri) && !ownVox.containsKey(curUri)) applyVox(mode, true);
    }

    private static int voxFor(String uri) {
        if (!isSong(uri)) return 0;
        Integer v = ownVox.get(uri);
        return v != null ? v : globalVox;
    }

    /** Stage runs while anything uses it (or a preview needs it), so tracks switch without a gap. */
    private static void applyVox(int mode, boolean previewing) {
        boolean stage = globalVox != 0 || (previewing && mode != 0);
        if (!stage) for (Integer v : ownVox.values()) if (v != 0) { stage = true; break; }
        if (mode == curVox && stage == curStage) return;
        curVox = mode; curStage = stage;
        Log.d("PitchMod", "vocals -> " + (mode == 1 ? "removed" : mode == 2 ? "only" : "normal") + (stage ? "" : " (stage off)"));
        setVocals(stage ? 1 : 0, mode);
    }

    private static void store(String key, Float v) {
        if (prefs == null) { Log.w("PitchMod", "speed not stored: no preferences", null); return; }
        SharedPreferences.Editor e = prefs.edit();
        if (v == null) e.remove(key); else e.putFloat(key, v);
        e.apply();
    }

    private static void storeInt(String key, Integer v) {
        if (prefs == null) return;
        SharedPreferences.Editor e = prefs.edit();
        if (v == null) e.remove(key); else e.putInt(key, v);
        e.apply();
    }

    private static synchronized void load(Context c) {
        if (prefs != null || c == null) return;
        try {
            prefs = c.getApplicationContext().getSharedPreferences("pitchmod", Context.MODE_PRIVATE);
            for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                Object v = e.getValue();
                if (v instanceof Integer) {
                    if (e.getKey().equals("voxall")) globalVox = (Integer) v;
                    else if (e.getKey().startsWith("vox:")) ownVox.put(e.getKey().substring(4), (Integer) v);
                    continue;
                }
                if (!(v instanceof Float)) continue;
                if (e.getKey().equals("global")) global = (Float) v;
                else if (e.getKey().startsWith("song:")) own.put(e.getKey().substring(5), (Float) v);
            }
            Log.d("PitchMod", "speeds loaded: " + own.size() + " songs, all songs x" + global
                    + ", vocals " + ownVox.size() + " songs, all songs " + globalVox);
        } catch (Throwable t) {
            Log.w("PitchMod", "speeds not loaded", t);
        }
    }

    /** Player states can come before any activity: read the speeds through the app. */
    private static void loadEarly() {
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            if (app instanceof Context) load((Context) app);
        } catch (Throwable t) { /* onActivity loads them later */ }
    }

    /** First non-null field of [o] (or its superclasses) whose type is [type]. */
    private static Object fieldOfType(Object o, Class<?> type) {
        for (Class<?> k = o.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || !type.isAssignableFrom(f.getType())) continue;
                try { f.setAccessible(true); Object v = f.get(o); if (v != null) return v; } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    /** One line per distinct state, so a preview can be traced in logcat. */
    private static void logState(String ctx, boolean playing, Map<?, ?> m) {
        String line = "state ctx=" + ctx + " playing=" + playing + " preview=" + previewActive
                + (m == null ? "" : " item.speed=" + m.get("item.speed") + " item.pitch=" + m.get("item.pitch")
                + " audio.pitch_factor=" + m.get("audio.pitch_factor"));
        if (line.equals(lastLog)) return;
        lastLog = line;
        Log.d("PitchMod", line);
    }

    private static void registerAll(Object list, int max) {
        if (!(list instanceof List)) return;
        List<?> tracks = (List<?>) list;
        for (int i = 0; i < tracks.size() && i < max; i++) register(tracks.get(i));
    }

    private static void register(Object t) {
        if (!isTrack(t)) return;
        Map<?, ?> m = metadata(t);
        Object s = m != null ? m.get("item.speed") : null;
        if (s != null) addSongSpeed(Float.parseFloat(s.toString()));
    }

    private static void apply(float r) {
        if (Math.abs(r - current) < 1e-5f) return;
        current = r;
        Log.d("PitchMod", "ratio -> " + r);
        setRatio(r);
    }
}
