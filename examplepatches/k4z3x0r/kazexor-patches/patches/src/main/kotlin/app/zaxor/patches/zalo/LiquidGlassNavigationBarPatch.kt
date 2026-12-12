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
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Resource IDs in this APK are sget reads of non-final R fields on obfuscated R classes, so the
// fingerprints match the R field name (stable) instead of resourceLiteral.

/** MainTabFrameLayout.onLayout: shifts the pager child down by actionBarHeight (`add-int/2addr vTop, vBarH`). */
private object MainTabFrameLayoutLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;",
    name = "onLayout",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z", "I", "I", "I", "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = "Landroid/view/View;"),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
        opcode(Opcode.ADD_INT_2ADDR, MatchAfterImmediately()),
        opcode(Opcode.ADD_INT_2ADDR, MatchAfterImmediately()),
        opcode(Opcode.ADD_INT_2ADDR, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "layout", location = MatchAfterImmediately()),
    ),
)

/** MainTabFrameLayout.onMeasure: the pager's EXACTLY height = H - actionBar - height_tab_main - bottomSpacing. */
private object MainTabFrameLayoutMeasureFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;",
    name = "onMeasure",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "getResources"),
        fieldAccess(opcode = Opcode.SGET, name = "height_tab_main", type = "I"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getDimensionPixelSize"),
        opcode(Opcode.SUB_INT_2ADDR),
        fieldAccess(opcode = Opcode.IGET, definingClass = "this", type = "I"),
        opcode(Opcode.SUB_INT_2ADDR, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View\$MeasureSpec;", name = "makeMeasureSpec",
            location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "measure"),
    ),
)

/** MainTabView's inset handler (d6 on 26.11.01): sets bottomSpacing and bar height = 52dp + inset.bottom. */
private object MainTabInsetsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/View;", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "maintab_root_layout", type = "I"),
        checkCast("Lcom/zing/zalo/uicontrol/MainTabFrameLayout;"),
        methodCall(definingClass = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;", name = "setBottomSpacing"),
        methodCall(definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;", name = "getOriginMainTabHeight"),
        opcode(Opcode.IGET),
        opcode(Opcode.ADD_INT_2ADDR, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "setLayoutParams"),
    ),
)

/** MainTabView.onCreateView (n5 on 26.11.01): inflates maintab_zview and wires the tab bar. */
private object MainTabCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        string("onCreateView"),
        fieldAccess(opcode = Opcode.SGET, name = "maintab_zview", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "sliding_tabs", type = "I"),
        checkCast("Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;"),
        methodCall(definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;", name = "setViewPager"),
        fieldAccess(opcode = Opcode.SGET, name = "maintab_tip_container", type = "I"),
    ),
)

internal val liquidGlassNavigationBarPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.LIQUID_GLASS_NAVIGATION_BAR)
        check(MainTabFrameLayoutLayoutFingerprint.matchAll(1..1).size == 1)
        check(MainTabFrameLayoutMeasureFingerprint.matchAll(1..1).size == 1)
        check(MainTabInsetsFingerprint.matchAll(1..1).size == 1)
        check(MainTabCreateViewFingerprint.matchAll(1..1).size == 1)

        // 0. Pager top offset: when opt-in Full-Bleed Floating Glass is enabled, keep pager at y=0
        //    so conversations scroll live behind the floating top search & filter glass capsules.
        MainTabFrameLayoutLayoutFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val addTopMatch = fingerprint.instructionMatches[2]
            val addTopIndex = addTopMatch.index
            val addTop = addTopMatch.getInstruction<TwoRegisterInstruction>()
            val topReg = addTop.registerA
            val barHReg = addTop.registerB
            val thisReg = method.implementation!!.registerCount - 6
            check(thisReg in 0..15 && topReg in 0..15 && barHReg in 0..15) {
                "Unexpected register bounds in MainTabFrameLayout.onLayout (this=$thisReg, top=$topReg, barH=$barHReg)"
            }
            method.removeInstruction(addTopIndex)
            method.addInstructions(
                addTopIndex,
                """
                    invoke-static {p0, v$topReg, v$barHReg}, $LIQUID_GLASS_NAV->pagerTop(Landroid/view/View;II)I
                    move-result v$topReg
                """.trimIndent(),
            )
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        // 1. Pager height: before the pager's makeMeasureSpec(height, EXACTLY), let the extension
        //    give back the bar height and bottom spacing when this screen was wrapped.
        MainTabFrameLayoutMeasureFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val matches = fingerprint.instructionMatches
            val subtract = matches[5].getInstruction<TwoRegisterInstruction>()
            val makeSpecIndex = matches[6].index
            val makeSpec = method.getInstruction<FiveRegisterInstruction>(makeSpecIndex)
            check(makeSpec.registerCount == 2 && makeSpec.registerC == subtract.registerA) {
                "Unexpected pager height register in MainTabFrameLayout.onMeasure"
            }
            val height = makeSpec.registerC
            check(height < 16)
            method.addInstructions(makeSpecIndex, """
                invoke-static {p0, v$height}, $LIQUID_GLASS_NAV->pagerHeight(Landroid/view/View;I)I
                move-result v$height
            """.trimIndent())
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        // 2. Insets: after the original sets bottomSpacing and bar height = 52dp + inset, put the bar
        //    back to 52dp and lift the pill by inset + 12dp instead.
        MainTabInsetsFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val matches = fingerprint.instructionMatches
            val inset = matches[4].getInstruction<TwoRegisterInstruction>().registerA
            check(matches[5].getInstruction<TwoRegisterInstruction>().registerB == inset)
            val setLayoutParams = matches[6].getInstruction<FiveRegisterInstruction>()
            val tab = setLayoutParams.registerC
            val returnIndex = matches[6].index + 1
            check(method.getInstruction(returnIndex).opcode == Opcode.RETURN_VOID &&
                returnIndex == method.implementation!!.instructions.size - 1) {
                "Unexpected end of MainTabView's inset handler"
            }
            check(tab < 16 && inset < 16)
            method.addInstruction(returnIndex,
                "invoke-static {v$tab, v$inset}, $LIQUID_GLASS_NAV->onInsets(Landroid/view/View;I)V")
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        // 3. Wrap: before onCreateView returns the inflated MainTabFrameLayout, move the tab bar into
        //    the glass view.
        MainTabCreateViewFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val instructions = method.implementation!!.instructions
            val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
            check(returns.size == 1) { "Expected one return in MainTabView.onCreateView, found ${returns.size}" }
            val returnIndex = returns.single()
            check(returnIndex > fingerprint.instructionMatches.last().index)
            val root = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
            check(root < 16)
            method.addInstruction(returnIndex, "invoke-static {v$root}, $LIQUID_GLASS_NAV->wrap(Landroid/view/View;)V")
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        attachZaxorSettings("attachLiquidGlassNav")
    }
}
