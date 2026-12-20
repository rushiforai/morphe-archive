/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.misc.an1

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Update check added by AN1 (`org.libsdl.app.services.Event`): GETs `https://an1build.com/<package>/`
 * (base64 below) and offers a "MOD Update Available / Download" dialog.
 */
internal object An1UpdateCheckFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("aHR0cHM6Ly9hbjFidWlsZC5jb20v")),
)

/**
 * `com.android.unityengine.UnityPIayerNativeActivity.Init(Context)`, called from
 * `PlatformActivity.onCreate`: shows the "AN1.COM" toast (base64 below) on the first launch.
 */
internal object An1ToastFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("ICAgQU4xLkNPTSAg")),
)
