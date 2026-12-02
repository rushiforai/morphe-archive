package app.mightymorphing.patches.joey

import app.mightymorphing.patches.shared.Constants.JOEY
import app.mightymorphing.patches.shared.insertAt
import app.morphe.patcher.patch.bytecodePatch

/** No name, so it is not listed in Morphe. Pulled in by Media and tweaks. */
internal val disableTooltipsHooksPatch = bytecodePatch {
    compatibleWith(JOEY)

    execute {
        TutorialSeenFingerprint.method.insertAt(
            0,
            """
            const/4 v0, 0x1
            return v0
            """,
        )
    }
}
