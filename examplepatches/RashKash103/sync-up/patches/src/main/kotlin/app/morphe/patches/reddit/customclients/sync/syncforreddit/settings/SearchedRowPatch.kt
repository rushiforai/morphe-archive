package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/settings/SearchedRow;"

private const val SCROLL_METHOD =
    "scrollTo(Landroidx/recyclerview/widget/RecyclerView;Landroidx/preference/PreferenceGroup;Ljava/lang/String;)V"

/**
 * The settings base class's onViewCreated, which scrolls to the row a screen was opened for.
 * Found by the two strings it logs, both whole strings of the method.
 */
private val scrollsToTheRowFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    strings = listOf("Highlight: ", " - General highlight: "),
)

/**
 * Has a settings screen opened from the search, or from a `sync-settings://` link, land on its
 * row however many rows above it are hidden.
 *
 * <p>Sync scrolls to a position it counted with hidden rows included, and the list leaves them
 * out, so General in tablet mode, which hides two categories, landed far below the row. The
 * scroll is the method's last call, so it is stood in for whole: the key and the screen's rows
 * are read from the fragment, which nothing needs afterwards, and handed over with the list.
 */
internal val searchedRowPatch = bytecodePatch(
    description = "Has a searched setting open at its row.",
) {
    dependsOn(sharedExtensionPatch)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$SCROLL_METHOD")

        scrollsToTheRowFingerprint.method.apply {
            val at = instructions.indexOfLast { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    instruction.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == "Landroidx/recyclerview/widget/RecyclerView;" &&
                            ref.parameterTypes.joinToString("") == "I" && ref.returnType == "V"
                    } == true
            }
            if (at < 0) throw PatchException("The settings screen no longer scrolls to its row")
            if (instructions[at + 1].opcode != Opcode.RETURN_VOID) {
                throw PatchException("The settings screen does more after scrolling to its row")
            }

            // **Sync skips the scroll where its own count found nothing**, which is any row more
            // than one category deep: its count never looks further. The count goes nowhere now,
            // so the test on it is taken out and the row is found however deep it is.
            val skipped = (2 until at).filter { index ->
                instructions[index].opcode == Opcode.IF_LTZ &&
                    instructions[index - 2].getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == definingClass && ref.parameterTypes.isEmpty() &&
                            ref.returnType == "I"
                    } == true
            }
            if (skipped.size != 1) {
                throw PatchException("Found ${skipped.size} tests of Sync's count, not one")
            }
            replaceInstruction(skipped.single(), "nop")

            val call = instructions[at] as FiveRegisterInstruction
            val list = call.registerC
            val position = call.registerD
            val fragment = implementation!!.registerCount - parameters.size - 1
            val holder = definingClass
            val key = methodReferenceTo(holder, "Ljava/lang/String;")

            replaceInstruction(
                at,
                "invoke-virtual { v$fragment }, $key",
            )
            addInstructions(
                at + 1,
                """
                    move-result-object v$position
                    invoke-virtual { v$fragment }, Landroidx/preference/d;->y3()Landroidx/preference/PreferenceScreen;
                    move-result-object v$fragment
                    invoke-static { v$list, v$fragment, v$position }, $EXTENSION_CLASS_DESCRIPTOR->$SCROLL_METHOD
                """,
            )
        }
    }
}

/** The fragment's own getter for the key it was opened with, the one `String` getter it calls. */
private fun MutableMethod.methodReferenceTo(
    holder: String,
    returns: String,
): String {
    val getters = instructions.mapNotNull { it.getReference<MethodReference>() }
        .filter { it.definingClass == holder && it.parameterTypes.isEmpty() && it.returnType == returns }
        .map { "${it.definingClass}->${it.name}()${it.returnType}" }
        .distinct()
    return getters.singleOrNull()
        ?: throw PatchException("The settings screen has ${getters.size} key getters, not one")
}
