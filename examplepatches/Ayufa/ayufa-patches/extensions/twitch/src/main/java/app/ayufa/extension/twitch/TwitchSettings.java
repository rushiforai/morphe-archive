package app.ayufa.extension.twitch;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Runtime settings store and Application/Activity lifecycle tracker for Ayufa Twitch patches.
 */
@SuppressWarnings("unused")
public final class TwitchSettings {
    private static final String PREFS_NAME = "ayufa_twitch_settings";

    // Turbo Proxy & Ads
    public static final String KEY_PROXY_ENABLED = "turbo_proxy_enabled";
    public static final String KEY_PROXY_URL = "turbo_proxy_url";
    public static final String KEY_AUTO_FALLBACK = "turbo_auto_fallback";
    public static final String KEY_AD_SWITCH = "turbo_ad_switch";
    public static final String KEY_BLOCK_DISPLAY_ADS = "block_display_ads";
    public static final String KEY_BLOCK_CLIENT_ADS = "block_client_ads";

    // Chat & Rewards
    public static final String KEY_AUTO_CLAIM_POINTS = "auto_claim_points";
    public static final String KEY_AUTO_CLAIM_DROPS = "auto_claim_drops";
    public static final String KEY_SHOW_DELETED_MESSAGES = "show_deleted_messages";
    public static final String KEY_HIGHLIGHT_DELETED_MESSAGES = "highlight_deleted_messages";
    public static final String KEY_REVEAL_CENSORED_MESSAGES = "reveal_censored_messages";
    public static final String KEY_IGNORE_CHAT_CLEARS = "ignore_chat_clears";
    public static final String KEY_HIDE_EMPTY_CHAT_HEADER_BAND = "hide_empty_chat_header_band";
    public static final String KEY_CHAT_TIMESTAMPS = "chat_timestamps";
    public static final String KEY_SEVEN_TV_EMOTES = "seven_tv_emotes";

    // Playback & Navigation
    public static final String KEY_BACKGROUND_AUDIO = "background_audio";
    public static final String KEY_STARTUP_TAB = "startup_tab";
    public static final String KEY_HOLD_2X_SPEED = "hold_2x_speed";
    public static final String KEY_RELOAD_BUTTON = "reload_stream_button";
    public static final String KEY_NATIVE_PLAYER = "use_native_player";

    // Interface & Theme
    public static final String KEY_AMOLED_BLACK = "amoled_black";
    public static final String KEY_EXACT_COUNTS = "exact_counts";
    public static final String KEY_BLOCK_UPDATES = "block_updates";
    public static final String KEY_HIDE_SHARE_BUTTON = "hide_share_button";
    public static final String KEY_HIDE_CLIP_BUTTON = "hide_clip_button";
    public static final String KEY_HIDE_CAST_BUTTON = "hide_cast_button";
    public static final String KEY_HIDE_CONTENT_LABEL = "hide_content_label";
    public static final String KEY_HIDE_PROMOTIONS = "hide_promotions";
    public static final String KEY_HIDE_BITS = "hide_bits";
    public static final String KEY_HIDE_LEADERBOARDS = "hide_leaderboards";
    public static final String KEY_HIDE_CREATE_BUTTON = "hide_create_button";

    // Language
    public static final String KEY_LANGUAGE = "ui_language";

    // Upstream no longer ships a public Turbo proxy: ad blocking is done on-device by the
    // built-in relay (same direction as VideoAdBlockForTwitch v6.1+). A server URL is optional
    // and only used when the user configures their own Turbo sharing server.
    public static final String DEFAULT_SERVER_URL = "";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;
    private static final Map<Class<?>, Object> OPEN_ACTIONS = new HashMap<>();

    private TwitchSettings() {
    }

    /**
     * Injection point: called at the start of TwitchApplication.onCreate().
     */
    public static void init(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            appContext = app;
            if (prefs == null) {
                prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
            if (!lifecycleRegistered && app instanceof Application) {
                synchronized (TwitchSettings.class) {
                    if (!lifecycleRegistered) {
                        lifecycleRegistered = true;
                        Application application = (Application) app;
                        application.registerActivityLifecycleCallbacks(new LifecycleTracker());
                        TwitchTheme.init(application);
                    }
                }
            }
            TwitchTurboProxy.scheduleBackgroundCheck();
        } catch (Throwable ignored) {
        }
    }

    public static Context context() {
        return appContext;
    }

    public static Activity currentActivity() {
        Activity a = resumedActivity.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            return a;
        }
        return null;
    }

    private static SharedPreferences prefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        Context c = appContext;
        if (c != null) {
            p = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs = p;
        }
        return p;
    }

    public static boolean isEnabled(String key, boolean defaultValue) {
        SharedPreferences p = prefs();
        return p == null ? defaultValue : p.getBoolean(key, defaultValue);
    }

    // Settings whose effect is only picked up when Twitch starts fresh.
    private static final String[] RESTART_REQUIRED_KEYS = {
            KEY_HIDE_CREATE_BUTTON,
            KEY_AMOLED_BLACK,
            KEY_STARTUP_TAB,
    };

    /**
     * True for settings that only take effect after Twitch is restarted (for example the
     * Home '+' button is hidden once when the landing screen is created, the AMOLED theme is
     * applied to newly created activities, and the startup tab is resolved during launch).
     */
    public static boolean requiresRestart(String key) {
        if (key == null) return false;
        for (String restartKey : RESTART_REQUIRED_KEYS) {
            if (restartKey.equals(key)) return true;
        }
        return false;
    }

    /** Relaunches Twitch with a fresh task and process so restart-only settings apply. */
    public static void restartApp(Context context) {
        Context launchContext = context != null ? context : appContext;
        if (launchContext == null) return;
        try {
            String packageName = launchContext.getPackageName();
            Intent launch = launchContext.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                ComponentName component = launch.getComponent();
                Intent intent;
                if (component != null) {
                    intent = Intent.makeRestartActivityTask(component);
                } else {
                    intent = new Intent(launch);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                }
                intent.setPackage(packageName);
                launchContext.startActivity(intent);
            }
        } catch (Throwable ignored) {
        }
        try {
            System.exit(0);
        } catch (Throwable ignored) {
        }
    }

    public static void setEnabled(String key, boolean value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static String getString(String key, String defaultValue) {
        SharedPreferences p = prefs();
        return p == null ? defaultValue : p.getString(key, defaultValue);
    }

    public static void setString(String key, String value) {
        SharedPreferences p = prefs();
        if (p != null) {
            if (value == null) {
                p.edit().remove(key).apply();
            } else {
                p.edit().putString(key, value).apply();
            }
        }
    }

    // Convenience getters
    public static boolean isProxyEnabled() { return isEnabled(KEY_PROXY_ENABLED, true); }
    public static boolean isAutoFallbackEnabled() { return isEnabled(KEY_AUTO_FALLBACK, true) && fallbackRelayPatched(); }
    public static boolean isAdSwitchEnabled() { return isEnabled(KEY_AD_SWITCH, true) && fallbackRelayPatched(); }

    /** Replaced at patch time when the Auto fallback relay patch is applied. */
    public static boolean fallbackRelayPatched() {
        return false;
    }
    public static boolean isBlockDisplayAdsEnabled() { return isEnabled(KEY_BLOCK_DISPLAY_ADS, true); }
    public static boolean isBlockClientAdsEnabled() { return isEnabled(KEY_BLOCK_CLIENT_ADS, true); }

    public static boolean isAutoClaimPointsEnabled() { return isEnabled(KEY_AUTO_CLAIM_POINTS, true); }
    public static boolean isAutoClaimDropsEnabled() { return isEnabled(KEY_AUTO_CLAIM_DROPS, true); }
    public static boolean isShowDeletedMessagesEnabled() { return isEnabled(KEY_SHOW_DELETED_MESSAGES, true); }
    public static boolean isHighlightDeletedMessagesEnabled() { return isEnabled(KEY_HIGHLIGHT_DELETED_MESSAGES, true) && highlightDeletedMessagesPatched(); }
    /** Replaced at patch time when the Highlight deleted messages patch is applied. */
    public static boolean highlightDeletedMessagesPatched() { return false; }
    public static boolean isRevealCensoredMessagesEnabled() { return isEnabled(KEY_REVEAL_CENSORED_MESSAGES, true); }
    public static boolean isHideEmptyChatHeaderBandEnabled() { return isEnabled(KEY_HIDE_EMPTY_CHAT_HEADER_BAND, true); }
    public static boolean isHideCreateButtonEnabled() { return isEnabled(KEY_HIDE_CREATE_BUTTON, true); }
    public static boolean isIgnoreChatClearsEnabled() { return isEnabled(KEY_IGNORE_CHAT_CLEARS, true); }
    public static boolean isChatTimestampsEnabled() { return isEnabled(KEY_CHAT_TIMESTAMPS, false); }
    public static boolean isSevenTvEmotesEnabled() { return isEnabled(KEY_SEVEN_TV_EMOTES, true); }

    public static String getBackgroundAudioMode() { return getString(KEY_BACKGROUND_AUDIO, "1"); }

    public static String getStartupTabMode() {
        String stored = getString(KEY_STARTUP_TAB, "");
        if (stored != null && !stored.isEmpty()) return stored;
        String patched = patchedStartupTab();
        return (patched != null && !patched.isEmpty()) ? patched : "0";
    }

    /** Replaced at patch time if the user selected a default startup tab option. */
    public static String patchedStartupTab() {
        return null;
    }

    public static boolean isHold2xSpeedEnabled() { return isEnabled(KEY_HOLD_2X_SPEED, true); }
    public static boolean isReloadButtonEnabled() { return isEnabled(KEY_RELOAD_BUTTON, true); }
    public static boolean isNativePlayerEnabled() { return isEnabled(KEY_NATIVE_PLAYER, true); }
    public static boolean isAmoledBlackEnabled() { return isEnabled(KEY_AMOLED_BLACK, false); }
    public static boolean isExactCountsEnabled() { return isEnabled(KEY_EXACT_COUNTS, false); }
    public static boolean isBlockUpdatesEnabled() { return isEnabled(KEY_BLOCK_UPDATES, true); }
    public static boolean isHideShareButtonEnabled() { return isEnabled(KEY_HIDE_SHARE_BUTTON, true); }
    public static boolean isHideClipButtonEnabled() { return isEnabled(KEY_HIDE_CLIP_BUTTON, true); }
    public static boolean isHideCastButtonEnabled() { return isEnabled(KEY_HIDE_CAST_BUTTON, true); }
    public static boolean isHideContentLabelEnabled() { return isEnabled(KEY_HIDE_CONTENT_LABEL, true); }
    public static boolean isHidePromotionsEnabled() { return isEnabled(KEY_HIDE_PROMOTIONS, true); }
    public static boolean isHideBitsEnabled() { return isEnabled(KEY_HIDE_BITS, true); }
    public static boolean isHideLeaderboardsEnabled() { return isEnabled(KEY_HIDE_LEADERBOARDS, true); }

    public static String getLanguageCode() {
        return getString(KEY_LANGUAGE, TwitchI18n.LANG_SYSTEM);
    }

    public static void setLanguageCode(String code) {
        setString(KEY_LANGUAGE, code == null ? TwitchI18n.LANG_SYSTEM : code);
    }

    public static String getServerUrl() {
        String stored = normalizeServer(getString(KEY_PROXY_URL, ""));
        // The old public Turbo servers are gone; treat a saved copy of them as unset so the
        // on-device ad swap (or the current default / patched server URL) is used instead.
        String lower = stored.toLowerCase(java.util.Locale.ROOT);
        if (lower.contains("adblock.muleyo.dev") || lower.contains("as.luminous.dev")) {
            stored = "";
        }
        if (TwitchTurboProxy.isValidServerUrl(stored)) {
            return stored;
        }
        String patched = normalizeServer(patchedServerUrl());
        if (TwitchTurboProxy.isValidServerUrl(patched)) {
            return patched;
        }
        return DEFAULT_SERVER_URL;
    }

    public static String getDefaultServerUrl() {
        String patched = normalizeServer(patchedServerUrl());
        return TwitchTurboProxy.isValidServerUrl(patched) ? patched : DEFAULT_SERVER_URL;
    }

    /** True when no external Turbo server is configured and ad blocking runs fully on-device. */
    public static boolean isLocalAdSwap() {
        return getServerUrl().isEmpty();
    }

    public static void setServerUrl(String url) {
        String normalized = normalizeServer(url);
        setString(KEY_PROXY_URL, normalized);
        TwitchTurboProxy.resetHealth();
        TwitchTurboProxy.checkHealthAsync(null);
    }

    public static String normalizeServer(String url) {
        if (url == null) return "";
        String s = url.trim();
        while (s.endsWith("/")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    /** Replaced at patch time if the user configured the serverUrl patch option. */
    public static String patchedServerUrl() {
        return null;
    }

    /**
     * Injection point: returns a Kotlin Function0 proxy (even when R8-renamed) that opens the
     * Ayufa Twitch Settings UI when tapped in Twitch's Compose Settings screen.
     */
    public static synchronized Object openAction(Class<?> function0) {
        Object action = OPEN_ACTIONS.get(function0);
        if (action == null) {
            action = Proxy.newProxyInstance(
                    function0.getClassLoader(),
                    new Class<?>[]{function0},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("invoke".equals(name)) {
                                openScreen();
                                return null;
                            }
                            if ("equals".equals(name)) {
                                return proxy == (args != null && args.length > 0 ? args[0] : null);
                            }
                            if ("hashCode".equals(name)) {
                                return System.identityHashCode(proxy);
                            }
                            return "Ayufa Twitch Settings";
                        }
                    }
            );
            OPEN_ACTIONS.put(function0, action);
        }
        return action;
    }

    public static void openScreen() {
        Activity activity = currentActivity();
        if (activity != null) {
            TwitchSettingsUi.show(activity);
        }
    }

    private static final class LifecycleTracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            if (resumedActivity.get() == null) {
                resumedActivity = new WeakReference<>(activity);
            }
        }

        @Override public void onActivityStarted(Activity activity) {}

        @Override
        public void onActivityResumed(Activity activity) {
            resumedActivity = new WeakReference<>(activity);
            TwitchTurboProxy.maybeRefreshHealth();
        }

        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (resumedActivity.get() == activity) {
                resumedActivity = new WeakReference<>(null);
            }
        }
    }
}
