package app.tikkamasalla.stremio.subs;

import android.app.Activity;
import android.app.Application;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * "Load subtitles from device": adds a "Load from device" language group to the player's Subtitles panel.
 * Tapping it opens the system file picker; the picked .srt / .smi / .ass / .ssa / .vtt file is converted to
 * UTF-8 (SAMI to SRT), copied to the app cache and handed to the current engine (ExoPlayer, mpv, VLC)
 * through the app's own add-external-tracks call, then selected through the app's own select path.
 *
 * Hooks (patch side): track-report funnel (withPicker), the panel's select entry (onSelect), the engine
 * select step (isPseudo early return) and the language display name (langName).
 */
public final class LocalSubs {
    private LocalSubs() {}

    private static final String TAG = "LocalSubs";
    /** ISO 639 private-use code: groups the picker row and loaded files under one language row. */
    public static final String LANG = "qlf";
    public static final String PICKER_ID = "morphe_local_sub_picker";
    /** Second pseudo row ("Subtitle font folder"), own private-use language so it gets its own group row. */
    public static final String FONT_LANG = "qlg";
    public static final String FONT_ID = "morphe_sub_font_folder";
    private static final String ID_PREFIX = "morphe_localsub_";
    private static final long MAX_BYTES = 16L * 1024 * 1024;

    /** Patch-time stub, replaced with "key=value;..." (track class, field and method names). */
    public static String config() {
        return "";
    }

    private static Map<String, String> cfg;
    private static WeakReference<Object> state = new WeakReference<>(null);
    private static String pendingId;
    private static Object pendingTrack;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private static synchronized Map<String, String> cfg() {
        if (cfg == null) {
            cfg = new HashMap<>();
            for (String kv : config().split(";")) {
                int i = kv.indexOf('=');
                if (i > 0) cfg.put(kv.substring(0, i), kv.substring(i + 1));
            }
        }
        return cfg;
    }

    /** Dotted Java class name from the patch-time config. */
    private static String cls(String key) {
        String t = cfg().get(key);
        return t == null || t.isEmpty() ? null : t;
    }

    // ------------------------------------------------------------------ track helpers

    private static Object get(Object o, String fieldKey) {
        try {
            Field f = o.getClass().getDeclaredField(cfg().get(fieldKey));
            f.setAccessible(true);
            return f.get(o);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String idOf(Object track) {
        Object v = track == null ? null : get(track, "id");
        return v instanceof String ? (String) v : null;
    }

    public static boolean isPseudo(Object track) {
        try {
            String id = idOf(track);
            return PICKER_ID.equals(id) || FONT_ID.equals(id);
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object newTrack(String id, Uri uri, String label, String mime) throws Exception {
        return newTrack(id, uri, label, mime, LANG);
    }

    private static Object newTrack(String id, Uri uri, String label, String mime, String lang) throws Exception {
        Class<?> trackClass = Class.forName(cls("track"));
        Constructor<?> ctor = null;
        for (Constructor<?> c : trackClass.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 12 && p[0].isEnum() && p[1] == String.class && p[2] == Uri.class && p[3] == String.class
                && p[4] == String.class && p[5] == boolean.class && p[6] == boolean.class && p[7] == boolean.class
                && p[8] == String.class && p[9] == String.class && p[10] == Integer.class && p[11] == boolean.class) {
                ctor = c;
            }
        }
        if (ctor == null) throw new IllegalStateException("Track constructor not found");
        ctor.setAccessible(true);
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object text = Enum.valueOf((Class) ctor.getParameterTypes()[0], "TEXT");
        return ctor.newInstance(text, id, uri, label, lang, false, false, false, null, mime, null, false);
    }

    // ------------------------------------------------------------------ hooks

    /** Track-report funnel (u55.i): returns the text-track list plus the picker row and loaded files. */
    public static List<Object> withPicker(List<Object> text) {
        try {
            if (cfg().get("track") == null) return text;
            List<Object> out = new ArrayList<>(text == null ? new ArrayList<>() : text);
            boolean hasPicker = false;
            boolean hasFont = false;
            List<String> ids = new ArrayList<>();
            for (Object t : out) {
                String id = idOf(t);
                ids.add(id);
                if (PICKER_ID.equals(id)) hasPicker = true;
                if (FONT_ID.equals(id)) hasFont = true;
            }
            if (!hasPicker) out.add(newTrack(PICKER_ID, null, null, null));
            if (!hasFont && fontEntry()) out.add(newTrack(FONT_ID, null, null, null, FONT_LANG));
            final String want = pendingId;
            if (want != null && ids.contains(want)) {
                Object reported = null;
                for (Object t : out) if (want.equals(idOf(t))) reported = t;
                final Object track = reported;
                pendingId = null;
                pendingTrack = null;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        select(track);
                    }
                });
            }
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "withPicker", t);
            return text;
        }
    }

    /** Panel select entry (v55.b): true = handled (picker opened), the app must not continue. */
    public static boolean onSelect(Object playerState, Object track) {
        try {
            if (playerState != null) state = new WeakReference<>(playerState);
            if (!isPseudo(track)) return false;
            if (FONT_ID.equals(idOf(track))) openFontFolder();
            else openPicker();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "onSelect", t);
            return isPseudo(track);
        }
    }

    /** Language row / track title (hm3.d): the picker group's name, null for every other code. */
    public static String langName(String code) {
        if (FONT_LANG.equals(code)) {
            return SubI18n.t(SubI18n.LANG_FONT_FOLDER);
        }
        if (!LANG.equals(code)) return null;
        return SubI18n.t(SubI18n.LANG_LOAD_FROM_DEVICE);
    }

    // ------------------------------------------------------------------ picker

    private static Context app() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            return (Application) at.getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void openPicker() {
        Context ctx = app();
        if (ctx == null) return;
        armMpvSurfaceGuard((Application) ctx);
        Intent i = new Intent(ctx, LocalSubPickerActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }

    private static Boolean fontEntry;

    /** The font-folder row is offered only when its screen is declared (Subtitle font folder patch applied). */
    private static boolean fontEntry() {
        if (fontEntry == null) fontEntry = SubFonts.available(app());
        return fontEntry;
    }

    private static void openFontFolder() {
        Context ctx = app();
        if (ctx == null) return;
        armMpvSurfaceGuard((Application) ctx);
        SubFonts.open(ctx);
    }

    // ------------------------------------------------------------------ mpv surface guard

    /**
     * The system picker fully covers the player, so its SurfaceView surface is destroyed and recreated.
     * Stremio's mpv engine attaches the surface only when the player view is built, so mpv keeps drawing to
     * the dead surface (black video). While the picker flow runs, mirror mpv-android: detach on destroy,
     * re-attach the new surface on create, then remove the guard.
     */
    private static void armMpvSurfaceGuard(final Application app) {
        try {
            Object st = state.get();
            if (st == null) return;
            Method getEngine = st.getClass().getDeclaredMethod(cfg().get("engine"));
            getEngine.setAccessible(true);
            Object engine = getEngine.invoke(st);
            final Object mpv = mpvOf(engine);
            if (mpv == null) {
                Object vlc = fieldOfType(engine, "org.videolan.libvlc.MediaPlayer");
                if (vlc != null) armVlcGuard(app, vlc);
                return;
            }
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityPaused(Activity a) {
                    if (a instanceof LocalSubPickerActivity || a instanceof SubFontActivity) return;
                    app.unregisterActivityLifecycleCallbacks(this);
                    SurfaceView sv = largestSurfaceView(a.getWindow().getDecorView());
                    if (sv != null) guard(sv, mpv);
                }

                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityResumed(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
        } catch (Throwable t) {
            Log.w(TAG, "armMpvSurfaceGuard", t);
        }
    }

    private static Object mpvOf(Object engine) {
        if (engine == null) return null;
        for (Field f : engine.getClass().getDeclaredFields()) {
            if (f.getType().getName().equals("dev.jdtech.mpv.MPVLib")) {
                try {
                    f.setAccessible(true);
                    return f.get(engine);
                } catch (Throwable t) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Object fieldOfType(Object o, String typeName) {
        if (o == null) return null;
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType().getName().equals(typeName)) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(o);
                        if (v != null) return v;
                    } catch (Throwable ignored) {
                        // keep looking
                    }
                }
            }
        }
        return null;
    }

    /**
     * libVLC: the picker covers the player, the VLCVideoLayout surface dies and the vout is torn down; on return
     * nothing re-attaches it (log: "no vout found, dropping subpicture", black video). When the player activity
     * resumes, detach + re-attach the views to the current VLCVideoLayout (same arguments Stremio uses) and
     * re-enable the video track if it is still off.
     */
    private static void armVlcGuard(final Application app, final Object vlc) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            WeakReference<Activity> player;

            @Override
            public void onActivityPaused(Activity a) {
                if (player == null && !(a instanceof LocalSubPickerActivity) && !(a instanceof SubFontActivity)) {
                    player = new WeakReference<>(a);
                }
            }

            @Override
            public void onActivityResumed(final Activity a) {
                if (player == null || player.get() != a) return;
                app.unregisterActivityLifecycleCallbacks(this);
                main.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        reattachVlc(a, vlc);
                    }
                }, 300);
            }

            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    private static View findByClass(View v, String name) {
        if (v == null) return null;
        if (v.getClass().getName().equals(name)) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findByClass(g.getChildAt(i), name);
                if (r != null) return r;
            }
        }
        return null;
    }

    private static void reattachVlc(Activity a, final Object vlc) {
        try {
            View layout = findByClass(a.getWindow().getDecorView(), "org.videolan.libvlc.util.VLCVideoLayout");
            if (layout == null) {
                Log.w(TAG, "vlc: no VLCVideoLayout after return");
                return;
            }
            Object track = call(vlc, "getVideoTrack", new Class<?>[0]);
            Log.i(TAG, "vlc return: videoTrack=" + track);
            call(vlc, "detachViews", new Class<?>[0]);
            Method attach = null;
            for (Method m : vlc.getClass().getMethods()) {
                if (m.getName().equals("attachViews") && m.getParameterTypes().length == 4) attach = m;
            }
            if (attach == null) {
                Log.w(TAG, "vlc: attachViews not found");
                return;
            }
            attach.invoke(vlc, layout, null, Boolean.TRUE, Boolean.FALSE);
            main.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        Object t = call(vlc, "getVideoTrack", new Class<?>[0]);
                        if (t instanceof Integer && (Integer) t == -1) {
                            call(vlc, "setVideoTrackEnabled", new Class<?>[] {boolean.class}, true);
                        }
                        Log.i(TAG, "vlc views re-attached (videoTrack " + t + " -> "
                                + call(vlc, "getVideoTrack", new Class<?>[0]) + ")");
                    } catch (Throwable t) {
                        Log.w(TAG, "vlc enable video", t);
                    }
                }
            }, 400);
        } catch (Throwable t) {
            Log.w(TAG, "vlc re-attach", t);
        }
    }

    private static SurfaceView largestSurfaceView(View v) {
        if (v instanceof SurfaceView) return (SurfaceView) v;
        SurfaceView best = null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                SurfaceView s = largestSurfaceView(g.getChildAt(i));
                if (s != null && (best == null || (long) s.getWidth() * s.getHeight() > (long) best.getWidth() * best.getHeight())) {
                    best = s;
                }
            }
        }
        return best;
    }

    private static void guard(final SurfaceView sv, final Object mpv) {
        final SurfaceHolder holder = sv.getHolder();
        holder.addCallback(new SurfaceHolder.Callback() {
            String vo = "gpu";
            boolean detached;

            @Override
            public void surfaceDestroyed(SurfaceHolder h) {
                try {
                    Object cur = call(mpv, "getPropertyString", new Class<?>[] {String.class}, "vo");
                    if (cur instanceof String && !((String) cur).isEmpty() && !"null".equals(cur)) vo = (String) cur;
                    call(mpv, "setPropertyString", new Class<?>[] {String.class, String.class}, "vo", "null");
                    call(mpv, "setOptionString", new Class<?>[] {String.class, String.class}, "force-window", "no");
                    call(mpv, "detachSurface", new Class<?>[0]);
                    detached = true;
                    Log.i(TAG, "mpv surface detached (vo=" + vo + ")");
                } catch (Throwable t) {
                    Log.w(TAG, "mpv detach", t);
                }
            }

            @Override
            public void surfaceCreated(SurfaceHolder h) {
                if (!detached) return;
                try {
                    call(mpv, "attachSurface", new Class<?>[] {Surface.class}, h.getSurface());
                    call(mpv, "setOptionString", new Class<?>[] {String.class, String.class}, "force-window", "yes");
                    call(mpv, "setPropertyString", new Class<?>[] {String.class, String.class}, "vo", vo);
                    Log.i(TAG, "mpv surface re-attached");
                } catch (Throwable t) {
                    Log.w(TAG, "mpv attach", t);
                }
                final SurfaceHolder.Callback self = this;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        holder.removeCallback(self);
                    }
                });
            }

            @Override
            public void surfaceChanged(SurfaceHolder h, int format, int w, int hh) {}
        });
    }

    private static Object call(Object o, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = o.getClass().getMethod(name, types);
        return m.invoke(o, args);
    }

    /** Result of the picker activity (main thread). */
    static void onPicked(final Activity activity, final Uri uri) {
        final Context ctx = activity.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Object[]> made = new ArrayList<>();
                String error = null;
                try {
                    made.addAll(load(ctx, uri));
                    if (made.isEmpty()) error = SubI18n.t(SubI18n.UNSUPPORTED_FILE);
                } catch (Throwable t) {
                    Log.w(TAG, "load", t);
                    error = t.getClass().getSimpleName() + ": " + t.getMessage();
                }
                final String err = error;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (err != null) {
                            toast(ctx, SubI18n.f(SubI18n.LOAD_FAILED, err));
                            return;
                        }
                        attach(ctx, made);
                    }
                });
            }
        }, "LocalSubsLoad").start();
    }

    /** Reads, converts and caches the picked file. Each entry: {track, label}. */
    private static List<Object[]> load(Context ctx, Uri uri) throws Exception {
        ContentResolver cr = ctx.getContentResolver();
        String name = displayName(cr, uri);
        byte[] bytes;
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) throw new IllegalStateException("cannot open file");
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[65536];
            int r;
            while ((r = in.read(buf)) > 0) {
                bo.write(buf, 0, r);
                if (bo.size() > MAX_BYTES) throw new IllegalStateException("file too large");
            }
            bytes = bo.toByteArray();
        }
        String[] dec = SubConvert.decode(bytes);
        List<SubConvert.Out> outs = SubConvert.convert(name, dec[0]);
        Log.i(TAG, "picked " + name + " bytes=" + bytes.length + " charset=" + dec[1] + " tracks=" + outs.size());
        File dir = new File(ctx.getCacheDir(), "localsubs");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cache dir");
        String hash = sha1(bytes).substring(0, 10);
        String base = name == null ? "subtitle" : name.replaceAll("\\.[A-Za-z0-9]{1,5}$", "");
        List<Object[]> res = new ArrayList<>();
        for (int k = 0; k < outs.size(); k++) {
            SubConvert.Out o = outs.get(k);
            String id = ID_PREFIX + hash + "_" + k;
            File f = new File(dir, id + "." + o.ext);
            try (FileOutputStream fo = new FileOutputStream(f)) {
                fo.write(o.text.getBytes("UTF-8"));
            }
            String label = o.variant == null ? base : base + " [" + SubConvert.classLabel(o.variant) + "]";
            res.add(new Object[] {newTrack(id, Uri.fromFile(f), label, o.mime), label});
        }
        return res;
    }

    private static void attach(Context ctx, List<Object[]> made) {
        Object st = state.get();
        try {
            if (st == null) throw new IllegalStateException("player not found");
            Method getEngine = st.getClass().getDeclaredMethod(cfg().get("engine"));
            getEngine.setAccessible(true);
            Object engine = getEngine.invoke(st);
            if (engine == null) throw new IllegalStateException("no active player");
            ArrayList<Object> tracks = new ArrayList<>();
            for (Object[] m : made) {
                tracks.add(m[0]);
            }
            Object first = tracks.get(0);
            boolean exo = engine.getClass().getName().equals(cls("exo"));
            if (exo) {
                pendingId = idOf(first);
                pendingTrack = first;
            }
            Method add = findMethod(Class.forName(cls("iface")), cfg().get("add"), ArrayList.class);
            add.invoke(engine, tracks);
            if (!exo) {
                select(first);
            } else {
                // ExoPlayer selects once its re-prepare reports the new track (withPicker); fallback after 6 s.
                main.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Object t = pendingTrack;
                        if (t != null) {
                            pendingId = null;
                            pendingTrack = null;
                            select(t);
                        }
                    }
                }, 6000);
            }
            toast(ctx, made.size() > 1 ? SubI18n.f(SubI18n.LOADED_MORE, made.get(0)[1], made.size() - 1)
                : SubI18n.f(SubI18n.LOADED, made.get(0)[1]));
        } catch (Throwable t) {
            Log.w(TAG, "attach", t);
            toast(ctx, SubI18n.f(SubI18n.APPLY_FAILED, t.getMessage()));
        }
    }

    private static void select(Object track) {
        Object st = state.get();
        if (st == null || track == null) return;
        try {
            Method m = findMethod(st.getClass(), cfg().get("select"), Class.forName(cls("track")));
            m.invoke(st, track);
        } catch (Throwable t) {
            Log.w(TAG, "select", t);
        }
    }

    private static Method findMethod(Class<?> c, String name, Class<?> param) throws NoSuchMethodException {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == param) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static String displayName(ContentResolver cr, Uri uri) {
        try (Cursor c = cr.query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null) return n;
            }
        } catch (Throwable ignored) {
            // fall through
        }
        String p = uri.getLastPathSegment();
        return p == null ? null : p.substring(p.lastIndexOf('/') + 1);
    }

    private static String sha1(byte[] b) throws Exception {
        byte[] d = MessageDigest.getInstance("SHA-1").digest(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : d) sb.append(String.format(Locale.ROOT, "%02x", x & 0xff));
        return sb.toString();
    }

    private static void toast(Context ctx, String msg) {
        try {
            Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
            // no looper / toast blocked
        }
    }
}
