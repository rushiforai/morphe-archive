package patches.netmonster

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.fieldRef
import patches.common.isConst4
import patches.common.logAlreadyPatched
import patches.common.methodRef
import patches.common.planPatchPass

/*
 * NetMonster premium = an Adapty (server-validated) subscription. The whole app reads premium from a
 * single `StateFlow<Boolean>` on the entitlement repo (`Liagsakvyq;` in 4.0.4). That flow's value is
 * (re)computed on every Adapty profile update by the repo's FlowCollector `emit(...)`: it scans the
 * user's `AdaptyProfile.Subscription`s and sets the boolean to true iff one is active or in grace.
 *
 * 3.4.x approach (overwriting the StateFlow FIELDS at the repo constructor's end) no longer holds on
 * 4.0.x: the collector re-writes the field after construction on the first profile update, reverting it
 * to false. So we patch the STEADY-STATE WRITER instead: force the computed premium boolean to true in
 * `emit()` right before it is boxed (`Boolean.valueOf(Z)`), so premium is always true no matter what the
 * Adapty profile says. This unlocks real-time LTE/NR-NSA location calc, removes ads, and shows Active.
 *
 * Name-agnostic anchoring (obfuscated class/field/StateFlow-type names are NEVER hardcoded — they drift
 * every release): the collector is identified purely by STABLE Adapty API names — the only `emit` method
 * whose body calls BOTH `AdaptyProfile$Subscription.isActive()` and `.isInGracePeriod()`. We then inject
 * `const/4 <reg>, 0x1` on the register feeding the single `Boolean.valueOf(Z)` in that method.
 *
 * Re-patch safety: every injection site is checked for its exact post-patch instructions before being
 * touched again. A patched APK fed through another round logs which anchors were already patched and
 * skips them instead of stacking duplicate const/sget/get-date instructions.
 */
private const val SUBSCRIPTION = "Lcom/adapty/models/AdaptyProfile\$Subscription;"
private const val UNLOCK_PATCH_NAME = "Unlock premium (NetMonster)"
private const val MAPS_KEY_PATCH_NAME = "Google Maps API key (NetMonster)"

/**
 * The settings "NetMonster Premium" card does NOT read the premium boolean patched above. It renders
 * from a nullable expiry DATE: non-null → "Active till <date>", null → the PURCHASE button. That date is
 * derived from the Adapty subscription list, which is empty for anyone who never subscribed — so on a
 * re-signed build of 5.0.x the card can never reach the "active" branch no matter what the boolean says.
 * That is exactly what issue #32 reports (1.18.1, 5.0.1, both patches ticked, card still offers PURCHASE).
 *
 * Anchor: the composable that takes the expiry date as its first parameter and formats it for display
 * (`OffsetDateTime.toInstant()` + `SimpleDateFormat.<init>`). Unique in 5.0.0, 5.0.1 and 5.4.0 (verified
 * 2026-11-29), and needs no obfuscated name. Kept optional (see the execute block) so a build whose card
 * shape differs — e.g. the 4.0.x line, where the card already behaved — is left exactly as it was.
 */
internal val premiumCardFingerprint = Fingerprint(
    returnType = "V",
    custom = { m, _ ->
        m.parameterTypes.firstOrNull() == "Ljava/time/OffsetDateTime;" && run {
            val refs = (m.implementation?.instructions ?: emptyList())
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            refs.any { it.definingClass == "Ljava/time/OffsetDateTime;" && it.name == "toInstant" } &&
                refs.any { it.definingClass == "Ljava/text/SimpleDateFormat;" && it.name == "<init>" }
        }
    },
)

internal val premiumEmitFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    // The FlowCollector that decides premium: the only emit() calling both Adapty subscription checks
    // AND boxing the computed flag exactly once. The "exactly once" half is load-bearing from 5.0.x on:
    // those builds add a second emit() that also reads both Adapty checks (a ~6k-instruction state
    // machine) but boxes the flag TWICE, so the two-Adapty-checks predicate alone is ambiguous and the
    // patcher cannot pick a method. The premium collector boxes once.
    // Since 5.5.0 the collector's emit is the SUSPEND form (adds a Continuation param — its obfuscated
    // class name drifts per release, so only arity 1-or-2 is allowed, never the type); the unique-boxing
    // discriminator keeps both eras unambiguous (verified unique on 5.4.0 AND 5.5.0 disassemblies).
    custom = { m, _ ->
        m.name == "emit" && (m.parameterTypes.size == 1 || m.parameterTypes.size == 2) &&
            m.parameterTypes.firstOrNull() == "Ljava/lang/Object;" && run {
            val refs = (m.implementation?.instructions ?: emptyList())
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            refs.any { it.definingClass == SUBSCRIPTION && it.name == "isActive" } &&
                refs.any { it.definingClass == SUBSCRIPTION && it.name == "isInGracePeriod" } &&
                refs.count {
                    it.definingClass == "Ljava/lang/Boolean;" && it.name == "valueOf" &&
                        it.parameterTypes.firstOrNull() == "Z"
                } == 1
        }
    },
)

/**
 * OPTIONAL insurance for the map. NetMonster's manifest ships a placeholder geo key (`AIzaSy...jFkU`)
 * and the APK contains no other key anywhere; empirically (2026-11-29, 5.4.0/b287, re-signed build) the
 * map renders tiles fine with no valid key at all — this SDK build does not hard-gate rendering on key
 * validity. Historically (5.0.x, proxma issue #32) a cert-locked built-in key died on re-signing and the
 * map rendered blank, so if a future update ever tightens enforcement this option is the fix: supply
 * YOUR OWN key and it gets written into the manifest; leave it empty and the installed manifest is
 * untouched.
 *
 * How to get one (free): Google Cloud Console → enable "Maps SDK for Android" → create an API key.
 * Either leave it unrestricted, or restrict it to application `cz.mroczis.netmonster` + the SHA-1 of the
 * keystore you sign the patched APK with. Then pass it at patch time:
 *   morphe-cli patch … -e "Google Maps API key (NetMonster)" -O maps-api-key=AIza...
 *
 * ⚠️ This MUST stay a named patch. While it was an unnamed private patch the option was only reachable
 * from the CLI: `list-patches --with-options` showed options: [] for the premium patch and Manager had
 * no field to type a key into, so map users had no fix at all (issue #32).
 */
@Suppress("unused")
val netmonsterMapsKeyPatch = patch(
    name = MAPS_KEY_PATCH_NAME,
    description = "Optional: sets your own Google Maps API key in the manifest.",
) {
    compatibleWith(COMPATIBILITY_NETMONSTER)

    val mapsApiKey by stringOption(
        key = "maps-api-key",
        default = null,
        title = "Google Maps API key",
        description = "Your own 'Maps SDK for Android' key (Google Cloud Console). Optional: tested " +
            "builds render the map without a key even when re-signed. Leave empty to leave the " +
            "manifest untouched.",
        required = false,
    )

    finalize {
        val key = mapsApiKey?.takeIf { it.isNotBlank() } ?: return@finalize
        document("AndroidManifest.xml").use { doc ->
            val metas = doc.getElementsByTagName("meta-data")
            var found = false
            for (i in 0 until metas.length) {
                val el = metas.item(i) as Element
                if (el.getAttribute("android:name") == "com.google.android.geo.API_KEY") {
                    found = true
                    if (el.getAttribute("android:value") == key) {
                        logAlreadyPatched(
                            MAPS_KEY_PATCH_NAME,
                            "AndroidManifest.xml com.google.android.geo.API_KEY already equals the supplied key",
                        )
                        return@use
                    }
                    el.setAttribute("android:value", key)
                }
            }
            check(found) { "NetMonster: com.google.android.geo.API_KEY meta-data not found" }
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = UNLOCK_PATCH_NAME,
    description = "Unlocks NetMonster Premium without a subscription.",
) {
    compatibleWith(COMPATIBILITY_NETMONSTER)
    // Optional map-key fix (no-op unless the user supplies -O maps-api-key=… / fills the field in Manager).
    dependsOn(netmonsterMapsKeyPatch)

    execute {
        // (1) emit-force: whenever the Adapty collector runs, force the computed premium flag true.
        val emit = premiumEmitFingerprint.method
        val emitInsns = emit.instructions
        val valueOfIdx = emitInsns.indexOfFirst {
            val r = (it as? ReferenceInstruction)?.reference as? MethodReference
            r != null && r.definingClass == "Ljava/lang/Boolean;" && r.name == "valueOf" &&
                r.parameterTypes.firstOrNull() == "Z"
        }
        check(valueOfIdx >= 0) { "NetMonster: Boolean.valueOf(Z) in premium emit() not found" }
        val reg = (emitInsns[valueOfIdx] as Instruction35c).registerC
        // Post-patch shape: the patch inserted a second `const/4 v$reg, 0x1` directly before valueOf,
        // so an already-patched emit now has two consecutive matching consts (stock has at most the
        // branch's own const, on 5.4/5.5 exactly one).
        val emitConstPatched = valueOfIdx >= 2 &&
            isConst4(emitInsns[valueOfIdx - 1], 1, reg) &&
            isConst4(emitInsns[valueOfIdx - 2], 1, reg)
        val emitConstAnchor = if (emitConstPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK

        // (2) THE effective fix: set the premium StateFlow's VALUE true at the repo constructor's end.
        // emit only runs on an Adapty profile delivery (never on a re-signed / no-account build), so
        // without this the flag stays at its init false and ads/locks stay on. We derive everything from
        // emit's own bytecode so no obfuscated name is hardcoded:
        //   - the MutableStateFlow type = the class of emit's compareAndSet ((Object,Object)Z) call,
        //   - the premium field = the field read in emit whose type is that MSF (its class = the repo),
        //   - setValue = that MSF class's instance (Object)V method (the StateFlow value setter).
        val emitRefs = emitInsns
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        // The StateFlow the collector publishes into. Two shapes exist across versions:
        //   4.0.x — emit updates it through compareAndSet(Object,Object)Z;
        //   5.0.x — emit calls the value setter (Object)V directly (no compareAndSet in emit at all).
        // Either one names the StateFlow type, so try the 4.0.x shape first and fall back to 5.0.x.
        val msfType = emitRefs.firstOrNull {
            it.returnType == "Z" && it.parameterTypes.size == 2 &&
                it.parameterTypes.all { p -> p == "Ljava/lang/Object;" }
        }?.definingClass
            ?: emitRefs.firstOrNull {
                it.returnType == "V" && it.parameterTypes.size == 1 &&
                    it.parameterTypes[0] == "Ljava/lang/Object;"
            }?.definingClass
            ?: error("NetMonster: could not derive the premium StateFlow type from emit()")
        // (1b) 5.5.0+: the collector writes the tri-state premium flow through the VALUE SETTER,
        // including a null path that skips boxing entirely (empty list -> FALSE box, null list -> null).
        // When emit() calls the setter directly, force its argument to TRUE so no path — empty,
        // inactive or null — can ever write a non-premium value. No-op on the CAS-only 5.4.0 shape.
        val setterInsns = emit.instructions
        val setterCallIdx = setterInsns.indexOfFirst { ins ->
            val r = (ins as? ReferenceInstruction)?.reference as? MethodReference
            r != null && r.definingClass == msfType && r.returnType == "V" &&
                r.parameterTypes.size == 1 && r.parameterTypes[0] == "Ljava/lang/Object;"
        }
        var setterPatched = true
        var setterSnippet: String? = null
        if (setterCallIdx >= 0) {
            val setterInsn = setterInsns[setterCallIdx]
            // 2-arg invoke-virtual is format 35c (FiveRegisterInstruction): operands order (receiver,
            // argument) = (registerC, registerD). 1-arg invoke-static would carry the arg in registerC.
            val argReg = when (setterInsn) {
                is TwoRegisterInstruction -> setterInsn.registerB
                is Instruction35c -> when (setterInsn.registerCount) {
                    2 -> setterInsn.registerD
                    1 -> setterInsn.registerC
                    else -> error("NetMonster: unexpected premium setter call format")
                }
                else -> error("NetMonster: unexpected premium setter call opcode ${setterInsn.opcode}")
            }
            val locals = (emit.implementation?.registerCount ?: 0) - emit.parameterTypes.size - 1
            val argName = if (argReg < locals) "v$argReg" else "p${argReg - locals}"
            setterSnippet = "sget-object $argName, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
            // Post-patch shape: our sget-object TRUE sits immediately before the setter call.
            val previous = setterInsns.getOrNull(setterCallIdx - 1)
            val previousField = previous?.fieldRef()
            setterPatched = previous != null && previous.opcode == Opcode.SGET_OBJECT &&
                previousField != null && previousField.definingClass == "Ljava/lang/Boolean;" &&
                previousField.name == "TRUE" && previousField.type == "Ljava/lang/Boolean;"
        }
        val premiumField = emitInsns
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .first { it.type == msfType }
        val repoType = premiumField.definingClass
        // Prefer the setter emit itself calls (name can drift); else look it up on the StateFlow type.
        val setValue = emitRefs.firstOrNull {
            it.definingClass == msfType && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0] == "Ljava/lang/Object;"
        }?.name ?: mutableClassDefBy(msfType).methods.first {
            it.name != "<init>" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Ljava/lang/Object;" && it.returnType == "V"
        }.name

        // The repo constructor (the one that wires Adapty's profile listener).
        val repo = mutableClassDefBy(repoType)
        val ctor = repo.methods.firstOrNull { m ->
            m.name == "<init>" && (m.implementation?.instructions ?: emptyList()).any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setOnProfileUpdatedListener"
            }
        } ?: repo.methods.first { it.name == "<init>" && it.implementation != null }

        // (3) THE effective fix — flip the build's own "paid flavor" flag true.
        // In production this flag is false, so the ctor launches an Adapty collector that recomputes
        // premium from the (empty, for a non-subscriber) subscription list and writes it back FALSE —
        // reverting (1) and (2). Forcing the flag true makes the ctor take the dev-flavor branch, which
        // sets premium TRUE and NEVER launches that collector, so nothing can ever overwrite it. Premium
        // then stays owned for the app's lifetime → the premium card shows owned and ads are removed.
        // Anchor: this ctor has exactly one `iget-boolean` (the flag read); its result gates the branch.
        val ctorInsns = ctor.instructions
        val flagIndices = ctorInsns.withIndex().filter { it.value.opcode == Opcode.IGET_BOOLEAN }.map { it.index }
        check(flagIndices.size == 1) {
            "NetMonster: expected exactly one iget-boolean (paid-flavor flag) in repo ctor, found ${flagIndices.size}"
        }
        val flagIdx = flagIndices[0]
        val flagReg = (ctorInsns[flagIdx] as TwoRegisterInstruction).registerA
        // Post-patch shape: `const/4 v$flagReg, 0x1` immediately after the flag read.
        val flagPatched = ctorInsns.getOrNull(flagIdx + 1)?.let { isConst4(it, 1, flagReg) } == true
        val flagAnchor = if (flagPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK

        // (2 cont.) belt-and-braces: also set the premium StateFlow value true at the ctor's return
        // (covers the window before the flavor branch runs). retIdx > flagIdx, so inject here first.
        val retIdx = ctorInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(retIdx >= 0) { "NetMonster: repo constructor return-void not found" }
        // Post-patch shape: the 3 injected instructions sit immediately before the final return-void.
        val returnPatched = if (retIdx >= 3) {
            val readField = ctorInsns[retIdx - 3].fieldRef()
            val trueField = ctorInsns[retIdx - 2].fieldRef()
            val setterCall = ctorInsns[retIdx - 1].methodRef()
            ctorInsns[retIdx - 3].opcode == Opcode.IGET_OBJECT &&
                readField != null && readField.definingClass == repoType &&
                readField.name == premiumField.name && readField.type == msfType &&
                ctorInsns[retIdx - 2].opcode == Opcode.SGET_OBJECT &&
                trueField != null && trueField.definingClass == "Ljava/lang/Boolean;" &&
                trueField.name == "TRUE" && trueField.type == "Ljava/lang/Boolean;" &&
                setterCall != null && setterCall.definingClass == msfType &&
                setterCall.name == setValue && setterCall.returnType == "V" &&
                setterCall.parameterTypes == listOf("Ljava/lang/Object;")
        } else {
            false
        }
        val returnAnchor = if (returnPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK

        // (4) THE PREMIUM CARD: force a future expiry date so the settings card renders as owned.
        // The card branches on this date being null (null → PURCHASE button, non-null → "Active till …"),
        // and the date is computed from the Adapty subscription list, which stays empty on a build that
        // never had a subscription. Injecting the date at the card composable's entry is enough and is
        // independent of anything Adapty delivers later. Optional by design: if the shape does not match
        // exactly one method (e.g. a future release, or the 4.0.x card), the patch leaves it untouched
        // rather than failing the whole run.
        val card = runCatching { premiumCardFingerprint.methodOrNull }.getOrNull()
        val cardPatched = card?.instructions?.firstOrNull()?.let { first ->
            val ref = first.methodRef()
            ref != null && ref.definingClass == "Ljava/time/OffsetDateTime;" && ref.name == "now" &&
                ref.parameterTypes.isEmpty() && ref.returnType == "Ljava/time/OffsetDateTime;"
        } == true
        val cardAnchor = card?.let {
            "premium card expiry" to if (cardPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK
        }

        val anchors = linkedMapOf("emit valueOf const" to emitConstAnchor)
        if (setterCallIdx >= 0) {
            anchors["emit setter TRUE"] = if (setterPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK
        }
        anchors["repo ctor return-site TRUE"] = returnAnchor
        anchors["repo ctor paid-flavor flag"] = flagAnchor
        cardAnchor?.let { anchors[it.first] = it.second }

        if (planPatchPass(UNLOCK_PATCH_NAME, anchors) == PatchPass.ALREADY_APPLIED) return@execute

        // Apply only anchors that are still stock, picking an order that keeps indices valid:
        // emit setter insertion is after valueOf, so apply it first; ctor return-site insertion is
        // after flagIdx, so apply it before the flag flip.
        if (!setterPatched && setterSnippet != null) {
            emit.addInstructions(setterCallIdx, setterSnippet)
        }
        if (emitConstAnchor == AnchorState.STOCK) {
            emit.addInstructions(valueOfIdx, "const/4 v$reg, 0x1")
        }
        if (returnAnchor == AnchorState.STOCK) {
            ctor.addInstructions(
                retIdx,
                """
                    iget-object v0, p0, $repoType->${premiumField.name}:$msfType
                    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    invoke-virtual {v0, v1}, $msfType->$setValue(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }
        if (flagAnchor == AnchorState.STOCK) {
            ctor.addInstructions(flagIdx + 1, "const/4 v$flagReg, 0x1")
        }
        if (card != null && cardAnchor?.second == AnchorState.STOCK) {
            // Need three contiguous scratch registers for the long argument, and p0 must be writable.
            val scratch = (card.implementation?.registerCount ?: 0) - card.parameterTypes.size
            card.addInstructions(
                0,
                if (scratch >= 3) """
                    invoke-static {}, Ljava/time/OffsetDateTime;->now()Ljava/time/OffsetDateTime;
                    move-result-object v0
                    const-wide/16 v1, 0x64
                    invoke-virtual/range {v0 .. v2}, Ljava/time/OffsetDateTime;->plusYears(J)Ljava/time/OffsetDateTime;
                    move-result-object v0
                    move-object/from16 p0, v0
                """.trimIndent() else """
                    invoke-static {}, Ljava/time/OffsetDateTime;->now()Ljava/time/OffsetDateTime;
                    move-result-object p0
                """.trimIndent(),
            )
        }
    }
}
