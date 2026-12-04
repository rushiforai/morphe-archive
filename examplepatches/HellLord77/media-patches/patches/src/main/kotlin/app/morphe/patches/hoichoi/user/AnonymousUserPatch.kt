package app.morphe.patches.hoichoi.user

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI_TV

@Suppress("unused")
val anonymousUserPatch =
    patch(
        name = "Anonymous user",
        description = "Log in as subscribed anonymous user.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_HOICHOI, COMPATIBILITY_HOICHOI_TV)

        execute {
            IsLoggedInFingerprint.matchAll().forEach {
                it.method.returnEarly(true)
            }

            IsSubscribedFingerprint.matchAll().forEach {
                it.method.returnEarly(true)
            }
        }
    }
