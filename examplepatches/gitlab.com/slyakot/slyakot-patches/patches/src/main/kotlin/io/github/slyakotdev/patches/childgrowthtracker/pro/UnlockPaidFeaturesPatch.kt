package io.github.slyakotdev.patches.childgrowthtracker.pro

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.childgrowthtracker.misc.pairIpBypassPatch
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER

private const val ENTITLEMENT_STATE_PREFIX = "EntitlementState(hasAdFree="

// Purchase preference entries in A.2026.11.12. All are stored in the app's DataStore.
private val PURCHASE_BOOL_PREF_FIELDS = listOf(
    "Lmu4;->u:Liu4;", // ad-free
    "Lmu4;->v:Liu4;", // premium
    "Lmu4;->z:Liu4;", // premium+
    "Lmu4;->A:Liu4;", // unlimited
)

// Purchase history sets used by the Upgrades screen (all purchases / local purchases).
private val PURCHASE_SET_PREF_FIELDS = listOf(
    "Lmu4;->w:Liu4;", // local_purchases
    "Lmu4;->x:Liu4;", // all_purchases
)

@Suppress("unused")
val unlockPaidFeaturesPatch = patch(
    name = "Unlock paid features",
    description = "Unlocks Ad-Free, Premium, Premium+ and Unlimited (all growth curves, PDF reports, " +
        "cloud limits and no ads), marks every tier as owned, hides the Play Billing upgrade catalog, " +
        "and bypasses the app's Play license check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(pairIpBypassPatch)

    execute {
        // 1. Force every EntitlementState instance to report all four paid entitlements as active.
        //    The model is a 4-boolean class with toString() containing "EntitlementState(hasAdFree=".
        val entitlementClass = classDefByStrings(
            ENTITLEMENT_STATE_PREFIX,
            StringComparisonType.STARTS_WITH,
        ).single()

        val entitlementConstructor = mutableClassDefBy(entitlementClass).methods.single { method ->
            method.name == "<init>" && method.parameterTypes.size == 4
        }

        // Overwrite the four boolean parameters before the constructor stores them into fields.
        entitlementConstructor.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
                const/4 p3, 0x1
                const/4 p4, 0x1
            """,
        )

        // 2. Several screens and the ad-gating flows read the purchase flags directly from
        //    DataStore rather than through EntitlementState. Make every read of those four
        //    flags return true, and make the Upgrades screen's purchase-history sets contain
        //    every entitlement so all tiers show as owned/active.
        //    All preference streams and one-shot reads end up in this method (directly or via
        //    the nested preference flow mapper).
        val forceBoolBranches = PURCHASE_BOOL_PREF_FIELDS.joinToString("\n") { field ->
            """
                sget-object t0, $field
                if-eq p1, t0, :force_true
            """.trimIndent()
        }

        val forceSetBranches = PURCHASE_SET_PREF_FIELDS.joinToString("\n") { field ->
            """
                sget-object t0, $field
                if-eq p1, t0, :force_owned_set
            """.trimIndent()
        }

        val addOwnedEntitlements = listOf("a", "b", "c", "d", "e").joinToString("\n") { field ->
            """
                sget-object t1, Lzq;->$field:Lzq;
                invoke-interface {t0, t1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
            """.trimIndent()
        }

        PreferenceValueReaderFingerprint.method.addInstructions(
            0,
            """
                $forceBoolBranches
                $forceSetBranches
                goto :not_purchase_pref
                :force_true
                sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object p0
                :force_owned_set
                new-instance t0, Ljava/util/LinkedHashSet;
                invoke-direct {t0}, Ljava/util/LinkedHashSet;-><init>()V
                $addOwnedEntitlements
                return-object t0
                :not_purchase_pref
                nop
            """,
        )

        // 3. Hide the "Available Upgrades" store catalog on the Upgrades screen. Google Play
        //    Billing cannot return products for a re-signed/cloned build, which leaves the
        //    catalog section spinning forever. Keep the "Current Features" section and the
        //    Manage Subscriptions / Restore purchases buttons.
        val upgradesItemLambda = mutableClassDefBy("Lqn6;").methods.single { method ->
            method.name == "invoke" && method.parameterTypes.size == 3
        }
        val instructions = upgradesItemLambda.implementation!!.instructions

        val catalogHeaderIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lvz5;->M:Lf56;"
        }
        val catalogFooterIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lqn6;->f:Lsi2;"
        }
        check(catalogHeaderIndex >= 0 && catalogFooterIndex > catalogHeaderIndex) {
            "Could not locate the Available Upgrades catalog section in Lqn6;->invoke"
        }

        // The footer normally runs inside a Compose replaceable group that the catalog section
        // opens (and closes again with `endReplaceableGroup` after the footer). Since the jump
        // skips that opener, open an equivalent group here so the footer's close stays balanced.
        // The footer also expects v7 to hold false.
        upgradesItemLambda.addInstructionsAtControlFlowLabel(
            catalogFooterIndex,
            """
                const/4 v7, 0x0
                const v1, -0x62b57b19
                invoke-virtual {v11, v1}, Lok2;->a0(I)V
            """,
        )
        upgradesItemLambda.addInstructions(
            catalogHeaderIndex,
            "goto :after_products",
            ExternalLabel("after_products", catalogFooterIndex),
        )
    }
}
