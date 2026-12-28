/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7136
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.player.buttons

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.util.Utils.printWarn
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GLASS = "Lapp/morphe/extension/youtube/patches/GlassPlayerControlsPatch;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val PATH_ARGS = "Landroid/graphics/Path;Landroid/graphics/Paint;"
private const val RECT_ARGS = "FFFFLandroid/graphics/Paint;"
private const val DRAW_PATH = "$CANVAS->drawPath($PATH_ARGS)V"

private object HeatmapDrawFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/player/features/markers/HeatMarkerView;",
    name = "onDraw",
    returnType = "V",
    parameters = listOf(CANVAS),
    filters = listOf(
        methodCall(smali = DRAW_PATH),
        methodCall(smali = "$CANVAS->drawRect($RECT_ARGS)V"),
    ),
)

context(_: BytecodePatchContext)
internal fun hookGlassHeatmap() {
    val match = HeatmapDrawFingerprint.matchOrNull()
    if (match == null) {
        printWarn("Glass player controls: no matching seek heatmap; keeping its stock appearance.")
        return
    }

    // Some styles delegate the individual chapters to another method of HeatMarkerView.
    val shape = "$GLASS->drawHeatmapShape($CANVAS$PATH_ARGS)V"
    match.classDef.methods.forEach { method ->
        method.findInstructionIndicesReversed {
            (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    getReference<MethodReference>()?.toString() == DRAW_PATH
        }.forEach { index ->
            val draw = method.getInstruction(index)
            val call = if (draw is RegisterRangeInstruction) {
                val first = draw.startRegister
                "invoke-static/range {v$first .. v${first + 2}}, $shape"
            } else {
                draw as FiveRegisterInstruction
                "invoke-static {v${draw.registerC}, v${draw.registerD}, v${draw.registerE}}, $shape"
            }
            method.replaceInstruction(index, call)
        }
    }

    val base = match.instructionMatches.last().index
    val first = match.method.getInstruction<RegisterRangeInstruction>(base).startRegister
    match.method.replaceInstruction(
        base,
        "invoke-static/range {v$first .. v${first + 5}}, $GLASS->drawHeatmapBase($CANVAS$RECT_ARGS)V",
    )
    match.method.addInstruction(0, "invoke-static/range {p0 .. p0}, $GLASS->onDrawHeatmap(Landroid/view/View;)V")
}
