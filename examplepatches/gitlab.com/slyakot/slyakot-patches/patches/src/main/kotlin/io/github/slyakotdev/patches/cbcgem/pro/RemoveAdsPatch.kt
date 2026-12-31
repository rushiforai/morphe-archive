package io.github.slyakotdev.patches.cbcgem.pro

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_NULL
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes video ads in CBC Gem: ads before, during and after programmes, live TV, live " +
        "events and clips, and pause ads. Each item plays from its original address. A free CBC account is " +
        "still required to watch. Live streams may still contain the ads that are part of the broadcast itself.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        // The single place that turns a fetched VideoAd plus the stream-validation parameters into the
        // player's AdsConfiguration: client-side IMA, a DAI live asset key or a DAI VOD content source.
        // Null is the player's own no-ads state (no ad tag, no DAI stream request).
        methodFrom("OttMediaContentProviderService.kt", "the ads-configuration builder") {
            returnType == "Lcom/radiocanada/fx/player/ads/models/AdsConfiguration;" &&
                args.size == 3 && args.none { it.startsWith("Ljava/") }
        }.prepend(RETURN_NULL)

        // Maps the server ad payloads (subscription/v4/gem/ads/*) to a VideoAd. An empty one drops the
        // pause ads and the scheduled live ad breaks, which do not go through the AdsConfiguration.
        methodFrom("AdDtoMapper.kt", "the ad-response mapper") {
            returnType != "Ljava/lang/Object;" &&
                args == listOf("Ltv/tou/android/datasources/remote/ott/models/AdDto;")
        }.apply {
            prepend(
                """
                    new-instance t0, $returnType
                    invoke-direct {t0}, $returnType-><init>()V
                    return-object t0
                """,
            )
        }
    }
}
