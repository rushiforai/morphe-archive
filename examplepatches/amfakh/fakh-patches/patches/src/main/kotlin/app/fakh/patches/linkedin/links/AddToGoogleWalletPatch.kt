/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.linkedin.links

import app.fakh.patches.linkedin.shared.Constants.COMPATIBILITY_LINKEDIN
import app.fakh.patches.linkedin.shared.Constants.EXTENSION_PACKAGE
import app.fakh.patches.linkedin.shared.markIncluded
import app.fakh.patches.linkedin.shared.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val ACTIONS = "Lcom/linkedin/android/infra/sdui/actions"
private const val HANDLER = "$ACTIONS/PresentGoogleWalletPassViewActionHandler;"
private const val PAY_CLIENT_FACTORY = "$ACTIONS/GoogleWalletPayClientFactory;"
private const val ACTION_CONTEXT = "Lcom/linkedin/android/infra/sdui/action/ActionContext;"
private const val ACTION = "Lcom/linkedin/sdui/viewdata/action/ActionViewData;"
private const val ACTION_LIST = "Lcom/linkedin/sdui/viewdata/action/ActionListViewData;"
private const val PRESENT_PASS = "Lcom/linkedin/sdui/viewdata/action/PresentGoogleWalletPassViewData;"

/**
 * The tap on "Add to Google Wallet": reads the pass from the action, refuses a blank one, then asks Play services
 * whether passes can be saved. The method sits in a merged lambda class, so only what it does identifies it.
 */
private object PresentGoogleWalletPassFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(definingClass = ACTION_CONTEXT, name = "action"),
        fieldAccess(definingClass = PRESENT_PASS, name = "jwt"),
        string("Cannot present Google Wallet pass with a blank JWT"),
        fieldAccess(definingClass = HANDLER, name = "payClientFactory"),
        opcode(Opcode.NEW_INSTANCE),
    ),
)

@Suppress("unused")
val addToGoogleWalletPatch = patch(
    name = "Add to Google Wallet",
    description = "Makes \"Add to Google Wallet\" on your business card work by opening Google's page for saving the " +
        "card.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LINKEDIN)
    category("Feature")
    dependsOn(settingsPatch)

    execute {
        // A LinkedIn version without the button has nothing to fix.
        if (mutableClassDefByOrNull(HANDLER) == null) return@execute

        val matches = PresentGoogleWalletPassFingerprint.instructionMatches
        val context = matches[0].getInstruction<TwoRegisterInstruction>().registerB
        val jwt = matches[1].getInstruction<TwoRegisterInstruction>().registerA
        val factory = matches[3].getInstruction<TwoRegisterInstruction>().registerA
        // The branch for a pass that is not blank jumps to the payClientFactory read, so the hook goes right after it.
        val index = matches[3].index + 1
        if (matches[4].index != index) throw PatchException("Google Wallet client is not created where expected")

        PresentGoogleWalletPassFingerprint.method.apply {
            // LinkedIn overwrites this register next, so it is free here.
            val free = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructionsWithLabels(
                index,
                """
                    iget-object v$free, v$factory, $PAY_CLIENT_FACTORY->activity:Landroid/app/Activity;
                    invoke-static { v$free, v$jwt }, $EXTENSION_PACKAGE/GoogleWallet;->save(Landroid/app/Activity;Ljava/lang/String;)Z
                    move-result v$free
                    if-eqz v$free, :stock
                    iget-object v$free, v$context, $ACTION_CONTEXT->action:$ACTION
                    check-cast v$free, $PRESENT_PASS
                    iget-object v$free, v$free, $PRESENT_PASS->onSuccess:$ACTION_LIST
                    invoke-static { v$context, v$free }, $HANDLER->executeCallback($ACTION_CONTEXT$ACTION_LIST)V
                    return-object v$context
                """,
                ExternalLabel("stock", getInstruction(index))
            )
        }

        markIncluded("isAddToGoogleWalletIncluded")
    }
}
