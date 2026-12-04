package app.morphe.patches.klikktv.user

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.klikktv.shared.Constants.COMPATIBILITY_KLIKKTV
import app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.utils.IOUtils

@Suppress("unused")
val fakeUserPatch =
    patch(
        name = "Fake user",
        description = "Fakes logged in user",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KLIKKTV)

        execute {
            IOUtils.GetSharedPreferenceStringFingerprint
                .matchSingle()
                .method
                .returnEarly("{}")
        }
    }
