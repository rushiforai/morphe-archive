/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/** The constructor of the `refreshView` callback of the app detail page's video ad slot, which fills the slot with the server's ad. */
private val refreshAdSlotFingerprint = Fingerprint(
    name = "<init>",
    parameters = listOf("Lcom/apkpure/aegon/v2/app/detail/AppDetailVideoAdView;"),
    filters = listOf(string("refreshView()V")),
)

internal val hideAppDetailAdsPatch = patch {
    execute {
        val method = mutableClassDefBy(refreshAdSlotFingerprint.classDef).methods.singleOrNull {
            it.name == "invoke" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("APKPure: app detail ad slot refresh not found.")
        // The callback's receiver field, read by the first instruction that loads an object off `this`.
        val receiver = method.instructions.firstOrNull { it.opcode == Opcode.IGET_OBJECT }
            ?.let { (it as ReferenceInstruction).reference.toString() }
            ?: throw PatchException("APKPure: receiver of the app detail ad slot callback not found.")
        method.addInstructions(
            0,
            """
                move-object/from16 v1, p0
                iget-object v0, v1, $receiver
                check-cast v0, Landroid/view/View;
                const/16 v1, 0x8
                invoke-virtual { v0, v1 }, Landroid/view/View;->setVisibility(I)V
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """,
        )
    }
}
