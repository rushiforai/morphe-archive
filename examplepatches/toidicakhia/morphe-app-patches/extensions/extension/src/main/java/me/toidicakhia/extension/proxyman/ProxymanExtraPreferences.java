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
package me.toidicakhia.extension.proxyman;

import android.content.Context;
import android.content.SharedPreferences;
import me.toidicakhia.extension.shared.settings.PrefsProvider;

/** Owns the SharedPreferences file backing the Proxyman Extra panel. */
public final class ProxymanExtraPreferences {

    public static final PrefsProvider PROVIDER = new PrefsProvider() {
        @Override
        public SharedPreferences read() {
            return get();
        }

        @Override
        public SharedPreferences write(Context context) {
            return getForWrite(context);
        }
    };

    private static final String PREFERENCES_NAME = "morphe_proxyman_extra";

    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPreferences;

    private ProxymanExtraPreferences() {}

    public static synchronized void init(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        Context resolved = application != null ? application : context;
        if (appContext != resolved) {
            appContext = resolved;
            cachedPreferences = null;
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static SharedPreferences get() {
        SharedPreferences preferences = cachedPreferences;
        if (preferences != null) {
            return preferences;
        }
        Context context = appContext;
        if (context == null) {
            return null;
        }
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        cachedPreferences = preferences;
        return preferences;
    }

    public static SharedPreferences getForWrite(Context context) {
        init(context);
        return get();
    }
}
