/*
 * Copyright (C) 2026 V4inwald
 *
 * Based on V4inwald/wispr-flow-patches (GPL-3.0).
 */

package app.badfella.patches.wisprflow

import app.badfella.patches.wisprflow.Constants.COMPATIBILITY_WISPR_FLOW
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAY_STORE = "com.android.vending"
private const val PACKAGE_SOURCE_STORE = 2

private val STRING_INSTALLER_METHODS = setOf(
    "Landroid/content/pm/PackageManager;->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getInstallingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getInitiatingPackageName()Ljava/lang/String;",
)

private const val PACKAGE_SOURCE_METHOD =
    "Landroid/content/pm/InstallSourceInfo;->getPackageSource()I"

private fun methodSig(ref: MethodReference): String =
    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"

/**
 * Reports the app as installed from the Play Store (`com.android.vending`) across
 * PairIP's `LicenseClient.performLocalInstallerCheck` and analytics/crash telemetry.
 */
@Suppress("unused")
val playStoreSourcePatch = bytecodePatch(
    name = "Play Store install source",
    description = "Reports the app as installed from the Play Store, so the bundled Play licensing check accepts a re-signed build.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    execute {
        var patchedSites = 0
        classDefForEach { classDef ->
            var mutableClass: MutableClass? = null
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val instructions = impl.instructions.toList()
                val edits = mutableListOf<Pair<Int, String>>()
                for (i in instructions.indices) {
                    val ins = instructions[i]
                    if (ins !is ReferenceInstruction) continue
                    val ref = ins.reference as? MethodReference ?: continue
                    val sig = methodSig(ref)
                    val next = instructions.getOrNull(i + 1) ?: continue
                    if (sig in STRING_INSTALLER_METHODS && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        edits.add(i + 2 to """const-string v$reg, "$PLAY_STORE"""")
                    } else if (sig == PACKAGE_SOURCE_METHOD && next.opcode == Opcode.MOVE_RESULT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        edits.add(i + 2 to "const/4 v$reg, 0x$PACKAGE_SOURCE_STORE")
                    }
                }
                if (edits.isNotEmpty()) {
                    val mc = mutableClass ?: mutableClassDefBy(classDef).also { mutableClass = it }
                    val mutableMethod = mc.methods.first {
                        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                    }
                    // Walk backwards so inserted instructions do not shift earlier indices.
                    for ((idx, smali) in edits.asReversed()) {
                        mutableMethod.addInstructions(idx, smali)
                        patchedSites++
                    }
                }
            }
        }
        check(patchedSites > 0) { "No installer source call sites found in Wispr Flow" }
    }
}
