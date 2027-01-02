package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val REPORTS = "Ltw/maps/RoadReports;"
private const val QUESTIONS = "Ltw/maps/RoadQuestions;"

/**
 * Puts tiles of ours into the menu Maps has for reports; tw.maps.RoadReports does the work. In Maps 26.49 names:
 *  - aodh is the menu, on the phone (bnga) and in the car (uoi) alike, and aodh.a makes its tiles (bnau) of the kinds
 *    aocv knows: t, u or c, depending on what the server sends. aocv.B says whether there are any.
 *  - aols (the phone) and umq.f (the car) decide whether the button is there, which takes an account by aocv.D.
 *  - aocv.G loads a picture from an address (bnek).
 *  - aira.t sends a report, however it was made, and aira.e marks it on the map: those of cameras stop there.
 */
internal fun BytecodePatchContext.roadReports() {
    reportFields()
    roadQuestions()

    // Made anew by a() in the car, on the way back from a menu within the menu.
    for ((type, name) in listOf("Laodh;" to "<init>", "Luoi;" to "e")) kept(type, name)
    for ((type, name) in listOf("Laocv;" to "t", "Laocv;" to "u", "Laocw;" to "c", "Lumq;" to "c")) {
        kinds(type, name)
    }

    for ((type, method) in listOf("Laocv;" to "B()Z", "Lumq;" to "f()Z", "Lumq;" to "g()Z")) {
        val asked = reportMethod(type, method)
        if (asked.implementation!!.registerCount < 2) throw PatchException("$type$method has no register to spare; Maps changed")
        asked.addInstructions(
            0,
            """
                invoke-static { }, $REPORTS->on()Z
                move-result v0
                if-eqz v0, :maps
                const/4 v0, 0x1
                return v0
                :maps
                nop
            """,
        )
    }

    val shown = mutableClassDefBy("Laols;").methods.mapNotNull { method ->
        val steps = method.implementation?.instructions?.toList() ?: return@mapNotNull null
        steps.indices.filter { steps[it].called() == "Laocv;->D(Lalgq;)Z" }.ifEmpty { null }?.let { method to it }
    }.singleOrNull() ?: throw PatchException("aols does not ask for the account once; Maps changed")
    val at = shown.second.singleOrNull() ?: throw PatchException("aols asks for the account more than once; Maps changed")
    val answer = shown.first.implementation!!.instructions.toList()[at + 1]
    if (answer.opcode != Opcode.MOVE_RESULT) throw PatchException("aols ignores the account; Maps changed")
    val signedIn = (answer as OneRegisterInstruction).registerA
    shown.first.addInstructions(
        at + 2,
        """
            invoke-static/range { v$signedIn .. v$signedIn }, $REPORTS->allowed(Z)Z
            move-result v$signedIn
        """,
    )

    val picture = reportMethod("Laocv;", "G(Lbnek;ILyge;)Lbifc;")
    if (picture.implementation!!.registerCount < 5) throw PatchException("aocv.G has no register to spare; Maps changed")
    picture.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p1 }, $REPORTS->picture(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :maps
            check-cast v0, Lbifc;
            return-object v0
            :maps
            nop
        """,
    )

    for ((method, ours, given) in listOf(
        Triple("t(Lajua;Lckec;ILjava/lang/String;Ljava/lang/String;)V", "taken(Ljava/lang/Object;Ljava/lang/Object;)Z", "p1 .. p2"),
        Triple("e(Lbkaz;Lckec;)V", "unmarked(Ljava/lang/Object;)Z", "p2 .. p2"),
    )) {
        val sent = reportMethod("Laira;", method)
        if (sent.implementation!!.registerCount < 7) throw PatchException("aira.$method has no register to spare; Maps changed")
        sent.addInstructions(
            0,
            """
                invoke-static/range { $given }, $REPORTS->$ours
                move-result v0
                if-eqz v0, :maps
                return-void
                :maps
                nop
            """,
        )
    }
}

/**
 * Asks about a camera passed with Maps' own card for that; tw.maps.RoadQuestions does the work.
 *  - bmgd is a card to come, made with a bmad, and bmkx.a and b put it in the queue: remembered to add one more.
 *  - bngf is the card. E says whether it gets its two buttons; umq.g the same for all of them in the car, umq.d and e what
 *    those say there.
 *  - aira.k sends the answer: those on ours stop there.
 */
private fun BytecodePatchContext.roadQuestions() {
    for ((method, ours) in listOf("a(Lbmfy;)V" to "byA", "b(Lbmfy;)V" to "byB")) {
        reportMethod("Lbmkx;", method).addInstructions(0, "invoke-static { p0, p1 }, $QUESTIONS->$ours(Ljava/lang/Object;Ljava/lang/Object;)V")
    }
    reportMethod("Lbmgd;", "<init>(Lbatm;Lbmad;Lbmra;ZZLj${'$'}/time/Instant;Z)V")
        .addInstructions(0, "invoke-static/range { p2 .. p2 }, $QUESTIONS->made(Ljava/lang/Object;)V")

    val stop = """
        move-result v0
        if-eqz v0, :maps
    """
    val buttons = reportMethod("Lbngf;", "E(Lbmra;)Z")
    if (buttons.implementation!!.registerCount < 3) throw PatchException("bngf.E has no register to spare; Maps changed")
    buttons.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p1 }, $QUESTIONS->open(Ljava/lang/Object;)Z
            $stop
            const/4 v0, 0x1
            return v0
            :maps
            nop
        """,
    )
    for ((method, word) in listOf("d" to "still", "e" to "gone")) {
        val said = reportMethod("Lumq;", "$method(Landroid/content/res/Resources;)Ljava/lang/CharSequence;")
        returned(said, "Ljava/lang/CharSequence;", "$QUESTIONS->$word(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;")
    }
    val sent = reportMethod("Laira;", "k(JLckec;Lckeb;JZLbkig;Lbmra;)V")
    if (sent.implementation!!.registerCount < 11) throw PatchException("aira.k has no register to spare; Maps changed")
    sent.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p4 }, $QUESTIONS->answered(JLjava/lang/Object;Ljava/lang/Object;)Z
            $stop
            return-void
            :maps
            nop
        """,
    )
}

/** Adds ours to the tiles wherever [name] keeps those of a menu. */
private fun BytecodePatchContext.kept(type: String, name: String) {
    val method = mutableClassDefBy(type).methods.singleOrNull { it.name == name && (name == "<init>" || it.parameterTypes.isEmpty()) }
        ?: throw PatchException("$type$name not found; Maps changed")
    val steps = method.implementation!!.instructions.toList()
    val at = steps.indices.singleOrNull { steps[it].opcode == Opcode.IPUT_OBJECT && steps[it].called() == "Laodh;->e:Lcom/google/common/collect/ImmutableList;" }
        ?: throw PatchException("$type$name does not keep the tiles once; Maps changed")
    val made = steps[at - 1]
    val (list, menu) = (steps[at] as TwoRegisterInstruction).let { it.registerA to it.registerB }
    if (made.opcode != Opcode.MOVE_RESULT_OBJECT || (made as OneRegisterInstruction).registerA != list || steps[at - 2].called() != "Laodh;->a()Lcom/google/common/collect/ImmutableList;") {
        throw PatchException("$type$name makes the tiles differently; Maps changed")
    }
    method.addInstructions(
        at,
        """
            invoke-static { v$menu, v$list }, $REPORTS->tiles(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$list
            check-cast v$list, Lcom/google/common/collect/ImmutableList;
        """,
    )
}

/** Leaves out some of the kinds the method returns. What it is a method of is told before, as it may be overwritten. */
private fun BytecodePatchContext.kinds(type: String, name: String) {
    val method = reportMethod(type, "$name()Lcom/google/common/collect/ImmutableList;")
    returned(method, "Lcom/google/common/collect/ImmutableList;", "$REPORTS->kinds(Ljava/lang/Object;)Ljava/lang/Object;")
    method.addInstructions(0, "invoke-static/range { p0 .. p0 }, $REPORTS->asked(Ljava/lang/Object;)V")
}

/** Has [ours] say what the method returns, given what it was about to. It needs no register but that one. */
private fun returned(method: MutableMethod, type: String, ours: String) {
    val steps = method.implementation!!.instructions.toList()
    val ends = steps.indices.filter { steps[it].opcode == Opcode.RETURN_OBJECT }
    if (ends.isEmpty()) throw PatchException("${method.name} returns nothing; Maps changed")
    for (end in ends.reversed()) {
        val answer = (steps[end] as OneRegisterInstruction).registerA
        // Replaced and not preceded, as other steps jump to it.
        method.replaceInstruction(end, "invoke-static/range { v$answer .. v$answer }, $ours")
        method.addInstructions(
            end + 1,
            """
                move-result-object v$answer
                check-cast v$answer, $type
                return-object v$answer
            """,
        )
    }
}

private fun Any.called() = (this as? ReferenceInstruction)?.reference?.toString()

private fun BytecodePatchContext.reportMethod(type: String, method: String) =
    mutableClassDefBy(type).methods.singleOrNull { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == method }
        ?: throw PatchException("$type$method not found; Maps changed")

/** What tw.maps.RoadReports finds by name. */
private fun BytecodePatchContext.reportFields() {
    for ((type, fields) in mapOf(
        "Laodh;" to mapOf("a" to "Lbnas;", "b" to "Laodg;"), "Laocv;" to mapOf("f" to "Lalgq;"), "Lbnek;" to mapOf("a" to "Ljava/lang/String;"),
        "Lcgwd;" to mapOf("c" to "I"), "Lcgvk;" to mapOf("a" to "Lcgvk;", "d" to "Lcgvj;"), "Lcgvj;" to mapOf("c" to "I"), "Lclgw;" to mapOf("b" to "I"),
        "Lckec;" to mapOf("C" to "I"), "Lcpws;" to mapOf("dy" to "Lbylb;"), "Lajua;" to mapOf("c" to "D", "d" to "D"),
        "Lbmgd;" to mapOf("a" to "Lj${'$'}/time/Duration;", "f" to "Lbmra;", "n" to "Lj${'$'}/time/Duration;", "v" to "Lbatm;"),
        "Lckeb;" to mapOf("g" to "I"),
    )) {
        val found = (classDefByOrNull(type) ?: throw PatchException("$type not found; Maps changed")).fields.associate { it.name to it.type }
        for ((name, wanted) in fields) if (found[name] != wanted) throw PatchException("$type$name is ${found[name]}; Maps changed")
    }
    for ((type, method) in listOf(
        "Lbnas;" to "a(Laocr;Lbifc;ZZLbiej;Lbnat;Lbdpe;)Lbnau;", "Lbnat;" to "a()V", "Laodg;" to "b(Lcgvk;)V",
        "Lbido;" to "f(Ljava/lang/CharSequence;)Lbiej;", "Lbdpe;" to "d(Lbylb;)Lbdpe;",
    )) {
        if (classDefByOrNull(type)?.methods?.any { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == method } != true) {
            throw PatchException("$type$method not found; Maps changed")
        }
    }
}
