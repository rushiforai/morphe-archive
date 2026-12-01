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
    private static final String MODS_ID = "ShortcutMods";
    private static final String KEY_FAVOURITE_SUBREDDIT = "nav_bar_favourite_subreddit";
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
        Activity activity = getCurrentActivity();
        if (MODS_ID.equals(id)) {
            if (activity != null) {
                BinocularsMods.openSettings(activity);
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
        } else {
            link = def.deepLink;
        }
        if (link == null) {
            return true;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            intent.setPackage(launchContext.getPackageName());
            if (activity == null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            launchContext.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Log.e(TAG, "Shortcut activity not found: " + id, ex);
        } catch (Throwable ex) {
            Log.e(TAG, "Failed to open shortcut: " + id, ex);
        }
        return true;
    }

    public static String barLabel(String original, int resId) {
        try {
            int favId = favouriteLabelResId;
            if (resId != 0 && resId == favId) {
                String subreddit = getFavouriteSubreddit();
                if (subreddit != null) {
                    return subreddit;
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

    private static Activity getCurrentActivity() {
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
