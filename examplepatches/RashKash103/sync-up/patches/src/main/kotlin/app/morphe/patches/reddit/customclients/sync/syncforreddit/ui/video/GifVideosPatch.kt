package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/ui/video/GifVideos;"
private const val VIEWER = "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;"

/**
 * `ImageViewerFragment`'s dispatcher, which reads an address and picks a way to show it. It is
 * the private `(String)V` method that writes "Detected reddit streaming video".
 */
private val viewerDispatchFingerprint = Fingerprint(
    definingClass = VIEWER,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Detected reddit streaming video"),
)

@Suppress("unused")
val gifVideosPatch = bytecodePatch(
    name = "Scrub through GIFs",
    description = "Opens a GIF Reddit hosts, such as one linked in a comment, as the video " +
            "Reddit keeps of it, so it can be paused and scrubbed like any video.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, interceptHttpRequests)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION->video(Ljava/lang/String;)Ljava/lang/String;")
        Fingerprint(definingClass = EXTENSION, name = "isPatchIncluded").method.returnEarly(true)

        viewerDispatchFingerprint.method.apply {
            // The method that plays a file is the first of its own the dispatcher calls, for an
            // address on mediadownloads.mlb.com ending in .mp4.
            val playsFile = implementation!!.instructions.mapNotNull { instruction ->
                if (instruction.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT) {
                    return@mapNotNull null
                }
                val reference = (instruction as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
                reference.takeIf {
                    it.definingClass == VIEWER && it.returnType == "V" &&
                        it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;")
                }
            }.firstOrNull() ?: throw PatchException("The viewer's dispatcher plays no file")

            val self = implementation!!.registerCount - 2
            val address = self + 1
            if (address > 15) throw PatchException("The dispatcher's parameters are out of reach")
            // At the top, where nothing can branch over it; v0 is written before it is read.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { v$address }, $EXTENSION->video(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :sync
                    invoke-direct { v$self, v0 }, $playsFile
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }
    }
}
