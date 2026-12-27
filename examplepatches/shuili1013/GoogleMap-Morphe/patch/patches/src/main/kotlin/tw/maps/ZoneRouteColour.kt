package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val LINE = "Ltw/maps/ZoneRouteLine;"

/**
 * Colours the route inside average speed zones; tw.maps.ZoneRouteLine does the work. In Maps 26.49 names:
 *  - ahvm.d cuts the line of a route where ahwb.c says its style changes (ahvl): there the zones are put in, as styles
 *    with a number of ours. That goes for the phone and the car, and for both kinds of styles (blor and bktg).
 *  - blfv.b and blfv.e look a number up in the table of styles a map has: ours are Maps' own in another colour.
 *  - blfh joins a table with the kind of map it is for, which tells night from day.
 *  - buuj.k makes a line for the map's renderer: by bkri.b the native one (blql), which knows no number of ours, or the
 *    Java one (blqd), which looks up in blfv. ZoneRouteLine asks the same before it gives a number.
 *  - For the native one the zones get a style in full (blos), which blpv.f writes into the line, there with Maps' own
 *    number for the part driven.
 *  - ahwb.k makes a line for something passed in, which may be another map's: that gets none of ours.
 *  - ahwb.h is asked only on the way to a renderer that does not look styles up in blfv: there ours are taken back.
 */
internal fun BytecodePatchContext.zoneRouteColour() {
    checkZoneFields()

    val cut = zoneMethod(
        "Lahvm;", "d(Lahvt;ZLjava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Lahyf;)V",
    )
    val steps = cut.implementation!!.instructions.toList()
    val asked = steps.indices.singleOrNull {
        (steps[it] as? ReferenceInstruction)?.reference?.toString() == "Lahvm;->c(Lahvt;ZLahyf;)Ljava/util/List;"
    } ?: throw PatchException("ahvm.d does not ask for the styles once; Maps changed")
    val call = steps[asked] as? FiveRegisterInstruction ?: throw PatchException("ahvm.d uses other registers; Maps changed")
    if (steps[asked + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("ahvm.d drops the styles; Maps changed")
    val changes = (steps[asked + 1] as OneRegisterInstruction).registerA
    val used = setOf(call.registerC, call.registerD, call.registerE, call.registerF, changes)
    // One nothing has been put in yet, so nothing can be read from it later either.
    val maker = (0..15).firstOrNull { free ->
        free !in used && steps.take(asked).none { step ->
            step is OneRegisterInstruction && (step.registerA == free || step.registerA + 1 == free && step.opcode.setsWideRegister())
        }
    } ?: throw PatchException("ahvm.d has no register to spare; Maps changed")
    if (changes > 15) throw PatchException("ahvm.d uses other registers; Maps changed")
    cut.addInstructions(
        asked + 2,
        """
            move-object/from16 v$maker, p0
            invoke-static { v$maker, v${call.registerD}, v${call.registerE}, v$changes }, $LINE->coloured(Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/Object;)Ljava/lang/Object;
            move-result-object v$changes
            check-cast v$changes, Ljava/util/List;
        """,
    )

    for ((signature, passed, taken) in listOf(
        Triple("b(I)Lblgw;", "p0, p1", "Ljava/lang/Object;I"),
        Triple("e(ILctsr;Lblha;)Lblgw;", "p0, p1, p2, p3", "Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;"),
    )) {
        val lookup = zoneMethod("Lblfv;", signature)
        val implementation = lookup.implementation!!
        if (implementation.registerCount - lookup.parameterTypes.size - 1 < 1) throw PatchException("blfv.$signature has no register to spare; Maps changed")
        lookup.addInstructionsWithLabels(
            0,
            """
                invoke-static { $passed }, $LINE->style($taken)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :maps_own
                check-cast v0, Lblgw;
                return-object v0
            """,
            ExternalLabel("maps_own", implementation.instructions.first()),
        )
    }

    val table = zoneMethod("Lblfh;", "<init>(ILblfw;Lblgy;Lbpau;Lbzwd;Lbxcn;)V")
    table.addInstructions(
        table.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
        "invoke-static { p2, p3 }, $LINE->table(Ljava/lang/Object;Ljava/lang/Object;)V",
    )

    val passedOn = zoneMethod("Lahwb;", "k(Lbkit;Lahvt;Z)V")
    if (passedOn.implementation!!.instructions.none { (it as? ReferenceInstruction)?.reference?.toString() == "Lahwb;->l(Lbkit;Lahvt;ZLjava/util/List;)V" }) {
        throw PatchException("ahwb.k makes the line differently; Maps changed")
    }
    passedOn.addInstructions(0, "invoke-static { }, $LINE->elsewhere()V")

    val writes = zoneMethod("Lblpv;", "f(Lbkja;)Lcnrb;")
    val written = writes.implementation!!.instructions.toList()
    if (written.count { it.opcode == Opcode.RETURN_OBJECT } != 1 || written.last().opcode != Opcode.RETURN_OBJECT) {
        throw PatchException("blpv.f ends differently; Maps changed")
    }
    // The register of the styles is used again for what they are written into.
    writes.addInstructions(written.size - 1, "invoke-static { v${(written.last() as OneRegisterInstruction).registerA} }, $LINE->written(Ljava/lang/Object;)V")
    writes.addInstructions(0, "invoke-static { p1 }, $LINE->writes(Ljava/lang/Object;)V")

    // The choice of the renderer must be the one ZoneRouteLine asks for.
    val chooses = zoneMethod("Lbuuj;", "k(Lciii;Lblsn;Lbkix;)Lblqh;").implementation!!.instructions
        .mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
    for (needed in listOf("Lbuuj;->b:Ljava/lang/Object;", "Lbkri;->b()Z", "Lbuuj;->f:Ljava/lang/Object;", "Lblql;", "Lblqd;")) {
        if (needed !in chooses) throw PatchException("buuj.k chooses the renderer without $needed; Maps changed")
    }

    zoneMethod("Lahwb;", "h(Lbkhy;)Lbkhy;").addInstructions(
        0,
        """
            invoke-static { p0 }, $LINE->general(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p0
            check-cast p0, Lbkhy;
        """,
    )
}

private fun BytecodePatchContext.zoneMethod(type: String, signature: String) =
    mutableClassDefBy(type).methods.singleOrNull { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature }
        ?: throw PatchException("$type$signature not found; Maps changed")

/** What ZoneRouteLine reaches by name. */
private fun BytecodePatchContext.checkZoneFields() {
    for ((type, fields) in mapOf(
        "Lahvt;" to mapOf("f" to "Lbkbe;", "h" to "Z"),
        "Lahvl;" to mapOf("a" to "Ljava/lang/Object;", "b" to "Ljava/lang/Object;", "c" to "I"),
        "Lahwb;" to mapOf("e" to "Lahwv;", "l" to "Laiun;", "g" to "Lbkhv;"),
        "Lbuuj;" to mapOf("b" to "Ljava/lang/Object;", "c" to "Ljava/lang/Object;", "f" to "Ljava/lang/Object;"),
        "Lbkri;" to mapOf("a" to "Ljava/lang/Object;", "h" to "Ljava/lang/Object;"),
        "Lbkui;" to mapOf("b" to "Lbkvu;"),
        "Lblxy;" to mapOf("z" to "Lcipg;"),
        "Lcilp;" to mapOf("a" to "Lcilp;", "c" to "Lcnry;"),
        "Lcijv;" to mapOf("a" to "Lcijv;", "b" to "I", "c" to "I", "f" to "Lcilb;"),
        "Lcilb;" to mapOf("a" to "Lcilb;", "b" to "I", "c" to "Lcnry;", "g" to "I"),
        "Lcimu;" to mapOf("a" to "Lcimu;", "b" to "I", "c" to "I", "e" to "I"),
        "Lcnqz;" to mapOf("instance" to "Lcnrh;"),
        "Lcikr;" to mapOf("h" to "Lcnrf;"),
        "Lblfh;" to mapOf("d" to "Ljava/lang/Object;"),
        "Laiun;" to mapOf("a" to "Ljava/lang/Object;"),
        "Lbkbe;" to mapOf("d" to "[I", "h" to "I", "f" to "I", "g" to "I"),
        "Lblor;" to mapOf("a" to "Lcikq;"),
        "Lbktg;" to mapOf("b" to "Lcikq;"),
        "Lcikq;" to mapOf("c" to "I"),
        "Lblfw;" to mapOf("L" to "I", "O" to "Z"),
        "Lblgw;" to mapOf("b" to "J", "c" to "[Lblfr;", "d" to "Landroid/util/SparseIntArray;", "e" to "Ljava/util/Map;", "l" to "[B"),
        "Lblfr;" to mapOf("o" to "[Lblgv;", "E" to "I"),
        "Lblfq;" to mapOf("k" to "[Lblgv;"),
        "Lblgv;" to mapOf(
            "b" to "I", "c" to "I", "d" to "F", "e" to "[I", "h" to "F", "i" to "Lblsz;", "l" to "F", "m" to "F", "j" to "Lblsz;", "k" to "Lblsz;",
        ),
    )) {
        val found = (classDefByOrNull(type) ?: throw PatchException("$type not found; Maps changed")).fields.associate { it.name to it.type }
        for ((name, wanted) in fields) if (found[name] != wanted) throw PatchException("$type$name is ${found[name]}; Maps changed")
    }
    for ((type, method) in listOf(
        "Lbkhv;" to "ag()Lbuuj;", "Lbkhv;" to "b()Landroid/view/View;", "Lbkri;" to "b()Z", "Lbwsl;" to "i()Z", "Lbjzs;" to "D()Lbkui;",
        "Lbkvu;" to "l()Lblfh;", "Lbwto;" to "sP()Ljava/lang/Object;", "Lbsxn;" to "g()Z", "Lbsxn;" to "h()I",
        "Lbwsl;" to "d()Ljava/lang/Object;", "Lblos;" to "<init>(Lcilp;)V", "Lbkip;" to "a()Lcom/google/common/collect/ImmutableList;",
        "Lcnrh;" to "createBuilder()Lcnqz;", "Lcnrh;" to "mutableCopy(Lcnry;)Lcnry;", "Lcnqz;" to "copyOnWrite()V", "Lcnqz;" to "build()Lcnrh;",
        "Lcnrb;" to "s(Lcnqr;Ljava/lang/Object;)V",
        "Lahvl;" to "<init>(Ljava/lang/Object;Ljava/lang/Object;II)V",
        "Lblor;" to "c(I)Lblor;",
        "Lbkha;" to "d(J)Lbkgs;",
        "Lahwz;" to "h(Lcjsh;)Lbkhy;", "Lahwz;" to "d(Lcjsh;)Lbkgs;",
        "Lcjsh;" to "a(I)Lcjsh;",
        "Lblfr;" to "f()Lblfq;", "Lblfr;" to "<init>(Lblfq;)V",
        "Lblgw;" to "<init>(J[Lblfr;[BLandroid/util/SparseIntArray;Z)V",
        "Lblgv;" to "<init>(IIF[IFLblsz;FFLblsz;Lblsz;)V",
    )) {
        if (classDefByOrNull(type)?.methods?.any { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == method } != true) {
            throw PatchException("$type$method not found; Maps changed")
        }
    }
}
