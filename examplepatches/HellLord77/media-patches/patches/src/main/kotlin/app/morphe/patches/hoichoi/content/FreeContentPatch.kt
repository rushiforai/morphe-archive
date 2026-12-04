package app.morphe.patches.hoichoi.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI_TV

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_HOICHOI, COMPATIBILITY_HOICHOI_TV)

        execute {
            GetMonetizationModelFingerprint.matchAll().forEach {
                it.method.returnEarly("FREE")
            }

            IsFreeContentFingerprint.matchAll().forEach {
                it.method.returnEarly(true)
            }

            IsLoginRequiredFingerprint.matchAll().forEach {
                it.method.returnEarly(false)
            }
        }
    }
