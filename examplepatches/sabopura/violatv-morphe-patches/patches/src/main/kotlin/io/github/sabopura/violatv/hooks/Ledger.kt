package io.github.sabopura.violatv.hooks

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import io.github.sabopura.violatv.registry.Feature
import io.github.sabopura.violatv.registry.Mismatch

/**
 * One change as the ledger records it: a hook ([kind] is the hook's shape, [place] the method, and for
 * ReplaceCalls [of] the call it replaces) or a manifest edit ([kind] is "Manifest", [place] says which
 * value changed and how).
 */
data class Injection(val feature: String, val kind: String, val place: String, val of: String? = null)

/**
 * A place a feature is about to change: a method, and for ReplaceCalls the call it replaces there; [moves] when the hook
 * adds instructions to the method, [counts] when it finds its place by an instruction's index.
 */
internal data class Claim(val place: String, val of: String? = null, val moves: Boolean = false, val counts: Boolean = false)

internal fun Claim(place: String, hook: Hook): Claim = when (hook) {
    is Hook.ReplaceCalls -> Claim(place, hook.target, moves = hook.withThis, counts = hook.at != null)
    is Hook.ReplaceResult -> Claim(place, moves = true, counts = true)
    else -> Claim(place, moves = true)
}

/**
 * Two changes to one place collide unless both replace calls, each a different call, and neither adds instructions
 * while the other counts them: an index counted in the method as it was found would then point elsewhere, whichever
 * hook goes in first (Q11b-2).
 */
private fun collide(a: Claim, b: Claim) = a.place == b.place &&
    (a.of == null || b.of == null || a.of == b.of || (a.moves && b.counts) || (b.moves && a.counts))

/**
 * The record of one patching run: what each feature injected, and which features were left out
 * and why. The core patch resets it first and writes it into the extension last.
 *
 * A method takes at most one hook in the whole bundle. Two features that need the same place share
 * one hook and the extension dispatches to them, so hooks never shift each other's indexes and
 * the app pays for one call instead of several. The one exception: hooks that each replace a different
 * call (ReplaceCalls) may share a method, since a replaced call takes the original's place and size,
 * adds no call, and each feature's extension makes the original call while off. One that hands the method's
 * own receiver too ([Hook.ReplaceCalls.withThis]) adds moves before each call, so it shares no method with one
 * that finds its call by index ([Hook.ReplaceCalls.at]).
 */
object Ledger {
    /** Where [targetsFound] lists the targets a patch looked for outside every feature and shared part. */
    const val OUTSIDE = "(outside any feature)"

    private val injections = mutableListOf<Injection>()

    /** The places hooked so far and the features that hold them, as [claim] compares them. */
    private val held = mutableListOf<Pair<String, Claim>>()
    private val skipped = linkedMapOf<String, String>()
    private val found = linkedMapOf<String, MutableSet<String>>()

    /** The targets the feature (or shared part) being planned has looked for; null between features. */
    private var finding: MutableSet<String>? = null

    fun reset() {
        injections.clear()
        held.clear()
        skipped.clear()
        found.clear()
        finding = null
    }

    val recorded: List<Injection> get() = injections.toList()
    val skippedFeatures: Map<String, String> get() = skipped.toMap()

    /**
     * The targets each feature looked for while it was planned, whether it went in or not, including those of the
     * shared parts it used; [OUTSIDE] holds any a patch looked for outside a feature, which a missing target would turn
     * into a failure of the whole patch. Gate T2 (gates/targets.py) reads it: a released feature takes no new target.
     */
    val targetsFound: Map<String, Set<String>> get() = found.mapValues { it.value.toSet() }

    /** Notes that [target] (a target's id) is looked for now. */
    fun looksFor(target: String) {
        (finding ?: found.getOrPut(OUTSIDE) { linkedSetOf() }).add(target)
    }

    /**
     * Runs [plan] noting the targets it looks for into [into], and returns what it returned. They count for the plan
     * around it too, unless [apart] (a part its feature works without).
     */
    internal fun <T> findingInto(into: MutableSet<String>, apart: Boolean = false, plan: () -> T): T {
        val outer = finding
        finding = into
        try {
            return plan()
        } finally {
            finding = outer
            if (!apart) outer?.addAll(into)
        }
    }

    internal fun featureFinds(feature: String): MutableSet<String> = found.getOrPut(feature) { linkedSetOf() }

    /** Refuses [claims] when two of them, or one and a recorded injection, collide. Checks them all and records nothing. */
    internal fun claim(feature: String, claims: List<Claim>) {
        claims.forEachIndexed { i, claim ->
            if (claims.drop(i + 1).any { collide(claim, it) }) {
                throw PatchException("$feature hooks ${claim.place} more than once; give the method one hook and dispatch in the extension")
            }
        }
        for (claim in claims) {
            held.firstOrNull { collide(claim, it.second) }?.let {
                throw PatchException("$feature hooks ${claim.place}, which ${it.first} already hooks; share one hook")
            }
        }
    }

    internal fun record(injection: Injection) {
        injections += injection
    }

    /** Records that [feature] hooked [claim]'s place. */
    internal fun hold(feature: String, claim: Claim) {
        held += feature to claim
    }

    /** Records that [feature] was left out and why. Public for the gates' coverage build, which leaves one out on purpose. */
    fun skip(feature: String, reason: String) {
        skipped[feature] = reason
    }

    /** `{"twitch":"<version>","applied":{"<feature>":["<kind> <place>",…]},"skipped":{"<feature>":"<reason>"}}` */
    fun json(twitchVersion: String): String {
        val applied = injections.groupBy { it.feature }.entries.joinToString(",") { (feature, list) ->
            jsonString(feature) + ":[" + list.joinToString(",") { jsonString("${it.kind} ${it.place}" + (it.of?.let { of -> " of $of" } ?: "")) } + "]"
        }
        val left = skipped.entries.joinToString(",") { (feature, reason) -> jsonString(feature) + ":" + jsonString(reason) }
        return "{\"twitch\":${jsonString(twitchVersion)},\"applied\":{$applied},\"skipped\":{$left}}"
    }
}

/**
 * The places one feature hooks, collected before anything is injected. [declared] are the keys of the parts the registry
 * names for the feature (Feature.parts), which the health list shows by name.
 */
class Plan internal constructor(internal val feature: String, private val declared: Set<String> = emptySet(), private val isPart: Boolean = false) {
    internal val steps = mutableListOf<Pair<MutableMethod, Hook>>()
    internal val bridges = mutableListOf<Pair<Ext, String>>()
    internal val implementations = mutableListOf<Pair<String, String>>()
    internal var startsWithApp = false
    internal val sharedHooks = mutableListOf<String>()
    internal val resources = mutableListOf<String>()
    internal val parts = mutableListOf<Plan>()
    /** The parts that could not be planned, each with why; the ledger notes them once the feature itself goes in. */
    internal val partsOut = mutableListOf<Pair<String, String>>()

    fun hook(method: MutableMethod, hook: Hook) {
        steps += method to hook
    }

    /**
     * Plans a part the feature works without, with its own bridges and hooks. When finding it throws, or one of its
     * bridges or hooks would not go in (checked, and tried on the methods as the feature's hooks leave them), the ledger notes "<feature>.<name>" as left out
     * (the health list and the report show it) and the feature goes in without any of the part. Its targets count for
     * the part, not the feature, so a new one in a released feature's part never leaves the feature out (gate T2).
     */
    fun part(name: String, plan: Plan.() -> Unit) {
        if (isPart) throw PatchException("$feature: a part has no parts")
        // A bug in ViolaTV, not a newer Twitch: it stops patching, so the gates find it.
        if (name !in declared) throw AssertionError("$feature has no part $name in the registry, which names it for the health list")
        val part = Plan("$feature.$name", isPart = true)
        try {
            Ledger.findingInto(Ledger.featureFinds(part.feature), apart = true) { part.plan() }
            parts += part
        } catch (e: Exception) {
            partsOut += part.feature to (e.message ?: e.toString())
        }
    }

    /**
     * Records a change a resource patch made for the feature ([place] says which file and what), so the feature counts as
     * in only when the rest of its plan holds. The change itself is already made; while the feature is out, its view
     * stays hidden (it reads the ledger).
     */
    fun resource(place: String) {
        resources += place
    }

    /** Fills the extension's empty static method [stub] with a call of the app's [target] (see [Host.fillBridge]). */
    fun bridge(stub: Ext, target: String) {
        bridges += stub to target
    }

    /** Makes the extension class [type] implement the app's interface [iface] (see [Host.implement]). */
    fun implement(type: String, iface: String) {
        implementations += type to iface
    }

    /**
     * Records that the feature works from the app's start (the self-repair feature's start hook calls the
     * extension, which looks the feature up in the ledger), so a feature with no hook of its own is applied.
     */
    fun startWithApp() {
        startsWithApp = true
    }

    /**
     * Records that the feature works through the shared hooks of the core feature [owner] (its extension is
     * called from there when the ledger lists it). Refused while [owner] isn't in, so the feature is left out;
     * when the feature works without that part ([optional]), it goes in without it instead.
     */
    fun usesSharedHooks(owner: String, optional: Boolean = false) {
        if (Ledger.recorded.none { it.feature == owner }) {
            if (optional) return
            throw PatchException("$owner, whose hooks this feature works through, is not in")
        }
        sharedHooks += owner
    }
}

fun BytecodePatchContext.applyFeature(feature: Feature, plan: Plan.() -> Unit) = host.applyFeature(feature, plan)

/**
 * A part of Twitch that several features find the same way, found once before any of them hooks it (their hooks may
 * replace the very calls that find it). A part that is missing leaves out only the features that [get] it, and the
 * targets it looked for count as theirs (gate T2). A patch looks for targets only here and in [applyFeature]
 * (gate T1 checks the sources): one missing target then never stops the whole patch.
 */
class Shared<T> internal constructor(private val result: kotlin.Result<T>, private val targets: Set<String>) {
    /** In a feature's plan: the part, or the reason it is missing, thrown so the feature is left out. */
    fun get(): T {
        targets.forEach(Ledger::looksFor)
        return result.getOrThrow()
    }
}

/** Finds a [Shared] part now. Only an [Exception] is kept for the features that use it; an [Error] stops patching. */
fun <T> shared(find: () -> T): Shared<T> {
    val targets = linkedSetOf<String>()
    val result = try {
        kotlin.Result.success(Ledger.findingInto(targets, plan = find))
    } catch (e: Exception) {
        kotlin.Result.failure(e)
    }
    return Shared(result, targets)
}

/**
 * Applies [feature] all or nothing. [plan] finds every place first, then every bridge, interface and
 * place the feature claims is checked, and each hook is tried on a copy of its method ([Trial]); a fingerprint that does
 * not match exactly one place, a bridge the app no longer fits, a place another feature (or this one) already hooks, a
 * method not shaped as its hook needs, or any other failure before injecting throws there, and then nothing of the
 * feature is injected: [Mismatch.SKIP] records why and patching goes on (the features already in stay in),
 * [Mismatch.FAIL] stops patching. What passed goes in as it was tried, so an error while injecting is a bug in ViolaTV
 * and stops patching. On the Twitch version ViolaTV supports, the gates fail when any feature was left out
 * (gates/smoke.py), so a skip never hides a bug there.
 */
fun Host.applyFeature(feature: Feature, plan: Plan.() -> Unit) {
    val planned = Plan(feature.id, feature.parts.map { it.key }.toSet())
    val claims: List<Claim>
    var trial = Trial(this)
    try {
        // Finding and checking only read the app, so any failure here (a fingerprint that misses, a newer
        // Twitch whose code is shaped differently, or two features' places that R8 merged into one method)
        // can leave the feature out without harm: nothing has changed yet.
        Ledger.findingInto(Ledger.featureFinds(feature.id)) { planned.plan() }
        claims = check(planned, emptyList(), trial)
    } catch (e: Exception) {
        if (feature.onMismatch == Mismatch.FAIL) throw e
        Ledger.skip(feature.id, e.message ?: e.toString())
        return
    }
    // A feature left out whole has no part at work to miss: its parts are noted only now that it goes in.
    planned.partsOut.forEach { (part, why) -> Ledger.skip(part, why) }
    // A part is checked against the feature's places and the parts before it, its hooks tried on the methods as those
    // leave them; one that would not go in is left out alone.
    val taken = claims.toMutableList()
    val parts = planned.parts.filter { part ->
        val attempt = Trial(this, after = trial)
        try {
            taken += check(part, taken, attempt)
            trial = attempt
            true
        } catch (e: Exception) {
            Ledger.skip(part.feature, e.message ?: e.toString())
            false
        }
    }
    for (each in listOf(planned) + parts) inject(feature.id, each)
}

/**
 * Checks [planned]'s bridges, interfaces and places (with [taken], those of the same feature already checked), then tries
 * its hooks in [trial]; its claims.
 */
private fun Host.check(planned: Plan, taken: List<Claim>, trial: Trial): List<Claim> {
    planned.bridges.forEach { (stub, target) -> checkBridge(stub, target) }
    planned.implementations.forEach { (type, iface) -> checkImplements(type, iface) }
    val claims = planned.steps.map { (method, hook) -> Claim(method.describe(), hook) } +
        planned.bridges.map { Claim("${it.first.owner}->${it.first.name}") }
    Ledger.claim(planned.feature, taken + claims)
    for ((method, hook) in planned.steps) trial.tryHook(method, hook)
    return claims
}

/**
 * Hooks tried on copies of their methods before anything is injected (QA 1.1.0, Q11c-2). Every check that depends on the
 * shape of Twitch's code (a static method or a constructor where a hook needs this, no return, no call, an anchor that is
 * no move-result, scratch registers past v255, an injected call that would not compile) runs here, by the very code that
 * injects; the app's classes never see the copies. Each method is copied when a hook first tries it: from the trial this
 * one goes on from ([after], a part's from its feature's), or from the method as the features before left it.
 */
private class Trial(private val host: Host, private val after: Trial? = null) : Host by host {
    private val copies = mutableMapOf<String, MutableMethod>()

    /** A hook that needs fresh registers puts a clone in the method's place: here, in the copy's. */
    override fun replaceMethod(original: MutableMethod, replacement: MutableMethod) {
        copies[original.describe()] = replacement
    }

    private fun copyOf(described: String): MutableMethod? = copies[described] ?: after?.copyOf(described)

    fun tryHook(method: MutableMethod, hook: Hook) {
        val described = method.describe()
        val copy = copies[described] ?: MutableMethod(after?.copyOf(described) ?: host.current(method))
        copies[described] = inject(copy, hook)
    }
}

/** [method] as the hooks before left it: one that needed fresh registers put a clone in its place. */
private fun Host.current(method: MutableMethod): MutableMethod {
    val described = method.describe()
    return mutableClass(method.definingClass).methods.firstOrNull { it.describe() == described } ?: method
}

/** Makes [planned]'s changes, recorded under [feature] (a part's are its feature's). */
private fun Host.inject(feature: String, planned: Plan) {
    for ((type, iface) in planned.implementations) {
        implement(type, iface)
        Ledger.record(Injection(feature, "Implements", "$type $iface"))
    }
    for ((stub, target) in planned.bridges) {
        fillBridge(stub, target)
        Ledger.record(Injection(feature, "Bridge", "${stub.owner}->${stub.name} calls $target"))
    }
    if (planned.startsWithApp) Ledger.record(Injection(feature, "StartsWithApp", "TwitchApplication.onCreate"))
    planned.sharedHooks.forEach { Ledger.record(Injection(feature, "UsesSharedHooks", it)) }
    planned.resources.forEach { Ledger.record(Injection(feature, "Resource", it)) }
    for ((method, hook) in planned.steps) {
        val described = method.describe()
        // A later hook of the same method (this feature's, or one found before that) goes into the clone an earlier one
        // put in its place.
        inject(current(method), hook)
        Ledger.record(Injection(feature, hook::class.simpleName!!, described, (hook as? Hook.ReplaceCalls)?.target))
        Ledger.hold(feature, Claim(described, hook))
    }
}

private fun jsonString(value: String): String = buildString {
    append('"')
    for (c in value) {
        when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c < ' ' -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
    }
    append('"')
}
