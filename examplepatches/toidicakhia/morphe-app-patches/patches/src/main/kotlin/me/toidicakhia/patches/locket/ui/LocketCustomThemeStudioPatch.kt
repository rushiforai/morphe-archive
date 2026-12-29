/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
// A native editor and a deliberately narrow, opt-in Compose/native-window color scope.

package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.ui.COMPOSE_COLOR_FACTORY_REF
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.findDeadLowLocalRegister
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val THEME_STUDIO =
    "Lme/toidicakhia/extension/locket/theme/LocketThemeStudio;"

private const val OLED_DARKEN_REF =
    "Lme/toidicakhia/extension/locket/ui/LocketOledTheme;->darken(J)J"

/** These exact 32-bit ARGB literals are also asserted by the extension JVM tests. */
private val SUPPORTED_COMPOSE_TOKENS = setOf(
    0xff171717L, // Stock dark background.
    0xff060505L, // Existing verified OLED background variant.
    0xff242326L, // Stock surface.
    0xff242424L, // Existing verified OLED surface variant.
    0xffe0e0e0L, // Secondary text only; white is deliberately not globally remapped.
    0xffffb800L, // Amber accent.
    0xffffed87L, // Pale yellow secondary/CTA button.
)

@Suppress("unused")
val locketCustomThemeStudioPatch = bytecodePatch(
    name = "Custom Theme Studio",
    description = "Native palette editor with saved palettes, native window gradients/fades and " +
        "selected Compose colors. Not whole-app/server theming. Opt in from Theme Studio; " +
        "recomposition/restart may be needed. Other stock native controls stay original.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            // Identical range-form call convention as the existing activity-hook factory.
            // The helper initializes preferences and captures original window/bar colors for OFF.
            addInstruction(
                1,
                "invoke-static/range {p0 .. p0}, $THEME_STUDIO->" +
                    "applyTo(Landroid/app/Activity;)V",
            )
        }
        LocketMainActivityOnResumeFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {}, $THEME_STUDIO->refreshMainActivity()V",
            )
        }

        var hookCount = 0
        classDefForEach { classDef ->
            if (!isEligibleOledClass(classDef.type)) return@classDefForEach
            val themedMethods = classDef.methods.mapNotNull { method ->
                val implementation = method.implementation ?: return@mapNotNull null
                val instructions = implementation.instructions.toList()
                val indices = findCustomThemeColorLiteralIndices(classDef.type, instructions)
                if (indices.isEmpty()) null else Triple(method, instructions, indices)
            }
            if (themedMethods.isEmpty()) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef)
            for ((originalMethod, originalInstructions, indices) in themedMethods) {
                val method = mutableClass.methods.firstOrNull {
                    it.name == originalMethod.name &&
                        it.parameterTypes == originalMethod.parameterTypes &&
                        it.returnType == originalMethod.returnType
                } ?: throw PatchException("Theme Studio lost a mutable Compose method.")
                for (index in indices.sortedDescending()) {
                    val valueRegister = (originalInstructions[index] as? OneRegisterInstruction)?.registerA
                        ?: throw PatchException("Theme Studio color literal has no register.")
                    val oledFactory = findOledColorFactory(originalInstructions, index, valueRegister)
                    if (oledFactory >= 0) {
                        // Preserve the original literal as input and reuse its existing result slot.
                        // The old OLED darken call remains byte-for-byte in effect when Studio is off.
                        method.replaceInstruction(index + 1,
                            "invoke-static/range {v$valueRegister .. v${valueRegister + 1}}, " +
                                "$THEME_STUDIO->resolveComposeAfterOled(J)J")
                    } else {
                        // findCustomThemeColorLiteralIndices proves the next factory call consumes
                        // this register pair. No additional scratch register or allocation is needed.
                        method.addInstructions(index + 1, """
                            invoke-static/range {v$valueRegister .. v${valueRegister + 1}}, $THEME_STUDIO->resolveComposeColor(J)J
                            move-result-wide v$valueRegister
                        """.trimIndent())
                    }
                    hookCount++
                }
            }
        }
        if (hookCount == 0) {
            throw PatchException(
                "No exact supported Compose color call sites found for Theme Studio. " +
                    "Declining unsupported bytecode instead of emitting a no-op color patch.",
            )
        }
    }
}

private fun findOledColorFactory(
    instructions: List<Instruction>,
    literalIndex: Int,
    originalRegister: Int,
): Int {
    val oled = instructions.getOrNull(literalIndex + 1) ?: return -1
    if ((oled as? ReferenceInstruction)?.reference?.toString() != OLED_DARKEN_REF) return -1
    val move = instructions.getOrNull(literalIndex + 2) as? OneRegisterInstruction ?: return -1
    if (move.opcode != Opcode.MOVE_RESULT_WIDE || move.registerA != originalRegister) return -1
    val factoryIndex = literalIndex + 3
    val factory = instructions.getOrNull(factoryIndex) ?: return -1
    if ((factory as? ReferenceInstruction)?.reference?.toString() != COMPOSE_COLOR_FACTORY_REF) {
        return -1
    }
    return try {
        if (extractArgRegister(factory, 0, "OLED Compose color") == originalRegister) {
            factoryIndex
        } else -1
    } catch (_: PatchException) {
        -1
    }
}

internal fun findCustomThemeColorLiteralIndices(
    classType: String,
    instructions: List<Instruction>,
): List<Int> = instructions.withIndex().mapNotNull { (index, instruction) ->
    if (!isEligibleOledClass(classType)) return@mapNotNull null
    if (instruction.opcode != Opcode.CONST_WIDE) return@mapNotNull null
    val literal = (instruction as? WideLiteralInstruction)?.wideLiteral ?: return@mapNotNull null
    if (literal !in 0x00000000L..0xffffffffL) return@mapNotNull null
    // A literal followed by the actual Compose Color factory proves both its data-flow target and
    // instruction width. No const-wide/16 rewriting or guessed R8 UI method is involved.
    val colorInstruction = instruction as? OneRegisterInstruction ?: return@mapNotNull null
    val wrappedFactory = findOledColorFactory(instructions, index, colorInstruction.registerA)
    val factory = if (wrappedFactory >= 0) instructions[wrappedFactory]
        else instructions.getOrNull(index + 1) ?: return@mapNotNull null
    val factoryArgument = try {
        extractArgRegister(factory, 0, "Theme Studio Compose color factory")
    } catch (_: PatchException) {
        return@mapNotNull null
    }
    if (factoryArgument != colorInstruction.registerA) return@mapNotNull null
    if ((literal and 0xffffffffL) in SUPPORTED_COMPOSE_TOKENS) index else null
}
