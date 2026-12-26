/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2470
 *
 * Original code hard forked from:
 * https://github.com/ReVanced/revanced-patches/blob/724e6d61b2ecd868c1a9a37d465a688e83a74799/patches/src/main/kotlin/app/revanced/patches/all/misc/versioncode/ChangeVersionCodePatch.kt
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
 */

// Changed for Noam's Morphe Patches (December 2026).

package app.noam.patches.universal

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val VERSION_CODE = "Lapp/noam/extension/universal/VersionCode"

private var originalVersionCode = 0

private val raiseVersionCodePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            originalVersionCode = manifest.documentElement.getAttribute("android:versionCode").toInt()
        }
    }

    finalize {
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}

@Suppress("unused")
val disablePlayStoreUpdatesPatch = bytecodePatch(
    name = "Disable Play Store updates",
    description = "Stops the Play Store from offering updates for the patched app, by giving it the highest version " +
        "number there is. The app still sees its real one. Going back to the normal app, or to a build without this " +
        "patch, then means uninstalling first, which deletes the app's data. It does nothing for root mount installs.",
    default = false,
) {
    dependsOn(raiseVersionCodePatch)

    extendWith("extensions/universal.mpe")

    finalize {
        mutableClassDefBy("$VERSION_CODE;").methods.single { it.name == "original" }
            .replaceInstructions(0, "const v0, $originalVersionCode")

        val readers = mutableListOf<String>()
        classDefForEach { classDef ->
            // The extension has to read the raised number itself (R8 may split it into more classes).
            if (classDef.type.startsWith(VERSION_CODE)) return@classDefForEach
            val reads = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.readsInt() || it.readsLong() } == true
            }
            if (reads) readers += classDef.type
        }

        readers.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                for (index in instructions.indices.reversed()) {
                    val instruction = instructions[index]
                    if (instruction.readsInt()) {
                        val read = method.getInstruction<TwoRegisterInstruction>(index)
                        method.addInstruction(index + 1, "move-result v${read.registerA}")
                        method.replaceInstruction(
                            index,
                            "invoke-static { v${read.registerB} }, $VERSION_CODE;->get(Landroid/content/pm/PackageInfo;)I",
                        )
                    } else if (instruction.readsLong()) {
                        val info = method.getInstruction<FiveRegisterInstruction>(index).registerC
                        method.replaceInstruction(
                            index,
                            "invoke-static { v$info }, $VERSION_CODE;->getLong(Landroid/content/pm/PackageInfo;)J",
                        )
                    }
                }
            }
        }
    }
}

private fun Instruction.readsInt() = opcode == Opcode.IGET &&
    (this as ReferenceInstruction).reference.toString() == "Landroid/content/pm/PackageInfo;->versionCode:I"

private fun Instruction.readsLong() = opcode == Opcode.INVOKE_VIRTUAL &&
    (this as ReferenceInstruction).reference.toString() == "Landroid/content/pm/PackageInfo;->getLongVersionCode()J"
