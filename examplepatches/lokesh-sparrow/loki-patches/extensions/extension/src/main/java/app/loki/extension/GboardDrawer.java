/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Gboard switches every app-list entry of its package on when it starts (it hides them only on a preinstalled Gboard).
 * That undid "Show in the app drawer": both for the Loki Patches icon and for the patched copy's own hidden icon.
 */
@SuppressWarnings("unused")
public final class GboardDrawer {
    private GboardDrawer() {
    }

    /** Stands in for Gboard's "set this component on or off" in that startup routine. */
    public static void apply(Context context, ComponentName component, boolean visible) {
        try {
            PackageManager packages = context.getPackageManager();
            String name = component.getClassName();
            // The Loki Patches icon belongs to its own switch.
            if (name.equals("app.loki.extension.MenuLauncher")) return;
            int wanted = visible ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
            // An entry the patch declared hidden goes back to hidden, also where an earlier start had switched it on.
            if (name.endsWith(".launcher.LauncherActivity")
                    && !packages.getActivityInfo(component, PackageManager.MATCH_DISABLED_COMPONENTS).enabled) {
                wanted = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
            }
            if (packages.getComponentEnabledSetting(component) != wanted) {
                packages.setComponentEnabledSetting(component, wanted, PackageManager.DONT_KILL_APP);
            }
        } catch (Throwable error) {
            LokiLog.note("gboard drawer: " + error);
        }
    }
}
