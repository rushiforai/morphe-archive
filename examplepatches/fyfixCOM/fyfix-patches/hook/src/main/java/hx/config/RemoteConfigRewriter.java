/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package hx.config;

import android.util.Log;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Removes hot patch descriptors and promotion overrides from {@code app/config}
 * responses, so the server cannot switch back on what the patches turned off.
 */
public final class RemoteConfigRewriter {

    private static final String[] PATCH_KEYS = {
        "tinker", "tinkerId", "tinkerFlag", "patchId", "patchUrl", "patchInfo", "patchMd5",
        "patchVersion", "hotPatch", "hotPatchInfo", "hotPatchUrl",
    };

    private static final String[] PROMOTION_HINTS = {
        "\"sku", "\"shop", "\"goods", "\"mall", "\"invite", "\"fission",
    };

    private RemoteConfigRewriter() {
    }

    public static String withoutOverrides(String body) {
        String rewritten = dropPatchKeys(body);
        warnAboutPromotions(rewritten);
        return rewritten;
    }

    private static String dropPatchKeys(String body) {
        try {
            JSONObject root = new JSONObject(body);
            return drop(root) ? root.toString() : body;
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "remote config not rewritten: " + ex.getMessage());
            return body;
        }
    }

    private static void warnAboutPromotions(String body) {
        for (String hint : PROMOTION_HINTS) {
            if (body.contains(hint)) {
                Log.i(Logs.TAG, "remote config still carries " + hint.substring(1) + " entries");
                return;
            }
        }
    }

    private static boolean drop(JSONObject object) throws JSONException {
        boolean changed = false;
        for (String name : names(object)) {
            if (isPatchKey(name)) {
                object.remove(name);
                changed = true;
                continue;
            }
            Object value = object.opt(name);
            if (value instanceof JSONObject) {
                changed |= drop((JSONObject) value);
            } else if (value instanceof JSONArray) {
                changed |= dropArray((JSONArray) value);
            }
        }
        return changed;
    }

    private static boolean dropArray(JSONArray entries) throws JSONException {
        boolean changed = false;
        for (int i = 0; i < entries.length(); i++) {
            Object entry = entries.opt(i);
            if (entry instanceof JSONObject) {
                changed |= drop((JSONObject) entry);
            } else if (entry instanceof JSONArray) {
                changed |= dropArray((JSONArray) entry);
            }
        }
        return changed;
    }

    private static boolean isPatchKey(String name) {
        for (String key : PATCH_KEYS) {
            if (key.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private static String[] names(JSONObject object) {
        JSONArray names = object.names();
        if (names == null) {
            return new String[0];
        }
        String[] values = new String[names.length()];
        for (int i = 0; i < names.length(); i++) {
            values[i] = names.optString(i);
        }
        return values;
    }

}
