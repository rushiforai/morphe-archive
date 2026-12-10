package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.search

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/search/ImageSearch;"

private const val OPEN_METHOD = "open(Landroid/content/Context;Ljava/lang/String;)V"

/** Sync's own link handler, which the extension hands the new address back to. */
private const val LINK_HANDLER_CLASS = "Ly7/a;"

@Suppress("unused")
val fixImageSearchPatch = bytecodePatch(
    name = "Fix searching for a picture",
    description = "Searches for a picture with Google Lens. Sync asks Google's search-by-image " +
            "page, which Google retired and which now answers every request with an error.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        searchByPictureFingerprint.method.apply {
            // The address is built and then handed to the app's own link handler. That last
            // call is what is replaced, so the extension is given the whole address and can
            // hand back whatever it likes through the same handler.
            val opened = indexOfFirstInstructionOrThrow {
                val reference = getReference<MethodReference>()
                reference?.definingClass == LINK_HANDLER_CLASS && reference.name == "X"
            }

            val call = getInstruction<FiveRegisterInstruction>(opened)
            if (call.registerC > 15 || call.registerD > 15) {
                throw PatchException("The search is opened from registers a call cannot reach")
            }

            replaceInstruction(
                opened,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->$OPEN_METHOD"
            )
        }
    }
}
