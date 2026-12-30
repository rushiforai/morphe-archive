package io.gitlab.resurfacegroup.patches.tvpvod

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/*
 * The React Native layer passes the player config to the native RedGalaxy player as a ReadableMap.
 * Its "advert.vmapUrl" entry is the VMAP ad schedule (pre-, mid- and post-rolls) that the player
 * hands to the IMA SDK as the ad tag. The player only sets the ad tag when the URL is not empty,
 * so returning null plays the content without an ad tag, the same path the app takes after an
 * ad break ends or fails.
 */

private object VmapUrlFromConfigFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lcom/facebook/react/bridge/ReadableMap;"),
    strings = listOf("advert", "vmapUrl"),
)

@Suppress("unused")
val tvpVodDisableVideoAdsPatch = patch(
    name = "Disable video ads",
    description = "Removes the ad breaks before, during and after videos by not passing the ad schedule to the player.",
) {
    compatibleWith(TVP_VOD, TVP_VOD_TV)

    execute {
        VmapUrlFromConfigFingerprint.method.returnEarly(null)
    }
}
