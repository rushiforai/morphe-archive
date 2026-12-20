/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

/**
 * The settings the Jigar screen owns in apps other than LinkedIn. They live in their own preferences file so
 * export, import and reset never touch the app's own settings.
 */
public final class JigarPrefs {
    static final String TAG = "JigarPatches";
    private static final String STORE = "jigar_patches_settings";
    private static final String KEY_DEBUG = "diagnostic_logging";

    private JigarPrefs() {
    }

    static SharedPreferences store(Context context) {
        return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    public static boolean debug(Context context) {
        return store(context).getBoolean(KEY_DEBUG, false);
    }

    public static void setDebug(Context context, boolean on) {
        store(context).edit().putBoolean(KEY_DEBUG, on).apply();
    }

    /** Everything stored, for a backup file. */
    public static JSONObject toJson(Context context) throws JSONException {
        JSONObject out = new JSONObject();
        for (Map.Entry<String, ?> entry : store(context).getAll().entrySet()) {
            out.put(entry.getKey(), entry.getValue());
        }
        return out;
    }

    /** Writes the booleans and strings of a backup back; returns how many were applied. */
    public static int fromJson(Context context, JSONObject in) throws JSONException {
        SharedPreferences.Editor edit = store(context).edit();
        int applied = 0;
        for (Iterator<String> keys = in.keys(); keys.hasNext(); ) {
            String key = keys.next();
            Object value = in.get(key);
            if (value instanceof Boolean) {
                edit.putBoolean(key, (Boolean) value);
                applied++;
            } else if (value instanceof String) {
                edit.putString(key, (String) value);
                applied++;
            }
        }
        edit.apply();
        return applied;
    }

    public static void reset(Context context) {
        store(context).edit().clear().apply();
    }
}
