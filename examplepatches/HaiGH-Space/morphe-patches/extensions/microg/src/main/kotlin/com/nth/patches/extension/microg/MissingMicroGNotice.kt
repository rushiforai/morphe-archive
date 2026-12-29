/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (extensions/shared/.../gms/MissingMicroGNotice.java).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.extension.microg

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log

internal class MissingMicroGNotice : Application.ActivityLifecycleCallbacks {
    private var dialog: AlertDialog? = null
    private var answered = false

    override fun onActivityResumed(activity: Activity) {
        if (answered || activity.isFinishing || !MicroG.isOnlyOtherInstalled(activity)) {
            return
        }
        val style = MicroGDialogStyle(activity)
        val shown = AlertDialog.Builder(activity, style.theme())
            .setTitle("This app needs ${MicroG.label().replace(' ', '\u00A0')}")
            .setMessage(MicroG.missingNotice())
            .setPositiveButton("Download") { _, _ ->
                answered = true
                openDownloadPage(activity)
            }
            .setNegativeButton("Not now") { _, _ -> answered = true }
            .setOnCancelListener { answered = true }
            .create()
        shown.setOwnerActivity(activity)
        shown.show()
        style.apply(shown)
        dialog = shown
    }

    override fun onActivityPaused(activity: Activity) {
        if (dialog?.ownerActivity === activity) {
            dialog?.dismiss()
            dialog = null
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    private companion object {
        const val TAG = "MicroG"

        fun openDownloadPage(activity: Activity) {
            try {
                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(MicroG.downloadUrl())))
            } catch (ex: ActivityNotFoundException) {
                Log.w(TAG, "No app can open the MicroG download page", ex)
            }
        }
    }
}
