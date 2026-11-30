/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Additional terms under GPLv3 section 7:
 * - You must preserve reasonable legal notices and author attributions in this file.
 * - Modified versions must not misrepresent the origin of this file.
 *
 * Ported from hxreborn/revanced-patches:
 * https://gitlab.com/hxreborn/revanced-patches/-/commit/ea27afb265862656079dea62697b42032a4704a3
 * (patches/src/main/kotlin/app/revanced/patches/projectivy/misc/tracking/DisableTrackingPatch.kt),
 * via nl-morphe-patches (https://gitlab.com/johninnld/nl-morphe-patches), adapted to this
 * bundle's layout and re-resolved for the Projectivy Launcher 4.74 GitHub APK (versionCode 101).
 */

package dev.hyzor.patches.projectivy.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.hyzor.patches.projectivy.install.extractNativeLibsPatch
import dev.hyzor.patches.projectivy.shared.Constants.PROJECTIVY_APK
import dev.hyzor.patches.projectivy.shared.Constants.PROJECTIVY_APKM
import dev.hyzor.patches.util.getReference
import dev.hyzor.patches.util.returnEarlyVoid

/**
 * The two SDK endpoint builders whose host literal is swapped for `localhost`, so the request
 * cannot reach the real service.
 */
private val redirectedHosts = listOf(
    FirebaseInstallationsUrlFingerprint to "firebaseinstallations.googleapis.com",
    CrashlyticsSettingsUrlFingerprint to "firebase-settings.crashlytics.com",
)

/**
 * Stops the tracking paths Projectivy drives itself, without touching anything the launcher
 * needs to work.
 *
 * Five hooks, in the order they matter:
 *
 * 1. **The app's analytics helper** (`PTUtils.e`) returns before it builds the `Bundle` and
 *    calls `FirebaseAnalytics.logEvent`, so no in-app event is recorded.
 * 2. **Firebase Performance**'s enable setter returns before the Remote Config value is applied,
 *    so performance collection is never enabled through this path.
 * 3. **The Advertising ID lookup** returns before binding to the Play services advertising-ID
 *    service, so the app never receives the Google Advertising ID.
 * 4. **Firebase Installations**' URL builder has its host replaced with `localhost`, so
 *    constructing the registration URL fails through the SDK's existing error path and no
 *    installation ID is issued.
 * 5. **Crashlytics' settings** URL gets the same treatment, so the settings fetch never leaves
 *    the device.
 *
 * ### What is deliberately left alone
 *
 * This patch silences the named Projectivy/Firebase paths; it is not a firewall and does not
 * make the app offline. `FirebaseInitProvider` still initialises `FirebaseApp`, Firebase's own
 * plumbing (Remote Config, transport) still runs, and Firebase Analytics' automatic session
 * events and the measurement flag `PTApplication.e()` propagates from the app's own privacy
 * preference are left alone — forcing those off would change app behaviour, not just
 * telemetry. Crashlytics' own report upload endpoint is not rewritten either. The hooks above
 * remove the app's event calls and the named SDK requests; the app's premium/registration
 * state is untouched.
 *
 * The 4.74 build is the publisher's universal GitHub APK. Only client-side behaviour changes:
 * anything Projectivy's backend reports is still reported.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Projectivy's analytics events, Firebase Performance configuration, " +
        "advertising-ID lookup and the Firebase Installations and Crashlytics settings requests.",
    default = true,
) {
    compatibleWith(PROJECTIVY_APK, PROJECTIVY_APKM)
    dependsOn(extractNativeLibsPatch)

    execute {
        uniqueMatch(AnalyticsEventFingerprint, "the analytics event helper")
            .method.returnEarlyVoid()

        uniqueMatch(FirebaseConfigFingerprint, "the Firebase Performance enable setter")
            .method.returnEarlyVoid()

        uniqueMatch(AdvertisingIdClientConnectFingerprint, "the advertising-ID lookup")
            .method.returnEarlyVoid()

        redirectedHosts.forEach { (fingerprint, host) ->
            uniqueMatch(fingerprint, "the URL builder for $host")
                .method.redirectHost(host)
        }
    }
}

/**
 * Resolves a fingerprint that must identify exactly one method.
 *
 * These fingerprints are deliberately structural (a return type plus string literals), so a
 * release that moves a literal could make one match two methods. Failing with the count here
 * keeps that from silently patching the wrong one, whether or not Morphe runs with `--validate`.
 */
private fun uniqueMatch(fingerprint: Fingerprint, role: String): Match {
    val matches = fingerprint.matchAll()
    if (matches.size != 1) {
        throw PatchException(
            "Projectivy: expected exactly one method for $role but found ${matches.size}. " +
                "Re-resolve that fingerprint against the current APK.",
        )
    }
    return matches.single()
}

/**
 * Replaces every `const-string` in this method whose value contains [host] with `localhost`.
 *
 * The existing error handling stays in place: `new URL("localhost…")` throws
 * `MalformedURLException` for the Installations builder, and the Crashlytics `Uri.Builder`
 * produces a URL that cannot connect, so both paths fail where the SDK already expects to.
 */
private fun MutableMethod.redirectHost(host: String) {
    val indices = instructions.withIndex()
        .filter { (_, instruction) ->
            instruction.opcode == Opcode.CONST_STRING &&
                instruction.getReference<StringReference>()?.string?.contains(host) == true
        }
        .map { it.index }

    if (indices.isEmpty()) {
        throw PatchException(
            "Projectivy: $definingClass->$name has no const-string containing \"$host\", " +
                "so the request can no longer be redirected.",
        )
    }

    // Replace from the end so the earlier indices stay valid.
    indices.asReversed().forEach { index ->
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(index, "const-string v$register, \"localhost\"")
    }
}
