package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.comments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/comments/Superscripts;"

private const val MAKE_ROOM_METHOD = "makeRoom(Ljava/lang/Object;)V"

/** The view every built body is handed to, and the method that hands it over. */
private val setsTheBuiltTextFingerprint = Fingerprint(
    definingClass = "Loc/b;",
    name = "F",
    parameters = emptyList(),
    returnType = "V",
)

@Suppress("unused")
val superscriptRoomPatch = bytecodePatch(
    name = "Make room for a superscript",
    description = "Stops a comment written as superscript being drawn with its top cut off by " +
        "the author's name above it.",
    default = true,
) {
    category("6. Text")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$MAKE_ROOM_METHOD")

        // **At index 0, and the work deferred by a frame.** This is the method that sets the
        // text, so at the top there is nothing to read -- and it holds branches, so a call in
        // front of the return could be jumped over. Nothing can branch to index 0.
        setsTheBuiltTextFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$MAKE_ROOM_METHOD",
        )
    }
}
