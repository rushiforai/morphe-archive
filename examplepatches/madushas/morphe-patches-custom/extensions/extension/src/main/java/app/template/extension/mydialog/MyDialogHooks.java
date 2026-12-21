package app.template.extension.mydialog;

import android.app.Activity;
import android.content.Context;
import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.Setting;

/** Runtime hooks for MyDialog. Patched app code calls these instead of doing the work itself. */
public final class MyDialogHooks {
    private MyDialogHooks() {
    }

    public static void onApplicationCreate(Context context) {
        try {
            MorpheSettings.init(context, definitions());
        } catch (Throwable ignored) {
            // Fail open: hooks read stock behavior when settings cannot initialize.
        }
        try {
            MyDialogThemeRuntime.onApplicationCreate(context);
        } catch (Throwable ignored) {
        }
        try {
            // Long-press shortcut on the app's own icon — the discoverable entry
            // for Morphe settings without a second home-screen icon.
            MyDialogShortcut.ensure(context);
        } catch (Throwable ignored) {
        }
    }

    /** Called from MainActivity.onResume — wires the in-app settings-page entry row. */
    public static void onActivityResume(Activity activity) {
        try {
            MyDialogEntry.attach(activity);
        } catch (Throwable ignored) {
        }
        try {
            MyDialogDarkSurfaces.attach(activity);
        } catch (Throwable ignored) {
        }
    }

    public static boolean disableAppsFlyer() {
        return MorpheSettings.effectiveBoolean(MyDialogSettings.APPSFLYER, false);
    }

    public static boolean disableCleverTap() {
        return MorpheSettings.effectiveBoolean(MyDialogSettings.CLEVERTAP, false);
    }

    public static boolean disableFirebasePerformance() {
        return MorpheSettings.effectiveBoolean(MyDialogSettings.FIREBASE_PERFORMANCE, false);
    }

    public static boolean hardenBeacons() {
        return MorpheSettings.effectiveBoolean(MyDialogSettings.BEACONS, false);
    }

    /**
     * Only the runtime-gated patches appear here. Static patch-time changes
     * (security checks, SSL pinning, signature spoofing, traffic inspection,
     * hidden flags, AI FAB removal) are listed on the settings page's
     * "Built-in changes" note instead — they cannot honour a switch.
     */
    static Setting<?>[] definitions() {
        return new Setting<?>[] {
                new Setting<>(MyDialogSettings.APPSFLYER, Boolean.class, true, false, true),
                new Setting<>(MyDialogSettings.CLEVERTAP, Boolean.class, true, false, true),
                new Setting<>(MyDialogSettings.FIREBASE_PERFORMANCE, Boolean.class, true, false, true),
                new Setting<>(MyDialogSettings.BEACONS, Boolean.class, true, false, true),
                new Setting<String>(MyDialogSettings.THEME, String.class, "Light", "Light", true),
        };
    }
}
