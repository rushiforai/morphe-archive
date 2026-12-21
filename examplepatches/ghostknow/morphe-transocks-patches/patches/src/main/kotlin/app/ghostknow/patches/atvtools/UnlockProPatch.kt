package app.ghostknow.patches.atvtools

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_ATVTOOLS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BILLING_CLASS = "Lm8/e;"
private const val BILLING_STATE_FIELD = "b"
private const val EMPTY_PURCHASES_CLASS = "LZ8/w;"
private const val MUTABLE_STATE_FLOW = "Lkotlinx/coroutines/flow/MutableStateFlow;"

private const val FAKE_PURCHASE_JSON_RAW =
    """{"orderId":"local_unlock_token","packageName":"dev.vodik7.atvtools","productId":"premium","purchaseTime":1700000000000,"purchaseState":0,"purchaseToken":"local_unlock_token","acknowledged":true,"autoRenewing":false,"quantity":1}"""

// smali string literals escape embedded quotes
private val FAKE_PURCHASE_JSON = FAKE_PURCHASE_JSON_RAW.replace("\"", "\\\"")

/**
 * Unlock Pro without a Play purchase.
 *
 * The app gates every premium feature on the purchase list held by the
 * billing singleton `m8/e`: a `MutableStateFlow` seeded from `Z8/w.b` (an
 * empty list) and refreshed from the Play Billing query. With no purchase
 * on the Google account the list stays empty and the features stay locked.
 *
 * 1. **Constructor** — the empty-list seed (`sget-object Z8/w.b`) is
 *    replaced by a list containing one synthetic `J4/j` purchase whose JSON
 *    carries `local_unlock_token`, so the state starts non-empty.
 *
 * 2. **Billing callback (`m8/e.e`)** — when Play reports an empty list the
 *    synthetic purchase is re-injected before it is pushed into the state
 *    flow, so a later empty query cannot re-lock the app.
 *
 * The bytecode targets are located by stable string constants and
 * instruction shapes (the app is R8-obfuscated), and the patch fails fast
 * with a clear error if a shape changes.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks every premium feature locally: the billing purchase list is seeded with a synthetic purchase (and re-seeded when the Play query returns empty), so the paid gates open without a Play purchase.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ATVTOOLS)
    execute {
        seedFakePurchaseInConstructor()
        reinjectWhenBillingEmpty()
    }
}

/**
 * 1. Replace the empty-list seed in the `m8/e` constructor with a list that
 * holds one synthetic purchase.
 */
private fun seedFakePurchaseInConstructor() {
    val mutableBilling = mutableClassDefBy(BILLING_CLASS)
    val constructor = mutableBilling.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes == listOf("Ldev/vodik7/atvtools/App;", "Ljava/util/List;")
    } ?: throw PatchException("The m8/e constructor was not found.")

    val instructions = constructor.instructions
    val seedIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.SGET_OBJECT &&
            (instruction.reference as? FieldReference)?.let { reference ->
                reference.definingClass == EMPTY_PURCHASES_CLASS && reference.name == "b"
            } == true
    }
    if (seedIndex < 0) {
        throw PatchException("The m8/e constructor does not read the empty purchase list (Z8/w.b).")
    }
    constructor.addInstructions(
        seedIndex,
        """
        new-instance v0, Ljava/util/ArrayList;
        invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
        new-instance v1, LJ4/j;
        const-string v2, "$FAKE_PURCHASE_JSON"
        const-string v3, ""
        invoke-direct {v1, v2, v3}, LJ4/j;-><init>(Ljava/lang/String;Ljava/lang/String;)V
        invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        """.trimIndent(),
    )
    // The original `sget-object p2, Z8/w.b` now sits after the inserted block;
    // point the state flow at the seeded list instead.
    constructor.replaceInstruction(seedIndex + 7, "move-object p2, v0")
}

/**
 * 2. Re-inject the synthetic purchase in the billing callback whenever the
 * Play query yields an empty list.
 */
private fun reinjectWhenBillingEmpty() {
    val mutableBilling = mutableClassDefBy(BILLING_CLASS)
    val billingCallback = mutableBilling.methods.firstOrNull { method ->
        method.name == "e" &&
            method.parameterTypes == listOf("Ljava/util/ArrayList;", "I", "Ljava/util/ArrayList;")
    } ?: throw PatchException("The m8/e billing callback (e) was not found.")

    val instructions = billingCallback.instructions
    val pushIndex = (0 until instructions.size - 1).firstOrNull { index ->
        val current = instructions[index]
        val next = instructions[index + 1]
        current is ReferenceInstruction &&
            current.opcode == Opcode.IGET_OBJECT &&
            (current.reference as? FieldReference)?.let { reference ->
                reference.definingClass == BILLING_CLASS && reference.name == BILLING_STATE_FIELD
            } == true &&
            next is ReferenceInstruction &&
            next.opcode == Opcode.INVOKE_INTERFACE &&
            (next.reference as? MethodReference)?.let { reference ->
                reference.definingClass == MUTABLE_STATE_FLOW && reference.name == "setValue"
            } == true
    } ?: throw PatchException("Could not locate the state push (b.setValue) in the billing callback.")

    billingCallback.addInstructionsWithLabels(
        pushIndex,
        """
        invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z
        move-result v2
        if-eqz v2, :atvtools_reseed
        new-instance v2, LJ4/j;
        const-string v3, "$FAKE_PURCHASE_JSON"
        const-string v4, ""
        invoke-direct {v2, v3, v4}, LJ4/j;-><init>(Ljava/lang/String;Ljava/lang/String;)V
        invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        """.trimIndent(),
        app.morphe.patcher.util.smali.ExternalLabel("atvtools_reseed", instructions[pushIndex]),
    )
}