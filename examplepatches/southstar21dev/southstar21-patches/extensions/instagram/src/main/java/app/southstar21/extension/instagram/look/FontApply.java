package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import app.southstar21.extension.instagram.Health;

/**
 * Puts one typeface where Android and Instagram keep their default fonts, once per process start:
 * Android's named system fonts and defaults (what unstyled text, "sans-serif" and the Typeface
 * statics stand for) and the cache Android keeps of Instagram's own font resources. Views are not
 * hooked, so each pays nothing while it draws. Instagram's own typeface lookups and reads of
 * Typeface.DEFAULT come through LookFonts, which the patch routes them to.
 */
final class FontApply {
    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working, as LookFonts does. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Font");
    /** Instagram's own text fonts by resource name, and the weight each one stands for. */
    private static final String[] RES_NAMES = {
            "prism_sans", "IGUIBetav9_Regular", "IGUIBetav9_SemiBold", "IGUIBetav9_Bold",
            "Optimistic_Display_A_Md", "Optimistic_Display_A_Bd"};
    private static final int[] RES_WEIGHTS = {400, 400, 600, 700, 500, 700};

    /** Android's own sans and Instagram's own font as they were before the swap, for the studio. */
    static volatile Typeface systemSans;
    static volatile Typeface instagramSans;

    /** The chosen font, once swapped; null while Instagram's own is in use. */
    static volatile Typeface base;
    /** The bold of [base], what Typeface.DEFAULT_BOLD stands for. */
    static volatile Typeface bold;

    private static ReflectedCache cache;
    /** What each of RES_NAMES stands for in each text style (bold 1, italic 2), made once. */
    private static Typeface[][] wanted;
    private static boolean seedFailed;
    private static boolean composeFailed;
    private static boolean composeResized;
    private static boolean defaultsDone;
    private static boolean nativeDone;
    /** The failures already logged, each once. */
    private static final java.util.Set<String> logged = new java.util.HashSet<>();

    private FontApply() {
    }

    /** The hidden parts of Android's resource font cache. */
    private static final class ReflectedCache {
        final Method createUid;
        final LruCache<String, Typeface> lru;

        ReflectedCache(Method createUid, LruCache<String, Typeface> lru) {
            this.createUid = createUid;
            this.lru = lru;
        }
    }

    /** Swaps the fonts to [family]. Each part is separate, so one that fails leaves the others. */
    static void apply(Application app, Typeface family) {
        final String pkg = app.getPackageName();
        try {
            systemSans = Typeface.create("sans-serif", Typeface.NORMAL);
            instagramSans = instagramFont(app, pkg);
        } catch (Throwable t) {
            note("keeping the originals failed", t);
        }
        base = family;
        bold = weight(700, false);
        try {
            swapSystem(family);
        } catch (Throwable t) {
            note("the system fonts could not be swapped", t);
        }
        // The rest needs hidden API limits Instagram lifts a little after the application starts,
        // so it waits for the first activity, and adds each activity's asset manager as it comes.
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPreCreated(Activity a, Bundle b) {
                try {
                    if (!defaultsDone) swapDefaults();
                    swapNativeDefault();
                    seed(a.getResources(), pkg);
                    seedCompose(a.getResources(), pkg);
                } catch (Throwable t) {
                    note("an activity could not be set up", t);
                }
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityResumed(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }

            @Override
            public void onActivityDestroyed(Activity a) {
            }
        });
    }

    private static Typeface instagramFont(Context context, String pkg) {
        Resources res = context.getResources();
        int id = res.getIdentifier("prism_sans", "font", pkg);
        return id == 0 ? null : res.getFont(id);
    }

    private static Typeface weight(int weight, boolean italic) {
        return Typeface.create(base, weight, italic);
    }

    /**
     * Typeface's lock for its font map and defaults, or a private one when Android has none or
     * hides it (then nothing else writes them while Instagram starts).
     */
    private static Object fontMapLock() {
        try {
            Field f = Typeface.class.getDeclaredField("SYSTEM_FONT_MAP_LOCK");
            f.setAccessible(true);
            Object lock = f.get(null);
            if (lock != null) return lock;
        } catch (Throwable ignored) {
            // Older Android, or not reachable.
        }
        return FontApply.class;
    }

    /** Android's named sans fonts and the per-style defaults. */
    @SuppressWarnings("unchecked")
    private static void swapSystem(Typeface family) throws Exception {
        Field mapField = Typeface.class.getDeclaredField("sSystemFontMap");
        mapField.setAccessible(true);
        Map<String, Typeface> map = (Map<String, Typeface>) mapField.get(null);
        Map<String, Typeface> named = new HashMap<>();
        named.put("sans-serif", family);
        named.put("sans-serif-thin", weight(100, false));
        named.put("sans-serif-light", weight(300, false));
        named.put("sans-serif-medium", weight(500, false));
        named.put("sans-serif-black", weight(900, false));
        named.put("sans-serif-condensed", family);
        named.put("sans-serif-condensed-light", weight(300, false));
        named.put("sans-serif-condensed-medium", weight(500, false));
        for (String alias : new String[]{"roboto", "roboto-flex", "arial", "helvetica", "tahoma", "verdana"}) {
            named.put(alias, family);
        }
        synchronized (fontMapLock()) {
            map.putAll(named);
        }
        swapDefaults();
    }

    /**
     * The cached default per style, what Typeface.create(null, style) and defaultFromStyle answer.
     * Tried again as each activity is made while it fails, since hidden API limits are lifted late.
     */
    private static void swapDefaults() {
        try {
            Field defaults = Typeface.class.getDeclaredField("sDefaults");
            defaults.setAccessible(true);
            synchronized (fontMapLock()) {
                Typeface[] list = (Typeface[]) defaults.get(null);
                list[0] = base;
                list[1] = bold;
                list[2] = weight(400, true);
                list[3] = weight(700, true);
            }
            defaultsDone = true;
        } catch (Throwable t) {
            note("the style defaults could not be swapped", t);
        }
    }

    /** What text with no typeface at all falls back to, in Java and native. Hidden, so tried late. */
    private static void swapNativeDefault() {
        if (nativeDone) return;
        try {
            Method setDefault = Typeface.class.getDeclaredMethod("setDefault", Typeface.class);
            setDefault.setAccessible(true);
            setDefault.invoke(null, base);
            nativeDone = true;
        } catch (Throwable t) {
            nativeDone = true;
            note("the native default could not be swapped", t);
        }
    }

    /** The typeface for Instagram font [i] in text style [style], from the table made once. */
    private static Typeface wanted(int i, int style) {
        if (wanted == null) {
            Typeface[][] w = new Typeface[RES_NAMES.length][4];
            for (int n = 0; n < RES_NAMES.length; n++) {
                for (int st = 0; st < 4; st++) {
                    int wt = (st & 1) != 0 ? Math.max(RES_WEIGHTS[n], 700) : RES_WEIGHTS[n];
                    w[n][st] = st == 0 && wt == 400 ? base : weight(wt, (st & 2) != 0);
                }
            }
            wanted = w;
        }
        return wanted[i][style];
    }

    /**
     * Android caches every font resource by a key made of its path and the asset manager's package
     * ids. A typeface put in the cache under that key is what Resources.getFont and the XML
     * fontFamily attribute answer from then on, for Instagram's bundled fonts. Checked as each
     * activity is made, so an entry the cache dropped is put back.
     */
    @SuppressWarnings("unchecked")
    private static synchronized void seed(Resources res, String pkg) {
        if (seedFailed) return;
        try {
            if (cache == null) {
                Method uid = null;
                for (Method m : Class.forName("android.graphics.Typeface$Builder").getDeclaredMethods()) {
                    if (m.getName().equals("createAssetUid")) uid = m;
                }
                Field dynamic = Typeface.class.getDeclaredField("sDynamicTypefaceCache");
                dynamic.setAccessible(true);
                uid.setAccessible(true);
                cache = new ReflectedCache(uid, (LruCache<String, Typeface>) dynamic.get(null));
                // Room for all of Instagram's fonts next to the ones Android caches itself.
                if (cache.lru.maxSize() < 64) cache.lru.resize(64);
            }
            AssetManager assets = res.getAssets();
            TypedValue value = new TypedValue();
            for (int i = 0; i < RES_NAMES.length; i++) {
                int id = res.getIdentifier(RES_NAMES[i], "font", pkg);
                if (id == 0) continue;
                res.getValue(id, value, true);
                if (value.string == null) continue;
                String key = (String) cache.createUid.invoke(null, assets, value.string.toString(), 0, null, -1, -1,
                        "sans-serif");
                if (key == null) continue;
                Typeface want = wanted(i, 0);
                if (cache.lru.get(key) != want) cache.lru.put(key, want);
            }
        } catch (Throwable t) {
            seedFailed = true;
            note("Instagram's bundled fonts could not be swapped", t);
            Health.report(FEATURE, t);
        }
    }

    /**
     * The same for the cache AndroidX keeps of font resources (ResourcesCompat.getFont), which is
     * where Compose's resource fonts come from: Instagram's Compose text asks it for its IGUI
     * fonts. Each font in each text style. FontCompose reaches the cache; the patch fills it in.
     */
    private static synchronized void seedCompose(Resources res, String pkg) {
        if (composeFailed) return;
        try {
            Object lru = FontCompose.cache();
            if (lru == null) {
                composeFailed = true;
                return;
            }
            if (!composeResized) {
                composeResized = true;
                // Room for all of Instagram's fonts next to the ones it loads itself (16 as shipped).
                FontCompose.resize(lru, 64);
            }
            TypedValue value = new TypedValue();
            for (int i = 0; i < RES_NAMES.length; i++) {
                int id = res.getIdentifier(RES_NAMES[i], "font", pkg);
                if (id == 0) continue;
                res.getValue(id, value, true);
                if (value.string == null) continue;
                String path = value.string.toString();
                for (int style = 0; style < 4; style++) {
                    String key = FontCompose.key(res, path, id, value.assetCookie, style);
                    if (key == null) {
                        composeFailed = true;
                        return;
                    }
                    Typeface want = wanted(i, style);
                    if (FontCompose.get(lru, key) != want) FontCompose.put(lru, key, want);
                }
            }
        } catch (Throwable t) {
            composeFailed = true;
            note("Instagram's Compose fonts could not be swapped", t);
            Health.report(FEATURE, t);
        }
    }

    private static void note(String what, Throwable t) {
        synchronized (logged) {
            if (!logged.add(what)) return;
        }
        Log.w(TAG, "Fonts: " + what + ": " + t);
    }
}
