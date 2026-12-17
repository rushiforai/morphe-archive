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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SIGNATURE_TRUST_CLASS = "${EXTENSION_PREFIX}SpotifySignatureTrust;"
private const val PKG_MANAGER = "Landroid/content/pm/PackageManager;"
private const val PKG_INFO = "Landroid/content/pm/PackageInfo;"
private const val PKG_INFO_FLAGS = "Landroid/content/pm/PackageManager\$PackageInfoFlags;"
private const val VERSIONED_PKG = "Landroid/content/pm/VersionedPackage;"
private const val SIGNING_INFO = "Landroid/content/pm/SigningInfo;"
private const val INSTALL_SOURCE_INFO = "Landroid/content/pm/InstallSourceInfo;"
private const val SIG_ARRAY = "[Landroid/content/pm/Signature;"

private fun isGetPackageInfoCall(ref: MethodReference?): Boolean {
    if (ref == null || ref.definingClass != PKG_MANAGER || ref.name != "getPackageInfo" || ref.returnType != PKG_INFO) {
        return false
    }
    val params = ref.parameterTypes.map(CharSequence::toString)
    return params == listOf("Ljava/lang/String;", "I") ||
        params == listOf("Ljava/lang/String;", PKG_INFO_FLAGS) ||
        params == listOf(VERSIONED_PKG, "I") ||
        params == listOf(VERSIONED_PKG, PKG_INFO_FLAGS)
}

private fun isGetInstallerPackageNameCall(ref: MethodReference?): Boolean =
    ref != null && ref.definingClass == PKG_MANAGER && ref.name == "getInstallerPackageName" &&
        ref.returnType == "Ljava/lang/String;" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")

private fun isGetInstallSourceInfoCall(ref: MethodReference?): Boolean =
    ref != null && ref.definingClass == PKG_MANAGER && ref.name == "getInstallSourceInfo" &&
        ref.returnType == INSTALL_SOURCE_INFO &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")

private fun isInstallSourcePkgGetterCall(ref: MethodReference?): Boolean =
    ref != null && ref.definingClass == INSTALL_SOURCE_INFO &&
        (ref.name == "getInstallingPackageName" || ref.name == "getInitiatingPackageName") &&
        ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty()

private fun isHasSigningCertificateCall(ref: MethodReference?): Boolean =
    ref != null && ref.definingClass == PKG_MANAGER && ref.name == "hasSigningCertificate" &&
        ref.returnType == "Z" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "[B", "I")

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
                    isGetPackageInfoCall(ref) ||
                        isSigningInfoSignersCall(ref) ||
                        isHasSigningCertificateCall(ref) ||
                        isGetInstallerPackageNameCall(ref) ||
                        isGetInstallSourceInfoCall(ref) ||
                        isInstallSourcePkgGetterCall(ref)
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

                    if (isGetPackageInfoCall(ref) && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        m.addInstructions(
                            idx + 2,
                            "invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofPackageInfo($PKG_INFO)V",
                        )
                        pkgInfoPatched++
                    } else if (isSigningInfoSignersCall(ref) && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        val receiverReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerC
                            is RegisterRangeInstruction -> insn.startRegister
                            else -> -1
                        }
                        if (receiverReg in 0..15 && reg in 0..15 && receiverReg != reg) {
                            m.addInstructions(
                                idx + 2,
                                """
                                    invoke-static {v$receiverReg, v$reg}, $SIGNATURE_TRUST_CLASS->spoofSignersForInfo(Ljava/lang/Object;$SIG_ARRAY)$SIG_ARRAY
                                    move-result-object v$reg
                                """.trimIndent(),
                            )
                        } else if (receiverReg in 0..255) {
                            m.addInstructions(
                                idx + 2,
                                """
                                    invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofSignersStaged($SIG_ARRAY)$SIG_ARRAY
                                    move-result-object v$reg
                                """.trimIndent(),
                            )
                            m.addInstructions(
                                idx,
                                "invoke-static/range {v$receiverReg .. v$receiverReg}, $SIGNATURE_TRUST_CLASS->stageReceiverObject(Ljava/lang/Object;)V",
                            )
                        } else {
                            m.addInstructions(
                                idx + 2,
                                """
                                    invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofSigners($SIG_ARRAY)$SIG_ARRAY
                                    move-result-object v$reg
                                """.trimIndent(),
                            )
                        }
                        signingInfoPatched++
                    } else if (isHasSigningCertificateCall(ref) && next.opcode == Opcode.MOVE_RESULT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        val (pkgReg, certReg, typeReg) = when (insn) {
                            is FiveRegisterInstruction -> Triple(insn.registerD, insn.registerE, insn.registerF)
                            is RegisterRangeInstruction -> Triple(insn.startRegister + 1, insn.startRegister + 2, insn.startRegister + 3)
                            else -> Triple(-1, -1, -1)
                        }
                        if (pkgReg >= 0 && certReg >= 0 && typeReg >= 0 &&
                            reg in 0..255 && reg != pkgReg && reg != certReg && reg != typeReg
                        ) {
                            if (reg in 0..15 && pkgReg in 0..15 && certReg in 0..15 && typeReg in 0..15) {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static {v$reg, v$pkgReg, v$certReg, v$typeReg}, $SIGNATURE_TRUST_CLASS->spoofHasSigningCertificate(ZLjava/lang/String;[BI)Z
                                        move-result v$reg
                                    """.trimIndent(),
                                )
                            } else {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static/range {v$pkgReg .. v$pkgReg}, $SIGNATURE_TRUST_CLASS->stageQueryPackage(Ljava/lang/String;)V
                                        invoke-static/range {v$certReg .. v$certReg}, $SIGNATURE_TRUST_CLASS->stageCertBytes([B)V
                                        invoke-static/range {v$typeReg .. v$typeReg}, $SIGNATURE_TRUST_CLASS->stageCertType(I)V
                                        invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofHasSigningCertificateStaged(Z)Z
                                        move-result v$reg
                                    """.trimIndent(),
                                )
                            }
                            signingInfoPatched++
                        }
                    } else if (isGetInstallerPackageNameCall(ref) && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        val pkgReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> -1
                        }
                        if (pkgReg >= 0 && reg in 0..255 && reg != pkgReg) {
                            if (reg in 0..15 && pkgReg in 0..15) {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static {v$reg, v$pkgReg}, $SIGNATURE_TRUST_CLASS->spoofInstallerPackageName(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                                        move-result-object v$reg
                                    """.trimIndent(),
                                )
                            } else {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static/range {v$pkgReg .. v$pkgReg}, $SIGNATURE_TRUST_CLASS->stageQueryPackage(Ljava/lang/String;)V
                                        invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofInstallerPackageNameStaged(Ljava/lang/String;)Ljava/lang/String;
                                        move-result-object v$reg
                                    """.trimIndent(),
                                )
                            }
                            signingInfoPatched++
                        }
                    } else if (isGetInstallSourceInfoCall(ref) && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        val pkgReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> -1
                        }
                        if (pkgReg >= 0 && reg != pkgReg) {
                            if (reg in 0..15 && pkgReg in 0..15) {
                                m.addInstructions(
                                    idx + 2,
                                    "invoke-static {v$reg, v$pkgReg}, $SIGNATURE_TRUST_CLASS->trackInstallSourceInfo(Ljava/lang/Object;Ljava/lang/String;)V",
                                )
                            } else {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static/range {v$pkgReg .. v$pkgReg}, $SIGNATURE_TRUST_CLASS->stageQueryPackage(Ljava/lang/String;)V
                                        invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->trackInstallSourceInfoStaged(Ljava/lang/Object;)V
                                    """.trimIndent(),
                                )
                            }
                            signingInfoPatched++
                        }
                    } else if (isInstallSourcePkgGetterCall(ref) && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        val recvReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerC
                            is RegisterRangeInstruction -> insn.startRegister
                            else -> -1
                        }
                        if (recvReg >= 0 && reg in 0..255 && reg != recvReg) {
                            if (reg in 0..15 && recvReg in 0..15) {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static {v$recvReg, v$reg}, $SIGNATURE_TRUST_CLASS->spoofInstallSourcePackageName(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                                        move-result-object v$reg
                                    """.trimIndent(),
                                )
                            } else {
                                m.addInstructions(
                                    idx + 2,
                                    """
                                        invoke-static/range {v$recvReg .. v$recvReg}, $SIGNATURE_TRUST_CLASS->stageReceiverObject(Ljava/lang/Object;)V
                                        invoke-static/range {v$reg .. v$reg}, $SIGNATURE_TRUST_CLASS->spoofInstallSourcePackageNameStaged(Ljava/lang/String;)Ljava/lang/String;
                                        move-result-object v$reg
                                    """.trimIndent(),
                                )
                            }
                            signingInfoPatched++
                        }
                    }
                }
            }
        }

        if (pkgInfoPatched == 0 && signingInfoPatched == 0) {
            throw PatchException("No Spotify PackageInfo/SigningInfo signature check sites found")
        }
    }
}
