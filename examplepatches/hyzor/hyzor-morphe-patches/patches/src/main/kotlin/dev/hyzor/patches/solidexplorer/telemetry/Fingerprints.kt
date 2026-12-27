/*
 * Copyright 2026 BholeyKaBhakt
 * https://github.com/BholeyKaBhakt/android-patches-xtra
 *
 * Ported from the Solid Explorer "Disable Telemetry" patch in BholeyKaBhakt/android-patches-xtra
 * (GPLv3), rewritten to resolve the obfuscated names by structure.
 */

package dev.hyzor.patches.solidexplorer.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.solidexplorer.shared.Constants.SE_APP

/**
 * `SEApp.setAnalyticsEnabled(boolean)`, the app's only analytics and Crashlytics switch. It is the
 * only static `(Z)V` method on the class that writes a static boolean (`analyticsEnabled`).
 */
object SetAnalyticsEnabledFingerprint : Fingerprint(
    definingClass = SE_APP,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(definingClass = SE_APP, type = "Z", opcode = Opcode.SPUT_BOOLEAN),
    ),
)
