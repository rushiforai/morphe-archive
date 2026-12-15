package app.zdrgon.patches.photoretouch.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.photoretouch.shared.Constants.COMPATIBILITY_PHOTO_RETOUCH
import app.zdrgon.patches.photoretouch.shared.Strings
import java.util.logging.Logger

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = Strings.UNLOCK_PREMIUM_NAME,
    description = Strings.UNLOCK_PREMIUM_DESCRIPTION,
) {
    compatibleWith(COMPATIBILITY_PHOTO_RETOUCH)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        ProStateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
        IsProFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
        BaseActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lmq0;->V()Lcf3;
                move-result-object v0
                sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static {v0, v1}, Lsq0;->q(Lcf3; Ljava/lang/Object;)V
            """.trimIndent()
        )
        logger.info(Strings.UNLOCK_PREMIUM_LOG)
    }
}
