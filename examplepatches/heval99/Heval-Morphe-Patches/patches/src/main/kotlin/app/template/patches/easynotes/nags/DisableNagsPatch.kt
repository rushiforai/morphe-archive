package app.template.patches.easynotes.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EASYNOTES

internal const val EASYNOTES_MAIN = "Lnotes/easy/android/mynotes/ui/activities/MainActivity;"
internal const val EASYNOTES_EDITOR = "Lnotes/easy/android/mynotes/ui/fragments/DetailFragment;"

// Runs on the main screen each time the editor closes: rating, notification permission, sync, Facebook, medals.
internal object PromoteOnEditExitFingerprint : Fingerprint(
    definingClass = EASYNOTES_MAIN,
    name = "promoteOnEditExit",
    returnType = "V",
    parameters = listOf("I"),
)

internal object WhatsNewFingerprint : Fingerprint(
    definingClass = EASYNOTES_MAIN,
    name = "whatsNew",
    returnType = "V",
    parameters = listOf(),
)

// Asked before the editor closes; true = a reminder, widget, lock or category tip is shown instead of closing.
internal object PromoteOnExitFingerprint : Fingerprint(
    definingClass = EASYNOTES_EDITOR,
    name = "promoteOnExit",
    returnType = "Z",
    parameters = listOf(),
)

// 2026-12-23, 1.3.69.1218: the reminder dialog asks for the notification permission itself, so reminders still get
// it. EasyNoteManager.checkRateUs stays stock: the editor also passes its answer to the interstitial ad.
// MainActivity.promoteOnCreate stays too: it also runs the consent and unfinished-note checks.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Removes the rating, promotion, medal, feature tip and What's new popups.",
) {
    compatibleWith(COMPATIBILITY_EASYNOTES)

    execute {
        PromoteOnEditExitFingerprint.method.returnEarly()
        WhatsNewFingerprint.method.returnEarly()
        PromoteOnExitFingerprint.method.returnEarly(false)
    }
}
