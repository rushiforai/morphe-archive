package it.jeep.avenger

import app.morphe.patcher.Fingerprint
import org.ungoogled.patches.shared.addInstructionsAtLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

/*
 * Avenger EV battery bridge (GPL-3.0) for Google Maps 26.44.06.1006895251.
 *
 * Maps' "VemZero" mode (manual battery entry, see ANALISI.md) is driven from outside:
 *   - aytv (BatteryLevelRepository) and azus (current VEM holder) are captured by their constructors;
 *   - EvBridge (extensions/avenger) receives it.jeep.avenger.EV_STATE from the companion app and
 *     calls aytv.d(wh) and azus.e(ayse(own VEM));
 *   - pjd's VemZero switch (ajlq.f) is forced on, and pjd's "VEM from vehicle profile" branch
 *     keeps our VEM instead of clearing it when no Google vehicle profile matches.
 *
 * Obfuscated names are pinned to 26.44.06, but every one is checked by a fingerprint (string /
 * signature / instruction shape) before anything is changed: any mismatch fails the patch.
 *
 * More "force true" points (GATES.md) go in FORCE_POINTS below: one entry per point.
 */

internal const val EV_BRIDGE = "Lit/jeep/avenger/maps/EvBridge;"

private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Method.insns() = implementation?.instructions?.toList() ?: throw PatchException("$this has no body")

private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

// ------------------------------------------------------------------------------------------ fingerprints

/** aytv.d(int): BatteryLevelRepository.setBatteryLevel, identified by its own log message. */
internal object BatteryRepoSetLevelFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf(
        "Attempted to set battery level when battery level clearing is not inhibited. " +
            "Please call inhibitBatteryLevelClearing before setting the battery level.",
    ),
)

/** aytv.e(): uninhibit, same class; used to confirm c()/e() are the inhibit pair. */
internal object BatteryRepoUninhibitFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Attempted to uninhibit battery level clearing when there are no active inhibitors."),
)

/** ayse.toString(): VehicleEnergyModelWithTimestamp. */
internal object VemWithTimestampToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("VehicleEnergyModelWithTimestamp(providerPackageName="),
)

/** CommonGoogleMapsApplication.attachBaseContext: finds Maps' Application base class. */
internal object MapsApplicationAttachFingerprint : Fingerprint(
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("CommonGoogleMapsApplication.attachBaseContext"),
)

// ------------------------------------------------------------------------------------------ force points

/**
 * One boolean to force. [locate] returns the method and, for each site, the instruction index the
 * gate is inserted before and the register holding the boolean (Z) there. A site must not be a
 * branch target (checked). [value] true -> EvBridge.gateN, false -> EvBridge.denyN.
 */
internal class ForcePoint(
    val id: String,
    val description: String,
    val value: Boolean = true,
    val locate: BytecodePatchContext.() -> Pair<MutableMethod, List<Pair<Int, Int>>>,
)

/** Inserts `vR = EvBridge.gateN(vR)` (or denyN) before [index]. */
private fun MutableMethod.forceBoolean(index: Int, register: Int, slot: Int, value: Boolean, what: String) {
    val name = (if (value) "gate" else "deny") + slot
    addInstructionsAtLabel(
        index,
        """
            invoke-static/range { v$register .. v$register }, $EV_BRIDGE->$name(Z)Z
            move-result v$register
        """.trimIndent(),
    )
}

/** Every return-boolean site of a method returning Z. */
internal fun Method.booleanReturnSites(): List<Pair<Int, Int>> {
    if (returnType != "Z") throw PatchException("$this does not return boolean")
    return insns().withIndex().filter { it.value.opcode == Opcode.RETURN }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
        .also { if (it.isEmpty()) throw PatchException("$this has no return") }
}

/** VemZero mode on: pjd (default branch) `ajlq.f.f(Boolean.valueOf(z))` -> always TRUE. */
private val vemZeroModePoint = ForcePoint(
    id = "vemzero_mode",
    description = "pjd default branch: isCarVemZeroModeEnabled (ajlq.f) always true",
) {
    val method = vemFlowMethod()
    val insns = method.insns()
    val fieldRead = insns.indexOfFirst {
        it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == "Lajlq;" && f.name == "f" } == true
    }
    if (fieldRead < 0 || insns.count { it.fieldRef()?.definingClass == "Lajlq;" } != 1) {
        throw PatchException("pjd: expected exactly one ajlq.f read")
    }
    // ... iget-object pX, Lpjd;->a ; invoke-static {vZ}, Boolean.valueOf(Z) ; move-result-object ; check-cast Lajlq ;
    //     iget-object Lajlq;->f ; invoke-interface Lcutq;->f(Object)
    val setCall = insns.drop(fieldRead).indexOfFirst {
        it.methodRef()?.let { m -> m.definingClass == "Lcutq;" && m.name == "f" } == true
    }
    if (setCall != 1) throw PatchException("pjd: ajlq.f is not followed by MutableStateFlow.setValue")
    val valueOf = (fieldRead - 1 downTo maxOf(0, fieldRead - 4)).firstOrNull {
        insns[it].methodRef()?.let { m -> m.definingClass == "Ljava/lang/Boolean;" && m.name == "valueOf" } == true
    } ?: throw PatchException("pjd: no Boolean.valueOf(Z) before ajlq.f")
    method to listOf(valueOf to insns[valueOf].registers().single())
}

/**
 * Further points (from gates/GATES.md). Each entry needs only a locate block; a slot (gateN/denyN)
 * is assigned in declaration order. Keep entries pinned to a string or unique signature.
 */
internal val FORCE_POINTS: List<ForcePoint> by lazy { listOf(vemZeroModePoint) + GatePoints.points }

// ------------------------------------------------------------------------------------------ helpers

/** pjd.a(Object, cueq): the merged flow-collector lambda holding both VEM branches. */
private fun BytecodePatchContext.vemFlowMethod(): MutableMethod {
    val method = mutableClassDefBy("Lpjd;").methods.singleOrNull {
        it.name == "a" && it.returnType == "Ljava/lang/Object;" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "Lcueq;")
    } ?: throw PatchException("pjd.a(Object, cueq) not found; Maps changed")
    val insns = method.insns()
    val ok = insns.any { it.opcode == Opcode.INSTANCE_OF && (it as ReferenceInstruction).reference.toString() == "Lqit;" } &&
        insns.any { it.fieldRef()?.let { f -> f.definingClass == "Lqhw;" && f.type == "Lazus;" } == true } &&
        insns.any { it.methodRef()?.let { m -> m.definingClass == "Lrxc;" && m.name == "ch" } == true }
    if (!ok) throw PatchException("pjd.a is no longer the VemZero / vehicle-profile collector")
    return method
}

private fun ClassDef.requireMethod(name: String, params: List<String>, ret: String, static: Boolean = false) {
    methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == params && it.returnType == ret &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) == static
    } ?: throw PatchException("$type.$name(${params.joinToString("")})$ret not found; Maps changed")
}

private fun MutableMethod.insertBeforeReturnVoid(smali: String, what: String) {
    val returns = insns().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
    if (returns.size != 1) throw PatchException("$what: expected one return-void, found ${returns.size}")
    val index = returns.single().index
    // Jumps to a labelled return-void would skip instructions inserted before it.
    if (implementation!!.instructions[index].location.labels.isNotEmpty()) {
        throw PatchException("$what: return-void is a branch target")
    }
    addInstructions(index, smali)
}

// ------------------------------------------------------------------------------------------ patch

@Suppress("unused")
val avengerEvBatteryBridgePatch = bytecodePatch(
    name = "Avenger EV battery bridge",
    description = "26.44.06.1006895251 only. Receives the Jeep Avenger battery level and energy model from the " +
        "companion app (broadcast it.jeep.avenger.EV_STATE) and feeds them into Maps' EV routing in manual-battery " +
        "(VemZero) mode, which is forced on, so Maps shows the battery on arrival and plans charging stops.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(carHardwarePermissionsPatch)
    extendWith("extensions/avenger.mpe")

    // No public default on purpose: every build gets its own secret, so other apps cannot feed fake levels or models.
    val token by stringOption(
        key = "token",
        default = null,
        title = "Companion token (required)",
        description = "Private shared secret, at least 16 characters (letters, digits, - _ .). Maps ignores " +
            "EV_STATE broadcasts whose \"token\" extra differs. Use a random value and set the same in the companion app.",
        required = true,
    ) { it != null && it.length >= 16 && it.all { c -> c.isLetterOrDigit() || c in "-_." } && it != "avenger" }

    val forceVemZero by booleanOption(
        key = "forceVemZero",
        default = false,
        title = "Force VemZero mode",
        description = "Old plan (manual-battery mode): force isCarVemZeroModeEnabled on and keep our VEM in the VemZero " +
            "source. Off by default: the live-VEM mode (GATES.md G1) is used instead.",
    )

    execute {
        // ---- extension sanity: every hook target exists.
        val bridge = classDefBy(EV_BRIDGE)
        listOf(
            Triple("init", listOf("Landroid/content/Context;"), "V"),
            Triple("onBatteryRepository", listOf("Ljava/lang/Object;"), "V"),
            Triple("onVemHolder", listOf("Ljava/lang/Object;"), "V"),
            Triple("pickVem", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;"),
            Triple("onProjectedCarInfo", listOf("Ljava/lang/Object;"), "V"),
            Triple("onLifecycle", listOf("Ljava/lang/Object;"), "V"),
            Triple("fuelTypes", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;"),
            Triple("onDemoSource", listOf("Ljava/lang/Object;"), "V"),
            Triple("carType", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;"),
            Triple("connectorTypes", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;"),
            Triple("chargerArrivalPct", listOf("I"), "I"),
            Triple("destinationArrivalPct", listOf("I"), "I"),
        ).forEach { (n, p, r) -> bridge.requireMethod(n, p, r, static = true) }

        // ---- token option -> EvBridge.configuredToken()
        mutableClassDefBy(EV_BRIDGE).methods.single { it.name == "configuredToken" }.apply {
            val secret = token?.takeIf { it.length >= 16 && it.all { c -> c.isLetterOrDigit() || c in "-_." } }
                ?: throw PatchException("Patch option \"token\" is required: set a random value of at least 16 characters")
            val idx = insns().indexOfFirst { it.stringRef() == "__MAPS_EV_TOKEN_UNSET__" }
            if (idx < 0) throw PatchException("EvBridge.configuredToken() layout changed")
            val reg = (insns()[idx] as OneRegisterInstruction).registerA
            replaceInstruction(idx, "const-string v$reg, \"$secret\"")
        }

        // ---- Maps classes the extension reaches by reflection: verify the pinned names.
        val repoClass = BatteryRepoSetLevelFingerprint.classDef
        if (repoClass.type != "Laytv;" || BatteryRepoUninhibitFingerprint.classDef.type != "Laytv;" ||
            BatteryRepoSetLevelFingerprint.method.name != "d" || BatteryRepoUninhibitFingerprint.method.name != "e"
        ) {
            throw PatchException("BatteryLevelRepository is not aytv.d/e; Maps changed")
        }
        repoClass.requireMethod("c", emptyList(), "V") // inhibitBatteryLevelClearing (increments f)
        if (!repoClass.interfaces.contains("Laytp;")) throw PatchException("aytv no longer implements aytp")

        val vemTsClass = VemWithTimestampToStringFingerprint.classDef
        if (vemTsClass.type != "Layse;") throw PatchException("VehicleEnergyModelWithTimestamp is not ayse; Maps changed")
        vemTsClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Lcbrq;", "Lbgrt;")
        } ?: throw PatchException("ayse(String, cbrq, bgrt) not found")

        classDefBy("Lbgrt;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lj\$/time/Duration;", "I") &&
                AccessFlags.PUBLIC.isSet(it.accessFlags)
        } ?: throw PatchException("bgrt(Duration, int) stopwatch constructor not found")

        classDefBy("Lcbrq;").let { cbrq ->
            if (cbrq.superclass != "Lcnbu;") throw PatchException("cbrq is not a cnbu (GeneratedMessageLite)")
            cbrq.fields.singleOrNull {
                it.name == "a" && it.type == "Lcbrq;" && AccessFlags.STATIC.isSet(it.accessFlags)
            } ?: throw PatchException("cbrq.a default instance not found")
        }
        classDefBy("Lcnbu;").requireMethod("parseFrom", listOf("Lcnbu;", "[B"), "Lcnbu;", static = true)

        val holderClass = mutableClassDefBy("Lazus;")
        holderClass.requireMethod("e", listOf("Layse;"), "V")
        holderClass.requireMethod("a", emptyList(), "Lcbrq;")

        // ---- 1. capture aytv
        repoClass.let { mutableClassDefBy(it) }.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lajlq;", "Lcumz;", "Ljava/util/concurrent/ScheduledExecutorService;", "Lqoz;", "Lblrr;")
        }?.insertBeforeReturnVoid(
            "invoke-static { p0 }, $EV_BRIDGE->onBatteryRepository(Ljava/lang/Object;)V",
            "aytv.<init>",
        ) ?: throw PatchException("aytv.<init>(ajlq, cumz, ScheduledExecutorService, qoz, blrr) not found")

        // ---- 2. capture azus (the VEM-holder constructor of this R8-merged class only)
        holderClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lbzkm;", "Lcumz;")
        }?.apply {
            // Fingerprint: field b = cuul.a(null) (MutableStateFlow<ayse?>), plus the Boolean.TRUE flow.
            val i = insns()
            if (i.none { it.methodRef()?.let { m -> m.definingClass == "Lcuul;" && m.name == "a" } == true } ||
                i.none { it.fieldRef()?.let { f -> f.definingClass == "Ljava/lang/Boolean;" && f.name == "TRUE" } == true }
            ) {
                throw PatchException("azus(bzkm, cumz) is no longer the VEM holder")
            }
            insertBeforeReturnVoid("invoke-static { p0 }, $EV_BRIDGE->onVemHolder(Ljava/lang/Object;)V", "azus.<init>")
        } ?: throw PatchException("azus(bzkm, cumz) not found")

        // ---- 2b. car sensors (AA head unit): log every CarSensorEvent (besy = CarSensorManager handler),
        // and let EvBridge add listeners for fuel/energy/odometer/environment to pyi (Maps' sensor hub).
        mutableClassDefBy("Lbesy;").methods.singleOrNull {
            it.name == "handleMessage" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Message;")
        }?.addInstructions(0, "invoke-static { p1 }, $EV_BRIDGE->onCarSensorMessage(Landroid/os/Message;)V")
            ?: throw PatchException("besy.handleMessage not found")
        mutableClassDefBy("Lpyi;").also { pyi ->
            if (pyi.fields.none { it.name == "c" && it.type == "Lctgf;" }) throw PatchException("pyi.c (ctgf) not found")
        }.methods.filter { it.name == "<init>" }.singleOrNull()
            ?.insertBeforeReturnVoid("invoke-static { p0 }, $EV_BRIDGE->onSensorHub(Ljava/lang/Object;)V", "pyi.<init>")
            ?: throw PatchException("pyi.<init> not found")

        // ---- 3. pjd: keep our VEM where Maps would set the profile's VEM or null (VemZero mode only).
        if (forceVemZero == true) vemFlowMethod().apply {
            val sites = insns().withIndex().filter {
                it.value.opcode == Opcode.INVOKE_VIRTUAL && it.value.methodRef()?.let { m ->
                    m.definingClass == "Lazus;" && m.name == "e" && m.parameterTypes.map(CharSequence::toString) == listOf("Layse;")
                } == true
            }
            if (sites.size != 3) throw PatchException("pjd: expected 3 azus.e(ayse) calls, found ${sites.size}")
            // Insert from the last one so earlier indices stay valid.
            sites.reversed().forEach { (index, insn) ->
                if (implementation!!.instructions[index].location.labels.isNotEmpty()) throw PatchException("pjd: azus.e at $index is a branch target")
                val reg = insn.registers()[1]
                addInstructions(
                    index,
                    """
                        invoke-static/range { v$reg .. v$reg }, $EV_BRIDGE->pickVem(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$reg
                        check-cast v$reg, Layse;
                    """.trimIndent(),
                )
            }
        }

        // ---- 4. force points (VemZero mode + GATES.md)
        var gateSlot = 0
        var denySlot = 0
        FORCE_POINTS.filter { forceVemZero == true || it.id != "vemzero_mode" }.forEach { point ->
            val slot = if (point.value) gateSlot++ else denySlot++
            if ((point.value && slot > 15) || (!point.value && slot > 7)) throw PatchException("Out of EvBridge gate slots")
            val (method, sites) = point.locate(this)
            if (sites.isEmpty()) throw PatchException("${point.id}: no sites")
            // Highest index first so inserted instructions do not shift pending sites.
            sites.sortedByDescending { it.first }.forEach { (index, register) ->
                method.forceBoolean(index, register, slot, point.value, point.id)
            }
        }

        // ---- 4a. manual battery: without forceVemZero, VemZero mode follows EvBridge.manualMode()
        // (no companion broadcast in 10 min) so Maps shows its own "Add current battery" prompt.
        if (forceVemZero != true) {
            val (method, sites) = vemZeroModePoint.locate(this)
            sites.sortedByDescending { it.first }.forEach { (index, register) ->
                method.addInstructionsAtLabel(
                    index,
                    """
                        invoke-static/range { v$register .. v$register }, $EV_BRIDGE->vemZero(Z)Z
                        move-result v$register
                    """.trimIndent(),
                )
            }
        }

        // ---- 4a'. "Add current battery" card (swx.a: azfu.b(..) && !h && state is aytm): also on in
        // EvBridge manual mode, whatever the other projection flags say.
        run {
            val m = mutableClassDefBy("Lswx;").methods.single { it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Ltgf;") }
            val ins = m.insns()
            val call = ins.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "Lazfu;" && r.name == "b" && r.returnType == "Z" } == true }
            if (call < 0 || ins[call + 1].opcode != Opcode.MOVE_RESULT) throw PatchException("swx: azfu.b(ZZZ)Z not found")
            val reg = (ins[call + 1] as OneRegisterInstruction).registerA
            m.addInstructionsAtLabel(
                call + 2,
                """
                    invoke-static/range { v$reg .. v$reg }, $EV_BRIDGE->promptGate(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // ---- 4a3. AA prenav battery row (sld -> sjm, click = sjl.onClick): in manual mode make the row
        // focusable (p10) and tappable (p12, "isTappable") and open Maps' own start-battery editor
        // (rqp.e(uvu, qlo, Runnable) -> qls "Set starting battery" -> aytv) instead of the charging-stop flow.
        mutableClassDefBy("Lrqp;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lplo;", "Lsiy;", "Laytp;")
        }?.insertBeforeReturnVoid("invoke-static { p0 }, $EV_BRIDGE->onBatteryEditor(Ljava/lang/Object;)V", "rqp.<init>(plo,siy,aytp)")
            ?: throw PatchException("rqp(plo, siy, aytp) not found")
        mutableClassDefBy("Lsjm;").methods.single { it.name == "<init>" && it.parameterTypes.size == 12 }.addInstructions(
            0,
            """
                invoke-static { p10 }, $EV_BRIDGE->rowClickable(Z)Z
                move-result p10
                invoke-static { p12 }, $EV_BRIDGE->rowClickable(Z)Z
                move-result p12
            """.trimIndent(),
        )
        mutableClassDefBy("Lsjl;").also { c ->
            if (c.fields.none { it.type == "Luvu;" } || c.fields.none { it.type == "Lsoy;" }) throw PatchException("sjl is not the battery row listener")
        }.methods.single { it.name == "onClick" }.addInstructions(
            0,
            """
                invoke-static { p0 }, $EV_BRIDGE->batteryRowClick(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :avenger_continue
                return-void
                :avenger_continue
                nop
            """.trimIndent(),
        )

        // ---- 4a4. Phone directions sheet ("56% on arrival / Start with N% charge", vzp/zlg): the start level
        // comes from wqz.a(), which falls back to a fixed 90. Return the level really used for the estimate.
        mutableClassDefBy("Lwqz;").methods.singleOrNull {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }?.let { m ->
            val returns = m.insns().withIndex().filter { it.value.opcode == Opcode.RETURN }
            if (returns.isEmpty()) throw PatchException("wqz.a()I has no return")
            returns.reversed().forEach { (index, insn) ->
                val reg = (insn as OneRegisterInstruction).registerA
                m.addInstructionsAtLabel(
                    index,
                    """
                        invoke-static/range { v$reg .. v$reg }, $EV_BRIDGE->departurePct(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        } ?: throw PatchException("wqz.a()I not found; Maps changed")

        // ---- 4a5. Charging stops when guidance would start by itself (navigation intent, recent destination):
        // sth.a returns 1 ("do not start") when the server says charging is needed; add the same answer for a
        // level typed by hand (EvBridge.holdAutoStart), so the route card stays and ssw plans the stops.
        mutableClassDefBy("Lsth;").methods.singleOrNull {
            it.name == "a" && it.returnType == "I" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lsth;", "Lrft;")
        }?.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EV_BRIDGE->holdAutoStart(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :avenger_start_ok
                const/4 v0, 0x1
                return v0
                :avenger_start_ok
                nop
            """.trimIndent(),
        ) ?: throw PatchException("sth.a(sth, rft)I not found; Maps changed")

        // ---- 4a6. Trip planner switch: ssw.k / thv.k are Maps' automatic charging-stop planners on the car screen
        // (which one runs depends on a server flag). Planner off: state "charging removed" and leave k at once.
        listOf("Lssw;" to "Lsst;", "Lthv;" to "Lths;").forEach { (mgr, arg) ->
            mutableClassDefBy(mgr).methods.singleOrNull {
                it.name == "k" && it.parameterTypes.map(CharSequence::toString) == listOf(arg, "Lcueq;")
            }?.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $EV_BRIDGE->plannerSkip(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :avenger_planner_on
                    sget-object v0, Lcucl;->a:Lcucl;
                    return-object v0
                    :avenger_planner_on
                    nop
                """.trimIndent(),
            ) ?: throw PatchException("$mgr.k($arg, cueq) not found; Maps changed")
        }

        // ---- 4a8. EV payment networks (the only charging-network filter Maps' stop planner has): server flag
        // aozl.ao() forced on; avrh (the service) handed to EvBridge, which keeps it started and sets the preference.
        mutableClassDefBy("Laozl;").methods.singleOrNull { it.name == "ao" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            ?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("aozl.ao()Z not found; Maps changed")
        mutableClassDefBy("Lavrh;").methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 6 }
            ?.let { m ->
                // Right after super(): later in the constructor p0 is reused for another object.
                val sup = m.insns().indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
                if (sup < 0) throw PatchException("avrh.<init>: no super() call")
                m.addInstructions(sup + 1, "invoke-static { p0 }, $EV_BRIDGE->onPaymentNetworks(Ljava/lang/Object;)V")
            } ?: throw PatchException("avrh.<init> not found; Maps changed")

        // ---- 4a9. Preferred network also for requests that never ask for it (phone "Add charging", yhx.a;
        // first attempt on the car, qwj): aysa(int, boolean enablePaymentFiltering, ..., int defaultsMask).
        mutableClassDefBy("Laysa;").methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 8 }
            ?.addInstructions(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $EV_BRIDGE->networkFilter(Z)Z
                    move-result p2
                    invoke-static/range { p8 .. p8 }, $EV_BRIDGE->networkMask(I)I
                    move-result p8
                """.trimIndent(),
            ) ?: throw PatchException("aysa.<init>(8) not found; Maps changed")

        // ---- 4a10. Toll prices: Maps asks the server for them only when ClientParameters cpwj.h/i/j are on
        // (off in Europe). Force every read of those three flags in the request builders yff.n and yff.a.
        // Showing the price needs nothing: the car card row (sko) prints it when the server sends one.
        listOf("n" to listOf("Lcqlj;", "Lckbl;", "I", "Z"), "a" to listOf("Lcqjz;")).forEach { (name, params) ->
            val m = mutableClassDefBy("Lyff;").methods.singleOrNull {
                it.name == name && it.parameterTypes.map(CharSequence::toString) == params
            } ?: throw PatchException("yff.$name not found; Maps changed")
            val reads = m.insns().withIndex().filter { (_, i) ->
                i.opcode == Opcode.IGET_BOOLEAN && i.fieldRef()?.let { f ->
                    f.definingClass == "Lcpwj;" && f.name in setOf("h", "i", "j")
                } == true
            }
            if (reads.isEmpty()) throw PatchException("yff.$name: no cpwj.h/i/j reads; Maps changed")
            reads.reversed().forEach { (index, insn) ->
                val reg = (insn as TwoRegisterInstruction).registerA
                m.addInstructions(index + 1, "const/16 v$reg, 0x1")
            }
        }

        // ---- 4a11. Charging-time callouts on the map ("⚡ 31 min"): Maps hides them when the route has more
        // than 8 charging stops (ahdx.i = ycj.k() > 8). A 50 kWh car on a long trip passes that easily: never hide.
        mutableClassDefBy("Lahdx;").methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 6 }
            ?.insertBeforeReturnVoid("const/4 v1, 0x0\niput-boolean v1, p0, Lahdx;->i:Z", "ahdx.<init>")
            ?: throw PatchException("ahdx.<init>(6) not found; Maps changed")

        // ---- 4a12. Toll estimate of ours (the server sends no price for ES/FR/IT): computed when a route is
        // built (ycj.<init>), shown by the car card through rhf.t(rfu) and by the phone trip card (wfn.d).
        mutableClassDefBy("Lycj;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lyce;")
        }?.let { m ->
            val rets = m.insns().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (rets.size != 1) throw PatchException("ycj.<init>(yce): expected one return-void, found ${rets.size}")
            // The return-void is a branch target: insert at the label so jumps run the hook too.
            m.addInstructionsAtLabel(rets.single().index, "invoke-static/range { p0 .. p0 }, $EV_BRIDGE->onRoute(Ljava/lang/Object;)V")
        } ?: throw PatchException("ycj.<init>(yce) not found; Maps changed")
        mutableClassDefBy("Lrhf;").methods.singleOrNull {
            it.name == "t" && it.parameterTypes.map(CharSequence::toString) == listOf("Lrfu;") && it.returnType == "Ljava/util/List;"
        }?.addInstructions(
            0,
            """
                invoke-static { p0 }, $EV_BRIDGE->tollOverride(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                if-eqz v0, :avenger_toll_maps
                return-object v0
                :avenger_toll_maps
                nop
            """.trimIndent(),
        ) ?: throw PatchException("rhf.t(rfu) not found; Maps changed")
        mutableClassDefBy("Lwfn;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/app/Activity;", "Lyag;", "Lcjcb;", "Lbwgj;")
        }?.insertBeforeReturnVoid(
            """
                iget-object v2, p0, Lwfn;->d:Ljava/lang/String;
                invoke-static { p3, v2 }, $EV_BRIDGE->phoneToll(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                iput-object v2, p0, Lwfn;->d:Ljava/lang/String;
            """.trimIndent(),
            "wfn.<init>",
        ) ?: throw PatchException("wfn.<init> not found; Maps changed")

        // ---- 4a13. Phone: toll estimate appended to the trip card's battery notice (wfd), which stays visible
        // on long trips where Maps drops its toll notice from the row.
        mutableClassDefBy("Lwfd;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lzlf;", "Lcqsl;")
        }?.let { m ->
            // Right after super(): the parameter registers are reused later in the constructor.
            val sup = m.insns().indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
            if (sup < 0) throw PatchException("wfd.<init>: super() not found")
            m.addInstructions(
                sup + 1,
                "invoke-static/range { p0 .. p2 }, $EV_BRIDGE->phoneBatteryNoticeRoute3(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        } ?: throw PatchException("wfd.<init>(zlf,cqsl) not found; Maps changed")
        mutableClassDefBy("Lwfd;").methods.singleOrNull {
            it.name == "g" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/CharSequence;"
        }?.let { m ->
            // g() has one register: wrap the value right before each return-object.
            val rets = m.insns().withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
            if (rets.isEmpty()) throw PatchException("wfd.g(): no return-object")
            rets.sortedByDescending { it.first }.forEach { (index, reg) ->
                m.addInstructionsAtLabel(
                    index,
                    """
                        invoke-static/range { v$reg .. v$reg }, $EV_BRIDGE->phoneBatteryNotice(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        } ?: throw PatchException("wfd.g() not found; Maps changed")

        // ---- 4a15. Phone: keep the directions request state (wqz) so a battery change made in our dialog
        // restarts the route on screen. Hook right after super(): parameter registers are reused later.
        mutableClassDefBy("Lwqz;").methods.filter { it.name == "<init>" }.also {
            if (it.size != 1) throw PatchException("wqz: expected one constructor, found ${it.size}")
        }.single().let { m ->
            val sup = m.insns().indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
            if (sup < 0) throw PatchException("wqz.<init>: super() not found")
            m.addInstructions(sup + 1, "invoke-static/range { p0 .. p0 }, $EV_BRIDGE->onDirectionsState(Ljava/lang/Object;)V")
        }

        // ---- 4a16. Phone, expanded directions sheet: "This route has tolls." gets our estimate. xlo is a
        // merged class of text getters ($cid picks the getter); v0 is its only local, free at the start.
        mutableClassDefBy("Lxlo;").methods.singleOrNull {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Lbhhr;") &&
                it.returnType == "Ljava/lang/Object;"
        }?.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EV_BRIDGE->sheetToll(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :avenger_sheet_maps
                return-object v0
                :avenger_sheet_maps
                nop
            """.trimIndent(),
        ) ?: throw PatchException("xlo.a(bhhr) not found; Maps changed")

        // ---- 4a14. Phone: "Auto elettrica" in the three-dot menu of the directions screen. bclc wraps
        // android.widget.PopupMenu; our item is added right before PopupMenu.show().
        run {
            var hooked = 0
            mutableClassDefBy("Lbclc;").methods.forEach { m ->
                if (m.implementation == null) return@forEach
                val sites = m.insns().withIndex().filter {
                    val r = it.value.methodRef()
                    r != null && r.definingClass == "Landroid/widget/PopupMenu;" && r.name == "show"
                }.map { it.index to it.value.registers().first() }
                sites.sortedByDescending { it.first }.forEach { (index, reg) ->
                    m.addInstructionsAtLabel(
                        index,
                        "invoke-static/range { v$reg .. v$reg }, $EV_BRIDGE->onPopupMenu(Ljava/lang/Object;)V",
                    )
                    hooked++
                }
            }
            if (hooked == 0) throw PatchException("bclc: PopupMenu.show() not found; Maps changed")
        }

        // ---- 4a7. Car screen, Maps' Settings (gear): append our rows "Trip planner" and "Batteria attuale"
        // to the list built in tyj.a(rgr) (stored into tyi.a).
        mutableClassDefBy("Ltyj;").methods.singleOrNull {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Lrgr;")
        }?.let { m ->
            val puts = m.insns().withIndex().filter { (_, i) ->
                i.opcode == Opcode.IPUT_OBJECT && i.fieldRef()?.let { f ->
                    f.definingClass == "Ltyi;" && f.name == "a" && f.type == "Lcom/google/common/collect/ImmutableList;"
                } == true
            }
            if (puts.size != 1) throw PatchException("tyj.a: expected one iput of tyi.a, found ${puts.size}")
            val (index, insn) = puts.single()
            val reg = (insn as TwoRegisterInstruction).registerA
            m.addInstructionsAtLabel(
                index,
                """
                    invoke-static/range { v$reg .. v$reg }, $EV_BRIDGE->settingsRows(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                    check-cast v$reg, Lcom/google/common/collect/ImmutableList;
                """.trimIndent(),
            )
            m.addInstructions(0, "invoke-static/range { p0 .. p1 }, $EV_BRIDGE->onSettingsBuild(Ljava/lang/Object;Ljava/lang/Object;)V")
        } ?: throw PatchException("tyj.a(rgr) not found; Maps changed")

        // ---- 4b. GATES.md non-boolean points (G1 qhn, G2 tql, G3 awfg)
        with(GatePoints) { applyOthers() }

        // ---- 5. start EvBridge from the Application's onCreate (end of it, after Maps' own setup).
        val appBase = MapsApplicationAttachFingerprint.classDef
        val mapsApp = classDefBy("Lcom/google/android/apps/gmm/base/app/GoogleMapsApplication;")
        // GoogleMapsApplication -> nsn (final onCreate) -> ... -> CommonGoogleMapsApplication
        var onCreateClass: ClassDef? = mapsApp
        var onCreate: Method? = null
        while (onCreateClass != null && onCreate == null) {
            onCreate = onCreateClass.methods.singleOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (onCreate == null) onCreateClass = onCreateClass.superclass?.let { classDefByOrNull(it) }
        }
        if (onCreate == null || onCreateClass == null) throw PatchException("Maps Application.onCreate not found")
        // Must be at or below the attachBaseContext class in the hierarchy (sanity: it is Maps' Application).
        run {
            var c: ClassDef? = onCreateClass
            while (c != null && c.type != appBase.type) c = c.superclass?.let { classDefByOrNull(it) }
            if (c == null) throw PatchException("${onCreateClass.type} does not extend ${appBase.type}")
        }
        mutableClassDefBy(onCreateClass).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.insertBeforeReturnVoid(
            "invoke-static { p0 }, $EV_BRIDGE->init(Landroid/content/Context;)V",
            "${onCreateClass.type}.onCreate",
        )
    }
}
