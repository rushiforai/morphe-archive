package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #359: the story viewer's emoji row. Messenger sends a story reaction as one emoji string, and the row is built from a
 * list of those strings kept on the row view, a tap on each sending its own. The row's own static fill
 * (MontageViewerReactionsComposerScrollView.A04(FbUserSession, row) on 591) reads that list, makes a view per emoji
 * and takes away the views of emoji no longer listed.
 *
 * The hook hands StoryReactions.populating(session, row) both arguments at the fill's entry, before anything reuses
 * their registers. The extension adds the emoji you picked before to the list there, and puts its + at the end of the
 * row after the fill. A pick from the + goes in the list, the fill runs again, and its new emoji gets a tap, so the
 * reaction goes out through Messenger's own send.
 */
internal const val STORY_REACTION_PICK = "story_reaction_pick"

internal const val STORY_REACTION_ROW = "Lcom/facebook/messaging/montage/viewer/reaction/MontageViewerReactionsComposerScrollView;"
internal const val STORY_REACTION_HELPER = "Lapp/hushmessenger/extension/StoryReactions;->populating(Ljava/lang/Object;Ljava/lang/Object;)V"

private fun Method.isStoryReactionFill() = AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
    parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION, STORY_REACTION_ROW)

/** Walks the emoji list: the fill calls the list's iterator. */
private fun Method.walksAList() = implementation?.instructions?.any { instruction ->
    val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
    instruction.opcode == Opcode.INVOKE_INTERFACE && target?.definingClass == "Ljava/util/List;" && target.name == "iterator"
} == true

/** The row class's one static (FbUserSession, row)V method, when it walks a list. */
internal fun findStoryReactionPick(classes: Iterable<ClassDef>): List<Method> {
    val row = classes.classesByType()[STORY_REACTION_ROW] ?: return emptyList()
    val fill = row.methods.filter { it.isStoryReactionFill() }.singleOrNull() ?: return emptyList()
    return if (fill.walksAList()) listOf(fill) else emptyList()
}

internal fun MutableMethod.validateStoryReactionPick() {
    if (!isStoryReactionFill() || !walksAList()) throw PatchException("Messenger controls: the story reaction row's fill ${hookId()} changed its shape")
    if (0 in jumpTargets()) throw PatchException("Messenger controls: a branch lands on the start of the story reaction row's fill ${hookId()}")
}

/** At entry, so both parameters are still in their registers. The range form reaches p0 and p1 wherever they sit. */
internal fun MutableMethod.injectStoryReactionPick() {
    validateStoryReactionPick()
    val first = getInstruction(0)
    if (first.opcode == Opcode.INVOKE_STATIC_RANGE && (first as ReferenceInstruction).reference.toString() == STORY_REACTION_HELPER) return
    addInstructions(0, "invoke-static/range {p0 .. p1}, $STORY_REACTION_HELPER")
}
