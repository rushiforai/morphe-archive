package app.zdrgon.patches.accessdots.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.accessdots.shared.Constants.COMPATIBILITY_ACCESS_DOTS

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes all ads. The ads in Settings never load, and app-open and rewarded ads are stopped before they can load.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ACCESS_DOTS)

    execute {
        val returnVoid = """
            return-void
        """.trimIndent()

        NativeAdLoadFingerprint.method.addInstructions(0, returnVoid)

        DoNotLoadOrShowAdFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        AppOpenLoadFingerprint.method.addInstructions(0, returnVoid)
        AppOpenPreloadFingerprint.method.addInstructions(0, returnVoid)
        AppOpenShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        RewardedPreloadFingerprint.method.addInstructions(0, returnVoid)
        RewardedLoadFingerprint.method.addInstructions(0, returnVoid)
    }
}
