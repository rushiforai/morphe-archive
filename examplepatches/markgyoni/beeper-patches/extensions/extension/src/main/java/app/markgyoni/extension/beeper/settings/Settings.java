package app.markgyoni.extension.beeper.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.markgyoni.extension.beeper.InboxOrderPatch;

/**
 * The settings of all patches. Patched app code asks {@link #isEnabled} before it changes anything,
 * so a change in the settings page works without patching the app again.
 */
@SuppressWarnings("unused")
public final class Settings {
    private static final String TAG = "MorpheSettings";
    private static final String PREFERENCES_NAME = "morphe_settings";

    private static final Map<String, Setting> settings = new LinkedHashMap<>();
    /** Saved like the other settings, but not shown on the settings page. */
    private static final Setting inboxOrder =
            new Setting(null, InboxOrderPatch.ORDER_KEY, null, null, false);

    /** The rows of the settings page, in order: {@link Setting} or {@link SettingsLink}. */
    private static final List<Object> rows = new ArrayList<>();

    private static volatile Context context;

    /** The activity that the user sees, for dialogs. Main thread only. */
    private static WeakReference<Activity> activity = new WeakReference<>(null);

    static {
        registerSettings();
    }

    private Settings() {
    }

    /** Placeholder. The patch fills it with {@link #addSwitch}, {@link #addLink} and {@link #addClearSavedMessages} calls. */
    private static void registerSettings() {
    }

    private static void addSwitch(String section, String key, String title, String summary, boolean defaultValue) {
        Setting setting = new Setting(section, key, title, summary, defaultValue);
        settings.put(key, setting);
        rows.add(setting);
    }

    private static void addLink(String section, String title, String summary, String packageName,
                                String activityName, String notFoundMessage) {
        rows.add(new SettingsLink(section, title, summary, packageName, activityName, notFoundMessage));
    }

    /** Only one action exists: it clears the saved messages. */
    private static void addClearSavedMessages(String section, String title, String summary) {
        rows.add(new SettingsLink(section, title, summary, null, null, null));
    }

    /** Called at the start of BooperApplication.onCreate(). */
    public static void setContext(Context appContext) {
        context = appContext;
        if (appContext instanceof Application) {
            ((Application) appContext).registerActivityLifecycleCallbacks(new ActivityTracker());
        }
    }

    public static Activity getActivity() {
        return activity.get();
    }

    /**
     * Called by the patched app code, on any thread.
     *
     * @return the value of the setting, or its default if it cannot be read yet.
     */
    public static boolean isEnabled(String key) {
        Setting setting = find(key);
        return setting != null && get(setting);
    }

    public static void set(String key, boolean value) {
        Setting setting = find(key);
        if (setting != null) {
            set(setting, value);
        }
    }

    private static Setting find(String key) {
        return inboxOrder.key.equals(key) ? inboxOrder : settings.get(key);
    }

    static List<Object> rows() {
        return rows;
    }

    static boolean get(Setting setting) {
        Boolean value = setting.value;
        if (value != null) {
            return value;
        }
        // The lock makes sure that a first load cannot overwrite a value that set() stores at the same time.
        synchronized (setting) {
            if (setting.value == null) {
                Context appContext = getContext();
                if (appContext == null) {
                    return setting.defaultValue;
                }
                try {
                    setting.value = load(appContext, setting);
                } catch (Throwable throwable) {
                    Log.e(TAG, "Could not read " + setting.key, throwable);
                    return setting.defaultValue;
                }
            }
            return setting.value;
        }
    }

    static void set(Setting setting, boolean value) {
        synchronized (setting) {
            setting.value = value;
            Context appContext = getContext();
            if (appContext != null) {
                preferences(appContext).edit().putBoolean(setting.key, value).apply();
            }
        }
        if (setting.state != null && Looper.getMainLooper().isCurrentThread()) {
            SettingsPage.writeState(setting.state, value);
        }
        if (InboxOrderPatch.ORDER_KEY.equals(setting.key) || InboxOrderPatch.BUTTON_KEY.equals(setting.key)) {
            InboxOrderPatch.reloadInbox();
        }
    }

    private static boolean load(Context appContext, Setting setting) {
        SharedPreferences preferences = preferences(appContext);
        if (!preferences.contains(setting.key) && InboxOrderPatch.ORDER_KEY.equals(setting.key)) {
            return InboxOrderPatch.loadOldSetting(appContext, setting.defaultValue);
        }
        return preferences.getBoolean(setting.key, setting.defaultValue);
    }

    private static SharedPreferences preferences(Context appContext) {
        return appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /** Content providers run before BooperApplication.onCreate(), so {@link #context} can still be null. */
    @SuppressLint({"PrivateApi", "DiscouragedPrivateApi"})
    public static Context getContext() {
        Context appContext = context;
        if (appContext == null) {
            try {
                appContext = (Context) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                context = appContext;
            } catch (Throwable throwable) {
                Log.w(TAG, "No application context yet", throwable);
            }
        }
        return appContext;
    }

    private static final class ActivityTracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity resumed) {
            activity = new WeakReference<>(resumed);
        }

        @Override
        public void onActivityDestroyed(Activity destroyed) {
            if (activity.get() == destroyed) {
                activity.clear();
            }
        }

        @Override
        public void onActivityCreated(Activity created, Bundle state) {
        }

        @Override
        public void onActivityStarted(Activity started) {
        }

        @Override
        public void onActivityPaused(Activity paused) {
        }

        @Override
        public void onActivityStopped(Activity stopped) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity saved, Bundle state) {
        }
    }
}
