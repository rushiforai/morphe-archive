/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22t
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Shapes seen on Zalo 26.12.02.r1 that the earlier matchers skipped without an error. */
class SilentAnchorTest {
    private val host = "Lcom/zing/zalo/comm/chathead/minichat/ui/container/HostFrameLayout;"

    private fun call(ref: ImmutableMethodReference) =
        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, ref)

    private fun toggle(vararg code: ImmutableInstruction) = ImmutableMethod(
        "Lx;", "K", listOf(ImmutableMethodParameter("Z", null, null)), "V", 1, null, null,
        ImmutableMethodImplementation(4, code.toList(), null, null),
    )

    @Test fun visibilityToggleAcceptsAViewTypedCallOnlyAfterAHostCast() {
        val hide = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0,
            ImmutableMethodReference("Landroid/view/View;", "setVisibility", listOf("I"), "V"))
        assertTrue(isOverlayVisibilityToggle(toggle(ImmutableInstruction21c(Opcode.CHECK_CAST, 0, ImmutableTypeReference(host)), hide)))
        assertFalse(isOverlayVisibilityToggle(toggle(hide)))
    }

    @Test fun visibilityOnlyRewritesTheHostReceiver() {
        val cast = ImmutableInstruction21c(Opcode.CHECK_CAST, 0, ImmutableTypeReference(host))
        fun hide(reg: Int) = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, reg, 1, 0, 0, 0,
            ImmutableMethodReference("Landroid/view/View;", "setVisibility", listOf("I"), "V"))
        assertEquals(listOf(1), overlayVisibilitySites(toggle(cast, hide(0), hide(2), hide(3))))
        assertFalse(isOverlayVisibilityToggle(toggle(cast, hide(2))))
        assertFalse(isOverlayVisibilityToggle(toggle(hide(0), cast)))
    }

    @Test fun onlyTheDisplayFormatterReadsThePeerUidAndCallsTheNameHelper() {
        val context = "Landroid/content/Context;"
        val string = "Ljava/lang/String;"
        val uid = ImmutableInstruction22c(Opcode.IGET_WIDE, 0, 2, ImmutableFieldReference("Lmodel;", "id", "J"))
        val format = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 2, 3, 0, 0, 0,
            ImmutableMethodReference("Lmodel;", "renamed", listOf(context, "I"), string))
        fun candidate(vararg instructions: ImmutableInstruction) = ImmutableMethod(
            "Lmodel;", "text", listOf(ImmutableMethodParameter(context, null, null)), string, 1, null, null,
            ImmutableMethodImplementation(4, instructions.toList(), null, null))
        assertTrue(isPeerDisplayName(candidate(format, uid)))
        assertFalse(isPeerDisplayName(candidate(format)))
        assertFalse(isPeerDisplayName(candidate(uid)))
    }

    @Test fun connectedFlagUsesTheStateComparisonAfterRenaming() {
        val code = listOf(
            ImmutableInstruction22c(Opcode.IGET, 0, 2, ImmutableFieldReference("Lnew;", "state", "I")),
            ImmutableInstruction11n(Opcode.CONST_4, 1, 5), ImmutableInstruction22t(Opcode.IF_NE, 0, 1, 4),
            ImmutableInstruction11n(Opcode.CONST_4, 1, 1), ImmutableInstruction11x(Opcode.RETURN, 1),
            ImmutableInstruction11n(Opcode.CONST_4, 1, 0), ImmutableInstruction11x(Opcode.RETURN, 1),
        )
        val method = ImmutableMethod("Lnew;", "flag", emptyList(), "Z", 1, null, null,
            ImmutableMethodImplementation(3, code, null, null))
        assertTrue(isCallFlag(method, 5L))
        assertFalse(isCallFlag(method, 1L))
    }

    @Test fun queueSendIsStableAcrossMemberRenames() {
        fun method(name: String, first: String, flags: Int) = ImmutableMethod(
            "Lrenamed;", name, listOf(first, "Lcallback;").map { ImmutableMethodParameter(it, null, null) },
            "V", flags, null, null, null,
        )
        assertTrue(isQueueSend(method("renamed", "Ljava/lang/Object;", 1)))
        assertFalse(isQueueSend(method("d", "I", 1)))
        assertFalse(isQueueSend(method("d", "Ljava/lang/Object;", 9)))
    }

    @Test fun submitMayCarryAQueueConstantAndAFlag() {
        fun submit(vararg types: String) = isRunnableSubmit(ImmutableMethodReference("Lq;", "b", types.toList(), "V"))
        assertTrue(submit("Ljava/lang/Runnable;"))
        assertTrue(submit("Li;", "Ljava/lang/Runnable;", "I"))
        assertFalse(submit("Li;", "Ljava/lang/Runnable;"))
    }

    @Test fun getterIsFoundAcrossTheExtraConstantLoad() {
        val getter = call(ImmutableMethodReference("Lc;", "b", emptyList(), "Lc;"))
        val filler = ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
        assertEquals(0, singletonGetterIndex(listOf(getter, filler, filler, filler, filler, filler), 5))
        assertNull(singletonGetterIndex(listOf(getter) + List(7) { filler }, 7))
    }
}
