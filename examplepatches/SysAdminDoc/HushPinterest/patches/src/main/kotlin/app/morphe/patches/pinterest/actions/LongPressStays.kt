/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.actions

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.parameterRegister
import app.morphe.patches.pinterest.misc.extension.requireParameterIntact
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val LONG_PRESS_STAYS_HOOK = "$LONG_PRESS->menuTouch(Ljava/lang/Object;Landroid/view/MotionEvent;)I"

/** The round menu's own pick of a button and its close, which a menu kept open uses (#48). */
internal val STAYS_STUBS = listOf("menuChoice", "closeMenu")

private const val STAYS = "Long-press download"
private const val ON_TOUCH = "(Landroid/view/View;Landroid/view/MotionEvent;)Z"

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
private fun Method.parameterList() = parameterTypes.map(CharSequence::toString)
private fun Method.signature() = "$definingClass->$name(${parameterList().joinToString("")})$returnType"
private fun Instruction.calls(method: Method) =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == method.signature()

/**
 * Where Keep the long-press menu open (#48) goes in.
 *
 * @property touch the onTouch the menu hands every touch to while it's open. Pinterest shares that
 *           listener class among several views through a switch, so the menu's case is the one place
 *           it casts to the menu.
 * @property castAt that cast. The hook goes right after it, ahead of the menu's press and release handling.
 * @property menu the register the cast leaves the menu in
 * @property scratch a local nothing reads after the cast before writing it
 * @property choose the menu's pick of the button a release at (x, y) chooses, which its release handler clicks
 * @property close the menu's close, animated or at once, the one its detach handler calls
 */
internal class LongPressStays(
    val touch: Method,
    val castAt: Int,
    val menu: Int,
    val scratch: Int,
    val choose: Method,
    val close: Method,
)

/**
 * The round menu's touch handling, found by shape, or null where the shape differs. A build without it
 * gets no hook and no switch, and the rest of Long-press download goes in as before.
 */
internal fun BytecodePatchContext.longPressStays(): LongPressStays? {
    val menu = classDefByOrNull(CONTEXT_MENU) ?: return null
    fun instance(method: Method) = !AccessFlags.STATIC.isSet(method.accessFlags) &&
        AccessFlags.PUBLIC.isSet(method.accessFlags) && method.implementation != null
    val close = menu.methods.singleOrNull { instance(it) && it.returnType == "V" && it.parameterList() == listOf("Z") } ?: return null
    val detach = menu.methods.singleOrNull { it.name == "onDetachedFromWindow" && it.parameterTypes.isEmpty() } ?: return null
    if (detach.code().none { it.calls(close) }) return null
    val choose = menu.methods.singleOrNull {
        instance(it) && it.returnType == CONTEXT_MENU_ITEM && it.parameterList() == listOf("I", "I")
    } ?: return null
    // The menu's intercept hands an open menu's touches to the same listener it set on itself.
    val intercept = menu.methods.singleOrNull {
        it.name == "onInterceptTouchEvent" && it.parameterList() == listOf("Landroid/view/MotionEvent;")
    } ?: return null
    val listener = intercept.code().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.name == "onTouch" && "(${it.parameterTypes.joinToString("")})${it.returnType}" == ON_TOUCH }
        .map { it.definingClass }.distinct().singleOrNull() ?: return null
    val touch = classDefByOrNull(listener)?.methods?.singleOrNull {
        it.name == "onTouch" && "(${it.parameterList().joinToString("")})${it.returnType}" == ON_TOUCH && it.implementation != null
    } ?: return null
    val body = touch.code()
    val castAt = body.indices.filter {
        body[it].opcode == Opcode.CHECK_CAST && ((body[it] as ReferenceInstruction).reference as? TypeReference)?.type == CONTEXT_MENU
    }.singleOrNull() ?: return null
    if (body.none { it.calls(choose) } || body.none { it.calls(close) }) return null
    val register = (body[castAt] as OneRegisterInstruction).registerA
    if (register > 15 || castAt + 1 >= body.size) return null
    // Only the cast leads to the instruction after it, so the hook runs for the menu's case alone.
    val flow = ControlFlow.of(touch)
    val into = flow.instructions.indices.filter { castAt + 1 in flow.normal[it] || castAt + 1 in flow.exceptional[it] }
    if (into != listOf(castAt)) return null
    return try {
        touch.requireParameterIntact(STAYS, 1, listOf(castAt + 1))
        val scratch = touch.freeLocalsAt(STAYS, castAt + 1, 1, reads = listOf(register)).single()
        LongPressStays(touch, castAt, register, scratch, choose, close)
    } catch (_: PatchException) {
        null
    }
}

/**
 * The stubs, and the hook after the menu's cast: when the extension answers 1 it took the touch and
 * the listener returns true, the touch handled. On 0 Pinterest's own handling runs as it always did.
 */
internal fun BytecodePatchContext.applyLongPressStays(found: LongPressStays) {
    writeStub(LONG_PRESS, "menuChoice", 4, """
        check-cast p0, $CONTEXT_MENU
        invoke-virtual { p0, p1, p2 }, ${found.choose.signature()}
        move-result-object v0
        return-object v0
    """)
    writeStub(LONG_PRESS, "closeMenu", 2, """
        check-cast p0, $CONTEXT_MENU
        invoke-virtual { p0, p1 }, ${found.close.signature()}
        return-void
    """)
    val touch = mutable(found.touch)
    val stock = touch.getInstruction(found.castAt + 1)
    val scratch = "v${found.scratch}"
    touch.addInstructionsAtControlFlowLabel(found.castAt + 1, """
        move-object/from16 $scratch, ${found.touch.parameterRegister(1)}
        invoke-static { v${found.menu}, $scratch }, $LONG_PRESS_STAYS_HOOK
        move-result $scratch
        if-eqz $scratch, :hush_stock
        const/4 $scratch, 0x1
        return $scratch
    """, ExternalLabel("hush_stock", stock))
}
