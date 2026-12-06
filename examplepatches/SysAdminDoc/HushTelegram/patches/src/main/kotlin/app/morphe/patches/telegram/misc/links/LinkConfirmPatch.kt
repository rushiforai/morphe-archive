/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.links

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val LINK_CONFIRM = "$EXTENSION_PACKAGE/misc/LinkConfirm;"
internal const val LINK_CONFIRM_ASK = "$LINK_CONFIRM->ask(Ljava/lang/String;III)Z"
internal const val OPEN_URL_TITLE = "Lorg/telegram/messenger/R\$string;->OpenUrlTitle:I"

/** Telegram's question's leading parameters: context, link, punycode, Instant View, ask, apps outside, inline return. */
private val QUESTION_PARAMETERS = listOf(CONTEXT, "Ljava/lang/String;", "Z", "Z", "Z", "Z", "J")

/**
 * Open links without asking (#154): Telegram's Open this link? question asks the switch first,
 * with the link, whether it still asks. A no takes the path Telegram takes for a link it doesn't
 * ask about, straight to its browser dispatcher, where Open links externally decides.
 */
internal class LinkConfirmPlan(val method: MutableMethod, val url: Int, val ask: Int) {
    fun applyTo(target: MutableMethod = method) = target.addInstructions(0, """
        invoke-static/range {v$url .. v$ask}, $LINK_CONFIRM_ASK
        move-result v$ask
    """)
}

/** The question's switch, or why it can't go in. Nothing changes here: a copy takes the rehearsal. */
internal fun BytecodePatchContext.resolveLinkConfirm(): Pair<LinkConfirmPlan?, String?> = try {
    Pair(linkConfirm(), null)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

private fun BytecodePatchContext.linkConfirm(): LinkConfirmPlan {
    requireStatusMethod("linkConfirmSkip")
    // The flags go over as ints, which a boolean register is to the verifier.
    controlHook(LINK_CONFIRM, "ask", listOf("Ljava/lang/String;", "I", "I", "I"), "Z")
    val found = classDefsMentioning(Mention.reference(OPEN_URL_TITLE) and Mention.string("mailto"))
        .filter { !it.origType.startsWith("Lapp/hushtelegram/") }
        .flatMap { cls -> cls.methods.filter(::isQuestion).map { cls.type to it } }
    linkConfirmShape(found.size == 1, "Telegram's Open this link? question is missing or ambiguous")
    val (type, stock) = found.single()
    val method = tgMutableClassDefBy(type).methods.single {
        it.name == stock.name && it.parameterTypes == stock.parameterTypes && it.returnType == stock.returnType
    }
    val url = method.parameterRegisterNumber(1)
    val ask = method.parameterRegisterNumber(4)
    // move-result can't reach past v255, and the range has to hold the link through the ask flag.
    linkConfirmShape(ask <= 255 && ask == url + 3, "the question keeps its ask flag past register 255")
    val code = method.implementation!!.instructions.toList()
    // Telegram reads the flag once, to branch round its dialog, while it still holds what was passed.
    val tests = code.indices.filter { at ->
        code[at].opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) && (code[at] as OneRegisterInstruction).registerA == ask
    }
    linkConfirmShape(tests.size == 1, "the question no longer reads its ask flag once to choose the dialog")
    method.requireParameterIntact("the question's ask flag", 4, tests)
    val flow = ControlFlow.of(method)
    linkConfirmShape(flow.normal.indices.none { 0 in flow.normal[it] } && flow.exceptional.indices.none { 0 in flow.exceptional[it] },
        "something jumps back to the start of the question")
    val plan = LinkConfirmPlan(method, url, ask)
    plan.applyTo(MutableMethod(ImmutableMethod.of(method)))
    return plan
}

/**
 * The question as 13.x writes it: static, void, with the context, link and flags first, its
 * title, and a call into the browser dispatcher for the link it opens without asking.
 */
private fun isQuestion(method: Method): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.origReturnType != "V") return false
    if (method.origParameterTypes.take(QUESTION_PARAMETERS.size) != QUESTION_PARAMETERS) return false
    val code = method.implementation?.instructions?.toList() ?: return false
    return code.any { it.origRef() == OPEN_URL_TITLE } && code.any { instruction ->
        instruction.call()?.let { call ->
            val parameters = call.parameterTypes.map(CharSequence::toString)
            call.returnType == "V" && parameters.size in 10..11 && parameters.take(5) == listOf(CONTEXT, URI, "Z", "Z", "Z")
        } == true
    }
}

private fun linkConfirmShape(ok: Boolean, why: String) {
    if (!ok) throw PatchException(why)
}

/**
 * Open links without asking, inside Open links externally: optional, so a build whose question
 * moved keeps the rest of the patch and says what it left out.
 */
internal val linkConfirmPatch = bytecodePatch {
    dependsOn(telegramExtensionPatch)
    execute {
        val (plan, missing) = resolveLinkConfirm()
        if (plan != null) {
            plan.applyTo()
            enableCapability("linkConfirmSkip")
        } else {
            patchLog.warning("Open links externally: $missing. The patch goes on without opening links without asking.")
        }
    }
}
