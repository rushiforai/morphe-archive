/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/updates/DisablePlayStoreUpdatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Opt-in Play Store auto-update blocker with in-app versionCode spoofing

package app.zaxor.patches.locket.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_VERSION_SPOOF_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PACKAGE_INFO_TYPE = "Landroid/content/pm/PackageInfo;"

/**
 * Attachment: `AndroidManifest.xml` (`android:versionCode`) and all DEX sites reading
 * `PackageInfo.versionCode` or `PackageInfo.getLongVersionCode()`.
 * Mechanism: Sets `android:versionCode="2147483647"` (`Int.MAX_VALUE`) so Google Play Store never
 * auto-updates over the patched APK, while spoofing all in-app `PackageInfo` version-code lookups
 * for `com.locket.Locket` back to the untouched stock version code so Firebase & Locket APIs stay happy.
 * Constraint: Opt-in (`default = false`), patch-time only.
 */
@Suppress("unused")
val disablePlayStoreUpdatesPatch = patch(
    name = "Locket Play Store update shield",
    description = "[Opt-In] • Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket while returning real versionCode in-app",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    var originalVersionCode = 0

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DISABLE_PLAY_STORE_UPDATES)

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
            val raw = root.getAttribute("android:versionCode")
            originalVersionCode = raw.toIntOrNull()
                ?: throw PatchException("Invalid android:versionCode '$raw' in AndroidManifest.xml.")
        }
    }

    finalize {
        if (originalVersionCode <= 0) {
            throw PatchException("Original android:versionCode was not captured.")
        }

        // 1. Set manifest versionCode to Int.MAX_VALUE so Play Store never offers an overwrite update.
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }

        // 2. Bake original stock versionCode into LocketVersionSpoof.originalVersionCode().
        Fingerprint(
            definingClass = LOCKET_VERSION_SPOOF_CLASS,
            name = "originalVersionCode",
            parameters = emptyList(),
            returnType = "I",
        ).method.returnEarly(originalVersionCode)

        // 3. Redirect all in-app PackageInfo.versionCode & getLongVersionCode() reads
        //    (excluding all KazeXor/Morphe/ReVanced extension classes to prevent mutual recursion
        //    when Morphe's built-in DisablePlayStoreUpdatesPatch is also selected — #208).
        val spoofPrefix = LOCKET_VERSION_SPOOF_CLASS.removeSuffix(";")
        val targetTypes = ArrayList<String>()
        classDefForEach { classDef ->
            val t = classDef.type
            if (t.startsWith(spoofPrefix) ||
                t.startsWith("Lapp/zaxor/extension/") ||
                t.startsWith("Lapp/morphe/extension/") ||
                t.startsWith("Lapp/revanced/extension/")
            ) {
                return@classDefForEach
            }
            val hasHit = classDef.methods.any { m ->
                val impl = m.implementation ?: return@any false
                impl.instructions.any { ins ->
                    when (ins.opcode) {
                        Opcode.IGET -> {
                            val f = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            f != null && f.definingClass == PACKAGE_INFO_TYPE && f.name == "versionCode" && f.type == "I"
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            mr != null && mr.definingClass == PACKAGE_INFO_TYPE &&
                                mr.name == "getLongVersionCode" && mr.parameterTypes.isEmpty() && mr.returnType == "J"
                        }
                        else -> false
                    }
                }
            }
            if (hasHit) {
                targetTypes.add(classDef.type)
            }
        }

        for (type in targetTypes) {
            val mutCls = mutableClassDefBy(type)
            for (method in mutCls.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions
                // Patch bottom-up so indices remain stable when inserting move-result after IGET replacement.
                for (idx in insns.size - 1 downTo 0) {
                    val ins = insns[idx]
                    if (ins.opcode == Opcode.IGET) {
                        val f = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (f.definingClass == PACKAGE_INFO_TYPE && f.name == "versionCode" && f.type == "I") {
                            val twoReg = ins as? TwoRegisterInstruction ?: continue
                            val dstReg = twoReg.registerA
                            val objReg = twoReg.registerB
                            if (dstReg > 255) {
                                throw PatchException(
                                    "Cannot spoof PackageInfo.versionCode into high register v$dstReg in ${mutCls.type}->${method.name}.",
                                )
                            }
                            method.addInstruction(idx + 1, "move-result v$dstReg")
                            method.replaceInstruction(
                                idx,
                                "invoke-static/range { v$objReg .. v$objReg }, " +
                                    "$LOCKET_VERSION_SPOOF_CLASS->getVersionCode($PACKAGE_INFO_TYPE)I",
                            )
                        }
                    } else if (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (mr.definingClass == PACKAGE_INFO_TYPE &&
                            mr.name == "getLongVersionCode" &&
                            mr.parameterTypes.isEmpty() &&
                            mr.returnType == "J"
                        ) {
                            if (idx + 1 < insns.size && insns[idx + 1].opcode == Opcode.MOVE_RESULT_WIDE) {
                                val objReg = when (ins) {
                                    is FiveRegisterInstruction -> ins.registerC
                                    is RegisterRangeInstruction -> ins.startRegister
                                    else -> continue
                                }
                                method.replaceInstruction(
                                    idx,
                                    "invoke-static/range { v$objReg .. v$objReg }, " +
                                        "$LOCKET_VERSION_SPOOF_CLASS->getVersionCodeLong($PACKAGE_INFO_TYPE)J",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
