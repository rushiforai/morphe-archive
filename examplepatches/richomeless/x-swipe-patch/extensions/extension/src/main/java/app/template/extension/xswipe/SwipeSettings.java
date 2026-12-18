package app.template.extension.xswipe;

import android.content.Context;
import android.content.res.Resources;

import java.lang.reflect.Method;

/**
 * The "Swipe Patches" section inside Piko's own settings screen (Piko NewX).
 *
 * Piko's settings system (app.morphe.extension.crimera.settings.SettingsRegistry) lives in the app
 * once the Piko NewX settings patch is applied. It is reached by reflection only, so this extension
 * compiles without Piko and every call is guarded: if Piko is missing, or anything about it differs,
 * nothing is registered, nothing throws, and every feature simply stays on.
 *
 * register() is injected by the "Swipe Patches settings" patch at the start of SettingsRegistry.load(),
 * i.e. before the registry is frozen. enabled(id) is what each feature reads, at use time, so a switch
 * takes effect immediately without restarting X.
 */
public final class SwipeSettings {
    private SwipeSettings() { }

    public static final String SWIPE = "swipepatches.swipe_fullscreen";
    public static final String HAPTIC = "swipepatches.haptic";
    public static final String AMBIENT = "swipepatches.ambient";
    public static final String ROTATION = "swipepatches.rotation";
    public static final String AUDIO = "swipepatches.keep_audio";

    private static final String REGISTRY = "app.morphe.extension.crimera.settings.SettingsRegistry";
    private static final String SHARED_UTILS = "app.morphe.extension.shared.Utils";

    private static final String CATEGORY = "swipepatches";
    private static final String GROUP_VIDEO = "swipepatches.video";
    private static final String GROUP_AUDIO = "swipepatches.audio";
    private static final String GROUP_ACCOUNT = "swipepatches.account";
    private static final String ICON = "ic_vector_settings_stroke";

    private static Class<?> registry;
    private static Method getBoolean;

    // ---------------------------------------------------------------- read

    /** True when the switch is on. Defaults to on when the settings were not registered. */
    public static boolean enabled(String id) {
        try {
            if (getBoolean == null) {
                Class<?> reg = registryClass();
                getBoolean = reg.getMethod("getBooleanOrDefault", String.class, boolean.class);
            }
            return (Boolean) getBoolean.invoke(null, id, Boolean.TRUE);
        } catch (Throwable t) {
            return true;
        }
    }

    // ---------------------------------------------------------------- register

    /** Injected at the start of SettingsRegistry.load(). Never throws. */
    public static void register() {
        try {
            Class<?> reg = registryClass();
            if ((Boolean) reg.getMethod("isLoaded").invoke(null)) return;
            if (!resourcesExist()) return;   // a missing resource would make load() throw at startup

            call(reg, "registerCategory", new Class<?>[]{String.class, String.class, String.class, String.class, int.class},
                    CATEGORY, "swipepatches_category_title", "swipepatches_category_summary", ICON, 700);

            group(reg, GROUP_VIDEO, "swipepatches_group_video_title", "swipepatches_group_video_summary", 100);
            toggle(reg, GROUP_VIDEO, SWIPE, "swipepatches_swipe_title", "swipepatches_swipe_summary", 100);
            toggle(reg, GROUP_VIDEO, HAPTIC, "swipepatches_haptic_title", "swipepatches_haptic_summary", 200);
            toggle(reg, GROUP_VIDEO, AMBIENT, "swipepatches_ambient_title", "swipepatches_ambient_summary", 300);
            toggle(reg, GROUP_VIDEO, ROTATION, "swipepatches_rotation_title", "swipepatches_rotation_summary", 400);

            group(reg, GROUP_AUDIO, "swipepatches_group_audio_title", "swipepatches_group_audio_summary", 200);
            toggle(reg, GROUP_AUDIO, AUDIO, "swipepatches_audio_title", "swipepatches_audio_summary", 100);

            group(reg, GROUP_ACCOUNT, "swipepatches_group_account_title", "swipepatches_group_account_summary", 300);
            action(reg, GROUP_ACCOUNT, "swipepatches.account.export_token",
                    "swipepatches_export_token_title", "swipepatches_export_token_summary", 100,
                    "Lapp/template/extension/xswipe/LoginTokenActions$Export;");
            action(reg, GROUP_ACCOUNT, "swipepatches.account.import_token",
                    "swipepatches_import_token_title", "swipepatches_import_token_summary", 200,
                    "Lapp/template/extension/xswipe/LoginTokenActions$Import;");
        } catch (Throwable t) {
            try { android.util.Log.d("XSwipe", "settings: register failed: " + t); } catch (Throwable ignored) { }
        }
    }

    private static void group(Class<?> reg, String id, String title, String summary, int order) throws Exception {
        call(reg, "registerGroup", new Class<?>[]{String.class, String.class, String.class, String.class, String.class, int.class},
                CATEGORY, id, title, summary, ICON, order);
    }

    private static void toggle(Class<?> reg, String parent, String id, String title, String summary, int order) throws Exception {
        call(reg, "registerToggle", new Class<?>[]{String.class, String.class, String.class, String.class, int.class},
                parent, id, title, summary, order);
        // default on (the patch was chosen), no app restart needed
        call(reg, "configureToggle", new Class<?>[]{String.class, boolean.class, boolean.class}, id, Boolean.TRUE, Boolean.FALSE);
    }

    private static void action(Class<?> reg, String parent, String id, String title, String summary,
                               int order, String handlerDescriptor) throws Exception {
        call(reg, "registerAction", new Class<?>[]{String.class, String.class, String.class, String.class, int.class},
                parent, id, title, summary, order);
        call(reg, "configureAction", new Class<?>[]{String.class, String.class}, id, handlerDescriptor);
    }

    private static void call(Class<?> reg, String name, Class<?>[] types, Object... args) throws Exception {
        reg.getMethod(name, types).invoke(null, args);
    }

    private static Class<?> registryClass() throws ClassNotFoundException {
        if (registry == null) registry = Class.forName(REGISTRY);
        return registry;
    }

    private static final String[] STRINGS = {
            "swipepatches_category_title", "swipepatches_category_summary",
            "swipepatches_group_video_title", "swipepatches_group_video_summary",
            "swipepatches_group_audio_title", "swipepatches_group_audio_summary",
            "swipepatches_swipe_title", "swipepatches_swipe_summary",
            "swipepatches_haptic_title", "swipepatches_haptic_summary",
            "swipepatches_ambient_title", "swipepatches_ambient_summary",
            "swipepatches_rotation_title", "swipepatches_rotation_summary",
            "swipepatches_audio_title", "swipepatches_audio_summary",
            "swipepatches_group_account_title", "swipepatches_group_account_summary",
            "swipepatches_export_token_title", "swipepatches_export_token_summary",
            "swipepatches_import_token_title", "swipepatches_import_token_summary",
    };

    /** Same check Piko makes when it freezes the registry, done first so a problem cannot break startup. */
    private static boolean resourcesExist() {
        try {
            Context c = (Context) Class.forName(SHARED_UTILS).getMethod("getContext").invoke(null);
            if (c == null) return false;
            Resources r = c.getResources();
            String pkg = c.getPackageName();
            for (String s : STRINGS) {
                if (r.getIdentifier(s, "string", pkg) == 0) return false;
            }
            return r.getIdentifier(ICON, "drawable", pkg) != 0;
        } catch (Throwable t) {
            return false;
        }
    }
}
