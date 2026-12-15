package app.zdrgon.patches.trebedit.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.trebedit.shared.Constants.COMPATIBILITY_TREBEDIT
import java.util.logging.Logger

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks the Pro features, including the premium editor themes and code suggestions, and the menu shows the subscription as active. No account or purchase is created; everything the features need is already in the app.",
) {
    compatibleWith(COMPATIBILITY_TREBEDIT)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        PremiumAccessFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, LD5/e;->a:LD5/e;
                return-object v0
            """.trimIndent()
        )

        PremiumStateMappingFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, LD5/e;->a:LD5/e;
                return-object v0
            """.trimIndent()
        )

        BillingServiceConstructorFingerprint.method.addInstructions(
            15,
            """
                sget-object v2, Lt5/c;->c:Lt5/c;
                invoke-static { v2 }, LF7/P;->b(Ljava/lang/Object;)LF7/X;
                move-result-object v2
                new-instance v4, LF7/K;
                invoke-direct { v4, v2 }, LF7/K;-><init>(LF7/I;)V
                iput-object v4, v7, Lt5/b;->h:LF7/K;
                iget-object v3, v7, Lt5/b;->g:LF7/X;
            """.trimIndent()
        )
        logger.info("TrebEdit: premium access state pinned to FullAccess (getter + state flow); billing subscription flow exposed to consumers pinned to ONGOING.")
    }
}
