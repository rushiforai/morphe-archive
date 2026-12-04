package app.morphe.patches.iscreentv.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.iscreentv.shared.Constants.COMPATIBILITY_ISCREENTV

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_ISCREENTV)

        execute {
            GetPremiumFingerprint.matchAll().forEach {
                it.method.returnEarly(false)
            }

            GetTvodFingerprint.matchAll().forEach {
                it.method.returnEarly(false)
            }
        }
    }
