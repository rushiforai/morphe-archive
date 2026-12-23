/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.paste

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val MESSAGE_BOX = "$EXTENSION_PACKAGE/misc/MessageBox;"
internal const val MESSAGE_BOX_MADE = "$MESSAGE_BOX->made(Landroid/view/View;)V"
private const val ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val CONTEXT = "Landroid/content/Context;"
private const val FRAME = "Landroid/widget/FrameLayout;"

/**
 * EditTextCaption's constructor [made], handed to the extension at its return [at], and what tells
 * its message fields apart: [captions], the two fields Telegram's attach menu ([attachMenu]) builds
 * around one, and [viewer], the one its photo viewer's caption view ([captionView]) does.
 */
internal class MessageBoxSite(
    val made: MutableMethod, val at: Int, val self: Int,
    val captions: List<String>, val viewer: String, val attachMenu: String, val captionView: String,
) {
    private fun insert(target: MutableMethod) =
        target.addInstructionsAtControlFlowLabel(at, "invoke-static {v$self}, $MESSAGE_BOX_MADE")

    fun insert(context: BytecodePatchContext) {
        // Use normal paste and Translate with an outside service both need the editor, and either can be left out.
        if (made.controlBody().none { it.controlRef() == MESSAGE_BOX_MADE }) insert(made)
        context.writeKind(install = true)
    }

    /** The same edits on copies, so a refusal comes before the app is touched. */
    fun rehearse(context: BytecodePatchContext) {
        insert(MutableMethod(ImmutableMethod.of(made)))
        context.writeKind(install = false)
    }

    private fun BytecodePatchContext.writeKind(install: Boolean) = writeStub(MESSAGE_BOX, "holderKind", 2, buildString {
        appendLine("instance-of v0, p0, $ENTER_VIEW")
        appendLine("if-eqz v0, :hush_viewer")
        appendLine("return v0")
        appendLine(":hush_viewer")
        appendLine("instance-of v0, p0, $viewer")
        appendLine("if-eqz v0, :hush_caption")
        appendLine("const/4 v0, 0x3")
        appendLine("return v0")
        appendLine(":hush_caption")
        for (caption in captions) {
            appendLine("instance-of v0, p0, $caption")
            appendLine("if-nez v0, :hush_yes")
        }
        appendLine("const/4 v0, 0x0")
        appendLine("return v0")
        appendLine(":hush_yes")
        appendLine("const/4 v0, 0x2")
        append("return v0")
    }, install)
}

/**
 * [editor] is EditTextCaption, which Use normal paste already found. Telegram wraps one in a field
 * of its own with an emoji button (EditTextEmoji), and only two places build that field for a
 * caption: the attach menu, which makes two (under the photos and over them), and the view the
 * photo viewer and stories share, the one view that makes one and is handed the two frames it lies
 * over. Names, titles, gift notes and the share sheet's comment use the same field and stay out.
 */
internal fun BytecodePatchContext.resolveMessageBox(editor: String): MessageBoxSite {
    controlHook(MESSAGE_BOX, "made", listOf("Landroid/view/View;"), "V")
    val made = tgMutableClassDefBy(editor).methods.filter { it.origName == "<init>" }.controlSingle("the text editor's constructor")
    val body = made.controlBody()
    val self = made.localRegisterCount()
    controlShape(made.parameterTypes.firstOrNull()?.toString() == CONTEXT && body.lastOrNull()?.opcode == Opcode.RETURN_VOID &&
        body.count { it.opcode == Opcode.RETURN_VOID } == 1, "the text editor's constructor changed")
    controlShape(self <= 15 && body.none { it.opcode.setsRegister() && it.namedRegisters().first() == self },
        "the text editor's constructor no longer keeps the editor")

    val parents = HashMap<String, String>()
    classDefForEach { cls -> cls.superclass?.let { parents[cls.type] = it } }
    val editors = parents.filterValues { it == editor }.keys
    val field = parents.values.groupingBy { it }.eachCount().filter { (type, count) -> count > 1 && parents[type] == FRAME }.keys
        .filter { type ->
            val cls = tgClassDefByOrNull(type) ?: return@filter false
            // A poll's row and a settings row hold an editor too. Only this field listens for emoji to load.
            cls.methods.any { it.origName == "didReceivedNotification" } && cls.made(editors).isNotEmpty()
        }.controlSingle("the emoji text field")
    val fields = parents.filterValues { it == field }.keys
    val makers = fields.flatMap { type -> tgClassDefByOrNull(type)?.methods?.filter { it.origName == "<init>" }.orEmpty() }
        .map { init -> "${init.definingClass}-><init>(${init.parameterTypes.joinToString("")})V" }
    controlShape(makers.isNotEmpty(), "the emoji text field has no fields built on it")
    val owners = classDefsMentioning(Mention.anyReference(makers)).associateWith { it.made(fields) }.filterValues { it.isNotEmpty() }
    val attach = owners.filterValues { it.size == 2 }.keys.toList().controlSingle("the attach menu's captions")
    val view = owners.filter { (owner, made) -> made.size == 1 && owner.laysOverAnotherView() }.keys.toList()
        .controlSingle("the photo viewer's caption")
    return MessageBoxSite(made, body.lastIndex, self, owners.getValue(attach).sorted(), owners.getValue(view).single(),
        attach.type, view.type).also { it.rehearse(this) }
}

/** The photo viewer's caption view is given the viewer's own frame and the one that holds its captions. */
private fun ClassDef.laysOverAnotherView() = AccessFlags.ABSTRACT.isSet(accessFlags) && superclass == FRAME &&
    methods.any { init -> init.origName == "<init>" && init.parameterTypes.count { it.toString() == FRAME } == 2 }

/** Which of [types] this class's constructors make. */
private fun ClassDef.made(types: Set<String>): Set<String> = methods.filter { it.origName == "<init>" }
    .flatMap { init: Method -> init.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.controlRef() } }
    .filterTo(mutableSetOf()) { it in types }
