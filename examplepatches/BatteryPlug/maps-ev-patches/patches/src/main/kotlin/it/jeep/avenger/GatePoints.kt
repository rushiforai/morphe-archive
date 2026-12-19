package it.jeep.avenger

import app.morphe.patcher.Fingerprint
import org.ungoogled.patches.shared.addInstructionsAtLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/*
 * Points from the project notes (GATES.md, section 3, "Mode L"):
 *   G1 qhn (demo VEM source, top priority in plc): capture its azus; EvBridge puts our VEM with the
 *      live Wh inside it, so plo.a() != null and clpa.ac attaches it to every directions request.
 *   G2 tql (ProjectedCarInfo, stays empty because the private car connection is skipped):
 *      q() (is EV) -> true, d() UNKNOWN -> CAR, f() null connectors -> [MENNEKES, COMBO_2].
 *   G3 awfg.b()/c(): arrival targets at chargers / destination, 0 -> 10 % / 20 %.
 */

/** qhn.e()V: the only method with both demo VEM names. */
internal object DemoVemSourceFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("demo-vemzero", "demo-vemlite"),
)

/** tql.nW(String, PrintWriter): ProjectedCarInfo dump. */
internal object ProjectedCarInfoDumpFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/io/PrintWriter;"),
    strings = listOf("ProjectedCarInfo:"),
)

private fun ClassDef.method0(name: String, ret: String) = methods.singleOrNull {
    it.name == name && it.parameterTypes.isEmpty() && it.returnType == ret
} ?: throw PatchException("$type.$name()$ret not found; Maps changed")

private fun BytecodePatchContext.projectedCarInfo(): ClassDef {
    val c = ProjectedCarInfoDumpFingerprint.classDef
    if (c.type != "Ltql;" || !c.interfaces.contains("Lpkr;")) throw PatchException("ProjectedCarInfo is not tql/pkr")
    return c
}

/** Before every return of [method]: vR = EvBridge.[ext](vR) (object or int). */
internal fun MutableMethod.filterReturns(ext: String, isObject: Boolean, castTo: String? = null) {
    val op = if (isObject) Opcode.RETURN_OBJECT else Opcode.RETURN
    val sites = implementation!!.instructions.withIndex().filter { it.value.opcode == op }
    if (sites.isEmpty()) throw PatchException("$this: no ${op.name}")
    sites.reversed().forEach { (index, insn) ->
        val r = (insn as OneRegisterInstruction).registerA
        val smali = if (isObject) {
            "invoke-static/range { v$r .. v$r }, $EV_BRIDGE->$ext(Ljava/lang/Object;)Ljava/lang/Object;\n" +
                "move-result-object v$r" + (castTo?.let { "\ncheck-cast v$r, $it" } ?: "")
        } else {
            "invoke-static/range { v$r .. v$r }, $EV_BRIDGE->$ext(I)I\nmove-result v$r"
        }
        addInstructionsAtLabel(index, smali) // labelled returns are jump targets
    }
}

/** invoke-static {p0}, EvBridge.[ext](Object) before the single unlabelled return-void. */
internal fun MutableMethod.endHook(ext: String, what: String) {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
    if (returns.size != 1 || returns[0].value.location.labels.isNotEmpty()) {
        throw PatchException("$what: unexpected return layout")
    }
    addInstructions(returns[0].index, "invoke-static/range { p0 .. p0 }, $EV_BRIDGE->$ext(Ljava/lang/Object;)V")
}

internal object GatePoints {
    /** Boolean force points (EvBridge.gateN): G2 tql.q() -> true. */
    val points: List<ForcePoint> = listOf(
        ForcePoint(id = "G2_projected_car_is_ev", description = "tql.q(): projected car is an EV") {
            val m = mutableClassDefBy(projectedCarInfo()).methods.single {
                it.name == "q" && it.parameterTypes.isEmpty() && it.returnType == "Z"
            }
            m to m.booleanReturnSites()
        },
    )

    /** Non-boolean points: G1, G2 (d, f), G3. */
    fun BytecodePatchContext.applyOthers() {
        // G1: capture qhn (its azus is field f).
        val qhn = DemoVemSourceFingerprint.classDef
        if (qhn.type != "Lqhn;" || !qhn.interfaces.contains("Lplo;")) throw PatchException("demo VEM source is not qhn/plo")
        if (qhn.fields.none { it.name == "f" && it.type == "Lazus;" }) throw PatchException("qhn.f:azus not found")
        mutableClassDefBy(qhn).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lazus;", "Lazqf;", "Laytp;", "Lcumz;")
        }?.let { ctor ->
            val returns = ctor.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (returns.size != 1 || returns[0].value.location.labels.isNotEmpty()) {
                throw PatchException("qhn.<init>: unexpected return layout")
            }
            ctor.endHook("onDemoSource", "qhn.<init>")
        } ?: throw PatchException("qhn(azus, azqf, aytp, cumz) not found")
        classDefBy("Lrxc;").methods.singleOrNull {
            it.name == "ci" && it.parameterTypes.map(CharSequence::toString) == listOf("Lcbrq;", "I") && it.returnType == "Lcbrq;"
        } ?: throw PatchException("rxc.ci(cbrq, int) not found")

        // G2: tql.d() / f().
        val tql = mutableClassDefBy(projectedCarInfo())
        tql.method0("d", "Lplq;")
        tql.method0("f", "Lcom/google/common/collect/ImmutableList;")
        val plq = classDefBy("Lplq;")
        if (plq.fields.count { it.type == "Lplq;" } < 4) throw PatchException("plq enum changed")
        tql.methods.single { it.name == "d" && it.parameterTypes.isEmpty() }.filterReturns("carType", true, "Lplq;")
        tql.methods.single { it.name == "f" && it.parameterTypes.isEmpty() }
            .filterReturns("connectorTypes", true, "Lcom/google/common/collect/ImmutableList;")
        tql.method0("g", "Lcom/google/common/collect/ImmutableList;")
        tql.methods.single { it.name == "g" && it.parameterTypes.isEmpty() }
            .filterReturns("fuelTypes", true, "Lcom/google/common/collect/ImmutableList;")
        if (tql.fields.none { it.name == "c" && it.type == "Lbnjr;" }) throw PatchException("tql.c:bnjr (carInfoLoaded) not found")
        tql.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Landroid/app/Application;", "Lcqvj;", "Lcarw;", "Lakqm;", "Lbgyq;", "Lbdfk;",
            )
        }?.endHook("onProjectedCarInfo", "tql.<init>") ?: throw PatchException("tql constructor changed")

        // G5: projection lifecycle (akvk, merged class): capture for logging only.
        mutableClassDefBy("Lakvk;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lpxq;", "Lpji;", "Lcumz;")
        }?.endHook("onLifecycle", "akvk.<init>") ?: throw PatchException("akvk(pxq, pji, cumz) not found")

        // G3: awfg.b() / c().
        val awfg = mutableClassDefBy("Lawfg;")
        awfg.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Laylx;", "Lbdqe;", "Lakvk;", "Lazqf;", "Lbvgo;", "Layue;", "Ljava/util/concurrent/Executor;",
            )
        } ?: throw PatchException("awfg constructor changed")
        awfg.methods.single { it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "I" }
            .filterReturns("chargerArrivalPct", false)
        awfg.methods.single { it.name == "c" && it.parameterTypes.isEmpty() && it.returnType == "I" }
            .filterReturns("destinationArrivalPct", false)
    }
}
