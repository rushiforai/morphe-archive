package app.template.patches.moonreader.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MOONREADER

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the Pro features.",
) {
    compatibleWith(COMPATIBILITY_MOONREADER)

    execute {
        // A.isPro() is the only Pro gate; its callers show the buy dialog when it is false. The
        // isProVersion field it reads is left alone: its other readers pick backup suffixes, file
        // names and wording for the separate paid Pro listing.
        IsProFingerprint.method.returnEarly(true)
    }
}
