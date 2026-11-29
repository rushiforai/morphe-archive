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

/** A place a feature is about to change: a method, and for ReplaceCalls the call it replaces there. */
internal data class Claim(val place: String, val of: String? = null)

/** Two changes to one place collide unless both replace calls, each a different call. */
private fun collide(a: Claim, b: Claim) = a.place == b.place && (a.of == null || b.of == null || a.of == b.of)

/**
 * The record of one patching run: what each feature injected, and which features were left out
 * and why. The core patch resets it first and writes it into the extension last.
 *
 * A method takes at most one hook in the whole bundle. Two features that need the same place share
 * one hook and the extension dispatches to them, so hooks never shift each other's indexes and
 * the app pays for one call instead of several. The one exception: hooks that each replace a different
 * call (ReplaceCalls) may share a method, since a replaced call takes the original's place and size,
 * shifts nothing and adds no call, and each feature's extension makes the original call while off.
 */
object Ledger {
    private val injections = mutableListOf<Injection>()
    private val skipped = linkedMapOf<String, String>()

    fun reset() {
        injections.clear()
        skipped.clear()
    }

    val recorded: List<Injection> get() = injections.toList()
    val skippedFeatures: Map<String, String> get() = skipped.toMap()

    internal fun claim(feature: String, claims: List<Claim>) {
        claims.forEachIndexed { i, claim ->
            if (claims.drop(i + 1).any { collide(claim, it) }) {
                throw PatchException("$feature hooks ${claim.place} more than once; give the method one hook and dispatch in the extension")
            }
        }
        for (claim in claims) {
            injections.firstOrNull { collide(claim, Claim(it.place, it.of)) }?.let {
                throw PatchException("$feature hooks ${claim.place}, which ${it.feature} already hooks; share one hook")
            }
        }
    }

    internal fun record(injection: Injection) {
        injections += injection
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

/** The places one feature hooks, collected before anything is injected. */
class Plan internal constructor() {
    internal val steps = mutableListOf<Pair<MutableMethod, Hook>>()
    internal val bridges = mutableListOf<Pair<Ext, String>>()
    internal val implementations = mutableListOf<Pair<String, String>>()
    internal var startsWithApp = false
    internal val sharedHooks = mutableListOf<String>()

    fun hook(method: MutableMethod, hook: Hook) {
        steps += method to hook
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
 * Applies [feature] all or nothing. [plan] finds every place first; a fingerprint that does not
 * match exactly one place, or any other failure while finding, throws there, and then nothing of the
 * feature is injected: [Mismatch.SKIP]
 * records why and patching goes on, [Mismatch.FAIL] stops patching. Errors while injecting are bugs
 * in ViolaTV and always stop patching.
 */
fun Host.applyFeature(feature: Feature, plan: Plan.() -> Unit) {
    val planned = Plan()
    try {
        planned.plan()
    } catch (e: Exception) {
        // Planning only reads the app, so any failure here (a fingerprint that misses, or a newer
        // Twitch whose code is shaped differently) can leave the feature out without harm.
        if (feature.onMismatch == Mismatch.FAIL) throw e
        Ledger.skip(feature.id, e.message ?: e.toString())
        return
    }
    // Everything is checked before anything changes, so a refused step leaves the app as it was.
    planned.bridges.forEach { (stub, target) -> checkBridge(stub, target) }
    planned.implementations.forEach { (type, iface) -> checkImplements(type, iface) }
    Ledger.claim(
        feature.id,
        planned.steps.map { (method, hook) -> Claim(method.describe(), (hook as? Hook.ReplaceCalls)?.target) } +
            planned.bridges.map { Claim("${it.first.owner}->${it.first.name}") },
    )
    for ((type, iface) in planned.implementations) {
        implement(type, iface)
        Ledger.record(Injection(feature.id, "Implements", "$type $iface"))
    }
    for ((stub, target) in planned.bridges) {
        fillBridge(stub, target)
        Ledger.record(Injection(feature.id, "Bridge", "${stub.owner}->${stub.name} calls $target"))
    }
    if (planned.startsWithApp) Ledger.record(Injection(feature.id, "StartsWithApp", "TwitchApplication.onCreate"))
    planned.sharedHooks.forEach { Ledger.record(Injection(feature.id, "UsesSharedHooks", it)) }
    for ((method, hook) in planned.steps) {
        val described = method.describe()
        inject(method, hook)
        Ledger.record(Injection(feature.id, hook::class.simpleName!!, described, (hook as? Hook.ReplaceCalls)?.target))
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
