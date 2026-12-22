package arpit.morphe.patches.tovo.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import arpit.morphe.patches.tovo.shared.COMPATIBILITY_TOVO
import arpit.morphe.util.addInstructionsAtLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Unlocks Tovo Pro.
 *
 * Tovo gates Pro in two places, so the patch closes both:
 *
 * 1. The app's own predicate, `SubscriptionStatus.isActive()` on the value Superwall publishes —
 *    every paywall check, Pro badge and locked garage/tracking surface calls it. Rewritten to
 *    `true`, so those screens behave like a subscribed account.
 * 2. Its paywall helper, the single `Superwall.register` call site. There the app passes a
 *    `feature` lambda and lets the SDK decide, and the SDK decides from the entitlement set, which
 *    stays empty on a patched build — the paywall would open anyway. The helper is rewritten to
 *    invoke that lambda immediately, so `keep_look_pro`, `add_car`, `map_look`, `drive_history`
 *    and `pro_badge` unlock without the SDK being consulted.
 *
 * 3. The app's own server-issued entitlement flag (`pro.serverForever` / `pro.serverUntil`). This
 *    is the one that actually decides the UI: the app-level predicate `pz4.g()` is
 *    `c81.a() || t46.b()`, where `c81.a()` reads a lazy `Boolean` nothing ever writes. The getter
 *    is forced to `true` and the sync writer is forced to store `true`, so the `MutableStateFlow`
 *    the Compose screens collect also emits subscribed on the next sync.
 *
 * Play Billing is not touched: no purchase is faked, restore-purchases stays truthful, and the
 * account still shows the real (empty) subscription.
 *
 * Everything Tovo serves only to paying accounts from its backend (cloud drive storage, Pro
 * content downloaded from the catalog, account-scoped limits) still requires a real subscription.
 */
@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Tovo Pro surfaces computed on the device (paywall bypass, Pro badge, " +
        "garage and tracking features gated behind the subscription) by reporting the Superwall " +
        "subscription as active and running the app's paywall callbacks immediately. The six " +
        "Statistiche dashboards are filled from the drives Tovo already recorded on the device. " +
        "Features Tovo serves only to subscribed accounts from its backend can still stay locked.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TOVO)

    dependsOn(sharedExtensionPatch("tovo"))

    execute {
        // `const/4 p0, 0x1` reuses the receiver register, so the method keeps its `.locals 0`
        // register count: the whole two-instruction body is replaced, nothing is added.
        SubscriptionStatusIsActiveFingerprint.method.replaceInstructions(
            0,
            """
                const/4 p0, 0x1
                return p0
            """.trimIndent(),
        )

        val paywallHelper = PaywallHelperFingerprint.method
        val parameters = paywallHelper.parameterTypes
        if (parameters.size != 3) {
            throw PatchException(
                "paywall helper has ${parameters.size} parameters; expected (placement, params, feature)",
            )
        }
        val callback = parameters[2]
        if (!callback.startsWith("L") || !callback.endsWith(";")) {
            throw PatchException("paywall helper's third parameter is not a class reference: $callback")
        }

        // The feature lambda is the third (and last) argument of the static helper, so `p2`.
        paywallHelper.addInstructionsAtLabel(
            0,
            """
                invoke-interface {p2}, $callback->invoke()Ljava/lang/Object;
                return-void
            """.trimIndent(),
        )

        // `const/4 v0, 0x1` reuses a declared local, so `.locals 5` stays valid.
        ServerProFlagFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // The writer's first parameter is the boolean the backend sent; overriding it at entry
        // keeps the rest of the body (prefs write, flow emission, timers) intact.
        ServerProSyncFingerprint.method.addInstructionsAtLabel(0, "const/4 p0, 0x1")

        // Statistiche: the backend answers a free account with a `locked` list naming all six
        // dashboards and `null` for every field they draw, so the cards have nothing to render.
        // Replacing the cached JSON as it comes back from `SharedPreferences` makes the app
        // deserialize the seeded payload instead — the screens then read it like any other stats.
        val statsLoader = StatsCacheLoadFingerprint.method
        val instructions = statsLoader.implementation
            ?.instructions
            ?.toList()
            ?: throw PatchException("stats cache loader has no body to patch")
        val cachedJson = instructions.indices.firstOrNull { index ->
            val read = instructions[index]
            val call = instructions.getOrNull(index - 1)
            read.opcode == Opcode.MOVE_RESULT_OBJECT &&
                call?.opcode == Opcode.INVOKE_INTERFACE &&
                (call as ReferenceInstruction).reference
                    .toString()
                    .contains("SharedPreferences;->getString")
        } ?: throw PatchException("stats cache loader no longer reads a JSON string from prefs")

        // The loop keeps the period in `v1` (passed to `j17.f` right above) and the loaded JSON in
        // the move-result register; `j17.g` is the Context the method stored a few instructions in.
        val jsonRegister = (instructions[cachedJson] as OneRegisterInstruction).registerA
        val contextRegister = if (jsonRegister == 4) 5 else 4
        statsLoader.addInstructions(
            cachedJson + 1,
            """
                sget-object v$contextRegister, Lj17;->g:Landroid/content/Context;
                invoke-static {v$contextRegister, v1, v$jsonRegister}, Larpit/morphe/extension/tovo/DriveStats;->json(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$jsonRegister
            """.trimIndent(),
        )

        // The card layout decides between the locked and the unlocked variant from this boolean,
        // which the screen fills from the account's Pro state; clearing it keeps the cards visible
        // even while the payload is still the free-account one.
        // Only low registers encode in the 35c invoke form, so the argument is copied into `v0`
        // first; the body overwrites `v0` right after.
        // The backend refresh publishes its payload into the same state the cards read. Instead of
        // letting it overwrite the device-computed entry, the write merges both: the dashboards keep
        // whatever the server knows and gain what only the phone recorded.
        val merge = StatsNetworkMergeFingerprint.method
        val mergeInstructions = merge.implementation?.instructions?.toList()
            ?: throw PatchException("stats refresh has no body to patch")
        val mergeIndex = mergeInstructions.indices.firstOrNull { index ->
            val instruction = mergeInstructions[index]
            instruction.opcode == Opcode.INVOKE_STATIC &&
                (instruction as ReferenceInstruction).reference
                    .toString()
                    .contains("Leg4;->e0(Ljava/util/Map;Log5;)Ljava/util/Map;")
        } ?: throw PatchException("stats refresh no longer merges a single entry into the state")
        merge.replaceInstructions(
            mergeIndex,
            "invoke-static {v2, v3}, Larpit/morphe/extension/tovo/DriveStats;->merge(Ljava/util/Map;Ljava/lang/Object;)Ljava/util/Map;",
        )

        // `pz.emit` clears the stats state and drops the cached JSON on every emission, wiping the
        // seeded payload moments after startup. Neutralising that write keeps the computed entry.
        val reset = StatsStateResetFingerprint.method
        val resetInstructions = reset.implementation?.instructions?.toList()
            ?: throw PatchException("stats state collector has no body to patch")
        val resetIndex = resetInstructions.indices.firstOrNull { index ->
            val instruction = resetInstructions[index]
            val target = (resetInstructions.getOrNull(index - 1) as? ReferenceInstruction)
                ?.reference
                ?.toString()
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as ReferenceInstruction).reference
                    .toString()
                    .contains("Lhh5;->setValue(Ljava/lang/Object;)V") &&
                target?.contains("Lj17;->b:Lhh5;") == true
        } ?: throw PatchException("stats state collector no longer clears the state")
        reset.replaceInstructions(resetIndex, "nop")

        // The accessor keeps the stored payload only when its `from` matches the first day of the
        // requested period, and replaces it with an all-zero copy otherwise. The stored entry is
        // already period-shaped, so the comparison always passes.
        val forPeriod = StatsForPeriodFingerprint.method
        val periodInstructions = forPeriod.implementation?.instructions?.toList()
            ?: throw PatchException("stats accessor has no body to patch")
        val resultIndex = periodInstructions.indices.firstOrNull { index ->
            val instruction = periodInstructions[index]
            instruction.opcode == Opcode.MOVE_RESULT &&
                (periodInstructions.getOrNull(index - 1) as? ReferenceInstruction)
                    ?.reference
                    ?.toString()
                    ?.contains("Lj17;->e(Lcom/worldexia/convoy/main/ServerStats;Lq17;)Z") == true
        } ?: throw PatchException("stats accessor no longer compares the payload against the period")
        val resultRegister = (periodInstructions[resultIndex] as OneRegisterInstruction).registerA
        forPeriod.replaceInstructions(resultIndex, "const/4 v$resultRegister, 0x1")

    }
}
