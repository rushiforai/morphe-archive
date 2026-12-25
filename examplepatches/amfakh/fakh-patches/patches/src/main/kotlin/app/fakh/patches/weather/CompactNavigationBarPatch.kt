/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val landingPageInitializerFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/ui/stateless/landingpage/LandingPageKt;" &&
            method.name == "<clinit>"
    },
)

@Suppress("unused")
val compactNavigationBarPatch = patch(
    name = "Compact navigation bar",
    description = "Reduces the height and icon size of the navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Navigation bar")

    execute {
        val initializer = landingPageInitializerFingerprint.method
        for ((fieldName, size) in listOf("BOTTOM_BAR_HEIGHT" to 54f, "TAB_ICON_SIZE" to 22f)) {
            val instructions = initializer.implementation!!.instructions
            val index = instructions.indices.single {
                val instruction = instructions[it]
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.SPUT && field?.definingClass == initializer.definingClass &&
                    field.name == fieldName && field.type == "F"
            }
            val register = (instructions[index] as OneRegisterInstruction).registerA
            initializer.addInstructions(index, "const v$register, ${size.toRawBits()}")
        }
    }
}
