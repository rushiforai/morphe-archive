package app.template.extension.runna;

import android.app.Activity;
import android.content.Context;
import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.Setting;

/** Runtime hooks for Runna. Patched bridge methods call these instead of doing the work themselves. */
public final class RunnaHooks {
    private RunnaHooks() {
    }

    public static void onApplicationCreate(Context context) {
        try {
            MorpheSettings.init(context, definitions());
        } catch (Throwable ignored) {
            // Fail open: hooks read stock behavior when settings cannot initialize.
        }
        try {
            RunnaThemeRuntime.onApplicationCreate(context);
        } catch (Throwable ignored) {
        }
        try {
            publishSettingsShortcut(context);
        } catch (Throwable ignored) {
            // Fail open: the in-app entry rows are the primary interface.
        }
    }

    /**
     * Publishes "Morphe settings" as a dynamic launcher shortcut, so it shows up
     * in Runna's long-press menu next to the app's own entries.
     *
     * <p>A dynamic shortcut (rather than a launcher activity-alias) keeps it out
     * of the home screen: it is reachable by long-pressing Runna's icon, exactly
     * like the app's own quick actions. Idempotent — re-publishing the same id
     * only updates the entry, never adds a second one.</p>
     */
    private static void publishSettingsShortcut(Context context) {
        android.content.pm.ShortcutManager manager =
                context.getSystemService(android.content.pm.ShortcutManager.class);
        if (manager == null) return;

        android.content.Intent intent = new android.content.Intent(
                context.getApplicationContext(), RunnaSettingsActivity.class);
        intent.setAction(android.content.Intent.ACTION_MAIN);

        android.content.pm.ShortcutInfo.Builder builder =
                new android.content.pm.ShortcutInfo.Builder(context, "morphe_settings")
                        .setShortLabel("Morphe settings")
                        .setLongLabel("Morphe settings")
                        .setIntent(intent);
        try {
            int icon = context.getApplicationInfo().icon;
            if (icon != 0) {
                builder.setIcon(android.graphics.drawable.Icon.createWithResource(context, icon));
            }
        } catch (Throwable ignored) {
            // An icon-less shortcut still shows in the long-press menu.
        }
        manager.setDynamicShortcuts(java.util.Collections.singletonList(builder.build()));
    }

    /** Called from MainActivity.onResume — wires the in-app profile-page entry row. */
    public static void onActivityResume(Activity activity) {
        try {
            RunnaProfileEntry.attach(activity);
        } catch (Throwable ignored) {
        }
    }

    /** The entitlement mapper and plan-response rewrite return the synthetic premium state when true. */
    public static boolean proUnlock() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.PRO_UNLOCK, false);
    }

    /** The Embrace APM SDK start is suppressed when true. */
    public static boolean disableEmbrace() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.EMBRACE, false);
    }

    /** Iterable's marketing-messaging init is suppressed when true. */
    public static boolean disableIterable() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.ITERABLE, false);
    }

    /** AppsFlyer's attribution init is suppressed when true. */
    public static boolean disableAppsFlyer() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.APPSFLYER, false);
    }

    /** Mixpanel's analytics init is suppressed when true. */
    public static boolean disableMixpanel() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.MIXPANEL, false);
    }

    /** The Sentry native bridge init is suppressed when true. */
    public static boolean disableSentry() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.SENTRY, false);
    }

    /** Expo OTA update checks report disabled when true. */
    public static boolean disableExpoOta() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.EXPO_OTA, false);
    }

    /** The analytics bridge methods resolve their promise with null and return when true. */
    public static boolean disableFirebaseAnalytics() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.FIREBASE_ANALYTICS, false);
    }

    /** The Facebook app-events bridge methods return early when true; login is untouched. */
    public static boolean disableFacebookEvents() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.FACEBOOK_EVENTS, false);
    }

    /** Intercom event logging is skipped (Support stays functional) when true. */
    public static boolean disableIntercomEvents() {
        return MorpheSettings.effectiveBoolean(RunnaSettings.INTERCOM_EVENTS, false);
    }

    private static Setting<?>[] definitions() {
        return new Setting<?>[] {
                new Setting<>(RunnaSettings.PRO_UNLOCK, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.EMBRACE, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.ITERABLE, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.APPSFLYER, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.MIXPANEL, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.SENTRY, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.EXPO_OTA, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.FIREBASE_ANALYTICS, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.FACEBOOK_EVENTS, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.INTERCOM_EVENTS, Boolean.class, true, false, true),
                new Setting<>(RunnaSettings.THEME_COLORS, String.class, "", "", true),
                new Setting<>(RunnaSettings.OVERLAY_COLORS, String.class, "", "", true),
        };
    }
}
