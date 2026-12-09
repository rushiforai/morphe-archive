// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/updates/DisablePlayStoreUpdatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Opt-in Play Store auto-update blocker with in-app versionCode spoofing
//
// Upstream concept & attribution (GPL-3.0):
// - MorpheApp/morphe-patches (manifest Int.MAX_VALUE versionCode + PackageInfo spoofing concept)

package io.github.ryuuseiakira.locket.patches.locket.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_VERSION_SPOOF_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

private const val PACKAGE_INFO_TYPE = "Landroid/content/pm/PackageInfo;"

/**
 * Attachment: `AndroidManifest.xml` (`android:versionCode`) and all DEX sites reading
 * `PackageInfo.versionCode` or `PackageInfo.getLongVersionCode()`.
 * Mechanism: Raises `android:versionCode` to `2147483647` (`Int.MAX_VALUE`) so Google Play Store
 * never auto-updates over the patched APK, while spoofing all in-app `PackageInfo` version-code
 * lookups for `com.locket.Locket` back to the genuine stock version code.
 * Constraint: Opt-in (`default = false`), patch-time only.
 */
@Suppress("unused")
val disablePlayStoreUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket, while returning the genuine versionCode inside the app. [Patch-time opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    var originalVersionCode = 0

    execute {
        originalVersionCode = 0
        markFeatureAppliedInMainApplication(PatchFeatureId.DISABLE_PLAY_STORE_UPDATES)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.elements("manifest").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
            val raw = root.attribute("android:versionCode")
            originalVersionCode = raw?.toIntOrNull()
                ?: throw PatchException("Invalid android:versionCode '$raw' in AndroidManifest.xml.")
        }
    }

    finalize {
        val capturedVersionCode = originalVersionCode
        originalVersionCode = 0
        if (capturedVersionCode <= 0) {
            throw PatchException("Original android:versionCode was not captured.")
        }

        // 1. Set manifest versionCode to Int.MAX_VALUE so Play Store never offers an overwrite update.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.elements("manifest").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml has no root <manifest> element.")
            root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }

        // 2. Bake genuine stock versionCode into LocketVersionSpoof.originalVersionCode().
        Fingerprint(
            definingClass = LOCKET_VERSION_SPOOF_CLASS,
            name = "originalVersionCode",
            parameters = emptyList(),
            returnType = "I",
        ).method.returnEarly(capturedVersionCode)

        // 3. Redirect all in-app PackageInfo.versionCode & getLongVersionCode() reads (excluding spoof class).
        val spoofPrefix = LOCKET_VERSION_SPOOF_CLASS.removeSuffix(";")
        val targetTypes = ArrayList<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(spoofPrefix)) return@classDefForEach
            val hasHit = classDef.methods.any { m ->
                val impl = m.implementation ?: return@any false
                impl.instructions.any { ins ->
                    when (ins.opcode) {
                        Opcode.IGET -> {
                            val f = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            f != null && f.definingClass == PACKAGE_INFO_TYPE &&
                                f.name == "versionCode" && f.type == "I"
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            mr != null && mr.definingClass == PACKAGE_INFO_TYPE &&
                                mr.name == "getLongVersionCode" &&
                                mr.parameterTypes.isEmpty() && mr.returnType == "J"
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
                // Patch bottom-up so instruction indices remain stable across replacements.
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
                                "invoke-static/range {v$objReg .. v$objReg}, " +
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
                                    "invoke-static/range {v$objReg .. v$objReg}, " +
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
