package com.fyfixcom.vidio.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.fyfixcom.vidio.patches.shared.COMPATIBILITY_VIDIO

/**
 * Stops the below-player native ad from ever being requested.
 *
 * [NativeAdLoadFingerprint] is the suspend function that wraps
 * `AdLoader.Builder(...).build().loadAd(...)` for the native ad slot shown
 * under the video player. It has a single caller (the below-player ad flow).
 *
 * Returning [kotlin.coroutines.CoroutineContinuation]'s COROUTINE_SUSPENDED
 * marker immediately parks that coroutine forever: the caller suspends just as
 * it would if a load never completed, no NativeAd event is emitted, and the
 * slot simply stays hidden. No exception paths are triggered.
 */
@Suppress("unused")
val disableNativeAdsPatch = bytecodePatch(
    name = "Disable native ads",
    description = "Prevents the native ad slot below the player (and any other native ad request) from loading, so it stays hidden. Original APK: https://www.vidio.com/",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDIO)

    execute {
        NativeAdLoadFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lb44;->c:Lb44;
                return-object v0
            """,
        )
    }
}
