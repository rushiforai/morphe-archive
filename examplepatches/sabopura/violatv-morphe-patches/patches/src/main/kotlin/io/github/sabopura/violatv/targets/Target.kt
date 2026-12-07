package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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

/**
 * The method Twitch always calls on the same object right after [call]: in every Twitch method that
 * calls [call], the next call on [call]'s class taking nothing and returning nothing. Throws unless
 * there is such a caller and all of them agree.
 */
fun BytecodePatchContext.callAfter(call: MethodReference): MethodReference {
    val same = { r: MethodReference? ->
        r != null && r.definingClass == call.definingClass && r.name == call.name && r.parameterTypes.isEmpty() && r.returnType == call.returnType
    }
    val callers = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.implementation?.instructions?.any { same((it as? ReferenceInstruction)?.reference as? MethodReference) } == true
    })
    val next = callers.matchAllOrNull().orEmpty().flatMap { match ->
        val instructions = match.originalMethod.implementation!!.instructions.toList()
        instructions.indices.filter { same((instructions[it] as? ReferenceInstruction)?.reference as? MethodReference) }.map { at ->
            instructions.drop(at + 1).asSequence()
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull { it.definingClass == call.definingClass && it.parameterTypes.isEmpty() && it.returnType == "V" }
        }
    }
    val found = next.map { it?.let { r -> "${r.definingClass}->${r.name}()V" } }.distinct()
    if (found.size != 1 || found.single() == null) throw PatchException("no single call after ${call.name}: $found")
    return next.first()!!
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
