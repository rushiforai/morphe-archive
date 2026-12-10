package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.random

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/random/RandomSubreddit;"

private const val UNAVAILABLE_METHOD = "unavailable(Landroid/app/Activity;)V"

private const val FRAGMENT_CLASS = "Landroidx/fragment/app/Fragment;"

private const val ACTIVITY_CLASS = "Landroidx/fragment/app/FragmentActivity;"

private const val SHEET_CLASS =
    "Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;"

@Suppress("unused")
val explainRandomSubredditPatch = bytecodePatch(
    name = "Say why a random subreddit never opens",
    description = "Says that Reddit no longer offers a random subreddit, instead of closing " +
            "and putting you back where you were. Reddit answers the request Sync makes for " +
            "one with an error, which Sync never shows.",
    default = true,
) {
    category("1. Essentials")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        randomRequestFingerprint.method.apply {
            // The sheet asks itself for its activity elsewhere in its own class, and the name of
            // that call belongs to androidx and is renamed with every build, so it is read off
            // the app rather than written down.
            val asksForItsActivity = instructions.firstNotNullOfOrNull {
                it.getReference<MethodReference>()?.takeIf { reference ->
                    reference.definingClass == FRAGMENT_CLASS &&
                            reference.returnType == ACTIVITY_CLASS &&
                            reference.parameterTypes.isEmpty()
                }?.name
            } ?: throw PatchException("The sheet never asks for its activity")

            val sheet = implementation!!.registerCount - 1 - parameters.size
            if (sheet > 15) {
                throw PatchException("The sheet is in v$sheet, which a call cannot reach")
            }
            // Borrowing a local, which is undefined until the method writes it. Nothing after
            // this runs in any case.
            if (implementation!!.registerCount < 2) {
                throw PatchException("The sheet has no register to borrow")
            }

            // Nothing of the request is left: it is asked of an endpoint Reddit has retired,
            // and the answer was only ever thrown away.
            addInstructions(
                0,
                """
                    invoke-virtual { v$sheet }, $FRAGMENT_CLASS->$asksForItsActivity()$ACTIVITY_CLASS
                    move-result-object v0
                    invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->$UNAVAILABLE_METHOD
                    invoke-virtual { v$sheet }, $SHEET_CLASS->x3()V
                    return-void
                """
            )
        }
    }
}
