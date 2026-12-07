package io.github.liongalahad.nuviotv.extension.settings;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Process-local bridge used by injected bytecode and Nuvio's native settings pane. */
@SuppressWarnings({"unused", "JavaReflectionMemberAccess"})
public final class MorpheSettingsRuntime {
    public static final String PREFERENCES_NAME = "morphe_patches";
    private static final String CATEGORY_PROVIDER_PREFIX =
            "io.github.liongalahad.nuviotv.settings.provider.";

    private static volatile Application application;
    private static volatile WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static volatile boolean activityCallbacksRegistered;
    private static volatile List<MorpheSettingsCategory> patchCategories = Collections.emptyList();

    private MorpheSettingsRuntime() {}

    public static int mapVisibilityOrdinal(int ordinal) {
        return ordinal == 12 ? 4 : ordinal;
    }

    public static void initialize(Context context) {
        SettingsTranslations.register();
        Context appContext = context.getApplicationContext();
        if (appContext instanceof Application) {
            application = (Application) appContext;
            registerActivityCallbacks(application);
        }
        readEnabledCategories(appContext);
    }

    public static String subtitlesCategoryTitle() { return "Subtitles"; }
    public static String subtitlesCategoryDescription() {
        return "Configure subtitle patch settings";
    }
    public static List<MorpheSettingsCategory> enabledCategories() {
        ensureInitialized();
        Map<String, List<MorpheSettingsCategory>> groups = new LinkedHashMap<>();
        for (MorpheSettingsCategory category : patchCategories) {
            groups.computeIfAbsent(category.id(), ignored -> new ArrayList<>()).add(category);
        }
        List<MorpheSettingsCategory> categories = new ArrayList<>(groups.size());
        for (List<MorpheSettingsCategory> group : groups.values()) {
            categories.add(group.size() == 1 ? group.get(0) : new GroupedCategory(group));
        }
        return Collections.unmodifiableList(categories);
    }

    static Activity resumedActivity() {
        Activity activity = resumedActivity.get();
        return activity != null && !activity.isFinishing() && !activity.isDestroyed() ? activity : null;
    }

    public static Context applicationContext() {
        ensureInitialized();
        Application current = currentApplication();
        return current == null ? null : current.getApplicationContext();
    }

    private static void ensureInitialized() {
        if (application != null) return;
        Application current = currentApplication();
        if (current != null) initialize(current);
    }

    private static void readEnabledCategories(Context context) {
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            Bundle metadata = info.metaData;
            List<MorpheSettingsCategory> discovered = new ArrayList<>();
            if (metadata != null) {
                for (String key : metadata.keySet()) {
                    if (!key.startsWith(CATEGORY_PROVIDER_PREFIX)) continue;
                    Object providerName = metadata.get(key);
                    if (!(providerName instanceof String)) continue;
                    Class<?> providerClass = Class.forName(
                            (String) providerName, true, context.getClassLoader());
                    Object provider = providerClass.getDeclaredConstructor().newInstance();
                    if (!(provider instanceof MorpheSettingsCategory)) {
                        throw new IllegalStateException("Invalid Morphe settings provider: " + providerName);
                    }
                    discovered.add((MorpheSettingsCategory) provider);
                }
            }
            discovered.sort((left, right) -> {
                int order = Integer.compare(left.order(), right.order());
                if (order != 0) return order;
                int id = left.id().compareTo(right.id());
                return id != 0 ? id : Integer.compare(left.contentOrder(), right.contentOrder());
            });
            patchCategories = Collections.unmodifiableList(discovered);
        } catch (Throwable ignored) {
            patchCategories = Collections.emptyList();
        }
    }

    private static final class GroupedCategory implements MorpheSettingsCategory {
        private final List<MorpheSettingsCategory> contributions;

        GroupedCategory(List<MorpheSettingsCategory> contributions) {
            this.contributions = Collections.unmodifiableList(new ArrayList<>(contributions));
        }

        private MorpheSettingsCategory first() { return contributions.get(0); }
        @Override public String id() { return first().id(); }
        @Override public int order() { return first().order(); }
        @Override public String title() { return first().title(); }
        @Override public String description() { return first().description(); }
        @Override public kotlin.jvm.functions.Function3<Object, Object, Object, kotlin.Unit> content(
                Object modifier
        ) {
            return (scope, composer, flags) -> {
                MorpheSettingsUi.beginSharedRowGroup();
                try {
                    for (MorpheSettingsCategory contribution : contributions) {
                        contribution.content(modifier).invoke(scope, composer, flags);
                    }
                } finally {
                    MorpheSettingsUi.endSharedRowGroup();
                }
                return kotlin.Unit.INSTANCE;
            };
        }
    }

    private static Application currentApplication() {
        Application cached = application;
        if (cached != null) return cached;
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Method method = activityThread.getDeclaredMethod("currentApplication");
            Application reflected = (Application) method.invoke(null);
            application = reflected;
            return reflected;
        } catch (Throwable ignored) { return null; }
    }

    private static void registerActivityCallbacks(Application app) {
        if (activityCallbacksRegistered) return;
        synchronized (MorpheSettingsRuntime.class) {
            if (activityCallbacksRegistered) return;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) {}
                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityResumed(Activity activity) { resumedActivity = new WeakReference<>(activity); }
                @Override public void onActivityPaused(Activity activity) {
                    if (resumedActivity.get() == activity) resumedActivity = new WeakReference<>(null);
                }
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
                @Override public void onActivityDestroyed(Activity activity) {}
            });
            activityCallbacksRegistered = true;
        }
    }
}
