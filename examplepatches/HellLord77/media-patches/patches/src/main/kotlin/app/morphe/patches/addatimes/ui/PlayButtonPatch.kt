package app.morphe.patches.addatimes.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.addatimes.shared.Constants.COMPATIBILITY_ADDATIMES
import app.morphe.patches.addatimes.shared.Constants.COMPATIBILITY_ADDATIMES_TV
import app.morphe.patches.addatimes.shared.morphe.com.addatimes.addatimes.data.model.get.ContentUserData

@Suppress("unused")
val playButtonPatch =
    patch(
        name = "Play button",
        description = "Change the play button label.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_ADDATIMES, COMPATIBILITY_ADDATIMES_TV)

        execute {
            ContentUserData.GetPlayButtonLabelFingerprint
                .matchSingle()
                .method
                .returnEarly("Play")
        }
    }
