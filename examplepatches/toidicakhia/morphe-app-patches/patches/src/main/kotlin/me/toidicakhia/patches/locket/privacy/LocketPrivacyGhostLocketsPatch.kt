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
// Ghost mode for Lockets.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMarkMomentViewedFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketPrivacyGhostLocketsPatch = bytecodePatch(
    name = "Ghost mode for Lockets",
    description = "Stops Locket from reporting that you viewed a friend's Locket. " +
            "The sender will not see a new view. Off by default; enable it in Locket Extra. " +
            "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 privacy-ghost-lockets-269c43
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markGhostLocketsPatchApplied()V")
        }

        val method = LocketMarkMomentViewedFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val index = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "markMomentAsViewed"
        }
        if (index < 0) {
            throw PatchException("Could not locate the markMomentAsViewed callable load.")
        }

        val scratch = (body[index] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Viewed-receipt lambda has no body.")
        method.addInstructions(
            index,
            """
                invoke-static {}, $SETTINGS->isGhostLocketsActive()Z
                move-result v$scratch
                if-eqz v$scratch, :send
                sget-object v$scratch, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v$scratch
                :send
                nop
            """.trimIndent()
        )
    }
}
