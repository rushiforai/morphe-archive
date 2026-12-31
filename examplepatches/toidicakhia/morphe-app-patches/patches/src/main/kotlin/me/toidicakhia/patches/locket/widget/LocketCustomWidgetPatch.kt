/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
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
// Custom home screen widget.

package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketWidgetRenderFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val CUSTOM_WIDGET = "Lme/toidicakhia/extension/locket/widget/LocketCustomWidget;"
private const val WIDGET_TIMESTAMP = "Lme/toidicakhia/extension/locket/widget/LocketWidgetTimestamp;"
private const val WIDGET_SIZE_RENDERER =
    "Lkug;->k(Lkug;ILptg;Lctg;Landroid/app/PendingIntent;Landroid/util/SizeF;)Landroid/widget/RemoteViews;"

@Suppress("unused")
val locketCustomWidgetPatch = patch(
    name = "Custom home screen widget",
    description = "Hides captions, sender avatar, badges/streak, or decorative frames on the " +
        "home-screen widget. Locket Extra also offers timestamp formatting, frosted privacy blur, and scheduled photo dimming.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markCustomWidgetPatchApplied()V")
        }

        patchWidgetRenderMethod(LocketWidgetRenderFingerprint.matchSingle().method)
        val sizeRenderer = mutableClassDefBy("Lkug;").methods.singleOrNull { it.toString() == WIDGET_SIZE_RENDERER }
            ?: throw PatchException("Expected Locket's per-size widget renderer")
        patchWidgetTimestamp(sizeRenderer)
    }
}

internal fun patchWidgetTimestamp(method: MutableMethod) {
    val instructions = method.instructions.toList()
    fun findCall(reference: String, receiver: Int, id: Int, value: Int): Int =
        instructions.indices.singleOrNull { index ->
            val call = instructions[index] as? FiveRegisterInstruction
            call?.opcode == Opcode.INVOKE_VIRTUAL && call.registerCount == 3 &&
                call.registerC == receiver && call.registerD == id && call.registerE == value &&
                (call as? ReferenceInstruction)?.reference?.toString() == reference
        } ?: throw PatchException("Expected one widget renderer call to $reference")

    val image = findCall("Landroid/widget/RemoteViews;->setImageViewBitmap(ILandroid/graphics/Bitmap;)V", 1, 0, 12)
    val description = findCall("Landroid/widget/RemoteViews;->setContentDescription(ILjava/lang/CharSequence;)V", 1, 0, 6)
    if (description <= image) throw PatchException("Expected the widget image before its content description")

    // The native renderer no longer reads the bitmap register after publishing it.
    method.replaceInstruction(description, """
        invoke-static {v1, v0, v6, v12}, $WIDGET_TIMESTAMP->setContentDescription(Landroid/widget/RemoteViews;ILjava/lang/CharSequence;Ljava/lang/String;)V
    """.trimIndent())
    method.addInstruction(image + 1, "move-object v12, v5")
    // v11 is the post view model, v23 is signed-in state, and v22 is the optional Rewind title.
    // v2-v5 are available until the native content-description code assigns them.
    method.addInstructions(image, """
        const/4 v5, 0x0
        move/from16 v2, v23
        if-eqz v2, :timestamp_done
        move-object/from16 v2, v22
        if-nez v2, :timestamp_done
        if-eqz v11, :timestamp_done
        iget-object v2, v11, Liwg;->k:Ljava/lang/Long;
        move-object/from16 v3, v30
        invoke-static {v3, v12, v2}, $WIDGET_TIMESTAMP->draw(Landroid/content/Context;Landroid/graphics/Bitmap;Ljava/lang/Long;)Ljava/lang/String;
        move-result-object v5
        :timestamp_done
        nop
    """.trimIndent())
}

internal fun patchWidgetRenderMethod(renderMethod: MutableMethod) {
    requireLocalRegisters(renderMethod, 2, "widget renderer")

    renderMethod.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, Lkug;->a:Landroid/content/Context;
            move-object/from16 v1, p2
            invoke-static {v0, v1}, $CUSTOM_WIDGET->transformPresentation(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, Lptg;
            move-object/16 p2, v1
            move-object/from16 v1, p3
            invoke-static {v0, v1}, $CUSTOM_WIDGET->transformImages(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, Lctg;
            move-object/16 p3, v1
        """.trimIndent(),
    )
}
