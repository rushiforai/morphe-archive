/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported by hxreborn from MorpheApp/morphe-patches:
 * https://github.com/MorpheApp/morphe-patches/commit/31a66d95932f6ccf4e39a5804c750af72a606d15
 *
 * Based on GmsCoreNames.kt, PlayServicesCredentialProviderPatch.kt and RequireGmsCoreForMaps.kt (commit 4d9f274); modified for StepsApp on 2026-12-28.
 */
package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val NOTICE = "Lio/github/wunderwungiel/patches/stepsapp/runtime/MicroGNotice;"

@Suppress("unused")
val microGSupportPatch = patch(
    name = "MicroG support",
    description = "Uses Morphe MicroG 8 for Google sign-in, maps and notifications. Google Fit is not supported.",
    default = false,
) {
    compatibleWith(StepsAppBuild.compatibility)
    dependsOn(removePairipPatch)
    availability { installer, architecture ->
        when {
            installer == InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            architecture in setOf(ApkArchitecture.UNIVERSAL, ApkArchitecture.ARM64_V8A, ApkArchitecture.ARMEABI_V7A) ->
                PatchAvailability.DISABLED
            else -> PatchAvailability.UNAVAILABLE
        }
    }

    execute {
        document("AndroidManifest.xml").use { MicroGEdits.editManifest(it) }

        // AndroidX falls back to its Play services provider, which uses the same lookup as Maps.
        FrameworkCredentialsFingerprint.method.returnEarly(false)

        // That provider prefers the identity credentials service if Play services are recent enough, as MicroG claims to be.
        CredentialRoutingFingerprint.let {
            val available = it.instructionMatches.last()
            val register = available.getInstruction<OneRegisterInstruction>().registerA
            it.method.addInstruction(available.index + 1, "const/4 v$register, 0x0")
        }

        // MicroG never answers Google Fit requests, so the sync would wait forever. The app catches this and shows an error.
        FitReadRequestFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/lang/IllegalStateException;
                const-string v1, "MicroG does not support Google Fit"
                invoke-direct { v0, v1 }, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
                throw v0
            """,
        )

        // The stock placeholder sends the user to the Play Store for Google Play services.
        MapPlaceholderFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $NOTICE->showMapDownload(Landroid/widget/FrameLayout;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """,
        )

        // The SDK's version lookup returns zero for a missing package. MicroG has its own version numbers.
        val lookup = ServicesVersionFingerprint.method
        ServicesAvailabilityFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, ${lookup.definingClass}->${lookup.name}(Landroid/content/Context;)I
                move-result v0
                if-eqz v0, :missing
                const/4 v0, 0x0
                return v0
                :missing
                const/4 v0, 0x1
                return v0
            """,
        )
        replaceStrings(MicroGEdits.names.map { (original, replacement) -> string(original) to replacement })
    }
}
