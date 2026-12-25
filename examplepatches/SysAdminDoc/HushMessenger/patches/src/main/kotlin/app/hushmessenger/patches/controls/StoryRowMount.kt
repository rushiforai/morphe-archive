package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #240: Litho mounts a view's parts from the view's local visible rect, and Android's getLocalVisibleRect leaves an
 * ancestor's scale in that rect. In the stories row Smaller stories row draws at 75%, each tile then reads as only its
 * top-left 75% on screen, and the names under the faces sit below that line, so Litho never mounts them. Each read in
 * Litho's mounting views goes through StoryRowSize.visibleRect instead, which hands back the tile's own units under a
 * row it sized and Android's answer everywhere else.
 */
internal const val STORY_ROW_MOUNT = "story_row_mount"
internal const val STORY_ROW_MOUNT_CALL =
    "Lapp/hushmessenger/extension/StoryRowSize;->visibleRect(Landroid/view/View;Landroid/graphics/Rect;)Z"

/** Litho's two mounting views. Messenger keeps their names; the methods that read the rect are renamed per build. */
internal val LITHO_MOUNTING_VIEWS = setOf("Lcom/facebook/litho/BaseMountingView;", "Lcom/facebook/litho/LithoView;")

/** A call of View.getLocalVisibleRect(Rect) on a view, named through View or one of Litho's mounting views. */
internal fun Instruction.isLocalVisibleRectRead(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL || this !is FiveRegisterInstruction || registerCount != 2) return false
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return ref.name == "getLocalVisibleRect" && ref.returnType == "Z" &&
        ref.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Rect;") &&
        (ref.definingClass == "Landroid/view/View;" || ref.definingClass in LITHO_MOUNTING_VIEWS)
}

private fun Method.rectReads(): List<Int> =
    implementation?.instructions?.withIndex()?.filter { it.value.isLocalVisibleRectRead() }?.map { it.index } ?: emptyList()

internal fun findStoryRowMount(classes: Iterable<ClassDef>): List<Method> =
    classes.filter { it.type in LITHO_MOUNTING_VIEWS }.flatMap { it.methods }.filter { it.rectReads().isNotEmpty() }

internal fun Method.validateStoryRowMount() {
    if (definingClass !in LITHO_MOUNTING_VIEWS || rectReads().isEmpty()) {
        throw PatchException("Messenger controls: Litho's ${hookId()} no longer reads its visible rect")
    }
}

/** Each read keeps its two registers: the same-size static call takes the view and the rect where the virtual one did. */
internal fun MutableMethod.injectStoryRowMount() {
    validateStoryRowMount()
    for (at in rectReads()) {
        val call = getInstruction<FiveRegisterInstruction>(at)
        replaceInstruction(at, "invoke-static {v${call.registerC}, v${call.registerD}}, $STORY_ROW_MOUNT_CALL")
    }
}
