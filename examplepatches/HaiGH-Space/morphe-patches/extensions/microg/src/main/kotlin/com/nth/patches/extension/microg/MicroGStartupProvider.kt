/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (extensions/shared/.../gms/MicroGStartupProvider.java).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.extension.microg

import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

@Suppress("unused")
class MicroGStartupProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        StalePushTokens(ctx).clearUnlessIssuedByCurrentInstall()
        val application = ctx.applicationContext
        if (application is Application && MicroG.isOnlyOtherInstalled(ctx)) {
            application.registerActivityLifecycleCallbacks(MissingMicroGNotice())
        }
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0
}
