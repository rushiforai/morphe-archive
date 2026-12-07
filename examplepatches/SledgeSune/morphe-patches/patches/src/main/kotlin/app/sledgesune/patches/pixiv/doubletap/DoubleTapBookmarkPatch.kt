package app.sledgesune.patches.pixiv.doubletap

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

private const val EXTENSION_CLASS = "Lapp/sledgesune/extension/pixiv/DoubleTapBookmarkPatch;"

private const val DETAIL_PACKAGE = "Ljp/pxv/android/feature/illustviewer/detail/"

/**
 * `onCreate(Bundle)` of pixiv's work screen for a single work opened on its own (links, Discovery page).
 * Activity names are kept because the manifest uses them.
 */
private object SingleWorkOnCreateFingerprint : Fingerprint(
    definingClass = "${DETAIL_PACKAGE}IllustDetailSingleActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** `onCreate(Bundle)` of the work screen opened from a list (swipe to the next work). */
private object PagerWorkOnCreateFingerprint : Fingerprint(
    definingClass = "${DETAIL_PACKAGE}IllustDetailPagerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val doubleTapBookmarkPatch = patch(
    name = "Double-tap to bookmark",
    description = "Double-tap a picture on a work's page to like (bookmark) it, with a heart animation. " +
        "A single tap still opens the full-screen viewer, just a moment later.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    extendWith("extensions/extension.mpe")

    execute {
        // Wraps the window's touch dispatch before the activity sets itself up.
        listOf(SingleWorkOnCreateFingerprint, PagerWorkOnCreateFingerprint).forEach {
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->install(Landroid/app/Activity;)V",
            )
        }
    }
}
