package app.fyfix.patches.telegram.content

import app.fyfix.patches.telegram.shared.Constants.COMPATIBILITY_TELEGRAM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

// StoriesController.loadStories()V — fetches stories for the dialogs list
object LoadStoriesFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "loadStories",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
)

// StoriesController.hasStories()Z — global "any stories available" check
object HasStoriesFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "hasStories",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
)

// StoriesController.hasStories(J)Z — per-dialog check
object HasStoriesForPeerFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "hasStories",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("J"),
)

// StoriesController.hasUnreadStories(J)Z — drives the unread ring indicator
object HasUnreadStoriesFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/Stories/StoriesController;",
    name = "hasUnreadStories",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("J"),
)

@Suppress("unused")
val disableStoriesPatch = bytecodePatch(
    name = "Disable stories",
    description = "Stops stories completely: no story fetch from the server, no story rings or unread indicators in the chat list. " +
        "Saves data and keeps your story views from being reported."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM)

    execute {
        // Never request stories from the server.
        LoadStoriesFingerprint.methodOrNull?.addInstructions(0, "return-void")

        // Report "no stories" so no rings / unread badges are drawn.
        listOf(
            HasStoriesFingerprint,
            HasStoriesForPeerFingerprint,
            HasUnreadStoriesFingerprint,
        ).forEach { fingerprint ->
            fingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}
