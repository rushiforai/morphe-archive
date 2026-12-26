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
import me.toidicakhia.extension.locket.settings.LocketPreferences;

/**
 * Runtime side of the telemetry patch. Locket 2.6.2 ships no Firebase Analytics, Crashlytics or
 * Performance SDK, so blocking happens in the bytecode guards (Amplitude, AppsFlyer, Sentry), which
 * read {@code LocketSettings.isTelemetryBlocked()} and therefore need the preferences loaded early.
 */
@SuppressWarnings("unused")
public final class LocketTelemetry {

    private LocketTelemetry() {}

    public static void apply(Context context) {
        LocketPreferences.init(context);
    }

    public static Object nullResult() {
        return null;
    }
}
