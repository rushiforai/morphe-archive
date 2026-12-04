package app.morphe.patches.iscreen.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.iscreen.shared.Constants.COMPATIBILITY_ISCREEN

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_ISCREEN)

        execute {
            GetPremiumFingerprint.matchAll().forEach {
                it.method.returnEarly(false)
            }

            GetTvodFingerprint.matchAll().forEach {
                it.method.returnEarly(false)
            }
        }
    }
