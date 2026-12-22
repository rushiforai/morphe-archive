/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.localRegisterCount
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Unfold long text"
internal const val LONG_TEXT = "$EXTENSION_PACKAGE/timeline/LongText;"
internal const val AUTHOR_CUT_HOOK = "$LONG_TEXT->authorCut(Z)Z"
internal const val OPENED_HOOK = "$LONG_TEXT->opened(Z)Z"
internal const val DESCRIPTION_HOOK = "$LONG_TEXT->description(Landroid/widget/TextView;)V"
internal const val TV_CAPTION_HOOK = "$LONG_TEXT->tvCaption(Landroid/view/View;)V"
internal const val NOTE_PREVIEW_HOOK = "$LONG_TEXT->notePreview(Landroid/widget/TextView;)V"

/** A post's answer to whether its author cut it, `truncate_after` set on its own blocks. */
internal const val AUTHOR_CUT = "f2"

/**
 * The post card binder: it picks the rows a post card draws, and with [HEIGHT_CUT_CHECK] whether
 * Tumblr's height cut (the fade with View post or Expand post) applies.
 */
internal const val POST_CARD_BINDER = "Lxm2;"

/** A post's answer to whether it was opened, which spares it the height cut. */
private const val OPENED = "k2"

/** A blog's description under its avatar. Named in Tumblr's layouts, so R8 keeps its name. */
internal const val EXPANDABLE_TEXT = "Lcom/tumblr/ui/widget/ExpandableTextView;"

/** A Tumblr TV card's caption with its "more" link. Named in a layout, so its name is kept. */
internal const val TV_CAPTION = "Lcom/tumblr/videohub/view/VideoHubPostCardText;"

/** The text of a reply preview under a post. Named in a layout, so its name is kept. */
internal const val NOTE_PREVIEW = "Lcom/tumblr/ui/widget/TruncatingTextView;"

private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val BUFFER_TYPE = "Landroid/widget/TextView\$BufferType;"
private const val VIEW = "Landroid/view/View;"
private const val CLICK_LISTENER = "Landroid/view/View\$OnClickListener;"

/** Where a boolean answer is read: the hook goes at [at], right after it lands in [answer]. */
internal class AnswerSite(val method: MutableMethod, val at: Int, val answer: Int)

/** Every place the patch changes, all found and checked before any edit. */
internal class UnfoldLongTextPlan(
    val authorCut: AnswerSite,
    val opened: AnswerSite,
    val description: MutableMethod,
    val caption: MutableMethod,
    val note: MutableMethod,
)

/**
 * Shows the text Tumblr folds away behind a tap.
 *
 * [POST_COMPOSER] reads [AUTHOR_CUT] on a screen that draws cuts and, when it's set, keeps a post's
 * rows up to the author's cut with Keep reading under them. The answer goes through
 * `LongText.authorCut`, and with no cut Tumblr takes its own path for an uncut post. A reblog trail
 * entry's cut is set where Tumblr builds the entry, where Collapse long posts already has its trail
 * hook, so `LongPosts.trail` asks `LongText` first and this patch depends on that one.
 *
 * [POST_CARD_BINDER] cuts long posts by height for a signed-in reader on some screens, unless the
 * post was [OPENED]. That answer goes through `LongText.opened`. Posts Tumblr must cut and its capped
 * cards are decided before it, so they keep their cut.
 *
 * [EXPANDABLE_TEXT] fades out after 3 lines and posts a runnable from `setText` that holds it to 3
 * lines unless its one boolean field says it's expanded. Right after the text is set, the view goes
 * to `LongText.description`, which sets that field. The patch checks the field is the one the
 * runnable reads.
 *
 * [TV_CAPTION] binds the caption's text and then hands the caption and its "more" link their taps,
 * on every path. The card goes to `LongText.tvCaption` first thing in that method. [NOTE_PREVIEW]
 * holds a reply preview to 2 lines with "read more"; its `setText` hands the view to
 * `LongText.notePreview` first thing.
 */
@Suppress("unused")
val unfoldLongTextPatch = bytecodePatch(
    name = PATCH,
    description = "Shows long posts whole in your timelines and on blogs, without Keep reading or View post," +
        " and the full text of blog descriptions, Tumblr TV captions and reply previews. Starts off." +
        " Turn it on in Tumblr settings > HushTumblr > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch, tumblrExtensionPatch, collapseLongPostsPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("unfoldLongText")
        requireStatusMethod("longText")
        val plan = resolveUnfoldLongText()
        plan.authorCut.addHook(AUTHOR_CUT_HOOK)
        plan.opened.addHook(OPENED_HOOK)
        plan.description.addInstructions(1, "invoke-static { p0 }, $DESCRIPTION_HOOK")
        plan.caption.addInstructions(0, "invoke-static { p0 }, $TV_CAPTION_HOOK")
        plan.note.addInstructions(0, "invoke-static { p0 }, $NOTE_PREVIEW_HOOK")
        enableCapability("longText")
        enableStatus("unfoldLongText")
    }
}

private fun AnswerSite.addHook(hook: String) = method.addInstructions(
    at,
    "invoke-static { v$answer }, $hook\n" +
        "move-result v$answer",
)

private fun Instruction.calls(owner: String, name: String, parameters: List<String>, result: String): Boolean =
    methodRef()?.let { it.definingClass == owner && it.name == name && it.hasShape(parameters, result) } == true

private fun MutableMethod.requireNoJumpTo(at: Int, what: String) = requireShape(
    PATCH,
    !isJumpTarget(at),
    "Tumblr's code jumps to $what",
)

private fun ClassDef?.instanceMethods(): List<Method> =
    (this?.methods ?: emptyList<Method>()).filter { !it.isStatic() && it.implementation != null }

/** The register holding `this` in [method], an instance method with object parameters only. */
/** Throws unless `this`, which its hook gets as `p0`, sits where `invoke-static { p0 }` can name it. */
private fun MutableMethod.requireSelfNameable(what: String) = localRegisterCount().let { self ->
    requireShape(PATCH, self < 16, "$what keeps itself in v$self, past what the added call can name")
}

private fun Method.thisRegister(): Int = implementation!!.registerCount - parameterTypes.size - 1

/** Every target, register and field, checked before anything changes. */
internal fun BytecodePatchContext.resolveUnfoldLongText(): UnfoldLongTextPlan {
    for (hook in listOf(AUTHOR_CUT_HOOK, OPENED_HOOK, DESCRIPTION_HOOK, TV_CAPTION_HOOK, NOTE_PREVIEW_HOOK)) {
        requireExtensionHook(PATCH, hook)
    }
    val builder = classDefByOrNull(POST_COMPOSER).instanceMethods()
        .filter { method -> method.instructionList().any { it.calls(COMPOSED_POST, AUTHOR_CUT, emptyList(), "Z") } }
        .only(PATCH, "the post row composer's read of the author's cut")
    val authorCut = answerSite(mutableOf(builder), AUTHOR_CUT, Opcode.IF_EQZ, "the author's cut")
    val check = classDefByOrNull(POST_CARD_BINDER).instanceMethods()
        .filter { method ->
            method.hasShape(listOf(TIMELINE_ITEM), "Z") &&
                method.instructionList().any { it.calls(COMPOSED_POST, OPENED, emptyList(), "Z") }
        }
        .only(PATCH, "the post card binder's height cut check")
    val opened = answerSite(mutableOf(check), OPENED, Opcode.IF_NEZ, "whether the post was opened")
    return UnfoldLongTextPlan(authorCut, opened, resolveDescription(), resolveCaption(), resolveNotePreview())
}

/**
 * Where [method] reads its one call to the post's [name] answer, which [test] then branches on,
 * throwing when this build has none, several, or one of another shape.
 */
private fun answerSite(method: MutableMethod, name: String, test: Opcode, what: String): AnswerSite {
    val steps = method.instructionList()
    val read = steps.indices.filter { steps[it].calls(COMPOSED_POST, name, emptyList(), "Z") }.only(PATCH, what)
    requireShape(PATCH, read + 2 < steps.size && steps[read + 1].opcode == Opcode.MOVE_RESULT, "$what is read and dropped")
    val answer = (steps[read + 1] as OneRegisterInstruction).registerA
    requireShape(
        PATCH,
        steps[read + 2].opcode == test && (steps[read + 2] as OneRegisterInstruction).registerA == answer,
        "$what no longer decides the branch right after it",
    )
    requireShape(PATCH, answer < 16, "$what sits past what the added call can name")
    method.requireNoJumpTo(read + 1, "the middle of $what")
    method.requireNoJumpTo(read + 2, "the middle of $what")
    return AnswerSite(method, read + 2, answer)
}

/**
 * The description's `setText`, once its one boolean field is shown to be the flag the height
 * runnable that `setText` posts returns on.
 */
private fun BytecodePatchContext.resolveDescription(): MutableMethod {
    val view = classDefByOrNull(EXPANDABLE_TEXT)
    requireShape(PATCH, view != null && !AccessFlags.INTERFACE.isSet(view.accessFlags), "Tumblr's blog description view is missing")
    val flags = view!!.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z" }
    requireShape(PATCH, flags.size == 1, "the blog description view keeps ${flags.size} flags instead of one")
    val flag = flags.single()
    val setText = view.instanceMethods().filter { it.name == "setText" && it.hasShape(listOf(CHAR_SEQUENCE, BUFFER_TYPE), "V") }
        .only(PATCH, "the blog description's setText")
    val steps = setText.instructionList()
    val self = setText.thisRegister()
    val superCall = steps.getOrNull(0)
    requireShape(
        PATCH,
        superCall?.opcode == Opcode.INVOKE_SUPER && superCall.calls(TEXT_VIEW, "setText", listOf(CHAR_SEQUENCE, BUFFER_TYPE), "V") &&
            (superCall as FiveRegisterInstruction).registerC == self,
        "the blog description no longer sets its text first",
    )
    val made = steps.getOrNull(1)
    requireShape(PATCH, made?.opcode == Opcode.NEW_INSTANCE, "the blog description no longer posts its height right after its text")
    val runnable = classDefByOrNull(((made as ReferenceInstruction).reference as TypeReference).type)
    val run = runnable.instanceMethods().filter { it.name == "run" && it.hasShape(emptyList(), "V") }
        .only(PATCH, "the blog description's height runnable")
    val asked = run.instructionList().firstOrNull { it.opcode == Opcode.INVOKE_STATIC }?.methodRef()
    val accessor = asked?.takeIf { it.definingClass == EXPANDABLE_TEXT && it.hasShape(listOf(EXPANDABLE_TEXT), "Z") }
        ?.let { ref -> view.methods.singleOrNull { it.name == ref.name && it.hasShape(listOf(EXPANDABLE_TEXT), "Z") && it.isStatic() } }
    val read = accessor?.instructionList()
    requireShape(
        PATCH,
        read?.size == 2 && read[0].opcode == Opcode.IGET_BOOLEAN && read[0].fieldRef()?.name == flag.name &&
            (read[0] as TwoRegisterInstruction).registerA == (read[1] as? OneRegisterInstruction)?.registerA &&
            read[1].opcode == Opcode.RETURN,
        "the blog description's height runnable no longer returns on its expanded flag",
    )
    val method = mutableOf(setText)
    method.requireNoJumpTo(1, "the blog description's height")
    method.requireSelfNameable("the blog description's setText")
    return method
}

/** The method a Tumblr TV card hands its caption and "more" link their taps in. */
private fun BytecodePatchContext.resolveCaption(): MutableMethod {
    val card = classDefByOrNull(TV_CAPTION)
    val texts = (card?.fields ?: emptyList()).filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == TEXT_VIEW }.map { it.name }
    requireShape(PATCH, texts.size == 2, "the Tumblr TV card keeps ${texts.size} text views instead of its caption and more link")
    val taps = card.instanceMethods()
        .filter { method ->
            val steps = method.instructionList()
            method.returnType == "V" && method.parameterTypes.size == 1 &&
                steps.count { it.calls(VIEW, "setOnClickListener", listOf(CLICK_LISTENER), "V") } == 2 &&
                steps.mapNotNull { step -> step.fieldRef()?.takeIf { it.definingClass == TV_CAPTION && it.type == TEXT_VIEW }?.name }.toSet() ==
                texts.toSet()
        }
        .only(PATCH, "the Tumblr TV card's taps on its caption and more link")
    val method = mutableOf(taps)
    method.requireNoJumpTo(0, "the start of the Tumblr TV card's taps")
    method.requireSelfNameable("the Tumblr TV card's taps")
    return method
}

/** The reply preview's `setText`. */
private fun BytecodePatchContext.resolveNotePreview(): MutableMethod {
    val setText = classDefByOrNull(NOTE_PREVIEW).instanceMethods()
        .filter { it.name == "setText" && it.hasShape(listOf(CHAR_SEQUENCE, BUFFER_TYPE), "V") }
        .only(PATCH, "the reply preview's setText")
    requireShape(
        PATCH,
        setText.instructionList().any {
            it.opcode == Opcode.INVOKE_SUPER && it.calls(TEXT_VIEW, "setText", listOf(CHAR_SEQUENCE, BUFFER_TYPE), "V")
        },
        "the reply preview no longer sets its text through TextView",
    )
    val method = mutableOf(setText)
    method.requireNoJumpTo(0, "the start of the reply preview's setText")
    method.requireSelfNameable("the reply preview's setText")
    return method
}
