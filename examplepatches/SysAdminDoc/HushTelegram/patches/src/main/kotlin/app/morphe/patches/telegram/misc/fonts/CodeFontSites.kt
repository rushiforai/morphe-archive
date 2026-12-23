/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.fonts

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val FACE = "Landroid/graphics/Typeface;"
private const val TEXT_PAINT = "Landroid/text/TextPaint;"
internal const val PHONE_MONOSPACE = "$FACE->MONOSPACE:$FACE"
internal const val PAINT_SET_FACE = "Landroid/graphics/Paint;->setTypeface($FACE)$FACE"

/** What Android draws styled pieces of text with. */
private val TEXT_SPANS = setOf("Landroid/text/style/MetricAffectingSpan;", "Landroid/text/style/CharacterStyle;")

/** Where a face lands in register [face] at instruction [at] of [method], on its way to a paint that draws code. */
internal class CodeFontSite(val method: MutableMethod, val at: Int, val face: Int) {
    fun insert() {
        method.addInstructions(at + 1, """
            invoke-static/range {v$face .. v$face}, $SYSTEM_FONT->monospace($FACE)$FACE
            move-result-object v$face
        """)
    }
}

/**
 * Telegram draws code in messages with Typeface.MONOSPACE, which it reads itself rather than
 * loading a file, in three places:
 *
 * - the styled run of a message, whose getter names the face and whose paint method sets it. The
 *   hook goes in the paint method: Telegram compares what the getter answers with MONOSPACE to
 *   tell code from other styles, Plus while it collects a message's formatting to send it.
 * - spans that set the face on the paint they're handed, for links in code and code blocks.
 * - the paints a message that is all code is laid out with, made once in a static method.
 *
 * Every other read is a screen of its own (key pictures, login codes, a debug overlay) or a
 * comparison, and stays as it is.
 */
internal fun BytecodePatchContext.resolveCodeFont(): List<CodeFontSite> {
    requireStatusMethod("codeFont")
    controlHook(SYSTEM_FONT, "monospace", listOf(FACE), FACE)

    val runs = mutableListOf<String>()
    val spans = mutableListOf<String>()
    val shared = mutableListOf<String>()
    forEachClassMentioning(Mention.reference(PHONE_MONOSPACE)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        val readers = cls.methods.filter { it.readsMonospace() }
        when {
            cls.superclass in TEXT_SPANS -> spans += readers.filter { it.paintsText() || it.name == "<clinit>" }.map { it.toString() }
            readers.any { it.answersFace() } -> runs += cls.paintsAnswerOf(readers.single { it.answersFace() })
            else -> shared += readers.filter { it.makesPaints() }.map { it.toString() }
        }
    }
    controlShape(spans.isNotEmpty(), "no text span draws in the phone's monospace")
    val run = runs.distinct().controlSingle("styled run that draws code")
    val paints = shared.distinct().controlSingle("method that makes the paints for code")

    val sites = (spans + paints).flatMap { key ->
        val method = own(key)
        val body = method.controlBody()
        body.indices.filter { body[it].controlRef() == PHONE_MONOSPACE }.map { site(method, it) }
    } + own(run).let { method ->
        val body = method.controlBody()
        body.indices.filter { at -> body[at].call()?.let { it.definingClass == method.definingClass && it.returnType == FACE } == true }.map { call ->
            controlShape(body.getOrNull(call + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT, "the styled run drops its face")
            site(method, call + 1)
        }
    }
    // Later sites first, so an insert never moves one still to come in the same method.
    return sites.sortedByDescending { it.at }
}

/** The site after instruction [at] of [method], which nothing else in the method jumps into. */
private fun site(method: MutableMethod, at: Int): CodeFontSite {
    val flow = ControlFlow.of(method)
    controlShape(flow.normal[at] == listOf(at + 1) && flow.normal.indices.none { it != at && at + 1 in flow.normal[it] },
        "${method.definingClass}->${method.name} jumps to where it uses the face")
    return CodeFontSite(method, at, method.controlBody()[at].namedRegisters().first())
}

private fun BytecodePatchContext.own(key: String): MutableMethod =
    tgMutableClassDefBy(key.substringBefore("->")).methods.single { it.toString() == key }

private fun Method.readsMonospace() = controlBody().any { it.controlRef() == PHONE_MONOSPACE }

/** updateDrawState, updateMeasureState or a helper of theirs: takes the paint and nothing else. */
private fun Method.paintsText() = returnType == "V" && parameterTypes.map { it.toString() } == listOf(TEXT_PAINT)

private fun Method.answersFace() = returnType == FACE && parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(accessFlags)

/** A static method that hands the face it read straight to a paint, as Telegram's shared paints are made. */
private fun Method.makesPaints(): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes.isNotEmpty()) return false
    val body = controlBody()
    return body.indices.any { body[it].controlRef() == PHONE_MONOSPACE && body.getOrNull(it + 1).let { next ->
        next?.controlRef() == PAINT_SET_FACE && next.namedRegisters().last() == body[it].namedRegisters().single() } }
}

/** The methods of this class that put what [getter] answers on the paint they're given. */
private fun ClassDef.paintsAnswerOf(getter: Method): List<String> = methods.filter { method ->
    val body = method.controlBody()
    method.paintsText() && body.any { it.call()?.toString() == getter.toString() } && body.any { it.controlRef() == PAINT_SET_FACE }
}.map { it.toString() }
