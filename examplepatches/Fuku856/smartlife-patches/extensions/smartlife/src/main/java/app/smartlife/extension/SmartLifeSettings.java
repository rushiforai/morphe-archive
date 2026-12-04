package app.smartlife.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime, in-app settings for the SmartLife patches, backed by SharedPreferences.
 *
 * The context is captured from {@link SignatureSpoof#attachBaseContext} by passing the
 * Application itself: during attachBaseContext, Context.getApplicationContext() is still null
 * (the framework has not registered the Application yet), so it must not be relied on.
 * As a fallback the settings screen also passes its Activity, and the current Application is
 * looked up through ActivityThread.
 */
@SuppressWarnings("unused")
public final class SmartLifeSettings {
    private static final String PREFS = "smartlife_patches";
    static final String LOG_TAG = "SmartLifePatches";

    // Patch IDs recorded at patch time by appliedPatchesPatch; keep in sync with AppliedPatchesPatch.kt.
    static final String PATCH_HIDE_AI = "hide_ai";
    static final String PATCH_HIDE_AI_PLUS_BADGE = "hide_ai_plus_badge";
    static final String PATCH_HIDE_HOME_RECOMMENDATIONS = "hide_home_recommendations";
    static final String PATCH_HIDE_SMART_APP_TAB = "hide_smart_app_tab";
    static final String PATCH_HIDE_SCENE_RECOMMENDATIONS = "hide_scene_recommendations";
    static final String PATCH_HIDE_NAVIGATION_TABS = "hide_navigation_tabs";
    static final String PATCH_LIQUID_GLASS = "liquid_glass_navigation";

    static final String KEY_HIDE_AI = "hide_ai_assistant";
    static final String KEY_HIDE_AI_PLUS_BADGE = "hide_ai_plus_badge";
    static final String KEY_HIDE_HOME_RECOMMENDATIONS = "hide_home_recommendations";
    static final String KEY_HIDE_SMART_APP_TAB = "hide_smart_app_tab";
    static final String KEY_HIDE_SCENE_RECOMMENDATIONS = "hide_scene_recommendations";
    static final String KEY_HIDE_NAV_EXPLORE = "hide_nav_explore";
    static final String KEY_HIDE_NAV_SMART = "hide_nav_smart";
    static final String KEY_HIDE_NAV_MALL = "hide_nav_mall";
    static final String KEY_LIQUID_GLASS_NAV = "liquid_glass_navigation";
    static final String KEY_LIQUID_GLASS_REFRACTION = "liquid_glass_refraction";
    static final String KEY_LIQUID_GLASS_LABELS = "liquid_glass_labels";
    static final String KEY_LIQUID_GLASS_BOTTOM = "liquid_glass_bottom_margin";
    static final String KEY_LIQUID_GLASS_SIDE = "liquid_glass_side_margin";

    /** Floating bar position, in dp: {min, max, step, default}. The only place the range is set. */
    static final int[] LIQUID_GLASS_BOTTOM_RANGE = {0, 48, 1, 8};
    static final int[] LIQUID_GLASS_SIDE_RANGE = {0, 64, 1, 16};

    /** TabConfig.name of the navigation-bar tabs, as in assets/tab_config.json. */
    private static final String TAB_HOME = "thing_device";
    /** Home of the whole-house tab set, which replaces thing_device there. */
    private static final String TAB_HOME_LIGHT_ROOM = "light_room_page_index";
    private static final String TAB_SMART = "thing_scene";
    private static final String TAB_EXPLORE = "thing_smart_tab";
    private static final String TAB_MALL = "mall";
    private static final String TAB_PROFILE = "thing_personal";

    /** Runtime-configurable patches that were applied when building this APK. */
    private static final Set<String> APPLIED_PATCHES;

    static {
        Set<String> applied = new HashSet<>();
        try {
            for (String entry : appliedPatchesSpec().split(";")) {
                if (entry.isEmpty() || entry.startsWith("@")) continue;
                applied.add(entry);
            }
        } catch (Throwable ignored) {
        }
        APPLIED_PATCHES = Collections.unmodifiableSet(applied);
    }

    private static Context appContext;

    private SmartLifeSettings() {}

    /**
     * Rewritten at patch time: appliedPatchesPatch appends ";id" entries to this string constant
     * (found by its "@smartlife-applied-patches@" prefix). Must stay a plain string literal, and
     * the marker must not appear anywhere else.
     */
    private static String appliedPatchesSpec() {
        return "@smartlife-applied-patches@";
    }

    /** Whether the runtime-configurable patch identified by {@code patchId} was applied. */
    static boolean isPatchApplied(String patchId) {
        return patchId != null && APPLIED_PATCHES.contains(patchId);
    }

    static void init(Context context) {
        if (context == null || appContext != null) return;
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
    }

    private static Context context() {
        if (appContext == null) {
            try {
                Object app = Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                if (app instanceof Application) {
                    appContext = (Application) app;
                }
            } catch (Throwable ignored) {
            }
        }
        return appContext;
    }

    private static SharedPreferences prefs() {
        Context context = context();
        if (context == null) return null;
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean getBoolean(String key, boolean defaultValue) {
        try {
            SharedPreferences p = prefs();
            return p == null ? defaultValue : p.getBoolean(key, defaultValue);
        } catch (Throwable t) {
            return defaultValue;
        }
    }

    /**
     * Toggle values read by patched app code, cached after the first successful read. These
     * getters sit on hot paths (the flag getter runs for every feature-flag read, and some of
     * them happen while lists bind/scroll), so SharedPreferences is not consulted every time.
     * Changes still take effect after an app restart, as the settings screen says.
     */
    private static final Map<String, Boolean> toggleCache = new ConcurrentHashMap<>();

    private static boolean cachedToggle(String key, boolean defaultValue) {
        Boolean cached = toggleCache.get(key);
        if (cached != null) return cached;
        boolean value = getBoolean(key, defaultValue);
        // Only cache a real read; a read before the context is captured returns the default.
        if (context() != null) toggleCache.put(key, value);
        return value;
    }

    static int getInt(String key, int defaultValue) {
        try {
            SharedPreferences p = prefs();
            return p == null ? defaultValue : p.getInt(key, defaultValue);
        } catch (Throwable t) {
            return defaultValue;
        }
    }

    static boolean setInt(String key, int value) {
        try {
            SharedPreferences p = prefs();
            return p != null && p.edit().putInt(key, value).commit();
        } catch (Throwable t) {
            return false;
        }
    }

    /** The saved value clamped to its range, so a hand-edited value cannot break the layout. */
    static int rangedInt(String key, int[] range) {
        int value = getInt(key, range[3]);
        return Math.max(range[0], Math.min(range[1], value));
    }

    static boolean setBoolean(String key, boolean value) {
        try {
            SharedPreferences p = prefs();
            // commit() so the value is on disk before the user restarts the app.
            return p != null && p.edit().putBoolean(key, value).commit();
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Called from the patched AI-enabled check(s) and from {@link ConfigOverrides} for the AI
     * flags. Default: hidden.
     */
    public static boolean hideAiAssistant() {
        return cachedToggle(KEY_HIDE_AI, true);
    }

    /**
     * Called from the patched AI Plus badge check (the "Plus" item next to the home "+" button).
     * Only matters while the AI assistant is shown: the app never shows the badge without it.
     * Default: hidden.
     */
    public static boolean hideAiPlusBadge() {
        return cachedToggle(KEY_HIDE_AI_PLUS_BADGE, true);
    }

    /** Called from the patched home "おすすめ" (FindMore) card builder. Default: hidden. */
    public static boolean hideHomeRecommendations() {
        return cachedToggle(KEY_HIDE_HOME_RECOMMENDATIONS, true);
    }

    /** Smart tab: hide the "Smart App" (AI app builder) tab. Default: hidden. */
    public static boolean hideSmartAppTab() {
        return cachedToggle(KEY_HIDE_SMART_APP_TAB, true);
    }

    /**
     * Smart tab: hide the recommended scenes ("お勧め") under the automation / tap-to-run lists.
     * Called from the patched SceneRecommendServiceImpl factory. Default: hidden.
     */
    public static boolean hideSceneRecommendations() {
        return cachedToggle(KEY_HIDE_SCENE_RECOMMENDATIONS, true);
    }

    /**
     * Called just before the scene tab container returns its tab map (tab type -> tab config).
     * Removes the Smart App tab when the toggle is on. Returns a copy so an immutable map from
     * the app is never mutated; iteration order (the tab order) is kept.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Map filterSceneTabs(Map tabs, int smartAppTabType) {
        try {
            if (tabs == null || !hideSmartAppTab()) return tabs;
            Integer key = smartAppTabType;
            if (!tabs.containsKey(key)) return tabs;
            Map copy = new LinkedHashMap(tabs);
            copy.remove(key);
            return copy;
        } catch (Throwable t) {
            return tabs;
        }
    }

    /**
     * Navigation bar: draw it as a floating liquid glass capsule. Only has an effect when the
     * "Liquid glass navigation bar" patch is applied. Default: on.
     */
    public static boolean liquidGlassNavigation() {
        return cachedToggle(KEY_LIQUID_GLASS_NAV, true);
    }

    /**
     * Floating glass bar: refract the screen behind it (Android 13+). When off, the bar keeps
     * its floating capsule, lens and gestures with a translucent material, and the screen is
     * not recorded for the glass. Default: on.
     */
    public static boolean liquidGlassRefraction() {
        return cachedToggle(KEY_LIQUID_GLASS_REFRACTION, true);
    }

    /** Floating glass bar: show the tab labels under the icons. Default: shown. */
    public static boolean liquidGlassLabels() {
        return cachedToggle(KEY_LIQUID_GLASS_LABELS, true);
    }

    /** Floating glass bar: gap between the bar and the bottom of the screen, in dp. */
    public static int liquidGlassBottomMarginDp() {
        return rangedInt(KEY_LIQUID_GLASS_BOTTOM, LIQUID_GLASS_BOTTOM_RANGE);
    }

    /** Floating glass bar: minimum gap between the bar and each side of the screen, in dp. */
    public static int liquidGlassSideMarginDp() {
        return rangedInt(KEY_LIQUID_GLASS_SIDE, LIQUID_GLASS_SIDE_RANGE);
    }

    /** Navigation bar: hide the Explore tab. Default: shown. */
    public static boolean hideNavExplore() {
        return cachedToggle(KEY_HIDE_NAV_EXPLORE, false);
    }

    /** Navigation bar: hide the Smart (scenes / automation) tab. Default: shown. */
    public static boolean hideNavSmart() {
        return cachedToggle(KEY_HIDE_NAV_SMART, false);
    }

    /** Navigation bar: hide the Mall tab. Default: shown. */
    public static boolean hideNavMall() {
        return cachedToggle(KEY_HIDE_NAV_MALL, false);
    }

    private static Field tabNameField;

    private static String tabName(Object tab) throws ReflectiveOperationException {
        Field field = tabNameField;
        if (field == null || field.getDeclaringClass() != tab.getClass()) {
            field = tab.getClass().getField("name");
            tabNameField = field;
        }
        Object name = field.get(tab);
        return name instanceof String ? (String) name : null;
    }

    private static boolean isHiddenTab(String name) {
        if (TAB_EXPLORE.equals(name)) return hideNavExplore();
        if (TAB_SMART.equals(name)) return hideNavSmart();
        if (TAB_MALL.equals(name)) return hideNavMall();
        return false;
    }

    private static boolean navFilterFailureLogged;

    /**
     * Called at the start of the navigation-bar builder with its tab list (TabConfig objects).
     * Returns a copy without the tabs whose toggle is on; the app caches the parsed
     * tab_config.json, so its list is never mutated.
     *
     * Tabs are only removed from a list that has both Home and Profile, which are never removed
     * themselves. Counting entries is not enough: entries such as "debug" or a Mall tab that is
     * off in the region build no tab, and a single built tab makes the app drop the bottom bar,
     * which would also hide Profile and so the way back to this setting. Tab sets without both
     * (EAA, spatial) are left as they are. The original list is also returned
     * if anything goes wrong; that is logged once.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List filterNavigationTabs(List tabs) {
        try {
            if (tabs == null || tabs.isEmpty()) return tabs;
            if (!hideNavExplore() && !hideNavSmart() && !hideNavMall()) return tabs;
            boolean hasHome = false;
            boolean hasProfile = false;
            List copy = new ArrayList(tabs.size());
            for (Object tab : tabs) {
                String name = tab == null ? null : tabName(tab);
                if (TAB_HOME.equals(name) || TAB_HOME_LIGHT_ROOM.equals(name)) hasHome = true;
                if (TAB_PROFILE.equals(name)) hasProfile = true;
                if (isHiddenTab(name)) continue;
                copy.add(tab);
            }
            if (!hasHome || !hasProfile || copy.size() == tabs.size()) return tabs;
            return copy;
        } catch (Throwable t) {
            if (!navFilterFailureLogged) {
                navFilterFailureLogged = true;
                Log.w(LOG_TAG, "Navigation tabs were not filtered; showing all tabs", t);
            }
            return tabs;
        }
    }
}
