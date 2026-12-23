/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 455 (2026-11-12).
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.threads.comments.RepliesParseFingerprint
import app.morphe.patches.threads.comments.responseListSite
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.util.ControlFlow
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide suggested users"

/** What an opened post's page of replies reads each of its suggested threads as. */
internal const val RELATED_THREAD = "Lcom/instagram/api/schemas/RelatedThreadIntf;"

internal const val SUGGESTED_THREADS = "$EXTENSION_PACKAGE/comments/SuggestedThreads;"
internal const val RELATED_THREADS_CALL = "$SUGGESTED_THREADS->relatedThreads(Ljava/util/List;)Ljava/util/List;"

/**
 * Where the parse of an opened post's page of replies reads the page's suggested threads: in
 * [method], the call at [read] answers the list, and the `move-result-object` after it puts it in [list].
 */
internal class RelatedThreadsRead(val method: MutableMethod, val read: Int, val list: Int)

/**
 * Finds where an opened post reads the suggested threads Threads draws under its replies.
 *
 * Each page of replies Threads loads for an opened post comes with two lists: the replies, and the
 * related threads it shows as cards below them under a header of its own. The parse Filter comments
 * hooks reads both, one after the other, and walks each one, casting every entry of the second to
 * [RELATED_THREAD]. That cast tells the lists apart, so the read has to be the only one of its shape,
 * with nothing branching onto the instruction after it, or the patch refuses.
 */
internal fun relatedThreadsRead(): RelatedThreadsRead {
    val method = RepliesParseFingerprint.method
    val read = method.responseListSite(RELATED_THREAD, PATCH, "suggested threads")
    val list = (method.implementation!!.instructions.elementAt(read + 1) as OneRegisterInstruction).registerA
    return RelatedThreadsRead(method, read, list)
}

/**
 * Hands the list to the extension right after it's read, and walks what comes back. Call only with
 * what [relatedThreadsRead] found. `move-result-object` writes up to v255, so the call is a range call.
 */
internal fun hookRelatedThreads(read: RelatedThreadsRead) {
    read.method.addInstructions(
        read.read + 2,
        """
            invoke-static/range { v${read.list} .. v${read.list} }, $RELATED_THREADS_CALL
            move-result-object v${read.list}
        """,
    )
}

/**
 * Where the suggested threads Threads fetches apart from an opened post's replies come in: in
 * [method], the `iget-object` at [read] puts the answer's threads in [list].
 */
internal class RelatedThreadsFetch(val method: MutableMethod, val read: Int, val list: Int)

/** What the query fetching an opened post's suggested threads logs when it fails. */
internal const val RELATED_THREADS_QUERY_FAILED = "Permalink chaining query failed"

/** Whether this is a Flow collector's `emit(Object, continuation)`, answering an Object. */
internal fun Method.isEmit() = name == "emit" && returnType == OBJECT && parameterTypes.size == 2

/** Whether this method loads [RELATED_THREADS_QUERY_FAILED]. */
internal fun Method.logsFetchFailure() = implementation?.instructions?.any {
    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
        it.getReference<StringReference>()?.string == RELATED_THREADS_QUERY_FAILED
} == true

/**
 * What the fetched suggested threads' query hands on, read off its emit: the type built by the
 * `new-instance` that last writes what it passes to an `emit` call. Exactly one such type, or the
 * patch refuses.
 */
internal fun Method.fetchedAnswer(): String {
    val body = implementation?.instructions?.toList() ?: throw PatchException("$PATCH: ${this} has no body")
    return body.indices.mapNotNull { at ->
        val call = body[at].getReference<MethodReference>() ?: return@mapNotNull null
        if (body[at].opcode != Opcode.INVOKE_INTERFACE && body[at].opcode != Opcode.INVOKE_INTERFACE_RANGE) return@mapNotNull null
        if (call.name != "emit" || call.returnType != OBJECT || call.parameterTypes.size != 2) return@mapNotNull null
        val handed = body[at].handedRegisters().getOrNull(1) ?: return@mapNotNull null
        val made = (at - 1 downTo 0).firstOrNull { from ->
            body[from].opcode.setsRegister() && (body[from] as? OneRegisterInstruction)?.registerA == handed
        } ?: return@mapNotNull null
        body[made].takeIf { it.opcode == Opcode.NEW_INSTANCE }?.getReference<TypeReference>()?.type
    }.toSet().singleOrPatchException("$PATCH: what the fetched suggested threads' query hands on")
}

/**
 * Finds where an opened post takes in the suggested threads Threads fetches on their own.
 *
 * Since 455 the cards under an opened post's replies come from a query of their own rather than
 * the page of replies [relatedThreadsRead] hooks. The query's emit, the one logging
 * [RELATED_THREADS_QUERY_FAILED], builds one answer (the header's lines and the threads) and hands
 * it on, and a collector, the one `emit` whose first cast names that answer, writes it into the
 * post's state. The read is the answer's one List field. Up to 457 the collector walked the threads
 * into rows itself; 458 asks the list whether it's empty right after the read, clearing the cards
 * when it is, and otherwise hands the post's state the list whole. A collector doing anything else
 * with it first, one that never hands it to a constructor taking a List, or a branch onto the
 * instruction after the read, and the patch refuses.
 */
internal fun relatedThreadsFetch(): RelatedThreadsFetch {
    val emits = mutableListOf<Method>()
    classDefForEach { classDef -> classDef.methods.filterTo(emits) { it.isEmit() } }
    val query = emits.filter { it.logsFetchFailure() }
        .singleOrPatchException("$PATCH: the fetched suggested threads' query, the emit logging \"$RELATED_THREADS_QUERY_FAILED\"")
    val answer = query.fetchedAnswer()
    val (type, signature) = emits.filter { emit ->
        emit.implementation?.instructions?.firstOrNull { it.opcode == Opcode.CHECK_CAST }?.getReference<TypeReference>()?.type == answer
    }.map { it.definingClass to it.toString() }
        .singleOrPatchException("$PATCH: the collector of the fetched suggested threads, the emit first casting to $answer")
    val method = mutableClassDefBy(type).methods.single { it.toString() == signature }
    val body = method.implementation!!.instructions.toList()
    val read = body.indices.filter { at ->
        val field = body[at].getReference<FieldReference>() ?: return@filter false
        body[at].opcode == Opcode.IGET_OBJECT && field.definingClass == answer && field.type == LIST
    }.singleOrPatchException("$PATCH: the threads $signature reads off $answer")
    val list = (body[read] as TwoRegisterInstruction).registerA
    val asked = body.getOrNull(read + 1)
    if (asked == null || asked.getReference<MethodReference>()?.toString() != "$LIST->isEmpty()Z" ||
        asked.handedRegisters() != listOf(list)
    ) {
        throw PatchException("$PATCH: $signature doesn't ask whether the fetched suggested threads are empty right after reading them")
    }
    val kept = body.indices.any { at ->
        val call = body[at].getReference<MethodReference>()
        at > read + 1 && call != null && call.name == "<init>" && LIST in call.parameterTypes.map(CharSequence::toString) &&
            list in body[at].handedRegisters()
    }
    if (!kept) throw PatchException("$PATCH: $signature never hands the fetched suggested threads to a constructor taking a List")
    // The hook goes in front of the instruction after the read. A branch or handler landing there
    // would skip it and hand Threads the threads untouched, so that build is refused.
    val flow = ControlFlow.of(method)
    val entered = flow.normal.indices.any { from ->
        (from != read && read + 1 in flow.normal[from]) || read + 1 in flow.exceptional[from]
    }
    if (entered) throw PatchException("$PATCH: a branch in $signature lands right after the fetched suggested threads")
    return RelatedThreadsFetch(method, read, list)
}

/** The registers an invoke passes, in argument order; empty for anything else. */
private fun Instruction.handedRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/**
 * Hands the fetched threads to the extension right after they're read, so with the switch on the
 * collector sees none and clears the cards. Call only with what [relatedThreadsFetch] found.
 */
internal fun hookRelatedThreadsFetch(fetch: RelatedThreadsFetch) {
    fetch.method.addInstructions(
        fetch.read + 1,
        """
            invoke-static/range { v${fetch.list} .. v${fetch.list} }, $RELATED_THREADS_CALL
            move-result-object v${fetch.list}
        """,
    )
}

private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"
