/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/setup/SpoofSpotifySignaturePatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room APK signature trust restoration for re-signed Spotify builds

package app.zaxor.patches.spotify.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETUP
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SIGNATURE_TRUST_CLASS = "${EXTENSION_PREFIX}SpotifySignatureTrust;"
private const val PKG_MANAGER = "Landroid/content/pm/PackageManager;"
private const val PKG_INFO = "Landroid/content/pm/PackageInfo;"
private const val SIGNING_INFO = "Landroid/content/pm/SigningInfo;"
private const val SIG_ARRAY = "[Landroid/content/pm/Signature;"

private fun isGetPackageInfoCall(ref: MethodReference?): Boolean =
    ref != null && ref.definingClass == PKG_MANAGER && ref.name == "getPackageInfo" &&
        ref.returnType == PKG_INFO &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")

private fun isSigningInfoSignersCall(ref: MethodReference?): Boolean =
    ref != null && ref.definingClass == SIGNING_INFO &&
        (ref.name == "getApkContentsSigners" || ref.name == "getSigningCertificateHistory") &&
        ref.returnType == SIG_ARRAY && ref.parameterTypes.isEmpty()

@Suppress("unused")
val spoofSpotifySignaturePatch = patch(
    name = "Restore Spotify APK Signature & Update Guard",
    description = "Restores Spotify's official signing certificate for self-package signature checks on re-signed builds (fixing blank Home & auth errors) and adds update nag guard.",
    default = true,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SPOOF_APK_SIGNATURE)
        markSpotifyFeatureApplied(SpotifyFeatureId.UPDATE_NAG_VERSION_SHIELD)
        var pkgInfoPatched = 0
        var signingInfoPatched = 0

        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val candidateMethods = cd.methods.filter { m ->
                val insns = m.implementation?.instructions ?: return@filter false
                insns.any { i ->
                    val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
                    isGetPackageInfoCall(ref) || isSigningInfoSignersCall(ref)
                }
            }
            if (candidateMethods.isEmpty()) return@classDefForEach
            val mutCls = mutableClassDefBy(cd)
            for (origMethod in candidateMethods) {
                val m = mutCls.methods.firstOrNull { it == origMethod } ?: continue
                val insns = m.implementation?.instructions?.toList() ?: continue

                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val next = insns.getOrNull(idx + 1) ?: continue
                    if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                    val reg = (next as OneRegisterInstruction).registerA

                    if (isGetPackageInfoCall(ref)) {
                        m.addInstructions(
                            idx + 2,
                            "invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofPackageInfo($PKG_INFO)V",
                        )
                        pkgInfoPatched++
                    } else if (isSigningInfoSignersCall(ref)) {
                        m.addInstructions(
                            idx + 2,
                            """
                                invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofSigners($SIG_ARRAY)$SIG_ARRAY
                                move-result-object v$reg
                            """.trimIndent(),
                        )
                        signingInfoPatched++
                    }
                }
            }
        }

        if (pkgInfoPatched == 0 && signingInfoPatched == 0) {
            throw PatchException("No Spotify PackageInfo/SigningInfo signature check sites found")
        }
    }
}
