package app.morphe.patches.shadhin.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shadhin.shared.Constants.COMPATIBILITY_SHADHIN
import app.morphe.patches.shadhin.shared.morphe.com.gm.shadhin.MainContentModel

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_SHADHIN)

        execute {
            MainContentModel.IsPaidFingerprint
                .matchSingle()
                .method
                .returnEarly(false)
        }
    }
