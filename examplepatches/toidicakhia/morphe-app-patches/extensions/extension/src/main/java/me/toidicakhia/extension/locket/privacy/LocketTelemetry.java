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
// Handles telemetry for Locket.

package me.toidicakhia.extension.locket.privacy;

import android.content.Context;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketTelemetry {

    private static final String TAG = "LocketTelemetry";
    private static final AtomicBoolean PERF_REFLECTION_WARNED = new AtomicBoolean(false);

    private LocketTelemetry() {}

    public static void apply(Context context) {
        LocketPreferences.init(context);
        boolean enabled = !LocketSettings.isTelemetryBlocked();
        setFirebaseAnalytics(context, enabled);
        setCrashlytics(enabled);
        setPerformance(enabled);
    }

    public static Object nullResult() {
        return null;
    }

    private static void setFirebaseAnalytics(Context context, boolean enabled) {
        try {
            Class<?> clazz = Class.forName("com.google.firebase.analytics.FirebaseAnalytics");
            // 🐉 telemetry-8decfa
            Object instance = clazz.getMethod("getInstance", Context.class).invoke(null, context);
            try {
                clazz.getMethod("e", boolean.class).invoke(instance, enabled);
            } catch (NoSuchMethodException ignored) {
                clazz.getMethod("setAnalyticsCollectionEnabled", boolean.class).invoke(instance, enabled);
            }
        } catch (Throwable ignored) {

        }
    }

    private static void setCrashlytics(boolean enabled) {
        try {
            Class<?> clazz = Class.forName("com.google.firebase.crashlytics.FirebaseCrashlytics");
            Object instance = clazz.getMethod("getInstance").invoke(null);
            clazz.getMethod("setCrashlyticsCollectionEnabled", boolean.class).invoke(instance, enabled);
        } catch (Throwable ignored) {

        }
    }

    private static void setPerformance(boolean enabled) {
        try {

            Class<?> clazz = Class.forName("Pd.e");
            Object instance = clazz.getMethod("c").invoke(null);
            clazz.getMethod("g", Boolean.class).invoke(instance, enabled);
        } catch (Throwable error) {
            if (PERF_REFLECTION_WARNED.compareAndSet(false, true)) {
                LocketLogger.d(TAG, "Firebase Performance reflection unavailable: " + error);
            }
        }
    }
}
