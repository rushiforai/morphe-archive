/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendas

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefBy
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val AI_HOOK = "$MESSAGE_BAR->ai(I)Z"
internal const val AI_VIEW_HOOK = "$MESSAGE_BAR->aiView(Landroid/view/View;)V"
internal const val AI_ICON = "Lorg/telegram/messenger/R\$drawable;->input_ai_star:I"
/** The key Telegram keeps "the AI button's hint was shown" under, read where it shows the button. */
internal const val AI_HINT = "aihintshown"
private const val CONTEXT = "Landroid/content/Context;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"
private const val SET_IMAGE = "$IMAGE_VIEW->setImageDrawable(Landroid/graphics/drawable/Drawable;)V"
private const val ADD_VIEW = "Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V"
private const val ISLAND = "setIsland"
private const val RICH_DRAFT = "Lorg/telegram/tgnet/tl/TL_iv\$RichMessage;"

/** One question in [method], before instruction [at]: a yes or no in v[register], or with [view] the view there. */
internal class AiButtonEdit(val what: String, val method: MutableMethod, val at: Int, val register: Int, val view: Boolean = false) {
    val hook get() = if (view) AI_VIEW_HOOK else AI_HOOK
    val smali get() = "invoke-static {v$register}, $hook" + if (view) "" else "\nmove-result v$register"
}

internal class AiButtonsSite(val edits: List<AiButtonEdit>) {
    /** The same edits on copies, so a smali problem refuses before the app is touched. */
    fun rehearse() = insert { MutableMethod(ImmutableMethod.of(it)) }
    fun apply() = insert { it }

    /** From each method's end to its start, so no edit moves the place of the next. */
    private fun insert(target: (MutableMethod) -> MutableMethod) = edits.groupBy { it.method }.forEach { (method, all) ->
        val into = target(method)
        all.sortedByDescending { it.at }.forEach { into.addInstructionsAtControlFlowLabel(it.at, it.smali) }
    }
}

/**
 * Every place Telegram offers its AI from a box you write in. The message box, the photo viewer's
 * caption and the attach menu's two captions each settle their button in a method of their own. The
 * send button's menu asks the message box whether the editor can open. The voice field asks whether
 * it has an Enhance pill and dictation is told whether its island shows. The format editor just adds
 * its two buttons, so those leave once they're in. All are asked where Telegram's own answer is
 * ready, and each already copes with a no, which is what a secret chat gets.
 */
internal fun BytecodePatchContext.resolveAiButtons(): AiButtonsSite {
    requireStatusMethod("aiButtons")
    controlHook(MESSAGE_BAR, "ai", listOf("I"), "Z")
    controlHook(MESSAGE_BAR, "aiView", listOf("Landroid/view/View;"), "V")
    val hosts = aiHosts()
    val opens = editorCheck()
    val edits = listOf(composerButton(), captionButton(hosts), attachButton(hosts), dictationIsland(hosts)) +
        opens.answers("the send button's menu") + voicePill(hosts, opens) + formatButtons(hosts)
    controlShape(edits.all { it.register <= 15 }, "an AI button is settled past the registers a call can name")
    return AiButtonsSite(edits)
}

/** Telegram's AI star, how one is made, and the classes besides the message box that make one. */
private class AiHosts(val icon: String, val make: String, val owners: List<ClassDef>)

private fun BytecodePatchContext.aiHosts(): AiHosts {
    val icon = aiIcon()
    val make = "$icon-><init>($CONTEXT)V"
    return AiHosts(icon, make, classDefsMentioning(Mention.type(icon)).filter { owner ->
        owner.origType != ENTER_VIEW && owner.methods.any { it.makes(make) }
    })
}

/** ChatActivityEnterView.showAiButton. Plus asks a switch of its own first, and that's settled here too. */
private fun BytecodePatchContext.composerButton() =
    edited(tgClassDefBy(ENTER_VIEW)) { it.takesOneYes() && it.hasAiHint() }.settledAnswer("the message box")

/** ChatActivityEnterView.canOpenAiEditor, which the send button's menu asks before it offers a rewrite. */
private fun BytecodePatchContext.editorCheck() = edited(tgClassDefBy(ENTER_VIEW)) { it.canOpenEditor() }

/** CaptionPhotoViewer.showAiButton. */
private fun BytecodePatchContext.captionButton(hosts: AiHosts) =
    edited(hosts.owners.filter { owner -> owner.methods.any { it.takesOneYes() && it.hasAiHint() } }.controlSingle("the photo viewer's caption")) {
        it.takesOneYes() && it.hasAiHint()
    }.settledAnswer("the photo viewer's caption")

/** ChatAttachAlert.showAiButton, which shows the buttons of the caption under the photos and the one over them. */
private fun BytecodePatchContext.attachButton(hosts: AiHosts): AiButtonEdit {
    val icon = ":${hosts.icon}"
    return edited(hosts.owners.filter { owner -> owner.fields.count { it.origType == hosts.icon } == 2 }.controlSingle("the attach menu")) { m ->
        m.takesOneYes() && m.controlBody().filter { it.opcode == Opcode.IGET_OBJECT && it.controlRef()?.endsWith(icon) == true }
            .map { it.controlRef() }.distinct().size == 2
    }.settledAnswer("the attach menu's captions")
}

/** DictationOverlay.setIsland, told after dictation whether Enhance shows with what was heard. */
private fun BytecodePatchContext.dictationIsland(hosts: AiHosts) =
    edited(hosts.owners.filter { owner -> owner.methods.any { it.origName == ISLAND } }.controlSingle("dictation's overlay")) {
        it.origName == ISLAND && it.takesOneYes()
    }.settledAnswer("dictation")

/** What the voice field asks its host before it draws the Enhance pill. The host is one of several R8 merged. */
private fun BytecodePatchContext.voicePill(hosts: AiHosts, opens: Method): List<AiButtonEdit> {
    val secret = opens.controlBody().first { it.opcode == Opcode.INVOKE_VIRTUAL }.controlRef()!!
    val field = hosts.owners.filter { owner -> owner.methods.any { it.origName == "setPillHidden" } }.controlSingle("the voice field")
    val host = field.methods.filter { it.origName == "<init>" }.controlSingle("the voice field's constructor").parameterTypes.last().toString()
    val asked = field.methods.filter { it.origName == "onDraw" }.controlSingle("the voice field's drawing").controlBody()
        .mapNotNull { it.call() }.filter { it.definingClass == host }.map { it.name }.toSet()
    return edited(listOfNotNull(tgClassDefByOrNull(host)).controlSingle("the voice field's host")) { it.name in asked && it.answersUnlessSecret(secret) }
        .answers("the voice field")
}

/** RichEditor.createView and RichEditorToolbar's constructor, each with the same two buttons. */
private fun BytecodePatchContext.formatButtons(hosts: AiHosts): List<AiButtonEdit> {
    val editors = hosts.owners.flatMap { owner ->
        owner.methods.filter { it.keepsNoIcon(hosts.icon) && it.adds(hosts.make) == 2 }.map { owner to it }
    }
    controlShape(editors.size == 2 && editors.map { it.first.type }.distinct().size == 2, "the format editor's AI buttons are missing or ambiguous")
    return editors.flatMap { (owner, method) ->
        edited(owner) { it.name == method.name && it.parameterTypes == method.parameterTypes }.addedButtons(hosts.make)
    }
}

/** Telegram's moving star, which every AI button wears: R8 merges other classes into it, so it's told by its constructor. */
private fun BytecodePatchContext.aiIcon(): String = classDefsMentioning(Mention.reference(AI_ICON)).filter { owner ->
    owner.methods.any { m -> m.origName == "<init>" && m.parameterTypes.map { it.toString() } == listOf(CONTEXT) && m.controlBody().any { it.controlRef() == AI_ICON } }
}.controlSingle("Telegram's AI icon").origType

private fun BytecodePatchContext.edited(owner: ClassDef, wanted: (Method) -> Boolean): MutableMethod =
    tgMutableClassDefBy(owner).methods.filter(wanted).controlSingle("an AI button's method in ${owner.type}")

private fun Method.makes(constructor: String) = controlBody().any { it.controlRef() == constructor }
private fun Method.hasAiHint() = controlBody().any { it.controlString() == AI_HINT }
private fun Method.takesOneYes() =
    !AccessFlags.STATIC.isSet(accessFlags) && origReturnType == "V" && parameterTypes.map { it.toString() } == listOf("Z")
private fun Method.answersYesOrNo() = !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.isEmpty() && origReturnType == "Z"

/** canOpenAiEditor: not in a secret chat, and only with text or a formatted draft in the box. */
private fun Method.canOpenEditor(): Boolean {
    if (!answersYesOrNo()) return false
    val body = controlBody()
    return body.size in 20..60 && body.any { it.controlRef()?.endsWith(":$RICH_DRAFT") == true } &&
        body.any { it.controlRef() == "Ljava/lang/String;->trim()Ljava/lang/String;" } &&
        body.any { it.controlRef() == "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z" }
}

/** Yes but for a secret chat, whose check is the only thing asked. */
private fun Method.answersUnlessSecret(secret: String): Boolean {
    val body = controlBody()
    val calls = body.filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_STATIC }
    return answersYesOrNo() && calls.map { it.controlRef() } == listOf(secret) && body.count { it.opcode == Opcode.RETURN } == 2
}

private fun Method.keepsNoIcon(icon: String) = controlBody().none { it.opcode == Opcode.IPUT_OBJECT && it.controlRef()?.endsWith(":$icon") == true }

/** How many views here are given an icon made on the spot. */
private fun Method.adds(make: String) = controlBody().zipWithNext().count { (made, set) -> made.controlRef() == make && set.controlRef() == SET_IMAGE }

/** if (shown == show) return; shown = show; ... asked before the comparison, with `show` as Telegram settled it. */
private fun MutableMethod.settledAnswer(what: String): AiButtonEdit {
    val body = controlBody()
    val self = localRegisterCount()
    val at = body.indices.filter { i ->
        val compare = body.getOrNull(i + 1)
        val held = body[i].namedRegisters()
        body[i].opcode == Opcode.IGET_BOOLEAN && held[1] == self && compare != null && (compare.opcode == Opcode.IF_EQ || compare.opcode == Opcode.IF_NE) &&
            held[0] in compare.namedRegisters() && body.any { it.opcode == Opcode.IPUT_BOOLEAN && it.controlRef() == body[i].controlRef() &&
                it.namedRegisters() == listOf((compare.namedRegisters() - held[0]).singleOrNull(), self) }
    }.controlSingle("where $what keeps whether its AI button shows")
    val show = (body[at + 1].namedRegisters() - body[at].namedRegisters()[0]).single()
    val keep = body.indices.single { body[it].opcode == Opcode.IPUT_BOOLEAN && body[it].controlRef() == body[at].controlRef() }
    controlShape((at..keep).none { body[it].writes(show) } && ControlFlow.of(this).writesReaching(keep, show).isNotEmpty(),
        "$what settles its AI button again")
    return AiButtonEdit(what, this, at, show)
}

/** Both of the answers a yes-or-no method gives. */
private fun MutableMethod.answers(what: String): List<AiButtonEdit> {
    val body = controlBody()
    val returns = body.indices.filter { body[it].opcode == Opcode.RETURN }
    controlShape(returns.size == 2, "$what answers another way")
    return returns.map { AiButtonEdit(what, this, it, body[it].namedRegisters().single()) }
}

/**
 * The format editor's two AI buttons, right after each is added. The one at the start of the bar
 * goes by itself. The one shown with selected text is alone in a rounded bar of its own, which would
 * stay behind empty, so there the bar goes.
 */
private fun MutableMethod.addedButtons(make: String): List<AiButtonEdit> {
    val body = controlBody()
    val flow = ControlFlow.of(this)
    val set = body.indices.filter { it > 0 && body[it].controlRef() == SET_IMAGE && body[it - 1].controlRef() == make }
    val edits = set.map { icon ->
        val add = (icon until body.size).firstOrNull { body[it].controlRef() == ADD_VIEW } ?: -1
        controlShape(add in icon..icon + 60 && (icon until add).all { flow.normal[it] == listOf(it + 1) }, "the format editor adds its AI button another way")
        val (bar, button) = body[add].namedRegisters()
        val view = origin(icon, body[icon].namedRegisters()[0])
        controlShape(origin(add, button) == view, "the format editor adds another view than its AI button")
        val made = (icon downTo 0).first { body[it].opcode == Opcode.NEW_INSTANCE && body[it].namedRegisters() == listOf(body[icon].namedRegisters()[0]) }
        val plain = body[made].controlRef() == IMAGE_VIEW
        AiButtonEdit(if (plain) "the format bar" else "the format editor's selection bar", this, add + 1, if (plain) button else bar, true)
    }
    controlShape(edits.map { it.what }.distinct().size == 2, "the format editor's two AI buttons are of one kind")
    return edits
}

/** Which view v[register] holds before [at]: the field it was put in or read from, else where it was made. */
private fun Method.origin(at: Int, register: Int): Any {
    val body = controlBody()
    val from = ControlFlow.of(this).writesReaching(at, register).singleOrNull() ?: return -1
    if (from < 0) return from
    if (body[from].opcode == Opcode.IGET_OBJECT) return body[from].controlRef()!!
    val kept = (from until at).firstOrNull { body[it].opcode == Opcode.IPUT_OBJECT && body[it].namedRegisters()[0] == register }
    return kept?.let { body[it].controlRef()!! } ?: from
}
