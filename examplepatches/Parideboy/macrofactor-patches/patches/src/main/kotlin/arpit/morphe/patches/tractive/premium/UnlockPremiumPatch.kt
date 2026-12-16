package arpit.morphe.patches.tractive.premium

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.tractive.pairip.disablePairIpPatch
import arpit.morphe.patches.tractive.shared.Constants.COMPATIBILITY_TRACTIVE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Unlocks Tractive Premium.
 *
 * Tractive keeps the subscription in its Room database, filled from the backend sync, and the UI
 * gates everything on the value read back from it. Three lookups sit between that row and the
 * screens, and each is forced here:
 *
 * 1. `Subscription$Status$Companion.fromValue(status)` → `ACTIVE`. This is what
 *    `calculateDetailedSubscriptionState` calls first, so the app resolves the account to
 *    `SubscriptionStatus.Active` instead of `Expired` / `Unknown`, and the dozen
 *    `instanceof Active` checks in the tracking, history, fence, radar and health controllers all
 *    pass.
 * 2. `Subscription$PlanType$Companion.fromValue(plan_type_used)` → `PREMIUM`, for the call sites
 *    that compare the plan itself rather than the status.
 * 3. The aggregate `isPremiumUser` flag derived from `COUNT(*) … plan_type_used = 'PREMIUM' AND
 *    status = 'ACTIVE'`, whose `> 0` branch is turned into a constant `true`.
 *
 * Play Billing is not touched and no purchase is faked: the account still shows the real (empty)
 * subscription, and restore-purchases stays truthful.
 *
 * Everything Tractive serves only to paying accounts from its backend — the live-tracking session
 * token, historical positions outside the free window, server-computed activity — still comes from
 * the real subscription state on the server and can stay locked.
 */
private const val SUBSCRIPTION = "Lcom/tractive/android/common/data/models/subscription/Subscription"
private const val STATUS = "$SUBSCRIPTION\$Status;"
private const val PLAN_TYPE = "$SUBSCRIPTION\$PlanType;"

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks the Tractive Premium surfaces computed on the device (Pro badge, " +
        "paywall bypass, history, fence, radar and activity screens) by reporting the stored " +
        "subscription as ACTIVE on the PREMIUM plan. Features Tractive serves only to subscribed " +
        "accounts from its backend can still stay locked.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRACTIVE)

    dependsOn(disablePairIpPatch)

    execute {
        // Both lookups are iterators over the enum's entries; `p0` is the receiver, so the whole
        // body is replaced by a constant and the parameter register is reused as the return slot.
        SubscriptionStatusFromValueFingerprint.method.replaceInstructions(
            0,
            """
                sget-object p0, ${STATUS}->ACTIVE:${STATUS}
                return-object p0
            """.trimIndent(),
        )

        SubscriptionPlanTypeFromValueFingerprint.method.replaceInstructions(
            0,
            """
                sget-object p0, ${PLAN_TYPE}->PREMIUM:${PLAN_TYPE}
                return-object p0
            """.trimIndent(),
        )

        // `number_of_premium_subscriptions` is read, then branched on with `if-lez`; the boolean
        // the mapper returns is the branch's own local, so replacing the branch with a constant
        // keeps the rest of the mapper (row list, dunning check) intact.
        val mapper = PremiumSubscriptionCountFingerprint.method
        val instructions = mapper.implementation?.instructions?.toList()
            ?: throw PatchException("premium count mapper has no body to patch")
        val readIndex = instructions.indices.firstOrNull { index ->
            val read = instructions[index]
            read.opcode == Opcode.INVOKE_STATIC &&
                (read as ReferenceInstruction).reference
                    .toString()
                    .contains("Landroid/database/Cursor;Ljava/lang/String;)I") &&
                instructions.getOrNull(index - 1)?.let { previous ->
                    previous.opcode == Opcode.CONST_STRING &&
                        (previous as ReferenceInstruction).reference
                            .toString()
                            .contains("number_of_premium_subscriptions")
                } == true
        } ?: throw PatchException("premium count mapper no longer reads its count column")
        val branchIndex = (readIndex until instructions.size).firstOrNull { index ->
            instructions[index].opcode == Opcode.IF_LEZ
        } ?: throw PatchException("premium count mapper no longer branches on the count")
        val flag = (instructions[branchIndex] as OneRegisterInstruction).registerA
        mapper.replaceInstructions(branchIndex, "const/4 v$flag, 0x1")
    }
}
