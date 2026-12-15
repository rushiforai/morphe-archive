package app.zdrgon.patches.alwaysonedge.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.alwaysonedge.shared.Constants.COMPATIBILITY_ALWAYS_ON_EDGE
import java.util.logging.Logger

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Turns on Premium for good: all lighting options, always-on display, wallpaper and tools, as if the one-time Lifetime purchase were bought.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALWAYS_ON_EDGE)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        PremiumStateReaderFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "p_new"
                invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :aoe_premium_true
                const-string v0, "pw_new"
                invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :aoe_premium_true
                const-string v0, "isLifetime"
                invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :aoe_premium_true
                goto :aoe_not_premium
                :aoe_premium_true
                const/4 v0, 0x1
                return v0
                :aoe_not_premium
            """.trimIndent()
        )
        logger.info("Always On Edge: Premium reader pinned (MMKV.getBoolean answers true for p_new, pw_new and isLifetime).")
    }
}
