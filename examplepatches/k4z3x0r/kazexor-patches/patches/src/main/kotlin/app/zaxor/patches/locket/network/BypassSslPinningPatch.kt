/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/network/BypassSslPinningPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor OkHttp CertificatePinner bypass

package app.zaxor.patches.locket.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import app.zaxor.patches.locket.shared.PatchFeatureId
import com.android.tools.smali.dexlib2.AccessFlags

private const val OKHTTP_CERT_PINNER = "Lokhttp3/CertificatePinner;"
private const val NETWORK_BYPASS_CLASS = "Lapp/zaxor/extension/locket/LocketNetworkBypass;"

private val okhttpCertPinnerCheckFingerprint = Fingerprint(
    definingClass = OKHTTP_CERT_PINNER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

private val okhttpCertPinnerKotlinCheckFingerprint = Fingerprint(
    definingClass = OKHTTP_CERT_PINNER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
)

/**
 * Registers `BYPASS_SSL_PINNING` and gates `okhttp3.CertificatePinner` check methods (both unshrunk
 * `check` and R8-shrunk `a(String, List)` / `b(String, Function0)`) with
 * `LocketNetworkBypass.shouldBypassSslPinning()` so user inspection certificates work when enabled.
 */
internal val bypassSslPinningPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.BYPASS_SSL_PINNING)
        val targets = listOfNotNull(
            okhttpCertPinnerCheckFingerprint.methodOrNull,
            okhttpCertPinnerKotlinCheckFingerprint.methodOrNull,
        )
        for (pinnerMethod in targets) {
            val firstIns = pinnerMethod.implementation?.instructions?.firstOrNull() ?: continue
            pinnerMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $NETWORK_BYPASS_CLASS->shouldBypassSslPinning()Z
                    move-result v0
                    if-eqz v0, :proceed_pinning
                    return-void
                """.trimIndent(),
                ExternalLabel("proceed_pinning", firstIns),
            )
        }
    }
}
