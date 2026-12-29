/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (extensions/shared/.../gms/MicroG.java).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.extension.microg

import android.accounts.AccountManager
import android.content.Context

@Suppress("unused")
object MicroG {
    @JvmStatic
    fun accountType(): String = "<account-type>"

    @JvmStatic
    fun label(): String = "<microg-label>"

    @JvmStatic
    fun packageName(): String = "<microg-package>"

    @JvmStatic
    fun pushTokenStore(): String = "<push-token-store>"

    @JvmStatic
    fun otherAccountType(): String = "<other-account-type>"

    @JvmStatic
    fun missingNotice(): String = "<missing-notice>"

    @JvmStatic
    fun downloadUrl(): String = "<download-url>"

    @JvmStatic
    fun signInRequirement(): String = "Google sign-in needs ${label()}"

    @JvmStatic
    fun isInstalled(context: Context): Boolean = hasAuthenticator(context, accountType())

    @JvmStatic
    fun isOnlyOtherInstalled(context: Context): Boolean =
        !isInstalled(context) && hasAuthenticator(context, otherAccountType())

    private fun hasAuthenticator(context: Context, type: String): Boolean {
        for (authenticator in AccountManager.get(context).authenticatorTypes) {
            if (type.equals(authenticator.type)) return true
        }
        return false
    }
}
