/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22b
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction51l
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Structural resolution of `PostJsonPresencePatch`: proves field-mask and register discovery adapts
 * to shifted instruction indices, different register counts, bit 31, `aput-object` options arrays,
 * and `if-nez` non-null guards, while failing closed on broken or ambiguous CFG/register shapes.
 */
class PostJsonPresenceTest {
    private val optionsOfRef = ImmutableMethodReference(
        "Lmosh/Options;",
        "of",
        listOf("[Ljava/lang/String;"),
        "Lmosh/Options;",
    )

    private fun syntheticClasses(
        extraNops: Int = 0,
        followedBit: Int = 5,
        canEditBit: Int = 14,
        trailBit: Int = 6,
        useAputOptions: Boolean = false,
        useIfNezAndGotoMove: Boolean = false,
        splitPaidMasks: Boolean = false,
        overwritePaidMaskBeforeCtor: Boolean = false,
        dropFollowedClearIntoAdjacentCase: Boolean = false,
        wideClobberPaidLoopMask: Boolean = false,
        taintOptionsRegister: Boolean = false,
        taintAliasedOptionsArray: Boolean = false,
        escapeOptionsArrayBeforeOf: Boolean = false,
        overwriteMaskBeforeAndInCase: Boolean = false,
        ifNezFallthroughSkipsClear: Boolean = false,
        conditionalBranchInCase: Boolean = false,
        branchInsideCtorBlock: Boolean = false,
        nonDominatingNullConst: Boolean = false,
    ): List<ClassDef> {
        val postClass = ImmutableClassDef(
            POST,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptyList(),
            emptyList(),
            emptyList(),
        )

        val initInsns = mutableListOf<Instruction>()
        if (useAputOptions) {
            initInsns.add(ImmutableInstruction11n(Opcode.CONST_4, 1, 4))
            initInsns.add(ImmutableInstruction22c(Opcode.NEW_ARRAY, 2, 1, ImmutableTypeReference("[Ljava/lang/String;")))
            listOf("id", "followed", "can_edit", "trail").forEachIndexed { idx, key ->
                initInsns.add(ImmutableInstruction11n(Opcode.CONST_4, 3, idx))
                initInsns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference(key)))
                if (taintOptionsRegister && idx == 1) {
                    initInsns.add(ImmutableInstruction11n(Opcode.CONST_4, 4, 0))
                }
                initInsns.add(ImmutableInstruction23x(Opcode.APUT_OBJECT, 4, 2, 3))
            }
            if (escapeOptionsArrayBeforeOf) {
                val helperRef = ImmutableMethodReference("Lmosh/Helper;", "mutate", listOf("[Ljava/lang/String;", "I"), "V")
                initInsns.add(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 2, 1, 0, 0, 0, helperRef))
            }
            if (taintAliasedOptionsArray) {
                // Alias v5 = v2, overwrite v2[1] via alias, then pass v5 to Options.of().
                initInsns.add(ImmutableInstruction12x(Opcode.MOVE_OBJECT, 5, 2))
                initInsns.add(ImmutableInstruction11n(Opcode.CONST_4, 3, 1))
                initInsns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference("other")))
                initInsns.add(ImmutableInstruction23x(Opcode.APUT_OBJECT, 4, 2, 3))
                initInsns.add(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 5, 0, 0, 0, 0, optionsOfRef))
            } else {
                initInsns.add(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0, optionsOfRef))
            }
            initInsns.add(ImmutableInstruction10x(Opcode.RETURN_VOID))
        } else {
            initInsns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("id")))
            initInsns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("followed")))
            initInsns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference("can_edit")))
            initInsns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 5, ImmutableStringReference("trail")))
            if (taintOptionsRegister) {
                initInsns.add(ImmutableInstruction11n(Opcode.CONST_4, 3, 0))
            }
            initInsns.add(ImmutableInstruction3rc(Opcode.FILLED_NEW_ARRAY_RANGE, 2, 4, ImmutableTypeReference("[Ljava/lang/String;")))
            initInsns.add(ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2))
            initInsns.add(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0, optionsOfRef))
            initInsns.add(ImmutableInstruction10x(Opcode.RETURN_VOID))
        }
        val initMethod = ImmutableMethod(
            "Lcom/tumblr/rumblr/model/post/PostJsonAdapter;",
            "<init>",
            listOf(ImmutableMethodParameter("Lmosh/Moshi;", emptySet(), null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(8, initInsns, emptyList(), emptyList()),
        )

        val body = mutableListOf<Instruction>()
        repeat(extraNops) { body.add(ImmutableInstruction10x(Opcode.NOP)) }
        body.add(ImmutableInstruction11n(Opcode.CONST_4, 6, -1)) // paid loop mask
        body.add(ImmutableInstruction12x(Opcode.MOVE, 7, 6))     // trail loop mask
        if (wideClobberPaidLoopMask) {
            body.add(ImmutableInstruction51l(Opcode.CONST_WIDE, 5, 0L))
        }
        body.add(ImmutableInstruction31i(Opcode.CONST, 14, (1 shl followedBit).inv()))
        body.add(ImmutableInstruction31i(Opcode.CONST, 15, (1 shl canEditBit).inv()))
        if (!nonDominatingNullConst) {
            body.add(ImmutableInstruction21s(Opcode.CONST_16, 13, 0))
        } else {
            body.add(ImmutableInstruction11n(Opcode.CONST_4, 13, 1))
        }

        val switchIdx = body.size
        val switchOffsetPos = body.sumOf { it.codeUnits }
        body.add(ImmutableInstruction31t(Opcode.PACKED_SWITCH, 3, 0))

        // Case 0 ("id")
        val case0Off = body.sumOf { it.codeUnits } - switchOffsetPos
        if (nonDominatingNullConst) {
            body.add(ImmutableInstruction21s(Opcode.CONST_16, 13, 0))
        } else {
            body.add(ImmutableInstruction10x(Opcode.NOP))
        }

        // Case 1 ("followed")
        val case1Off = body.sumOf { it.codeUnits } - switchOffsetPos
        val followedGotoIdx: Int
        val followedGotoOff: Int
        val condBranchIdx: Int
        val condBranchOff: Int
        if (dropFollowedClearIntoAdjacentCase) {
            body.add(ImmutableInstruction11x(Opcode.THROW, 0))
            followedGotoIdx = -1
            followedGotoOff = -1
            condBranchIdx = -1
            condBranchOff = -1
        } else if (useIfNezAndGotoMove) {
            val ifIdx = body.size
            val ifOff = body.sumOf { it.codeUnits }
            body.add(ImmutableInstruction21t(Opcode.IF_NEZ, 0, 0))
            body.add(ImmutableInstruction11x(Opcode.THROW, 0))
            val targetOff = body.sumOf { it.codeUnits }
            body[ifIdx] = ImmutableInstruction21t(Opcode.IF_NEZ, 0, targetOff - ifOff)
            body.add(ImmutableInstruction23x(Opcode.AND_INT, 3, 6, 14))
            followedGotoIdx = body.size
            followedGotoOff = body.sumOf { it.codeUnits }
            body.add(ImmutableInstruction10t(Opcode.GOTO, 0))
            condBranchIdx = -1
            condBranchOff = -1
        } else if (ifNezFallthroughSkipsClear) {
            // IF_NEZ fall-through jumps away to skip AND_INT (to Case 2) instead of throwing or jumping to AND_INT.
            val ifIdx = body.size
            val ifOff = body.sumOf { it.codeUnits }
            body.add(ImmutableInstruction21t(Opcode.IF_NEZ, 0, 0))
            condBranchIdx = body.size
            condBranchOff = body.sumOf { it.codeUnits }
            body.add(ImmutableInstruction10t(Opcode.GOTO, 0))
            val targetOff = body.sumOf { it.codeUnits }
            body[ifIdx] = ImmutableInstruction21t(Opcode.IF_NEZ, 0, targetOff - ifOff)
            body.add(ImmutableInstruction23x(Opcode.AND_INT, 3, 6, 14))
            body.add(ImmutableInstruction12x(Opcode.MOVE, 6, 3))
            followedGotoIdx = -1
            followedGotoOff = -1
        } else if (overwriteMaskBeforeAndInCase) {
            body.add(ImmutableInstruction11n(Opcode.CONST_4, 6, 0))
            body.add(ImmutableInstruction23x(Opcode.AND_INT, 3, 6, 14))
            body.add(ImmutableInstruction12x(Opcode.MOVE, 6, 3))
            followedGotoIdx = -1
            followedGotoOff = -1
            condBranchIdx = -1
            condBranchOff = -1
        } else if (conditionalBranchInCase) {
            condBranchIdx = body.size
            condBranchOff = body.sumOf { it.codeUnits }
            body.add(ImmutableInstruction21t(Opcode.IF_EQZ, 0, 0))
            body.add(ImmutableInstruction23x(Opcode.AND_INT, 3, 6, 14))
            body.add(ImmutableInstruction12x(Opcode.MOVE, 6, 3))
            followedGotoIdx = -1
            followedGotoOff = -1
        } else {
            body.add(ImmutableInstruction23x(Opcode.AND_INT, 3, 6, 14))
            body.add(ImmutableInstruction12x(Opcode.MOVE, 6, 3))
            followedGotoIdx = -1
            followedGotoOff = -1
            condBranchIdx = -1
            condBranchOff = -1
        }

        // Case 2 ("can_edit")
        val case2Pos = body.sumOf { it.codeUnits }
        if (condBranchIdx >= 0) {
            body[condBranchIdx] = if (ifNezFallthroughSkipsClear) {
                ImmutableInstruction10t(Opcode.GOTO, case2Pos - condBranchOff)
            } else {
                ImmutableInstruction21t(Opcode.IF_EQZ, 0, case2Pos - condBranchOff)
            }
        }
        val case2Off = case2Pos - switchOffsetPos
        val canEditMask = if (splitPaidMasks) 7 else 6
        body.add(ImmutableInstruction23x(Opcode.AND_INT, 3, canEditMask, 15))
        body.add(ImmutableInstruction12x(Opcode.MOVE, canEditMask, 3))

        if (followedGotoIdx >= 0) {
            val moveOff = body.sumOf { it.codeUnits }
            body[followedGotoIdx] = ImmutableInstruction10t(Opcode.GOTO, moveOff - followedGotoOff)
            body.add(ImmutableInstruction12x(Opcode.MOVE, 6, 3))
        }

        // Case 3 ("trail")
        val case3Off = body.sumOf { it.codeUnits } - switchOffsetPos
        body.add(ImmutableInstruction22b(Opcode.AND_INT_LIT8, 3, 7, (1 shl trailBit).inv()))
        body.add(ImmutableInstruction12x(Opcode.MOVE, 7, 3))

        // Guard branch to error block at the end of the method
        val guardIdx = body.size
        val guardOff = body.sumOf { it.codeUnits }
        body.add(ImmutableInstruction21t(Opcode.IF_NEZ, 0, 0))

        // Post allocation, mask copies into ctor range (v8..v12), ctor call, and return
        body.add(ImmutableInstruction21c(Opcode.NEW_INSTANCE, 8, ImmutableTypeReference(POST)))
        val badBranchIdx: Int
        val badBranchOff: Int
        if (branchInsideCtorBlock) {
            badBranchIdx = body.size
            badBranchOff = body.sumOf { it.codeUnits }
            body.add(ImmutableInstruction21t(Opcode.IF_EQZ, 0, 0))
        } else {
            badBranchIdx = -1
            badBranchOff = -1
        }
        body.add(ImmutableInstruction22x(Opcode.MOVE_FROM16, 10, 6))
        if (overwritePaidMaskBeforeCtor) {
            body.add(ImmutableInstruction11n(Opcode.CONST_4, 10, 0))
        }
        body.add(ImmutableInstruction22x(Opcode.MOVE_FROM16, 11, 7))
        if (badBranchIdx >= 0) {
            val joinOff = body.sumOf { it.codeUnits }
            body[badBranchIdx] = ImmutableInstruction21t(Opcode.IF_EQZ, 0, joinOff - badBranchOff)
        }
        val ctorRef = ImmutableMethodReference(
            POST,
            "<init>",
            listOf("Ljava/lang/String;", "I", "I", "Lkotlin/Marker;"),
            "V",
        )
        body.add(ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 8, 5, ctorRef))
        body.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 8))

        // Linear error block returning null (v13)
        val errorEntryOff = body.sumOf { it.codeUnits }
        body.add(ImmutableInstruction10x(Opcode.NOP))
        body.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 13))

        if (body.sumOf { it.codeUnits } % 2 != 0) body.add(ImmutableInstruction10x(Opcode.NOP))
        val payloadOff = body.sumOf { it.codeUnits }
        body[switchIdx] = ImmutableInstruction31t(Opcode.PACKED_SWITCH, 3, payloadOff - switchOffsetPos)
        body[guardIdx] = ImmutableInstruction21t(Opcode.IF_NEZ, 0, errorEntryOff - guardOff)
        body.add(
            ImmutablePackedSwitchPayload(
                listOf(
                    ImmutableSwitchElement(0, case0Off),
                    ImmutableSwitchElement(1, case1Off),
                    ImmutableSwitchElement(2, case2Off),
                    ImmutableSwitchElement(3, case3Off),
                ),
            ),
        )

        val fromJson = ImmutableMethod(
            "Lcom/tumblr/rumblr/model/post/PostJsonAdapter;",
            "fromJson",
            listOf(ImmutableMethodParameter("Lmosh/Reader;", emptySet(), null)),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(18, body, emptyList(), emptyList()),
        )
        val adapterClass = ImmutableClassDef(
            "Lcom/tumblr/rumblr/model/post/PostJsonAdapter;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptyList(),
            emptyList(),
            listOf(initMethod, fromJson),
        )
        return listOf(postClass, adapterClass)
    }

    @Test
    fun `structural resolution adapts to shifted indices, bit 31, aput-object options and if-nez guards`() {
        val context = PatchContexts.of(
            syntheticClasses(
                extraNops = 17,
                followedBit = 31,
                canEditBit = 14,
                trailBit = 6,
                useAputOptions = true,
                useIfNezAndGotoMove = true,
            ),
        )
        val plan = context.resolvePostJsonPresence()
        assertEquals(8, plan.postRegister)
        assertEquals(10, plan.paidMaskRegister)
        assertEquals(11, plan.trailMaskRegister)
        val expectedPaidMask = (1 shl 31) or (1 shl 14)
        assertEquals(expectedPaidMask, plan.paidPresenceMask)
        assertEquals(6, plan.trailAbsentBit)

        context.applyPostJsonPresence(plan)
        val post = context.mutableClassDefBy(POST)
        val setter = post.methods.single { it.name == "hushSetJsonPresence" }.instructionList()
        assertEquals(expectedPaidMask, (setter[0] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(6, (setter[7] as NarrowLiteralInstruction).narrowLiteral)
        val readerBody = context.mutableClassDefBy("Lcom/tumblr/rumblr/model/post/PostJsonAdapter;")
            .methods.single { it.name == "fromJson" }.instructionList()
        assertEquals(1, readerBody.count { it.methodRef().toString() == POST_JSON_SET })
    }

    @Test
    fun `structural resolution fails closed on broken or tampered adapter shapes`() {
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(splitPaidMasks = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(overwritePaidMaskBeforeCtor = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(dropFollowedClearIntoAdjacentCase = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(wideClobberPaidLoopMask = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(taintOptionsRegister = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(useAputOptions = true, taintOptionsRegister = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(useAputOptions = true, taintAliasedOptionsArray = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(useAputOptions = true, escapeOptionsArrayBeforeOf = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(overwriteMaskBeforeAndInCase = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(ifNezFallthroughSkipsClear = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(conditionalBranchInCase = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(branchInsideCtorBlock = true)).resolvePostJsonPresence()
        }
        assertThrows(PatchException::class.java) {
            PatchContexts.of(syntheticClasses(nonDominatingNullConst = true)).resolvePostJsonPresence()
        }
    }
}
