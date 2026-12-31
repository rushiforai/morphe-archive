/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/** Applies the saved density to MainActivity's resources before Android initializes its theme. */
public final class LocketUiDensity {
    public static final int SYSTEM = 0;
    public static final int COMPACT = -1;
    public static final int MIN_CUSTOM_DPI = 120;
    public static final int MAX_CUSTOM_DPI = 640;

    private static final float COMPACT_SCALE = 0.85f;
    // Both the startup hook and the cover-display callbacks run on the main thread.
    private static final Set<Activity> overriddenActivities = Collections.newSetFromMap(new WeakHashMap<>());

    private LocketUiDensity() {}

    public static int savedChoice() {
        try {
            return normalizeChoice(LocketSettings.UI_DENSITY.get());
        } catch (ClassCastException ignored) {
            return SYSTEM;
        }
    }

    public static void applyToActivity(Activity activity, Context base) {
        try {
            int choice = activeChoice();
            if (choice == SYSTEM) {
                return;
            }

            int systemDpi = base.getResources().getConfiguration().densityDpi;
            int dpi = resolveOverrideDpi(choice, systemDpi);
            if (dpi != SYSTEM) {
                // Leave unrelated qualifiers to the base context so they can follow system changes.
                Configuration override = new Configuration();
                override.densityDpi = dpi;
                activity.applyOverrideConfiguration(override);
                overriddenActivities.add(activity);
            }
        } catch (RuntimeException error) {
            LocketLogger.w("LocketUiDensity", "Unable to apply UI density", error);
        }
    }

    public static boolean hasActivityOverride(Activity activity) {
        return overriddenActivities.contains(activity);
    }

    static int activeChoice() {
        return LocketSettings.isPaused() ? SYSTEM : savedChoice();
    }

    public static int normalizeChoice(int choice) {
        return choice == COMPACT || (choice >= MIN_CUSTOM_DPI && choice <= MAX_CUSTOM_DPI)
                ? choice : SYSTEM;
    }

    /** Returns SYSTEM when the activity should use its base configuration as-is. */
    static int resolveOverrideDpi(int choice, int systemDpi) {
        int dpi = normalizeChoice(choice);
        if (dpi == COMPACT) {
            dpi = systemDpi > 0 ? Math.max(1, Math.round(systemDpi * COMPACT_SCALE)) : SYSTEM;
        }
        return dpi;
    }
}
