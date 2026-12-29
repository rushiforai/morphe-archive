package patches.simosa

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/*
 * Simosa daily rewards: claim today's check-in and today's Daily Rewards rung without a tap.
 *
 * The "Daily Rewards" screen carries two independent reward systems (class names below are the
 * 3.3.5 ones; see "Obfuscated names" for how each is found on any release):
 *
 *  1. "Daily Check-In" — `Li4/v`, the check-in ViewModel. Tapping "Check in" (`onCheckInClicked`) starts `v.G2()`, which
 *     runs one suspend lambda (obfuscated `Li4/v$n`, the only `invokeSuspend` in the app that logs
 *     " _pendingCheckInAdShow "). That lambda reads the check-in state out of three flags and
 *     publishes a "pending check-in ad" event into the screen state flow. The UI shows the check-in
 *     ad, and only after it is dismissed calls the ViewModel's check-in (`X1()`, which logs
 *     "access_token missing, skip check-in"). Part 1 calls `X1()` at the publish site (no ad), and
 *     part 2 schedules the same call from the state renderer (no tap).
 *
 *  2. "Daily Rewards" — `Le4/N`, the MB ladder (25/50/100/120/150/175/200 MB). Its "Claim it Now!"
 *     button drives exactly one call:
 *         Le4/N;->L1(U.i(), data.currentStatus ?: "")      (U.i() is the selected rung)
 *     and `L1` itself only launches the claim while `a0` is false. `a0` is the app's "today is already
 *     claimed" flag: `l2` sets it to true for `claimed == "true"` and to false for `claimed == "false"`.
 *     Part 3 makes the button's call for the user.
 *
 * Why part 3 hooks the completion callback of `t2()` and not `t2()` itself:
 *
 *  - Every ladder response is stored with `o2(response)` and handed to `J1()` = `t2()`, on every route.
 *  - But `t2()` only *launches* `Le4/N$j`, which applies the response (`l2` recomputes `a0`, the ladder
 *    state flow is rebuilt). Code at the tail of `t2()` therefore sees the previous response's `a0`
 *    and ladder. `t2()` registers a completion callback on that job (`Le4/M`, via `z0.n(Function1)`);
 *    it runs after the response has been applied, so that is the anchor.
 *  - `Le4/M` is a different class from `Le4/N`, and `a0`/`b0` are private (reading them from `Le4/M`
 *    is the IllegalAccessError of issue #38). So `Le4/M` only calls a public method this patch adds to
 *    `Le4/N`, and every private read happens inside `Le4/N`.
 *
 * One attempt per account per day, for each of the two systems:
 *  - The hook schedules a 2-6 s jittered coroutine on the ViewModel's own `viewModelScope` (through
 *    the app's own launch and delay); a ViewModel cleared during the delay cancels it.
 *  - When it fires, every guard is re-checked against the ViewModel's current state: day latch,
 *    response/data present, `claimed != "true"`, `a0 == false`, a selected rung (ladder), or
 *    `can_checkin_today && !must_restore` (check-in).
 *  - The ladder only ever claims `currentStatus == "0"`, the free route. After a free claim the server
 *    moves to the next day with status "1", and a claim in that state is the paid route: it spends
 *    real balance. The app asks first in that state (`g2` shows a "Rs." dialog), and `L1` itself has
 *    no such check, so calling it here with status "1" would buy the reward without asking. Skipped
 *    without latching, so a later response with status "0" can still claim today.
 *  - The latch (`proxma_claim_<msisdn-hash>_<yyyyMMdd>` in SharedPreferences "proxma_simosa") is
 *    committed *before* the app's own claim call. `a0` is never forced (`n2(false)` is not called).
 *  - Each outcome is one `PROXMA_CLAIM` logcat line; nothing is shown to the user.
 *
 * The runtime half (latch, schedule, coroutine body, logging) is the smali in
 * `resources/simosa/autoclaim/`, assembled into the patch's extension dex at patch time. It names no
 * obfuscated class: it reaches the ViewModels through the `ClaimTarget` interface this patch adds.
 */

/*
 * Obfuscated names, and why none of them is pinned any more.
 *
 * The app's shrinker renames every class in these packages on each release, and it also reshuffles
 * the field and method letters inside them:
 *
 *                                   3.3.4.2 / 3.3.5      3.3.7          3.3.8
 *   check-in ViewModel              Li4/v;               Ll4/u;         Lm4/u;
 *   its check-in state flow         j0                   f0 (*)         f0
 *   publish lambda -> ViewModel     Li4/v$n;->e          Ll4/u$n;->x    Lm4/u$n;->x
 *   check-in event enum             Li4/c;               Ll4/c;         Lm4/c;
 *   ladder ViewModel                Le4/N;               Lh4/O;         Li4/O;
 *   ladder state                    Le4/U;               Lh4/V;         Li4/V;
 *   coroutine Job / onCompletion    Lub/z0;->n           LRb/A0;->l     LXb/A0;->n
 *   (*) 3.3.7 also has a j0 - a different flow.
 *
 * The shape of every anchor stayed the same, so each one is found from what it does (the strings
 * it logs, the unobfuscated types it handles, the calls it makes), and every derivation is checked
 * to be unique so a build that drifts further fails the patch instead of patching the wrong thing.
 * Only `X1`/`L1`-style method *names* are never used.
 */

/** The (unobfuscated) model the check-in state response is deserialized into. */
private const val SIMOSA_CHECK_IN_STATE =
    "Lcom/jazz/jazzworld/data/appmodels/dailyreward/response/DailyRewardCheckInStateResponse;"

/** Logged by the check-in ViewModel's own check-in call (`X1()` on 3.3.4.2 to 3.3.7). */
private const val CHECK_IN_CALL_LOG = "access_token missing, skip check-in"

/** The (unobfuscated) result wrapper the check-in collector receives (Loading / Success / Failure). */
private const val SIMOSA_API_RESOURCES =
    "Lcom/jazz/jazzworld/data/network/genericapis/helper/ApiResources;"

// ---------------------------------------------------------------------------------------------
// Daily Rewards tab (the MB ladder, not the check-in).
// ---------------------------------------------------------------------------------------------

/** The (unobfuscated) DTO for one rung of the ladder. */
private const val SIMOSA_REWARD_DAY_ITEM =
    "Lcom/jazz/jazzworld/data/appmodels/dailyreward/response/DaysListItem;"

/** The ladder's `data` payload — `currentDay`, `currentStatus` and the per-day `claimed` flag. */
private const val SIMOSA_REWARD_RESPONSE =
    "Lcom/jazz/jazzworld/data/appmodels/dailyreward/response/DailyRewardResponse;"
private const val SIMOSA_REWARD_DATA =
    "Lcom/jazz/jazzworld/data/appmodels/dailyreward/response/Data;"

/** The (unobfuscated) callback interface the ladder claim (`L1`) reports its result through. */
private const val SIMOSA_REWARD_CLAIM_LISTENER =
    "Lcom/jazz/jazzworld/data/network/genericapis/dailyreward/OnDailyRewardSubscriptionListeners;"

// ---------------------------------------------------------------------------------------------
// The patch's own runtime classes (resources/simosa/autoclaim/*.smali).
// ---------------------------------------------------------------------------------------------

private const val AUTO_CLAIM = "Lapp/proxma/simosa/AutoClaim;"
private const val CLAIM_TARGET = "Lapp/proxma/simosa/ClaimTarget;"
private const val CONTEXT = "Landroid/content/Context;"

internal val dailyCheckInPublishFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(" _pendingCheckInAdShow ")),
    custom = { m, _ -> m.name == "invokeSuspend" },
)

/**
 * `<pkg>/i;->d(scope, context, start, Function2, int, Object)<Job>` — kotlinx `launch$default`.
 *
 * The coroutines shim is repackaged on every release (`Lnb/` on 3.3.4.2, `Lub/` on 3.3.5, `LRb/`
 * on 3.3.7) and the Job interface itself is renamed (`z0` up to 3.3.5, `A0` on 3.3.7), so only the
 * call shape is matched; the Job type is whatever this call returns.
 */
private fun isCoroutineLaunch(reference: Any?) =
    reference is MethodReference && reference.name == "d" &&
        reference.parameterTypes.size == 6 &&
        reference.parameterTypes[3] == "Lkotlin/jvm/functions/Function2;" &&
        reference.parameterTypes[4] == "I" &&
        reference.parameterTypes[5] == "Ljava/lang/Object;" &&
        reference.definingClass.endsWith("/i;")

private fun Method.referencesOf(): List<Any?> =
    implementation?.instructions?.map { (it as? ReferenceInstruction)?.reference } ?: emptyList()

private fun Method.hasString(value: String) =
    referencesOf().any { (it as? StringReference)?.string == value }

private fun Method.isPrivateFinal() =
    AccessFlags.PRIVATE.isSet(accessFlags) && AccessFlags.FINAL.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)

private fun Method.isFinalInstance() =
    AccessFlags.FINAL.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)

private fun Method.isPublicFinal() =
    AccessFlags.PUBLIC.isSet(accessFlags) && AccessFlags.FINAL.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)

private fun packageOf(type: String) = type.substringBeforeLast('/') + "/"

/**
 * The ladder ViewModel's "a response arrived" entry point (`t2()` up to 3.3.7, `y2()` on 3.3.8) and
 * the index of the completion-callback registration in it. Every response handler stores the response and then
 * calls this method; it launches the coroutine that applies the response to the state flows and
 * registers a completion callback on the returned Job:
 *
 *     job = <pkg>/i;->d(viewModelScope, ..., new <ApplyLambda>(this, null), 2, null)
 *     job.<invokeOnCompletion>(new <Callback>(this))
 *
 * The patch hooks that callback (see the header). This is the only zero-argument final instance
 * method of the ViewModel that both launches a coroutine and registers a `Function1` on the launched
 * Job. Its visibility is not matched: it is private up to 3.3.7, and 3.3.8 made it public because the
 * screen class now calls it directly.
 */
private fun findResponseApplied(ladder: ClassDef): Pair<Method, Int> {
    val candidates = ladder.methods.mapNotNull { m ->
        if (!m.isFinalInstance() || m.parameterTypes.isNotEmpty() || m.returnType != "V") return@mapNotNull null
        val refs = m.referencesOf()
        val launch = refs.indexOfFirst { isCoroutineLaunch(it) }
        if (launch < 0) return@mapNotNull null
        val job = (refs[launch] as MethodReference).returnType
        val registration = refs.withIndex().indexOfFirst { (i, r) ->
            i > launch && r is MethodReference && r.definingClass == job &&
                r.parameterTypes.toList() == listOf("Lkotlin/jvm/functions/Function1;")
        }
        if (registration < 0) null else m to registration
    }
    check(candidates.size == 1) {
        "expected one ladder response-applied method, found ${candidates.map { it.first.name }}"
    }
    return candidates.single()
}


/** Adds a public final method with an empty body and fills it from [smali]. */
internal fun MutableClass.addProxmaMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    smali: String,
) {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructionsWithLabels(0, smali.trimIndent())
    methods.add(method)
}

/**
 * Makes [viewModel] a `ClaimTarget`: context accessor, the [fire] body, and `proxmaOnApplied()`
 * (the hook entry point that schedules [kind]).
 */
internal fun MutableClass.addClaimTarget(
    kind: String,
    fireRegisters: Int,
    fire: String,
) {
    interfaces.add(CLAIM_TARGET)

    val contextField = fields.single { it.type == CONTEXT && !AccessFlags.STATIC.isSet(it.accessFlags) }
    addProxmaMethod(
        "proxmaContext", emptyList(), CONTEXT, 2,
        """
            iget-object v0, p0, $type->${contextField.name}:$CONTEXT
            return-object v0
        """,
    )
    addProxmaMethod("proxmaFire", emptyList(), "V", fireRegisters, fire)
    addProxmaMethod(
        "proxmaOnApplied", emptyList(), "V", 2,
        """
            const-string v0, "$kind"
            invoke-static {p0, v0}, $AUTO_CLAIM->schedule($CLAIM_TARGET Ljava/lang/String;)V
            return-void
        """,
    )
}

@Suppress("unused")
val autoCheckInPatch = bytecodePatch(
    name = "Auto check-in & claim daily reward",
    description = "Claims today's daily check-in and today's Daily Rewards rung on their own, once a " +
        "day, a few seconds after the app has loaded them — no ad and nothing to tap. The missed-days " +
        "restore and the day-10/20/30 milestone claim are untouched.",
) {
    compatibleWith(COMPATIBILITY_SIMOSA)
    extendWith("extensions/extension.mpe")

    execute {
        // ---- Find the two ViewModels and their anchors by structure (see "Obfuscated names") ----

        // The publish lambda (found by its log string) holds the check-in ViewModel in its one
        // instance field of a non-Object type; that ViewModel is also the class whose own check-in
        // call logs CHECK_IN_CALL_LOG.
        val method = dailyCheckInPublishFingerprint.method
        val lambdaOwnerField = mutableClassDefBy(method.definingClass).fields.filter { f ->
            !AccessFlags.STATIC.isSet(f.accessFlags) && f.type.startsWith("L") && f.type != "Ljava/lang/Object;"
        }.let { fields ->
            check(fields.size == 1) { "publish lambda: expected one ViewModel field, found ${fields.map { it.name }}" }
            fields.single()
        }
        val checkInViewModel = lambdaOwnerField.type
        val checkInPackage = packageOf(checkInViewModel)
        val checkInClass = mutableClassDefBy(checkInViewModel)

        // The ViewModel's check-in call (`X1()`): public final, no arguments, logs CHECK_IN_CALL_LOG.
        val checkInCall = checkInClass.methods.filter { m ->
            m.isPublicFinal() && m.parameterTypes.isEmpty() && m.returnType == "V" && m.hasString(CHECK_IN_CALL_LOG)
        }.let { calls ->
            check(calls.size == 1) { "expected one check-in call in $checkInViewModel, found ${calls.map { it.name }}" }
            calls.single().name
        }

        // The "state -> screen" renderer (`e2()`): private final ()V that reads the check-in state
        // out of its flow and hands it to the model factory `<pkg>/<x>;->j(state, Boolean)`. Its only
        // caller is a synthetic accessor that all three daily-reward state handlers (load / restore /
        // claim response) call right after writing the fetched response into that flow, so it runs
        // once per state response and never per recompose.
        val render = checkInClass.methods.filter { m ->
            m.isPrivateFinal() && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.referencesOf().any { r ->
                    r is MethodReference && r.parameterTypes.toList() == listOf(SIMOSA_CHECK_IN_STATE, "Z")
                } &&
                m.referencesOf().any { (it as? TypeReference)?.type == SIMOSA_CHECK_IN_STATE }
        }.let { renders ->
            check(renders.size == 1) { "expected one check-in state renderer, found ${renders.map { it.name }}" }
            renders.single()
        }
        val renderInstructions = render.instructions.toList()

        // The check-in state flow: the field the renderer reads right before casting its value to
        // the state type — `iget-object vA, p0, <flow>` / `invoke-interface getValue` /
        // `move-result-object` / `check-cast vA, DailyRewardCheckInStateResponse`.
        val stateCast = renderInstructions.indexOfFirst {
            it.opcode == Opcode.CHECK_CAST &&
                ((it as ReferenceInstruction).reference as TypeReference).type == SIMOSA_CHECK_IN_STATE
        }
        check(stateCast >= 3) { "check-in renderer does not cast the state where expected" }
        val stateFlowField = renderInstructions[stateCast - 3].let { insn ->
            check(insn.opcode == Opcode.IGET_OBJECT) { "check-in state is not read from a ViewModel field" }
            ((insn as ReferenceInstruction).reference as FieldReference).also {
                check(it.definingClass == checkInViewModel) { "check-in state read from a foreign field" }
            }
        }
        check(
            ((renderInstructions[stateCast - 2] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getValue",
        ) { "check-in state flow is not read through getValue()" }

        // The ladder ViewModel: the only class that keeps a DailyRewardResponse in a field of its own
        // (not a captured synthetic copy) and declares the claim method `(DaysListItem, String)V`.
        val ladderCandidates = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.fields.any { it.type == SIMOSA_REWARD_RESPONSE && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) } &&
                classDef.methods.any { m ->
                    m.isPublicFinal() && m.returnType == "V" &&
                        m.parameterTypes.toList() == listOf(SIMOSA_REWARD_DAY_ITEM, "Ljava/lang/String;")
                }
            ) {
                ladderCandidates += classDef.type
            }
        }
        check(ladderCandidates.size == 1) { "expected one Daily Rewards ViewModel, found $ladderCandidates" }
        val ladderViewModel = ladderCandidates.single()
        val ladderPackage = packageOf(ladderViewModel)
        val ladder = mutableClassDefBy(ladderViewModel)

        // ---- The completion callback of the response job ----
        val (applied, callbackRegistration) = findResponseApplied(ladder)
        val appliedInstructions = applied.implementation!!.instructions.toList()
        // `new-instance vX, <callback>` ... `invoke-interface {job, vX}, <Job>->invokeOnCompletion(Function1)`.
        val callbackType = (appliedInstructions.subList(0, callbackRegistration)
            .last { it.opcode == Opcode.NEW_INSTANCE } as ReferenceInstruction).reference as TypeReference

        // ---- Part 1: check in without the ad gate (the user's own tap) ----
        val instructions = method.instructions.toList()

        // The check-in event enum: the publish site builds `new <Event>(<EventType>.a, <AdKind>.a)`, a
        // two-argument constructor of a class in the ViewModel's package whose first argument is that
        // enum. Its `a` constant is the "daily check-in" event (`b` is the other branch).
        val checkInEventEnum = instructions.mapNotNull { insn ->
            val reference = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            reference.takeIf {
                insn.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                    it.definingClass.startsWith(checkInPackage) && it.parameterTypes.size == 2 &&
                    it.parameterTypes.all { p -> p.toString().startsWith(checkInPackage) }
            }?.parameterTypes?.first()?.toString()
        }.distinct().let { enums ->
            check(enums.size == 1) { "expected one check-in event type at the publish site, found $enums" }
            enums.single()
        }

        // The day's check-in event is published exactly once: `sget-object <reg>, <Event>;->a:<Event>;`.
        val publishSites = instructions.withIndex().filter { (_, insn) ->
            val reference = (insn as? ReferenceInstruction)?.reference as? FieldReference
            insn.opcode == Opcode.SGET_OBJECT && reference != null &&
                reference.definingClass == checkInEventEnum && reference.type == checkInEventEnum && reference.name == "a"
        }
        check(publishSites.size == 1) { "expected one daily check-in publish site, found ${publishSites.size}" }
        val publishIndex = publishSites.single().index

        // The publish block ends with its own `goto` to the end of the state evaluation; reuse it as
        // the jump target so no new control flow is invented.
        val skipTo = instructions.withIndex()
            .first { (index, insn) -> index > publishIndex && insn.opcode == Opcode.GOTO }
            .value

        // At this point p0 is the lambda, whose owner field is the ViewModel; p1 already holds the
        // state flow (not the ViewModel) and v1 is about to be overwritten by the enum read, so
        // load the ViewModel into v1. `proxmaManual()` latches today and logs the tap, so part 2
        // does not repeat it.
        method.addInstructionsWithLabels(
            publishIndex,
            """
                iget-object v1, p0, ${method.definingClass}->${lambdaOwnerField.name}:$checkInViewModel
                invoke-virtual {v1}, $checkInViewModel->proxmaManual()V
                invoke-virtual {v1}, $checkInViewModel->$checkInCall()V
                goto :proxma_auto_check_in
            """.trimIndent(),
            ExternalLabel("proxma_auto_check_in", skipTo),
        )

        // ---- Part 2: check in by itself once the app knows today's check-in state ----
        // The publish site above only runs once the user taps "Check in", so the check-in is also
        // scheduled from the renderer every check-in state response goes through.

        // The flow's interface type is app-internal and drifts between releases (`Lqb/B;` on
        // 3.3.4.2, `Lxb/B;` on 3.3.5, `LUb/B;` on 3.3.7), so take it from the instruction that
        // reads the field rather than pinning it.
        val stateFlowName = stateFlowField.name
        val flowType = stateFlowField.type
        val renderRegisters = render.implementation?.registerCount ?: 0

        // The renderer is an instance method with no parameters, so its receiver sits in the last
        // register and the three registers injected code uses (v0-v2) are its dead locals.
        check(renderRegisters >= 4) { "unexpected register layout in the daily-reward renderer" }

        val checkInGuards = """
            invoke-virtual {v1}, ${SIMOSA_CHECK_IN_STATE}->getCan_checkin_today()Ljava/lang/Boolean;
            move-result-object v2
            sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-static {v2, v3}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v2
            if-eqz v2, :proxma_claimed
            invoke-virtual {v1}, ${SIMOSA_CHECK_IN_STATE}->getMust_restore()Ljava/lang/Boolean;
            move-result-object v2
            sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-static {v2, v3}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :proxma_restore
        """

        checkInClass.apply {
            addClaimTarget(
                kind = "checkin",
                fireRegisters = 6,
                fire = """
                    const-string v4, "checkin"
                    invoke-virtual {p0}, $checkInViewModel->proxmaContext()$CONTEXT
                    move-result-object v0
                    invoke-static {v0, v4}, $AUTO_CLAIM->check($CONTEXT Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v1
                    if-nez v1, :proxma_skip
                    iget-object v1, p0, $checkInViewModel->$stateFlowName:$flowType
                    invoke-interface {v1}, $flowType->getValue()Ljava/lang/Object;
                    move-result-object v1
                    if-eqz v1, :proxma_no_state
                    check-cast v1, $SIMOSA_CHECK_IN_STATE
                    $checkInGuards
                    invoke-static {v0, v4}, $AUTO_CLAIM->latch($CONTEXT Ljava/lang/String;)V
                    const-string v1, "today"
                    const-string v2, "-"
                    invoke-static {v4, v1, v2}, $AUTO_CLAIM->fired(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                    invoke-virtual {p0}, $checkInViewModel->$checkInCall()V
                    return-void
                    :proxma_no_state
                    const-string v1, "skip no-state"
                    goto :proxma_skip
                    :proxma_claimed
                    const-string v1, "skip claimed"
                    goto :proxma_skip
                    :proxma_restore
                    const-string v1, "skip must-restore"
                    :proxma_skip
                    invoke-static {v4, v1}, $AUTO_CLAIM->log(Ljava/lang/String;Ljava/lang/String;)V
                    return-void
                """,
            )
            addProxmaMethod(
                "proxmaManual", emptyList(), "V", 3,
                """
                    invoke-virtual {p0}, $checkInViewModel->proxmaContext()$CONTEXT
                    move-result-object v0
                    const-string v1, "checkin"
                    invoke-static {v0, v1}, $AUTO_CLAIM->manual($CONTEXT Ljava/lang/String;)V
                    return-void
                """,
            )
        }

        // Same guards as before, but the renderer only schedules; the claim itself re-checks them.
        render.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $checkInViewModel->$stateFlowName:$flowType
                invoke-interface {v0}, $flowType->getValue()Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :proxma_auto_check_in_done
                check-cast v0, $SIMOSA_CHECK_IN_STATE
                invoke-virtual {v0}, ${SIMOSA_CHECK_IN_STATE}->getCan_checkin_today()Ljava/lang/Boolean;
                move-result-object v1
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :proxma_auto_check_in_done
                invoke-virtual {v0}, ${SIMOSA_CHECK_IN_STATE}->getMust_restore()Ljava/lang/Boolean;
                move-result-object v1
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :proxma_auto_check_in_done
                invoke-virtual {p0}, $checkInViewModel->proxmaOnApplied()V
            """.trimIndent(),
            ExternalLabel("proxma_auto_check_in_done", renderInstructions.first()),
        )

        // ---- Part 3: claim today's Daily Rewards rung, after the response has been applied ----
        // The claim (`L1(day, status)`): the ViewModel's one public `(DaysListItem, String)V`. It
        // returns at once unless its "already claimed" flag is false: the boolean field it reads
        // right before its first `if-nez` is that flag (`a0` on 3.3.5, `W` on 3.3.7).
        val claim = ladder.methods.filter {
            it.isPublicFinal() && it.returnType == "V" &&
                it.parameterTypes.toList() == listOf(SIMOSA_REWARD_DAY_ITEM, "Ljava/lang/String;")
        }.let { claims ->
            check(claims.size == 1) { "expected one ladder claim method, found ${claims.map { it.name }}" }
            claims.single()
        }
        val claimBody = claim.instructions.toList()
        val claimGate = claimBody.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        check(claimGate > 0) { "${claim.name}() has no claimed-flag gate" }
        val claimedFlag = ((claimBody.subList(0, claimGate).last { it.opcode == Opcode.IGET_BOOLEAN }
            as ReferenceInstruction).reference as FieldReference)
        check(claimedFlag.definingClass == ladderViewModel) { "${claim.name}() gates on a foreign flag" }

        // The applied ladder response. Up to 3.3.7 it is the ViewModel's only DailyRewardResponse
        // field. 3.3.8 adds a second one (the post-claim pending-reward popup), so then take the
        // field the ViewModel's public `()DailyRewardResponse` getter returns (`X1()` -> `X` on 3.3.8).
        val responseFields = ladder.fields.filter {
            it.type == SIMOSA_REWARD_RESPONSE && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        check(responseFields.isNotEmpty()) { "ladder ViewModel has no DailyRewardResponse field" }
        val responseField = responseFields.singleOrNull()?.name ?: run {
            val getters = ladder.methods.filter {
                it.isPublicFinal() && it.parameterTypes.isEmpty() && it.returnType == SIMOSA_REWARD_RESPONSE
            }
            check(getters.size == 1) {
                "${responseFields.map { it.name }}: expected one ladder response getter, found ${getters.map { it.name }}"
            }
            val read = getters.single().implementation?.instructions?.firstOrNull { insn ->
                val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                insn.opcode == Opcode.IGET_OBJECT && field != null &&
                    field.definingClass == ladderViewModel && field.type == SIMOSA_REWARD_RESPONSE
            }
            val name = ((read as? ReferenceInstruction)?.reference as? FieldReference)?.name
            check(name != null && responseFields.count { it.name == name } == 1) {
                "ladder response getter ${getters.single().name}() does not return one of ${responseFields.map { it.name }}"
            }
            name
        }

        // The rung the "Claim it Now!" button claims: every call site of the claim method reads it
        // from the ladder state just before the call — `<State>->i()DaysListItem` on 3.3.4.2 to 3.3.7.
        // The state class also has another `()DaysListItem` getter, so the getter is taken from the
        // call sites (closest preceding one, by majority) and not guessed.
        val rungGetters = mutableListOf<MethodReference>()
        classDefForEach { classDef ->
            classDef.methods.forEach { m ->
                val refs = m.referencesOf()
                refs.withIndex().forEach { (index, r) ->
                    if (r is MethodReference && r.definingClass == ladderViewModel && r.name == claim.name &&
                        r.parameterTypes.toList() == claim.parameterTypes.toList()
                    ) {
                        refs.subList(maxOf(0, index - 60), index).lastOrNull { g ->
                            g is MethodReference && g.returnType == SIMOSA_REWARD_DAY_ITEM && g.parameterTypes.isEmpty() &&
                                g.definingClass.startsWith(ladderPackage)
                        }?.let { rungGetters += it as MethodReference }
                    }
                }
            }
        }
        check(rungGetters.isNotEmpty()) { "no call site reads the selected rung before claiming" }
        val rungGetter = rungGetters.groupingBy { it.definingClass to it.name }.eachCount().maxBy { it.value }.key
        val (ladderStateClass, rungGetterName) = rungGetter

        // The ladder state flow: the field whose value is read and cast to the state class across the ViewModel.
        val ladderStateReads = ladder.methods.flatMap { m ->
            val body = m.implementation?.instructions?.toList() ?: return@flatMap emptyList()
            body.withIndex().mapNotNull { (index, insn) ->
                if (insn.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                val field = (insn as ReferenceInstruction).reference as FieldReference
                if (field.definingClass != ladderViewModel) return@mapNotNull null
                val window = body.subList(index + 1, minOf(body.size, index + 8))
                val readsValue = window.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getValue" }
                val castsToState = window.any {
                    it.opcode == Opcode.CHECK_CAST &&
                        ((it as ReferenceInstruction).reference as TypeReference).type == ladderStateClass
                }
                field.takeIf { readsValue && castsToState }
            }
        }.groupingBy { it.name to it.type }.eachCount()
        check(ladderStateReads.isNotEmpty()) { "ladder state flow not found" }
        val (ladderStateName, ladderStateType) = ladderStateReads.maxBy { it.value }.key

        ladder.addClaimTarget(
            kind = "ladder",
            fireRegisters = 8,
            fire = """
                const-string v6, "ladder"
                invoke-virtual {p0}, $ladderViewModel->proxmaContext()$CONTEXT
                move-result-object v0
                invoke-static {v0, v6}, $AUTO_CLAIM->check($CONTEXT Ljava/lang/String;)Ljava/lang/String;
                move-result-object v1
                if-nez v1, :proxma_skip
                iget-object v1, p0, $ladderViewModel->$responseField:$SIMOSA_REWARD_RESPONSE
                if-eqz v1, :proxma_no_response
                invoke-virtual {v1}, $SIMOSA_REWARD_RESPONSE->getData()$SIMOSA_REWARD_DATA
                move-result-object v1
                if-eqz v1, :proxma_no_response
                invoke-virtual {v1}, $SIMOSA_REWARD_DATA->getClaimed()Ljava/lang/String;
                move-result-object v2
                const-string v3, "true"
                invoke-static {v2, v3}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v2
                if-nez v2, :proxma_claimed
                iget-boolean v2, p0, $ladderViewModel->${claimedFlag.name}:Z
                if-nez v2, :proxma_flag
                iget-object v2, p0, $ladderViewModel->$ladderStateName:$ladderStateType
                invoke-interface {v2}, $ladderStateType->getValue()Ljava/lang/Object;
                move-result-object v2
                if-eqz v2, :proxma_no_rung
                check-cast v2, $ladderStateClass
                invoke-virtual {v2}, $ladderStateClass->$rungGetterName()$SIMOSA_REWARD_DAY_ITEM
                move-result-object v2
                if-eqz v2, :proxma_no_rung
                invoke-virtual {v1}, $SIMOSA_REWARD_DATA->getCurrentStatus()Ljava/lang/String;
                move-result-object v3
                const-string v4, "0"
                invoke-static {v3, v4}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v4
                if-eqz v4, :proxma_not_free
                invoke-static {v0, v6}, $AUTO_CLAIM->latch($CONTEXT Ljava/lang/String;)V
                invoke-virtual {v2}, $SIMOSA_REWARD_DAY_ITEM->getDay()Ljava/lang/String;
                move-result-object v4
                invoke-static {v6, v4, v3}, $AUTO_CLAIM->fired(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                invoke-virtual {p0, v2, v3}, $ladderViewModel->${claim.name}(${SIMOSA_REWARD_DAY_ITEM}Ljava/lang/String;)V
                return-void
                :proxma_not_free
                invoke-static {v6, v3}, $AUTO_CLAIM->notFree(Ljava/lang/String;Ljava/lang/String;)V
                return-void
                :proxma_no_response
                const-string v1, "skip no-response"
                goto :proxma_skip
                :proxma_claimed
                const-string v1, "skip claimed"
                goto :proxma_skip
                :proxma_flag
                const-string v1, "skip a0"
                goto :proxma_skip
                :proxma_no_rung
                const-string v1, "skip no-rung"
                goto :proxma_skip
                :proxma_skip
                invoke-static {v6, v1}, $AUTO_CLAIM->log(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )

        // The completion callback `invoke(Throwable?)`: on a normal completion (null), hand over to the
        // ViewModel. It only calls the public method added above — no private field is touched here.
        val callback = mutableClassDefBy(callbackType.type)
        val callbackInvoke = callback.methods.single {
            it.name == "invoke" && it.parameterTypes == listOf("Ljava/lang/Object;")
        }
        val callbackOwner = callback.fields.single { it.type == ladderViewModel }
        check((callbackInvoke.implementation?.registerCount ?: 0) >= 3) { "unexpected completion callback layout" }
        callbackInvoke.addInstructionsWithLabels(
            0,
            """
                if-nez p1, :proxma_applied_skip
                iget-object v0, p0, ${callback.type}->${callbackOwner.name}:$ladderViewModel
                invoke-virtual {v0}, $ladderViewModel->proxmaOnApplied()V
            """.trimIndent(),
            ExternalLabel("proxma_applied_skip", callbackInvoke.instructions.first()),
        )

        // ---- Result logging (PROXMA_CLAIM success / error), for attempts this patch fired ----
        val claimListeners = mutableListOf<String>()
        val checkInCollectors = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(ladderPackage) && SIMOSA_REWARD_CLAIM_LISTENER in classDef.interfaces) {
                claimListeners += classDef.type
            }
            if (classDef.type.startsWith(checkInPackage) && classDef.methods.any { m ->
                    m.name == "a" && m.parameterTypes == listOf(SIMOSA_API_RESOURCES, "Lkotlin/coroutines/Continuation;") &&
                        m.implementation?.instructions?.any {
                            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "checkin: "
                        } == true
                }
            ) {
                checkInCollectors += classDef.type
            }
        }
        check(claimListeners.size == 1) { "expected one ladder claim listener, found $claimListeners" }
        check(checkInCollectors.size == 1) { "expected one check-in result collector, found $checkInCollectors" }

        mutableClassDefBy(claimListeners.single()).methods.forEach { m ->
            when (m.name) {
                "onDailyRewardSubscriptionSuccess" -> m.addInstructions(
                    0,
                    "invoke-static/range {p1 .. p1}, $AUTO_CLAIM->ladderSuccess(Ljava/lang/Object;)V",
                )
                "onDailyRewardSubscriptionFailed" -> m.addInstructions(
                    0,
                    "invoke-static/range {p1 .. p2}, $AUTO_CLAIM->ladderFailed(Ljava/lang/String;Ljava/lang/String;)V",
                )
            }
        }
        mutableClassDefBy(checkInCollectors.single()).methods
            .single { it.name == "a" && it.parameterTypes.firstOrNull() == SIMOSA_API_RESOURCES }
            .addInstructions(0, "invoke-static/range {p1 .. p1}, $AUTO_CLAIM->checkinResult(Ljava/lang/Object;)V")
    }
}
