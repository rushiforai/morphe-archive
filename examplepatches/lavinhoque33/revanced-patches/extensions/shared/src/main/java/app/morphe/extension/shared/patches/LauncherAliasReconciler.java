/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavinhoque33, 2026-11-29.
 * Written by lavinhoque33, 2026-11-20.
 */
package app.morphe.extension.shared.patches;

import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
import static android.content.pm.PackageManager.DONT_KILL_APP;
import static android.content.pm.PackageManager.MATCH_DISABLED_COMPONENTS;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.utils.Logger;

@SuppressWarnings("deprecation")
final class LauncherAliasReconciler {
    private LauncherAliasReconciler() {
    }

    /**
     * Enables the launcher alias of the selected icon and name and retires the others.
     *
     * <p>Every decision is logged with the debug setting, so a launcher that does not switch can be
     * explained from the device log alone.</p>
     *
     * @param launchMainActivityDirectly selects the {@code _system} alias of the icon, which starts the main
     *                                   activity itself instead of the transparent forwarding activity.
     */
    static void reconcile(Context context, String icon, int nameIndex, boolean launchMainActivityDirectly) {
        String packageName = context.getPackageName();
        String prefix = packageName + ".morphe_";
        String selectedName = prefix + icon + '_' + nameIndex + (launchMainActivityDirectly ? "_system" : "");
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName);
        PackageManager manager = context.getPackageManager();

        try {
            // This is the installed resolver's effective state, including manifest defaults and
            // per-user overrides. A version, source or saved selection alone cannot prove it.
            List<ResolveInfo> enabled = manager.queryIntentActivities(launcher, 0);
            List<String> enabledNames = brandingAliasNames(enabled, prefix);
            boolean selectedEnabled = enabledNames.contains(selectedName);
            Logger.printDebug(() -> "Branding launcher wanted " + selectedName + ", enabled " + enabledNames);
            if (selectedEnabled && enabledNames.size() == 1) return;

            // Only an installed MAIN/LAUNCHER alias can replace an existing launcher. The
            // resources may be patched even though PM never parsed the patched manifest (root).
            if (!selectedEnabled && !hasAlias(
                    manager.queryIntentActivities(launcher, MATCH_DISABLED_COMPONENTS), prefix, selectedName)) {
                Logger.printDebug(() -> "Branding launcher " + selectedName + " is not installed, keeping it as is");
                return;
            }

            Set<ComponentName> retire = new LinkedHashSet<>();
            for (ResolveInfo result : enabled) {
                if (isBrandingAlias(result, prefix) && !selectedName.equals(result.activityInfo.name)) {
                    retire.add(new ComponentName(packageName, result.activityInfo.name));
                }
            }
            ComponentName enable = selectedEnabled ? null : new ComponentName(packageName, selectedName);
            boolean batched = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && applyBatched(manager, launcher, prefix, selectedName, enable, retire);
            if (!batched) applySeparately(manager, launcher, prefix, enable, retire);

            Logger.printDebug(() -> "Branding launchers after the change "
                    + brandingAliasNames(manager.queryIntentActivities(launcher, 0), prefix));
        } catch (RuntimeException exception) {
            Logger.printDebug(() -> "Could not reconcile branding launcher " + selectedName, exception);
        }
    }

    private static boolean isBrandingAlias(ResolveInfo result, String prefix) {
        ActivityInfo activity = result.activityInfo;
        return activity != null && activity.targetActivity != null && activity.exported
                && activity.name.startsWith(prefix);
    }

    private static List<String> brandingAliasNames(List<ResolveInfo> results, String prefix) {
        List<String> names = new ArrayList<>();
        for (ResolveInfo result : results) {
            if (isBrandingAlias(result, prefix)) names.add(result.activityInfo.name);
        }
        return names;
    }

    private static boolean hasAlias(List<ResolveInfo> results, String prefix, String name) {
        return brandingAliasNames(results, prefix).contains(name);
    }

    /**
     * Applies the change in one call.
     *
     * @return whether that left exactly the selected launcher enabled. When the platform rejected or
     * ignored the batch the caller changes one component at a time instead.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static boolean applyBatched(PackageManager manager, Intent launcher, String prefix, String selectedName,
                                        @Nullable ComponentName enable, Set<ComponentName> retire) {
        try {
            Api33.apply(manager, enable, retire);
        } catch (RuntimeException exception) {
            Logger.printDebug(() -> "The batched launcher change failed, retrying one by one", exception);
            return false;
        }

        List<String> names = brandingAliasNames(manager.queryIntentActivities(launcher, 0), prefix);
        boolean effective = names.size() == 1 && names.get(0).equals(selectedName);
        if (!effective) Logger.printDebug(() -> "The batched launcher change left " + names + ", retrying one by one");
        return effective;
    }

    private static void applySeparately(PackageManager manager, Intent launcher, String prefix,
                                        @Nullable ComponentName enable, Set<ComponentName> retire) {
        if (enable != null) {
            manager.setComponentEnabledSetting(enable, COMPONENT_ENABLED_STATE_ENABLED, DONT_KILL_APP);
            // Do not retire the old launcher unless the new one really became resolvable.
            if (!retire.isEmpty() && !hasAlias(manager.queryIntentActivities(launcher, 0),
                    prefix, enable.getClassName())) {
                Logger.printDebug(() -> "Enabling " + enable.getClassName() + " had no effect, keeping the old one");
                return;
            }
        }
        for (ComponentName alias : retire) {
            manager.setComponentEnabledSetting(alias, COMPONENT_ENABLED_STATE_DISABLED, DONT_KILL_APP);
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33 {
        private static void apply(PackageManager manager, @Nullable ComponentName enable, Set<ComponentName> retire) {
            int changeCount = retire.size() + (enable == null ? 0 : 1);
            var changes = new ArrayList<PackageManager.ComponentEnabledSetting>(changeCount);
            if (enable != null) {
                changes.add(new PackageManager.ComponentEnabledSetting(enable,
                        COMPONENT_ENABLED_STATE_ENABLED, DONT_KILL_APP));
            }
            for (ComponentName alias : retire) {
                changes.add(new PackageManager.ComponentEnabledSetting(alias,
                        COMPONENT_ENABLED_STATE_DISABLED, DONT_KILL_APP));
            }
            manager.setComponentEnabledSettings(changes);
        }
    }
}
