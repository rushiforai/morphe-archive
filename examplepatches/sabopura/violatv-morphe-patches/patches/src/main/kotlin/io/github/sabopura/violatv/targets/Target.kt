package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.sabopura.violatv.hooks.Ledger

/**
 * A place in Twitch that a feature hooks. Its fingerprint must match exactly one method: none means
 * the app changed, two or more means the fingerprint is too loose, and either way hooking would be
 * a guess. gates/fpscan measures every target on past Twitch versions to pick fingerprints that last.
 */
class Target(val id: String, val fingerprint: Fingerprint)

/**
 * A place found from a target rather than by a fingerprint of its own, such as the lambda that queues the events
 * a target's class makes. [count] says how many places the search finds here (1 is the one the patch wants), by the
 * same search the patch uses, so fpscan measures it with the targets.
 */
class Search(val id: String, val count: BytecodePatchContext.() -> Int)

/**
 * ViolaTV's own classes are merged into the app before any patch runs, and the code that handles a
 * place often holds the same strings the place does (B3's extension names both headers its target
 * sets). A target therefore never matches inside ViolaTV.
 */
internal fun inTwitch(definingClass: String) = !definingClass.startsWith("Lio/github/sabopura/violatv/")

private fun BytecodePatchContext.matches(target: Target): List<Match> {
    target.fingerprint.clearMatch()
    return target.fingerprint.matchAllOrNull().orEmpty().filter { inTwitch(it.originalMethod.definingClass) }
}

/**
 * The one method [target] matches. Throws a [PatchException] otherwise, which leaves the feature
 * out (or stops patching) through the registry's mismatch rule.
 */
fun BytecodePatchContext.find(target: Target): Match {
    Ledger.looksFor(target.id)
    val matches = matches(target)
    if (matches.size != 1) {
        val where = matches.take(3).joinToString { "${it.originalMethod.definingClass}->${it.originalMethod.name}" }
        throw PatchException("${target.id} matched ${matches.size} methods${if (where.isEmpty()) "" else ": $where"}")
    }
    return matches.single()
}

/** How many methods [target] matches here. Used by fpscan; patches use [find]. */
fun BytecodePatchContext.count(target: Target): Int = matches(target).size.also { target.fingerprint.clearMatch() }

/** Resolve the continuation separately for every routing site. Looking past a return can pick up
 * a second call to route in the next arm of the same callback. */
fun BytecodePatchContext.afterRouting(route: MethodReference): MethodReference? {
    val callers = Fingerprint(custom = { method, _ -> callsRoute(method, route) })
    return routingContinuation(route, callers.matchAllOrNull().orEmpty().map {
        it.originalMethod.implementation!!.instructions.toList()
    })
}

internal fun callsRoute(method: Method, route: MethodReference): Boolean =
    inTwitch(method.definingClass) && method.implementation?.instructions?.any {
        (it as? ReferenceInstruction)?.reference == route
    } == true

internal fun routingContinuation(route: MethodReference, callers: List<List<Instruction>>): MethodReference? {
    val sites = callers.flatMap { code ->
        code.indices.filter { (code[it] as? ReferenceInstruction)?.reference == route }.map { at ->
            val call = code[at] as? FiveRegisterInstruction
            val next = code.getOrNull(at + 1) as? FiveRegisterInstruction
            val target = (next as? ReferenceInstruction)?.reference as? MethodReference
            if (call?.opcode != Opcode.INVOKE_VIRTUAL || next?.opcode != Opcode.INVOKE_VIRTUAL ||
                call.registerC != next.registerC || target == null || target.definingClass != route.definingClass ||
                target.parameterTypes.isNotEmpty() || target == route
            ) throw PatchException("unexpected call after routing")
            when {
                target.returnType == "V" -> target
                // 30.3–32.1: both callbacks record page_loaded_landing inline, then return.
                // Leave that bookkeeping in Twitch's callback. Only routing needs a fallback.
                target.returnType.startsWith("L") && code.asSequence().drop(at + 1).take(11).map { it.opcode }.toList() == listOf(
                    Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IGET_OBJECT, Opcode.SGET_OBJECT,
                    Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL, Opcode.IPUT_BOOLEAN,
                    Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_OBJECT,
                ) && code.any { (it as? ReferenceInstruction)?.reference.toString() == "page_loaded_landing" } -> null
                else -> throw PatchException("unknown routing continuation")
            }
        }
    }.distinct()
    if (sites.size != 1) throw PatchException("no single routing continuation: $sites")
    return sites.single()
}

/** The patchable method [reference] names. */
fun BytecodePatchContext.mutableMethod(reference: MethodReference): MutableMethod =
    mutableClassDefBy(reference.definingClass).methods.singleOrNull {
        it.name == reference.name && it.parameterTypes.map(CharSequence::toString) == reference.parameterTypes.map(CharSequence::toString) &&
            it.returnType == reference.returnType
    } ?: throw PatchException("${reference.definingClass}->${reference.name} is not one method")

/**
 * The one method of [owner] or its superclasses (within Twitch) that takes nothing and returns
 * [returns], such as the store method that hands out its SharedPreferences.
 */
fun BytecodePatchContext.onlyMethodReturning(owner: String, returns: String): MethodReference {
    var type: String? = owner
    while (type != null && inTwitch(type)) {
        val def = classDefByOrNull(type) ?: break
        val found = def.methods.filter { it.returnType == returns && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (found.size > 1) throw PatchException("$type has ${found.size} methods returning $returns")
        if (found.size == 1) return found.single()
        type = def.superclass
    }
    throw PatchException("$owner has no method returning $returns")
}

/**
 * The method of the class whose constructor calls [read] that takes one String, returns nothing and
 * puts it at the front of a list: how the recent-searches repository adds a search, found from its read.
 */
fun BytecodePatchContext.listAdderOf(read: MethodReference): MutableMethod {
    val calls = { method: com.android.tools.smali.dexlib2.iface.Method ->
        method.implementation?.instructions?.any {
            val r = (it as? ReferenceInstruction)?.reference as? MethodReference
            r != null && r.definingClass == read.definingClass && r.name == read.name && r.returnType == read.returnType
        } == true
    }
    val owners = Fingerprint(name = "<init>", custom = { method, _ -> inTwitch(method.definingClass) && calls(method) })
        .matchAllOrNull().orEmpty().map { it.originalMethod.definingClass }.distinct()
    if (owners.size != 1) throw PatchException("${owners.size} classes read ${read.name} when they are made: $owners")
    val adders = mutableClassDefBy(owners.single()).methods.filter { method ->
        method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && method.returnType == "V" &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.definingClass == "Ljava/util/ArrayList;" && r.name == "add" && r.parameterTypes.size == 2
                } == true
            } == true
    }
    return adders.singleOrNull() ?: throw PatchException("${owners.single()} has ${adders.size} methods adding a String at a place")
}
