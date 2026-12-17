/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/network/SpoofFirebaseCertPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Self-contained Firebase X-Android-Cert spoofing for Locket

package app.zaxor.patches.locket.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SETTINGS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ORIGINAL_CERT_SHA1 = "187A27D3D7364A044307F56E66230F973DCCD5B7"
private const val ORIGINAL_LOCKET_PKG = "com.locket.Locket"
private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")
private const val HEADER_ANDROID_CERT = "X-Android-Cert"
private const val HEADER_ANDROID_PKG = "X-Android-Package"

/**
 * Replaces every `URLConnection.setRequestProperty("X-Android-Cert", ...)` /
 * `addRequestProperty("X-Android-Cert", ...)` value in the APK with Locket's original release SHA-1
 * using zero hardcoded obfuscated class names, so Firebase Installations, Remote Config, App Check,
 * and Firebase Auth keep working after Morphe re-signs the APK (including Native 2.2.3+).
 */
internal val spoofFirebaseCertPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)

    val originalCert by stringOption(
        key = "originalCertSha1",
        default = ORIGINAL_CERT_SHA1,
        title = "Original Firebase SHA-1",
        description = "40-character uppercase SHA-1 of Locket's original signing certificate sent in X-Android-Cert.",
        required = true,
    ) { value -> value != null && SHA1_HEX.matches(value.trim()) }

    execute {
        val sha1 = originalCert?.trim()?.uppercase()
            ?: throw PatchException("Enter Locket's original signing certificate SHA-1.")
        if (!SHA1_HEX.matches(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters (got '$sha1').")
        }

        val targetSites = mutableListOf<Triple<String, String, Int>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val str = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                    if (str != HEADER_ANDROID_CERT && str != HEADER_ANDROID_PKG) continue
                    for (j in (i + 1) until minOf(i + 8, insns.size)) {
                        val ref = (insns[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.definingClass == "Ljava/net/URLConnection;" &&
                            (ref.name == "setRequestProperty" || ref.name == "addRequestProperty") &&
                            ref.parameterTypes.size == 2
                        ) {
                            targetSites += Triple(classDef.type, method.name, j)
                            break
                        }
                    }
                }
            }
        }

        if (targetSites.isEmpty()) {
            throw PatchException("Could not locate any X-Android-Cert URLConnection header sites.")
        }

        var patchedCount = 0
        for ((ownerType, methodName, _) in targetSites.distinctBy { it.first to it.second }) {
            val mutableClass = mutableClassDefBy(ownerType)
            val mutableMethod = mutableClass.methods.firstOrNull { m ->
                m.name == methodName &&
                    m.implementation?.instructions?.any {
                        val s = ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                        s == HEADER_ANDROID_CERT || s == HEADER_ANDROID_PKG
                    } == true
            } ?: continue
            val insns = mutableMethod.implementation?.instructions?.toList() ?: continue
            // Patch in reverse order so earlier indices stay valid.
            val indicesToPatch = mutableListOf<Triple<Int, Int, String>>()
            for (i in insns.indices) {
                val str = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                val replacementVal = when (str) {
                    HEADER_ANDROID_CERT -> sha1
                    HEADER_ANDROID_PKG -> ORIGINAL_LOCKET_PKG
                    else -> continue
                }
                for (j in (i + 1) until minOf(i + 8, insns.size)) {
                    val ins = insns[j]
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Ljava/net/URLConnection;" &&
                        (ref.name == "setRequestProperty" || ref.name == "addRequestProperty") &&
                        ref.parameterTypes.size == 2
                    ) {
                        val valueReg = when (ins.opcode) {
                            Opcode.INVOKE_VIRTUAL -> (ins as FiveRegisterInstruction).registerE
                            Opcode.INVOKE_VIRTUAL_RANGE -> (ins as RegisterRangeInstruction).startRegister + 2
                            else -> -1
                        }
                        if (valueReg in 0..255) {
                            indicesToPatch += Triple(j, valueReg, replacementVal)
                        }
                        break
                    }
                }
            }
            for ((invokeIdx, rawReg, replacementVal) in indicesToPatch.distinctBy { it.first }.sortedByDescending { it.first }) {
                val locals = (mutableMethod.implementation!!.registerCount -
                    ((if (com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(mutableMethod.accessFlags)) 0 else 1) +
                        mutableMethod.parameterTypes.sumOf { p ->
                            val s = p.toString()
                            if (s == "J" || s == "D") 2 else 1
                        })).coerceAtLeast(0)
                val regName = if (rawReg < locals) "v$rawReg" else "p${rawReg - locals}"
                mutableMethod.addInstructions(
                    invokeIdx,
                    "const-string $regName, \"$replacementVal\"",
                )
                if (replacementVal == sha1) {
                    patchedCount++
                }
            }
        }
        if (patchedCount == 0) {
            throw PatchException("Matched X-Android-Cert sites but could not inject spoofed SHA-1.")
        }
    }
}
