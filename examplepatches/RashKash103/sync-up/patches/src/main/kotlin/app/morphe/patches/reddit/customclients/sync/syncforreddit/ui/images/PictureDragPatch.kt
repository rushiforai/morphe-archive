package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.images

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/images/PictureDrag;"
private const val LISTEN = "listen(Landroid/view/View;Landroid/view/View\$OnLongClickListener;)V"

/**
 * Where the viewer's still picture is told what a long press does: the drag layout around the
 * zooming view, whose class keeps its name.
 */
internal val stillPictureLongPressFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/drag/SubsamplingViewVerticalDragLayout;",
    returnType = "V",
    parameters = listOf("Lbc/d;"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.getReference<MethodReference>()?.name == "setOnLongClickListener"
        } == true
    },
)

@Suppress("unused")
val pictureDragPatch = bytecodePatch(
    name = "Drag pictures into other apps",
    description = "Long-press a picture in the viewer and move your finger to drag it into " +
            "another app, such as one open beside Sync in split screen.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$LISTEN")
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        stillPictureLongPressFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val at = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    it.getReference<MethodReference>()?.name == "setOnLongClickListener"
            }
            if (at < 0) throw PatchException("The viewer no longer sets a long press on a picture")
            val call = instructions[at] as FiveRegisterInstruction
            replaceInstruction(
                at,
                "invoke-static { v${call.registerC}, v${call.registerD} }, $EXTENSION_CLASS_DESCRIPTOR->$LISTEN",
            )
        }
    }
}
