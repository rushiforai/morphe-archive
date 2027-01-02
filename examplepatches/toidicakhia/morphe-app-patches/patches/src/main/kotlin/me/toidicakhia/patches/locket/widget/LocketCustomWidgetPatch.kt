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
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketWidgetRenderFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.referenceStringAt

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val CUSTOM_WIDGET = "Lme/toidicakhia/extension/locket/widget/LocketCustomWidget;"
private const val WIDGET_TIMESTAMP = "Lme/toidicakhia/extension/locket/widget/LocketWidgetTimestamp;"
private const val WIDGET_SIZE_RENDERER =
    "Lkug;->k(Lkug;ILptg;Lctg;Landroid/app/PendingIntent;Landroid/util/SizeF;)Landroid/widget/RemoteViews;"

@Suppress("unused")
val locketCustomWidgetPatch = patch(
    name = "Custom home screen widget",
    description = "Hides captions, sender avatar, badges/streak, or decorative frames on the " +
        "home-screen widget. Locket Extra also offers timestamp visibility and formatting, frosted privacy blur, and scheduled photo dimming.",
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
        patchWidgetOverlaySize(sizeRenderer)
        patchWidgetTimestamp(sizeRenderer)
    }
}

internal fun patchWidgetOverlaySize(method: MutableMethod) {
    val instructions = method.instructions.toList()
    fun findCall(reference: String, vararg registers: Int): Int = instructions.indices.singleOrNull { index ->
        val call = instructions[index] as? FiveRegisterInstruction
        call?.registerCount == registers.size &&
            (call as? ReferenceInstruction)?.reference?.toString() == reference &&
            listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
                .take(registers.size) == registers.toList()
    } ?: throw PatchException("Expected one widget overlay call to $reference")

    // The avatar RectF is reused for the bitmap, initials and outline. Adjust it inside its saved clip.
    val avatar = findCall("Landroid/graphics/Path;->addOval(Landroid/graphics/RectF;Landroid/graphics/Path\$Direction;)V", 8, 1, 3)
    val caption = findCall("Lkug;->a(Landroid/graphics/Canvas;Liwg;Landroid/graphics/RectF;Lctg;)V", 0, 1, 11, 2, 10)
    if (avatar >= caption) throw PatchException("Expected avatar before widget caption")
    method.addInstruction(caption + 1, "invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V")
    method.addInstruction(caption, "invoke-static {v1, v2}, $CUSTOM_WIDGET->layoutCaption(Landroid/graphics/Canvas;Landroid/graphics/RectF;)V")
    method.addInstruction(avatar, "invoke-static {v6, v1}, $CUSTOM_WIDGET->layoutAvatar(Landroid/graphics/Canvas;Landroid/graphics/RectF;)V")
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

    fun badgeBackground(resource: Int, tint: Int): Int = (0 until image).singleOrNull { index ->
        val call = instructions[index] as? FiveRegisterInstruction
        call?.opcode == Opcode.INVOKE_VIRTUAL && call.registerCount == 5 &&
            call.registerC == 0 && call.registerD == 1 && call.registerE == resource &&
            call.registerF == 5 && call.registerG == tint && instructions.referenceStringAt(index) ==
            "Lkug;->c(Landroid/graphics/Canvas;ILandroid/graphics/RectF;Ljava/lang/Integer;)V"
    } ?: throw PatchException("Expected one stock widget badge background for v$resource/v$tint")
    val count = badgeBackground(6, 4)
    val streak = badgeBackground(7, 13)
    val gradient = instructions.indices.singleOrNull { index ->
        val call = instructions[index] as? RegisterRangeInstruction
        index < count && call?.opcode == Opcode.INVOKE_DIRECT_RANGE && call.startRegister == 53 &&
            call.registerCount == 8 && instructions.referenceStringAt(index) ==
            "Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader\$TileMode;)V"
    } ?: throw PatchException("Expected stock gradient scratch registers in widget renderer")
    if (count >= streak) throw PatchException("Expected count before streak in widget renderer")

    // Stock reuses p5 (SizeF) for its initials layout. Move that temporary to the dead v64 slot.
    val sizeScratch = instructions.indices.mapNotNull { index ->
        val move = instructions[index] as? TwoRegisterInstruction ?: return@mapNotNull null
        if (move.opcode == Opcode.MOVE_OBJECT_FROM16 && (move.registerA == 66 || move.registerB == 66)) index to move
        else null
    }
    if (method.implementation?.registerCount != 67 || sizeScratch.size != 5 || sizeScratch.any { it.first >= image }) {
        throw PatchException("Unexpected widget SizeF register layout")
    }
    for ((index, move) in sizeScratch) {
        val dest = if (move.registerA == 66) 64 else move.registerA
        val src = if (move.registerB == 66) 64 else move.registerB
        method.replaceInstruction(index, "move-object/from16 v$dest, v$src")
    }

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
        move-object/from16 v4, p0
        iget-object v4, v4, Lkug;->b:Lcef;
        invoke-virtual {v4}, Lcef;->getValue()Ljava/lang/Object;
        move-result-object v4
        check-cast v4, Landroid/graphics/Typeface;
        move-object/from16 v54, v3
        move-object/from16 v55, v12
        move-object/from16 v56, v2
        move-object/from16 v57, v4
        move-object/from16 v58, p5
        invoke-static/range {v54 .. v60}, $WIDGET_TIMESTAMP->draw(Landroid/content/Context;Landroid/graphics/Bitmap;Ljava/lang/Long;Landroid/graphics/Typeface;Landroid/util/SizeF;Landroid/graphics/RectF;Landroid/graphics/RectF;)Ljava/lang/String;
        move-result-object v5
        :timestamp_done
        nop
    """.trimIndent())
    // Each background falls through with its original RectF; skipped draws leave null bounds.
    method.addInstruction(streak + 1, "move-object/from16 v60, v5")
    method.addInstruction(count + 1, "move-object/from16 v59, v5")
    // Some render paths bypass the gradient, which uses both registers as scratch.
    val clearBounds = "const/16 v59, 0x0\nconst/16 v60, 0x0"
    method.addInstructions(gradient + 1, clearBounds)
    method.addInstructions(0, clearBounds)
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
