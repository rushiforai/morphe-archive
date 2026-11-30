/*
 * Copyright 2026 BholeyKaBhakt
 * https://github.com/BholeyKaBhakt/android-patches-xtra
 *
 * Ported from the Solid Explorer "Disable Telemetry" patch in BholeyKaBhakt/android-patches-xtra
 * (GPLv3), re-resolved for 3.6.5.
 */

package dev.hyzor.patches.solidexplorer.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.solidexplorer.shared.Constants.SE_APP

/**
 * `SEApp.setAnalyticsEnabled(Z)V` — the app's single analytics/Crashlytics switch.
 *
 * It is `public static`, and the first thing it does is `sput-boolean p0` into the
 * `analyticsEnabled` field, so the argument register `p0` is free to overwrite. The rest of the
 * body only reacts to that value: when it is false, the analytics tracker and the crash service
 * are never created, and any instance that already exists is told
 * `setAnalyticsCollectionEnabled(false)` / `setCrashCollectionEnabled(false)`.
 *
 * Both `SEApp` itself (from `onCreate` and the preference listener) and `OnboardingActivity`
 * (the consent screen) call it, so hooking the callee covers the default and any later flip of
 * the user's choice.
 *
 * The sibling `(Z)V` setters on `SEApp` are why the fingerprint is anchored on the
 * `analyticsEnabled` field write rather than on the signature alone.
 */
object SetAnalyticsEnabledFingerprint : Fingerprint(
    definingClass = SE_APP,
    name = "setAnalyticsEnabled",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(name = "analyticsEnabled", type = "Z", opcode = Opcode.SPUT_BOOLEAN),
    ),
)
