package me.toidicakhia.patches.proxyman

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY

private const val LIST_BUILDER = "Lgd/a;"

@Suppress("unused")
val proxymanHideProUpsellPatch = patch(
    name = "Hide Pro upsell & billing dialog",
    description = "Hides the Proxyman PRO and Manage Subscription rows and suppresses Play Billing error dialogs.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // More tab main list: filter out the upsell rows after the row list is built.
        val moreRows = ProxymanMoreRowsFingerprint.match().method
        val listBuilderIndex = moreRows.requireMethodCall(LIST_BUILDER, "z")
        val moveResultIndex = moreRows.requireMoveResultAfter(listBuilderIndex)
        moreRows.addInstructions(
            moveResultIndex + 1,
            """
                invoke-static {v14}, $PROXYMAN_RUNTIME->filterMoreRows(Ljava/util/List;)Ljava/util/List;
                move-result-object v14
            """.trimIndent(),
        )

        // Pro screen flow maps billing errors to ShowError events; drop them
        // before the dialog event reaches the UI.
        val billingEvents = ProxymanBillingEventEmitFingerprint.match().method
        val instructions = billingEvents.instructionList()
        val dialogNewInstanceIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                (instruction as? ReferenceInstruction)?.reference is TypeReference &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type == "Lya/k4;"
        }
        if (dialogNewInstanceIndex < 0) {
            throw PatchException("Billing error dialog event not found")
        }
        billingEvents.addInstructions(
            dialogNewInstanceIndex,
            """
                invoke-static {}, $PROXYMAN_RUNTIME->hideBillingDialogs()Z
                move-result v2
                if-eqz v2, :proxyman_show_billing_dialog
                sget-object v1, Lqc/y;->a:Lqc/y;
                return-object v1
                :proxyman_show_billing_dialog
            """.trimIndent(),
        )

        // Feature screens (for example Proxyman Widget) collect the same
        // billing event family into a state field that renders an alert dialog.
        val stateEvents = ProxymanBillingStateEmitFingerprint.match().method
        val stateInstructions = stateEvents.instructionList()
        val stateJ1Index = stateInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INSTANCE_OF &&
                (instruction as? ReferenceInstruction)?.reference is TypeReference &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type == "Lx9/j1;"
        }
        if (stateJ1Index < 0) {
            throw PatchException("Billing error state event not found")
        }
        val stateBranchIndex = stateInstructions[stateJ1Index + 1].let { instruction ->
            if (instruction.opcode == Opcode.IF_EQZ) stateJ1Index + 1 else -1
        }
        if (stateBranchIndex < 0) {
            throw PatchException("Billing error state branch not found")
        }
        stateEvents.addInstructions(
            stateBranchIndex + 1,
            """
                invoke-static {}, $PROXYMAN_RUNTIME->hideBillingDialogs()Z
                move-result v1
                if-eqz v1, :proxyman_show_billing_state
                return-object v11
                :proxyman_show_billing_state
            """.trimIndent(),
        )
    }
}
