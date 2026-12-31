package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #448: chat tags. A chat's tags show in the chat list on the line under its name, before its last message or in its
 * place. Every chat row's snippet, the line Messenger writes the last message, "4 new messages" or typing on, comes from
 * one static method, DefaultThreadRowAdapter.createThreadSnippet (LX/2n1;->A02 on 591's 500, its name kept in the
 * systrace section it opens), which asks the snippet plugins for the thread and hands their answer back:
 *
 *     invoke-interface {vP, vF, vS}, Plugins->get(LX/0KD;ThreadSummary)Snippet
 *     move-result-object vR
 *     invoke-static {vS, vR}, ChatTags.snippet(Object, Object)Object    <- added
 *     move-result-object vR                                           <- added
 *     check-cast vR, Snippet                                          <- added
 *     if-nez vR, :keep
 *     sget-object vR, Snippet->EMPTY
 *     :keep
 *
 * The summary is read from the plugins call's own argument, so it's the thread the snippet is for. All six 591 profiles
 * have the same 26 instructions there.
 */
internal const val CHAT_TAGS = "chat_tags"
internal const val CHAT_TAGS_ANCHOR = "DefaultThreadRowAdapter.createThreadSnippet"
internal const val CHAT_TAGS_CALL = "Lapp/hushmessenger/extension/ChatTags;->snippet(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

internal val chatTagSnippetMakers = MethodCheck(loadsString(CHAT_TAGS_ANCHOR))

/** The plugins call, the registers of its summary and of the snippet it answers, and where the hook goes. */
internal data class ChatTagsSite(val call: Int, val summary: Int, val result: Int, val at: Int)

/**
 * The snippet maker's one interface call taking a ThreadSummary and answering the method's own return type, with its
 * result moved right after, when the hook can go after that move: nothing branches there and both registers fit a plain
 * invoke.
 */
internal fun Method.chatTagsSite(): ChatTagsSite? {
    if (!AccessFlags.STATIC.isSet(accessFlags) || !returnType.startsWith("L")) return null
    if (parameterTypes.firstOrNull()?.toString() != THREAD_SUMMARY) return null
    val code = implementation?.instructions?.toList() ?: return null
    val sites = code.indices.mapNotNull { i ->
        val call = code[i]
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (call.opcode != Opcode.INVOKE_INTERFACE || target?.returnType != returnType) return@mapNotNull null
        val types = target.parameterTypes.map { it.toString() }
        if (types.count { it == THREAD_SUMMARY } != 1) return@mapNotNull null
        val move = code.getOrNull(i + 1)
        if (move?.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
        val args = call as FiveRegisterInstruction
        // The receiver comes first, then the parameters in order.
        val registers = listOf(args.registerC, args.registerD, args.registerE, args.registerF, args.registerG).take(args.registerCount)
        ChatTagsSite(i, registers[types.indexOf(THREAD_SUMMARY) + 1], (move as OneRegisterInstruction).registerA, i + 2)
    }
    val site = sites.singleOrNull() ?: return null
    if (site.at >= code.size || site.at in jumpTargets() || site.summary == site.result || site.summary > 15 || site.result > 15) return null
    return site
}

/** The snippet maker, found by its systrace section, when it has the shape the hook needs. */
internal fun findChatTags(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(chatTagSnippetMakers.methods(classes).filter { it.chatTagsSite() != null }.singleOrNull())

private fun Method.makesChatSnippets() = implementation?.instructions?.any {
    (it as? ReferenceInstruction)?.reference?.toString() == CHAT_TAGS_ANCHOR
} == true

internal fun MutableMethod.validateChatTags(): ChatTagsSite {
    if (!makesChatSnippets()) throw PatchException("Messenger controls: ${hookId()} doesn't make the chat list's snippets")
    return chatTagsSite() ?: throw PatchException("Messenger controls: the chat list's snippet maker ${hookId()} changed its shape")
}

/** The snippet and its thread go to the extension right after the plugins answer. A second run adds nothing. */
internal fun MutableMethod.injectChatTags() {
    if (implementation!!.instructions.any { (it as? ReferenceInstruction)?.reference?.toString() == CHAT_TAGS_CALL }) return
    val site = validateChatTags()
    addInstructions(site.at, """
        invoke-static {v${site.summary}, v${site.result}}, $CHAT_TAGS_CALL
        move-result-object v${site.result}
        check-cast v${site.result}, $returnType
    """.trimIndent())
}
