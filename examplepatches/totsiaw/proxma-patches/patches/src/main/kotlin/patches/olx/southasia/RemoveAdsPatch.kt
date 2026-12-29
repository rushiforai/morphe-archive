package patches.olx.southasia

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/*
 * OLX India — ad removal.
 *
 * Nothing from `patches/olx/RemoveAdsPatch.kt` transfers: its anchors (`Lu57;->a()`, `Lh5b;->c(List)`,
 * `Ly84;-><init>`, `Ldf6;-><init>(Lif8;)`, `Lbe;->e`, `Liqe;->y()/w()`) are OdexGuard-style names
 * from the 18.8.0 build of a different codebase.
 *
 * STRATEGY: starve the SDK at a single point — the in-house Baxter SDK's own enable predicate, not
 * the Slot/AdvertisingConfig data classes. Both are "one seam, every provider cut at once"; the
 * predicate is strictly better (evidence below).
 *
 * The predicate's name moves with every release, so it is found by shape and role, not by name:
 *
 *   20.07.001  Lcom/naspers/advertising/baxterandroid/f;->d()Z
 *       sget-boolean v0, f;->a:Z     if-eqz v0, :cond_0
 *       sget-boolean v0, f;->b:Z     if-eqz v0, :cond_0      (b is a final `true`)
 *       const/4 v0, 0x1   return v0   :cond_0   const/4 v0, 0x0   return v0
 *
 *   20.12.005  Lda1;->d()Z   (R8 now repackages the SDK holder to the top level and folded `b`)
 *       sget-boolean v0, da1;->a:Z   if-eqz v0, :cond_6
 *       const/4 v0, 0x1   return v0   :cond_6   const/4 v0, 0x0   return v0
 *
 * i.e. "Baxter is initialized (a) [AND enabled (b)]". `a` is written true in exactly one place, the
 * AdvertisingConfig fetch coroutine, on a non-failure `Result` (20.12.005: `aa1.smali:1920`, right
 * before it stores the config into the holder's static `AdvertisingConfig` field). The ad manager's
 * feed-load path reads it and, when false, emits "Baxter not Initialized" (20.12.005:
 * `ib1;->h(BaxterAdView, ...)`, `if-eqz` to `:cond_a2`).
 *
 * Forcing it false is **not** an invented state: it is the state the SDK is in on every cold start
 * before the config resolves, so every call site already has an authored, exercised false branch
 * that does NOT load an ad. In 20.12.005 there are 18 call sites of `da1;->d()Z`: the ad manager
 * `ib1` (6: interstitial settings `e()`, `f()`, feed-load `h()`, full-page `i()`, `k()` x2),
 * `BaxterAdView` (2), the holder's own `b(String)` (ad intervals), `c()` (adpv swipe), `e()` (event
 * interstitial) and `f()` (interstitial) gates, and `ek3`, `hs`, `rw7`, `zug` (3).
 *
 * R8 also left seven direct `sget-boolean da1;->a:Z` reads outside `d()` (`aa1` x2, `c3f`, `ez6` x2,
 * `x08`, `y08`). Every one is a dead read whose register is overwritten by the next instruction —
 * a class-initialisation side effect kept from an inlined `Baxter.INSTANCE` access, not a gate —
 * so `d()` is still the only live reader of the flag.
 *
 * Why this beats the literal "starve the Slot" construction:
 *   - `Slot` is a Kotlin data class over 8 provider slot-setting types; emptying or nulling it
 *     hands each provider a null it may dereference → NPE risk.
 *   - `AdvertisingConfig;->getEnabled()` covers one path of one entry point — it does not reach
 *     interstitials, the full-page path, the swipe path or the view measurement.
 *   - `d()` covers all of them at once, and mutates no data: the config object stays populated and
 *     non-null, so the direct readers of the static `AdvertisingConfig` keep working.
 *
 * Residual (stated, not hidden): the feed-load path emits the local tracking events
 * `ad_requested` / `ad_failed` on the disabled path. Those are local analytics callbacks — no
 * ad-network call is made — but they do still fire. And `b(String)` falls back to its default
 * intervals `[2, 8, 8]` when `d()` is false (the same list it returns when the config is missing),
 * so the feed still reserves ad positions; each one takes the "not initialized" path instead of
 * loading. Whether that row collapses to zero height is not verified on a device.
 */

private const val ADVERTISING_CONFIG =
    "Lcom/naspers/advertising/baxterandroid/data/entities/AdvertisingConfig;"

/**
 * The Baxter SDK holder: the class that keeps the fetched `AdvertisingConfig` in a static field of
 * its own. Exactly one such class exists in both 20.07.001 (`baxterandroid/f;->d`) and 20.12.005
 * (`da1;->c`).
 */
private fun ClassDef.isBaxterHolder() = fields.any { field ->
    AccessFlags.STATIC.isSet(field.accessFlags) && field.type == ADVERTISING_CONFIG
}

/**
 * The enable predicate: a `static ()Z` whose whole body is reads of the holder's own static boolean
 * flags, `if-eqz` and constant returns. The other `static ()Z` methods on the holder (`c/e/f` in
 * 20.12.005) call `d()` and then read the config object, so they are excluded by the opcode set.
 */
private fun Method.isBaxterEnablePredicate(holder: String): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" || parameterTypes.isNotEmpty()) {
        return false
    }
    val instructions = implementation?.instructions?.toList() ?: return false
    var flagReads = 0
    for (instruction in instructions) {
        when (instruction.opcode) {
            Opcode.SGET_BOOLEAN -> {
                val field = (instruction as ReferenceInstruction).reference as FieldReference
                if (field.definingClass != holder || field.type != "Z") return false
                flagReads++
            }
            Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN -> Unit
            else -> return false
        }
    }
    return flagReads in 1..2
}

@Suppress("unused")
val removeAdsSouthAsiaPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes ads from OLX India by disabling the in-house Baxter ad SDK at its own " +
        "enable predicate. Every ad path — native feed, full-page, interstitial, swipe, adpv and " +
        "the ad view itself — already checks this predicate, so disabling it stops the ad " +
        "requests rather than just hiding the boxes.",
) {
    compatibleWith(COMPATIBILITY_OLX_SOUTHASIA)

    execute {
        val predicates = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            if (classDef.isBaxterHolder()) {
                classDef.methods.filter { it.isBaxterEnablePredicate(classDef.type) }
                    .forEach { predicates += classDef.type to it.name }
            }
        }
        check(predicates.size == 1) {
            "expected exactly one Baxter enable predicate, found $predicates"
        }
        val (holder, name) = predicates.single()

        val predicate = mutableClassDefBy(holder).methods.single { method ->
            method.name == name && method.returnType == "Z" && method.parameterTypes.isEmpty()
        }
        // The body only uses v0 (`.registers 1` on 20.12.005, `.locals 1` on 20.07.001) and takes
        // no parameters, so v0 is the method's own scratch register.
        predicate.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        println(
            "OLX India remove ads: disabled the Baxter enable predicate $holder->$name()Z " +
                "(now returns false); every gated ad path takes its authored " +
                "\"not initialized\" branch",
        )
    }
}
