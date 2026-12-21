package app.v4n1x.patches.chargeprice.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.v4n1x.patches.chargeprice.shared.Constants.COMPATIBILITY_CHARGEPRICE
import app.v4n1x.patches.chargeprice.shared.Constants.SUPPORTED_CHARGEPRICE_VERSIONS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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
