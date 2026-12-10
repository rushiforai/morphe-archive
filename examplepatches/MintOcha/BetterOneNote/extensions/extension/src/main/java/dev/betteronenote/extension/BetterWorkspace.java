package dev.betteronenote.extension;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.SwitchPreference;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class BetterWorkspace implements Application.ActivityLifecycleCallbacks {
    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static final WeakHashMap<Activity, Host> hosts = new WeakHashMap<>();

    private static final class Host implements ViewTreeObserver.OnGlobalLayoutListener {
        final Activity activity;
        BetterRibbon ribbon;
        View observedRoot;

        Host(Activity activity) {
            this.activity = activity;
        }

        void attachObserver() {
            View root = activity.findViewById(android.R.id.content);
            if (root != null && observedRoot != root) {
                if (observedRoot != null) {
                    observedRoot.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
                observedRoot = root;
                root.getViewTreeObserver().addOnGlobalLayoutListener(this);
            }
        }

        @Override
        public void onGlobalLayout() {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (!isTabletSized(activity)) {
                if (ribbon != null) {
                    ribbon.detach();
                    ribbon = null;
                }
                return;
            }
            if (ribbon == null) {
                ribbon = BetterRibbon.tryCreate(activity);
            }
            if (ribbon != null) {
                ribbon.update();
            }
        }

        void destroy() {
            if (observedRoot != null) {
                observedRoot.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                observedRoot = null;
            }
            if (ribbon != null) {
                ribbon.detach();
                ribbon = null;
            }
        }
    }

    private BetterWorkspace() {}

    // Hooked from ONMApplication.attachBaseContext(Context)
    public static void init(Application app) {
        if (initialized || app == null) return;
        initialized = true;
        BetterSettings.init(app);
        app.registerActivityLifecycleCallbacks(new BetterWorkspace());
    }

    public static Activity getTopActivity() {
        Activity a = topActivity.get();
        return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
    }

    private static boolean isTabletSized(Activity activity) {
        return activity.getResources().getConfiguration().smallestScreenWidthDp >= 560;
    }

    private static boolean isNavigationActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("ONMNavigationActivity");
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (!isNavigationActivity(activity)) return;
        BetterSettings.init(activity);
        Host h = new Host(activity);
        hosts.put(activity, h);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        Host h = hosts.get(activity);
        if (h != null) h.attachObserver();
    }

    @Override
    public void onActivityResumed(Activity activity) {
        topActivity = new WeakReference<>(activity);
        if (activity instanceof PreferenceActivity && activity.getClass().getName().endsWith("ONMSettingActivity")) {
            injectNativeSettings((PreferenceActivity) activity);
        }
        Host h = hosts.get(activity);
        if (h != null) {
            h.attachObserver();
            h.onGlobalLayout();
        }
    }

    @SuppressWarnings("deprecation")
    private static void injectNativeSettings(PreferenceActivity act) {
        try {
            BetterSettings.init(act);
            Preference target = act.findPreference("general_settings");
            if (!(target instanceof PreferenceGroup)) {
                target = act.findPreference("category_general");
            }
            if (!(target instanceof PreferenceGroup)) {
                target = act.getPreferenceScreen();
            }
            if (!(target instanceof PreferenceGroup)) return;
            PreferenceGroup group = (PreferenceGroup) target;

            if (group.findPreference("setting_stylus_only_drawing") == null) {
                SwitchPreference stylus = new SwitchPreference(act);
                stylus.setKey("setting_stylus_only_drawing");
                stylus.setPersistent(false);
                stylus.setTitle("Draw with stylus only");
                stylus.setSummary("Use finger to pan and scroll while drawing");
                stylus.setChecked(BetterSettings.stylusOnly());
                stylus.setOnPreferenceChangeListener((pref, newVal) -> {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    BetterSettings.setStylusOnly(enabled);
                    return true;
                });
                group.addPreference(stylus);
            }

            if (group.findPreference("setting_sharper_pdf_printouts") == null) {
                SwitchPreference pdf = new SwitchPreference(act);
                pdf.setKey("setting_sharper_pdf_printouts");
                pdf.setPersistent(false);
                pdf.setTitle("High-resolution PDF printouts");
                pdf.setSummary("Render inserted PDF pages at sharper resolution");
                pdf.setChecked(BetterSettings.sharperPrintouts());
                pdf.setOnPreferenceChangeListener((pref, newVal) -> {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    BetterSettings.setSharperPrintouts(enabled);
                    return true;
                });
                group.addPreference(pdf);
            }
        } catch (Throwable ignored) {}
    }

    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (topActivity.get() == activity) {
            topActivity = new WeakReference<>(null);
        }
        BetterChrome.onActivityDestroyed(activity);
        Host h = hosts.remove(activity);
        if (h != null) h.destroy();
    }
}
