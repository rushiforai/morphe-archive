package app.morphe.patches.klikk.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.klikk.shared.Constants.COMPATIBILITY_KLIKK
import app.morphe.patches.klikk.shared.morphe.com.angel.klikk.models.Videos

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KLIKK)

        execute {
            Videos.IsPaidFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)

            Videos.IsSubscribedFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(true)
        }
    }
