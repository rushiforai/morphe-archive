package app.zdrgon.patches.beautyframe.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.beautyframe.shared.Constants.COMPATIBILITY_BEAUTY_FRAME
import java.util.logging.Logger

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Premium: every frame is marked Free export and exports without an ad or the paywall, and the premium button and paywall prompts go away. No account or purchase is created; everything the features need is already in the app.",
) {
    compatibleWith(COMPATIBILITY_BEAUTY_FRAME)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        ProfileUiStateConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 v1, 0x1
                const/4 v2, 0x0
            """.trimIndent()
        )

        EntitlementInfosGetActiveFingerprint.method.replaceInstruction(
            0,
            "iget-object v0, v0, Lcom/revenuecat/purchases/EntitlementInfos;->all:Ljava/util/Map;",
        )

        CatalogExportAccessFingerprint.method.replaceInstruction(
            31,
            "sget-object v1, Lcom/torukmakto/beautyframe/model/ExportAccess;->FREE:Lcom/torukmakto/beautyframe/model/ExportAccess;",
        )

        EntitlementInfoIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
        logger.info("Beauty Frame: premium state pinned to premium.")
    }
}
