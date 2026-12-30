package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.patch.PatchException
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings id; `controls/ClipPaste.java` reads the same one. */
internal const val PASTE_SEVERAL = "samsungkeyboard.paste_several"

/** Logged by the bar over the clipboard when it shows its buttons for a mode it does not know. */
internal const val CLIPBOARD_BAR_LOG = "this selection is not exist: "

private const val CLIP_PASTE = "${SAMSUNG_CONTROLS_PACKAGE}ClipPaste;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.sig() = "$definingClass->$name"
private fun Method.calls(name: String) = code().any { it.call()?.let { c -> c.definingClass == CLIPBOARD_VIEW_MODEL && c.name == name } == true }

@Suppress("unused")
val pasteSeveralClipsPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = PASTE_SEVERAL,
        name = "Paste several clips",
        description = "Hold an item in the clipboard, tick more, and paste their texts together, each on a new line. Images are left out.",
        category = SamsungKeyboardControlsCategory.CLIPBOARD,
        default = false,
        icon = "paste",
    ),
    description = "Adds a paste button for the items you tick in the clipboard. Turn it on in Patch settings.",
    default = true,
) {
    val what = "Paste several clips"

    // Validate every site first, then edit.
    // 1. The bar over the clipboard: the method that shows its buttons, and the one that counts the ticked items.
    val bars = mutableListOf<Method>()
    classDefForEach { c ->
        c.methods.filterTo(bars) { m -> m.returnType == "V" && m.parameterTypes.isEmpty() && m.code().any { it.string() == CLIPBOARD_BAR_LOG } }
    }
    val show = bars.singleOrNull()?.let { mutableOf(it) } ?: throw PatchException("$what: expected one bar over the clipboard, found ${bars.map { it.sig() }}")
    val bar = classDefBy(show.definingClass)
    val count = bar.methods.singleOrNull { it.descriptor().endsWith("()V") && it.calls("getCheckedCount") && it.code().any { i -> i.string() == "%d" } }
        ?.let { mutableOf(it) } ?: throw PatchException("$what: ${bar.type} does not count the ticked items")
    val counter = count.code().firstOrNull()?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()?.takeIf { it.definingClass == bar.type && it.type == TEXT_VIEW }
        ?: throw PatchException("$what: ${count.sig()} does not start with its text")
    fun part(type: String) = bar.fields.singleOrNull { it.type == type } ?: throw PatchException("$what: ${bar.type} has no single $type")
    val model = part(CLIPBOARD_VIEW_MODEL)

    // 2. How a tap on a clip writes its text.
    val text = clipTextField(what)
    val clip = text.definingClass
    val callback = classDefBy(FormattedClipPasteFingerprint.classDef.type).methods.flatMap { it.code() }.mapNotNull { it.call() }
        .filter { it.name == "commitText" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING) }.map { it.definingClass }.distinct().singleOrNull()
        ?: throw PatchException("$what: a card does not commit its text in one way")
    val writer = part(callback)

    // 3. How pinning ends the selection: back to mode 0, no clip ticked, and a call that shows the list again.
    val endings = bar.methods.filter { it.calls("updateSelectionMode") }.mapNotNull { m ->
        val code = m.code()
        val end = code.size - 4
        val ticked = code.firstOrNull { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.definingClass == clip }?.fieldRef() ?: return@mapNotNull null
        val listener = code.getOrNull(end)?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()?.takeIf { it.definingClass == bar.type } ?: return@mapNotNull null
        val panel = code[end + 1].takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()?.takeIf { it.definingClass == listener.type } ?: return@mapNotNull null
        val refresh = code[end + 2].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.call()
            ?.takeIf { it.definingClass == panel.type && it.parameterTypes.isEmpty() && it.returnType == "V" } ?: return@mapNotNull null
        if (code[end + 3].opcode == Opcode.RETURN_VOID) listOf(ticked, listener, panel, refresh) else null
    }.distinctBy { it.toString() }
    val (ticked, listener, panel, refresh) = endings.singleOrNull() ?: throw PatchException("$what: ${bar.type} ends the selection in ${endings.size} ways")

    bar.requirePublic(what, fields = listOf(counter.name, model.name, writer.name, (listener as FieldReference).name))
    classDefBy(clip).requirePublic(what, fields = listOf(text.name, (ticked as FieldReference).name))
    classDefBy(listener.type).requirePublic(what, fields = listOf((panel as FieldReference).name))
    classDefBy(panel.type).requirePublic(what, methods = listOf("${(refresh as MethodReference).name}()V"))
    classDefBy(callback).requirePublic(what, methods = listOf("commitText($STRING)V", "playTouchFeedback()V"))
    classDefBy(CLIPBOARD_VIEW_MODEL).requirePublic(
        what, methods = listOf("getSelectionMode()I", "updateSelectionMode(I)V", "getCheckedItems()$LIST", "getClipItems()$LIST"),
    )

    // The parts of our class that need the keyboard's classes.
    fun ask(stub: String, method: String, move: String, back: String) = finishStub(
        CLIP_PASTE, stub, 0,
        """
            check-cast p0, ${bar.type}
            iget-object p0, p0, $model
            invoke-virtual {p0}, $CLIPBOARD_VIEW_MODEL->$method
            $move p0
            $back p0
        """,
    )
    finishStub(CLIP_PASTE, "counter($OBJECT)$TEXT_VIEW", 0, "check-cast p0, ${bar.type}\niget-object p0, p0, $counter\nreturn-object p0")
    ask("mode($OBJECT)I", "getSelectionMode()I", "move-result", "return")
    ask("checked($OBJECT)$LIST", "getCheckedItems()$LIST", "move-result-object", "return-object")
    ask("clips($OBJECT)$LIST", "getClipItems()$LIST", "move-result-object", "return-object")
    finishStub(CLIP_PASTE, "text($OBJECT)$STRING", 0, "check-cast p0, $clip\niget-object p0, p0, $text\nreturn-object p0")
    finishStub(CLIP_PASTE, "untick($OBJECT)V", 1, "check-cast p0, $clip\nconst/4 v0, 0x0\niput-boolean v0, p0, $ticked\nreturn-void")
    finishStub(
        CLIP_PASTE, "commit($OBJECT$STRING)V", 0,
        """
            check-cast p0, ${bar.type}
            iget-object p0, p0, $writer
            invoke-interface {p0}, $callback->playTouchFeedback()V
            invoke-interface {p0, p1}, $callback->commitText($STRING)V
            return-void
        """,
    )
    finishStub(
        CLIP_PASTE, "leave($OBJECT)V", 2,
        """
            check-cast p0, ${bar.type}
            iget-object v0, p0, $model
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, $CLIPBOARD_VIEW_MODEL->updateSelectionMode(I)V
            iget-object p0, p0, $listener
            iget-object p0, p0, $panel
            invoke-virtual {p0}, $refresh
            return-void
        """,
    )

    // Both start with the bar itself in p0, before anything is changed.
    for (method in listOf(show, count)) {
        val self = method.implementation!!.registerCount - 1
        method.addInstructionsChecked(0, "invoke-static/range {v$self .. v$self}, $CLIP_PASTE->update($OBJECT)V")
    }
    log.info("$what: ${show.sig()} and ${count.sig()} (ticked $ticked, refresh $refresh)")
}
