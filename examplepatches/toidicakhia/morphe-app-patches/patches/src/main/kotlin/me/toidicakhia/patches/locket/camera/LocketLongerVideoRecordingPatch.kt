/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// M0.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private val videoDurationParserFingerprint = Fingerprint(
    definingClass = "Lmpg;",
    name = "m0",
    parameters = listOf("Lq85;", "Ljava/lang/String;", "J"),
    returnType = "J"
)

private val goldAccessBuilderFingerprint = Fingerprint(
    definingClass = "Lmpg;",
    name = "S",
    parameters = listOf("Lq85;", "Lzp6;"),
    returnType = "Lep6;"
)

private fun replaceWideConstant(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    from: Long,
    to: Long,
    label: String
): Int {
    val instructions = method.instructions
    var replaced = 0
    instructions.forEachIndexed { index, instruction ->
        val literal = when (instruction) {
            is WideLiteralInstruction -> instruction.wideLiteral
            is NarrowLiteralInstruction -> instruction.narrowLiteral.toLong()
            else -> null
        }
        val register = (instruction as? OneRegisterInstruction)?.registerA
        if (literal == from && register != null) {
            method.replaceInstruction(
                index,
                BuilderInstruction51l(Opcode.CONST_WIDE, register, to)
            )
            replaced++
        }
    }
    // 🐉 longer-video-recording-578991
    if (replaced == 0) {
        throw PatchException("Could not locate expected constant $from in $label.")
    }
    return replaced
}

@Suppress("unused")
val locketLongerVideoRecordingPatch = bytecodePatch(
    name = "Longer video recording",
    description = "Allows the configured video lengths (30 seconds standard, 60 seconds with Gold) on Locket 2.4.1 instead of capping recordings at 10 seconds.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)

    execute {
        val parserMethod = videoDurationParserFingerprint.matchSingle().method
        val boundCount = replaceWideConstant(
            parserMethod,
            from = 10001L,
            to = 60001L,
            label = "the video duration validator"
        )
        if (boundCount != 1) {
            throw PatchException("Expected 1 duration bound in the video duration validator, found $boundCount.")
        }

        val builderMethod = goldAccessBuilderFingerprint.matchSingle().method
        val goldDefaultCount = replaceWideConstant(
            builderMethod,
            from = 10000L,
            to = 60000L,
            label = "the gold video duration default"
        )
        if (goldDefaultCount != 1) {
            throw PatchException("Expected 1 gold duration default in the GoldAccess builder, found $goldDefaultCount.")
        }

        val goldModelClass = mutableClassDefBy("Lep6;")
        val constructor = goldModelClass.methods.firstOrNull { method ->
            method.name == "<init>" && method.parameterTypes.isEmpty()
        } ?: throw PatchException("Could not locate the no-argument GoldAccess constructor.")
        val ctorCount = replaceWideConstant(
            constructor,
            from = 10000L,
            to = 60000L,
            label = "the GoldAccess constructor gold default"
        )
        if (ctorCount != 1) {
            throw PatchException("Expected 1 gold duration default in the GoldAccess constructor, found $ctorCount.")
        }
    }
}
