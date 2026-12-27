package io.github.slyakotdev.patches.childgrowthtracker.pro

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.slyakotdev.patches.childgrowthtracker.misc.installValidationBypassPatch
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER
import io.github.slyakotdev.patches.childgrowthtracker.shared.overrideBooleanPreferences
import io.github.slyakotdev.patches.childgrowthtracker.shared.overridePreferences

private const val ENTITLEMENT_STATE_PREFIX = "EntitlementState(hasAdFree="

// DataStore keys of the purchase flags.
private val PURCHASE_FLAGS = arrayOf("purch_adfree", "purch_premium", "purch_premium_plus", "purch_unlimited")

// DataStore keys of the purchase history shown on the Upgrades screen.
private val PURCHASE_SETS = listOf("local_purchases", "all_purchases")

// Constants of the purchase enum stored in those sets.
private val ENTITLEMENTS = listOf("AD_FREE", "PREMIUM", "PREMIUM_SUB", "PREMIUM_PLUS", "UNLIMITED")

@Suppress("unused")
val unlockPaidFeaturesPatch = patch(
    name = "Unlock paid features",
    description = "Unlocks Ad-Free, Premium, Premium+ and Unlimited (all growth curves, PDF reports, " +
        "cloud limits, home screen widgets and no ads), marks every tier as owned, hides the Play Billing " +
        "upgrade catalog, and bypasses the app's Play license and signature checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(installValidationBypassPatch)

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
        overrideBooleanPreferences(true, *PURCHASE_FLAGS)

        val entitlementFields = entitlementFields()
        overridePreferences(
            PURCHASE_SETS,
            """
                new-instance t0, Ljava/util/LinkedHashSet;
                invoke-direct {t0}, Ljava/util/LinkedHashSet;-><init>()V
                ${entitlementFields.joinToString("\n") { field ->
                    """
                        sget-object t1, ${field.definingClass}->${field.name}:${field.type}
                        invoke-interface {t0, t1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
                    """.trimIndent()
                }}
                return-object t0
            """,
        )

        // 3. Hide the "Available Upgrades" store catalog on the Upgrades screen. Google Play
        //    Billing cannot return products for a re-signed/cloned build, which leaves the
        //    catalog section spinning forever. Keep the "Current Features" section and the
        //    Manage Subscriptions / Restore purchases buttons.
        val upgradesScreen = UpgradesScreenFingerprint.method
        val instructions = upgradesScreen.implementation!!.instructions.toList()

        // The section starts by resolving its title from a lazy string resource. That is the first
        // static field read directly followed by getValue().
        val catalogHeaderIndex = instructions.indices.first { index ->
            instructions[index].opcode == Opcode.SGET_OBJECT &&
                (instructions[index + 1].getReference<MethodReference>())?.name == "getValue"
        }
        // The two buttons below it are the last two fields read from the lambda itself.
        val catalogFooterIndex = instructions.indices.filter { index ->
            instructions[index].opcode == Opcode.IGET_OBJECT &&
                instructions[index].getReference<FieldReference>()?.definingClass == upgradesScreen.definingClass
        }.takeLast(2).first()

        // `composer.startReplaceableGroup(CATALOG_GROUP_KEY)`
        val startGroup = instructions[
            instructions.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == CATALOG_GROUP_KEY } + 1,
        ]
        val composerRegister = (startGroup as FiveRegisterInstruction).registerC
        // `restoreButton(field, composer, 0)`: the register that has to hold 0 for the footer.
        val zeroRegister = (instructions[catalogFooterIndex + 1] as FiveRegisterInstruction).registerE

        check(catalogHeaderIndex < catalogFooterIndex) {
            "Could not locate the Available Upgrades catalog section"
        }

        // The footer normally runs inside a Compose replaceable group that the catalog section
        // opens (and closes again with `endReplaceableGroup` after the footer). Since the jump
        // skips that opener, open an equivalent group here so the footer's close stays balanced.
        upgradesScreen.addInstructions(
            catalogHeaderIndex,
            """
                const/4 v$zeroRegister, 0x0
                const v1, $CATALOG_GROUP_KEY
                invoke-virtual {v$composerRegister, v1}, ${startGroup.getReference<MethodReference>()}
                goto/16 :after_products
            """,
            ExternalLabel("after_products", instructions[catalogFooterIndex]),
        )
    }
}

/** Fields of the purchase enum, located through its constant names. */
private fun entitlementFields(): List<FieldReference> {
    val entitlementEnum = classDefByStrings("PREMIUM_PLUS").single { it.superclass == "Ljava/lang/Enum;" }
    val fields = mutableMapOf<String, FieldReference>()
    var name: String? = null

    entitlementEnum.methods.single { it.name == "<clinit>" }.implementation!!.instructions.forEach { instruction ->
        instruction.getReference<StringReference>()?.let { name = it.string }
        if (instruction.opcode == Opcode.SPUT_OBJECT) {
            val constant = name ?: return@forEach
            instruction.getReference<FieldReference>()?.let { fields.putIfAbsent(constant, it) }
        }
    }
    return ENTITLEMENTS.map { fields[it] ?: error("Entitlement '$it' was not found") }
}
