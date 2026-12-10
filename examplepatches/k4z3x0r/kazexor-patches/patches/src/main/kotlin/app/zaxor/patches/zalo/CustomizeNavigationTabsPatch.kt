/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * The main-tab list builder (y5f.p on 26.11.01): adds the enabled tabs to the list, then reads its
 * size and every tab's index with indexOf. The only ArrayList.size() in the method carries the
 * label the MORE-tab gate jumps to.
 */
private object TabListBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("ENABLE_GROUP_TAB"),
        string("ENABLE_TIMELINE_TAB"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "size", returnType = "I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IPUT, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "indexOf", location = MatchAfterImmediately()),
    ),
)

/**
 * MainTabView's resume (C5 on 26.11.01): after the user left with Back, it animates the pager back
 * to the Messages tab index when the current page differs.
 */
private object MainTabResumeFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lcom/zing/v4/view/ViewPager;", name = "getCurrentItem"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "animate"),
        methodCall(definingClass = "Landroid/view/ViewPropertyAnimator;", name = "alpha"),
        methodCall(definingClass = "Landroid/view/ViewPropertyAnimator;", name = "withLayer"),
    ),
)

@Suppress("unused")
val customizeNavigationTabsPatch = patch(
    name = "Customize navigation tabs",
    description = "Hide and reorder the tabs of Zalo's main navigation bar in Zaxor Settings. " +
        "The first tab opens when Zalo starts.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CUSTOMIZE_NAVIGATION_TABS)
        check(TabListBuilderFingerprint.matchAll(1..1).size == 1)
        check(MainTabResumeFingerprint.matchAll(1..1).size == 1)

        // 1. Tab list: once every enabled tab is added, let the extension hide and reorder the list in
        //    place. The size, the tab indexes and the per-position arrays are all read after it.
        //    The MORE gate branches to the size() call's label, so the call is replaced in place (the
        //    label stays on the extension call) and size() is re-added right after it.
        TabListBuilderFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val sizeMatch = fingerprint.instructionMatches[3]
            val sizeIndex = sizeMatch.index
            val size = sizeMatch.getInstruction<FiveRegisterInstruction>()
            check(size.registerCount == 1) { "Unexpected ArrayList.size() call in the tab list builder" }
            val list = size.registerC
            check(list < 16)
            method.replaceInstruction(sizeIndex,
                "invoke-static {v$list}, $NAVIGATION_TABS->applyTabConfig(Ljava/util/List;)V")
            method.addInstruction(sizeIndex + 1, "invoke-virtual {v$list}, Ljava/util/ArrayList;->size()I")
            check(method.getInstruction(sizeIndex + 2).opcode == Opcode.MOVE_RESULT)

            // Restore Groups tab override: replace the iput-boolean in-place (preserving any goto
            // label landing on it) and re-add the original iput-boolean right after.
            val groupStrIdx = fingerprint.instructionMatches[0].index
            val timelineStrIdx = fingerprint.instructionMatches[1].index
            val insns = method.implementation!!.instructions.toList()
            val groupIputIdx = (groupStrIdx + 1 until timelineStrIdx).single { insns[it].opcode == Opcode.IPUT_BOOLEAN }
            val groupIput = insns[groupIputIdx] as TwoRegisterInstruction
            val groupField = (insns[groupIputIdx] as ReferenceInstruction).reference as FieldReference
            val groupReg = groupIput.registerA
            val objReg = groupIput.registerB
            check(groupReg < 16 && objReg < 16)
            method.replaceInstruction(
                groupIputIdx,
                "invoke-static {v$groupReg}, $NAVIGATION_TABS->overrideGroupTab(Z)Z",
            )
            method.addInstructions(groupIputIdx + 1, """
                move-result v$groupReg
                iput-boolean v$groupReg, v$objReg, ${groupField.definingClass}->${groupField.name}:Z
            """.trimIndent())

            registerHooks(PatchId.CUSTOMIZE_NAVIGATION_TABS, method)
        }

        // 2. Resume: go back to the first tab (position 0) instead of the Messages tab index. With
        //    Zalo's own order position 0 is Messages, so the stock behaviour is unchanged.
        //    3. Also let the extension sync the header state once when the first tab is not Messages.
        MainTabResumeFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val matches = fingerprint.instructionMatches
            val getCurrentItemIndex = matches[0].index
            val pager = matches[0].getInstruction<FiveRegisterInstruction>().registerC
            val current = matches[1].getInstruction<OneRegisterInstruction>().registerA
            val compare = matches[2].getInstruction<TwoRegisterInstruction>()
            check(compare.registerA == current) { "Unexpected tab comparison in MainTabView resume" }
            val home = compare.registerB
            check(home < 16 && home != pager) { "Unexpected home tab register in MainTabView resume" }
            // The pager field read and its null check sit between the home index and getCurrentItem.
            val pagerReadIndex = getCurrentItemIndex - 2
            val pagerRead = method.getInstruction(pagerReadIndex)
            check(pagerRead.opcode == Opcode.IGET_OBJECT &&
                (pagerRead as TwoRegisterInstruction).registerA == pager) { "Unexpected pager read in MainTabView resume" }
            check(method.getInstruction(getCurrentItemIndex - 1).opcode == Opcode.IF_EQZ)
            check(method.getInstruction(pagerReadIndex).location.labels.isEmpty()) {
                "Pager read in MainTabView resume is a branch target"
            }
            method.addInstructions(pagerReadIndex, """
                invoke-static {}, $NAVIGATION_TABS->startTabIndex()I
                move-result v$home
            """.trimIndent())
            method.addInstruction(0, "invoke-static {p0}, $NAVIGATION_TABS->onMainTabResumed(Ljava/lang/Object;)V")
            registerHooks(PatchId.CUSTOMIZE_NAVIGATION_TABS, method)
        }

        attachZaxorSettings("attachNavigationTabs")
    }
}
