/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6375
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.layout.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.youtube.utils.feedcards.ImagePaintUnitDrawFingerprint
import app.morphe.patches.youtube.utils.feedcards.nativeFeedCardPatch
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val PAINT_UNIT_PACKAGE =
    "Lcom/google/android/libraries/multiplatform/elements/paintunit"

private const val PAINT_UNIT_CLASS = "$PAINT_UNIT_PACKAGE/PaintUnit;"
private const val PAINT_UNIT_OWNER_CLASS = "$PAINT_UNIT_PACKAGE/PaintUnitOwner;"

/**
 * Draws the background color of a RenderNext node, such as the background of a card.
 */
internal object BackgroundPaintUnitDrawFingerprint : Fingerprint(
    interfaces = listOf(PAINT_UNIT_CLASS),
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "this",
            type = "Landroid/graphics/Paint;"
        ),
        // The paint unit of the borders reads its color after the paint.
        methodCall(
            smali = "Landroid/graphics/Paint;->setColor(I)V",
            location = MatchAfterImmediately()
        )
    ),
    custom = { _, classDef ->
        classDef.instanceFields.any { it.type == PAINT_UNIT_OWNER_CLASS }
    }
)

internal val nativeBackgroundPatch = bytecodePatch {
    dependsOn(nativeFeedCardPatch, versionCheckPatch)
    execute {
        if (!is_21_49_or_greater) return@execute
        // Modern Home adds a thumbnail-derived image over the background below the title.
        ImagePaintUnitDrawFingerprint.matchAll().forEach {
            require(it.method.implementation!!.registerCount >= 3)
            val hide = "$UTILS_PATH/NativeFeedCard;->hideBackdrop(Ljava/lang/Object;)Z"
            it.method.addInstructionsWithLabels(0, """
                invoke-static/range { p0 .. p0 }, $hide
                move-result v0
                if-eqz v0, :draw_image
                return-void
                :draw_image
                nop
            """)
        }
        BackgroundPaintUnitDrawFingerprint.let {
            val index = it.instructionMatches.last().index
            val color = it.method.getInstruction<FiveRegisterInstruction>(index).registerD
            it.method.addInstructions(index, """
                invoke-static/range { v$color .. v$color }, $UTILS_PATH/DrawableColorPatch;->getLithoColor(I)I
                move-result v$color
            """)
        }
    }
}
