package app.template.patches.hamrobazar.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val disableHomeAdModelsPatch = patch(
    name = "Disable Hamrobazar home ad models",
    description = "Forces home banner, in-between, and roadblock ad lists to empty and clears the ad-loading flag in the home state model.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        val classDef = HomeStateAdsFingerprint.classDef
        val constructor = classDef.methods.first { method ->
            method.name == "<init>" && method.parameterTypes.size >= 19
        }
        // p12=isAdsLoading, p13=homeBannerAds, p14=inBetweenAds, p15=roadblockAds.
        constructor.addInstructions(
            0,
            """
                const/4 p12, 0x0
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p13
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p14
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p15
            """.trimIndent(),
        )
    }
}
