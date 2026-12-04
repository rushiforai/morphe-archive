package app.morphe.patches.klikktv.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.klikktv.shared.Constants.COMPATIBILITY_KLIKKTV
import app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.model.Videos

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KLIKKTV)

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
