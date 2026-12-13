/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_SETTINGS_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardObjectReturnAtStringMatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Regression test for Issue #155: R8 merges Locket 2.2.3 Room `history_actions` Function1 lambdas
 * (`ig6.invoke` / `mo1.invoke`) with unrelated Compose/ViewModel lambdas via `switch (this.a)`.
 * `guardObjectReturnAtStringMatch` MUST guard only the exact SQL `const-string` sites and leave
 * method entry (index 0) and sibling branches completely untouched.
 */
class KeepDeletedLocketsPatchTest {

    @Test
    fun guardsOnlyMatchingSqlSitesWithoutHijackingMergedLambdaEntry() {
        val sql = "SELECT moment FROM history_actions WHERE kind = 'delete'"
        val method = ImmutableMethod(
            "Lig6;",
            "invoke",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "obj")),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            ImmutableMethodImplementation(
                4,
                listOf(
                    // Sibling case (e.g. Compose AnimatedContent transitionSpec) at index 0
                    ImmutableInstruction21t(Opcode.IF_EQZ, 2, 2),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
                    // SQL case 15
                    ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(sql)),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    // SQL case 16 (duplicate query in same merged dispatcher)
                    ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(sql)),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                ),
                null,
                null,
            ),
        ).toMutable()

        val guardedCount = method.guardObjectReturnAtStringMatch(
            featureId = PatchFeatureId.KEEP_DELETED_LOCKETS,
            needle = sql,
            staticFieldDescriptor = null,
        )

        assertEquals(2, guardedCount, "Both SQL const-string sites in the merged lambda must be guarded.")

        val insns = method.instructions
        assertEquals(
            Opcode.IF_EQZ,
            insns[0].opcode,
            "Method entry (index 0) must stay untouched so sibling switch cases never get hijacked.",
        )

        val isActiveCalls = insns.count { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == LOCKET_PATCHES_SETTINGS_CLASS && ref.name == "isActive"
        }
        assertEquals(2, isActiveCalls, "Each SQL branch must have its own live isActive guard.")

        val emptyListCalls = insns.count { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/util/Collections;" && ref.name == "emptyList"
        }
        assertEquals(2, emptyListCalls, "Each SQL branch must return Collections.emptyList() when active.")

        val sqlConstIndices = insns.indices.filter { idx ->
            insns[idx].opcode == Opcode.CONST_STRING &&
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == sql
        }
        assertEquals(2, sqlConstIndices.size)
        assertTrue(sqlConstIndices.all { it > 2 }, "Original SQL const-string instructions must remain after their guards.")
    }

    @Test
    fun guardsPostSwitchCallsWhenD8HoistsSharedSqlStringBeforeSwitch() {
        val sql = "SELECT moment FROM history_actions WHERE kind = 'delete'"
        val prepareRef = ImmutableMethodReference(
            "Lkee;",
            "f",
            listOf("Ljava/lang/String;"),
            "Ltee;",
        )
        val method = ImmutableMethod(
            "Lig6;",
            "invoke",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "obj")),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            ImmutableMethodImplementation(
                5,
                listOf(
                    // D8/R8 hoisted shared SQL string BEFORE packed-switch (exact ig6.invoke pattern)
                    ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(sql)),
                    ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 12),
                    // Sibling case 27 (Compose AnimatedContent) at code unit 5 (rel +3)
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3),
                    // Case 15: kee.f(v1) at code unit 6 (rel +4)
                    ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 2, 2, 1, 0, 0, 0, prepareRef),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
                    // Case 16: kee.f(v1) at code unit 10 (rel +8)
                    ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 2, 2, 1, 0, 0, 0, prepareRef),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
                    // Packed switch payload at code unit 14 (2 + 12)
                    ImmutablePackedSwitchPayload(
                        listOf(
                            ImmutableSwitchElement(0, 3),
                            ImmutableSwitchElement(1, 4),
                            ImmutableSwitchElement(2, 8),
                        ),
                    ),
                ),
                null,
                null,
            ),
        ).toMutable()

        val guardedCount = method.guardObjectReturnAtStringMatch(
            featureId = PatchFeatureId.KEEP_DELETED_LOCKETS,
            needle = sql,
            staticFieldDescriptor = null,
        )

        assertEquals(2, guardedCount, "Both post-switch kee.f(sql) sites must be guarded.")

        val insns = method.instructions
        val switchIdx = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
        assertTrue(switchIdx in 0..2, "packed-switch must remain at method entry without pre-switch guard.")

        val isActiveIndices = insns.indices.filter { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == LOCKET_PATCHES_SETTINGS_CLASS && ref.name == "isActive"
        }
        assertEquals(2, isActiveIndices.size)
        assertTrue(
            isActiveIndices.all { it > switchIdx },
            "All isActive guards must be strictly AFTER packed-switch so sibling cases never crash.",
        )
    }
}
