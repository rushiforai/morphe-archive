package app.template.patches.bizcal.misc.whatsnew

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BUSINESSCALENDAR

// Whether the last seen version is older than this one. Its only outside caller is MainActivity.onCreate, which then
// opens ChangelogActivity; Settings and Help open that screen without asking. The app code is not obfuscated.
internal object ShouldShowChangelogFingerprint : Fingerprint(
    definingClass = "Lcom/appgenix/bizcal/ui/changelog/ChangelogUtil;",
    name = "shouldShowChangelog",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

// 2026-12-26, 2.56.0
@Suppress("unused")
val hideWhatsNewPatch = bytecodePatch(
    name = "Hide What's new",
    description = "Stops the What's new screen from opening after an update.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BUSINESSCALENDAR)

    execute {
        ShouldShowChangelogFingerprint.method.returnEarly(false)
    }
}
