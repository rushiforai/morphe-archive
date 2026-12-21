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
// Unlimited captions.

package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import me.toidicakhia.patches.locket.LocketCaptionInputFilterFingerprint
import me.toidicakhia.patches.locket.LocketCaptionLimitValidatorFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val STOCK_CHAR_LIMIT = 200
private const val RAISED_CHAR_LIMIT = 1000
private const val STOCK_LINE_LIMIT = 4
private const val RAISED_LINE_LIMIT = 100

@Suppress("unused")
val locketUnlimitedCaptionsPatch = bytecodePatch(
    name = "Unlimited captions",
    description = "Raises the Moment caption character limit from 200 to 1000 and the " +
        "multi-line limit from 4 to 100 lines.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)

    execute {
        val validator = LocketCaptionLimitValidatorFingerprint.matchSingle().method
        val validatorImplementation = validator.implementation
            ?: throw PatchException("Caption validator has no mutable implementation.")
        val validatorBody = validatorImplementation.instructions.toList()

        val charLimitSites = validatorBody.indices.filter { index ->
            val opcode = validatorBody[index].opcode
            (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST) &&
                (validatorBody[index] as? NarrowLiteralInstruction)?.narrowLiteral == STOCK_CHAR_LIMIT
        }
        if (charLimitSites.size != 1) {
            throw PatchException(
                "Expected 1 caption character limit in q6a.a, found ${charLimitSites.size}.",
            )
        }
        val charLimitIndex = charLimitSites.single()
        val charLimitRegister =
            (validatorBody[charLimitIndex] as OneRegisterInstruction).registerA
        validatorImplementation.replaceInstruction(charLimitIndex,
            BuilderInstruction21s(Opcode.CONST_16, charLimitRegister, RAISED_CHAR_LIMIT))

        val lineLimitSites = validatorBody.indices.filter { index ->
            validatorBody[index].opcode == Opcode.CONST_4 &&
                (validatorBody[index] as? NarrowLiteralInstruction)?.narrowLiteral == STOCK_LINE_LIMIT
        }
        // 🐉 unlimited-captions-patch-679360
        if (lineLimitSites.size != 1) {
            throw PatchException(
                "Expected 1 caption line limit in q6a.a, found ${lineLimitSites.size}.",
            )
        }
        val lineLimitRegister =
            (validatorBody[lineLimitSites.single()] as OneRegisterInstruction).registerA
        val moveSites = validatorBody.indices.filter { index ->
            val instruction = validatorBody[index] as? BuilderInstruction12x
            instruction != null && instruction.opcode == Opcode.MOVE && instruction.registerB == lineLimitRegister
        }
        if (moveSites.size != 2) {
            throw PatchException(
                "Expected 2 caption line-limit copies in q6a.a, found ${moveSites.size}.",
            )
        }
        for (index in moveSites) {
            val destination = (validatorBody[index] as BuilderInstruction12x).registerA
            validatorImplementation.replaceInstruction(index,
                BuilderInstruction21s(Opcode.CONST_16, destination, RAISED_LINE_LIMIT))
        }

        val filter = LocketCaptionInputFilterFingerprint.matchSingle().method
        val filterImplementation = filter.implementation
            ?: throw PatchException("Caption input filter has no mutable implementation.")
        val filterBody = filterImplementation.instructions.toList()

        val filterSites = filterBody.indices.filter { index ->
            val opcode = filterBody[index].opcode
            (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST) &&
                (filterBody[index] as? NarrowLiteralInstruction)?.narrowLiteral == STOCK_CHAR_LIMIT
        }
        if (filterSites.size != 1) {
            throw PatchException(
                "Expected 1 caption input cap in uqa.invoke, found ${filterSites.size}.",
            )
        }
        val filterIndex = filterSites.single()
        val filterRegister = (filterBody[filterIndex] as OneRegisterInstruction).registerA
        filterImplementation.replaceInstruction(filterIndex,
            BuilderInstruction21s(Opcode.CONST_16, filterRegister, RAISED_CHAR_LIMIT))
    }
}
