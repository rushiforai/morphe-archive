package app.quetta.patches.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import java.util.logging.Logger

private val logger = Logger.getLogger("QuettaPatches")

// m25.b(Context, g25) is the single entry point of the automatic "Enjoy Quetta?" / 5-star rating
// popup shown on the start page (called from both new-tab-page variants: c25.q() and bz4.q()).
// The popup is enabled by q75.f() from the video/file popup menus and then appears on a later
// new-tab-page open when its cooldown / rating count checks in q75.c() pass.
// Making m25.b a no-op removes the popup completely; the manual "Rate Us" item in settings
// (l75 dialog / Play Store link) is a separate, user-initiated screen and is left untouched.
private val RateUsPopupFingerprint = Fingerprint(
    definingClass = "Lm25;",
    name = "b",
    parameters = listOf("Landroid/content/Context;", "Lg25;"),
    returnType = "V",
)

@Suppress("unused")
val removeRateUsPopupPatch = patch(
    name = "Remove rate us popup",
    description = "Disables the automatic 'Enjoy Quetta?' 5-star rating popup that appears on the start page. " +
        "The manual 'Rate Us' item in settings keeps working."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    execute {
        RateUsPopupFingerprint.method.returnEarly()
        logger.info("Disabled automatic rate-us popup (m25.b).")
    }
}
