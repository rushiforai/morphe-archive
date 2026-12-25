/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.misc

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * The Play Store offers an update when the store build's versionCode is higher than the installed one. Setting the
 * manifest versionCode to Int.MAX_VALUE means no store build is ever higher, so the patched app is never listed for
 * an update (and an automatic update can not replace it). Same idea as Morphe's universal patch, kept per app so
 * build pipelines can select it by name for ChatGPT.
 *
 * ChatGPT reads its own versionCode in about 40 places (the build number it sends with requests, "update required"
 * checks, its crash and analytics libraries). Each read of PackageInfo.versionCode / getLongVersionCode() goes
 * through Loki's VersionCodeGuard, which hands back the real number whenever it sees the raised one, so the server
 * still sees the real build.
 */

private const val GUARD = "Lapp/loki/extension/VersionCodeGuard;"
private const val MAX = Int.MAX_VALUE

private var originalVersionCode = 0

private val raiseVersionCode = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement
            val code = root.getAttribute("android:versionCode").toIntOrNull()
                ?: throw PatchException("Disable Play Store updates: the manifest has no versionCode")
            if (code != MAX) originalVersionCode = code
            root.setAttribute("android:versionCode", MAX.toString())
        }
    }
}

private fun isOurs(type: String) = type.startsWith("Lapp/loki/") || type.startsWith("Lapp/linkedin/extension/")

@Suppress("unused")
val disablePlayStoreUpdatesPatch = bytecodePatch(
    name = "Disable Play Store updates (ChatGPT)",
    description = "Raises the version code so the Play Store never offers to update the patched app. ChatGPT still " +
        "sees its real version.",
    default = false,
) {
    category("Feature")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(raiseVersionCode)
    dependsOn(menuPatch)
    dependsOn(menuFlagPatch("app.loki.menu.noplayupdates"))

    execute {
        if (originalVersionCode == 0) throw PatchException("Disable Play Store updates: original versionCode unknown")

        // The guard hands back the number the app shipped with.
        val guard = mutableClassDefBy(GUARD)
        guard.methods.first { it.name == "originalVersionCode" }
            .addInstructions(0, "const v0, $originalVersionCode\nreturn v0")

        var reads = 0
        classDefForEach { def ->
            if (isOurs(def.type)) return@classDefForEach
            val targets = def.methods.mapNotNull { method ->
                val hits = method.implementation?.instructions?.withIndex()?.filter { (_, insn) ->
                    when (insn.opcode) {
                        Opcode.IGET -> ((insn as ReferenceInstruction).reference as? FieldReference)?.let {
                            it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "versionCode"
                        } == true
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE ->
                            ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                                it.definingClass == "Landroid/content/pm/PackageInfo;" && it.name == "getLongVersionCode"
                            } == true
                        else -> false
                    }
                }?.map { it.index }.orEmpty()
                if (hits.isEmpty()) null else method to hits
            }
            if (targets.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            targets.forEach { (method, hits) ->
                val target = mutable.methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                val instructions = target.implementation!!.instructions
                hits.sortedDescending().forEach { index ->
                    val insn = instructions.elementAt(index)
                    when (insn.opcode) {
                        Opcode.IGET -> {
                            val two = insn as TwoRegisterInstruction
                            // iget vA, vB, PackageInfo->versionCode  =>  vA = VersionCodeGuard.versionCode(vB)
                            target.replaceInstruction(
                                index,
                                "invoke-static/range {v${two.registerB} .. v${two.registerB}}, " +
                                    "$GUARD->versionCode(Landroid/content/pm/PackageInfo;)I",
                            )
                            target.addInstruction(index + 1, "move-result v${two.registerA}")
                        }
                        else -> {
                            val register = if (insn is RegisterRangeInstruction) insn.startRegister
                            else (insn as FiveRegisterInstruction).registerC
                            // Same result register (move-result-wide stays where it is).
                            target.replaceInstruction(
                                index,
                                "invoke-static/range {v$register .. v$register}, " +
                                    "$GUARD->longVersionCode(Landroid/content/pm/PackageInfo;)J",
                            )
                        }
                    }
                    reads++
                }
            }
        }
        if (reads == 0) throw PatchException("Disable Play Store updates: no versionCode read found in ChatGPT")
        java.util.logging.Logger.getLogger("Loki")
            .info("Disable Play Store updates (ChatGPT): versionCode $originalVersionCode, $reads reads routed")
    }
}
