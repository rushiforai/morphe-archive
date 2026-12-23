package app.tikkamasalla.stremio.introskip;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;


import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hide spoilers logic. Mirrors the hand made SpoilerPrefs smali:
 * default OFF, hides only unwatched episodes, filters only at display time.
 * The real Video objects are never copied or changed, so season pills
 * and scroll behave exactly as with the setting OFF.
 */
public final class SpoilerHide {
    public static final String KEY = "prefs_hide_spoilers";

    private static final Map<Object, Boolean> REFRESH_CACHE =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    /** Active DataBinding instances (header + episode cards) -> spoiler state they last bound with. */
    private static final Map<Object, Boolean> BINDINGS =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    /** Setting cache, kept current by {@link #listener}. Set once the application is available. */
    private static volatile boolean setupDone = false;
    private static volatile boolean enabled = false;
    /** Optional Compose Snapshot MutableState<Boolean> so active Composables recompose on toggle. */
    private static volatile Object composeState;
    private static volatile Method composeGet;
    private static volatile Method composeSet;
    /** Package-private test override (null in production). */
    static volatile Boolean testEnabled;

    /** Strong reference: SharedPreferences holds its listeners weakly. */
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    /** Reflection handles of one Video / SeriesInfo class (Method may be null when absent). */
    private static final class Shape {
        final Method watched;
        final Method seriesInfo;

        Shape(Method watched, Method seriesInfo) {
            this.watched = watched;
            this.seriesInfo = seriesInfo;
        }
    }

    private static final class MethodRef {
        final Method method;

        MethodRef(Method method) {
            this.method = method;
        }
    }

    private static final ConcurrentHashMap<Class<?>, Shape> VIDEO_SHAPES =
            new ConcurrentHashMap<Class<?>, Shape>();
    private static final ConcurrentHashMap<Class<?>, MethodRef> EPISODE_METHODS =
            new ConcurrentHashMap<Class<?>, MethodRef>();
    private static final ConcurrentHashMap<Class<?>, MethodRef> INVALIDATE_METHODS =
            new ConcurrentHashMap<Class<?>, MethodRef>();

    private SpoilerHide() {
    }

    /** One line per play when something is hidden, so a test round can see it: what and which episode, no names. */
    private static volatile boolean noted;
    /** That line, read by the self test. */
    static volatile String lastNote;

    /** A new play: the next thing hidden is logged again. */
    static void newPlay() {
        noted = false;
    }

    private static void noteHidden(Object video, String what) {
        if (noted) return;
        noted = true;
        String episode = "";
        try {
            Object info = video.getClass().getMethod("getSeriesInfo").invoke(video);
            Object season = info.getClass().getMethod("getSeason").invoke(info);
            episode = " S" + season + "E" + info.getClass().getMethod("getEpisode").invoke(info);
        } catch (Throwable ignored) {
            // No episode numbers: the line still says that it acted.
        }
        lastNote = "hid the " + what + " of an unwatched episode" + episode;
        Log.i("SpoilerHide", lastNote);
    }

    /** Package-private test reset. Never called in production. */
    static void resetForTest(Boolean override, boolean markSetupDone) {
        testEnabled = override;
        enabled = Boolean.TRUE.equals(override);
        setupDone = markSetupDone;
        composeState = null;
        composeGet = null;
        composeSet = null;
        REFRESH_CACHE.clear();
        BINDINGS.clear();
        noted = false;
        lastNote = null;
    }

    /**
     * The default preferences file by name (what androidx PreferenceManager would open, and what
     * the Mod settings screen writes), so builds without androidx.preference work too.
     */
    private static SharedPreferences prefsOf(Application app) {
        return app.getSharedPreferences(app.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    /** The setting, read fresh from the preferences (legacy paths, unchanged). */
    public static boolean isEnabled() {
        Boolean override = testEnabled;
        if (override != null) return override;
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            Method current = thread.getMethod("currentApplication");
            Application app = (Application) current.invoke(null);
            if (app == null) return false;
            SharedPreferences prefs = prefsOf(app);
            if (prefs == null) return false;
            return prefs.getBoolean(KEY, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * The setting for the hot getter path: cached after the first successful call, a change
     * listener on the default SharedPreferences keeps it current. Before the application exists
     * it returns false and tries again on the next call.
     */
    private static boolean cachedEnabled() {
        Boolean override = testEnabled;
        if (override != null) return override;
        if (!setupDone) setup();
        Object state = composeState;
        Method get = composeGet;
        if (state != null && get != null) {
            try {
                return Boolean.TRUE.equals(get.invoke(state));
            } catch (Throwable ignored) {
            }
        }
        return enabled;
    }

    private static void initComposeState(boolean initial) {
        if (composeState != null) return;
        try {
            Class<?> kt = Class.forName("androidx.compose.runtime.SnapshotStateKt");
            Class<?> policyType = Class.forName("androidx.compose.runtime.SnapshotMutationPolicy");
            Object policy = kt.getMethod("structuralEqualityPolicy").invoke(null);
            Object state = kt.getMethod("mutableStateOf", Object.class, policyType)
                    .invoke(null, Boolean.valueOf(initial), policy);
            if (state == null) return;
            Method get = state.getClass().getMethod("getValue");
            Method set = state.getClass().getMethod("setValue", Object.class);
            get.setAccessible(true);
            set.setAccessible(true);
            composeGet = get;
            composeSet = set;
            composeState = state;
        } catch (Throwable ignored) {
            // Compose runtime absent (1.6.12 / JVM tests) or obfuscated: volatile boolean fallback.
        }
    }

    private static synchronized void setup() {
        if (setupDone) return;
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            Method current = thread.getMethod("currentApplication");
            Application app = (Application) current.invoke(null);
            if (app == null) return;
            SharedPreferences prefs = prefsOf(app);
            if (prefs == null) return;
            enabled = prefs.getBoolean(KEY, false);
            initComposeState(enabled);
            listener = new SharedPreferences.OnSharedPreferenceChangeListener() {
                @Override
                public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
                    if (key == null || KEY.equals(key)) {
                        onSettingChanged(sharedPreferences.getBoolean(KEY, false));
                    }
                }
            };
            prefs.registerOnSharedPreferenceChangeListener(listener);
            setupDone = true;
        } catch (Throwable ignored) {
            // Retry on the next call.
        }
    }

    private static Shape shapeOf(Class<?> type) {
        Shape shape = VIDEO_SHAPES.get(type);
        if (shape == null) {
            Method watched = null;
            Method seriesInfo = null;
            try {
                watched = type.getMethod("getWatched");
            } catch (Throwable ignored) {
            }
            try {
                seriesInfo = type.getMethod("getSeriesInfo");
            } catch (Throwable ignored) {
            }
            shape = new Shape(watched, seriesInfo);
            Shape raced = VIDEO_SHAPES.putIfAbsent(type, shape);
            if (raced != null) shape = raced;
        }
        return shape;
    }

    private static Method episodeMethodOf(Class<?> type) {
        MethodRef ref = EPISODE_METHODS.get(type);
        if (ref == null) {
            Method method = null;
            try {
                method = type.getMethod("getEpisode");
            } catch (Throwable ignored) {
            }
            ref = new MethodRef(method);
            MethodRef raced = EPISODE_METHODS.putIfAbsent(type, ref);
            if (raced != null) ref = raced;
        }
        return ref.method;
    }

    /**
     * Compose builds, called from the patched Video.getThumbnail / getOverview: true when the
     * setting is ON and this is an UNWATCHED EPISODE (watched=false and seriesInfo present).
     * Watched episodes and movies (no seriesInfo) are never hidden. Fail soft: false.
     */
    public static boolean hidesEpisode(Object video) {
        if (video == null || !cachedEnabled()) return false;
        try {
            Shape shape = shapeOf(video.getClass());
            if (shape.watched == null || shape.seriesInfo == null) return false;
            if (Boolean.TRUE.equals(shape.watched.invoke(video))) return false;
            if (shape.seriesInfo.invoke(video) == null) return false;
            noteHidden(video, "details");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Compose builds, called from the patched Video.getTitle: "Episode N" for a hidden episode,
     * else null (the getter then returns the real title).
     */
    public static String hiddenTitle(Object video) {
        if (!hidesEpisode(video)) return null;
        try {
            Object info = shapeOf(video.getClass()).seriesInfo.invoke(video);
            if (info == null) return null;
            Method getter = episodeMethodOf(info.getClass());
            if (getter == null) return null;
            Object value = getter.invoke(info);
            long episode = value instanceof Number ? ((Number) value).longValue() : 0L;
            return episode > 0 ? "Episode " + episode : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** True when this video should show no thumbnail and no overview. */
    public static boolean hides(Object video) {
        if (video == null) return false;
        try {
            Method watched = video.getClass().getMethod("getWatched");
            Object value = watched.invoke(video);
            if (Boolean.TRUE.equals(value)) return false;
            return isEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String overviewOf(Object video) {
        if (video == null) return null;
        try {
            if (hides(video)) {
                noteHidden(video, "synopsis");
                return null;
            }
            Method getter = video.getClass().getMethod("getOverview");
            Object value = getter.invoke(video);
            return (String) value;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String thumbnailOf(Object video) {
        if (video == null) return null;
        try {
            if (hides(video)) {
                noteHidden(video, "picture");
                return null;
            }
            Method getter = video.getClass().getMethod("getThumbnail");
            Object value = getter.invoke(video);
            return (String) value;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Hidden label for unwatched episodes when spoiler mode is ON, else null
     * (caller runs the original label). Watched episodes and movies return null.
     */
    public static String episodeLabel(Object video) {
        if (video == null) return null;
        try {
            if (!hides(video)) return null;
            Method seriesInfo = video.getClass().getMethod("getSeriesInfo");
            Object info = seriesInfo.invoke(video);
            if (info == null) return null;
            Object ep;
            try {
                ep = info.getClass().getMethod("getEpisode").invoke(info);
            } catch (NoSuchMethodException missing) {
                return null;
            }
            long episode = ep instanceof Number ? ((Number) ep).longValue() : 0L;
            if (episode <= 0) return null;
            noteHidden(video, "title");
            return "Episode " + episode;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method invalidateMethodOf(Class<?> type) {
        MethodRef ref = INVALIDATE_METHODS.get(type);
        if (ref == null) {
            Method method = null;
            try {
                method = type.getMethod("invalidateAll");
            } catch (Throwable ignored) {
            }
            ref = new MethodRef(method);
            MethodRef raced = INVALIDATE_METHODS.putIfAbsent(type, ref);
            if (raced != null) ref = raced;
        }
        return ref.method;
    }

    /**
     * Records a ViewDataBinding (header or episode card) right after its executeBindings() ran,
     * along with the spoiler state it bound with, so a toggle can invalidate it immediately.
     * Uses the cached setting (single volatile read) so every card scroll on the UI thread
     * does not redo reflection + SharedPreferences I/O.
     */
    public static void trackBinding(Object binding) {
        if (binding == null) return;
        try {
            BINDINGS.put(binding, cachedEnabled());
        } catch (Throwable ignored) {
            // Refresh tracking is optional.
        }
    }

    /** Invalidates every tracked DataBinding whose last-bound spoiler state differs from current. */
    static void refreshBindings(boolean current) {
        List<Object> stale = new ArrayList<Object>();
        synchronized (BINDINGS) {
            for (Map.Entry<Object, Boolean> entry : BINDINGS.entrySet()) {
                Object binding = entry.getKey();
                Boolean bound = entry.getValue();
                if (binding != null && (bound == null || bound != current)) {
                    stale.add(binding);
                }
            }
        }
        for (Object binding : stale) {
            try {
                Method invalidate = invalidateMethodOf(binding.getClass());
                if (invalidate != null) invalidate.invoke(binding);
            } catch (Throwable ignored) {
                // Refresh is optional; the binding keeps working.
            }
        }
    }

    /**
     * Called when the Hide spoilers toggle flips (from SpoilerSettings, ModSettingsActivity, or
     * the SharedPreferences listener): updates cached/Compose state and immediately refreshes
     * tracked header/card bindings and episode-row controllers. Idempotent: a repeated call
     * with the same value (apply() fires the pref listener synchronously, then the settings
     * row calls onSettingChanged again) is a no-op so bindings are not invalidated twice.
     */
    public static void onSettingChanged(boolean newValue) {
        if (setupDone && enabled == newValue) return;
        enabled = newValue;
        Object state = composeState;
        Method set = composeSet;
        if (state != null && set != null) {
            try {
                set.invoke(state, Boolean.valueOf(newValue));
            } catch (Throwable ignored) {
            }
        }
        refreshBindings(newValue);
        List<Object> controllers = new ArrayList<Object>();
        synchronized (REFRESH_CACHE) {
            for (Object controller : REFRESH_CACHE.keySet()) {
                if (controller != null) controllers.add(controller);
            }
        }
        for (Object controller : controllers) {
            refreshController(controller, newValue);
        }
    }

    private static void refreshController(Object controller, boolean current) {
        if (controller == null) return;
        try {
            Boolean last = REFRESH_CACHE.get(controller);
            if (last != null && last == current) return;
            if (last == null && !current) {
                REFRESH_CACHE.put(controller, false);
                return;
            }
            Method getAdapter = controller.getClass().getMethod("getRowAdapter");
            Object adapter = getAdapter.invoke(controller);
            if (adapter == null) {
                REFRESH_CACHE.put(controller, current);
                return;
            }
            Method sizeMethod = adapter.getClass().getMethod("size");
            Object sizeValue = sizeMethod.invoke(adapter);
            if (!(sizeValue instanceof Integer)) return;
            int size = (Integer) sizeValue;
            if (size <= 0) {
                REFRESH_CACHE.put(controller, current);
                return;
            }
            Method notifyMethod = adapter.getClass().getMethod(
                    "notifyArrayItemRangeChanged", int.class, int.class);
            notifyMethod.invoke(adapter, 0, size);
            REFRESH_CACHE.put(controller, current);
        } catch (Throwable ignored) {
            // Refresh is optional; the list keeps working with old rows.
        }
    }

    /**
     * Redraws the episode row and any stale header/card bindings when the setting changed.
     * Fail soft: any problem does nothing. Only parameter and result registers are used at call sites.
     */
    public static void refresh(Object controller) {
        boolean current = isEnabled();
        refreshController(controller, current);
        refreshBindings(current);
    }

    /**
     * onResume entry: takes the fragment (p0) so the hook needs no new registers, then resolves
     * the controller and refreshes both the episode row and any stale header/card bindings.
     */
    public static void refreshFragment(Object fragment) {
        boolean current = isEnabled();
        if (fragment != null) {
            try {
                Method getter;
                try {
                    getter = fragment.getClass().getDeclaredMethod("getController");
                } catch (NoSuchMethodException missing) {
                    getter = fragment.getClass().getMethod("getController");
                }
                getter.setAccessible(true);
                Object controller = getter.invoke(fragment);
                refreshController(controller, current);
            } catch (Throwable ignored) {
                // Controller refresh is optional; header bindings still refresh below.
            }
        }
        refreshBindings(current);
    }
}
