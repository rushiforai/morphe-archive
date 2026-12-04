package app.morphe.patches.toffee.config

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.toffee.shared.Constants.COMPATIBILITY_TOFFEE
import app.morphe.patches.toffee.shared.morphe.com.api.model.baseConfig.Configuration

@Suppress("unused")
val splashAdPatch =
    patch(
        name = "Splash ad",
        description = "Conceal splash ad.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_TOFFEE)

        execute {
            Configuration.SplashAd.GetVisibilityFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)
        }
    }
