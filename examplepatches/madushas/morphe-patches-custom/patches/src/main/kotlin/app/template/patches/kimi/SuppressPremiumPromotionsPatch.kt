package app.template.patches.kimi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.kotlinUnitInstanceField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/** Stops promotional-asset fetches and clears the existing cache. */
@Suppress("unused")
val kimiSuppressPremiumPromotionsPatch = patch(
    name = "Suppress premium promotions",
    description = "Clears promotion_cache and returns Unit from the promotional-assets " +
        "coroutine (jx/c.a) before the PromotionalAssetService/ListPromotionalAssets request. " +
        "Stops remotely supplied promotional cards and banners without changing chat, history " +
        "or account settings.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)

    execute {
        promotionalAssets.method.returnUnitAndClearPromotions(kotlinUnitInstanceField())
    }
}

private fun MutableMethod.returnUnitAndClearPromotions(unitField: String) {
    clearBody()
    ensureRegisters(3)
    addInstructions(
        0,
        """
        sget-object v0, Lq00/b;->b:Lm00/a;
        const-string v1, "promotion_cache"
        const-string v2, ""
        invoke-virtual {v0, v1, v2}, Lm00/a;->t(Ljava/lang/String;Ljava/lang/String;)Z
        sget-object v0, $unitField
        return-object v0
        """.trimIndent(),
    )
}
