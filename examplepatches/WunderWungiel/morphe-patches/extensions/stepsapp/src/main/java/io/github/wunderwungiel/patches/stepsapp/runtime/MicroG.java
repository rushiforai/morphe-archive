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
 * Based on MicroG.java (commit 4d9f274); modified for StepsApp on 2026-12-28.
 */
package io.github.wunderwungiel.patches.stepsapp.runtime;

import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.content.Context;
import android.content.SharedPreferences;

/** Morphe MicroG 8. MicroGEdits uses the same names in the app. */
final class MicroG {
    static final String TAG = "StepsAppMicroG";
    static final String PACKAGE = "app.morphe.android.gms";
    static final String ACCOUNT_TYPE = "app.morphe";
    static final String PUSH_TOKEN_STORE = PACKAGE + ".appid";
    static final String DOWNLOAD_URL = "https://morphe.software/microg";

    private MicroG() {
    }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("wunder_microg", Context.MODE_PRIVATE);
    }

    static boolean isInstalled(Context context) {
        for (AuthenticatorDescription authenticator : AccountManager.get(context).getAuthenticatorTypes()) {
            if (ACCOUNT_TYPE.equals(authenticator.type)) return true;
        }
        return false;
    }
}
