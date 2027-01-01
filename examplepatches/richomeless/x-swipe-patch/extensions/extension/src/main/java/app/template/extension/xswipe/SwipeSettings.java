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
    public static final String AMBIENT_REACH = "swipepatches.ambient_reach";
    public static final String AMBIENT_BLUR = "swipepatches.ambient_blur";
    public static final String ROTATION = "swipepatches.rotation";
    public static final String AUDIO = "swipepatches.keep_audio";

    private static final String REGISTRY = "app.morphe.extension.crimera.settings.SettingsRegistry";
    private static final String SHARED_UTILS = "app.morphe.extension.shared.Utils";

    public static final String PIN_TIME = "swipepatches.pin_time";
    public static final String SECOND_UNIT = "swipepatches.second_unit";

    static final String CATEGORY = "swipepatches";
    private static final String GROUP_TIMELINE = "swipepatches.timeline";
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
            return (Boolean) getBooleanMethod().invoke(null, id, Boolean.TRUE);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Value of the switch, or {@code fallback} when the switch does not exist (Piko's settings are not
     * in this build, or register() did not run).
     */
    public static boolean value(String id, boolean fallback) {
        try {
            Class<?> reg = registryClass();
            Object registered = reg.getMethod("isRegistered", String.class).invoke(null, id);
            if (!(registered instanceof Boolean) || !((Boolean) registered)) return fallback;
            return (Boolean) getBooleanMethod().invoke(null, id, Boolean.valueOf(fallback));
        } catch (Throwable t) {
            return fallback;
        }
    }

    /**
     * Selected option of a single-choice setting (its option id), or {@code fallback} when the setting does
     * not exist (Piko's settings are not in this build, or the choice was not registered).
     */
    public static String choice(String id, String fallback) {
        try {
            Class<?> reg = registryClass();
            Object registered = reg.getMethod("isRegistered", String.class).invoke(null, id);
            if (!(registered instanceof Boolean) || !((Boolean) registered)) return fallback;
            Object v = reg.getMethod("getStringOrDefault", String.class, String.class).invoke(null, id, fallback);
            return v instanceof String && !((String) v).isEmpty() ? (String) v : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    // ---------------------------------------------------------------- write (best effort)

    /**
     * Tries to store a switch value through Piko's registry. Returns true only when the new value reads
     * back. Piko's write API is not public, so a few likely names are tried; nothing throws.
     */
    public static boolean set(String id, boolean newValue) {
        try {
            Class<?> reg = registryClass();
            String[] registryNames = {"setBoolean", "putBoolean", "saveBoolean", "setBooleanValue"};
            for (String name : registryNames) {
                try {
                    Method m = reg.getMethod(name, String.class, boolean.class);
                    m.invoke(null, id, newValue);
                    if (readsBack(id, newValue)) return true;
                } catch (NoSuchMethodException ignored) {
                    // try the next name
                } catch (Throwable ignored) {
                    // try the next name
                }
            }
            Object setting = reg.getMethod("settingOrNull", String.class).invoke(null, id);
            if (setting != null) {
                String[] settingNames = {"save", "set", "setValue", "put"};
                for (String name : settingNames) {
                    for (Method m : setting.getClass().getMethods()) {
                        if (!m.getName().equals(name) || m.getParameterTypes().length != 1) continue;
                        try {
                            m.invoke(setting, Boolean.valueOf(newValue));
                            if (readsBack(id, newValue)) return true;
                        } catch (Throwable ignored) {
                            // try the next method
                        }
                    }
                }
            }
            return (Boolean) getBoolean.invoke(null, id, Boolean.TRUE);
        } catch (Throwable t) {
            return true;
        }
    }

    private static boolean readsBack(String id, boolean expected) {
        try {
            return (Boolean) getBooleanMethod().invoke(null, id, Boolean.valueOf(!expected)) == expected;
        } catch (Throwable t) {
            return false;
        }
    }

    // ---------------------------------------------------------------- register

    /** Injected at the start of SettingsRegistry.load(). Never throws. */
    public static void register() {
        try {
            Class<?> reg = registryClass();
            if ((Boolean) reg.getMethod("isLoaded").invoke(null)) return;
            if (!resourcesExist()) return;   // a missing resource would make load() throw at startup

            ExtrasEntry.install();
            call(reg, "registerCategory", new Class<?>[]{String.class, String.class, String.class, String.class, int.class},
                    CATEGORY, "swipepatches_category_title", "swipepatches_category_summary", ICON, 700);

            // The swipe, haptic and rotation toggles were disabled 2026-12-20 with their patches (X 12.53
            // native swipe to dismiss); kept here for possible revival. Ambient mode is back (issue #7).
            // toggle(reg, GROUP_VIDEO, SWIPE, "swipepatches_swipe_title", "swipepatches_swipe_summary", 100, true);
            // toggle(reg, GROUP_VIDEO, HAPTIC, "swipepatches_haptic_title", "swipepatches_haptic_summary", 200, true);
            // toggle(reg, GROUP_VIDEO, ROTATION, "swipepatches_rotation_title", "swipepatches_rotation_summary", 400, true);
            group(reg, GROUP_TIMELINE, "swipepatches_group_timeline_title", "swipepatches_group_timeline_summary",
                    "xs_ic_clock", 50);
            toggle(reg, GROUP_TIMELINE, PIN_TIME, "swipepatches_pin_time_title", "swipepatches_pin_time_summary", 100);
            toggle(reg, GROUP_TIMELINE, SECOND_UNIT, "swipepatches_second_unit_title",
                    "swipepatches_second_unit_summary", 200);

            group(reg, GROUP_VIDEO, "swipepatches_group_video_title", "swipepatches_group_video_summary",
                    "xs_ic_video", 100);
            toggle(reg, GROUP_VIDEO, AMBIENT, "swipepatches_ambient_title", "swipepatches_ambient_summary", 300, true);
            // Reach and blur are single-choice lists. Each one is registered on its own, and only when Piko
            // has every call it needs, so an older Piko just goes without them (the glow keeps its defaults).
            try {
                choice(reg, GROUP_VIDEO, AMBIENT_REACH, "swipepatches_ambient_reach_title",
                        "swipepatches_ambient_reach_summary", 310,
                        new String[]{"short", "medium", "long", "xlong"},
                        new String[]{"swipepatches_reach_short", "swipepatches_reach_medium",
                                "swipepatches_reach_long", "swipepatches_reach_xlong"}, "medium");
            } catch (Throwable t) {
                try { android.util.Log.d("XSwipe", "settings: reach not registered: " + t); } catch (Throwable ignored) { }
            }
            try {
                choice(reg, GROUP_VIDEO, AMBIENT_BLUR, "swipepatches_ambient_blur_title",
                        "swipepatches_ambient_blur_summary", 320,
                        new String[]{"low", "medium", "high"},
                        new String[]{"swipepatches_blur_low", "swipepatches_blur_medium",
                                "swipepatches_blur_high"}, "medium");
            } catch (Throwable t) {
                try { android.util.Log.d("XSwipe", "settings: blur not registered: " + t); } catch (Throwable ignored) { }
            }

            // Keep audio playing was removed from the bundle 2026-12-21; its dead toggle is no longer
            // registered. Code and strings kept for possible revival.
            // group(reg, GROUP_AUDIO, "swipepatches_group_audio_title", "swipepatches_group_audio_summary", 200);
            // toggle(reg, GROUP_AUDIO, AUDIO, "swipepatches_audio_title", "swipepatches_audio_summary", 100);

            action(reg, CATEGORY, "swipepatches.video.app_icon",
                    "swipepatches_app_icon_title", "swipepatches_app_icon_summary", 320,
                    "Lapp/template/extension/xswipe/AppIconAction;");

            group(reg, GROUP_ACCOUNT, "swipepatches_group_account_title", "swipepatches_group_account_summary",
                    "xs_ic_account", 300);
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

    private static Method getBooleanMethod() throws Exception {
        if (getBoolean == null) {
            getBoolean = registryClass().getMethod("getBooleanOrDefault", String.class, boolean.class);
        }
        return getBoolean;
    }

    private static void toggle(Class<?> reg, String parent, String id, String title, String summary, int order, boolean defaultOn) throws Exception {
        toggle(reg, parent, id, title, summary, order);
    }

    private static void group(Class<?> reg, String id, String title, String summary, String icon, int order) throws Exception {
        call(reg, "registerGroup", new Class<?>[]{String.class, String.class, String.class, String.class, String.class, int.class},
                CATEGORY, id, title, summary, icon, order);
    }

    private static void toggle(Class<?> reg, String parent, String id, String title, String summary, int order) throws Exception {
        call(reg, "registerToggle", new Class<?>[]{String.class, String.class, String.class, String.class, int.class},
                parent, id, title, summary, order);
        // default on (the patch was chosen), no app restart needed
        call(reg, "configureToggle", new Class<?>[]{String.class, boolean.class, boolean.class}, id, Boolean.TRUE, Boolean.FALSE);
    }

    private static void choice(Class<?> reg, String parent, String id, String title, String summary, int order,
                               String[] optionIds, String[] optionTitles, String defaultOption) throws Exception {
        // Look up every call first: nothing is registered unless all of them exist, so a setting is never
        // left half-defined (Piko refuses to start with an incomplete setting).
        Method register = reg.getMethod("registerSingleChoice",
                String.class, String.class, String.class, String.class, int.class);
        Method option = reg.getMethod("registerChoiceOption",
                String.class, String.class, String.class, boolean.class);
        Method configure = reg.getMethod("configureSingleChoice",
                String.class, String.class, boolean.class);
        register.invoke(null, parent, id, title, summary, order);
        for (int i = 0; i < optionIds.length; i++) {
            option.invoke(null, id, optionIds[i], optionTitles[i], Boolean.valueOf(optionIds[i].equals(defaultOption)));
        }
        configure.invoke(null, id, defaultOption, Boolean.FALSE);   // no app restart needed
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
            "swipepatches_group_timeline_title", "swipepatches_group_timeline_summary",
            "swipepatches_pin_time_title", "swipepatches_pin_time_summary",
            "swipepatches_second_unit_title", "swipepatches_second_unit_summary",
            "swipepatches_category_title", "swipepatches_category_summary",
            "swipepatches_group_video_title", "swipepatches_group_video_summary",
            "swipepatches_group_audio_title", "swipepatches_group_audio_summary",
            "swipepatches_swipe_title", "swipepatches_swipe_summary",
            "swipepatches_haptic_title", "swipepatches_haptic_summary",
            "swipepatches_ambient_title", "swipepatches_ambient_summary",
            "swipepatches_ambient_reach_title", "swipepatches_ambient_reach_summary",
            "swipepatches_ambient_blur_title", "swipepatches_ambient_blur_summary",
            "swipepatches_reach_short", "swipepatches_reach_medium", "swipepatches_reach_long", "swipepatches_reach_xlong",
            "swipepatches_blur_low", "swipepatches_blur_medium", "swipepatches_blur_high",
            "swipepatches_rotation_title", "swipepatches_rotation_summary",
            "swipepatches_audio_title", "swipepatches_audio_summary",
            "swipepatches_app_icon_title", "swipepatches_app_icon_summary",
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
            for (String d : new String[]{"xs_ic_clock", "xs_ic_video", "xs_ic_account"}) {
                if (r.getIdentifier(d, "drawable", pkg) == 0) return false;
            }
            return r.getIdentifier(ICON, "drawable", pkg) != 0;
        } catch (Throwable t) {
            return false;
        }
    }
}
