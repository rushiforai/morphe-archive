package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** A field read as "owner->name:type". */
fun FieldReference.text() = "$definingClass->$name:$type"

/**
 * How Twitch's history of a channel ([history]) leaves out the people the viewer blocked: it asks a keeper it holds in
 * [keeper] ([ask], String to Z) with the user ID of each message's sender (the message's [info], its [user], their
 * [userId]).
 */
class BlockedQuestion(
    val history: MutableMethod,
    val ask: MethodReference,
    val keeper: FieldReference,
    val info: FieldReference,
    val user: FieldReference,
    val userId: FieldReference,
)

/** The fields of [owner] (any class when null) that [code] reads as a [type]: typed so, or typed Object and cast (R8 merged the class). */
private fun heldFields(code: List<Instruction>, owner: String?, type: String): List<FieldReference> = code.indices.mapNotNull { i ->
    val field = (code[i] as? ReferenceInstruction)?.reference as? FieldReference
    val cast = code.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.CHECK_CAST }?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
    field?.takeIf { code[i].opcode == Opcode.IGET_OBJECT && (owner == null || it.definingClass == owner) && (it.type == type || cast == type) }
}

fun BytecodePatchContext.blockedQuestion(): BlockedQuestion {
    val history = find(chatHistory).method
    val code = history.implementation!!.instructions.toList()
    val asks = code.indices.filter { i ->
        ((code[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        } == true
    }
    val asked = asks.singleOrNull() ?: throw PatchException("the chat's history asks ${asks.size} questions of a user ID")
    val ask = (code[asked] as ReferenceInstruction).reference as MethodReference
    val before = code.subList(0, asked)
    val read = before.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
    val keeper = heldFields(before, history.definingClass, ask.definingClass).lastOrNull() ?: throw PatchException("the chat's history holds no keeper of the blocked")
    val userId = read.lastOrNull() ?: throw PatchException("the chat's history reads no user ID")
    val user = read.lastOrNull { it.type == userId.definingClass } ?: throw PatchException("the chat's history reads no sender")
    val info = read.lastOrNull { it.type == user.definingClass } ?: throw PatchException("the chat's history reads no message's info")
    if (userId.type != "Ljava/lang/String;" || info.definingClass != find(chatConnectionMessage).method.definingClass) {
        throw PatchException("the chat's history reads no sender's ID of a message")
    }
    return BlockedQuestion(history, ask, keeper, info, user, userId)
}

/**
 * Twitch's tests of each live message of a chat, as the [question] of the history asks it: a lambda (Object to Object,
 * which R8 may have merged with others) that casts its argument to the chat connection's message, reads its sender's
 * user ID and asks the keeper of the blocked about it.
 */
fun BytecodePatchContext.liveTests(question: BlockedQuestion): List<Match> {
    val messageType = question.info.definingClass
    val reads = listOf(question.info, question.user, question.userId).map { it.text() }
    return Fingerprint(name = "invoke", returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/lang/Object;"), custom = { method, _ ->
        val code = method.implementation?.instructions
        inTwitch(method.definingClass) && code != null &&
            code.any { it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == messageType } &&
            reads.all { field -> code.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.text() == field } } &&
            code.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == question.ask.descriptor() }
    }).matchAllOrNull().orEmpty()
}

/**
 * Where a live message of one part of the screen's chat is told from the same message in another part's: the live
 * [test] of each message (see [liveTests]) belongs to a source of live messages, which it holds in [testSource]; the
 * part's start of its chat ([merge], see [chatHistoryAndLive]) keeps that source in [mergeLive] and the source of its
 * history (the class of [BlockedQuestion.history]) in [mergeHistory].
 */
class LiveRepeats(
    val test: MutableMethod,
    val testSource: FieldReference,
    val merge: MutableMethod,
    val mergeHistory: FieldReference,
    val mergeLive: FieldReference,
)

fun BytecodePatchContext.liveRepeats(question: BlockedQuestion): LiveRepeats {
    val tests = liveTests(question)
    val test = tests.singleOrNull() ?: throw PatchException("the chat tests live messages in ${tests.size} ways")
    val testType = test.originalMethod.definingClass
    val code = test.originalMethod.implementation!!.instructions.toList()
    // The test asks the keeper its source of live messages holds, and holds that source.
    val sources = heldFields(code, null, question.ask.definingClass).map { it.definingClass }.filter { it != testType }.distinct()
    val source = sources.singleOrNull() ?: throw PatchException("the chat's test of live messages asks the keeper of ${sources.size} sources")
    val testSource = heldFields(code, testType, source).distinctBy { it.name }.singleOrNull()
        ?: throw PatchException("the chat's test of live messages holds no single source")
    // The part's constructor takes both of its sources and keeps each in a field.
    val merge = find(chatHistoryAndLive)
    val mergeType = merge.originalMethod.definingClass
    val historyType = question.history.definingClass
    val makers = classDefBy(mergeType).methods.filter { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString).let { types -> historyType in types && source in types } }
    val maker = makers.singleOrNull() ?: throw PatchException("${makers.size} constructors of the chat's start of a part take its sources")
    val kept = keptParameters(maker)
    val held = { type: String ->
        kept[maker.parameterTypes.map(CharSequence::toString).indexOf(type)] ?: throw PatchException("the chat's start of a part keeps no $type")
    }
    return LiveRepeats(test.method, testSource, merge.method, held(historyType), held(source))
}

/**
 * The field of its own class each parameter of [constructor] is kept in, by its index (absent when it is not kept),
 * followed through the moves of the registers that hold it.
 */
private fun keptParameters(constructor: Method): Map<Int, FieldReference> {
    val implementation = constructor.implementation ?: return emptyMap()
    val sizes = constructor.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val holds = mutableMapOf<Int, Int>()
    var register = implementation.registerCount - sizes.sum()
    sizes.forEachIndexed { index, size -> holds[register] = index; register += size }
    val kept = mutableMapOf<Int, FieldReference>()
    for (instruction in implementation.instructions) {
        val registers = instruction as? TwoRegisterInstruction
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                val from = holds[registers!!.registerB]
                if (from == null) holds.remove(registers.registerA) else holds[registers.registerA] = from
            }
            Opcode.IPUT_OBJECT -> {
                val field = (instruction as ReferenceInstruction).reference as FieldReference
                val index = holds[registers!!.registerA]
                if (index != null && field.definingClass == constructor.definingClass) kept.putIfAbsent(index, field)
            }
            else -> if (instruction.opcode.setsRegister()) (instruction as? OneRegisterInstruction)?.let { holds.remove(it.registerA) }
        }
    }
    return kept
}

/** The live tests [liveRepeats] chooses from, when it finds the rest too (0 otherwise): what fpscan reports. */
val liveRepeatsSearch = Search("chat.live_repeats") {
    val question = blockedQuestion()
    liveTests(question).size.also { if (it == 1) liveRepeats(question) }
}
