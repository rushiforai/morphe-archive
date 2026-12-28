/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val ARRANGER = "Lapp/zaxor/extension/zalo/chat/ComposerIconArranger;"

private object ComposerFunctionRowFingerprint : Fingerprint(
    definingClass = ZALO_CHAT_INPUT_BAR,
    name = "setupLayoutRightFunctions",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/ViewGroup;", name = "removeAllViews"),
        methodCall(definingClass = "Landroid/view/ViewGroup;", name = "addView",
            parameters = listOf("Landroid/view/View;", "I", "I")),
    ),
)

internal val composerIconArrangerPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.COMPOSER_ICON_ARRANGER)
        check(ComposerFunctionRowFingerprint.matchAll(1..1).size == 1)
        val method = ComposerFunctionRowFingerprint.method
        // The first instruction loads the button group; its register holds it for the whole method.
        val first = method.implementation!!.instructions.first()
        val field = (first as? ReferenceInstruction)?.reference as? FieldReference
        check(first.opcode == Opcode.IGET_OBJECT && field?.type == "Landroid/widget/LinearLayout;") {
            "ComposerIconArranger: unexpected prologue in ${method.name}"
        }
        val group = (first as TwoRegisterInstruction).registerA
        val hooked = insertSafeReturnVoidHook(
            method,
            "invoke-static {v$group}, $ARRANGER->apply(Landroid/widget/LinearLayout;)V",
            "Zalo/ComposerIconArranger",
        )
        check(hooked > 0)
        registerHooks(PatchId.COMPOSER_ICON_ARRANGER, method)
        attachZaxorSettings("attachComposerIconArranger")
    }
}
