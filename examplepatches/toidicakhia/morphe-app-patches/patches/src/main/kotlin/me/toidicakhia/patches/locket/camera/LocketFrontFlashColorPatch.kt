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
// Color of the front camera screen flash.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val FLASH_COLOR = "Lme/toidicakhia/extension/locket/camera/LocketFrontFlashColor;"

@Suppress("unused")
val locketFrontFlashColorPatch = patch(
    name = "Front flash color",
    description = "Lets you choose the color of the screen light used as flash by the front camera. " +
        "Off by default, which keeps Locket's white.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstructions(
            1, "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markFrontFlashColorPatchApplied()V",
        )
        LocketFrontFlashOverlayFingerprint.matchSingle().method.recolorFlashOverlay()
    }
}

/** The overlay has one colour: opaque white, turned into a packed Compose colour, then faded. */
internal fun MutableMethod.recolorFlashOverlay() {
    val insns = instructions.toList()
    val result = insns.indices.singleOrNull { index ->
        insns[index].opcode == Opcode.MOVE_RESULT_WIDE &&
            (insns.getOrNull(index - 1) as? ReferenceInstruction)?.reference?.toString() == "Lzs2;->d(J)J" &&
            (insns.getOrNull(index - 2) as? WideLiteralInstruction)?.wideLiteral == 0xffffffffL
    } ?: throw PatchException("Front flash overlay color not found.")
    val color = (insns[result] as OneRegisterInstruction).registerA
    addInstructions(
        result + 1,
        """
            invoke-static/range {v$color .. v${color + 1}}, $FLASH_COLOR->overlay(J)J
            move-result-wide v$color
        """,
    )
}
