package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.upload

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.api.redditCredentialsPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/api/RedditUploads;"

private const val SUBMIT_INTERCEPTOR_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/submit/SubmitPicturePatch;"

private const val INSERT_INTERCEPTOR_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/submit/InsertPicturePatch;"

private const val TAKE_METHOD =
    "take(Landroid/content/Context;Landroid/net/Uri;" +
            "Lcom/android/volley/Response\$Listener;" +
            "Lcom/android/volley/Response\$ErrorListener;)Z"

@Suppress("unused")
val uploadToRedditPatch = bytecodePatch(
    name = "Upload pictures to Reddit",
    description = "Uploads a picture to Reddit, which hosts them itself, rather than to Imgur, " +
            "whether it is being posted or written into a comment. Sync's own Imgur key is " +
            "shared by every copy of the app and has been spent, so an upload fails; this needs " +
            "no key of its own, only the account already signed in. Where Reddit cannot be " +
            "reached the app still tries Imgur as before.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, redditCredentialsPatch, interceptHttpRequests)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // region Take the upload itself.

        uploadPictureFingerprint.method.apply {
            val code = implementation
                ?: throw PatchException("The upload has no code to inject into")

            // The four things the method was handed, worked out from the method rather than
            // written down: the parameters are the last registers, and a static method's are
            // all of its incoming ones.
            val first = code.registerCount - parameters.size
            if (first < 1) {
                throw PatchException(
                    "The upload has ${code.registerCount} registers and no local to borrow"
                )
            }
            if (code.registerCount > 16) {
                throw PatchException("The upload is built in registers a call cannot reach")
            }

            // v0 is a local, and a local holds nothing at all until it is written, so borrowing
            // it at the very start cannot disturb anything. A parameter register could not be
            // borrowed here, since all four are read a moment later.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { v$first, v${first + 1}, v${first + 2}, v${first + 3} }, $EXTENSION_CLASS_DESCRIPTOR->$TAKE_METHOD
                    move-result v0
                    if-eqz v0, :imgur
                    return-void
                """,
                ExternalLabel("imgur", getInstruction(0)),
            )
        }

        // endregion

        // The picture is private until something claims it, so both of the things that can
        // claim one are corrected on their way out: a post says it is a picture rather than a
        // link, and a comment or a body is sent as rich text.
        listOf(SUBMIT_INTERCEPTOR_DESCRIPTOR, INSERT_INTERCEPTOR_DESCRIPTOR).forEach {
            Fingerprint(definingClass = it, name = "isPatchIncluded").method.returnEarly(true)
        }
    }
}
