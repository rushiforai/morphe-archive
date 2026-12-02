/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.fantalab.patches.hbc.HbcV96Patcher
import io.github.fantalab.patches.shared.COMPATIBILITY

/**
 * `com.facebook.appevents.AppEventsLoggerImpl`, obfuscated as `V2.t`. Every Facebook App Event
 * (the JS bridge, automatic launch/session events, purchases and Facebook Login's own events)
 * ends in `t(name, valueToSum, parameters, ...)`, which serialises and sends it. The method
 * returns void and nothing reads its result, so returning immediately only drops the event.
 */
internal object FacebookAppEventsLoggerFingerprint : Fingerprint(
    definingClass = "LV2/t;",
    name = "t",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/Double;",
        "Landroid/os/Bundle;",
        "Z",
        "Ljava/util/UUID;",
        "LV2/Q;",
    ),
)

/**
 * Stops usage analytics in both places the app sends it: the JS event queue in the Hermes bundle
 * (the app's "Mixpanel" events go to its own collector, the native Mixpanel SDK is never
 * initialised) and the Facebook App Events logger in the DEX. Firebase Auth, Messaging, Remote
 * Config, Crashlytics and Bugsnag are not touched.
 */
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops the app's usage analytics. The JS event queue that reports events to " +
        "FantaLab's collector is disabled, and the Facebook App Events logger is neutralised, " +
        "including its automatic launch and session events. Login, push messaging, Remote " +
        "Config and crash reporting keep working.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)

    execute {
        // Every Facebook App Event funnels into this method; an early return-void drops it.
        FacebookAppEventsLoggerFingerprint.method.addInstructions(0, "return-void")

        // enqueueEvent feeds the analytics queue read by flushEvents. No-op it in the bundle.
        val bundle = resourceFile("assets/index.android.bundle")
        val original = bundle.readBytes()
        val patched = HbcV96Patcher.patch(
            original,
            HbcV96Patcher.HbcOptions(disableAnalytics = true),
        )
        check(patched.size == original.size) {
            "The Hermes patcher changed the bundle size (${original.size} -> ${patched.size})"
        }
        bundle.writeBytes(patched)
        println("  [hbc] patched ${patched.size} bytes of assets/index.android.bundle")
    }
}
