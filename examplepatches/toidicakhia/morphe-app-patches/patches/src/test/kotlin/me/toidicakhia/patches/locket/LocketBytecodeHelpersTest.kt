/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.*
import me.toidicakhia.patches.locket.camera.findObjectSuperInit
import me.toidicakhia.patches.locket.camera.hookActivityResultPicker
import me.toidicakhia.patches.locket.camera.hookMainActivityOnCreate
import me.toidicakhia.patches.locket.camera.patchHistoryCardBottom
import me.toidicakhia.patches.locket.camera.patchHistoryViewerLayout
import me.toidicakhia.patches.locket.camera.patchVideoTransformBody
import me.toidicakhia.patches.locket.camera.replaceRange
import me.toidicakhia.patches.locket.camera.wrapPreviewSurfaceProvider
import me.toidicakhia.patches.locket.extra.injectExtraGoldRow
import me.toidicakhia.patches.locket.extra.tintExtraGear
import me.toidicakhia.patches.locket.history.computeCodeUnits
import me.toidicakhia.patches.locket.history.incomingBranchIndices
import me.toidicakhia.patches.locket.history.isOverwrittenBeforeRead
import me.toidicakhia.patches.locket.history.readsRegister
import me.toidicakhia.patches.locket.history.writesRegister
import me.toidicakhia.patches.locket.widget.patchWidgetRenderMethod
import me.toidicakhia.patches.locket.widget.patchWidgetTimestamp

class LocketBytecodeHelpersTest {

    @Test
    fun extraGearTintReachesOnlyTheIconFilterArgument() {
        val renderer = buildMutableMethod(definingClass = "Lbag;", registerCount = 24, smaliBody = """
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-static/range {v1 .. v7}, Liag;->a(IFFLy33;Lso6;II)V
            return-void
        """.trimIndent())
        tintExtraGear(renderer)
        val code = renderer.instructions
        val icon = code.indexOfFirst { it.opcode == Opcode.INVOKE_STATIC_RANGE }
        val color = code.single { it.opcode == Opcode.CONST_WIDE }
        assertEquals(0xFFFFB80000000000uL.toLong(),
            (color as com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction).wideLiteral)
        assertEquals(6, (color as OneRegisterInstruction).registerA)
        val filter = code[icon - 3] as FiveRegisterInstruction
        assertEquals(4, filter.registerC)
        assertEquals(6, filter.registerD)
        val guards = code.filter { it.opcode == Opcode.IF_NE || it.opcode == Opcode.IF_EQZ }
        assertEquals(2, guards.size)
        assertEquals(setOf(code[icon - 2].location.codeAddress), guards.map {
            it.location.codeAddress + (it as OffsetInstruction).codeOffset
        }.toSet())
    }

    private fun buildMutableMethod(definingClass: String = "LTestClass;", name: String = "testMethod",
        parameters: List<ImmutableMethodParameter> = emptyList(), returnType: String = "V",
        accessFlags: Int = AccessFlags.PUBLIC.value, registerCount: Int = 8, smaliBody: String = ""): MutableMethod {
        val original = ImmutableMethod(definingClass, name, parameters, returnType, accessFlags, null,
            null, MutableMethodImplementation(registerCount))
        val mutableClass = ImmutableClassDef(definingClass, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", emptyList(),
            null, emptySet(), emptyList(), listOf(original)).toMutable()
        val method = mutableClass.methods.single()
        if (smaliBody.isNotBlank()) {
            method.addInstructions(0, smaliBody)
        }
        return method
    }

    @Test
    fun extraRowFollowsManageSubscription() {
        val row = "Liag;->c(Lc9g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;Ljava/lang/String;JZZLso6;II)V"
        val rowArguments = """
            const/16 v9, 0
            const/16 v10, 0
            const/16 v11, 0
            const/16 v13, 0
            const/16 v14, 0
            const-wide/16 v15, 0
            const/16 v17, 0
            const/16 v18, 0
            const/16 v20, 0
            const/16 v21, 0
        """.trimIndent()
        val method = buildMutableMethod(registerCount = 24, smaliBody = """
            const/4 v0, 0x1
            const/4 v1, 0x1
            if-eqz v0, :done
            sget-object v8, Lc9g;->e:Lc9g;
            sget-object v12, LTestClass;->stockAction:Lkotlin/jvm/functions/Function1;
            const/16 v19, 0
            $rowArguments
            invoke-static/range {v8 .. v21}, $row
            if-eqz v1, :done
            sget-object v8, Lc9g;->K0:Lc9g;
            $rowArguments
            invoke-static/range {v8 .. v21}, $row
            :done
            return-void
        """.trimIndent())
        // Traverse with both true and false values for each conditional register.
        val helper = injectExtraGoldRow(method)
        val insns = method.instructions.toList()
        val stockCallIndices = insns.indices.filter { (insns[it] as? ReferenceInstruction)?.reference?.toString() == row }
        assertFalse(insns.subList(stockCallIndices[0] + 1, stockCallIndices[1]).any { writesRegister(it, 12) })
        val helperCall = insns[stockCallIndices[0] + 1] as RegisterRangeInstruction
        assertEquals(19, helperCall.startRegister)
        assertEquals(1, helperCall.registerCount)
        assertTrue(helper.instructions.any { (it as? ReferenceInstruction)?.reference?.toString() == row })
        val addresses = computeCodeUnits(insns)
        fun rows(render: Boolean, optional: Boolean): List<String> = buildList {
            var index = 0
            var rowKind = ""
            while (insns[index].opcode != Opcode.RETURN_VOID) {
                val insn = insns[index]
                val reference = (insn as? ReferenceInstruction)?.reference?.toString()
                when {
                    insn.opcode == Opcode.IF_EQZ -> {
                        val flag = (insn as OneRegisterInstruction).registerA
                        if (!(if (flag == 0) render else optional)) {
                            index = addresses.binarySearch(addresses[index] + (insn as OffsetInstruction).codeOffset)
                            continue
                        }
                    }
                    reference == "Lc9g;->e:Lc9g;" -> rowKind = "e"
                    reference == "Lc9g;->K0:Lc9g;" -> rowKind = "K0"
                    reference == "${helper.definingClass}->${helper.name}(Lso6;)V" -> add("Extra")
                    reference == row -> add(rowKind)
                }
                index++
            }
        }
        assertEquals(listOf("e", "Extra"), rows(render = true, optional = false))
        assertEquals(listOf("e", "Extra", "K0"), rows(render = true, optional = true))
        assertEquals(emptyList(), rows(render = false, optional = true))
    }

    // =========================================================================
    // 1. LocketHistoryBridgePatch: computeCodeUnits, incomingBranchIndices, readsRegister
    // =========================================================================

    @Test
    fun `computeCodeUnits accumulates exact Dalvik instruction code-unit offsets`() {
        val method = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                nop
                const/4 v0, 0x1
                const/high16 v1, 0x42cc0000
                const v2, 0x37aa1aa7
                invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                return-void
            """.trimIndent(),
        )
        val insns = method.instructions.toList()
        val units = computeCodeUnits(insns)

        assertEquals(insns.size, units.size)
        // nop (1), const/4 (1), const/high16 (2), const (3), invoke-static (3), return-void (1)
        assertContentEquals(intArrayOf(0, 1, 2, 4, 7, 10), units)
    }

    @Test
    fun `incomingBranchIndices resolves goto, if-star, packed-switch, and sparse-switch targets`() {
        val method = buildMutableMethod(
            returnType = "I",
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :target
                goto :after_packed
                :target
                const/4 v1, 0x1
                return v1
                :after_packed
                packed-switch v0, :pswitch_data
                sparse-switch v0, :sswitch_data
                const/4 v1, 0x0
                return v1
                :pswitch_data
                .packed-switch 0x0
                    :target
                .end packed-switch
                :sswitch_data
                .sparse-switch
                    0x2a -> :target
                .end sparse-switch
            """.trimIndent(),
        )
        val insns = method.instructions.toList()
        val codeUnits = computeCodeUnits(insns)

        val ifEqzIdx = insns.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        val gotoIdx = insns.indexOfFirst { it.opcode == Opcode.GOTO }
        val targetIdx = insns.indexOfFirst { it.opcode == Opcode.CONST_4 && (it as OneRegisterInstruction).registerA == 1 }
        val packedIdx = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
        val sparseIdx = insns.indexOfFirst { it.opcode == Opcode.SPARSE_SWITCH }
        val returnIdx = targetIdx + 1

        assertEquals(listOf(ifEqzIdx, packedIdx, sparseIdx), incomingBranchIndices(insns, codeUnits, targetIdx),
            "if-eqz, packed-switch, and sparse-switch must all be reported as incoming branches to :target")
        assertEquals(listOf(gotoIdx), incomingBranchIndices(insns, codeUnits, packedIdx),
            "goto must be reported as incoming branch to :after_packed")
        assertEquals(emptyList(), incomingBranchIndices(insns, codeUnits, returnIdx),
            "Instruction with no incoming branches must report empty list")
    }

    @Test
    fun `readsRegister distinguishes 2addr, 5-reg, range, non-setting, and setting ops`() {
        val method = buildMutableMethod(
            registerCount = 16,
            smaliBody = """
                add-int/2addr v1, v2
                invoke-static {v3, v4, v5}, LHelper;->tri(III)V
                invoke-static/range {v10 .. v12}, LHelper;->range(III)V
                const/4 v6, 0x0
                move v6, v7
                add-int v6, v7, v8
                if-eqz v6, :done
                iput-object v6, v7, LHolder;->f:Ljava/lang/Object;
                :done
                return v9
            """.trimIndent(),
        )
        val insns = method.instructions.toList()

        // 0: add-int/2addr v1, v2 — reads BOTH v1 (dst+src) and v2, not v3
        val twoAddr = insns[0]
        assertTrue(readsRegister(twoAddr, 1))
        assertTrue(readsRegister(twoAddr, 2))
        assertFalse(readsRegister(twoAddr, 3))

        // 1: invoke-static {v3, v4, v5} — 5-reg format with registerCount = 3
        val fiveReg = insns[1]
        assertFalse(readsRegister(fiveReg, 0))
        assertTrue(readsRegister(fiveReg, 3))
        assertTrue(readsRegister(fiveReg, 4))
        assertTrue(readsRegister(fiveReg, 5))
        assertFalse(readsRegister(fiveReg, 6))

        // 2: invoke-static/range {v10 .. v12}
        val range = insns[2]
        assertFalse(readsRegister(range, 9))
        assertTrue(readsRegister(range, 10))
        assertTrue(readsRegister(range, 11))
        assertTrue(readsRegister(range, 12))
        assertFalse(readsRegister(range, 13))

        // 3: const/4 v6, 0x0 — sets v6 without reading it
        assertFalse(readsRegister(insns[3], 6))

        // 4: move v6, v7 — sets v6, reads v7
        assertFalse(readsRegister(insns[4], 6))
        assertTrue(readsRegister(insns[4], 7))

        // 5: add-int v6, v7, v8 — sets v6, reads v7 and v8
        assertFalse(readsRegister(insns[5], 6))
        assertTrue(readsRegister(insns[5], 7))
        assertTrue(readsRegister(insns[5], 8))

        // 6: if-eqz v6 — non-setting OneRegisterInstruction reads v6
        assertTrue(readsRegister(insns[6], 6))
        assertFalse(readsRegister(insns[6], 7))

        // 7: iput-object v6, v7, ... — non-setting TwoRegisterInstruction reads both v6 and v7
        assertTrue(readsRegister(insns[7], 6))
        assertTrue(readsRegister(insns[7], 7))
        assertFalse(readsRegister(insns[7], 8))

        // 8: return v9 — non-setting OneRegisterInstruction reads v9
        assertTrue(readsRegister(insns[8], 9))
        assertFalse(readsRegister(insns[8], 6))
    }

    // =========================================================================
    // 2. LocketFixHistorySwipeStallPatch: isOverwrittenBeforeRead
    // =========================================================================

    @Test
    fun `isOverwrittenBeforeRead detects overwrite before read, read before overwrite, and OffsetInstruction bail-out`() {
        val method = buildMutableMethod(
            returnType = "I",
            registerCount = 8,
            smaliBody = """
                nop
                const/4 v4, 0x0
                return v4
            """.trimIndent(),
        )
        val overwriteFirst = method.instructions.toList()
        assertTrue(isOverwrittenBeforeRead(overwriteFirst, 0, overwriteFirst.lastIndex, 4),
            "Pure overwrite (const/4 v4) before return v4 must return true")
        assertFalse(isOverwrittenBeforeRead(overwriteFirst, 0, overwriteFirst.lastIndex, 5),
            "Register never written in window must return false")

        val readFirstMethod = buildMutableMethod(
            registerCount = 8,
            smaliBody = """
                move v2, v4
                const/4 v4, 0x0
                return-void
            """.trimIndent(),
        )
        val readFirst = readFirstMethod.instructions.toList()
        assertFalse(isOverwrittenBeforeRead(readFirst, 0, readFirst.lastIndex, 4),
            "Read (move v2, v4) before overwrite must return false")
        assertTrue(isOverwrittenBeforeRead(readFirst, 0, readFirst.lastIndex, 2),
            "Destination register v2 overwritten by move v2, v4 without reading v2 must return true")

        val twoAddrMethod = buildMutableMethod(
            registerCount = 8,
            smaliBody = """
                add-int/2addr v4, v5
                const/4 v4, 0x0
                return-void
            """.trimIndent(),
        )
        assertFalse(isOverwrittenBeforeRead(twoAddrMethod.instructions.toList(), 0, 2, 4),
            "2addr instruction reads v4 before writing it and must return false")

        val branchBailMethod = buildMutableMethod(
            registerCount = 8,
            smaliBody = """
                if-eqz v0, :skip
                const/4 v4, 0x0
                :skip
                return-void
            """.trimIndent(),
        )
        val branchBail = branchBailMethod.instructions.toList()
        assertFalse(isOverwrittenBeforeRead(branchBail, 0, branchBail.lastIndex, 4),
            "OffsetInstruction (if-eqz) before overwrite must bail out and return false")

        val gotoBailMethod = buildMutableMethod(
            registerCount = 8,
            smaliBody = """
                goto :next
                :next
                const/4 v4, 0x0
                return-void
            """.trimIndent(),
        )
        val gotoBail = gotoBailMethod.instructions.toList()
        assertFalse(isOverwrittenBeforeRead(gotoBail, 0, gotoBail.lastIndex, 4),
            "OffsetInstruction (goto) before overwrite must bail out and return false")
    }

    // =========================================================================
    // 3. LocketCompactCameraPreviewPatch:
    //    replaceRange, hookMainActivityOnCreate, patchHistoryViewerLayout, patchHistoryCardBottom
    // =========================================================================

    @Test
    fun `replaceRange keeps incoming if-eqz and goto branches targeting start nop and falling into replacement`() {
        val method = buildMutableMethod(
            returnType = "I",
            registerCount = 6,
            smaliBody = """
                if-eqz v0, :replace_start
                goto :replace_start
                :replace_start
                const/4 v1, 0x1
                const/4 v2, 0x2
                return v1
            """.trimIndent(),
        )

        // Replace the 2-instruction range [2..3] (`const/4 v1, 0x1; const/4 v2, 0x2`) with a
        // branching replacement block containing its own internal label.
        replaceRange(
            method,
            start = 2,
            count = 2,
            smali = """
                if-eqz v3, :stock_branch
                const/4 v1, 0x5
                goto :done_branch
                :stock_branch
                const/4 v1, 0x6
                :done_branch
                nop
            """.trimIndent(),
        )

        val insns = method.instructions.toList()
        val incomingIf = insns[0] as BuilderInstruction21t
        val incomingGoto = insns[1] as BuilderInstruction10t

        // Anchor at index 2 must be `nop`, and BOTH incoming branches must still point at index 2
        // so execution falls straight into index 3 (`if-eqz v3, :stock_branch`), NOT past it!
        assertEquals(Opcode.NOP, insns[2].opcode, "Start anchor must be replaced with nop")
        assertEquals(2, incomingIf.target.location.index, "Incoming if-eqz must remain anchored at start (nop)")
        assertEquals(2, incomingGoto.target.location.index, "Incoming goto must remain anchored at start (nop)")

        assertEquals(Opcode.IF_EQZ, insns[3].opcode, "Replacement block must immediately follow start nop")
        assertEquals(3, (insns[3] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.CONST_4, insns[4].opcode)
        assertEquals(Opcode.GOTO, insns[5].opcode)
        assertEquals(Opcode.CONST_4, insns[6].opcode)
        assertEquals(Opcode.NOP, insns[7].opcode)
        assertEquals(Opcode.RETURN, insns[8].opcode, "Trailing return v1 must follow replacement cleanly")
        assertEquals(1, (insns[8] as OneRegisterInstruction).registerA)
    }

    @Test
    fun `hookMainActivityOnCreate inserts apply at index 1 and install at index 2 in exact order`() {
        // Mirrors stock MainActivity.onCreate(Bundle)V: locals = 16, p0 = v16, p1 = v17.
        val method = buildMutableMethod(
            definingClass = "Lcom/locket/Locket/MainActivity;",
            name = "onCreate",
            parameters = listOf(ImmutableMethodParameter("Landroid/os/Bundle;", null, "savedInstanceState")),
            returnType = "V",
            registerCount = 18,
            smaliBody = """
                move-object/from16 v0, p0
                invoke-super/range {p0 .. p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
                return-void
            """.trimIndent(),
        )

        hookMainActivityOnCreate(method)

        val insns = method.instructions.toList()
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode)

        val applyInsn = insns[1]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, applyInsn.opcode)
        assertEquals(
            "Lme/toidicakhia/extension/locket/camera/LocketCompactPreviewScale;->apply(Landroid/app/Activity;)V",
            (applyInsn as ReferenceInstruction).reference.toString(),
            "LocketCompactPreviewScale.apply(p0) must be inserted at index 1")
        assertEquals(16, (applyInsn as RegisterRangeInstruction).startRegister)
        assertEquals(1, applyInsn.registerCount)

        val installInsn = insns[2]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, installInsn.opcode)
        assertEquals("Lme/toidicakhia/extension/locket/camera/LocketCoverRail;->install(Landroid/app/Activity;)V",
            (installInsn as ReferenceInstruction).reference.toString(),
            "LocketCoverRail.install(p0) must be inserted at index 2")
        assertEquals(16, (installInsn as RegisterRangeInstruction).startRegister)
        assertEquals(1, installInsn.registerCount)

        assertEquals(Opcode.INVOKE_SUPER_RANGE, insns[3].opcode)
    }

    @Test
    fun `activity result picker hook fits a one-local onActivityResult`() {
        // Mirrors Locket 2.6.2 Lp93.onActivityResult(IILandroid/content/Intent;)V:
        // .registers 5 with 4 parameter registers leaves only v0 as a local.
        val method = buildMutableMethod(
            definingClass = "Lp93;",
            name = "onActivityResult",
            parameters = listOf(
                ImmutableMethodParameter("I", null, "requestCode"),
                ImmutableMethodParameter("I", null, "resultCode"),
                ImmutableMethodParameter("Landroid/content/Intent;", null, "data"),
            ),
            returnType = "V",
            registerCount = 5,
            smaliBody = "return-void",
        )

        hookActivityResultPicker(method)

        val insns = method.instructions.toList()
        assertEquals(Opcode.CONST, insns[0].opcode)
        assertEquals(0, (insns[0] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_NE, insns[1].opcode)
        assertEquals(2, (insns[1] as TwoRegisterInstruction).registerA,
            "IF_NE must compare p1 (v2) directly without a second local")
        assertEquals(0, (insns[1] as TwoRegisterInstruction).registerB)
        val invoke = insns[2]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, invoke.opcode)
        assertEquals("Lme/toidicakhia/extension/locket/camera/LocketCoverRail;->handlePickerResult(IILandroid/content/Intent;)Z",
            (invoke as ReferenceInstruction).reference.toString())
        assertEquals(2, (invoke as RegisterRangeInstruction).startRegister)
        assertEquals(3, invoke.registerCount)
        assertTrue(insns.none { it.opcode == Opcode.MOVE_FROM16 },
            "One-local onActivityResult hook must not copy p1 into a second local")
    }

    @Test
    fun `patchHistoryViewerLayout handles both replyOffsetIndex greater than and less than nl7InitIndex`() {
        // Case A: replyOffsetIndex > nl7InitIndex
        val methodA = buildMutableMethod(
            definingClass = "Lno7;",
            name = "a",
            registerCount = 32,
            smaliBody = """
                nop
                invoke-direct/range {v0 .. v2}, Lro7;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                nop
                const/high16 v18, 0x42cc0000
                return-void
            """.trimIndent(),
        )

        patchHistoryViewerLayout(methodA)

        val insnsA = methodA.instructions.toList()
        val clampIdxA = insnsA.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("clampHistoryCardSize") == true
        }
        val eo7IdxA = insnsA.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("Lro7;-><init>(") == true
        }
        val replyConstIdxA = insnsA.indexOfFirst { it.opcode == Opcode.CONST_HIGH16 }
        val replyHookIdxA = insnsA.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("historyReplyBottomOffset") == true
        }
        assertTrue(clampIdxA > 0, "Case A must insert clampHistoryCardSize")
        assertEquals(eo7IdxA - 2, clampIdxA, "Case A: clampHistoryCardSize + move-result must precede Leo7.<init>")
        assertEquals(replyConstIdxA + 1, replyHookIdxA, "Case A: historyReplyBottomOffset must follow 102dp const")
        assertEquals(18, (insnsA[replyHookIdxA] as RegisterRangeInstruction).startRegister)
        assertEquals(18, (insnsA[replyHookIdxA + 1] as OneRegisterInstruction).registerA)

        // Case B: replyOffsetIndex < nl7InitIndex
        val methodB = buildMutableMethod(
            definingClass = "Lno7;",
            name = "a",
            registerCount = 32,
            smaliBody = """
                nop
                const/high16 v19, 0x42cc0000
                nop
                invoke-direct/range {v0 .. v2}, Lro7;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        patchHistoryViewerLayout(methodB)

        val insnsB = methodB.instructions.toList()
        val replyConstIdxB = insnsB.indexOfFirst { it.opcode == Opcode.CONST_HIGH16 }
        val replyHookIdxB = insnsB.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("historyReplyBottomOffset") == true
        }
        val clampIdxB = insnsB.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("clampHistoryCardSize") == true
        }
        val eo7IdxB = insnsB.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("Lro7;-><init>(") == true
        }
        assertEquals(replyConstIdxB + 1, replyHookIdxB, "Case B: historyReplyBottomOffset must follow 102dp const")
        assertEquals(19, (insnsB[replyHookIdxB] as RegisterRangeInstruction).startRegister)
        assertEquals(eo7IdxB - 2, clampIdxB, "Case B: clampHistoryCardSize + move-result must precede Leo7.<init>")
        assertTrue(replyHookIdxB < clampIdxB, "Case B: reply hook must remain before card clamp hook")
    }

    @Test
    fun `patchHistoryCardBottom uses invoke-static range cleanly for high register v20`() {
        val method = buildMutableMethod(
            definingClass = "Lgl7;",
            name = "c",
            registerCount = 24,
            smaliBody = """
                const/high16 v20, 0x431e0000
                return-void
            """.trimIndent(),
        )

        patchHistoryCardBottom(method)

        val insns = method.instructions.toList()
        assertEquals(Opcode.CONST_HIGH16, insns[0].opcode)
        val invokeInsn = insns[1]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, invokeInsn.opcode, "High register v20 must use invoke-static/range")
        assertEquals("Lme/toidicakhia/extension/locket/camera/LocketCompactPreviewScale;->historyCardBottomOffset(F)F",
            (invokeInsn as ReferenceInstruction).reference.toString())
        assertEquals(20, (invokeInsn as RegisterRangeInstruction).startRegister)
        assertEquals(1, invokeInsn.registerCount)
        assertEquals(Opcode.MOVE_RESULT, insns[2].opcode)
        assertEquals(20, (insns[2] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)
    }

    // =========================================================================
    // 4. LocketVideoCropPatch: patchVideoTransformBody (encoderInitIndex < stateZeroSite)
    // =========================================================================

    @Test
    fun `patchVideoTransformBody re-snapshots cleanly when encoderInitIndex precedes stateZeroSite`() {
        // Instance method with 4 explicit params -> paramRegs = [31, 32, 33, 34, 35] for registerCount = 36.
        val method = buildMutableMethod(
            definingClass = "Lt9d;",
            name = "g",
            parameters = listOf(
                ImmutableMethodParameter("Ljava/io/File;", null, "src"),
                ImmutableMethodParameter("Ljava/io/File;", null, "dst"),
                ImmutableMethodParameter("Ljava/io/File;", null, "plan"),
                ImmutableMethodParameter("I", null, "videoSize"),
            ),
            returnType = "Ljava/lang/Object;",
            registerCount = 36,
            smaliBody = """
                new-instance v20, Lhjg;
                invoke-direct/range {v20 .. v31}, Lhjg;-><init>(IIIIFIIJIII)V
                invoke-static {v1, v2}, Lb1c;->d(Ljava/lang/Object;)Lomc;
                move-result-object v3
                const/4 v4, 0x1
                const/4 v5, 0x1
                const/4 v6, 0x1
                invoke-static {v4, v5, v6}, Lnub;->f(III)Lnub;
                move-result-object v7
                return-object v7
            """.trimIndent(),
        )

        patchVideoTransformBody(method)

        val insns = method.instructions.toList()

        // 0..1: effectiveVideoSize(p4 = v35)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        assertEquals(35, (insns[0] as RegisterRangeInstruction).startRegister)
        assertTrue((insns[0] as ReferenceInstruction).reference.toString().contains("effectiveVideoSize(I)I"))
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(35, (insns[1] as OneRegisterInstruction).registerA)

        // applyPendingBitrate immediately follows Lhjg;-><init>
        val encoderInitIdx = insns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lhjg;-><init>(") == true
        }
        assertTrue(encoderInitIdx > 0)
        assertTrue(
            (insns[encoderInitIdx + 1] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("applyPendingBitrate") == true,
            "applyPendingBitrate must follow Lugg.<init>",
        )
        assertEquals(20, (insns[encoderInitIdx + 1] as RegisterRangeInstruction).startRegister)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[encoderInitIdx + 2].opcode)
        assertEquals(Opcode.CHECK_CAST, insns[encoderInitIdx + 3].opcode)

        // Lb1c;->d + move-result-object must precede copyIfIdentity block (proving re-snapshot shifted index!)
        val stateZeroIdx = insns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lb1c;->d(") == true
        }
        assertTrue(stateZeroIdx > encoderInitIdx + 3, "Lb1c.d must sit after encoderInit + injected bitrate block")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[stateZeroIdx + 1].opcode)

        val copyIdx = insns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("copyIfIdentity") == true
        }
        val stageIdx = insns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("stagePlanFile") == true
        }
        assertEquals(stateZeroIdx + 6, copyIdx, "copyIfIdentity must follow Lwyb.e + move-result-object + 4 param moves")
        assertTrue(stageIdx > copyIdx, "stagePlanFile must follow copyIfIdentity fast-return block")

        val moveResult = insns[copyIdx + 1] as OneRegisterInstruction
        assertEquals(Opcode.MOVE_RESULT, moveResult.opcode)
        assertEquals(10, moveResult.registerA, "copyIfIdentity result must use v10 to preserve live stock v9")

        val ifEqz = insns[copyIdx + 2] as BuilderInstruction21t
        assertEquals(Opcode.IF_EQZ, ifEqz.opcode)
        assertEquals(10, ifEqz.registerA, "if-eqz must test v10 to preserve live stock v9")
        assertEquals(stageIdx, ifEqz.target.location.index, "if-eqz false branch must land on stagePlanFile")

        val sgetUnit = insns[copyIdx + 3] as OneRegisterInstruction
        assertEquals(Opcode.SGET_OBJECT, sgetUnit.opcode)
        assertEquals(10, sgetUnit.registerA, "sget-object Unit must use v10 to preserve live stock v9")

        val returnUnit = insns[copyIdx + 4] as OneRegisterInstruction
        assertEquals(Opcode.RETURN_OBJECT, returnUnit.opcode)
        assertEquals(10, returnUnit.registerA, "return-object must use v10 to preserve live stock v9")

        // noCropLayout inserted immediately before Lnub;->f(III)Lnub;
        val presIdx = insns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString() == "Lnub;->f(III)Lnub;"
        }
        assertTrue(presIdx > stageIdx)
        assertTrue(
            (insns[presIdx - 2] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("noCropLayout(I)I") == true,
            "noCropLayout must precede Lnub;->f(III)Lnub;",
        )
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[presIdx - 2].opcode)
        assertEquals(6, (insns[presIdx - 2] as RegisterRangeInstruction).startRegister)
        assertEquals(1, (insns[presIdx - 2] as RegisterRangeInstruction).registerCount)
        assertEquals(6, (insns[presIdx - 1] as OneRegisterInstruction).registerA)
    }

    // =========================================================================
    // 5. LocketQuickSnapPatch: findObjectSuperInit
    // =========================================================================

    @Test
    fun `findObjectSuperInit locates Object init and throws PatchException for non-Object superclass`() {
        val objectSubclassInit = buildMutableMethod(
            definingClass = "Lig;",
            name = "<init>",
            registerCount = 4,
            smaliBody = """
                const/4 v0, 0x0
                invoke-direct {p0}, Ljava/lang/Object;-><init>()V
                return-void
            """.trimIndent(),
        )
        assertEquals(1, findObjectSuperInit(objectSubclassInit, "Lig;-><init>"))

        val lambdaSubclassInit = buildMutableMethod(
            definingClass = "LCustomLambda;",
            name = "<init>",
            registerCount = 4,
            smaliBody = """
                const/4 v0, 0x1
                invoke-direct {p0, v0}, Lkotlin/jvm/internal/Lambda;-><init>(I)V
                return-void
            """.trimIndent(),
        )
        val ex = assertFailsWith<PatchException> {
            findObjectSuperInit(lambdaSubclassInit, "LCustomLambda;-><init>")
        }
        assertTrue(ex.message?.contains("LCustomLambda;-><init>") == true)
    }

    // =========================================================================
    // 6. LocketCustomWidgetPatch: patchWidgetRenderMethod (locals = 16 -> p0=v16, p2=v18, p3=v19)
    // =========================================================================

    @Test
    fun `patchWidgetRenderMethod stages high parameter registers with move-object from16 and 16 without overflow`() {
        // Instance method with 3 explicit params (4 param regs total) + 16 locals = 20 regs:
        // p0 = v16 (this: Lurg), p1 = v17, p2 = v18 (Lzqg), p3 = v19 (Lnqg).
        val method = buildMutableMethod(
            definingClass = "Lkug;",
            name = "j",
            parameters = listOf(
                ImmutableMethodParameter("I", null, "widgetId"),
                ImmutableMethodParameter("Lptg;", null, "presentation"),
                ImmutableMethodParameter("Lctg;", null, "images"),
            ),
            returnType = "V",
            registerCount = 20,
            smaliBody = "return-void",
        )

        patchWidgetRenderMethod(method)

        val insns = method.instructions.toList()
        assertEquals(13, insns.size)

        // 0: move-object/from16 v0, v16 (p0)
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode)
        assertEquals(0 to 16, (insns[0] as TwoRegisterInstruction).let { it.registerA to it.registerB })

        // 1: iget-object v0, v0, Lkug;->a:Landroid/content/Context;
        assertEquals(Opcode.IGET_OBJECT, insns[1].opcode)
        assertEquals("Lkug;->a:Landroid/content/Context;", (insns[1] as ReferenceInstruction).reference.toString())

        // 2: move-object/from16 v1, v18 (p2)
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[2].opcode)
        assertEquals(1 to 18, (insns[2] as TwoRegisterInstruction).let { it.registerA to it.registerB })

        // 3: invoke-static {v0, v1}, transformPresentation
        assertEquals(Opcode.INVOKE_STATIC, insns[3].opcode)
        assertTrue((insns[3] as ReferenceInstruction).reference.toString().contains("transformPresentation"))
        assertEquals(0 to 1, (insns[3] as FiveRegisterInstruction).let { it.registerC to it.registerD })

        // 6: move-object/16 v18 (p2), v1
        assertEquals(Opcode.MOVE_OBJECT_16, insns[6].opcode)
        assertEquals(18 to 1, (insns[6] as TwoRegisterInstruction).let { it.registerA to it.registerB })

        // 7: move-object/from16 v1, v19 (p3)
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[7].opcode)
        assertEquals(1 to 19, (insns[7] as TwoRegisterInstruction).let { it.registerA to it.registerB })

        // 8: invoke-static {v0, v1}, transformImages
        assertEquals(Opcode.INVOKE_STATIC, insns[8].opcode)
        assertTrue((insns[8] as ReferenceInstruction).reference.toString().contains("transformImages"))

        // 11: move-object/16 v19 (p3), v1
        assertEquals(Opcode.MOVE_OBJECT_16, insns[11].opcode)
        assertEquals(19 to 1, (insns[11] as TwoRegisterInstruction).let { it.registerA to it.registerB })

        assertEquals(Opcode.RETURN_VOID, insns[12].opcode)
    }

    @Test
    fun `patchWidgetRenderMethod rejects methods with fewer than 2 local registers`() {
        // 4 param registers + 1 local = 5 total registers -> must throw PatchException.
        val method = buildMutableMethod(
            definingClass = "Lkug;",
            name = "j",
            parameters = listOf(
                ImmutableMethodParameter("I", null, "widgetId"),
                ImmutableMethodParameter("Lptg;", null, "presentation"),
                ImmutableMethodParameter("Lctg;", null, "images"),
            ),
            returnType = "V",
            registerCount = 5,
            smaliBody = "return-void",
        )

        assertFailsWith<PatchException> {
            patchWidgetRenderMethod(method)
        }
    }

    @Test
    fun `widget draws the post timestamp before publishing and includes it in accessibility text`() {
        val streakBackground = "invoke-virtual {v0, v1, v7, v5, v13}, Lkug;->c(Landroid/graphics/Canvas;ILandroid/graphics/RectF;Ljava/lang/Integer;)V"
        val body = """
            move-object/from16 v66, v1
            move-object/from16 v66, v1
            move-object/from16 v1, v66
            move-object/from16 v66, v1
            move-object/from16 v3, v66
            sget-object v60, Landroid/graphics/Shader${'$'}TileMode;->CLAMP:Landroid/graphics/Shader${'$'}TileMode;
            invoke-direct/range {v53 .. v60}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader${'$'}TileMode;)V
            iget v2, v11, Liwg;->h:I
            if-lez v2, :streak
            invoke-virtual {v0, v1, v6, v5, v4}, Lkug;->c(Landroid/graphics/Canvas;ILandroid/graphics/RectF;Ljava/lang/Integer;)V
            :streak
            iget-boolean v5, v4, Lptg;->d:Z
            if-eqz v5, :publish
            iget v4, v4, Lptg;->e:I
            if-le v15, v4, :publish
            if-eqz v3, :publish
            $streakBackground
            invoke-virtual {v0, v1, v7, v2, v6}, Lkug;->c(Landroid/graphics/Canvas;ILandroid/graphics/RectF;Ljava/lang/Integer;)V
            invoke-virtual/range {v0 .. v8}, Lkug;->i(Landroid/graphics/Canvas;Ljava/lang/CharSequence;Landroid/graphics/RectF;FIZIZ)V
            :publish
            const v0, 0x7f090113
            invoke-virtual {v1, v0, v12}, Landroid/widget/RemoteViews;->setImageViewBitmap(ILandroid/graphics/Bitmap;)V
            goto :description
            :description
            invoke-virtual {v1, v0, v6}, Landroid/widget/RemoteViews;->setContentDescription(ILjava/lang/CharSequence;)V
            return-void
        """.trimIndent()
        fun renderer(smali: String) = buildMutableMethod(registerCount = 67, smaliBody = smali,
            definingClass = "Lkug;", accessFlags = AccessFlags.STATIC.value,
            parameters = listOf("Lkug;", "I", "Lptg;", "Lctg;", "Landroid/app/PendingIntent;", "Landroid/util/SizeF;")
                .map { ImmutableMethodParameter(it, emptySet(), null) })
        assertFailsWith<PatchException> {
            patchWidgetTimestamp(renderer(body.replace(streakBackground, "$streakBackground\n$streakBackground")))
        }
        val method = renderer(body)
        patchWidgetTimestamp(method)

        val instructions = method.instructions.toList()
        val image = instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString()?.contains("->setImageViewBitmap(") == true
        }
        val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        fun reference(index: Int) = (instructions[index] as? ReferenceInstruction)?.reference?.toString()
        val drawIndex = instructions.indices.single {
            reference(it)?.contains("LocketWidgetTimestamp;->draw(") == true
        }
        assertTrue(drawIndex < image)
        assertTrue(reference(drawIndex)!!.endsWith("Landroid/graphics/RectF;Landroid/graphics/RectF;)Ljava/lang/String;"))
        val draw = instructions[drawIndex] as RegisterRangeInstruction
        assertEquals(7, draw.registerCount)
        fun captures(count: Boolean, streak: Boolean): List<String> = buildList {
            var index = 0
            while (index < drawIndex) {
                val instruction = instructions[index]
                val skip = when (instruction.opcode) {
                    Opcode.IF_LEZ -> !count
                    Opcode.IF_LE -> false
                    Opcode.IF_EQZ -> reference(index - 1) == "Lptg;->d:Z" && !streak
                    else -> false
                }
                if (skip) {
                    index = addresses.binarySearch(addresses[index] + (instruction as OffsetInstruction).codeOffset)
                    continue
                }
                val move = instruction as? TwoRegisterInstruction
                if (instruction.opcode == Opcode.MOVE_OBJECT_FROM16 && move?.registerB == 5) {
                    when (move.registerA - draw.startRegister) {
                        5 -> add("count")
                        6 -> add("streak")
                    }
                }
                index++
            }
        }
        assertEquals(listOf(emptyList(), listOf("count"), listOf("streak"), listOf("count", "streak")),
            listOf(captures(false, false), captures(true, false), captures(false, true), captures(true, true)))
        assertEquals(listOf(64 to 1, 64 to 1, 1 to 64, 64 to 1, 3 to 64),
            instructions.filter { it.opcode == Opcode.MOVE_OBJECT_FROM16 }.take(5).map {
            (it as TwoRegisterInstruction).let { move -> move.registerA to move.registerB }
        })
        assertTrue(instructions.take(image).any {
            (it as? ReferenceInstruction)?.reference?.toString() == "Liwg;->k:Ljava/lang/Long;"
        })
        val saveLabel = instructions[image + 1] as TwoRegisterInstruction
        assertEquals(12 to 5, saveLabel.registerA to saveLabel.registerB)
        val description = instructions[image + 3] as FiveRegisterInstruction
        assertTrue((description as ReferenceInstruction).reference.toString().contains("LocketWidgetTimestamp;->setContentDescription("))
        assertEquals(12, description.registerF)
        val branch = instructions[image + 2] as OffsetInstruction
        assertEquals(branch.codeUnits, branch.codeOffset)
    }

    // =========================================================================
    // 7. LocketCameraFilmStylePatch: wrapPreviewSurfaceProvider
    // =========================================================================

    @Test
    fun `wrapPreviewSurfaceProvider wraps 4-bit providerRegister 4 and throws PatchException for providerRegister 16`() {
        val validMethod = buildMutableMethod(
            definingClass = "LCameraBinder;",
            name = "bind",
            registerCount = 8,
            smaliBody = """
                invoke-virtual {v2}, Landroidx/camera/view/PreviewView;->getSurfaceProvider()Landroidx/camera/core/Preview${'$'}SurfaceProvider;
                move-result-object v4
                return-void
            """.trimIndent(),
        )

        wrapPreviewSurfaceProvider(validMethod)

        val insns = validMethod.instructions.toList()
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[0].opcode)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[1].opcode)

        val wrapInvoke = insns[2]
        assertEquals(Opcode.INVOKE_STATIC, wrapInvoke.opcode)
        assertEquals(
            "Lme/toidicakhia/extension/locket/camera/LocketPreviewWarp;->wrapPreviewSurfaceProvider(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            (wrapInvoke as ReferenceInstruction).reference.toString(),
        )
        assertEquals(2 to 4, (wrapInvoke as FiveRegisterInstruction).let { it.registerC to it.registerD })

        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[3].opcode)
        assertEquals(4, (insns[3] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.CHECK_CAST, insns[4].opcode)
        assertEquals(4, (insns[4] as OneRegisterInstruction).registerA)
        assertEquals("Landroidx/camera/core/Preview\$SurfaceProvider;",
            (insns[4] as ReferenceInstruction).reference.toString())
        assertEquals(Opcode.RETURN_VOID, insns[5].opcode)

        // High provider register v16 exceeds 4-bit invoke-static limit -> must throw PatchException.
        val overflowMethod = buildMutableMethod(
            definingClass = "LCameraBinder;",
            name = "bindOverflow",
            registerCount = 20,
            smaliBody = """
                invoke-virtual {v2}, Landroidx/camera/view/PreviewView;->getSurfaceProvider()Landroidx/camera/core/Preview${'$'}SurfaceProvider;
                move-result-object v16
                return-void
            """.trimIndent(),
        )

        val ex = assertFailsWith<PatchException> {
            wrapPreviewSurfaceProvider(overflowMethod)
        }
        assertTrue(ex.message?.contains("v16") == true, "Exception should identify offending register v16")
    }

    // =========================================================================
    // 8. LocketSharedPatches: isRegisterClobbered, isBooleanSettingWrite,
    //    isLocalRegisterDeadAfter, findDeadLowLocalRegister
    // =========================================================================

    @Test
    fun `isRegisterClobbered rejects direct writes and wide writes to targetReg minus 1`() {
        val method = buildMutableMethod(
            registerCount = 8,
            smaliBody = """
                const-wide/16 v2, 0x1
                const/4 v5, 0x0
                return-void
            """.trimIndent(),
        )
        val insns = method.instructions.toList()

        assertTrue(isRegisterClobbered(insns, 0, 1, 2), "Wide write to v2 clobbers v2")
        assertTrue(isRegisterClobbered(insns, 0, 1, 3), "Wide write to v2 clobbers high half v3")
        assertFalse(isRegisterClobbered(insns, 0, 1, 4), "Wide write to v2 does not clobber v4")
        assertTrue(isRegisterClobbered(insns, 1, 2, 5), "Narrow write to v5 clobbers v5")
    }

    @Test
    fun `isBooleanSettingWrite accepts boolean writes and rejects object or non-boolean constants`() {
        val method = buildMutableMethod(
            registerCount = 8,
            smaliBody = """
                const/4 v1, 0x1
                const/4 v1, 0x2
                iget-boolean v1, v0, LHolder;->flag:Z
                iget-object v1, v0, LHolder;->obj:Ljava/lang/Object;
                move-result v1
                return-void
            """.trimIndent(),
        )
        val insns = method.instructions.toList()

        assertTrue(isBooleanSettingWrite(insns[0], 1))
        assertFalse(isBooleanSettingWrite(insns[1], 1))
        assertTrue(isBooleanSettingWrite(insns[2], 1))
        assertFalse(isBooleanSettingWrite(insns[3], 1))
        assertTrue(isBooleanSettingWrite(insns[4], 1))
    }

    @Test
    fun `findDeadLowLocalRegister prefers v2 when dead and skips live or parameter registers`() {
        val deadV2 = buildMutableMethod(
            registerCount = 6,
            parameters = listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "arg")),
            smaliBody = """
                const/4 v2, 0x0
                return-void
            """.trimIndent(),
        )
        assertEquals(2, findDeadLowLocalRegister(deadV2, deadV2.instructions.toList(), 0, preferred = 2))

        val liveV2 = buildMutableMethod(
            returnType = "I",
            registerCount = 6,
            parameters = listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "arg")),
            smaliBody = """
                if-eqz v0, :use_v2
                const/4 v2, 0x0
                return v2
                :use_v2
                return v2
            """.trimIndent(),
        )
        assertFalse(isLocalRegisterDeadAfter(liveV2, liveV2.instructions.toList(), 0, 2))
        assertEquals(1,
            findDeadLowLocalRegister(liveV2, liveV2.instructions.toList(), 0, preferred = 2, excluded = setOf(0)))
    }

    @Test
    fun `isLocalRegisterDeadAfter rejects wide reads and registers overwritten only on one branch`() {
        val wideRead = buildMutableMethod(
            registerCount = 6,
            smaliBody = """
                iput-wide v2, v0, LHolder;->ts:J
                return-void
            """.trimIndent(),
        )
        assertFalse(isLocalRegisterDeadAfter(wideRead, wideRead.instructions.toList(), 0, 3),
            "iput-wide v2 reads high half v3")

        val partialOverwrite = buildMutableMethod(
            returnType = "I",
            registerCount = 6,
            smaliBody = """
                const/4 v1, 0x0
                const/4 v2, 0x1
                if-eqz v1, :keep
                const/4 v2, 0x0
                :keep
                return v2
            """.trimIndent(),
        )
        assertFalse(isLocalRegisterDeadAfter(partialOverwrite, partialOverwrite.instructions.toList(), 2, 2),
            "v2 is still read on the :keep branch")
    }
}
