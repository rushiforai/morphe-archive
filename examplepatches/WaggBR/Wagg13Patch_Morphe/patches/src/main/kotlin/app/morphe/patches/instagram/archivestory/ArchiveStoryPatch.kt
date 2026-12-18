/*
 * Archive current story (Instagram 452.1.0.53.64): adds an "Archive current story" row to the
 * long-press menu of the own-story avatar in the home tray. Archives the oldest active story of the
 * logged account with Instagram's own routine (the one behind the story "..." menu).
 *
 * Needs only one bytecode hook: register the menu watcher when any IgFragmentActivity is created
 * (a non-obfuscated class). The obfuscated names the archive call uses are resolved reflectively in
 * the extension (ArchiveStory) and fail soft: a mismatch only logs and shows a toast.
 */

package app.morphe.patches.instagram.archivestory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.common.COMPATIBILITY_INSTAGRAM_452
import app.morphe.patches.instagram.common.EXTENSION_FILE
import app.morphe.patches.instagram.restoretrust.restoreTrustPatch

private const val AVATAR_MENU_CLASS = "Lapp/morphe/extension/wagg13/stories/StoryAvatarMenu;"

internal object IgFragmentActivityOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    definingClass = "Lcom/instagram/base/activity/IgFragmentActivity;",
)

@Suppress("unused")
val archiveCurrentStoryPatch = bytecodePatch(
    name = "Archive current story",
    description = "Adds \"Archive current story\" to the long-press menu of your own story avatar.",
    // 452-only layout: keep it opt-in so a newer-target run never aborts on it.
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM_452)
    dependsOn(restoreTrustPatch)

    extendWith(EXTENSION_FILE)

    execute {
        IgFragmentActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $AVATAR_MENU_CLASS->register(Landroid/app/Activity;)V",
        )
    }
}
