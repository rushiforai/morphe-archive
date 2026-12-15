package app.zdrgon.patches.structured.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.structured.shared.Constants.COMPATIBILITY_STRUCTURED
import java.util.logging.Logger

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Structured Pro: repeating tasks, Structured AI planning and the extra notification and customisation options. The parts that run on Structured's own servers (account sync and the AI service itself) still need their servers; everything stored and checked in the app is unlocked. No account or purchase is created.",
) {
    compatibleWith(COMPATIBILITY_STRUCTURED)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        ProSubscriptionStateConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 v1, 0x1
                const/4 v2, 0x1
                const/4 v3, 0x0
            """.trimIndent()
        )

        FoldResultConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 v1, 0x1
                const/4 v2, 0x1
            """.trimIndent()
        )

        EntitlementInfoIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
        logger.info("Structured: Pro state pinned to Pro.")
    }
}
