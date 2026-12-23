package app.morphe.patches.reddit.customclients.sync.syncforreddit.http.posts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.styleHooksPatch

private const val INTERCEPTOR = "Lapp/morphe/extension/syncforreddit/http/posts/FlairListPatch;"
private const val EMOJI = "Lapp/morphe/extension/syncforreddit/ui/flair/FlairEmoji;"

/**
 * The list of a subreddit's flairs the Flairs chip opens: loaded where Reddit refuses it, and its
 * emoji drawn as pictures rather than as codes.
 *
 * <p>The interceptor answers the list, from Reddit's newer flair list where it can, from Sync's
 * own where it cannot, and from the subreddit's posts where Reddit refuses both. The emoji are
 * drawn through the hook every style dresses a sheet through, so they are drawn whatever the
 * style and whether the list is a sheet or a dropdown.
 */
@Suppress("unused")
val flairListPatch = bytecodePatch(
    name = "Fix the flair list",
    description = "Loads a subreddit's flairs where Reddit refuses the list, and draws their " +
        "emoji as pictures rather than as codes.",
    default = true,
) {
    category("4. Feed")

    dependsOn(sharedExtensionPatch, interceptHttpRequests, styleHooksPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EMOJI->couldNotLoad(Ljava/lang/String;)Ljava/lang/String;")
        listOf(INTERCEPTOR, EMOJI).forEach { type ->
            Fingerprint(definingClass = type, name = "isPatchIncluded").method.returnEarly(true)
        }

        // The sheet's words where the list could not load, asked of the extension, which says
        // that the subreddit uses no post flairs where that is why.
        Fingerprint(
            returnType = "V",
            parameters = listOf("Lcom/android/volley/VolleyError;"),
            strings = listOf("Error loading post flairs"),
        ).method.apply {
            val at = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    (it as ReferenceInstruction).reference.toString() == "Error loading post flairs"
            }
            if (at < 0) throw PatchException("The flair list says nothing where it cannot load")
            val register = (getInstruction(at) as OneRegisterInstruction).registerA
            addInstructions(
                at + 1,
                """
                    invoke-static { v$register }, $EMOJI->couldNotLoad(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
    }
}
