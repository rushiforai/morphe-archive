package com.fyfixcom.vidio.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.fyfixcom.vidio.patches.shared.COMPATIBILITY_VIDIO

/**
 * Blocks every banner ad load in the app.
 *
 * Vidio's banner surfaces (home banners, side ads, overlay ads below the
 * player) all end up in one of two AdMob entry points:
 *  - [AdViewLoadFingerprint] (`AdView.loadAd`) — used by BannerAdView,
 *    SideAdManager and the player overlay ad views.
 *  - [AdManagerAdViewLoadFingerprint] (`AdManagerAdView.loadAd`) — used for
 *    Google Ad Manager slots.
 *
 * Returning immediately from `loadAd` means the SDK never requests an ad, the
 * views stay empty (the app already tolerates no-fill responses), and nothing
 * is rendered.
 */
@Suppress("unused")
val disableBannerAdsPatch = bytecodePatch(
    name = "Disable banner ads",
    description = "Prevents AdMob and Ad Manager banner ads from loading anywhere in the app (home, side and overlay banners stay empty). Original APK: https://www.vidio.com/",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDIO)

    execute {
        AdViewLoadFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        AdManagerAdViewLoadFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )
    }
}
