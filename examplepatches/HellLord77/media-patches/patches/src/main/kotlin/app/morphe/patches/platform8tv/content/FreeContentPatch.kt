package app.morphe.patches.platform8tv.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.platform8tv.shared.Constants.COMPATIBILITY_PLATFORM8TV

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_PLATFORM8TV)

        execute {
            GetContentAvailabilityFingerprint.matchAll().forEach {
                it.method.returnEarly("FREE")
            }
        }
    }
