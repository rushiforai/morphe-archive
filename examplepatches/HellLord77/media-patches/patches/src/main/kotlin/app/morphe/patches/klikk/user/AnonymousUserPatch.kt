package app.morphe.patches.klikk.user

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.klikk.shared.Constants.COMPATIBILITY_KLIKK
import app.morphe.patches.klikk.shared.morphe.com.angel.klikk.utils.IOUtils

@Suppress("unused")
val anonymousUserPatch =
    patch(
        name = "Anonymous user",
        description = "Log in as subscribed anonymous user.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KLIKK)

        execute {
            IOUtils.IsUserLoggedInFingerprint
                .matchSingle()
                .method
                .returnEarly(true)

            IOUtils.HasValidSubscriptionContextFingerprint
                .matchSingle()
                .method
                .returnEarly(true)

            IOUtils.HasValidSubscriptionStringFingerprint
                .matchSingle()
                .method
                .returnEarly(true)
        }
    }
