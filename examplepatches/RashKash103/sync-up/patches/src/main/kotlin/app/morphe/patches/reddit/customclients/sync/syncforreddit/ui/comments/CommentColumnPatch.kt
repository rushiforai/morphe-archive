package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.comments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/comments/CommentColumn;"

private const val WIDE_METHOD = "wide(Landroid/view/View;)I"

private const val BUILDING_METHOD = "building(Landroid/view/ViewGroup;)V"

private const val BUILT_METHOD = "built(Landroid/view/View;)V"

/** Sync's own question, how wide the screen is. */
private const val SCREEN_WIDTH_CLASS = "Lt7/y0;"

private const val SCREEN_WIDTH_NAME = "b"

/** The two places a piece of text is sized from the screen: a comment, and a body with a table. */
private val SIZED_FROM_THE_SCREEN = listOf(
    Triple(
        "Lcom/laurencedawson/reddit_sync/ui/views/comments/CommentsHtmlTextView;",
        "J",
        listOf("Lxa/d;", "Ljava/lang/String;"),
    ),
    Triple(
        "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/HtmlTableView;",
        "h",
        listOf("Ljava/lang/String;"),
    ),
)

/** Every row a thread is drawn with that holds text sized as above, by the method that builds it. */
private val ROW_BUILDERS = listOf(
    "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;" to "W",
    "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;" to "X",
    "Lcom/laurencedawson/reddit_sync/ui/viewholders/posts/card/CardSelftextHolder;" to "I",
    "Lpb/a;" to "B",
)

/**
 * Draws what is in a comment at the width of the pane the comments are in, not the screen's.
 *
 * <p>Sync sizes a comment's text from `Display.getWidth()` less the row's paddings
 * (`CommentsHtmlTextView.J`, and `HtmlTableView.h` for a body holding a table). In a tablet's dual
 * pane mode the comments have only the right-hand pane, so everything built to that width -- a
 * picture drawn where it sits, a website preview card, a giphy -- was built for a column about
 * twice as wide as the one it was put in, and cut off on the right. Issue #72.
 *
 * <p>The room is the list the row sits in. A row is filled before it is added to that list, so it
 * is noted against the list as it is built: each builder below is a static handed the list as its
 * `ViewGroup`, which it passes to `LayoutInflater.inflate` and then reuses the register for the
 * row, so the list is noted before the inflate and the row after it.
 *
 * <p>Has no name, and so is not offered on its own.
 */
internal val commentColumnPatch = bytecodePatch(
    description = "Draws what is in a comment at the width of the pane it is in.",
) {
    dependsOn(sharedExtensionPatch)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$WIDE_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$BUILDING_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$BUILT_METHOD",
        )

        SIZED_FROM_THE_SCREEN.forEach { (owner, named, parameters) ->
            Fingerprint(
                definingClass = owner,
                name = named,
                parameters = parameters,
                returnType = "V",
            ).method.apply {
                val asked = instructions.indexOfFirst {
                    it.opcode == Opcode.INVOKE_STATIC &&
                        it.getReference<MethodReference>()?.let { called ->
                            called.definingClass == SCREEN_WIDTH_CLASS &&
                                called.name == SCREEN_WIDTH_NAME &&
                                called.parameterTypes.isEmpty() &&
                                called.returnType == "I"
                        } == true
                }
                if (asked < 0) {
                    throw PatchException("$owner->$named no longer asks how wide the screen is")
                }
                // `this` is the register in front of the parameters. Written as a number rather
                // than as `p0`, which the inline assembler refuses in some methods.
                val self = implementation!!.registerCount - parameters.size - 1
                replaceInstruction(
                    asked,
                    "invoke-static { v$self }, $EXTENSION_CLASS_DESCRIPTOR->$WIDE_METHOD",
                )
            }
        }

        ROW_BUILDERS.forEach { (owner, named) ->
            // The parameters past the list differ from builder to builder, so a builder is
            // taken by its name and its first two, and the rest is left unsaid.
            Fingerprint(
                definingClass = owner,
                name = named,
                custom = { method, _ ->
                    method.parameterTypes.size > 2 &&
                        method.parameterTypes[0] == "Landroid/content/Context;" &&
                        method.parameterTypes[1] == "Landroid/view/ViewGroup;"
                },
            ).method.notesItsList(owner, named)
        }
    }
}

private fun MutableMethod.notesItsList(owner: String, named: String) {
    val inflate = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            it.getReference<MethodReference>()?.let { called ->
                called.definingClass == "Landroid/view/LayoutInflater;" &&
                    called.name == "inflate" &&
                    called.parameterTypes.map(CharSequence::toString) ==
                    listOf("I", "Landroid/view/ViewGroup;", "Z")
            } == true
    }
    if (inflate < 0) {
        throw PatchException("$owner->$named no longer inflates its row")
    }
    val result = inflate + 1
    if (getInstruction(result).opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("$owner->$named does not keep the row it inflates")
    }
    val list = getInstruction<FiveRegisterInstruction>(inflate).registerE
    val row = getInstruction<OneRegisterInstruction>(result).registerA
    // After first, so the index of the inflate is still the inflate when the note goes in front.
    addInstructions(
        result + 1,
        "invoke-static { v$row }, $EXTENSION_CLASS_DESCRIPTOR->$BUILT_METHOD",
    )
    addInstructions(
        inflate,
        "invoke-static { v$list }, $EXTENSION_CLASS_DESCRIPTOR->$BUILDING_METHOD",
    )
}
