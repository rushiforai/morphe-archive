/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.todaiigerman

import app.fakh.patches.shared.disableFacebookAppEvents
import app.fakh.patches.shared.disableProviders
import app.fakh.patches.shared.facebookAppEventsPatch
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.todaiigerman.shared.Constants.COMPATIBILITY_TODAII_GERMAN
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Disables the AppMetrica init provider and turns off Facebook App Events and advertiser ID collection.
 * FacebookInitProvider stays enabled because BaseFragment.onCreate builds an AppEventsLogger, which throws when the
 * Facebook SDK was never initialized.
 */
private val analyticsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders(
                "io.appmetrica.analytics.internal.PreloadInfoContentProvider",
            )

            manifest.disableFacebookAppEvents()
        }
    }
}

/** FirebaseAnalytics.a(String, Bundle): logs an analytics event. */
private object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

/** FirebaseAnalytics.b(String, String): sets a user property. */
private object FirebaseSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "b",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

/**
 * Beacon SDK (2.8.6+, posts first-open attribution and event batches to beacon.eup.ai): its public static init takes
 * the context and a config. The SDK treats a failed init as disabled and every entry point checks for that, so
 * skipping the init stops all of its traffic. R8 renames the class and the method, so the init is found by its shape
 * and the "initialize" string of its error path. Versions without the SDK have no match.
 */
private object BeaconInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L"),
    strings = listOf("initialize"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off analytics and tracking.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TODAII_GERMAN)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), analyticsManifestPatch, facebookAppEventsPatch)

    execute {
        FirebaseLogEventFingerprint.method.addInstructions(0, "return-void")
        FirebaseSetUserPropertyFingerprint.method.addInstructions(0, "return-void")

        val beaconInit = BeaconInitFingerprint.matchAllOrNull().orEmpty()
        if (beaconInit.size > 1) throw PatchException("Beacon init: expected 1 match, found ${beaconInit.size}")
        beaconInit.singleOrNull()?.method?.addInstructions(0, "return-void")
    }
}
