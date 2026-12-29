/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (extensions/shared/.../gms/StalePushTokens.java).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.extension.microg

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

internal class StalePushTokens(private val context: Context) {
    fun clearUnlessIssuedByCurrentInstall() {
        val installTime = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(MicroG.packageName(), 0).firstInstallTime
        } catch (_: PackageManager.NameNotFoundException) {
            Log.i(TAG, "${MicroG.label()} is not installed, keeping the push token")
            return
        }
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val key = MicroG.packageName() + ISSUING_INSTALL_SUFFIX
        if (preferences.getLong(key, 0L) == installTime) {
            return
        }
        if (removeTokens()) {
            preferences.edit().putLong(key, installTime).apply()
        }
    }

    private fun removeTokens(): Boolean {
        val store = context.getSharedPreferences(MicroG.pushTokenStore(), Context.MODE_PRIVATE)
        val editor = store.edit()
        for (key in store.all.keys) {
            if (key.contains(TOKEN_KEY_MARKER)) {
                Log.i(TAG, "Dropping a push token that this install of ${MicroG.label()} may not have issued")
                editor.remove(key)
            }
        }
        return editor.commit()
    }

    private companion object {
        const val TAG = "MicroG"
        const val PREFERENCES = "nth_microg"
        const val ISSUING_INSTALL_SUFFIX = ".push_token_install"
        const val TOKEN_KEY_MARKER = "|T|"
    }
}
