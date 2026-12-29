/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 *
 * Based on StalePushTokens.java (commit 4d9f274); modified for StepsApp on 2026-12-28.
 */
package io.github.wunderwungiel.patches.stepsapp.runtime;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;

/** Drops push tokens from an earlier install of MicroG, which no longer delivers to them. */
final class StalePushTokens {
    private static final String ISSUING_INSTALL = "push_token_install";
    private static final String TOKEN_KEY_MARKER = "|T|";

    private StalePushTokens() {
    }

    static void clearUnlessIssuedByCurrentInstall(Context context) {
        long installTime;
        try {
            installTime = context.getPackageManager().getPackageInfo(MicroG.PACKAGE, 0).firstInstallTime;
        } catch (PackageManager.NameNotFoundException missing) {
            return;
        }
        SharedPreferences preferences = MicroG.preferences(context);
        if (preferences.getLong(ISSUING_INSTALL, 0) == installTime) return;
        SharedPreferences store = context.getSharedPreferences(MicroG.PUSH_TOKEN_STORE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = store.edit();
        for (String key : store.getAll().keySet()) {
            if (key.contains(TOKEN_KEY_MARKER)) {
                Log.i(MicroG.TAG, "Dropping a push token that this install of MicroG may not have issued");
                editor.remove(key);
            }
        }
        if (editor.commit()) preferences.edit().putLong(ISSUING_INSTALL, installTime).apply();
    }
}
