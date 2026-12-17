package app.morphe.patches.docubay.user

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY_TV
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.utils.constant.ConstantFunctions

@Suppress("unused")
val anonymousUserPatch =
    patch(
        name = "Anonymous user",
        description = "Log in as subscribed anonymous user.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY_TV)

        execute {
            ConstantFunctions.IsUserLoggedInFingerprint
                .matchSingle()
                .method
                .returnEarly(true)

            ConstantFunctions.IsUserSubscribedFingerprint
                .matchSingle()
                .method
                .returnEarly(true)
        }
    }
