/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.patches.locket.history

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ExceptionHandler
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val HISTORY_BRIDGE = "Lme/toidicakhia/extension/locket/history/LocketHistoryBridge;"
private const val QUICK_ACTION_PILL = "Lme/toidicakhia/extension/locket/history/LocketQuickActionPill;"
private const val COMPOSE_BRIDGE = "Lme/toidicakhia/extension/locket/ui/LocketComposeBridge;"
private const val VIEWFINDER_CONTROLS_GROUP_KEY = 0xf5213d67.toInt()
private const val HISTORY_EMPTY_STATE_GROUP_KEY = 0x51a0c1e0
private const val STOCK_EMPTY_STATE_GROUP_KEY = 0x37aa1aa7

/**
 * Shared internal History bridge dependency patch hooking Locket 2.6.2's History feed model
 * (`Ltq7.<init>`), 3-column History Grid (`Lho6.invoke`), active History viewer moment
 * (`Lno7.a` reading `B0:Lhm7;`), and native Jetpack Compose Quick-Action Pills inside
 * `Lxk2.a` (Camera Viewfinder) and `Lno7.a` (History Viewer).
 */
internal val locketHistoryBridgePatch = patch(
    description = "Hooks Locket's History feed, grid, and active moment for Search, Bookmarks, VIP Auto-Save, and native Compose Quick-Action Pills.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketSettingsInitPatch, locketCameraControlsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markHistoryBridgePatchApplied()V")

        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static/range {p0 .. p0}, $QUICK_ACTION_PILL->install(Landroid/app/Activity;)V")

        // 1. Hook Ltq7.<init>(List<Lqi7>)V right after super.<init>() (index 2).
        val feedInitMethod = LocketHistoryFeedInitFingerprint.matchSingle().method
        val feedSuperIdx = feedInitMethod.instructions.toList().indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/Object;-><init>()V"
        }
        if (feedSuperIdx < 0) {
            throw PatchException("Could not locate Object.<init>() in Ltq7.<init>.")
        }
        feedInitMethod.addInstructions(
            feedSuperIdx + 1,
            """
                invoke-static/range {p1 .. p1}, $HISTORY_BRIDGE->interceptFeedItems(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        // 2. Hook 3-column history-grid where Lqq7.a:List<Lwl7> is read.
        val gridMethod = LocketHistoryGridItemsFingerprint.matchSingle().method
        val gridInstructions = gridMethod.instructions.toList()
        val gridListIdx = gridInstructions.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lqq7;->a:Ljava/util/List;"
        }
        if (gridListIdx < 0) {
            throw PatchException("Could not locate Lqq7.a read in history grid composable.")
        }
        val gridListReg = (gridInstructions[gridListIdx] as OneRegisterInstruction).registerA
        gridMethod.addInstructions(
            gridListIdx + 1,
            """
                invoke-static/range {v$gridListReg .. v$gridListReg}, $HISTORY_BRIDGE->interceptGridPhotos(Ljava/util/List;)Ljava/util/List;
                move-result-object v$gridListReg
            """.trimIndent(),
        )

        // 3. Hook Lno7.a where active HistoryPhoto B0:Lhm7 is loaded.
        val viewerMethod = LocketHistoryViewerLayoutFingerprint.matchSingle().method
        val viewerInstructions = viewerMethod.instructions.toList()
        val activeMomentIdx = viewerInstructions.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lno7;->B0:Lhm7;"
        }
        if (activeMomentIdx < 0) {
            throw PatchException("Could not locate Lno7.B0 read in Lno7.a.")
        }
        val momentReg = (viewerInstructions[activeMomentIdx] as OneRegisterInstruction).registerA
        viewerMethod.addInstruction(
            activeMomentIdx + 1,
            "invoke-static/range {v$momentReg .. v$momentReg}, $HISTORY_BRIDGE->onActiveMomentComposed(Ljava/lang/Object;)V",
        )

        // 4. Hook A — Native Compose Viewfinder Quick-Action Pill inside Lxk2.a's 0xf5213d67
        //    controls group (clipped rounded preview Box). Located structurally so sibling
        //    patches on Lxk2.a (CompactCameraPreview, ViewfinderDrawer) never break offsets.
        val cameraMethod = LocketCameraLayoutFingerprint.matchSingle().method
        val cameraInsns = cameraMethod.instructions.toList()
        val controlsGroupConstIdx = cameraInsns.indices.firstOrNull { idx ->
            val insn = cameraInsns[idx]
            (insn as? NarrowLiteralInstruction)?.narrowLiteral == VIEWFINDER_CONTROLS_GROUP_KEY &&
                (idx + 1..minOf(cameraInsns.lastIndex, idx + 4)).any { j ->
                    cameraInsns[j].opcode == Opcode.INVOKE_VIRTUAL &&
                        (cameraInsns[j] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->h0(I)V"
                }
        } ?: throw PatchException("Could not locate 0xf5213d67 controls group start in Lxk2.a.")

        val modeSelectorIdx = (controlsGroupConstIdx + 1..cameraInsns.lastIndex).firstOrNull { idx ->
            val insn = cameraInsns[idx]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lsfa;->c(") == true
        } ?: throw PatchException("Could not locate Lsfa;->c call inside 0xf5213d67 controls group in Lxk2.a.")

        val captureUiReadIdx = (controlsGroupConstIdx until modeSelectorIdx).lastOrNull { idx ->
            val insn = cameraInsns[idx]
            insn.opcode == Opcode.IGET_BOOLEAN &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lwm2;->") == true
        } ?: throw PatchException("Could not locate Lwm2 field read inside 0xf5213d67 controls group in Lxk2.a.")
        val captureUiReg = (cameraInsns[captureUiReadIdx] as TwoRegisterInstruction).registerB

        val centerOverlayCallIdx = (modeSelectorIdx + 1..cameraInsns.lastIndex).firstOrNull { idx ->
            val insn = cameraInsns[idx]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lne7;->n(") == true
        } ?: throw PatchException("Could not locate Lne7;->n call after Lsfa;->c in Lxk2.a.")

        // In Lxk2.a, both branches of the final controls-group conditional merge into
        // `Lso6;->r(Z)V` right after `Lne7;->n`, followed by `goto` jumping over the
        // tail-merged empty branch to the controls-group closing `Lso6;->r(Z)V`.
        // Inserting right before that `goto` runs on both branches right before the
        // controls-group closing `r(Z)V` without colliding with dexlib2 branch labels.
        val innerCloseIdx = (centerOverlayCallIdx + 1..minOf(cameraInsns.lastIndex, centerOverlayCallIdx + 6))
            .firstOrNull { idx ->
                cameraInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                    (cameraInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->r(Z)V"
            } ?: throw PatchException("Could not locate inner Lso6;->r(Z)V after Lne7;->n in Lxk2.a.")

        val gotoToControlsCloseIdx = (innerCloseIdx + 1..minOf(cameraInsns.lastIndex, innerCloseIdx + 8))
            .firstOrNull { idx ->
                val op = cameraInsns[idx].opcode
                op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32
            } ?: throw PatchException("Could not locate controls-group exit goto after Lne7;->n in Lxk2.a.")

        val cameraCodeUnits = computeCodeUnits(cameraInsns)
        val gotoTargetOffset = cameraCodeUnits[gotoToControlsCloseIdx] +
            (cameraInsns[gotoToControlsCloseIdx] as OffsetInstruction).codeOffset
        val gotoTargetIdx = cameraCodeUnits.indexOfFirst { it == gotoTargetOffset }
        if (gotoTargetIdx < 0) {
            throw PatchException("Controls-group exit goto target could not be resolved in Lxk2.a.")
        }
        val controlsCloseIdx = (gotoTargetIdx..minOf(cameraInsns.lastIndex, gotoTargetIdx + 6))
            .firstOrNull { idx ->
                cameraInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                    (cameraInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->r(Z)V"
            } ?: throw PatchException("Controls-group exit goto in Lxk2.a did not reach Lso6;->r(Z)V.")

        val cameraComposerReg = (cameraInsns[controlsCloseIdx] as FiveRegisterInstruction).registerC
        val innerComposerReg = (cameraInsns[innerCloseIdx] as FiveRegisterInstruction).registerC
        if (cameraComposerReg != innerComposerReg || cameraComposerReg > 15 || captureUiReg > 15) {
            throw PatchException(
                "Unexpected live registers in Lxk2.a controls group: composer=v$cameraComposerReg/v$innerComposerReg, captureUi=v$captureUiReg.",
            )
        }
        cameraMethod.addInstruction(
            gotoToControlsCloseIdx,
            "invoke-static {v$cameraComposerReg, v$captureUiReg}, $QUICK_ACTION_PILL->composeViewfinderPill(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // 5. Hook B — Native Compose History Quick-Action Pill inside Lno7.a's BoxWithConstraints.
        //    Located structurally at the last `Leq1;->a(La5a;Leu;)La5a;` right before the bottom
        //    dock (`Lla4;->l`) & snackbar (`Lbi2;->l`), where Composer (`Lso6`), BoxWithConstraintsScope
        //    (`Leq1`), and `this` (`Lno7`) are all live in 4-bit registers (`<= 15`).
        val updatedViewerInsns = viewerMethod.instructions.toList()
        val snackbarIdx = updatedViewerInsns.indices.lastOrNull { idx ->
            val insn = updatedViewerInsns[idx]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lbi2;->l(") == true
        } ?: throw PatchException("Could not locate snackbar Lbi2;->l call in Lno7.a.")

        val bottomDockIdx = (0 until snackbarIdx).lastOrNull { idx ->
            val insn = updatedViewerInsns[idx]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lla4;->l(") == true
        } ?: throw PatchException("Could not locate bottom dock Lla4;->l call in Lno7.a.")

        val lastBoxAlignIdx = (0 until bottomDockIdx).lastOrNull { idx ->
            val insn = updatedViewerInsns[idx]
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Leq1;->a(La5a;Leu;)La5a;"
        } ?: throw PatchException("Could not locate final Leq1;->a call before Lla4;->l in Lno7.a.")

        val headerCallIdx = (maxOf(0, lastBoxAlignIdx - 12) until lastBoxAlignIdx).lastOrNull { idx ->
            val insn = updatedViewerInsns[idx]
            insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lla4;->j(") == true
        } ?: throw PatchException("Could not locate preceding Lla4;->j call before Leq1;->a in Lno7.a.")

        val boxScopeReg = (updatedViewerInsns[lastBoxAlignIdx] as FiveRegisterInstruction).registerC

        val composerAfterIdx = (lastBoxAlignIdx + 1 until bottomDockIdx).firstOrNull { idx ->
            val insn = updatedViewerInsns[idx]
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lso6;->") == true
        } ?: throw PatchException("Could not locate Lso6 composer use after Leq1;->a in Lno7.a.")
        val historyComposerReg = (updatedViewerInsns[composerAfterIdx] as FiveRegisterInstruction).registerC

        // Confirm historyComposerReg was restored from Lla4;->j's Lso6 argument (arg index 7).
        val headerCallRange = updatedViewerInsns[headerCallIdx] as RegisterRangeInstruction
        if (headerCallRange.registerCount < 8) {
            throw PatchException(
                "Expected at least 8 range registers for Lla4;->j in Lno7.a, found ${headerCallRange.registerCount}.",
            )
        }
        val headerComposerSrcReg = headerCallRange.startRegister + 7
        val composerRestored = (headerCallIdx + 1 until lastBoxAlignIdx).any { idx ->
            val insn = updatedViewerInsns[idx]
            (insn.opcode == Opcode.MOVE_OBJECT || insn.opcode == Opcode.MOVE_OBJECT_FROM16) &&
                (insn as? TwoRegisterInstruction)?.registerA == historyComposerReg &&
                (insn as? TwoRegisterInstruction)?.registerB == headerComposerSrcReg
        }
        if (!composerRestored) {
            throw PatchException(
                "Could not confirm live Lso6 register v$historyComposerReg between Lla4;->j and Leq1;->a in Lno7.a.",
            )
        }

        val ao7AfterIdx = (lastBoxAlignIdx + 1 until bottomDockIdx).firstOrNull { idx ->
            val insn = updatedViewerInsns[idx]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lno7;->") == true
        } ?: throw PatchException("Could not locate Lno7 field read after Leq1;->a in Lno7.a.")
        val ao7Reg = (updatedViewerInsns[ao7AfterIdx] as TwoRegisterInstruction).registerB

        val ao7BeforeConfirmed = (maxOf(0, headerCallIdx - 30) until headerCallIdx).any { idx ->
            val insn = updatedViewerInsns[idx]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lno7;->") == true &&
                (insn as? TwoRegisterInstruction)?.registerB == ao7Reg
        }
        if (!ao7BeforeConfirmed || historyComposerReg > 15 || boxScopeReg > 15 || ao7Reg > 15) {
            throw PatchException(
                "Unexpected live registers in Lno7.a: composer=v$historyComposerReg, boxScope=v$boxScopeReg, no7=v$ao7Reg.",
            )
        }

        viewerMethod.addInstruction(
            lastBoxAlignIdx,
            "invoke-static {v$historyComposerReg, v$boxScopeReg, v$ao7Reg}, $QUICK_ACTION_PILL->composeHistoryPill(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // Verify draw-phase zoom-fade and touch-gating symbols used by LocketComposeBridge &
        // LocketQuickActionPill so future Locket obfuscation renames fail loudly at patch time.
        val ao7Class = classDefBy("Lno7;")
        if (ao7Class.fields.none { it.name == "G0" && it.type == "Lb60;" }) {
            throw PatchException("Missing expected zoom-fade state field Lno7;->G0:Lb60;.")
        }
        if (ao7Class.fields.none { it.name == "h1" && it.type == "Lsea;" }) {
            throw PatchException("Missing expected isZooming state field Lno7;->h1:Lsea;.")
        }
        // Date jumps address the same post-filter list the viewer renders.
        if (ao7Class.fields.none { it.name == "b" && it.type == "Ltq7;" } ||
            ao7Class.fields.none { it.name == "c" && it.type == "Lf44;" } ||
            classDefBy("Ltq7;").fields.none { it.name == "a" && it.type == "Ljava/util/List;" }
        ) {
            throw PatchException("Missing History viewer pager or feed fields for Jump to Date.")
        }
        if (classDefBy("Lf44;").superclass != "Lg4b;" ||
            classDefBy("Lg4b;").methods.none {
                it.name == "s" && it.returnType == "V" &&
                    AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Lg4b;", "I")
            }
        ) {
            throw PatchException("Missing History pager requestScrollToPage method Lg4b;->s(Lg4b;I)V.")
        }

        val oe8Class = classDefBy("Ljf8;")
        if (oe8Class.methods.none { m ->
                m.name == "L" &&
                    AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "La5a;" &&
                    m.parameterTypes.map { it.toString() } == listOf("La5a;", "Lkotlin/jvm/functions/Function1;")
            }
        ) {
            throw PatchException("Missing expected Modifier.graphicsLayer method Ljf8;->L(La5a;Lkotlin/jvm/functions/Function1;)La5a;.")
        }
        val x2dClass = classDefBy("Lk4d;")
        if (x2dClass.methods.none { m ->
                m.name == "b" &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("F")
            }
        ) {
            throw PatchException("Missing expected GraphicsLayerScope.setAlpha method Lk4d;->b(F)V.")
        }

        // 6. Hook 6 — Reactive vertical History feed filtering in Lza8.k.
        //    Includes `LocketComposeBridge.observeHistoryTick()` via `Lgo6.e(I)Z` (`changed(Int)`)
        //    in `remember(eq7.a, eq7.c) { Lgy5.I(eq7) }` so toggling Bookmark/Search/Clear rebuilds
        //    `Lhq7` immediately (downstream interstitial/ad remembers auto-rerun since `Lhq7` uses
        //    reference identity equality).
        val historyScreenMethod = LocketHistoryScreenFingerprint.matchSingle().method
        val screenInsns = historyScreenMethod.instructions.toList()
        val gy5CallIdx = screenInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lpr6;->L(Lqq7;)Ltq7;"
        }
        if (gy5CallIdx < 0) {
            throw PatchException("Could not locate Lpr6;->L(Lqq7;)Ltq7; in Lza8.k.")
        }
        val feedRememberSlotIdx = (maxOf(0, gy5CallIdx - 12) until gy5CallIdx).lastOrNull { idx ->
            screenInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                (screenInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->T()Ljava/lang/Object;"
        } ?: throw PatchException("Could not locate Lso6;->T() before Lpr6;->I in Lza8.k.")

        val feedOrIdx = feedRememberSlotIdx - 1
        val feedOrInsn = screenInsns.getOrNull(feedOrIdx)
        val feedChangedReg = when (feedOrInsn?.opcode) {
            Opcode.OR_INT_2ADDR -> (feedOrInsn as TwoRegisterInstruction).registerA
            Opcode.OR_INT -> (feedOrInsn as ThreeRegisterInstruction).registerA
            else -> throw PatchException("Expected OR_INT(_2ADDR) before Lso6;->T() in Lza8.k, found ${feedOrInsn?.opcode}.")
        }
        val feedMoveResultInsn = screenInsns.getOrNull(feedRememberSlotIdx + 1)
        if (feedMoveResultInsn?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after Lso6;->T() in Lza8.k.")
        }
        val feedScratchReg = (feedMoveResultInsn as OneRegisterInstruction).registerA
        val feedComposerReg = (screenInsns[feedRememberSlotIdx] as FiveRegisterInstruction).registerC
        if (feedComposerReg > 15 ||
            feedChangedReg > 15 ||
            feedScratchReg > 15 ||
            setOf(feedComposerReg, feedChangedReg, feedScratchReg).size != 3
        ) {
            throw PatchException(
                "Unexpected live registers in Lza8.k remember site: composer=v$feedComposerReg, changed=v$feedChangedReg, scratch=v$feedScratchReg.",
            )
        }
        historyScreenMethod.addInstructions(
            feedRememberSlotIdx,
            """
                invoke-static {}, $COMPOSE_BRIDGE->observeHistoryTick()I
                move-result v$feedScratchReg
                invoke-virtual {v$feedComposerReg, v$feedScratchReg}, Lso6;->e(I)Z
                move-result v$feedScratchReg
                or-int/2addr v$feedChangedReg, v$feedScratchReg
            """.trimIndent(),
        )

        // 7. Hook 7 — Reactive 3-column History Grid filtering in Lun6.a.
        //    Includes `LocketComposeBridge.observeHistoryTick()` via `Lgo6.e(I)Z` in `Lvn6`'s
        //    `remember(...)` invalidation flag so grid items re-filter immediately on filter change.
        val gridHostMethod = LocketHistoryGridHostFingerprint.matchSingle().method
        val gridHostInsns = gridHostMethod.instructions.toList()
        val vn6InitIdx = gridHostInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lho6;-><init>(") == true
        }
        if (vn6InitIdx < 0) {
            throw PatchException("Could not locate Lho6;-><init> in Lun6.a.")
        }
        val gridRememberSlotIdx = (maxOf(0, vn6InitIdx - 20) until vn6InitIdx).lastOrNull { idx ->
            gridHostInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                (gridHostInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->T()Ljava/lang/Object;"
        } ?: throw PatchException("Could not locate Lso6;->T() before Lho6;-><init> in Lun6.a.")

        val gridMoveResultInsn = gridHostInsns.getOrNull(gridRememberSlotIdx + 1)
        if (gridMoveResultInsn?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after Lso6;->T() in Lun6.a.")
        }
        val gridScratchReg = (gridMoveResultInsn as OneRegisterInstruction).registerA
        val gridBranchInsn = gridHostInsns.getOrNull(gridRememberSlotIdx + 2)
        if (gridBranchInsn?.opcode != Opcode.IF_NEZ) {
            throw PatchException("Expected if-nez after Lso6;->T() move-result-object in Lun6.a, found ${gridBranchInsn?.opcode}.")
        }
        val gridChangedReg = (gridBranchInsn as OneRegisterInstruction).registerA
        val gridComposerReg = (gridHostInsns[gridRememberSlotIdx] as FiveRegisterInstruction).registerC
        if (gridComposerReg > 15 ||
            gridChangedReg > 15 ||
            gridScratchReg > 15 ||
            setOf(gridComposerReg, gridChangedReg, gridScratchReg).size != 3
        ) {
            throw PatchException(
                "Unexpected live registers in Lun6.a remember site: composer=v$gridComposerReg, changed=v$gridChangedReg, scratch=v$gridScratchReg.",
            )
        }
        gridHostMethod.addInstructions(
            gridRememberSlotIdx,
            """
                invoke-static {}, $COMPOSE_BRIDGE->observeHistoryTick()I
                move-result v$gridScratchReg
                invoke-virtual {v$gridComposerReg, v$gridScratchReg}, Lso6;->e(I)Z
                move-result v$gridScratchReg
                or-int/2addr v$gridChangedReg, v$gridScratchReg
            """.trimIndent(),
        )

        // 8. Hook 8 — Native Compose empty-filter gate inside Lao7.a's `hq7.a.isEmpty()` branch,
        //    placed right after the `!eq7.d` (`isLoading == false`) branch-target preamble
        //    (`move/from16 v36, v29`) at `notLoadingGroupConstIdx` (`const v7, 0x37aa1aa7`) so
        //    dexlib2 keeps `if-eqz` pointing at `move/from16` and falls straight into Hook 8 while
        //    cold-load shimmer/spinners still render cleanly without flashing the filter-empty state.
        //    When `isLoading == false` and a Bookmark/Search filter is active, BOTH stock
        //    `"Send your first Locket"` AND the `eq7.e` empty-group void (`0x954faf73`) are bypassed
        //    cleanly while preserving exact Compose `h0`/`r` group balance and jumping to the
        //    post-pager merge preamble so the header, pill, and bottom dock still render.
        val emptyViewerInsns = viewerMethod.instructions.toList()
        val emptyLoadingReadIdx = emptyViewerInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_BOOLEAN && (insn as? ReferenceInstruction)?.reference?.toString() == "Lqq7;->d:Z"
        }
        if (emptyLoadingReadIdx <= 0) {
            throw PatchException("Could not locate Lqq7;->d:Z read in Lao7.a empty branch.")
        }
        val emptyFalseConstInsn = emptyViewerInsns[emptyLoadingReadIdx - 1]
        if (emptyFalseConstInsn.opcode != Opcode.CONST_4 ||
            (emptyFalseConstInsn as NarrowLiteralInstruction).narrowLiteral != 0
        ) {
            throw PatchException("Expected const/4 0x0 immediately before Lqq7;->d:Z in Lao7.a.")
        }
        val emptyFalseReg = (emptyFalseConstInsn as OneRegisterInstruction).registerA
        val emptyScratchReg = (emptyViewerInsns[emptyLoadingReadIdx] as TwoRegisterInstruction).registerA

        val emptyLoadingBranchIdx = emptyLoadingReadIdx + 1
        val emptyLoadingBranchInsn = emptyViewerInsns.getOrNull(emptyLoadingBranchIdx)
        if (emptyLoadingBranchInsn?.opcode != Opcode.IF_EQZ ||
            (emptyLoadingBranchInsn as OneRegisterInstruction).registerA != emptyScratchReg
        ) {
            throw PatchException(
                "Expected if-eqz v$emptyScratchReg immediately after Lqq7;->d:Z in Lao7.a.",
            )
        }
        val viewerCodeUnits = computeCodeUnits(emptyViewerInsns)
        val notLoadingTargetOffset = viewerCodeUnits[emptyLoadingBranchIdx] +
            (emptyLoadingBranchInsn as OffsetInstruction).codeOffset
        val notLoadingEmptyIdx = viewerCodeUnits.indexOfFirst { it == notLoadingTargetOffset }
        if (notLoadingEmptyIdx <= emptyLoadingBranchIdx) {
            throw PatchException("Could not resolve !isLoading empty branch target after Lqq7;->d:Z in Lao7.a.")
        }
        val notLoadingIncoming = incomingBranchIndices(emptyViewerInsns, viewerCodeUnits, notLoadingEmptyIdx)
        if (notLoadingIncoming != listOf(emptyLoadingBranchIdx)) {
            throw PatchException(
                "Expected only Lqq7;->d:Z if-eqz ($emptyLoadingBranchIdx) to target notLoadingEmptyIdx ($notLoadingEmptyIdx) in Lao7.a, found $notLoadingIncoming.",
            )
        }
        val notLoadingPreambleInsn = emptyViewerInsns[notLoadingEmptyIdx]
        if (notLoadingPreambleInsn.opcode != Opcode.MOVE_FROM16) {
            throw PatchException(
                "Expected move/from16 preamble at notLoadingEmptyIdx ($notLoadingEmptyIdx) in Lao7.a, found ${notLoadingPreambleInsn.opcode}.",
            )
        }
        val notLoadingPreambleDstReg = (notLoadingPreambleInsn as TwoRegisterInstruction).registerA

        val notLoadingGroupConstIdx = notLoadingEmptyIdx + 1
        val notLoadingGroupConstInsn = emptyViewerInsns.getOrNull(notLoadingGroupConstIdx)
        if (notLoadingGroupConstInsn?.opcode != Opcode.CONST ||
            (notLoadingGroupConstInsn as OneRegisterInstruction).registerA != emptyScratchReg ||
            (notLoadingGroupConstInsn as NarrowLiteralInstruction).narrowLiteral != STOCK_EMPTY_STATE_GROUP_KEY
        ) {
            throw PatchException(
                "Expected const v$emptyScratchReg, 0x${STOCK_EMPTY_STATE_GROUP_KEY.toString(
                    16,
                )} at notLoadingGroupConstIdx ($notLoadingGroupConstIdx) in Lao7.a, found ${notLoadingGroupConstInsn?.opcode}.",
            )
        }
        val groupConstIncoming = incomingBranchIndices(emptyViewerInsns, viewerCodeUnits, notLoadingGroupConstIdx)
        if (groupConstIncoming.isNotEmpty()) {
            throw PatchException(
                "Expected zero incoming branches to notLoadingGroupConstIdx ($notLoadingGroupConstIdx) in Lao7.a, found $groupConstIncoming.",
            )
        }

        val pagerCallIdx = (0 until emptyLoadingReadIdx).lastOrNull { idx ->
            val insn = emptyViewerInsns[idx]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lav7;->f(") == true
        } ?: throw PatchException("Could not locate VerticalPager Lav7;->f call before Lqq7;->d:Z in Lao7.a.")

        val pagerCloseIdx = (pagerCallIdx + 1..minOf(emptyLoadingReadIdx - 1, pagerCallIdx + 6)).firstOrNull { idx ->
            emptyViewerInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                (emptyViewerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->r(Z)V"
        } ?: throw PatchException("Could not locate Lso6;->r(Z)V closing pager group in Lao7.a.")

        val pagerCloseInsn = emptyViewerInsns[pagerCloseIdx] as FiveRegisterInstruction
        val emptyComposerReg = pagerCloseInsn.registerC
        if (pagerCloseInsn.registerD != emptyFalseReg) {
            throw PatchException(
                "Mismatched false register closing pager group in Lao7.a: expected v$emptyFalseReg, found v${pagerCloseInsn.registerD}.",
            )
        }
        val notLoadingGroupIdx = (notLoadingGroupConstIdx + 1..minOf(emptyViewerInsns.lastIndex, notLoadingEmptyIdx + 6))
                .firstOrNull { idx ->
                    emptyViewerInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                        (emptyViewerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lso6;->h0(I)V"
                } ?: throw PatchException("Could not locate Lso6;->h0(I)V at !isLoading empty branch in Lao7.a.")
        val notLoadingGroupInsn = emptyViewerInsns[notLoadingGroupIdx] as FiveRegisterInstruction
        if (notLoadingGroupInsn.registerC != emptyComposerReg || notLoadingGroupInsn.registerD != emptyScratchReg) {
            throw PatchException(
                "Unexpected composer/scratch register at !isLoading empty group in Lao7.a: " +
                    "composer=v${notLoadingGroupInsn.registerC} (expected v$emptyComposerReg), " +
                    "keyReg=v${notLoadingGroupInsn.registerD} (expected v$emptyScratchReg).",
            )
        }
        val scratchReadBeforeGroupConst = (notLoadingEmptyIdx until notLoadingGroupIdx).any { idx ->
            readsRegister(emptyViewerInsns[idx], emptyScratchReg)
        }
        if (scratchReadBeforeGroupConst) {
            throw PatchException("Scratch register v$emptyScratchReg is read before !isLoading group open in Lao7.a.")
        }

        val postEmptyMergeIdx = pagerCloseIdx + 1
        val mergeGotoIdx = (postEmptyMergeIdx..minOf(emptyLoadingReadIdx - 1, postEmptyMergeIdx + 10)).firstOrNull { idx ->
                val op = emptyViewerInsns[idx].opcode
                op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32
            } ?: throw PatchException("Could not confirm post-empty merge goto after Lav7;->f in Lao7.a.")
        val scratchReadInMergePreamble = (postEmptyMergeIdx..mergeGotoIdx).any { idx ->
            readsRegister(emptyViewerInsns[idx], emptyScratchReg)
        }
        if (scratchReadInMergePreamble) {
            throw PatchException(
                "Post-empty merge preamble ($postEmptyMergeIdx..$mergeGotoIdx) reads scratch register v$emptyScratchReg in Lao7.a.",
            )
        }

        val boxScopeCastIdx = (0 until emptyLoadingReadIdx).firstOrNull { idx ->
            emptyViewerInsns[idx].opcode == Opcode.CHECK_CAST &&
                (emptyViewerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Leq1;"
        } ?: throw PatchException("Could not locate Lnp1 check-cast in Lao7.a.")
        val emptyBoxScopeReg = (emptyViewerInsns[boxScopeCastIdx] as OneRegisterInstruction).registerA

        val emptyAlignIdx = (notLoadingEmptyIdx..minOf(emptyViewerInsns.lastIndex, notLoadingEmptyIdx + 12))
            .firstOrNull { idx ->
                emptyViewerInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                    (emptyViewerInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Leq1;->a(La5a;Leu;)La5a;"
            } ?: throw PatchException("Could not confirm live Lnp1 boxScope at !isLoading empty branch in Lao7.a.")
        if ((emptyViewerInsns[emptyAlignIdx] as FiveRegisterInstruction).registerC != emptyBoxScopeReg) {
            throw PatchException(
                "BoxScope register mismatch in Lao7.a empty branch: cast=v$emptyBoxScopeReg, align=v${(emptyViewerInsns[emptyAlignIdx] as FiveRegisterInstruction).registerC}.",
            )
        }

        if (notLoadingPreambleDstReg == emptyComposerReg ||
            notLoadingPreambleDstReg == emptyBoxScopeReg ||
            notLoadingPreambleDstReg == emptyFalseReg ||
            notLoadingPreambleDstReg == emptyScratchReg
        ) {
            throw PatchException(
                "Preamble move/from16 at notLoadingEmptyIdx ($notLoadingEmptyIdx) clobbers live register v$notLoadingPreambleDstReg in Lao7.a.",
            )
        }

        if (emptyComposerReg > 15 ||
            emptyBoxScopeReg > 15 ||
            emptyFalseReg > 15 ||
            emptyScratchReg > 15 ||
            setOf(emptyComposerReg, emptyBoxScopeReg, emptyFalseReg, emptyScratchReg).size != 4
        ) {
            throw PatchException(
                "Unexpected live registers in Lao7.a empty-filter gate: composer=v$emptyComposerReg, boxScope=v$emptyBoxScopeReg, false=v$emptyFalseReg, scratch=v$emptyScratchReg.",
            )
        }

        val postEmptyMergeTarget = viewerMethod.getInstruction(postEmptyMergeIdx)
        val stockEmptyTarget = viewerMethod.getInstruction(notLoadingGroupConstIdx)
        viewerMethod.addInstructions(
            notLoadingGroupConstIdx,
            """
                invoke-static {}, $HISTORY_BRIDGE->isHistoryFilterActive()Z
                move-result v$emptyScratchReg
                if-eqz v$emptyScratchReg, :stock_empty_state
                const v$emptyScratchReg, 0x${HISTORY_EMPTY_STATE_GROUP_KEY.toString(16)}
                invoke-virtual {v$emptyComposerReg, v$emptyScratchReg}, Lso6;->h0(I)V
                invoke-static {v$emptyComposerReg, v$emptyBoxScopeReg}, $QUICK_ACTION_PILL->composeHistoryEmptyState(Ljava/lang/Object;Ljava/lang/Object;)V
                invoke-virtual {v$emptyComposerReg, v$emptyFalseReg}, Lso6;->r(Z)V
                goto/16 :post_empty_merge
            """.trimIndent(),
            ExternalLabel("stock_empty_state", stockEmptyTarget),
            ExternalLabel("post_empty_merge", postEmptyMergeTarget),
        )

        // 9. Hook 9 — Zero-jank History visibility sync when outer Home pagers finish scrolling
        //    in Luu7.a (`LaunchedEffect(hPager, vPager)` snapshotFlow collector, outside Compose
        //    composition). Reports settled `(hPager.p(), vPager.p())` whenever `!isScrolling` so
        //    History -> Camera `(1, 0)`, History -> Chat `(2, *)`, and History -> Profile `(0, *)`
        //    always clear `historyVisibleFlag` and notify listeners deferred.
        val pagerSettledMethod = LocketHomePagerSettledCollectorFingerprint.matchSingle().method
        val settledInsns = pagerSettledMethod.instructions.toList()
        val clearFlagSetIdx = settledInsns.indices.lastOrNull { idx ->
            settledInsns[idx].opcode == Opcode.INVOKE_INTERFACE &&
                (settledInsns[idx] as? ReferenceInstruction)?.reference?.toString() == "Lsea;->setValue(Ljava/lang/Object;)V"
        } ?: throw PatchException("Could not locate final Lsea;->setValue call in Luu7.a.")

        val thisLoadIdx = clearFlagSetIdx - 1
        val thisLoadInsn = settledInsns.getOrNull(thisLoadIdx)
        if (thisLoadInsn?.opcode != Opcode.IGET_OBJECT ||
            (thisLoadInsn as? ReferenceInstruction)?.reference?.toString() != "Luu7;->v:Lsea;"
        ) {
            throw PatchException("Expected Luu7;->v:Lsea; load immediately before setValue in Luu7.a.")
        }
        val settledThisReg = (thisLoadInsn as TwoRegisterInstruction).registerB

        val notScrollingBranchIdx = (maxOf(0, thisLoadIdx - 5) until thisLoadIdx).lastOrNull { idx ->
            settledInsns[idx].opcode == Opcode.IF_NEZ
        } ?: throw PatchException("Could not locate if-nez !isScrolling guard before Luu7;->v in Luu7.a.")
        val isScrollingReg = (settledInsns[notScrollingBranchIdx] as OneRegisterInstruction).registerA

        val settledInsertIdx = notScrollingBranchIdx + 1
        val totalSettledRegs = pagerSettledMethod.implementation?.registerCount ?: 0
        val liveTailRegs = mutableSetOf(settledThisReg, isScrollingReg)
        val deadScratchRegs = (0 until minOf(16, totalSettledRegs)).filter { reg ->
            reg !in liveTailRegs && (settledInsertIdx..settledInsns.lastIndex).none { idx ->
                    readsRegister(settledInsns[idx], reg)
                }
        }
        if (settledThisReg > 15 || deadScratchRegs.size < 2) {
            throw PatchException(
                "Could not find two dead 4-bit scratch registers in Luu7.a tail (this=v$settledThisReg, dead=$deadScratchRegs).",
            )
        }
        val hPageReg = deadScratchRegs[0]
        val vPageReg = deadScratchRegs[1]

        pagerSettledMethod.addInstructions(
            settledInsertIdx,
            """
                iget-object v$hPageReg, v$settledThisReg, Luu7;->a:Lf44;
                invoke-virtual/range {v$hPageReg .. v$hPageReg}, Lg4b;->p()I
                move-result v$hPageReg
                iget-object v$vPageReg, v$settledThisReg, Luu7;->c:Lf44;
                invoke-virtual/range {v$vPageReg .. v$vPageReg}, Lg4b;->p()I
                move-result v$vPageReg
                invoke-static {v$hPageReg, v$vPageReg}, $HISTORY_BRIDGE->onHomePagerSettled(II)V
            """.trimIndent(),
        )

        // 10. Hook 10 — Camera viewfinder focus signal inside Lyu7.d (Camera page `Lx6.a` branch).
        //     Inserted at `cameraFocusLocalIdx` (immediately after `Boolean.valueOf(v14)` +
        //     `move-result-object v11`, before `sget-object v12, Lyu7;->b:Lct4;`) so dexlib2 keeps
        //     the `vPage == 0` TRUE branch pointing at `Boolean.valueOf(v14)` and BOTH TRUE (`v14 == 1`)
        //     and FALSE (`v14 == 0`) paths fall straight into Hook 10. Fires
        //     `LocketHistoryBridge.onCameraViewfinderVisible()` strictly when `isCameraFocused` is true,
        //     covering non-animated `scrollToPage(0)` / instant back returns too.
        val homePageMethod = LocketHomePageContentFingerprint.matchSingle().method
        val homePageInsns = homePageMethod.instructions.toList()
        val cameraFocusLocalIdx = homePageInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.SGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lyu7;->b:Lct4;"
        }
        if (cameraFocusLocalIdx <= 1) {
            throw PatchException("Could not locate Lyu7;->b:Lct4; in Lyu7.d.")
        }
        val cameraFocusBoxIdx = (maxOf(0, cameraFocusLocalIdx - 4) until cameraFocusLocalIdx).lastOrNull { idx ->
            homePageInsns[idx].opcode == Opcode.INVOKE_STATIC &&
                (homePageInsns[idx] as? ReferenceInstruction)?.reference?.toString() ==
                "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"
        } ?: throw PatchException("Could not locate Boolean.valueOf(Z) before Lyu7;->b in Lyu7.d.")
        val cameraFocusedReg = (homePageInsns[cameraFocusBoxIdx] as FiveRegisterInstruction).registerC
        if (cameraFocusedReg > 15) {
            throw PatchException("Unexpected high register v$cameraFocusedReg for isCameraFocused in Lyu7.d.")
        }
        val cameraFocusMoveResultIdx = cameraFocusBoxIdx + 1
        val cameraFocusMoveResultInsn = homePageInsns.getOrNull(cameraFocusMoveResultIdx)
        if (cameraFocusMoveResultInsn?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            cameraFocusMoveResultIdx + 1 != cameraFocusLocalIdx
        ) {
            throw PatchException(
                "Expected move-result-object immediately between Boolean.valueOf(Z) ($cameraFocusBoxIdx) and Lyu7;->b ($cameraFocusLocalIdx) in Lyu7.d.",
            )
        }
        val cameraBoxedResultReg = (cameraFocusMoveResultInsn as OneRegisterInstruction).registerA
        if (cameraBoxedResultReg == cameraFocusedReg) {
            throw PatchException(
                "Boolean.valueOf(Z) move-result-object clobbers isCameraFocused register v$cameraFocusedReg in Lyu7.d.",
            )
        }
        val homePageCodeUnits = computeCodeUnits(homePageInsns)
        val cameraFocusLocalIncoming = incomingBranchIndices(homePageInsns, homePageCodeUnits, cameraFocusLocalIdx)
        if (cameraFocusLocalIncoming.isNotEmpty()) {
            throw PatchException(
                "Expected zero incoming branches to cameraFocusLocalIdx ($cameraFocusLocalIdx) in Lyu7.d, found $cameraFocusLocalIncoming.",
            )
        }

        val cameraFocusLocalTarget = homePageMethod.getInstruction(cameraFocusLocalIdx)
        homePageMethod.addInstructions(
            cameraFocusLocalIdx,
            """
                if-eqz v$cameraFocusedReg, :skip_camera_visible
                invoke-static {}, $HISTORY_BRIDGE->onCameraViewfinderVisible()V
            """.trimIndent(),
            ExternalLabel("skip_camera_visible", cameraFocusLocalTarget),
        )
    }
}

internal fun computeCodeUnits(insns: List<Instruction>): IntArray {
    val codeUnits = IntArray(insns.size)
    var offset = 0
    for (i in insns.indices) {
        codeUnits[i] = offset
        offset += insns[i].codeUnits
    }
    return codeUnits
}

internal fun incomingBranchIndices(insns: List<Instruction>, codeUnits: IntArray, targetIdx: Int): List<Int> {
    val targetOffset = codeUnits[targetIdx]
    val sources = mutableListOf<Int>()
    for (i in insns.indices) {
        val insn = insns[i]
        if (insn !is OffsetInstruction) continue
        val op = insn.opcode
        if (op == Opcode.FILL_ARRAY_DATA) continue
        if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
            val payloadOffset = codeUnits[i] + insn.codeOffset
            val payloadIdx = codeUnits.indexOfFirst { it == payloadOffset }
            val payload = insns.getOrNull(payloadIdx) as? SwitchPayload
            if (payload != null && payload.switchElements.any { codeUnits[i] + it.offset == targetOffset }) {
                sources.add(i)
            }
            continue
        }
        if (codeUnits[i] + insn.codeOffset == targetOffset) {
            sources.add(i)
        }
    }
    return sources
}

private fun readsWideRegA(op: Opcode): Boolean = when (op) {
    Opcode.RETURN_WIDE,
    Opcode.SPUT_WIDE,
    Opcode.IPUT_WIDE,
    Opcode.APUT_WIDE,
    -> true
    else -> op.name.endsWith("/2addr") && op.setsWideRegister()
}

private fun readsWideRegB(op: Opcode): Boolean {
    val name = op.name
    return when {
        op == Opcode.MOVE_WIDE || op == Opcode.MOVE_WIDE_FROM16 || op == Opcode.MOVE_WIDE_16 -> true
        op == Opcode.IGET_WIDE || op == Opcode.AGET_WIDE -> false
        op == Opcode.IPUT_WIDE || op == Opcode.APUT_WIDE -> false
        name.startsWith("long-to-") || name.startsWith("double-to-") -> true
        name.startsWith("neg-long") || name.startsWith("not-long") || name.startsWith("neg-double") -> true
        op == Opcode.CMP_LONG || op == Opcode.CMPL_DOUBLE || op == Opcode.CMPG_DOUBLE -> true
        name.startsWith("shl-long") || name.startsWith("shr-long") || name.startsWith("ushr-long") ->
            !name.endsWith("/2addr")
        name.contains("-long") || name.contains("-double") -> !name.contains("-to-")
        else -> false
    }
}

private fun readsWideRegC(op: Opcode): Boolean {
    val name = op.name
    return when {
        op == Opcode.AGET_WIDE || op == Opcode.APUT_WIDE -> false
        op == Opcode.CMP_LONG || op == Opcode.CMPL_DOUBLE || op == Opcode.CMPG_DOUBLE -> true
        name.startsWith("shl-long") || name.startsWith("shr-long") || name.startsWith("ushr-long") -> false
        name.contains("-long") || name.contains("-double") -> !name.contains("-to-") && !name.endsWith("/2addr")
        else -> false
    }
}

internal fun writesRegister(insn: Instruction, reg: Int): Boolean {
    if (!insn.opcode.setsRegister() || insn !is OneRegisterInstruction) return false
    return insn.registerA == reg || (insn.opcode.setsWideRegister() && insn.registerA + 1 == reg)
}

internal fun readsRegister(insn: Instruction, reg: Int): Boolean {
    val op = insn.opcode
    val isTwoAddr = op.name.endsWith("/2addr")
    if (insn is FiveRegisterInstruction) {
        val regs = intArrayOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
        return (0 until insn.registerCount).any { regs[it] == reg }
    }
    if (insn is RegisterRangeInstruction) {
        return reg in insn.startRegister until (insn.startRegister + insn.registerCount)
    }
    if ((isTwoAddr || !op.setsRegister()) && insn is OneRegisterInstruction) {
        if (insn.registerA == reg || (readsWideRegA(op) && insn.registerA + 1 == reg)) return true
    }
    if (insn is TwoRegisterInstruction) {
        if (insn.registerB == reg || (readsWideRegB(op) && insn.registerB + 1 == reg)) return true
    }
    if (insn is ThreeRegisterInstruction) {
        if (insn.registerC == reg || (readsWideRegC(op) && insn.registerC + 1 == reg)) return true
    }
    return false
}

internal fun referencesRegister(insn: Instruction, reg: Int): Boolean =
    writesRegister(insn, reg) || readsRegister(insn, reg)

internal fun isOverwrittenBeforeRead(insns: List<Instruction>, startIdx: Int, endIdx: Int, reg: Int): Boolean {
    for (idx in startIdx..endIdx) {
        val insn = insns[idx]
        if (insn is OffsetInstruction) return false
        val isTwoAddr = insn.opcode.name.endsWith("/2addr")
        val writesTarget = !isTwoAddr && writesRegister(insn, reg)
        if (readsRegister(insn, reg)) return false
        if (writesTarget) return true
    }
    return false
}

internal fun isRegisterDeadFrom(insns: List<Instruction>, codeUnits: IntArray, startIdx: Int,
    reg: Int, tryBlocks: List<TryBlock<out ExceptionHandler>> = emptyList()): Boolean {
    if (startIdx >= insns.size) return true
    val offsetToIdx = HashMap<Int, Int>(codeUnits.size)
    for (i in codeUnits.indices) {
        offsetToIdx[codeUnits[i]] = i
    }
    val visited = BooleanArray(insns.size)
    val worklist = ArrayDeque<Int>()
    worklist.add(startIdx)
    while (worklist.isNotEmpty()) {
        val idx = worklist.removeLast()
        if (idx !in insns.indices || visited[idx]) continue
        visited[idx] = true

        val insn = insns[idx]
        if (readsRegister(insn, reg)) return false
        if (writesRegister(insn, reg)) continue

        val op = insn.opcode
        if (op == Opcode.RETURN_VOID ||
            op == Opcode.RETURN ||
            op == Opcode.RETURN_OBJECT ||
            op == Opcode.RETURN_WIDE ||
            op == Opcode.THROW
        ) {
            continue
        }

        val currentOffset = codeUnits[idx]
        for (tryBlock in tryBlocks) {
            val start = tryBlock.startCodeAddress
            val end = start + tryBlock.codeUnitCount
            if (currentOffset in start until end) {
                for (handler in tryBlock.exceptionHandlers) {
                    offsetToIdx[handler.handlerCodeAddress]?.let { worklist.add(it) }
                }
            }
        }

        when {
            op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 -> {
                val targetOffset = currentOffset + (insn as OffsetInstruction).codeOffset
                val targetIdx = offsetToIdx[targetOffset] ?: return false
                worklist.add(targetIdx)
            }
            op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH -> {
                val payloadOffset = currentOffset + (insn as OffsetInstruction).codeOffset
                val payloadIdx = offsetToIdx[payloadOffset] ?: return false
                val payload = insns.getOrNull(payloadIdx) as? SwitchPayload ?: return false
                for (element in payload.switchElements) {
                    val targetIdx = offsetToIdx[currentOffset + element.offset] ?: return false
                    worklist.add(targetIdx)
                }
                worklist.add(idx + 1)
            }
            insn is OffsetInstruction && op != Opcode.FILL_ARRAY_DATA -> {
                val targetOffset = currentOffset + insn.codeOffset
                val targetIdx = offsetToIdx[targetOffset] ?: return false
                worklist.add(targetIdx)
                worklist.add(idx + 1)
            }
            else -> worklist.add(idx + 1)
        }
    }
    return true
}
