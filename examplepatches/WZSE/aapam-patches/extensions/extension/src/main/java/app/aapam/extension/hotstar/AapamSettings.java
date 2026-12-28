package app.aapam.extension.hotstar;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences-backed settings store for JioHotstar TV patches.
 */
public final class AapamSettings {

    public static final String PREFS_NAME = "aapam_hotstar_prefs";

    public static final String KEY_SPOOF_MOBILE_CLIENT = "spoof_mobile_client";
    public static final String KEY_REMOVE_ADS = "remove_ads";
    public static final String KEY_DISABLE_LAUNCH_SOUND = "disable_launch_sound";
    public static final String KEY_DEBUG_LOGS = "debug_logs";
    public static final String KEY_HIDE_4K_BADGE = "hide_4k_badge";
    public static final String KEY_HIDE_LIVE_VIEW_COUNTER = "hide_live_view_counter";
    public static final String KEY_HIDE_LIVE_BRAND_BADGE = "hide_live_brand_badge";

    private static volatile boolean hide4kBadgePatchEnabled = false;
    private static volatile boolean hideLiveViewCounterPatchEnabled = false;
    private static volatile boolean hideLiveBrandBadgePatchEnabled = false;

    private static final java.util.WeakHashMap<Object, java.lang.ref.WeakReference<android.view.View>>
        CONCURRENCY_VIEWS = new java.util.WeakHashMap<Object, java.lang.ref.WeakReference<android.view.View>>();
    private static final java.util.HashMap<String, Integer> VIEW_ID_CACHE =
        new java.util.HashMap<String, Integer>();

    private static final String[] COUNTER_VIEW_IDS = new String[] {
        "concurrency_only_layout",
        "concurrency_layout",
        "layout_concurrency_views",
        "live_logo_concurrency_text",
        "live_logo_views_text"
    };
    private static final String[] BRAND_VIEW_IDS = new String[] {
        "live_logo_image",
        "live_logo_display_image",
        "live_logo_display_text"
    };
    private static final String[] SEPARATOR_VIEW_IDS = new String[] {
        "dot_separator",
        "live_logo_divider"
    };
    private static final String CONCURRENCY_CONTAINER_ID = "live_logo_concurrency_layout";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    /**
     * Metadata for each configurable patch toggle.
     */
    public enum Toggle {
        SPOOF_MOBILE_CLIENT(
            KEY_SPOOF_MOBILE_CLIENT,
            "Pretend as Mobile App",
            "Rewrites playback headers to request mobile-tier streams.",
            true,
            null
        ),
        REMOVE_ADS(
            KEY_REMOVE_ADS,
            "Remove ads",
            "Blocks video ads, ad trackers, and promotional Home banners.",
            true,
            "Reload Home to update banner"
        ),
        DISABLE_LAUNCH_SOUND(
            KEY_DISABLE_LAUNCH_SOUND,
            "Disable launch sound",
            "Mutes the startup chime and opens as soon as background loading finishes.",
            true,
            "Takes effect on next launch"
        ),
        DEBUG_LOGS(
            KEY_DEBUG_LOGS,
            "Enable debug logs",
            "Prints HotstarNet diagnostic logs to logcat.",
            false,
            null
        ),
        HIDE_4K_BADGE(
            KEY_HIDE_4K_BADGE,
            "Hide 4K badge",
            "Hides the permanent ASLI 4K logo during playback to reduce OLED burn-in.",
            true,
            null
        ),
        HIDE_LIVE_VIEW_COUNTER(
            KEY_HIDE_LIVE_VIEW_COUNTER,
            "Hide live view counter",
            "Hides the live viewer count (e.g. Views) during live matches.",
            true,
            null
        ),
        HIDE_LIVE_BRAND_BADGE(
            KEY_HIDE_LIVE_BRAND_BADGE,
            "Hide live brand badge",
            "Hides the JioHotstar and LIVE logo overlay during live matches.",
            true,
            null
        );

        public static final Toggle[] ALL = values();

        private final String key;
        private final String title;
        private final String description;
        private final boolean defaultValue;
        private final String restartNote;

        Toggle(String key, String title, String description, boolean defaultValue, String restartNote) {
            this.key = key;
            this.title = title;
            this.description = description;
            this.defaultValue = defaultValue;
            this.restartNote = restartNote;
        }

        public String getKey() {
            return key;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public boolean getDefaultValue() {
            return defaultValue;
        }

        public String getRestartNote() {
            return restartNote;
        }
    }

    private AapamSettings() {
    }

    /**
     * Initializes the settings store with an application context. Safe to call multiple times.
     */
    public static synchronized void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        appContext = app;
        if (prefs == null) {
            prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    /**
     * Returns the stored application context, or {@code null} if {@link #init(Context)} has not run.
     */
    public static Context getAppContext() {
        return appContext;
    }

    public static boolean getBoolean(Toggle toggle) {
        if (toggle == null) {
            return false;
        }
        return getBoolean(toggle.key, toggle.defaultValue);
    }

    public static void setBoolean(Toggle toggle, boolean value) {
        if (toggle == null) {
            return;
        }
        setBoolean(toggle.key, value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        SharedPreferences p = prefs;
        if (p == null) {
            return defaultValue;
        }
        try {
            return p.getBoolean(key, defaultValue);
        } catch (Throwable ignored) {
            return defaultValue;
        }
    }

    public static void setBoolean(String key, boolean value) {
        if (key == null) {
            return;
        }
        SharedPreferences p = prefs;
        if (p == null) {
            return;
        }
        try {
            p.edit().putBoolean(key, value).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isSpoofMobileClientEnabled() {
        return getBoolean(Toggle.SPOOF_MOBILE_CLIENT);
    }

    public static void setSpoofMobileClientEnabled(boolean enabled) {
        setBoolean(Toggle.SPOOF_MOBILE_CLIENT, enabled);
    }

    public static boolean isRemoveAdsEnabled() {
        return getBoolean(Toggle.REMOVE_ADS);
    }

    public static void setRemoveAdsEnabled(boolean enabled) {
        setBoolean(Toggle.REMOVE_ADS, enabled);
    }

    public static boolean isDisableLaunchSoundEnabled() {
        return getBoolean(Toggle.DISABLE_LAUNCH_SOUND);
    }

    public static void setDisableLaunchSoundEnabled(boolean enabled) {
        setBoolean(Toggle.DISABLE_LAUNCH_SOUND, enabled);
    }

    public static boolean isDebugLogsEnabled() {
        return getBoolean(Toggle.DEBUG_LOGS);
    }

    /**
     * Overridden to {@code return true} at patch time by the "Hide 4K badge" patch.
     */
    public static boolean isHide4kBadgePatchEnabled() {
        return hide4kBadgePatchEnabled;
    }

    public static boolean isHide4kBadgeEnabled() {
        return isHide4kBadgePatchEnabled() && getBoolean(Toggle.HIDE_4K_BADGE);
    }

    public static int filter4kBadgeVisibility(int visibility) {
        return isHide4kBadgeEnabled() ? android.view.View.GONE : visibility;
    }

    /**
     * Overridden to {@code return true} at patch time by the "Hide live view counter" patch.
     */
    public static boolean isHideLiveViewCounterPatchEnabled() {
        return hideLiveViewCounterPatchEnabled;
    }

    public static boolean isHideLiveViewCounterEnabled() {
        return isHideLiveViewCounterPatchEnabled() && getBoolean(Toggle.HIDE_LIVE_VIEW_COUNTER);
    }

    /**
     * Overridden to {@code return true} at patch time by the "Hide live brand badge" patch.
     */
    public static boolean isHideLiveBrandBadgePatchEnabled() {
        return hideLiveBrandBadgePatchEnabled;
    }

    public static boolean isHideLiveBrandBadgeEnabled() {
        return isHideLiveBrandBadgePatchEnabled() && getBoolean(Toggle.HIDE_LIVE_BRAND_BADGE);
    }

    /**
     * Associates a {@code PlayerConcurrencyUiView} delegate instance with its owning root view.
     */
    public static void registerConcurrencyView(Object delegate, android.view.View root) {
        if (delegate == null || root == null) {
            return;
        }
        synchronized (CONCURRENCY_VIEWS) {
            CONCURRENCY_VIEWS.put(delegate, new java.lang.ref.WeakReference<android.view.View>(root));
        }
    }

    /**
     * Applies the live view counter and live brand badge visibility overrides after the player
     * updates {@code PlayerConcurrencyUiView}.
     */
    public static void applyConcurrencyVisibility(Object delegate) {
        boolean hideCounter = isHideLiveViewCounterEnabled();
        boolean hideBrand = isHideLiveBrandBadgeEnabled();
        if (!hideCounter && !hideBrand) {
            return;
        }
        if (delegate == null) {
            return;
        }
        android.view.View root = null;
        synchronized (CONCURRENCY_VIEWS) {
            java.lang.ref.WeakReference<android.view.View> ref = CONCURRENCY_VIEWS.get(delegate);
            if (ref != null) {
                root = ref.get();
            }
        }
        if (root == null) {
            return;
        }
        try {
            if (hideCounter && hideBrand) {
                hideByIdName(root, CONCURRENCY_CONTAINER_ID);
            }
            if (hideCounter) {
                for (int i = 0; i < COUNTER_VIEW_IDS.length; i++) {
                    hideByIdName(root, COUNTER_VIEW_IDS[i]);
                }
            }
            if (hideBrand) {
                for (int i = 0; i < BRAND_VIEW_IDS.length; i++) {
                    hideByIdName(root, BRAND_VIEW_IDS[i]);
                }
            }
            for (int i = 0; i < SEPARATOR_VIEW_IDS.length; i++) {
                hideByIdName(root, SEPARATOR_VIEW_IDS[i]);
            }
        } catch (Throwable t) {
            logDebug("[Concurrency] applyConcurrencyVisibility failed: " + t.getMessage());
        }
    }

    private static void hideByIdName(android.view.View root, String idName) {
        int id = resolveViewId(root, idName);
        if (id == 0) {
            return;
        }
        android.view.View target = root.findViewById(id);
        if (target != null && target.getVisibility() != android.view.View.GONE) {
            target.setVisibility(android.view.View.GONE);
        }
    }

    private static int resolveViewId(android.view.View root, String idName) {
        synchronized (VIEW_ID_CACHE) {
            Integer cached = VIEW_ID_CACHE.get(idName);
            if (cached != null) {
                return cached.intValue();
            }
        }
        android.content.Context ctx = root.getContext();
        if (ctx == null) {
            return 0;
        }
        int id = ctx.getResources().getIdentifier(idName, "id", ctx.getPackageName());
        if (id != 0) {
            synchronized (VIEW_ID_CACHE) {
                VIEW_ID_CACHE.put(idName, Integer.valueOf(id));
            }
        }
        return id;
    }

    /**
     * Logs a diagnostic message under the {@code HotstarNet} tag only when debug logs are enabled.
     */
    public static void logDebug(String message) {
        if (HeaderSpoofHelper.isDebugLoggingEnabled()) {
            android.util.Log.d("HotstarNet", message);
        }
    }

    /**
     * Signals the splash animation-complete event immediately when {@link Toggle#DISABLE_LAUNCH_SOUND}
     * is enabled, keeping the logo visible while removing any artificial animation delay.
     */
    public static void skipSplashWait(Object splashFragment) {
        if (!isDisableLaunchSoundEnabled() || splashFragment == null) {
            return;
        }
        try {
            Class<?> fragClass = splashFragment.getClass();
            Class<?> vmClass = Class.forName("com.hotstar.feature.splash.SplashViewModel");
            Object vm = null;
            for (java.lang.reflect.Method m : fragClass.getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == vmClass) {
                    vm = m.invoke(splashFragment);
                    break;
                }
            }
            if (vm == null) {
                return;
            }
            Class<?> eventBase = Class.forName("com.hotstar.feature.splash.d");
            Class<?> animDoneClass = Class.forName("com.hotstar.feature.splash.d$a");
            Object animDoneEvent = animDoneClass.getField("a").get(null);
            for (java.lang.reflect.Method m : vmClass.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == eventBase && m.getReturnType() == void.class) {
                    m.invoke(vm, animDoneEvent);
                    logDebug("[Splash] Skipped animation wait; transitioning as soon as startup completes");
                    return;
                }
            }
        } catch (Throwable t) {
            logDebug("[Splash] skipSplashWait failed: " + t.getMessage());
        }
    }

    /**
     * Returns an empty list when {@link Toggle#REMOVE_ADS} is enabled, otherwise returns {@code list} unchanged.
     */
    public static java.util.List<?> maybeEmptyList(java.util.List<?> list) {
        return isRemoveAdsEnabled() ? java.util.Collections.emptyList() : list;
    }

    public static void setDebugLogsEnabled(boolean enabled) {
        setBoolean(Toggle.DEBUG_LOGS, enabled);
    }
}
