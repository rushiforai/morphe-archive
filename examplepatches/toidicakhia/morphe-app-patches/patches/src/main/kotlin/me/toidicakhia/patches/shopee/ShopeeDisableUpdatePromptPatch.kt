package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY

@Suppress("unused")
val shopeeDisableUpdatePromptPatch = patch(
    name = "Disable app update prompt",
    description = "Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)

    execute {
        ShopeeInAppUpdateResolveFingerprint.matchSingle().method.addInstructions(
            0,
            """
                sget-object v0, Lcom/shopee/inappupdate/store/model/UpdateType;->SKIP:Lcom/shopee/inappupdate/store/model/UpdateType;
                return-object v0
            """.trimIndent(),
        )

        ShopeeLegacyInAppUpdateFingerprint.matchSingle().method.returnEarly(false)
    }
}
