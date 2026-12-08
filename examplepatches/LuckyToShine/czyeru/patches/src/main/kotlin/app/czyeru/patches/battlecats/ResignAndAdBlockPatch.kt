package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/AdBlock;"
private const val STRING = "Ljava/lang/String;"

private fun adMethod(name: String, returnType: String, vararg parameters: String) = Fingerprint(
    definingClass = MY_ACTIVITY,
    name = name,
    returnType = returnType,
    parameters = parameters.toList()
)

/**
 * There is no re-sign part. The game's googleplay* methods already do nothing, and neither its own
 * Java code nor the googleSignIn path shows a popup about the certificate.
 */
@Suppress("unused")
val resignAndAdBlockPatch = bytecodePatch(
    name = "Ad blocker",
    description = "Stops the banner ads and the ironSource and Tapjoy ad services from starting. " +
        "Rewarded ads and Tapjoy offers stop working unless you keep them.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTLE_CATS)
    extendWith("extensions/extension.mpe")

    val blockAds by booleanOption(
        key = "blockAds",
        default = true,
        title = "Block ads",
        description = "Turn off to change nothing.",
        required = true,
    )

    val keepRewardedAds by booleanOption(
        key = "keepRewardedAds",
        default = false,
        title = "Keep rewarded ads",
        description = "Keep the ads and Tapjoy offers you open yourself for Cat Food and other " +
            "rewards. Only banner ads are blocked.",
        required = true,
    )

    execute {
        if (blockAds != true) return@execute

        fun skip(method: Fingerprint) = method.method.addInstructions(0, "return-void")

        // Nothing waits for a banner, and admobHide checks for a missing one.
        skip(adMethod("admobShow", "V", STRING, "F", "Z"))
        skip(adMethod("admobShow", "V", STRING, "F", "Z", "I", "I"))

        if (keepRewardedAds == true) return@execute

        // Later Tapjoy calls handle "not connected" by themselves.
        skip(adMethod("tapjoyConnect", "V", STRING))

        skip(adMethod("ironsourceInit", "V", STRING, STRING))
        skip(adMethod("ironsourceLoadRewardedVideo", "V"))
        skip(adMethod("ironsourceChangeAdQualityUserId", "V", STRING))
        adMethod("ironsourceIsAvailable", "Z").method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return p0
            """
        )
        adMethod("ironsourceShow", "V", STRING).method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->onShow(Landroid/app/Activity;)V
                return-void
            """
        )
    }
}
