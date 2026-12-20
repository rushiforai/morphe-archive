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
// Fix History swipe stall caused by outer home VerticalPager overscroll lock.

package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHomePagerContainerFingerprint
import me.toidicakhia.patches.locket.LocketHomePagerNestedScrollPreFlingFingerprint
import me.toidicakhia.patches.locket.LocketScrollableStartDragImmediatelyFingerprint
import me.toidicakhia.patches.locket.LocketVerticalPagerHelperFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val OVERSCROLL_FACTORY_REF = "Lt1b;->b(Lso6;)Ls1b;"
private const val PAGER_FLING_BEHAVIOR_REF = "Ldu7;->x(Lg4b;Ly3b;Lvj5;Lso6;II)Lzhf;"
private const val DEFAULT_NESTED_SCROLL_REF = "Ldu7;->J(Lg4b;Lrya;Lso6;I)Le44;"
private const val SNAPPY_SPRING_FACTORY_REF = "Lzh8;->Q()Liue;"
private const val SPRING_SPEC_TYPE = "Liue;"
private const val SPRING_SPEC_INIT_REF = "Liue;-><init>(FFLjava/lang/Object;)V"
private const val FLOAT_VALUE_OF_REF = "Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;"
private const val HOME_PAGER_NESTED_SCROLL_TYPE = "Lxu7;"
private const val HOME_PAGER_NESTED_SCROLL_INIT_REF = "Lxu7;-><init>(Lf44;Lzhf;)V"

private const val SCROLLING_LOGIC_FIELD_REF = "Lsxd;->e1:Lcyd;"
private const val SCROLLABLE_STATE_FIELD_REF = "Lcyd;->a:Ltxd;"
private const val OVERSCROLL_EFFECT_FIELD_REF = "Lcyd;->b:Ls1b;"
private const val OVERSCROLL_IS_IN_PROGRESS_REF = "Ls1b;->c()Z"
private const val ORIENTATION_FIELD_REF = "Lcyd;->d:Lrya;"
private const val IS_SCROLL_IN_PROGRESS_REF = "Ltxd;->a()Z"
private const val PAGER_STATE_SUBCLASS_TYPE = "Lf44;"
private const val PAGER_STATE_BASE_TYPE = "Lg4b;"
private const val TARGET_PAGE_FIELD_REF = "Lg4b;->r:Lc5b;"
private const val INT_STATE_GET_REF = "Lc5b;->h()I"
private const val ENUM_ORDINAL_REF = "Ljava/lang/Enum;->ordinal()I"

private const val HOME_PAGER_STATE_FIELD_REF = "Lxu7;->a:Lf44;"
private const val PAGER_SCROLL_POSITION_FIELD_REF = "Lg4b;->e:Lgx;"
private const val VELOCITY_GET_Y_REF = "Lchg;->e(J)F"
private const val VELOCITY_BOX_REF = "Lchg;->a(J)Lchg;"

private const val DEFAULT_FLING_MASK = 0x1e
private const val CUSTOM_SPRING_FLING_MASK = 0x16
private const val NESTED_SCROLL_DEFAULT_BIT = 0x800
private const val SPRING_DAMPING_NO_BOUNCY_BITS = 0x3f800000 // 1.0f
private const val HISTORY_SPRING_STIFFNESS_BITS = 0x44bb8000 // 1500.0f
private const val STOCK_PRE_FLING_DEADZONE_BITS = 0x38d1b717 // 1e-4f
private const val PATCHED_PRE_FLING_DEADZONE_BITS = 0x3ca3d70a // 0.02f

@Suppress("unused")
val locketFixHistorySwipeStallPatch = bytecodePatch(
    name = "Fix history swipe stall",
    description = "Fixes rapid upward swipes in History stalling or stopping by disabling " +
        "overscroll stretch on the outer Camera/History pager, tightening settle springs " +
        "(815.67f on the outer pager, 1500f critically damped on the History pager), raising " +
        "the nested-scroll pre-fling deadzone, and letting mid-settle catches pass through " +
        "without freezing momentum.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)

    execute {
        // ---------------------------------------------------------------------
        // Hooks 1 & 2A: Lav7;->f (VerticalPager wrapper)
        //   Two callers exist in Locket 2.5.2:
        //     - "home-vertical-pager"  (Lqt7.f): p8 = Lgu7, (p15 & 0x800) == 0
        //     - "history-viewer-pager" (Lao7.a): p8 = null, (p15 & 0x800) != 0
        //   Applied bottom-to-top so Hook 1's insertion does not shift Hook 2A's index.
        // ---------------------------------------------------------------------
        val pagerMethod = LocketVerticalPagerHelperFingerprint.matchSingle().method
        val pagerInsns = pagerMethod.instructions.toList()

        // Locate Hook 1 site: `invoke-static {v3}, Lt1b;->b(Lso6;)Ls1b;` + `move-result-object v13`.
        val overscrollCallIdx = pagerInsns.indices.firstOrNull { idx ->
            pagerInsns[idx].opcode == Opcode.INVOKE_STATIC &&
                (pagerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == OVERSCROLL_FACTORY_REF
        } ?: throw PatchException("Could not locate $OVERSCROLL_FACTORY_REF in Lav7;->f.")

        val overscrollMoveInsn = pagerInsns.getOrNull(overscrollCallIdx + 1)
        if (overscrollMoveInsn == null || overscrollMoveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after $OVERSCROLL_FACTORY_REF in Lav7;->f.")
        }
        val overscrollReg = (overscrollMoveInsn as OneRegisterInstruction).registerA

        // Locate the preceding `Ldia;` resolution:
        //   and-int/lit16 v5, v7, 0x800
        //   if-eqz v5, :caller_supplied
        //   ... invoke-static ..., Ldu7;->J(...)Le44; / move-result-object v5 ... goto :after
        //   :caller_supplied
        //   move-object v5, v14
        val defaultConnCallIdx = (0 until overscrollCallIdx).lastOrNull { idx ->
            pagerInsns[idx].opcode == Opcode.INVOKE_STATIC &&
                (pagerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == DEFAULT_NESTED_SCROLL_REF
        } ?: throw PatchException("Could not locate $DEFAULT_NESTED_SCROLL_REF before overscroll in Lav7;->f.")

        val defaultConnMoveIdx = (defaultConnCallIdx + 1 until overscrollCallIdx).lastOrNull { idx ->
            pagerInsns[idx].opcode == Opcode.MOVE_OBJECT
        } ?: throw PatchException("Could not locate caller Lwga move-object in Lav7;->f.")
        val connMoveInsn = pagerInsns[defaultConnMoveIdx] as TwoRegisterInstruction
        val connReg = connMoveInsn.registerA
        val paramConnReg = connMoveInsn.registerB

        val defaultConnResultInsn = pagerInsns.getOrNull(defaultConnCallIdx + 1)
        if (defaultConnResultInsn?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            (defaultConnResultInsn as OneRegisterInstruction).registerA != connReg
        ) {
            throw PatchException("Resolved Lwga register mismatch (expected v$connReg) in Lav7;->f.")
        }

        val defaultMaskTestIdx = (maxOf(0, defaultConnCallIdx - 8) until defaultConnCallIdx).lastOrNull { idx ->
            val insn = pagerInsns[idx]
            insn.opcode == Opcode.AND_INT_LIT16 &&
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == NESTED_SCROLL_DEFAULT_BIT
        } ?: throw PatchException("Could not locate 0x800 default-mask test before $DEFAULT_NESTED_SCROLL_REF in Lav7;->f.")
        val defaultMaskReg = (pagerInsns[defaultMaskTestIdx] as TwoRegisterInstruction).registerB

        // Confirm defaultMaskReg (v7) is dead between `move-result-object v13` and its unconditional
        // overwrite (`move-object v7, v12` at @0104) with no intervening reads.
        val defaultMaskOverwriteIdx = (overscrollCallIdx + 2..minOf(pagerInsns.lastIndex, overscrollCallIdx + 10))
            .firstOrNull { idx ->
                val insn = pagerInsns[idx]
                insn.opcode == Opcode.MOVE_OBJECT &&
                    (insn as TwoRegisterInstruction).registerA == defaultMaskReg &&
                    insn.registerB != defaultMaskReg
            } ?: throw PatchException("Could not confirm dead scratch register v$defaultMaskReg after overscroll in Lav7;->f.")
        val defaultMaskReadBeforeOverwrite = (overscrollCallIdx + 2 until defaultMaskOverwriteIdx).any { idx ->
            referencesRegister(pagerInsns[idx], defaultMaskReg)
        }
        if (defaultMaskReadBeforeOverwrite) {
            throw PatchException("Register v$defaultMaskReg is unexpectedly read before overwrite in Lav7;->f.")
        }

        if (overscrollReg > 15 || connReg > 15 || paramConnReg > 15 || defaultMaskReg > 15 ||
            defaultMaskReg == connReg || defaultMaskReg == overscrollReg
        ) {
            throw PatchException(
                "Unexpected register layout for Hook 1 in Lav7;->f: " +
                    "overscroll=v$overscrollReg, conn=v$connReg, paramConn=v$paramConnReg, mask=v$defaultMaskReg."
            )
        }

        // Locate Hook 2A site: `invoke-static/range {v0..v5}, Ldu7;->x(...)Lzhf;` before Hook 1.
        val pagerFlingCallIdx = (0 until defaultMaskTestIdx).lastOrNull { idx ->
            pagerInsns[idx].opcode == Opcode.INVOKE_STATIC_RANGE &&
                (pagerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == PAGER_FLING_BEHAVIOR_REF
        } ?: throw PatchException("Could not locate $PAGER_FLING_BEHAVIOR_REF in Lav7;->f.")

        val pagerFlingRange = pagerInsns[pagerFlingCallIdx] as RegisterRangeInstruction
        if (pagerFlingRange.registerCount != 6) {
            throw PatchException("Expected 6 range registers for $PAGER_FLING_BEHAVIOR_REF in Lav7;->f.")
        }
        val pagerSnapDistArgReg = pagerFlingRange.startRegister + 1
        val pagerSpringArgReg = pagerFlingRange.startRegister + 2
        val pagerDefaultArgReg = pagerFlingRange.startRegister + 5

        val hasStockDefaultMaskInHelper = (maxOf(0, pagerFlingCallIdx - 8) until pagerFlingCallIdx).any { idx ->
            val insn = pagerInsns[idx]
            insn.opcode == Opcode.CONST_16 &&
                (insn as OneRegisterInstruction).registerA == pagerDefaultArgReg &&
                (insn as NarrowLiteralInstruction).narrowLiteral == DEFAULT_FLING_MASK
        }
        if (!hasStockDefaultMaskInHelper) {
            throw PatchException("Expected const/16 v$pagerDefaultArgReg, 0x1e before $PAGER_FLING_BEHAVIOR_REF in Lav7;->f.")
        }

        val stockNullSnapDistIdx = (maxOf(0, pagerFlingCallIdx - 8) until pagerFlingCallIdx).lastOrNull { idx ->
            val insn = pagerInsns[idx]
            insn.opcode == Opcode.CONST_4 &&
                (insn as OneRegisterInstruction).registerA == pagerSnapDistArgReg &&
                (insn as NarrowLiteralInstruction).narrowLiteral == 0
        } ?: throw PatchException(
            "Expected const/4 v$pagerSnapDistArgReg, 0x0 before $PAGER_FLING_BEHAVIOR_REF in Lav7;->f."
        )
        val snapDistModifiedBeforeCall = (stockNullSnapDistIdx + 1 until pagerFlingCallIdx).any { idx ->
            writesRegister(pagerInsns[idx], pagerSnapDistArgReg)
        }
        if (snapDistModifiedBeforeCall ||
            pagerSnapDistArgReg > 15 ||
            pagerSpringArgReg > 15 ||
            pagerDefaultArgReg > 15
        ) {
            throw PatchException(
                "Unexpected fling argument register layout in Lav7;->f: " +
                    "snapDist=v$pagerSnapDistArgReg, spring=v$pagerSpringArgReg, default=v$pagerDefaultArgReg."
            )
        }

        // Confirm dead scratch register v6 (copied from p14 `$changed` at entry, last read by
        // `and-int/lit8 v2, v6, 0x1` before defaults branch, unconditionally overwritten by
        // `move/from16 v6, v28` before `Lek7;->d`).
        val changedBitTestIdx = (0 until pagerFlingCallIdx).lastOrNull { idx ->
            val insn = pagerInsns[idx]
            insn.opcode == Opcode.AND_INT_LIT8 &&
                (insn as NarrowLiteralInstruction).narrowLiteral == 1 &&
                (insn as TwoRegisterInstruction).registerB !in
                pagerFlingRange.startRegister until (pagerFlingRange.startRegister + pagerFlingRange.registerCount)
        } ?: throw PatchException("Could not locate dead changed-mask scratch register in Lav7;->f.")
        val flingScratchReg = (pagerInsns[changedBitTestIdx] as TwoRegisterInstruction).registerB

        val flingScratchOverwriteIdx = (pagerFlingCallIdx + 1..pagerInsns.lastIndex).firstOrNull { idx ->
            val insn = pagerInsns[idx]
            insn.opcode == Opcode.MOVE_FROM16 &&
                (insn as TwoRegisterInstruction).registerA == flingScratchReg &&
                insn.registerB != flingScratchReg
        } ?: throw PatchException("Could not confirm dead scratch register v$flingScratchReg overwrite in Lav7;->f.")
        val flingScratchUsedAfterTest = (changedBitTestIdx + 1 until flingScratchOverwriteIdx).any { idx ->
            referencesRegister(pagerInsns[idx], flingScratchReg)
        }
        if (flingScratchUsedAfterTest ||
            flingScratchReg > 15 ||
            flingScratchReg == defaultMaskReg ||
            flingScratchReg == paramConnReg ||
            flingScratchReg in pagerFlingRange.startRegister until (pagerFlingRange.startRegister + pagerFlingRange.registerCount)
        ) {
            throw PatchException(
                "Register v$flingScratchReg is not a safe dead scratch register for Hook 2A in Lav7;->f."
            )
        }

        // Apply Hook 1 (after `Lt1b;->b` + `move-result-object`, preserving Compose slot table).
        pagerMethod.addInstructions(
            overscrollCallIdx + 2,
            """
                instance-of v$defaultMaskReg, v$connReg, $HOME_PAGER_NESTED_SCROLL_TYPE
                if-eqz v$defaultMaskReg, :keep_overscroll
                const/4 v$overscrollReg, 0x0
                :keep_overscroll
                nop
            """.trimIndent()
        )

        // Apply Hook 2A (before `Ldu7;->x`):
        //   - "home-vertical-pager"  ((v7 & 0x800) == 0 && v14 instanceof Lgu7):
        //     Lzh8;->S() (815.67f, dampingRatio=1.0f, visibilityThreshold=1.0f) + defaultMask=0x16.
        //   - "history-viewer-pager" ((v7 & 0x800) != 0):
        //     new Lqse(1.0f, 1500.0f, Float.valueOf(1.0f)) + defaultMask=0x16.
        //     Uses dead scratch v6 plus fling args v1 (restored to 0), v2, v5 (set to 0x16).
        pagerMethod.addInstructions(
            pagerFlingCallIdx,
            """
                and-int/lit16 v$flingScratchReg, v$defaultMaskReg, 0x800
                if-nez v$flingScratchReg, :history_pager_spring
                instance-of v$flingScratchReg, v$paramConnReg, $HOME_PAGER_NESTED_SCROLL_TYPE
                if-eqz v$flingScratchReg, :keep_default_spring
                invoke-static {}, $SNAPPY_SPRING_FACTORY_REF
                move-result-object v$pagerSpringArgReg
                const/16 v$pagerDefaultArgReg, 0x${CUSTOM_SPRING_FLING_MASK.toString(16)}
                goto :keep_default_spring
                :history_pager_spring
                const/high16 v$flingScratchReg, 0x${SPRING_DAMPING_NO_BOUNCY_BITS.toString(16)}
                invoke-static/range {v$flingScratchReg .. v$flingScratchReg}, $FLOAT_VALUE_OF_REF
                move-result-object v$pagerDefaultArgReg
                new-instance v$pagerSpringArgReg, $SPRING_SPEC_TYPE
                const v$pagerSnapDistArgReg, 0x${HISTORY_SPRING_STIFFNESS_BITS.toString(16)}
                invoke-direct {v$pagerSpringArgReg, v$flingScratchReg, v$pagerSnapDistArgReg, v$pagerDefaultArgReg}, $SPRING_SPEC_INIT_REF
                const/4 v$pagerSnapDistArgReg, 0x0
                const/16 v$pagerDefaultArgReg, 0x${CUSTOM_SPRING_FLING_MASK.toString(16)}
                :keep_default_spring
                nop
            """.trimIndent()
        )

        // ---------------------------------------------------------------------
        // Hook 2B: Lyu7;->c — Snappy settle spring Lzh8;->S() for Lgu7's flingBehavior
        //   Lyu7;->c calls Ldu7;->x twice:
        //     1st (@03b5, defaultMask=0x1e): vertical pager flingBehavior passed to Lgu7.<init>
        //     2nd (@03cc, defaultMask=0x16): horizontal pager flingBehavior (already custom spring)
        //   Target ONLY the 0x1e call feeding Lgu7.<init>.
        // ---------------------------------------------------------------------
        val homeContainerMethod = LocketHomePagerContainerFingerprint.matchSingle().method
        val homeInsns = homeContainerMethod.instructions.toList()

        val homeVerticalFlingIdx = homeInsns.indices.firstOrNull { idx ->
            val insn = homeInsns[idx]
            if (insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@firstOrNull false
            if ((insn as? ReferenceInstruction)?.reference?.toString() != PAGER_FLING_BEHAVIOR_REF) {
                return@firstOrNull false
            }
            val range = insn as RegisterRangeInstruction
            if (range.registerCount != 6) return@firstOrNull false
            val defaultReg = range.startRegister + 5
            val hasDefaultMask = (maxOf(0, idx - 16) until idx).any { prevIdx ->
                val prev = homeInsns[prevIdx]
                prev.opcode == Opcode.CONST_16 &&
                    (prev as OneRegisterInstruction).registerA == defaultReg &&
                    (prev as NarrowLiteralInstruction).narrowLiteral == DEFAULT_FLING_MASK
            }
            val feedsHomeNestedScroll = (idx + 1..minOf(homeInsns.lastIndex, idx + 40)).any { nextIdx ->
                homeInsns[nextIdx].opcode == Opcode.INVOKE_DIRECT &&
                    (homeInsns[nextIdx] as? ReferenceInstruction)?.reference?.toString() == HOME_PAGER_NESTED_SCROLL_INIT_REF
            }
            hasDefaultMask && feedsHomeNestedScroll
        } ?: throw PatchException("Could not locate vertical-pager $PAGER_FLING_BEHAVIOR_REF call in Lyu7;->c.")

        val homeFlingRange = homeInsns[homeVerticalFlingIdx] as RegisterRangeInstruction
        val homeSpringArgReg = homeFlingRange.startRegister + 2
        val homeDefaultArgReg = homeFlingRange.startRegister + 5

        // Verify homeSpringArgReg (v4) and homeDefaultArgReg (v7) are overwritten before any read
        // after Ldu7;->x (immediately reused to set up the horizontal pager's Ldu7;->x call).
        val homeSpringOverwrittenCleanly = isOverwrittenBeforeRead(
            homeInsns,
            homeVerticalFlingIdx + 1,
            minOf(homeInsns.lastIndex, homeVerticalFlingIdx + 12),
            homeSpringArgReg
        )
        val homeDefaultOverwrittenCleanly = isOverwrittenBeforeRead(
            homeInsns,
            homeVerticalFlingIdx + 1,
            minOf(homeInsns.lastIndex, homeVerticalFlingIdx + 12),
            homeDefaultArgReg
        )
        if (!homeSpringOverwrittenCleanly || !homeDefaultOverwrittenCleanly) {
            throw PatchException(
                "Could not confirm v$homeSpringArgReg / v$homeDefaultArgReg are dead after $PAGER_FLING_BEHAVIOR_REF in Lyu7;->c."
            )
        }

        homeContainerMethod.addInstructions(
            homeVerticalFlingIdx,
            """
                invoke-static {}, $SNAPPY_SPRING_FACTORY_REF
                move-result-object v$homeSpringArgReg
                const/16 v$homeDefaultArgReg, 0x${CUSTOM_SPRING_FLING_MASK.toString(16)}
            """.trimIndent()
        )

        // ---------------------------------------------------------------------
        // Hooks 3 & 5: Lxu7;->T (onPreFling)
        //   Hook 3 (at deadzoneIdx): Raise residual deadzone 1e-4f -> 0.02f.
        //   Hook 5 (at pagerStateLoadIdx + 1): When the outer pager is settling
        //     toward Page 1 (Lz2b.r.h() == 1) and the user flings upward
        //     (Lpeg.e(available) < 0f), return Velocity.Zero so the History
        //     feed keeps 100% of Swipe #1's upward fling velocity.
        //   Applied bottom-to-top so Hook 5's insertion does not shift Hook 3's index.
        // ---------------------------------------------------------------------
        val preFlingMethod = LocketHomePagerNestedScrollPreFlingFingerprint.matchSingle().method
        val preFlingInsns = preFlingMethod.instructions.toList()

        val deadzoneIdx = preFlingInsns.indices.firstOrNull { idx ->
            val insn = preFlingInsns[idx]
            insn.opcode == Opcode.CONST &&
                (insn as NarrowLiteralInstruction).narrowLiteral == STOCK_PRE_FLING_DEADZONE_BITS &&
                preFlingInsns.getOrNull(idx + 1)?.opcode == Opcode.CMPG_FLOAT
        } ?: throw PatchException(
            "Could not locate 1e-4f (0x38d1b717) deadzone constant before cmpg-float in Lxu7;->T."
        )
        val deadzoneReg = (preFlingInsns[deadzoneIdx] as OneRegisterInstruction).registerA

        val pagerStateLoadIdx = (0 until deadzoneIdx).lastOrNull { idx ->
            preFlingInsns[idx].opcode == Opcode.IGET_OBJECT &&
                (preFlingInsns[idx] as? ReferenceInstruction)?.reference?.toString() == HOME_PAGER_STATE_FIELD_REF
        } ?: throw PatchException("Could not locate $HOME_PAGER_STATE_FIELD_REF load in Lxu7;->T.")
        val pagerStateLoadInsn = preFlingInsns[pagerStateLoadIdx] as TwoRegisterInstruction
        val pagerStateReg = pagerStateLoadInsn.registerA
        val thisReg = pagerStateLoadInsn.registerB

        val scrollPosLoadInsn = preFlingInsns.getOrNull(pagerStateLoadIdx + 1)
        if (scrollPosLoadInsn?.opcode != Opcode.IGET_OBJECT ||
            (scrollPosLoadInsn as? ReferenceInstruction)?.reference?.toString() != PAGER_SCROLL_POSITION_FIELD_REF ||
            (scrollPosLoadInsn as TwoRegisterInstruction).registerB != pagerStateReg
        ) {
            throw PatchException(
                "Expected $PAGER_SCROLL_POSITION_FIELD_REF load right after $HOME_PAGER_STATE_FIELD_REF in Lxu7;->T."
            )
        }
        val offsetScratchReg = scrollPosLoadInsn.registerA

        val deadzoneReadBeforeConst = (pagerStateLoadIdx + 1 until deadzoneIdx).any { idx ->
            referencesRegister(preFlingInsns[idx], deadzoneReg)
        }
        if (deadzoneReadBeforeConst) {
            throw PatchException("Register v$deadzoneReg is unexpectedly used before deadzone const in Lxu7;->T.")
        }

        val oneConstIdx = (0 until pagerStateLoadIdx).lastOrNull { idx ->
            val insn = preFlingInsns[idx]
            insn.opcode == Opcode.CONST_4 &&
                (insn as NarrowLiteralInstruction).narrowLiteral == 1
        } ?: throw PatchException("Could not locate const/4 0x1 register before $HOME_PAGER_STATE_FIELD_REF in Lxu7;->T.")
        val oneConstReg = (preFlingInsns[oneConstIdx] as OneRegisterInstruction).registerA
        val oneConstOverwritten = (oneConstIdx + 1..pagerStateLoadIdx).any { idx ->
            writesRegister(preFlingInsns[idx], oneConstReg)
        }
        if (oneConstOverwritten) {
            throw PatchException("Register v$oneConstReg (const 1) is overwritten before Hook 5 site in Lxu7;->T.")
        }

        val velocityGetYIdx = (deadzoneIdx + 1..preFlingInsns.lastIndex).firstOrNull { idx ->
            preFlingInsns[idx].opcode == Opcode.INVOKE_STATIC &&
                (preFlingInsns[idx] as? ReferenceInstruction)?.reference?.toString() == VELOCITY_GET_Y_REF
        } ?: throw PatchException("Could not locate $VELOCITY_GET_Y_REF call in Lxu7;->T.")
        val velocityGetYInsn = preFlingInsns[velocityGetYIdx] as FiveRegisterInstruction
        if (velocityGetYInsn.registerCount != 2) {
            throw PatchException("Expected 2 argument registers for $VELOCITY_GET_Y_REF in Lxu7;->T.")
        }
        val availableLoReg = velocityGetYInsn.registerC
        val availableHiReg = velocityGetYInsn.registerD

        if (pagerStateReg > 15 || thisReg > 15 || offsetScratchReg > 15 || deadzoneReg > 15 ||
            oneConstReg > 15 || availableLoReg > 15 || availableHiReg > 15 ||
            availableHiReg != availableLoReg + 1 || thisReg + 1 != availableLoReg ||
            offsetScratchReg == deadzoneReg || offsetScratchReg == oneConstReg ||
            offsetScratchReg == pagerStateReg || offsetScratchReg == thisReg ||
            offsetScratchReg == availableLoReg || offsetScratchReg == availableHiReg ||
            deadzoneReg == oneConstReg || deadzoneReg == pagerStateReg || deadzoneReg == thisReg ||
            deadzoneReg == availableLoReg || deadzoneReg == availableHiReg
        ) {
            throw PatchException(
                "Unexpected register layout for Hook 5 in Lxu7;->T: " +
                    "this=v$thisReg, avail=v$availableLoReg..v$availableHiReg, pager=v$pagerStateReg, " +
                    "one=v$oneConstReg, scratch=v$offsetScratchReg, deadzone=v$deadzoneReg."
            )
        }

        // Apply Hook 3 first (higher instruction index).
        preFlingMethod.replaceInstruction(
            deadzoneIdx,
            "const v$deadzoneReg, 0x${PATCHED_PRE_FLING_DEADZONE_BITS.toString(16)}"
        )

        // Apply Hook 5 second (lower instruction index, right after `iget-object v13, v10, Lxu7;->a:Lf44;`).
        preFlingMethod.addInstructions(
            pagerStateLoadIdx + 1,
            """
                iget-object v$offsetScratchReg, v$pagerStateReg, $TARGET_PAGE_FIELD_REF
                if-eqz v$offsetScratchReg, :check_deadzone
                invoke-virtual/range {v$offsetScratchReg .. v$offsetScratchReg}, $INT_STATE_GET_REF
                move-result v$offsetScratchReg
                if-ne v$offsetScratchReg, v$oneConstReg, :check_deadzone
                invoke-static {v$availableLoReg, v$availableHiReg}, $VELOCITY_GET_Y_REF
                move-result v$offsetScratchReg
                const/4 v$deadzoneReg, 0x0
                cmpg-float v$offsetScratchReg, v$offsetScratchReg, v$deadzoneReg
                if-gez v$offsetScratchReg, :check_deadzone
                const-wide/16 v$thisReg, 0x0
                invoke-static {v$thisReg, v$availableLoReg}, $VELOCITY_BOX_REF
                move-result-object v$thisReg
                return-object v$thisReg
                :check_deadzone
                nop
            """.trimIndent()
        )

        // ---------------------------------------------------------------------
        // Hook 4: Lsxd;->F1()Z (ScrollableNode.startDragImmediately)
        //   When isScrollInProgress is true on a Vertical Lp34 PagerState
        //   without active overscroll (Lqwd.b == null || !Lqwd.b.c()) AND it
        //   is settling toward page >= 1 (Lz2b.r.h() > 0), return false so
        //   PointerEventPass.Initial does not steal DOWN from History or freeze
        //   mid-settle momentum during touch slop:
        //     - "home-vertical-pager" ({0, 1}): r > 0 === r == 1 (1 -> 0 intact).
        //     - "history-viewer-pager": preserves StretchOverscrollEffect when
        //       Lqwd.b.c() == true, and avoids 1-4f DOWN freeze on forward catches.
        //   Uses only the stock 2 registers (v0, v1) with zero outs increase.
        // ---------------------------------------------------------------------
        val startDragMethod = LocketScrollableStartDragImmediatelyFingerprint.matchSingle().method
        val startDragInsns = startDragMethod.instructions.toList()

        if (startDragInsns.size < 5) {
            throw PatchException("Unexpectedly short instruction list (${startDragInsns.size}) in Lsxd;->F1()Z.")
        }
        val loadLogicInsn = startDragInsns[0]
        val loadStateInsn = startDragInsns[1]
        val callInProgressInsn = startDragInsns[2]
        val moveInProgressInsn = startDragInsns[3]
        val branchInProgressInsn = startDragInsns[4]

        if (loadLogicInsn.opcode != Opcode.IGET_OBJECT ||
            (loadLogicInsn as? ReferenceInstruction)?.reference?.toString() != SCROLLING_LOGIC_FIELD_REF
        ) {
            throw PatchException("Expected $SCROLLING_LOGIC_FIELD_REF at index 0 of Lsxd;->F1()Z.")
        }
        val qwdReg = (loadLogicInsn as OneRegisterInstruction).registerA

        if (loadStateInsn.opcode != Opcode.IGET_OBJECT ||
            (loadStateInsn as? ReferenceInstruction)?.reference?.toString() != SCROLLABLE_STATE_FIELD_REF ||
            (loadStateInsn as TwoRegisterInstruction).registerB != qwdReg
        ) {
            throw PatchException("Expected $SCROLLABLE_STATE_FIELD_REF at index 1 of Lsxd;->F1()Z.")
        }
        if (callInProgressInsn.opcode != Opcode.INVOKE_INTERFACE ||
            (callInProgressInsn as? ReferenceInstruction)?.reference?.toString() != IS_SCROLL_IN_PROGRESS_REF
        ) {
            throw PatchException("Expected $IS_SCROLL_IN_PROGRESS_REF at index 2 of Lsxd;->F1()Z.")
        }
        if (moveInProgressInsn.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Expected move-result at index 3 of Lsxd;->F1()Z.")
        }
        val scratchReg = (moveInProgressInsn as OneRegisterInstruction).registerA

        if (branchInProgressInsn.opcode != Opcode.IF_NEZ ||
            (branchInProgressInsn as OneRegisterInstruction).registerA != scratchReg
        ) {
            throw PatchException("Expected if-nez v$scratchReg at index 4 of Lsxd;->F1()Z.")
        }
        if (qwdReg == scratchReg || qwdReg > 15 || scratchReg > 15) {
            throw PatchException(
                "Unexpected register layout for Hook 4 in Lsxd;->F1()Z: qwd=v$qwdReg, scratch=v$scratchReg."
            )
        }

        startDragMethod.addInstructions(
            4,
            """
                if-eqz v$scratchReg, :stock_not_scrolling
                iget-object v$scratchReg, v$qwdReg, $OVERSCROLL_EFFECT_FIELD_REF
                if-eqz v$scratchReg, :check_orientation
                invoke-interface/range {v$scratchReg .. v$scratchReg}, $OVERSCROLL_IS_IN_PROGRESS_REF
                move-result v$scratchReg
                if-nez v$scratchReg, :return_true
                :check_orientation
                iget-object v$scratchReg, v$qwdReg, $ORIENTATION_FIELD_REF
                if-eqz v$scratchReg, :return_true
                invoke-virtual/range {v$scratchReg .. v$scratchReg}, $ENUM_ORDINAL_REF
                move-result v$scratchReg
                if-nez v$scratchReg, :return_true
                iget-object v$qwdReg, v$qwdReg, $SCROLLABLE_STATE_FIELD_REF
                instance-of v$scratchReg, v$qwdReg, $PAGER_STATE_SUBCLASS_TYPE
                if-eqz v$scratchReg, :return_true
                check-cast v$qwdReg, $PAGER_STATE_BASE_TYPE
                iget-object v$qwdReg, v$qwdReg, $TARGET_PAGE_FIELD_REF
                if-eqz v$qwdReg, :return_true
                invoke-virtual/range {v$qwdReg .. v$qwdReg}, $INT_STATE_GET_REF
                move-result v$scratchReg
                if-gtz v$scratchReg, :return_false
                :return_true
                const/4 v$scratchReg, 0x1
                return v$scratchReg
                :return_false
                const/4 v$scratchReg, 0x0
                return v$scratchReg
                :stock_not_scrolling
                nop
            """.trimIndent()
        )
    }
}

private fun writesRegister(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction, reg: Int): Boolean {
    if (!insn.opcode.setsRegister() || insn !is OneRegisterInstruction) return false
    return insn.registerA == reg || (insn.opcode.setsWideRegister() && insn.registerA + 1 == reg)
}

private fun referencesRegister(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction, reg: Int): Boolean {
    if (insn is OneRegisterInstruction && insn.registerA == reg) return true
    if (insn is TwoRegisterInstruction && insn.registerB == reg) return true
    if (insn is com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction && insn.registerC == reg) {
        return true
    }
    if (insn is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction) {
        val count = insn.registerCount
        val regs = intArrayOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
        for (i in 0 until count) {
            if (regs[i] == reg) return true
        }
    }
    if (insn is RegisterRangeInstruction) {
        if (reg in insn.startRegister until (insn.startRegister + insn.registerCount)) return true
    }
    return false
}

internal fun isOverwrittenBeforeRead(
    insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    startIdx: Int,
    endIdx: Int,
    reg: Int
): Boolean {
    for (idx in startIdx..endIdx) {
        val insn = insns[idx]
        if (insn is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) return false
        val isTwoAddr = insn.opcode.name.endsWith("/2addr")
        val writesA = insn.opcode.setsRegister() && !isTwoAddr && insn is OneRegisterInstruction && insn.registerA == reg
        val readsReg = when {
            isTwoAddr && insn is OneRegisterInstruction && insn.registerA == reg -> true
            insn is TwoRegisterInstruction && insn.registerB == reg -> true
            insn is com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction && insn.registerC == reg -> true
            insn is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> {
                val regs = intArrayOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                (0 until insn.registerCount).any { regs[it] == reg }
            }
            insn is RegisterRangeInstruction -> reg in insn.startRegister until (insn.startRegister + insn.registerCount)
            !insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == reg -> true
            else -> false
        }
        if (readsReg) return false
        if (writesA) return true
    }
    return false
}
