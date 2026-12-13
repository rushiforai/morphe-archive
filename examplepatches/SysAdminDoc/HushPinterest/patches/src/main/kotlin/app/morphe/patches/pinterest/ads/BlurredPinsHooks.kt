/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.isAppClass
import app.morphe.patches.pinterest.misc.extension.requireLocals
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.util.ControlFlow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val BLURRED_PINS = "$EXTENSION_PACKAGE/ads/BlurredPins;"
internal const val BLURRED_DRAW_HOOK = "$BLURRED_PINS->draw(Ljava/lang/Object;Landroid/graphics/Canvas;)Z"
internal const val BLURRED_TOUCH_HOOK = "$BLURRED_PINS->touch(Ljava/lang/Object;Landroid/view/MotionEvent;)Z"
internal const val BLURRED_CLICK_HOOK = "$BLURRED_PINS->click(Ljava/lang/Object;)Z"

/** A pin grid cell that draws its pin itself: the getter for that pin, and its own draw, touch and click. */
internal class BlurCell(val pin: Method, val draw: Method, val touch: Method, val click: Method)

/**
 * The pin grid cells a blurred pin is drawn in: a public class declaring `getPin()`, answering a pin
 * model, and its own `markImpressionStart()`, the same as [seenCellsOrNull] reads, that also declares
 * public `onDraw(Canvas)`, `dispatchTouchEvent(MotionEvent)` and `performClick()`. Those are View's
 * names, so R8 keeps them. In 14.46.0 that's `d2y`; its wrapper `h4y` draws nothing itself and hands
 * its click to the cell. Throws when the build has none, or when a branch lands on the first
 * instruction of one of those methods, where the hooks go in front.
 */
internal fun BytecodePatchContext.blurCells(): List<BlurCell> {
    val cells = mutableListOf<BlurCell>()
    classDefForEach { owner ->
        if (owner.type.startsWith("Lapp/hushpinterest/") || !AccessFlags.PUBLIC.isSet(owner.accessFlags) ||
            AccessFlags.INTERFACE.isSet(owner.accessFlags)) return@classDefForEach
        val pin = owner.own("getPin") { isAppClass(it.returnType) } ?: return@classDefForEach
        owner.own("markImpressionStart") { it.returnType != "Ljava/lang/Object;" } ?: return@classDefForEach
        val draw = owner.own("onDraw", "Landroid/graphics/Canvas;") { it.returnType == "V" } ?: return@classDefForEach
        val touch = owner.own("dispatchTouchEvent", "Landroid/view/MotionEvent;") { it.returnType == "Z" }
            ?: return@classDefForEach
        val click = owner.own("performClick") { it.returnType == "Z" } ?: return@classDefForEach
        cells += BlurCell(pin, draw, touch, click)
    }
    if (cells.isEmpty()) throw PatchException("no pin grid cell draws its pin and takes its own touches and clicks")
    requireStub(BLURRED_PINS, "pinOf")
    requireStub(BLURRED_PINS, "drawPin")
    for (cell in cells) {
        for (method in listOf(cell.draw, cell.touch, cell.click)) {
            val flow = try {
                ControlFlow.of(method)
            } catch (e: IllegalArgumentException) {
                throw PatchException("${method.definingClass}->${method.name} can't be read: ${e.message}")
            }
            if (flow.normal.any { 0 in it } || flow.exceptional.any { 0 in it }) {
                throw PatchException("a branch lands on the first instruction of ${method.definingClass}->${method.name}")
            }
            mutable(method).requireLocals("Blurred pins", 1)
        }
    }
    // By class, so the stubs read the same way every time this build is patched.
    return cells.sortedBy { it.pin.definingClass }
}

private fun ClassDef.own(name: String, vararg parameters: String, returns: (Method) -> Boolean): Method? =
    methods.singleOrNull { method ->
        method.name == name && method.implementation != null && AccessFlags.PUBLIC.isSet(method.accessFlags) &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
            method.parameterTypes.map(CharSequence::toString) == parameters.toList() && returns(method)
    }

/**
 * Has each cell ask the extension first thing as it draws, is touched and is clicked, and writes the
 * stubs that read the pin off whichever cell it is and run that cell's own drawing. A true answer
 * skips the rest: the draw was done blurred, or the touch or click went to showing the pin. Asking
 * again adds no second hook.
 */
internal fun BytecodePatchContext.installBlurCells(cells: List<BlurCell>) {
    writeStub(BLURRED_PINS, "pinOf", 2, buildString {
        cells.forEachIndexed { at, cell ->
            appendLine("instance-of v0, p0, ${cell.pin.definingClass}")
            appendLine("if-eqz v0, :hush_other_cell_$at")
            appendLine("check-cast p0, ${cell.pin.definingClass}")
            appendLine("invoke-virtual { p0 }, ${cell.pin}")
            appendLine("move-result-object v0")
            appendLine("return-object v0")
            appendLine(":hush_other_cell_$at")
        }
        appendLine("const/4 v0, 0x0")
        append("return-object v0")
    })
    writeStub(BLURRED_PINS, "drawPin", 3, buildString {
        cells.forEachIndexed { at, cell ->
            appendLine("instance-of v0, p0, ${cell.draw.definingClass}")
            appendLine("if-eqz v0, :hush_other_cell_$at")
            appendLine("check-cast p0, ${cell.draw.definingClass}")
            appendLine("invoke-virtual { p0, p1 }, ${cell.draw}")
            appendLine("return-void")
            appendLine(":hush_other_cell_$at")
        }
        append("return-void")
    })
    for (cell in cells) {
        hookFirst(cell.draw, "hush_cell_draw", """
            invoke-static/range { p0 .. p1 }, $BLURRED_DRAW_HOOK
            move-result v0
            if-eqz v0, :hush_cell_draw
            return-void
        """)
        hookFirst(cell.touch, "hush_cell_touch", """
            invoke-static/range { p0 .. p1 }, $BLURRED_TOUCH_HOOK
            move-result v0
            if-eqz v0, :hush_cell_touch
            const/4 v0, 0x1
            return v0
        """)
        hookFirst(cell.click, "hush_cell_click", """
            invoke-static/range { p0 .. p0 }, $BLURRED_CLICK_HOOK
            move-result v0
            if-eqz v0, :hush_cell_click
            const/4 v0, 0x1
            return v0
        """)
    }
}

private fun BytecodePatchContext.hookFirst(target: Method, label: String, smali: String) {
    val method = mutable(target)
    if (method.calls().any { it.definingClass == BLURRED_PINS }) return
    method.addInstructionsWithLabels(0, smali.trimIndent(), ExternalLabel(label, method.getInstruction(0)))
}
