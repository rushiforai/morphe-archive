package dev.jason.gboardpatches.extension.fastaccessbar;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.TextUtils;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Per-app policy store for Gboard's top emoji bar (#61).
 *
 * <p>Uses {@code fast_access_bar_app_whitelist} which accepts {@code "*"} for all apps or a
 * comma-separated allowlist of package names. In blacklist mode ({@link #MODE_ALL_EXCEPT}),
 * when no apps are excluded we return {@code "*"} with zero overhead; when at least one app
 * is excluded we build the concrete allowlist from installed packages minus excluded ones.
 *
 * <p>All runtime reads go through {@link GboardPatchesSettings#readRuntimeSetting} for Direct Boot
 * safety and compliance with {@code GboardSettingsAccessArchitectureTest}.
 */
public final class GboardFastAccessBarSettings {
    public static final String KEY_MODE = "fast_access_bar_mode";
    public static final String KEY_EXCLUDED_PACKAGES = "fast_access_bar_excluded_packages";
    public static final String KEY_ALLOWED_PACKAGES = "fast_access_bar_allowed_packages";
    public static final String KEY_SHOW_SYSTEM_APPS = "fast_access_bar_show_system_apps";

    public static final String MODE_ALL_EXCEPT = "all_except";
    public static final String MODE_ONLY_SELECTED = "only_selected";
    public static final String ALL_APPS_VALUE = "*";

    private static final String[] KNOWN_STOCK_KEYS = new String[] {
            "pref_key_enable_fast_access_bar",
            "enable_fast_access_bar",
            "pref_key_fast_access_bar",
            "fast_access_bar_enabled",
            "show_fast_access_bar"
    };

    private static volatile String cachedFlagValue;

    private GboardFastAccessBarSettings() {
    }

    /**
     * Checks Gboard's own SharedPreferences toggle for the top emoji bar.
     * Returns {@code true} if the stock key is enabled or not yet explicitly stored.
     */
    public static boolean isStockFastAccessBarEnabled(Context context) {
        if (context == null) {
            return true;
        }
        try {
            String pkg = context.getPackageName();
            if (TextUtils.isEmpty(pkg)) {
                return true;
            }
            SharedPreferences stock = GboardPatchesSettings.openPreferences(
                    context, pkg + "_preferences");
            if (stock == null) {
                return true;
            }
            Map<String, ?> all = stock.getAll();
            if (all == null || all.isEmpty()) {
                return true;
            }
            for (String key : KNOWN_STOCK_KEYS) {
                if (all.containsKey(key)) {
                    Object val = all.get(key);
                    if (val instanceof Boolean) {
                        return (Boolean) val;
                    }
                    if (val instanceof String) {
                        return Boolean.parseBoolean((String) val);
                    }
                }
            }
            // Fallback discovery: look for an unambiguous boolean fast_access_bar toggle key.
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                String k = entry.getKey();
                Object v = entry.getValue();
                if (k == null || !(v instanceof Boolean)) {
                    continue;
                }
                String lower = k.toLowerCase(Locale.ROOT);
                if (lower.contains("fast_access_bar")
                        && !lower.contains("frequently_used")
                        && !lower.contains("whitelist")
                        && !lower.contains("default_emoji")) {
                    return (Boolean) v;
                }
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    public static String getMode(Context context) {
        if (context == null) {
            return MODE_ALL_EXCEPT;
        }
        String mode = GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> {
                    Object raw = prefs.getAll().get(KEY_MODE);
                    return raw instanceof String ? (String) raw : MODE_ALL_EXCEPT;
                },
                MODE_ALL_EXCEPT);
        return MODE_ONLY_SELECTED.equals(mode) ? MODE_ONLY_SELECTED : MODE_ALL_EXCEPT;
    }

    public static void setMode(Context context, String mode) {
        if (context == null) {
            return;
        }
        String normalized = MODE_ONLY_SELECTED.equals(mode) ? MODE_ONLY_SELECTED : MODE_ALL_EXCEPT;
        SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                context, GboardPatchesSettings.PREF_FILE);
        if (prefs != null) {
            prefs.edit().putString(KEY_MODE, normalized).apply();
        }
        invalidateCache();
    }

    public static Set<String> getExcludedPackages(Context context) {
        return readPackageSet(context, KEY_EXCLUDED_PACKAGES);
    }

    public static Set<String> getAllowedPackages(Context context) {
        return readPackageSet(context, KEY_ALLOWED_PACKAGES);
    }

    public static void setExcludedPackages(Context context, Set<String> packages) {
        writePackageSet(context, KEY_EXCLUDED_PACKAGES, packages);
    }

    public static void setAllowedPackages(Context context, Set<String> packages) {
        writePackageSet(context, KEY_ALLOWED_PACKAGES, packages);
    }

    public static boolean isShowSystemApps(Context context) {
        if (context == null) {
            return false;
        }
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> {
                    Object raw = prefs.getAll().get(KEY_SHOW_SYSTEM_APPS);
                    if (raw instanceof Boolean) {
                        return (Boolean) raw;
                    }
                    if (raw instanceof String) {
                        return Boolean.parseBoolean((String) raw);
                    }
                    return false;
                },
                false);
    }

    public static void setShowSystemApps(Context context, boolean show) {
        if (context == null) {
            return;
        }
        SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                context, GboardPatchesSettings.PREF_FILE);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_SHOW_SYSTEM_APPS, show).apply();
        }
    }

    public static boolean isAppEnabled(Context context, String packageName) {
        if (TextUtils.isEmpty(packageName)) {
            return true;
        }
        if (MODE_ONLY_SELECTED.equals(getMode(context))) {
            return getAllowedPackages(context).contains(packageName);
        }
        return !getExcludedPackages(context).contains(packageName);
    }

    public static void setAppEnabled(Context context, String packageName, boolean enabled) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return;
        }
        if (MODE_ONLY_SELECTED.equals(getMode(context))) {
            Set<String> allowed = new HashSet<String>(getAllowedPackages(context));
            if (enabled) {
                allowed.add(packageName);
            } else {
                allowed.remove(packageName);
            }
            setAllowedPackages(context, allowed);
        } else {
            Set<String> excluded = new HashSet<String>(getExcludedPackages(context));
            if (enabled) {
                excluded.remove(packageName);
            } else {
                excluded.add(packageName);
            }
            setExcludedPackages(context, excluded);
        }
    }

    public static void invalidateCache() {
        cachedFlagValue = null;
    }

    public static String resolveWhitelistFlagValue(Context context) {
        String cached = cachedFlagValue;
        if (cached != null) {
            return cached;
        }
        if (context == null) {
            return ALL_APPS_VALUE;
        }
        try {
            String mode = getMode(context);
            String resolved;
            if (MODE_ONLY_SELECTED.equals(mode)) {
                resolved = joinSorted(getAllowedPackages(context));
            } else {
                Set<String> excluded = getExcludedPackages(context);
                if (excluded.isEmpty()) {
                    resolved = ALL_APPS_VALUE;
                } else {
                    Set<String> installed = collectInstalledPackageNames(context);
                    if (installed.isEmpty()) {
                        resolved = ALL_APPS_VALUE;
                    } else {
                        installed.removeAll(excluded);
                        resolved = joinSorted(installed);
                    }
                }
            }
            cachedFlagValue = resolved;
            return resolved;
        } catch (Throwable ignored) {
            return ALL_APPS_VALUE;
        }
    }

    static Set<String> collectInstalledPackageNames(Context context) {
        Set<String> result = new LinkedHashSet<String>();
        PackageManager pm = context.getPackageManager();
        if (pm == null) {
            return result;
        }
        try {
            Intent mainIntent = new Intent(Intent.ACTION_MAIN);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> launchers = pm.queryIntentActivities(mainIntent, 0);
            if (launchers != null) {
                for (ResolveInfo ri : launchers) {
                    if (ri != null && ri.activityInfo != null
                            && !TextUtils.isEmpty(ri.activityInfo.packageName)) {
                        result.add(ri.activityInfo.packageName);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            List<ApplicationInfo> apps = pm.getInstalledApplications(0);
            if (apps != null) {
                for (ApplicationInfo info : apps) {
                    if (info != null && !TextUtils.isEmpty(info.packageName)) {
                        result.add(info.packageName);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    static String joinSorted(Set<String> packages) {
        if (packages == null || packages.isEmpty()) {
            return "";
        }
        TreeSet<String> sorted = new TreeSet<String>(packages);
        StringBuilder sb = new StringBuilder();
        for (String pkg : sorted) {
            if (pkg == null || pkg.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(pkg);
        }
        return sb.toString();
    }

    private static Set<String> readPackageSet(Context context, String key) {
        if (context == null) {
            return Collections.emptySet();
        }
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> {
                    Set<String> raw = prefs.getStringSet(key, null);
                    if (raw == null || raw.isEmpty()) {
                        return Collections.<String>emptySet();
                    }
                    return Collections.unmodifiableSet(new HashSet<String>(raw));
                },
                Collections.<String>emptySet());
    }

    private static void writePackageSet(Context context, String key, Set<String> packages) {
        if (context == null) {
            return;
        }
        Set<String> copy = packages == null
                ? new HashSet<String>()
                : new HashSet<String>(packages);
        SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                context, GboardPatchesSettings.PREF_FILE);
        if (prefs != null) {
            prefs.edit().putStringSet(key, copy).apply();
        }
        invalidateCache();
    }

    static String buildRestartStateToken(Context context) {
        if (context == null) {
            return MODE_ALL_EXCEPT + "||";
        }
        return getMode(context)
                + "|" + joinSorted(getAllowedPackages(context))
                + "|" + joinSorted(getExcludedPackages(context));
    }

    static String buildSummary(Context context) {
        if (!isStockFastAccessBarEnabled(context)) {
            return GboardSettingsText.get(
                    context, R.string.gboard_patches_fast_access_bar_disabled_entry);
        }
        String mode = getMode(context);
        if (MODE_ONLY_SELECTED.equals(mode)) {
            int count = getAllowedPackages(context).size();
            return count == 0
                    ? GboardSettingsText.get(
                            context, R.string.gboard_patches_fast_access_bar_summary_only_none)
                    : GboardSettingsText.format(
                            context, R.string.gboard_patches_fast_access_bar_summary_only_count, count);
        }
        int excluded = getExcludedPackages(context).size();
        return excluded == 0
                ? GboardSettingsText.get(
                        context, R.string.gboard_patches_fast_access_bar_summary_all)
                : GboardSettingsText.format(
                        context, R.string.gboard_patches_fast_access_bar_summary_all_except, excluded);
    }
}
