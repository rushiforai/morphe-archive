/*
 * Copyright 2026 BholeyKaBhakt
 * https://github.com/BholeyKaBhakt/android-patches-xtra
 *
 * Ported from the Solid Explorer "Disable Telemetry" patch in BholeyKaBhakt/android-patches-xtra
 * (GPLv3), re-resolved for 3.6.5, 3.7.0b and 3.7.2b.
 */

package dev.hyzor.patches.solidexplorer.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.solidexplorer.shared.Constants.SE_APP

/**
 * `SEApp.setAnalyticsEnabled(Z)V` (`q` in 3.7.2b, `p` in 3.7.0b) — the app's single
 * analytics/Crashlytics switch.
 *
 * It is `public static`, and the first thing it does is `sput-boolean p0` into the
 * `analyticsEnabled` field (`S` in 3.7.2b, `P` in 3.7.0b, the only static boolean field on
 * `SEApp`), so the
 * argument register `p0` is free to overwrite. The rest of the body only reacts to that value:
 * when it is false, the analytics tracker and the crash service are never created, and any
 * instance that already exists is told `setAnalyticsCollectionEnabled(false)` /
 * `setCrashCollectionEnabled(false)`. The `FirebaseAnalytics.getInstance` call that creates
 * the tracker when the switch turns on is the second anchor, so the match does not depend on
 * the obfuscated method or field letters.
 *
 * Both `SEApp` itself (from `onCreate` and the preference listener) and `OnboardingActivity`
 * (the consent screen) call it, so hooking the callee covers the default and any later flip of
 * the user's choice.
 *
 * The sibling `(Z)V` setters on `SEApp` are why the fingerprint is anchored on the
 * `analyticsEnabled` field write and the tracker creation rather than on the signature alone.
 */
object SetAnalyticsEnabledFingerprint : Fingerprint(
    definingClass = SE_APP,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(
            definingClass = SE_APP,
            type = "Z",
            opcode = Opcode.SPUT_BOOLEAN,
        ),
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "getInstance",
        ),
    ),
)
