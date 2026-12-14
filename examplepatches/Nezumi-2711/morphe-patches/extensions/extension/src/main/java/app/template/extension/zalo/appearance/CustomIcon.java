package app.template.extension.zalo.appearance;

import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Launcher icon presets. The Custom app icon and name patch declares one MAIN/LAUNCHER activity-alias per
 * preset ({@code com.zing.zalo.nezumi.icon.<Alias>}, all targeting ZaloLauncherActivity) and enables
 * exactly one. When the patch was given an alternate app name, each preset also has a
 * {@code <Alias>.Alt} sibling labelled with it, so an alias is a (preset, name) pair. Switching enables
 * the new alias, then disables the others. The enabled alias is the source of truth;
 * {@link NezumiPrefs#APP_ICON} and {@link NezumiPrefs#APP_NAME_ALT} only cache it.
 *
 * <p>Also called from three Zalo hooks: the notification builder (small icon and accent color), the
 * pinned launcher shortcut and the legacy launcher badge counters (both need the launcher component).
 */
@SuppressWarnings("unused")
public final class CustomIcon {
    private CustomIcon() { }

    private static final String TAG = "CustomIcon";

    /** Alias class prefix. Fixed, never derived from getPackageName(): Clone package keeps component names. */
    private static final String ALIAS_PREFIX = "com.zing.zalo.nezumi.icon.";

    /** Suffix of the alias that shows the patch's alternate app name. Must match the patch. */
    private static final String ALT_SUFFIX = ".Alt";

    private static final String ORIGINAL_PACKAGE = "com.zing.zalo";

    private static final String STOCK_NOTIFICATION = "ic_stat_notify_zalo";

    static final int ORIGINAL = 0;

    static final int CUSTOM = 4;

    /** Preference values and resource-name keys, in display order. */
    static final String[] KEYS = { "original", "nature", "glitch", "pixel", "custom" };

    /** Alias class suffixes. Must match the patch. */
    private static final String[] ALIASES = { "Original", "Nature", "Glitch", "Pixel", "Custom" };

    static final String[] NAMES = { "Original", "Nature", "Glitch", "Pixel", "Custom" };

    /** Notification accent per preset; Original keeps Zalo's own color, so its value is unused. */
    private static final int[] ACCENTS = { 0xFF0068FF, 0xFF5AA032, 0xFF003078, 0xFF0068FF, 0xFF0068FF };

    private static volatile Context appContext;

    /** Selected preset index, or -1 before the first lookup in this process. */
    private static volatile int selected = -1;

    /** Whether the selected alias is the ".Alt" one; valid once {@link #selected} is set. */
    private static volatile boolean selectedAlt;

    /** 1 when this build declares ".Alt" aliases, 0 when not, -1 before the first lookup. */
    private static volatile int altDeclared = -1;

    private static volatile boolean reconcileStarted;

    /** [0] stock notification icon id, [1 + preset] the preset's notification icon id (0 for none). */
    private static volatile int[] notificationIds;

    static int count() {
        return KEYS.length;
    }

    private static String aliasClass(int preset, boolean alt) {
        return ALIAS_PREFIX + ALIASES[preset] + (alt ? ALT_SUFFIX : "");
    }

    static ComponentName component(Context context, int preset, boolean alt) {
        return new ComponentName(context.getPackageName(), aliasClass(preset, alt));
    }

    /** Manifest info of the (preset, name) alias, or null when this build does not declare it. */
    static ActivityInfo aliasInfo(Context context, int preset, boolean alt) {
        try {
            return context.getPackageManager().getActivityInfo(component(context, preset, alt),
                PackageManager.MATCH_DISABLED_COMPONENTS);
        } catch (PackageManager.NameNotFoundException | RuntimeException missing) {
            return null;
        }
    }

    /** Manifest info of the preset's alias in either name variant, or null when the preset is not declared (Custom without images). */
    static ActivityInfo aliasInfo(Context context, int preset) {
        ActivityInfo info = aliasInfo(context, preset, false);
        return info != null ? info : aliasInfo(context, preset, true);
    }

    static boolean exists(Context context, int preset) {
        return aliasInfo(context, preset) != null;
    }

    /** True when the patch was given an alternate app name, i.e. this build declares ".Alt" aliases. */
    static boolean hasAltName(Context context) {
        int cached = altDeclared;
        if (cached >= 0) return cached == 1;
        boolean found = false;
        for (int preset = 0; !found && preset < KEYS.length; preset++) found = aliasInfo(context, preset, true) != null;
        altDeclared = found ? 1 : 0;
        return found;
    }

    /** Launcher label of the active preset's alias in the given name variant, or null when it is not declared. */
    static CharSequence label(Context context, boolean alt) {
        ActivityInfo info = aliasInfo(context, selected(context), alt);
        if (info == null) return null;
        try {
            return info.loadLabel(context.getPackageManager());
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, "launcher label unavailable", failure);
            return null;
        }
    }

    static Drawable icon(Context context, int preset) {
        ActivityInfo info = aliasInfo(context, preset);
        if (info == null) return null;
        try {
            return info.loadIcon(context.getPackageManager());
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, "icon of " + KEYS[preset] + " unavailable", failure);
            return null;
        }
    }

    private static boolean isEnabled(PackageManager manager, Context context, int preset, boolean alt) {
        ComponentName component = component(context, preset, alt);
        int state;
        try {
            state = manager.getComponentEnabledSetting(component);
        } catch (RuntimeException unknown) {
            return false;
        }
        if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return true;
        if (state != PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) return false;
        ActivityInfo info = aliasInfo(context, preset, alt);
        return info != null && info.enabled;
    }

    /** Index of the active preset, read from PackageManager once per process and cached. */
    static int selected(Context context) {
        int cached = selected;
        if (cached >= 0) return cached;
        resolve(context);
        return selected;
    }

    /** True when the active alias shows the alternate app name; resolved and cached with {@link #selected}. */
    static boolean altSelected(Context context) {
        if (selected < 0) resolve(context);
        return selectedAlt;
    }

    /**
     * Finds the enabled alias (preferring the cached choice when several are enabled) and caches its
     * preset and name variant. With none enabled, falls back to the cached choice, then the manifest default.
     * Several enabled aliases is the state {@link #reconcileLaunchers} repairs, so nothing is persisted then.
     */
    private static synchronized void resolve(Context context) {
        if (selected >= 0) return;
        PackageManager manager = context.getPackageManager();
        SharedPreferences prefs = NezumiPrefs.of(context);
        String saved = prefs.getString(NezumiPrefs.APP_ICON, null);
        boolean hasAlt = hasAltName(context);
        boolean savedAlt = hasAlt && prefs.getBoolean(NezumiPrefs.APP_NAME_ALT, true);
        int found = -1;
        boolean foundAlt = false;
        int foundScore = -1;
        int enabled = 0;
        for (int preset = 0; preset < KEYS.length; preset++) {
            for (int variant = 0; variant < (hasAlt ? 2 : 1); variant++) {
                boolean alt = variant == 1;
                if (!isEnabled(manager, context, preset, alt)) continue;
                enabled++;
                int score = (KEYS[preset].equals(saved) ? 2 : 0) + (alt == savedAlt ? 1 : 0);
                if (score > foundScore) {
                    found = preset;
                    foundAlt = alt;
                    foundScore = score;
                }
            }
        }
        if (found < 0) {
            found = indexOf(saved);
            foundAlt = savedAlt;
        }
        if (found < 0) found = ORIGINAL;
        if (enabled <= 1) {
            SharedPreferences.Editor editor = null;
            if (!KEYS[found].equals(saved)) editor = prefs.edit().putString(NezumiPrefs.APP_ICON, KEYS[found]);
            if (hasAlt && (!prefs.contains(NezumiPrefs.APP_NAME_ALT) || foundAlt != savedAlt)) {
                editor = (editor != null ? editor : prefs.edit()).putBoolean(NezumiPrefs.APP_NAME_ALT, foundAlt);
            }
            if (editor != null) editor.apply();
        }
        // selectedAlt first: readers check selected >= 0, then read selectedAlt.
        selectedAlt = foundAlt;
        selected = found;
    }

    private static int indexOf(String key) {
        for (int preset = 0; preset < KEYS.length; preset++) {
            if (KEYS[preset].equals(key)) return preset;
        }
        return -1;
    }

    /** Switches to {@code preset}'s icon, keeping the current name. Returns false if the preset is not declared. */
    static boolean select(Context context, int preset) {
        return select(context, preset, altSelected(context));
    }

    /**
     * Re-applies the saved icon and name choice ({@link NezumiPrefs#APP_ICON}, {@link NezumiPrefs#APP_NAME_ALT})
     * to the launcher aliases, after a settings restore wrote them straight into the preferences.
     * Does nothing when the saved preset is unknown or not declared in this build.
     */
    public static void applySaved(Context context) {
        SharedPreferences prefs = NezumiPrefs.of(context);
        int preset = indexOf(prefs.getString(NezumiPrefs.APP_ICON, null));
        if (preset < 0 || !exists(context, preset)) return;
        boolean alt = hasAltName(context) && prefs.getBoolean(NezumiPrefs.APP_NAME_ALT, true);
        if (!select(context, preset, alt)) select(context, preset, !alt);
    }

    /** Switches to the alternate ({@code alt}) or the usual app name, keeping the current icon. */
    static boolean selectName(Context context, boolean alt) {
        return select(context, selected(context), alt);
    }

    /** Enables the (preset, name) alias, then disables every other declared one. Returns false if it is not declared. */
    private static synchronized boolean select(Context context, int preset, boolean alt) {
        if (aliasInfo(context, preset, alt) == null) return false;
        PackageManager manager = context.getPackageManager();
        // Enable first so a main activity always exists (otherwise dynamic shortcuts and share targets are dropped).
        manager.setComponentEnabledSetting(component(context, preset, alt),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        boolean hasAlt = hasAltName(context);
        for (int other = 0; other < KEYS.length; other++) {
            for (int variant = 0; variant < (hasAlt ? 2 : 1); variant++) {
                boolean otherAlt = variant == 1;
                if ((other == preset && otherAlt == alt) || aliasInfo(context, other, otherAlt) == null) continue;
                manager.setComponentEnabledSetting(component(context, other, otherAlt),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
        }
        selectedAlt = alt;
        selected = preset;
        SharedPreferences.Editor editor = NezumiPrefs.of(context).edit().putString(NezumiPrefs.APP_ICON, KEYS[preset]);
        if (hasAlt) editor.putBoolean(NezumiPrefs.APP_NAME_ALT, alt);
        editor.apply();
        NezumiLog.i(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, "launcher set to " + KEYS[preset] + (alt ? " with the alternate name" : ""));
        return true;
    }

    /**
     * Once per process, off the main thread (called from the shared startup hook in
     * {@code MainApplication.attachBaseContext}). An upgrade from a build without ".Alt" aliases keeps the
     * old alias explicitly enabled while the manifest now default-enables {@code <Original|Custom>.Alt},
     * so the launcher shows two entries. When more than one alias is enabled, keeps the chosen icon,
     * applies the saved name choice (else the alternate name) and disables the rest. An upgrade to a build
     * that no longer declares the enabled alias leaves none enabled; then restores one (see
     * {@link #restoreLauncher}). Never throws.
     */
    public static void reconcileLaunchers(Context context) {
        try {
            if (reconcileStarted || context == null) return;
            reconcileStarted = true;
            Thread thread = new Thread(() -> {
                try {
                    reconcile(context);
                } catch (Throwable failure) {
                    NezumiLog.swallowed(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, "launcher alias cleanup failed", failure);
                }
            }, "NezumiIconReconcile");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable failure) {
            swallow("launcher alias cleanup not started", failure);
        }
    }

    private static void reconcile(Context context) {
        boolean hasAlt = hasAltName(context);
        PackageManager manager = context.getPackageManager();
        int enabled = 0;
        int firstEnabled = -1;
        int explicitlyEnabled = -1;
        for (int preset = 0; preset < KEYS.length; preset++) {
            for (int variant = 0; variant < 2; variant++) {
                boolean alt = variant == 1;
                if (!isEnabled(manager, context, preset, alt)) continue;
                enabled++;
                if (firstEnabled < 0) firstEnabled = preset;
                ActivityInfo info = aliasInfo(context, preset, alt);
                if (explicitlyEnabled < 0 && info != null && !info.enabled) explicitlyEnabled = preset;
            }
        }
        if (enabled == 0) {
            restoreLauncher(context, hasAlt);
            return;
        }
        if (enabled == 1 || !hasAlt) return;
        SharedPreferences prefs = NezumiPrefs.of(context);
        int preset = indexOf(prefs.getString(NezumiPrefs.APP_ICON, null));
        if (preset < 0 || !exists(context, preset)) preset = explicitlyEnabled >= 0 ? explicitlyEnabled : firstEnabled;
        boolean alt = prefs.getBoolean(NezumiPrefs.APP_NAME_ALT, true);
        NezumiLog.i(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, enabled + " launcher aliases enabled, keeping " + KEYS[preset]
            + (alt ? " with the alternate name" : ""));
        select(context, preset, alt);
    }

    /**
     * No alias is enabled: the previous build enabled an alias this build does not declare (Custom without
     * images, or ".Alt" without an alternate name) and left the others explicitly disabled, so the app has no
     * launcher entry. Re-enables the saved preset if declared, else Original, in the saved name variant if
     * declared, else the other one.
     */
    private static void restoreLauncher(Context context, boolean hasAlt) {
        SharedPreferences prefs = NezumiPrefs.of(context);
        int preset = indexOf(prefs.getString(NezumiPrefs.APP_ICON, null));
        if (preset < 0 || !exists(context, preset)) preset = ORIGINAL;
        boolean alt = hasAlt && prefs.getBoolean(NezumiPrefs.APP_NAME_ALT, true);
        if (aliasInfo(context, preset, alt) == null) alt = !alt;
        NezumiLog.i(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, "no launcher alias enabled, restoring " + KEYS[preset]
            + (alt ? " with the alternate name" : ""));
        if (!select(context, preset, alt)) NezumiLog.i(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, "no declared launcher alias to restore");
    }

    private static Context context() {
        Context context = appContext;
        if (context == null) {
            context = ZaloEnv.appContext(Patch.CUSTOM_APP_ICON_AND_NAME);
            appContext = context;
        }
        return context;
    }

    private static int drawableId(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        // Under Clone package the resource table keeps the original package name.
        if (id == 0) id = context.getResources().getIdentifier(name, "drawable", ORIGINAL_PACKAGE);
        return id;
    }

    private static int[] notificationIds(Context context) {
        int[] ids = notificationIds;
        if (ids != null) return ids;
        ids = new int[KEYS.length + 1];
        ids[0] = drawableId(context, STOCK_NOTIFICATION);
        for (int preset = 0; preset < KEYS.length; preset++) {
            ids[preset + 1] = preset == ORIGINAL ? 0 : drawableId(context, "nezumi_icon_" + KEYS[preset] + "_notification");
        }
        notificationIds = ids;
        return ids;
    }

    /**
     * NotificationCompat.Builder.build() hook, before the platform builder is created. When the
     * template carries Zalo's stock small icon (or a preset icon from an earlier build of the same
     * builder), swaps it for the selected preset's icon and returns the preset accent; otherwise
     * returns {@code color} unchanged. Never throws.
     */
    public static int applyNotification(Notification template, int color) {
        try {
            if (template == null || template.icon == 0) return color;
            Context context = context();
            if (context == null) return color;
            int[] ids = notificationIds(context);
            int icon = template.icon;
            boolean ours = icon == ids[0];
            for (int index = 1; !ours && index < ids.length; index++) ours = ids[index] != 0 && icon == ids[index];
            if (!ours) return color;
            int preset = selected(context);
            int replacement = ids[preset + 1];
            if (replacement == 0) {
                if (ids[0] != 0) template.icon = ids[0];
                return color;
            }
            template.icon = replacement;
            return ACCENTS[preset];
        } catch (Throwable failure) {
            swallow("notification icon swap failed", failure);
            return color;
        }
    }

    /**
     * Notification accent of the active preset, or 0 when the preset is Original (or no icon presets
     * are declared). Never throws.
     */
    static int presetAccent(Context context) {
        try {
            int preset = selected(context);
            return preset == ORIGINAL ? 0 : ACCENTS[preset];
        } catch (Throwable failure) {
            swallow("preset accent lookup failed", failure);
            return 0;
        }
    }

    /** Pinned launcher shortcut activity: the active alias class instead of SplashActivity. Never throws. */
    public static String launcherComponentClass(String original) {
        try {
            Context context = context();
            if (context == null) return original;
            int preset = selected(context);
            return aliasClass(preset, altSelected(context));
        } catch (Throwable failure) {
            swallow("launcher component lookup failed", failure);
            return original;
        }
    }

    /**
     * Legacy badge counters build {@code getPackageName() + suffix}; returns the active alias suffix.
     * Called outside Zalo's try block, so this must never throw.
     */
    public static String badgeClassSuffix(String original) {
        try {
            Context context = context();
            if (context == null) return original;
            int preset = selected(context);
            return ".nezumi.icon." + ALIASES[preset] + (altSelected(context) ? ALT_SUFFIX : "");
        } catch (Throwable failure) {
            swallow("badge class lookup failed", failure);
            return original;
        }
    }

    private static void swallow(String message, Throwable failure) {
        try {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, TAG, message, failure);
        } catch (Throwable ignored) {
            // Logging must not break a notification or a launcher broadcast.
        }
    }
}
