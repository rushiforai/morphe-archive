package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import kotlin.jvm.functions.Function2;

@SuppressWarnings("unused")
public final class NavigationShortcuts {

    static final String FAVOURITE_ID = "ShortcutFavourite";
    static final String CUSTOM_FEED_ID = "ShortcutCustomFeed";
    static final String SAVED_ID = "ShortcutSaved";
    private static final String MODS_ID = "ShortcutMods";
    private static final String KEY_FAVOURITE_SUBREDDIT = "nav_bar_favourite_subreddit";
    private static final String FAVOURITE_SCREEN_CLASS =
            "com.reddit.screens.pager.v2.SubredditPagerV2Screen";
    private static final String CUSTOM_FEED_SCREEN_CLASS =
            "com.reddit.screen.customfeed.customfeed.CustomFeedScreen";
    private static final String CUSTOM_FEED_POSTS_SCREEN_CLASS =
            "com.reddit.feeds.custom.impl.screen.CustomFeedPostsScreen";
    private static final String SAVED_SCREEN_CLASS =
            "com.reddit.profile.ui.screens.detail.ProfileDetailsScreen";
    private static final String TAG = "bin0culars";
    private static final int COMPOSABLE_KEY_BASE = 0x62300000;
    private static final Pattern SUBREDDIT_PATTERN = Pattern.compile("[A-Za-z0-9_]{2,21}");

    private static final class ShortcutDef {
        final String id;
        final String labelKey;
        final String editorLabelKey;
        final String iconName;
        final String deepLink;
        final int composableKey;

        ShortcutDef(
                String id,
                String labelKey,
                String editorLabelKey,
                String iconName,
                String deepLink,
                int index) {
            this.id = id;
            this.labelKey = labelKey;
            this.editorLabelKey = editorLabelKey;
            this.iconName = iconName;
            this.deepLink = deepLink;
            this.composableKey = COMPOSABLE_KEY_BASE + index;
        }
    }

    private static final ShortcutDef[] CATALOGUE = {
        new ShortcutDef(
                FAVOURITE_ID,
                "bin0culars_nav_shortcut_favourite",
                "bin0culars_nav_shortcut_favourite_editor",
                "rslash",
                null,
                0),
        new ShortcutDef(
                "ShortcutChat",
                "bin0culars_nav_shortcut_chat",
                "bin0culars_nav_shortcut_chat_editor",
                "chat",
                "reddit://reddit/chat",
                1),
        new ShortcutDef(
                "ShortcutSettings",
                "bin0culars_nav_shortcut_settings",
                "bin0culars_nav_shortcut_settings_editor",
                "settings",
                "reddit://reddit/settings",
                2),
        new ShortcutDef(
                MODS_ID,
                "bin0culars_nav_shortcut_mods",
                "bin0culars_nav_shortcut_mods_editor",
                "tools",
                null,
                3),
        new ShortcutDef(
                "ShortcutPopular",
                "bin0culars_nav_shortcut_popular",
                "bin0culars_nav_shortcut_popular_editor",
                "popular",
                "reddit://reddit/r/popular",
                4),
        new ShortcutDef(
                SAVED_ID,
                "bin0culars_nav_shortcut_saved",
                "bin0culars_nav_shortcut_saved_editor",
                "save",
                null,
                5),
        new ShortcutDef(
                "ShortcutDrafts",
                "bin0culars_nav_shortcut_drafts",
                "bin0culars_nav_shortcut_drafts",
                "edit",
                "reddit://reddit/drafts",
                6),
        new ShortcutDef(
                "ShortcutModQueue",
                "bin0culars_nav_shortcut_modqueue",
                "bin0culars_nav_shortcut_modqueue",
                "modqueue",
                "reddit://reddit/mod/queue",
                7),
        new ShortcutDef(
                "ShortcutExplore",
                "bin0culars_nav_shortcut_explore",
                "bin0culars_nav_shortcut_explore",
                "discover",
                "reddit://reddit/explore",
                8),
        new ShortcutDef(
                CUSTOM_FEED_ID,
                "bin0culars_nav_shortcut_custom_feed",
                "bin0culars_nav_shortcut_custom_feed_editor",
                "customfeed",
                null,
                9),
    };

    private static final class IconContent implements Function2<Object, Object, Object> {
        private final Object icon;

        IconContent(Object icon) {
            this.icon = icon;
        }

        @Override
        public Object invoke(Object composer, Object changed) {
            drawIconBridge(icon, null, null, 0L, false, composer, 0, 0x1c);
            return null;
        }
    }

    private static final AtomicBoolean lifecycleRegistered = new AtomicBoolean(false);
    private static volatile WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static volatile Map<?, ?> iconRegistry;
    private static volatile List<Object> cachedModels;
    private static volatile Map<Object, String> modelToId = Collections.emptyMap();
    private static volatile int favouriteLabelResId;
    private static volatile int customFeedLabelResId;
    private static volatile int savedLabelResId;
    private static volatile String pendingId;
    private static volatile String activeId;
    private static volatile int activeResId;
    private static volatile String activeRawLabel;
    private static volatile WeakReference<Object> boundScreen = new WeakReference<>(null);
    private static volatile Object highlightState;
    private static volatile Method highlightStateGetValue;
    private static volatile Method highlightStateSetValue;
    private static volatile boolean highlightStateInitialized;

    private NavigationShortcuts() {}

    @SuppressWarnings("SameReturnValue")
    public static boolean isSupported() {
        return false; // Modified during patching.
    }

    public static void setIconRegistry(Map<?, ?> registry) {
        iconRegistry = registry;
    }

    private static String getIconRegistryClassName(Object scratch) {
        return null; // Modified during patching.
    }

    private static void drawIconBridge(
            Object icon,
            String description,
            Object modifier,
            long tint,
            boolean flag,
            Object composer,
            int changed,
            int defaults) {}

    private static Object newComposableBridge(int key, boolean tracked, Object block, Object scratch) {
        return null;
    }

    static Object createHighlightState(Object initial) {
        return null; // Modified during patching.
    }

    static List<Object> createModels(Object homeModel) {
        if (!isSupported()) {
            return Collections.emptyList();
        }
        List<Object> existing = cachedModels;
        if (existing != null) {
            return existing;
        }
        if (!(homeModel instanceof NavigationBarEditorPatch.ShortcutTabFactoryInterface)
                || !(homeModel instanceof NavigationBarEditorPatch.NavigationTabInterface)) {
            return Collections.emptyList();
        }

        registerLifecycleCallbacksOnce();

        Context context = GlassNavPatch.getApplicationContext();
        if (context == null) {
            return Collections.emptyList();
        }
        int homeLabelResId = ((NavigationBarEditorPatch.NavigationTabInterface) homeModel).bin0_getLabelResId();
        if (homeLabelResId == 0) {
            return Collections.emptyList();
        }

        synchronized (NavigationShortcuts.class) {
            if (cachedModels != null) {
                return cachedModels;
            }
            Map<?, ?> registry = ensureIconRegistry();
            if (registry == null) {
                return Collections.emptyList();
            }

            Resources res = context.getResources();
            String pkg = res.getResourcePackageName(homeLabelResId);
            NavigationBarEditorPatch.ShortcutTabFactoryInterface factory =
                    (NavigationBarEditorPatch.ShortcutTabFactoryInterface) homeModel;

            List<Object> models = new ArrayList<>(CATALOGUE.length);
            Map<Object, String> ids = new IdentityHashMap<>(CATALOGUE.length);
            for (ShortcutDef def : CATALOGUE) {
                Object iconObj = registry.get(def.iconName);
                if (iconObj == null) {
                    continue;
                }
                int labelResId = res.getIdentifier(def.labelKey, "string", pkg);
                if (labelResId == 0) {
                    continue;
                }
                Object iconComposable = newComposableBridge(
                        def.composableKey,
                        false,
                        new IconContent(iconObj),
                        null);
                if (iconComposable == null) {
                    continue;
                }
                Object model = factory.bin0_newShortcutTab(labelResId, labelResId, iconComposable);
                if (model != null) {
                    if (FAVOURITE_ID.equals(def.id)) {
                        favouriteLabelResId = labelResId;
                    } else if (CUSTOM_FEED_ID.equals(def.id)) {
                        customFeedLabelResId = labelResId;
                    } else if (SAVED_ID.equals(def.id)) {
                        savedLabelResId = labelResId;
                    }
                    models.add(model);
                    ids.put(model, def.id);
                }
            }

            modelToId = Collections.unmodifiableMap(ids);
            cachedModels = Collections.unmodifiableList(models);
            return cachedModels;
        }
    }

    private static Map<?, ?> ensureIconRegistry() {
        Map<?, ?> registry = iconRegistry;
        if (registry != null) {
            return registry;
        }
        String className = getIconRegistryClassName(null);
        if (className != null && !className.isEmpty()) {
            try {
                Class.forName(className, true, NavigationShortcuts.class.getClassLoader());
            } catch (Throwable ex) {
                Log.e(TAG, "Failed to initialize icon registry", ex);
            }
        }
        return iconRegistry;
    }

    static void registerLifecycleCallbacksOnce() {
        if (!lifecycleRegistered.compareAndSet(false, true)) {
            return;
        }
        Context context = GlassNavPatch.getApplicationContext();
        Context appContext = context != null ? context.getApplicationContext() : null;
        Application app = appContext instanceof Application
                ? (Application) appContext
                : (context instanceof Application ? (Application) context : null);
        if (app == null) {
            lifecycleRegistered.set(false);
            return;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                activityRef = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {}

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {}
        });
    }

    static String getName(Object model) {
        if (model == null) {
            return null;
        }
        return modelToId.get(model);
    }

    static boolean onClick(Object model) {
        String id = getName(model);
        if (id == null) {
            return false;
        }
        ShortcutDef def = findById(id);
        if (def == null) {
            return false;
        }
        boolean highlightable = isHighlightable(id);
        if (highlightable) {
            if (id.equals(activeId) && getActiveLabel() != null) {
                return true;
            }
            clearHighlight();
        }
        Activity activity = getCurrentActivity();
        if (MODS_ID.equals(id)) {
            if (activity != null) {
                BinocularsMods.openSettings(activity);
            }
            return true;
        }
        if (SAVED_ID.equals(id)) {
            pendingId = SAVED_ID;
            if (!NavigationBarEditorPatch.openSavedScreen()) {
                pendingId = null;
            }
            return true;
        }
        Context launchContext = activity != null ? activity : GlassNavPatch.getApplicationContext();
        if (launchContext == null) {
            return true;
        }
        String link;
        if (FAVOURITE_ID.equals(id)) {
            String subreddit = getFavouriteSubreddit();
            if (subreddit == null) {
                return true;
            }
            link = "reddit://reddit/r/" + Uri.encode(subreddit);
        } else if (CUSTOM_FEED_ID.equals(id)) {
            link = CustomFeedShortcut.getLink();
        } else {
            link = def.deepLink;
        }
        if (link == null) {
            return true;
        }
        if (highlightable) {
            pendingId = id;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            intent.setPackage(launchContext.getPackageName());
            if (activity == null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            launchContext.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            if (highlightable) {
                pendingId = null;
            }
            Log.e(TAG, "Shortcut activity not found: " + id, ex);
        } catch (Throwable ex) {
            if (highlightable) {
                pendingId = null;
            }
            Log.e(TAG, "Failed to open shortcut: " + id, ex);
        }
        return true;
    }

    public static void onScreenAttached(Object screen) {
        try {
            if (screen == null) {
                return;
            }
            String pending = pendingId;
            if (pending != null && matchesShortcutScreen(pending, screen.getClass().getName())) {
                int resId = getShortcutLabelResId(pending);
                String rawLabel = resolveRawLabel(resId);
                String label = resId != 0 ? barLabel(rawLabel, resId) : null;
                if (label != null) {
                    boundScreen = new WeakReference<>(screen);
                    activeId = pending;
                    activeResId = resId;
                    activeRawLabel = rawLabel;
                    setActiveLabel(label);
                }
                pendingId = null;
                return;
            }
            if (screen == boundScreen.get()) {
                int resId = activeResId;
                String label = resId != 0 ? barLabel(resolveRawLabel(resId), resId) : null;
                if (label != null) {
                    setActiveLabel(label);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onScreenDetached(Object screen) {
        try {
            if (screen == null) {
                return;
            }
            if (screen == boundScreen.get()) {
                setActiveLabel(null);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isTabSelected(String label, boolean original) {
        try {
            // Always read state so Compose subscribes to highlight changes.
            String activeLabel = getActiveLabel();
            if (activeLabel == null) {
                return original;
            }
            if (label == null) {
                return false;
            }
            return label.equals(activeLabel) || label.equals(activeRawLabel);
        } catch (Throwable ignored) {
            return original;
        }
    }

    static void clearHighlight() {
        pendingId = null;
        activeId = null;
        activeResId = 0;
        activeRawLabel = null;
        boundScreen = new WeakReference<>(null);
        setActiveLabel(null);
    }

    private static boolean isHighlightable(String id) {
        return FAVOURITE_ID.equals(id) || CUSTOM_FEED_ID.equals(id) || SAVED_ID.equals(id);
    }

    private static boolean matchesShortcutScreen(String id, String className) {
        if (FAVOURITE_ID.equals(id)) {
            return FAVOURITE_SCREEN_CLASS.equals(className);
        }
        if (CUSTOM_FEED_ID.equals(id)) {
            return CUSTOM_FEED_SCREEN_CLASS.equals(className)
                    || CUSTOM_FEED_POSTS_SCREEN_CLASS.equals(className);
        }
        if (SAVED_ID.equals(id)) {
            return SAVED_SCREEN_CLASS.equals(className);
        }
        return false;
    }

    private static int getShortcutLabelResId(String id) {
        if (FAVOURITE_ID.equals(id)) {
            return favouriteLabelResId;
        }
        if (CUSTOM_FEED_ID.equals(id)) {
            return customFeedLabelResId;
        }
        if (SAVED_ID.equals(id)) {
            return savedLabelResId;
        }
        return 0;
    }

    private static String resolveRawLabel(int resId) {
        if (resId == 0) {
            return null;
        }
        Context context = GlassNavPatch.getApplicationContext();
        if (context == null) {
            return null;
        }
        try {
            return context.getString(resId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object ensureHighlightState() {
        if (highlightStateInitialized) {
            return highlightState;
        }
        synchronized (NavigationShortcuts.class) {
            if (!highlightStateInitialized) {
                try {
                    Object state = createHighlightState(null);
                    if (state != null) {
                        Class<?> cls = state.getClass();
                        Method getter = cls.getMethod("getValue");
                        Method setter = cls.getMethod("setValue", Object.class);
                        getter.setAccessible(true);
                        setter.setAccessible(true);
                        highlightStateGetValue = getter;
                        highlightStateSetValue = setter;
                        highlightState = state;
                    }
                } catch (Throwable ignored) {
                    highlightState = null;
                    highlightStateGetValue = null;
                    highlightStateSetValue = null;
                } finally {
                    highlightStateInitialized = true;
                }
            }
            return highlightState;
        }
    }

    private static String getActiveLabel() {
        try {
            Object state = ensureHighlightState();
            Method getter = highlightStateGetValue;
            if (state != null && getter != null) {
                Object val = getter.invoke(state);
                return val instanceof String ? (String) val : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void setActiveLabel(String label) {
        try {
            Object state = ensureHighlightState();
            Method setter = highlightStateSetValue;
            if (state != null && setter != null) {
                setter.invoke(state, label);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String barLabel(String original, int resId) {
        try {
            if (resId != 0) {
                if (resId == favouriteLabelResId) {
                    String subreddit = getFavouriteSubreddit();
                    if (subreddit != null) {
                        return subreddit;
                    }
                } else if (resId == customFeedLabelResId) {
                    String name = CustomFeedShortcut.getChosenName();
                    if (name != null) {
                        return name;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return original;
    }

    static String getDefaultEditorLabel(Context context, String id) {
        ShortcutDef def = id != null ? findById(id) : null;
        return def != null ? NavigationBarEditorDialog.getString(context, def.editorLabelKey) : null;
    }

    static String getEditorLabel(Context context, String id) {
        if (FAVOURITE_ID.equals(id)) {
            String saved = getFavouriteSubreddit();
            if (saved != null) {
                return "r/" + saved;
            }
        } else if (CUSTOM_FEED_ID.equals(id)) {
            String saved = CustomFeedShortcut.getChosenName();
            if (saved != null) {
                return saved;
            }
        }
        return getDefaultEditorLabel(context, id);
    }

    static String getFavouriteSubreddit() {
        return normaliseSubreddit(BinocularsMods.getStoredString(KEY_FAVOURITE_SUBREDDIT, ""));
    }

    static void setFavouriteSubreddit(String name) {
        String normalised = normaliseSubreddit(name);
        if (normalised != null) {
            BinocularsMods.putStoredString(KEY_FAVOURITE_SUBREDDIT, normalised);
        }
    }

    static void clearFavouriteSubreddit() {
        BinocularsMods.putStoredString(KEY_FAVOURITE_SUBREDDIT, "");
    }

    static String normaliseSubreddit(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.startsWith("/")) {
            s = s.substring(1);
        }
        if (s.length() >= 2 && (s.charAt(0) == 'r' || s.charAt(0) == 'R') && s.charAt(1) == '/') {
            s = s.substring(2);
        }
        return SUBREDDIT_PATTERN.matcher(s).matches() ? s : null;
    }

    private static ShortcutDef findById(String id) {
        for (ShortcutDef def : CATALOGUE) {
            if (def.id.equals(id)) {
                return def;
            }
        }
        return null;
    }

    static Activity getCurrentActivity() {
        Activity activity = activityRef.get();
        if (isUsableActivity(activity)) {
            return activity;
        }
        Activity fallback = GlassSearch.getActivity();
        return isUsableActivity(fallback) ? fallback : null;
    }

    private static boolean isUsableActivity(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }
}
