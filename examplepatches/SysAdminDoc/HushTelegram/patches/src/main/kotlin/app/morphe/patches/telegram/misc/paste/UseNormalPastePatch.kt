/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.paste

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.*
import app.morphe.patches.telegram.misc.localcontrols.*
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.superclassChain
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy

internal const val NORMAL_PASTE = "$EXTENSION_PACKAGE/misc/NormalPaste;"
private const val HTML = "Landroid/content/ClipData\$Item;->getHtmlText()Ljava/lang/String;"

@Suppress("unused")
val useNormalPastePatch = bytecodePatch(
    name = "Use normal paste",
    description = "Pastes text exactly as you copied it, without Telegram adding formatting, tables or code styling. " +
        "Four more switches work as you type a message. Mention by ID turns @ and a user ID into a real mention of " +
        "people the app has already seen. Text replacements turns short texts from your own list into longer ones. " +
        "Count characters from the start shows how much of a message or caption you've used before Telegram's own countdown does. " +
        "Undo and redo in the text menu bring back what you typed, deleted or sent, formatting included. " +
        "All start off. Turn them on in HushTelegram settings > Conversations.",
    default = true,
) {
    category("Writing")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        requireStatusMethod("mentionById")
        requireStatusMethod("textReplacements")
        requireStatusMethod("lengthCounter")
        requireStatusMethod("messageUndo")
        val sites = resolveNormalPaste()
        // Mentions come second: a build without them keeps the plain paste.
        val mentions = try {
            resolveMentionById()
        } catch (unfit: PatchException) {
            patchLog.warning("Use normal paste: ${unfit.message}. Mention by ID is left out.")
            null
        }
        val box = try {
            resolveMessageBox(sites.single { it.capability == "captionPlainPaste" }.method.definingClass)
        } catch (unfit: PatchException) {
            patchLog.warning("Use normal paste: ${unfit.message}. Text replacements is left out.")
            null
        }
        val counters = try {
            box?.let { resolveLengthCounter(it.attachMenu, it.captionView) } ?: throw PatchException("the captions can't be told apart")
        } catch (unfit: PatchException) {
            patchLog.warning("Use normal paste: ${unfit.message}. The early length counter is left out.")
            null
        }
        val place = try {
            if (box == null) throw PatchException("the text editor can't be watched")
            resolveMessagePlace()
        } catch (unfit: PatchException) {
            patchLog.warning("Use normal paste: ${unfit.message}. Undo and redo are left out.")
            null
        }
        sites.forEach { it.insert(MutableMethod(ImmutableMethod.of(it.method))) }
        sites.forEach { it.insert(it.method) }
        mentions?.let {
            it.insert()
            enableCapability("mentionById")
        }
        box?.let {
            it.insert(this)
            enableCapability("textReplacements")
        }
        counters?.let {
            it.forEach { counter -> counter.insert() }
            enableCapability("lengthCounter")
        }
        place?.let {
            it.insert(this)
            enableCapability("messageUndo")
        }
        enableCapability("composePlainPaste")
        enableCapability("captionPlainPaste")
        enableStatus("normalPaste")
    }
}

internal data class NormalPasteSite(val method: MutableMethod, val capability: String) {
    fun insert(target: MutableMethod) = target.addInstructionsAtControlFlowLabel(0,
        "invoke-static {p0, p1}, $NORMAL_PASTE->contextMenuAction(Landroid/view/View;I)I\nmove-result p1")
}

/** The chat's own text editor's text menu choice, then the one of the editor its message bar and captions share. */
internal fun BytecodePatchContext.plainPasteEditors(): Pair<Method, Method> {
    val found = mutableListOf<Method>()
    forEachClassMentioning(Mention.reference(HTML)) { cls -> cls.methods.filterTo(found) { method ->
        method.origName == "onTextContextMenuItem" && method.controlBody().any { it.controlRef() == HTML }
    } }
    controlShape(found.size == 2, "plain paste editor census changed")
    val compose = found.filter { it.controlBody().any { instruction -> instruction.call()?.let {
        it.origDefiningClass == "Lorg/telegram/messenger/MessagesController;" && it.origName == "richEditorAvailable"
    } == true } }.controlSingle("compose HTML editor")
    return compose to found.filter { it != compose }.controlSingle("caption HTML editor")
}

internal fun BytecodePatchContext.resolveNormalPaste(): List<NormalPasteSite> {
    listOf("normalPaste", "composePlainPaste", "captionPlainPaste").forEach(::requireStatusMethod)
    controlHook(NORMAL_PASTE, "contextMenuAction", listOf("Landroid/view/View;", "I"), "I")
    val (compose, caption) = plainPasteEditors()
    val sites = listOf(compose to "composePlainPaste", caption to "captionPlainPaste").map { (foundMethod, capability) ->
        val method = tgMutableClassDefBy(foundMethod.definingClass).methods.filter { it.toString() == foundMethod.toString() }.controlSingle(capability)
        controlShape(method.controlShape(listOf("I"), "Z") && method.controlCallable(false), "$capability editor changed")
        controlShape("Lorg/telegram/ui/Components/EditTextBoldCursor;" in superclassChain(method.definingClass).toList(), "$capability is no longer a Telegram editor")
        val body = method.controlBody()
        val action = method.parameterRegisterNumber(0)
        val self = method.localRegisterCount()
        controlShape(action <= 15 && self <= 15, "$capability parameter registers moved")
        val literal = body.indices.filter { body[it].opcode == Opcode.CONST && (body[it] as? NarrowLiteralInstruction)?.narrowLiteral == androidPaste }
            .controlSingle("$capability paste action")
        // 13.4 loads the paste action first in both editors; the caption editor's two constants follow it.
        val branch = if (capability == "composePlainPaste") literal + 1 else literal + 3
        controlShape(literal == 0, "$capability paste question moved")
        controlShape(body[branch].opcode == Opcode.IF_NE && body[branch].namedRegisters() == listOf(action, body[literal].namedRegisters().single()), "$capability paste question changed")
        val fallback = body.indices.filter { body[it].opcode == Opcode.INVOKE_SUPER && body[it].call()?.let {
            it.origName == "onTextContextMenuItem" && it.controlShape(listOf("I"), "Z")
        } == true }.controlSingle("$capability stock clipboard fallback")
        val flow = ControlFlow.of(method)
        // The superclass's answer is returned as it comes back; 13.4 takes it into this's register.
        val answer = body[fallback + 1].namedRegisters()
        controlShape(fallback == body.size - 3 && (capability != "composePlainPaste" || fallback in flow.normal[branch]) &&
            body[fallback].namedRegisters() == listOf(self, action) && body[fallback + 1].opcode == Opcode.MOVE_RESULT &&
            answer.size == 1 && body.last().opcode == Opcode.RETURN &&
            body.last().namedRegisters() == answer, "$capability stock clipboard fallback changed")
        if (capability == "captionPlainPaste") {
            val copy = flow.normal[branch].single { it != branch + 1 }
            controlShape(body[copy].opcode == Opcode.CONST && (body[copy] as? NarrowLiteralInstruction)?.narrowLiteral == 0x1020021 &&
                body.any { it.opcode == Opcode.CONST && (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x1020020 },
                "caption copy or cut dispatch changed")
        }
        controlShape(body.count { it.controlRef() == HTML } == 1 && body.any { it.controlString() == "text/html" } &&
            body.any { it.controlRef() == "Landroid/text/Editable;->replace(IILjava/lang/CharSequence;)Landroid/text/Editable;" }, "$capability HTML conversion changed")
        NormalPasteSite(method, capability)
    }
    return sites
}

private const val androidPaste = 0x1020022
