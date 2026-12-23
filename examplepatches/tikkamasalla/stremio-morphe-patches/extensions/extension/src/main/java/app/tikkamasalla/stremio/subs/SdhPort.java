package app.tikkamasalla.stremio.subs;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import app.tikkamasalla.stremio.oneahead.OneAheadTrigger;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * "Avoid SDH subtitles" for the Compose builds (TV 1.10.x / 1.12.x, phone 2.x), where Media3 and the
 * app's track model are obfuscated. No Media3 type is referenced here, so this class loads everywhere.
 *
 * Layers (see SdhFingerprints.kt for the hooks):
 *  1. Ranking: the app picks its default subtitle with a pure function findTrack(list, id, lang, pref1, pref2).
 *     Its result goes through {@link #onFindTrackResult}: a track whose label says SDH/CC/HI is swapped for a
 *     full-dialogue track of the same language when one exists. An id picked earlier (explicit) is never touched.
 *  2. Content check of addon subtitles: the chosen addon file is downloaded and scored in the background; when it
 *     reads as SDH the track is switched through the app's own player interface (setTrack).
 *  3. Cue cleaning: ExoPlayer cues are cleaned in SubtitleView.setCues by field type (the Cue class is found from
 *     the cue objects themselves); mpv gets its own sub-filter-sdh option.
 * The patch writes the obfuscated field and method names into {@link #config()} at patch time.
 * Language code "hi" (Hindi) is never read as SDH: only labels and flags count.
 */
public final class SdhPort {
    private static final String TAG = "SdhAvoid";
    private static final int MAX_SWITCHES = 4;
    /** Lazy: creating a Handler at class load breaks plain-JVM unit tests; behaviour is unchanged. */
    private static final class Main {
        static final Handler VALUE = new Handler(Looper.getMainLooper());
    }
    /** Lazy for the same reason; the pool is still shared and unbounded. */
    private static final class Net {
        static final ExecutorService VALUE = Executors.newSingleThreadExecutor(new java.util.concurrent.ThreadFactory() {
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "SdhPort-NET");
                t.setDaemon(true);
                return t;
            }
        });
    }
    private static final Map<String, Boolean> VERDICTS = new ConcurrentHashMap<String, Boolean>();
    private static final ThreadLocal<Object[]> ENTRY = new ThreadLocal<Object[]>();
    private static final Map<Class<?>, Object> CUE_SHAPES = new ConcurrentHashMap<Class<?>, Object>();
    private static final Object NO_SHAPE = new Object();

    private static volatile Map<String, String> cfg;
    private static final Map<String, Field> FIELDS = new HashMap<String, Field>();
    private static volatile WeakReference<Object> player = new WeakReference<Object>(null);
    private static volatile String curTextId;
    private static volatile String curLang = "";
    private static volatile boolean cleanActive;
    private static volatile int switches;
    private static volatile int generation;

    private SdhPort() {
    }

    /** Patch-generated body: "setTrack=m;type=f;id=f;uri=f;label=f;language=f;forced=f[;mime=f]". Empty on other builds. */
    static String config() {
        return "";
    }

    /** One text/audio track of the app, read through the resolved field names. */
    static final class T {
        Object raw;
        boolean text;
        boolean forced;
        String id;
        String label;
        String lang;
        String url;
        /** Bitmap image subtitle (PGS, VobSub, DVD subpicture, DVB): ranked after a text track. */
        boolean bitmap;
    }

    // ---- layer 1: ranking -----------------------------------------------------------------

    /** findTrack entry: remembers (list, id) for the result hook. */
    public static void onFindTrack(Object list, Object id) {
        ENTRY.set(new Object[] {list, id});
    }

    /** findTrack return: the track Stremio is about to select, or a better one. */
    public static Object onFindTrackResult(Object result) {
        Object[] entry = ENTRY.get();
        ENTRY.remove();
        try {
            if (result == null || entry == null || !(entry[0] instanceof List)) return result;
            if (!avoidEnabled()) return result;
            T chosen = read(result);
            if (chosen == null || !chosen.text) return result;
            if (entry[1] != null && entry[1].equals(chosen.id)) {
                curTextId = chosen.id;
                curLang = SdhLabels.normLang(chosen.lang);
                cleanActive = computeCleanActive(null, chosen);
                if (chosen.url != null && !VERDICTS.containsKey(chosen.url)) check(chosen, null, false);
                return result; // explicit pick: preserve track choice, still classify SDH for cue cleaning
            }
            List<T> all = tracks((List) entry[0]);
            Object out = result;
            if (isSdh(chosen)) {
                T alt = best(all, chosen);
                if (alt != null) {
                    Log.i(TAG, "rank: " + safeId(chosen.id) + " '" + chosen.label + "' is SDH, using " + safeId(alt.id) + " '" + alt.label + "'");
                    chosen = alt;
                    out = alt.raw;
                }
            } else if (chosen.bitmap && kind(chosen) == SdhLabels.KIND_FULL) {
                T alt = best(all, chosen);
                if (alt != null && !alt.bitmap) {
                    Log.i(TAG, "rank: " + safeId(chosen.id) + " '" + chosen.label + "' is bitmap, using " + safeId(alt.id) + " '" + alt.label + "'");
                    chosen = alt;
                    out = alt.raw;
                }
            }
            curTextId = chosen.id;
            curLang = SdhLabels.normLang(chosen.lang);
            cleanActive = computeCleanActive(all, chosen);
            if (chosen.url != null && !VERDICTS.containsKey(chosen.url)) check(chosen, all);
            return out;
        } catch (Throwable error) {
            Log.w(TAG, "rank failed", error);
            return result;
        }
    }

    /** Best same-language, non-SDH, full-dialogue track in list order, never [avoid] itself. Text beats bitmap. */
    static T best(List<T> all, T avoid) {
        String lang = SdhLabels.normLang(avoid.lang);
        T bitmapFallback = null;
        for (T t : all) {
            if (!t.text || t == avoid || (t.id != null && t.id.equals(avoid.id))) continue;
            if (!lang.equals(SdhLabels.normLang(t.lang))) continue;
            if (isSdh(t) || kind(t) != SdhLabels.KIND_FULL) continue;
            if (!t.bitmap) return t;
            if (bitmapFallback == null) bitmapFallback = t;
        }
        return bitmapFallback;
    }

    /** Every English track is cleaned, whatever its label, its score or the tracks beside it. */
    static boolean computeCleanActive(List<T> all, T chosen) {
        return chosen != null && !chosen.bitmap && "en".equals(SdhLabels.normLang(chosen.lang));
    }

    static boolean isSdh(T t) {
        return (t.url != null && Boolean.TRUE.equals(VERDICTS.get(t.url))) || kind(t) == SdhLabels.KIND_SDH;
    }

    /**
     * Log-safe id: a track id or score URL can carry the addon address (an http(s) id is an addon),
     * so URL-like values reach logcat as "[url]". Plain ids pass through unchanged.
     */
    static String safeId(String id) {
        if (id == null) return "";
        String t = id.trim();
        if (t.regionMatches(true, 0, "http", 0, 4) || t.contains("://")) return "[url]";
        return id;
    }

    /** Label kind. The bare token "hi" is not SDH on a Hindi track or when the label is just the language code. */
    static int kind(T t) {
        String label = t.label;
        if (label != null) {
            String lang = SdhLabels.normLang(t.lang);
            String trimmed = label.trim();
            if (trimmed.equalsIgnoreCase(t.lang == null ? "" : t.lang.trim()) || trimmed.equalsIgnoreCase(lang)) {
                label = null;
            } else if ("hi".equals(lang)) {
                label = label.replaceAll("(?i)(?<![A-Za-z0-9])hi(?![A-Za-z0-9])", " ");
            }
        }
        return SdhLabels.kindOf(label, 0, t.forced ? 2 : 0);
    }

    // ---- layer 2: addon content check -----------------------------------------------------

    private static void check(final T t, final List<T> all) {
        check(t, all, true);
    }

    private static void check(final T t, final List<T> all, final boolean allowSwitch) {
        final String url = t.url;
        final int gen = generation;
        final String trackId = t.id;
        final String startVid = OneAheadTrigger.currentPlayVid();
        VERDICTS.put(url, Boolean.FALSE); // in flight counts as clean; replaced by the verdict
        Net.VALUE.execute(new Runnable() {
            @Override
            public void run() {
                boolean sdh = false;
                boolean fetched = false;
                try {
                    String body = download(url);
                    if (body != null) {
                        fetched = true;
                        List<String> cues = SdhLabels.parseSubtitleFile(url, body);
                        if (cues.size() > 200) cues = cues.subList(0, 200);
                        double score = SdhLabels.scoreCues(cues);
                        Log.i(TAG, "addon score " + safeId(url) + " = " + score + " over " + cues.size() + " cues");
                        sdh = score >= SdhLabels.SDH_THRESHOLD;
                        if (!sdh && kind(t) == SdhLabels.KIND_FULL && gen == generation
                                && startVid != null && !startVid.isEmpty()
                                && trackId != null && trackId.equals(curTextId)) {
                            try {
                                if (startVid.equals(OneAheadTrigger.currentPlayVid())
                                        && gen == generation && trackId.equals(curTextId)) {
                                    SubCues.noteTrack(startVid, body, true);
                                    Log.i(TAG, SubCues.gapShadowLine(startVid, 0.0, 0.0));
                                    String rs = SubCues.recapShadowLineIfIntroKnown(startVid);
                                    if (rs != null) Log.i(TAG, rs);
                                }
                            } catch (Throwable ignored) { }
                        }
                    }
                } catch (Throwable error) {
                    Log.w(TAG, "addon fetch failed " + safeId(url) + ": " + error.getClass().getSimpleName());
                }
                if (!fetched) {
                    VERDICTS.remove(url); // network failure: retry on the next selection
                    return;
                }
                final boolean verdict = sdh;
                Main.VALUE.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            VERDICTS.put(url, Boolean.valueOf(verdict));
                            if (verdict) onSdhVerdict(t, all, gen, allowSwitch);
                        } catch (Throwable error) {
                            Log.w(TAG, "verdict failed", error);
                        }
                    }
                });
            }
        });
    }

    private static void onSdhVerdict(T t, List<T> all, int gen) {
        onSdhVerdict(t, all, gen, true);
    }

    private static void onSdhVerdict(T t, List<T> all, int gen, boolean allowSwitch) {
        if (gen != generation || t.id == null || !t.id.equals(curTextId)) return;
        if (!allowSwitch || switches >= MAX_SWITCHES || all == null) {
            cleanActive = computeCleanActive(all, t);
            return;
        }
        T alt = best(all, t);
        if (alt == null) {
            cleanActive = computeCleanActive(all, t);
            return; // nothing better: the cue cleaner covers it
        }
        Object p = player.get();
        String method = cfgValue("setTrack");
        if (p == null || method == null) {
            cleanActive = computeCleanActive(all, t);
            return;
        }
        try {
            Method m = p.getClass().getMethod(method, alt.raw.getClass());
            switches++;
            Log.i(TAG, "addon is SDH, switching to " + safeId(alt.id) + " '" + alt.label + "'");
            m.invoke(p, alt.raw);
            cleanActive = computeCleanActive(all, alt);
            if (alt.url != null && !VERDICTS.containsKey(alt.url)) check(alt, all, true);
        } catch (Throwable error) {
            cleanActive = computeCleanActive(all, t);
            Log.w(TAG, "switch failed", error);
        }
    }

    /** Player.setTrack(Track), index 0 in every engine: tracks the live selection and the player instance. */
    public static void onSetTrack(Object self, Object track) {
        try {
            if (self != player.get()) {
                player = new WeakReference<Object>(self);
                switches = 0;
                generation++;
                curTextId = null;
                curLang = "";
                cleanActive = false;
                SdhClean.end();
            }
            if (track == null) {
                curTextId = null; // setTrack(null) turns text off
                curLang = "";
                cleanActive = false;
                SdhClean.end();
                return;
            }
            T t = read(track);
            if (t == null || !t.text) return;
            curTextId = t.id;
            curLang = SdhLabels.normLang(t.lang);
            cleanActive = computeCleanActive(null, t);
        } catch (Throwable error) {
            Log.w(TAG, "setTrack hook failed", error);
        }
    }

    // ---- layer 3: cue cleaning ------------------------------------------------------------

    /** Cue field/builder shape found from the cue objects themselves. */
    private static final class CueShape {
        Field text;
        Method buildUpon;
        Method setText;
        Method build;
    }

    /** SubtitleView.setCues(List) hook: English cues lose sound notes and speaker names; emptied cues are dropped. */
    public static List cleanCues(List cues) {
        try {
            if (cues == null || cues.isEmpty()) {
                SdhClean.gap();
                return cues;
            }
            Context app = app();
            if (!"en".equals(curLang) || !cleanActive || app != null && !SdhPrefs.isCleanEnabled(app)) {
                SdhClean.end();
                return cues;
            }
            String id = curTextId == null ? "" : curTextId;
            SdhClean.begin(id.contains("://") ? SdhLabels.redactUrl(id) : id, OneAheadTrigger.currentPlayVid());
            List<Object> out = new ArrayList<Object>(cues.size());
            String[] came = new String[cues.size()];
            String[] shown = new String[cues.size()];
            boolean changed = false;
            int at = -1;
            for (Object item : cues) {
                at++;
                CueShape shape = item == null ? null : shapeOf(item.getClass());
                CharSequence text = shape == null ? null : (CharSequence) shape.text.get(item);
                if (text == null) {
                    out.add(item);
                    continue;
                }
                String raw = text.toString();
                String cleaned = SdhClean.clean(raw);
                came[at] = raw;
                shown[at] = cleaned;
                if (cleaned == raw) {
                    out.add(item);
                    continue;
                }
                changed = true;
                if (cleaned == null) continue;
                out.add(rebuild(shape, item, cleaned));
            }
            SdhClean.frame(came, shown, System.nanoTime() / 1000000L);
            return changed ? out : cues;
        } catch (Throwable error) {
            return cues;
        }
    }

    private static Object rebuild(CueShape shape, Object cue, String text) {
        try {
            if (shape.buildUpon != null) {
                Object builder = shape.buildUpon.invoke(cue);
                shape.setText.invoke(builder, text);
                return shape.build.invoke(builder);
            }
            shape.text.set(cue, text); // no builder in this build: same cleaning, in place
        } catch (Throwable ignored) {
            // keep the original cue
        }
        return cue;
    }

    /** A cue class has exactly one CharSequence field; the builder is the public no-arg method returning a class with setText(CharSequence) and build(). */
    private static CueShape shapeOf(Class<?> cls) {
        Object known = CUE_SHAPES.get(cls);
        if (known != null) return known == NO_SHAPE ? null : (CueShape) known;
        CueShape shape = null;
        try {
            Field text = null;
            int count = 0;
            for (Field f : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == CharSequence.class) {
                    text = f;
                    count++;
                }
            }
            if (count == 1) {
                text.setAccessible(true);
                shape = new CueShape();
                shape.text = text;
                for (Method up : cls.getDeclaredMethods()) {
                    Class<?> b = up.getReturnType();
                    if (up.getParameterTypes().length != 0 || !Modifier.isPublic(up.getModifiers())
                            || Modifier.isStatic(up.getModifiers()) || b.isPrimitive() || b == cls || b == Object.class) continue;
                    Method set = null;
                    Method build = null;
                    for (Method m : b.getDeclaredMethods()) {
                        if (!Modifier.isPublic(m.getModifiers()) || Modifier.isStatic(m.getModifiers())) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 1 && p[0] == CharSequence.class && m.getReturnType() == b) set = m;
                        if (p.length == 0 && m.getReturnType() == cls) build = m;
                    }
                    if (set != null && build != null) {
                        shape.buildUpon = up;
                        shape.setText = set;
                        shape.build = build;
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
            shape = null;
        }
        CUE_SHAPES.put(cls, shape == null ? NO_SHAPE : shape);
        return shape;
    }

    /** MPVLib.init() hook (before nativeInit): mpv's own SDH filter. */
    public static void onMpvInit(Object mpv) {
        try {
            Context app = app();
            if (mpv == null || (app != null && !SdhPrefs.isCleanEnabled(app))) return;
            java.lang.reflect.Method set = mpv.getClass().getMethod("setOptionString", String.class, String.class);
            Object code = set.invoke(mpv, "sub-filter-sdh", "yes");
            Log.i(TAG, "mpv sub-filter-sdh=yes -> " + code);
            // OP-16: keep non-SDH brackets intact; plain sub-filter-sdh=yes only.
        } catch (Throwable error) {
            Log.w(TAG, "mpv option failed", error);
        }
    }

    // ---- helpers --------------------------------------------------------------------------

    private static List<T> tracks(List list) {
        List<T> out = new ArrayList<T>();
        for (Object item : new ArrayList<Object>(list)) {
            T t = item == null ? null : read(item);
            if (t != null) out.add(t);
        }
        return out;
    }

    private static Map<String, String> cfg() {
        Map<String, String> c = cfg;
        if (c == null) {
            c = new HashMap<String, String>();
            for (String part : config().split(";")) {
                int eq = part.indexOf('=');
                if (eq > 0) c.put(part.substring(0, eq), part.substring(eq + 1));
            }
            cfg = c;
        }
        return c;
    }

    private static String cfgValue(String key) {
        String v = cfg().get(key);
        return v == null || v.isEmpty() ? null : v;
    }

    private static Object get(Object track, String key) throws Exception {
        String name = cfgValue(key);
        if (name == null) return null;
        String slot = track.getClass().getName() + "#" + name;
        Field f;
        synchronized (FIELDS) {
            f = FIELDS.get(slot);
            if (f == null) {
                f = track.getClass().getDeclaredField(name);
                f.setAccessible(true);
                FIELDS.put(slot, f);
            }
        }
        return f.get(track);
    }

    /** Reads the fields the patch resolved; null when this object is not a track. */
    static T read(Object track) {
        try {
            if (cfgValue("type") == null) return null;
            Object type = get(track, "type");
            T t = new T();
            t.raw = track;
            t.text = "TEXT".equals(type instanceof Enum ? ((Enum<?>) type).name() : String.valueOf(type));
            t.id = (String) get(track, "id");
            t.label = (String) get(track, "label");
            t.lang = (String) get(track, "language");
            Object forced = get(track, "forced");
            t.forced = forced instanceof Boolean && ((Boolean) forced).booleanValue();
            Object uri = get(track, "uri");
            String url = uri == null ? null : uri.toString();
            t.url = url != null && url.toLowerCase(java.util.Locale.US).startsWith("http") ? url : null;
            // Optional patch-supplied mime/codec field; absent on current builds (get returns null -> text).
            Object mime = get(track, "mime");
            t.bitmap = SdhLabels.isBitmapMime(mime == null ? null : String.valueOf(mime));
            return t;
        } catch (Throwable error) {
            return null;
        }
    }

    private static boolean avoidEnabled() {
        Context app = app();
        return app == null || SdhPrefs.isAvoidEnabled(app);
    }

    private static Context app() {
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String download(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("User-Agent", "Stremio");
            connection.setInstanceFollowRedirects(true);
            InputStream in = connection.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            int total = 0;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > 300 * 1024) break;
                out.write(buffer, 0, read);
            }
            in.close();
            // BOM / UTF-16 aware like SdhAvoid; plain UTF-8 stays UTF-8.
            return out.size() == 0 ? null : SdhLabels.decodeSubtitleBytes(out.toByteArray());
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
