package app.v4n1x.patches.chargeprice.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.v4n1x.patches.chargeprice.shared.Constants.COMPATIBILITY_CHARGEPRICE
import app.v4n1x.patches.chargeprice.shared.Constants.SUPPORTED_CHARGEPRICE_VERSIONS
import com.android.tools.smali.dexlib2.Format
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Chargeprice 4.4.0 exposed premium through `SecurePreferencesImpl.getSettingsProducts()`.
 * In 4.5.1 the persistence implementation is obfuscated to `ke7`, and the same product list
 * is returned by `ke7.h()`. Every remote premium check (`fetchRemotePremium` -> local
 * `UserDataController.h()`) builds `UserSettings` from that method, and the purchase
 * controller's local check in `purchase.a.k(...)` is `z || ke7.h().contains(MOBILE_PREMIUM)`.
 *
 * `ke7.n()` reads the persisted `isPremium` flag that seeds the local StateFlow. The purchase
 * controller persists only the billing result `z`, so a cold start would initially see false
 * until the billing refresh runs. Returning true from `n()` keeps the local flag enabled from
 * the start, while `h()` adds `MOBILE_PREMIUM` to the existing product list before returning,
 * keeping both premium paths enabled without login or Play Billing and preserving other
 * persisted products for settings sync and CRM.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium features",
    description = "Unlocks Chargeprice premium features (ad-free map, price filters, route planner, " +
        "favourites, car mode and other client-side gates) without a login or Play purchase while " +
        "preserving existing persisted products. Server-backed account features may still require " +
        "a real account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHARGEPRICE)

    execute {
        check(packageMetadata.packageName == "fr.chargeprice.app" &&
            SUPPORTED_CHARGEPRICE_VERSIONS[packageMetadata.versionName] == packageMetadata.versionCode) {
            "This patch requires the original Chargeprice 4.5.1 (45100000) or 4.5.2 (45200000) package."
        }

        // ke7.h() has 4 registers (v0 result, v1/v2 scratch, p0 = v3). Append MOBILE_PREMIUM
        // to the list produced by the original method right before its only return-object.
        val productsMethod = PremiumProductsFingerprint.method
        val productsImplementation = checkNotNull(productsMethod.implementation) {
            "Chargeprice product getter has no implementation."
        }
        val instructions = productsImplementation.instructions.toList()
        val returnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        check(returnIndex >= 0 && instructions.drop(returnIndex + 1).none { it.opcode == Opcode.RETURN_OBJECT }) {
            "Chargeprice product getter must have exactly one return-object."
        }
        val returnRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
        check(returnRegister == 0 && productsImplementation.registerCount == 4) {
            "Unexpected Chargeprice product getter register layout: return=v$returnRegister, registers=${productsImplementation.registerCount}."
        }
        // The original loop-exit branch targets the return-object, so inserting before the
        // return would leave the injected block unreachable. Capture those branches first and
        // retarget them to the start of the injected block after insertion.
        val branchesToReturn = productsImplementation.branchIndicesTargeting(returnIndex)
        check(branchesToReturn.isNotEmpty()) {
            "Chargeprice product getter has no branch to its return-object."
        }
        productsMethod.addInstructionsWithLabels(
            returnIndex,
            """
                sget-object v2, Lfr/chargeprice/core/internal/model/local/user/UserSettings${'$'}Product;->MOBILE_PREMIUM:Lfr/chargeprice/core/internal/model/local/user/UserSettings${'$'}Product;
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :already_present
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            """.trimIndent(),
            ExternalLabel("already_present", productsMethod.getInstruction(returnIndex)),
        )
        productsImplementation.redirectBranchesTo(branchesToReturn, returnIndex)

        // Settings sync writes the backend product list via ke7.u(List). When the backend
        // returns a list, that write replaces the locally injected product, so add it to the
        // list that is about to be serialised. Unlike the getter, that list holds the products'
        // String values (the loop above maps each product through getValue()), so the premium
        // product's value must be added, not the enum itself. At that point v1 holds the
        // serialisation list, v0 the settings key and v3 the editor (all still needed for
        // putStringSet/apply); v2 (conversion temp) and v4 (iterator, overwritten by the
        // serialised set) are dead.
        val setterMethod = PremiumProductsSetterFingerprint.method
        val setterImplementation = checkNotNull(setterMethod.implementation) {
            "Chargeprice product setter has no implementation."
        }
        val setterInstructions = setterImplementation.instructions.toList()
        val serializeIndex = setterInstructions.indexOfLast { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && reference.definingClass == "Le51;" && reference.name == "l1"
        }
        check(serializeIndex >= 0 && setterImplementation.registerCount == 5) {
            "Unexpected Chargeprice product setter layout: registers=${setterImplementation.registerCount}."
        }
        // As in the getter, the original loop-exit branch targets the serialisation call.
        // Retarget it to the injected block so the premium value is added on every path.
        val branchesToSerialize = setterImplementation.branchIndicesTargeting(serializeIndex)
        check(branchesToSerialize.isNotEmpty()) {
            "Chargeprice product setter has no branch to its serialisation call."
        }
        setterMethod.addInstructionsWithLabels(
            serializeIndex,
            """
                sget-object v2, Lfr/chargeprice/core/internal/model/local/user/UserSettings${'$'}Product;->MOBILE_PREMIUM:Lfr/chargeprice/core/internal/model/local/user/UserSettings${'$'}Product;
                invoke-virtual {v2}, Lfr/chargeprice/core/internal/model/local/user/UserSettings${'$'}Product;->getValue()Ljava/lang/String;
                move-result-object v2
                invoke-virtual {v1, v2}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z
                move-result v4
                if-nez v4, :already_present
                invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            """.trimIndent(),
            ExternalLabel("already_present", setterMethod.getInstruction(serializeIndex)),
        )
        setterImplementation.redirectBranchesTo(branchesToSerialize, serializeIndex)

        // ke7.n() has 3 registers (p0 = v2), so v0 is free at method entry.
        val premiumFlagMethod = LocalPremiumFlagFingerprint.method
        check(premiumFlagMethod.implementation != null) { "Chargeprice premium flag getter has no implementation." }
        premiumFlagMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}

private fun MutableMethodImplementation.branchIndicesTargeting(targetIndex: Int): List<Int> {
    val current = instructions.toList()
    val targetAddress = current.take(targetIndex).sumOf { it.codeUnits }
    var address = 0
    return buildList {
        current.forEachIndexed { index, instruction ->
            if (instruction is OffsetInstruction && address + instruction.codeOffset == targetAddress) {
                add(index)
            }
            address += instruction.codeUnits
        }
    }
}

private fun MutableMethodImplementation.redirectBranchesTo(branchIndices: List<Int>, targetIndex: Int) {
    val target = newLabelForIndex(targetIndex)
    branchIndices.forEach { index ->
        val branch = instructions[index]
        check(branch.opcode.format == Format.Format21t) {
            "Unexpected Chargeprice branch format: ${branch.opcode.format}."
        }
        replaceInstruction(
            index,
            BuilderInstruction21t(branch.opcode, (branch as Instruction21t).registerA, target),
        )
    }
}
