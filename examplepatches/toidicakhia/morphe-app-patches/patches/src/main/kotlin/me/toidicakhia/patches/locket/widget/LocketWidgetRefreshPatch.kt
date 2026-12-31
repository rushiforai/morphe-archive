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
// Widget refresh interval.

package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketWidgetAlarmScheduleFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

private const val STOCK_INTERVAL_MS = 0x75300

// Receives the repeating refresh alarm.
private object WidgetRefreshReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/WidgetRefreshReceiver;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
)

@Suppress("unused")
val locketWidgetRefreshPatch = patch(
    name = "Widget refresh interval",
    description = "Changes how often the home-screen widget polls for new Lockets. " +
        "Choose the interval in Locket Extra. Applies after restart.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markWidgetRefreshPatchApplied()V")
        }

        val method = LocketWidgetAlarmScheduleFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Widget alarm scheduler has no mutable implementation.")
        val body = method.instructions.toList()
        val sites = body.indices.filter { index ->
            val instruction = body[index]
            instruction is BuilderInstruction31i &&
                instruction.opcode == Opcode.CONST_WIDE_32 &&
                instruction.wideLiteral == STOCK_INTERVAL_MS.toLong()
        }
        // 🐉 widget-refresh-patch-66b1e9
        if (sites.size != 3) {
            throw PatchException(
                "Expected 3 widget alarm interval literals, found ${sites.size}.",
            )
        }
        val intervalReference = ImmutableMethodReference(SETTINGS, "getWidgetRefreshIntervalMs", emptyList(), "J")

        for (index in sites.sortedDescending()) {
            val register = (body[index] as OneRegisterInstruction).registerA
            implementation.addInstruction(
                index + 1,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                    intervalReference,
                ),
            )
            implementation.addInstruction(index + 2, BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, register))
        }

        WidgetRefreshReceiverFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, Lme/toidicakhia/extension/locket/widget/LocketWidgetPause;->skipsRefresh(Landroid/content/Context;Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :refresh
                return-void
                :refresh
                nop
            """.trimIndent(),
        )
    }
}
