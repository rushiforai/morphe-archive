package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

private const val EVENTS = "Ltw/maps/NativeCameraEvents;"
private const val UI = "Ltw/maps/NativeCameraUi;"

/**
 * Hands Taiwan's cameras to the camera feature Maps has: tw.maps.NativeCameraEvents does the work, this calls it.
 * In Maps 26.49 names:
 *  - yif.a(Context) builds every route (yie) from a trip in an answer, alternatives and reroutes too, and is the
 *    only place that gives it its events (cjsk): there ours are added.
 *  - bmhc.h and bmhc.i say how many seconds ahead an event is announced and shown. They look the kind up in tables
 *    the server sends; for our events alone the answer is our own.
 *  - bmhc.f says how long it is to an event: for ours by the speed driven, which Maps does only if its server says so.
 *  - bmgy.pF, the scheduler, rations announcements: so many a minute, a drive, a day (bmha.d says whether) and of a
 *    kind (cgvm.d, a server flag). Ours are not rationed, and their cards are shorter.
 *  - bmhc.b says which sound goes with a card: none if ours came first. bnaw.b hears that the sound has begun: then
 *    ours is not needed.
 * How it looks is up to tw.maps.NativeCameraUi:
 *  - aiob.i fills in the label of an event on the map: ours is a round icon. blid keeps it, and is given another one
 *    for the distance on it.
 *  - bozi.D picks one of the cards Maps has, bnuu.b makes what the newer one shows (bngb), for the car too. bhpy.a hears
 *    that its picture has been loaded.
 *  - aipu.pF gets the state of navigation for the speedometer, ayex.w sets the limit in it, and aiqe is its layout. The
 *    speedometer on the car's screen is another layout for the same state.
 *  - qta.aC says whether the car has a speedometer at all, see [carSpeedometer].
 */
@Suppress("unused")
val nativeSpeedCamerasPatch = bytecodePatch(
    name = "Taiwan speed cameras in navigation",
    description = "Shows fixed speed cameras on the route with Maps' own camera icon, card and sound while navigating " +
        "by car or motorcycle, also on Android Auto, with their speed limit in Maps' speedometer and the distance to " +
        "the next one. The same for technology enforcement. Off until turned on in Pamogug. " +
        "Data: police departments on data.gov.tw, Open Government Data License 1.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, managerSettingsAccessPatch, taiwanSpeedCamerasPatch)
    execute {
        checkFields()
        carSpeedometer()

        val build = mutableClassDefBy("Lyif;").methods.singleOrNull {
            it.name == "a" && it.returnType == "Lyie;" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        } ?: throw PatchException("yif.a(Context) not found; Maps changed")
        val code = build.implementation!!.instructions.toList()
        if (code.none { it.string() == "Attempt to create a route from a Trip that doesn't have recommended distance units" }) {
            throw PatchException("yif.a no longer builds the route from a trip; Maps changed")
        }
        val given = code.indices.singleOrNull { code[it].opcode == Opcode.IPUT_OBJECT && code[it].field() == "Lyie;->v:Lcjsk;" }
            ?: throw PatchException("yif.a does not give the route its events once; Maps changed")
        // By then the route must have its line and its travel mode.
        for (needed in listOf("Lyie;->k:Lbkbe;", "Lyie;->f:Lckpk;")) {
            if (code.take(given).none { it.opcode == Opcode.IPUT_OBJECT && it.field() == needed }) {
                throw PatchException("yif.a sets $needed later; Maps changed")
            }
        }
        val (events, route) = (code[given] as TwoRegisterInstruction).let { it.registerA to it.registerB }
        if (code[given - 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("yif.a gets the events differently; Maps changed")
        build.addInstructions(
            given,
            """
                invoke-static { v$events, v$route }, $EVENTS->add(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$events
                check-cast v$events, Lcjsk;
            """,
        )

        for (name in listOf("h", "i")) {
            val seconds = mutableClassDefBy("Lbmhc;").methods.singleOrNull {
                it.name == name && it.returnType == "Ljava/lang/Integer;" && it.parameterTypes.map(CharSequence::toString) == listOf("Lcjqg;")
            } ?: throw PatchException("bmhc.$name(cjqg) not found; Maps changed")
            if (seconds.implementation!!.registerCount != 3) throw PatchException("bmhc.$name uses other registers; Maps changed")
            seconds.addInstructions(
                0,
                """
                    invoke-static { p1 }, $EVENTS->secondsBefore(Ljava/lang/Object;)Ljava/lang/Integer;
                    move-result-object v0
                    if-eqz v0, :maps
                    return-object v0
                    :maps
                    invoke-static { p1 }, $EVENTS->silent(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :announced
                    const/4 v0, 0x0
                    return-object v0
                    :announced
                    nop
                """,
            )
        }

        val time = mutableClassDefBy("Lbmhc;").methods.singleOrNull {
            it.name == "f" && it.parameterTypes.map(CharSequence::toString) == listOf("Lyij;", "D", "I")
        } ?: throw PatchException("bmhc.f(yij, double, int) not found; Maps changed")
        val timeSteps = time.implementation!!.instructions.toList()
        val end = timeSteps.withIndex().singleOrNull { it.value.opcode == Opcode.RETURN_OBJECT }?.index
        val rule = timeSteps.withIndex().singleOrNull { it.value.method() == "Lbatm;->R()Z" }?.index
        // The route, where it is and where the event is, in v7 to v10, are needed at the end: so nothing may write there.
        if (end == null || rule == null || time.implementation!!.registerCount != 11 ||
            timeSteps[rule + 1].opcode != Opcode.MOVE_RESULT ||
            timeSteps.any { (it is OneRegisterInstruction) && it.opcode.setsRegister() && it.registerA in 7..10 }
        ) throw PatchException("bmhc.f measures time differently; Maps changed")
        val by = (timeSteps[rule + 1] as OneRegisterInstruction).registerA
        val result = (timeSteps[end] as OneRegisterInstruction).registerA
        if (by > 5 || result > 5) throw PatchException("bmhc.f uses other registers; Maps changed")
        // Replaced and not preceded, as other steps jump to it.
        time.replaceInstruction(
            end,
            "invoke-static { v7, v8, v9, v10, v$result }, $EVENTS->timeTo(Ljava/lang/Object;DILjava/lang/Object;)Ljava/lang/Object;",
        )
        time.addInstructions(
            end + 1,
            """
                move-result-object v$result
                check-cast v$result, Lj${'$'}/time/Duration;
                return-object v$result
            """,
        )
        time.addInstructions(
            rule + 2,
            """
                invoke-static { v7, v10, v$by }, $EVENTS->bySpeed(Ljava/lang/Object;IZ)Z
                move-result v$by
            """,
        )

        val sound = mutableClassDefBy("Lbmhc;").methods.singleOrNull {
            it.name == "b" && it.returnType == "Lbnlv;" && it.parameterTypes.map(CharSequence::toString) == listOf("Lbmfy;")
        } ?: throw PatchException("bmhc.b(bmfy) not found; Maps changed")
        if (sound.implementation!!.registerCount != 3) throw PatchException("bmhc.b uses other registers; Maps changed")
        sound.addInstructions(
            0,
            """
                invoke-static { p1 }, $EVENTS->heard(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :maps
                const/4 v0, 0x0
                return-object v0
                :maps
                nop
            """,
        )

        val begun = mutableClassDefBy("Lbnaw;").methods.singleOrNull {
            it.name == "b" && it.parameterTypes.map(CharSequence::toString) == listOf("J", "Lbnkj;")
        } ?: throw PatchException("bnaw.b(long, bnkj) not found; Maps changed")
        begun.addInstructions(0, "invoke-static { p0, p1, p2 }, $EVENTS->sounding(Ljava/lang/Object;J)V")

        val schedule = mutableClassDefBy("Lbmgy;").methods.singleOrNull {
            it.name == "pF" && it.parameterTypes.map(CharSequence::toString) == listOf("Lblzj;")
        } ?: throw PatchException("bmgy.pF(blzj) not found; Maps changed")
        val steps = schedule.implementation!!.instructions.toList()
        val announcement = steps.filter { it.method() == "Lbmha;->a(Lbmra;)I" }.map { (it as Instruction35c).registerD }.distinct()
            .singleOrNull() ?: throw PatchException("bmgy.pF keeps the announcement elsewhere; Maps changed")
        val rules = steps.indices.filter { steps[it].method() in setOf("Lbmha;->d()Z", "Lcgvm;->d()Z") }
        if (rules.size != 4) throw PatchException("bmgy.pF has ${rules.size} rules; Maps changed")
        // The card, further on, so changed first: how long it stays.
        val card = steps.indices.singleOrNull { steps[it].method() == "Lbmhc;->d(Lcjpa;Z)Lj${'$'}/time/Duration;" }
        val shown = card?.let { steps.subList(it - 4, it).singleOrNull { step -> step.method() == "Lbmhc;->c(Lbmra;)Lcjpa;" } }
        if (card == null || shown == null || card < rules.max() || steps[card + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("bmgy.pF makes the card differently; Maps changed")
        }
        val stays = (steps[card + 1] as OneRegisterInstruction).registerA
        schedule.addInstructions(
            card + 2,
            """
                invoke-static { v${(shown as Instruction35c).registerD}, v$stays }, $EVENTS->cardTime(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$stays
                check-cast v$stays, Lj${'$'}/time/Duration;
            """,
        )
        for (rule in rules.reversed()) {
            // The announcement is in use right there: copied to be cast before, or handed over next.
            if (steps.subList(rule - 5, rule).none { it.opcode == Opcode.MOVE_OBJECT && (it as TwoRegisterInstruction).registerB == announcement } &&
                steps.subList(rule, rule + 12).none { it.method() == "Lblgh;->q(Lbmra;)Z" && (it as Instruction35c).registerD == announcement }
            ) throw PatchException("bmgy.pF keeps the announcement elsewhere at $rule; Maps changed")
            val result = steps[rule + 1]
            if (result.opcode != Opcode.MOVE_RESULT) throw PatchException("bmgy.pF ignores a rule; Maps changed")
            val answer = (result as OneRegisterInstruction).registerA
            schedule.addInstructions(
                rule + 2,
                """
                    invoke-static { v$announcement, v$answer }, $EVENTS->rationed(Ljava/lang/Object;Z)Z
                    move-result v$answer
                """,
            )
        }
        appearance()
        zoneRouteColour()
        maps()
        roadReports()
        spokenAlerts()
    }
}

private fun BytecodePatchContext.method(type: String, name: String, vararg parameters: String) =
    mutableClassDefBy(type).methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters.toList()
    } ?: throw PatchException("$type$name not found; Maps changed")

/** The screen with the map gets all its parts from ndg, that of the car from nvu: tw.maps.MapPoints takes from them what makes labels. */
private fun BytecodePatchContext.maps() {
    begun("Lndg;", "Lnht;", "Lnvr;", "Landroid/app/Activity;").let { (made, at) ->
        made.addInstructions(
            at,
            "invoke-static/range { p0 .. p3 }, Ltw/maps/PhoneMapPoints;->made(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Landroid/app/Activity;)V",
        )
    }
    begun("Lnvu;", "Lnht;", "Llqd;").let { (made, at) ->
        made.addInstructions(at, "invoke-static/range { p0 .. p1 }, Ltw/maps/CarMapPoints;->made(Ljava/lang/Object;Ljava/lang/Object;)V")
    }
    // The place for cameras on the car's map, told when the map comes and goes. Empty in this version.
    for ((told, ours) in mapOf(method("Ltzi;", "c", "Lcrko;") to "seen", method("Ltzi;", "d") to "gone")) {
        if (told.implementation!!.instructions.count() != 1) throw PatchException("tzi does something; Maps changed")
        told.addInstructions(0, "invoke-static/range { p0 .. p0 }, Ltw/maps/CarMapPoints;->$ours(Ljava/lang/Object;)V")
    }
}

/** How something is made of [parameters], and where in that it exists: after the call to Object. */
private fun BytecodePatchContext.begun(type: String, vararg parameters: String): Pair<MutableMethod, Int> {
    val made = method(type, "<init>", *parameters)
    val at = made.implementation!!.instructions.toList()
        .indexOfFirst { it.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) && it.method()?.endsWith("-><init>()V") == true }
    if (at < 0 || at > 10) throw PatchException("$type is made differently; Maps changed")
    return made to at + 1
}

private fun BytecodePatchContext.appearance() {
    method("Laipu;", "pF", "Lblzj;").addInstructions(0, "invoke-static { p0, p1 }, $UI->at(Ljava/lang/Object;Ljava/lang/Object;)V")
    method("Layex;", "w", "I", "Lcjnr;").addInstructions(
        0,
        """
            invoke-static { p0, p1, p2 }, $UI->limit(Ljava/lang/Object;ILjava/lang/Object;)I
            move-result p1
        """,
    )

    val speed = method("Laiqe;", "a")
    val speedSteps = speed.implementation!!.instructions.toList()
    if (speedSteps.last().opcode != Opcode.RETURN_OBJECT || speedSteps.count { it.opcode == Opcode.RETURN_OBJECT } != 1) {
        throw PatchException("aiqe is laid out differently; Maps changed")
    }
    val layout = (speedSteps.last() as OneRegisterInstruction).registerA
    speed.addInstructions(
        speedSteps.size - 1,
        """
            invoke-static { v$layout }, $UI->above(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$layout
            check-cast v$layout, Lbiaq;
        """,
    )

    // On the car's screen there are two of them, which look the same to us: rjk, or the phone's (aiqd) with the sign beside.
    val inCar = method("Lrjh;", "a")
    val inCarSteps = inCar.implementation!!.instructions.toList()
    val placed = inCarSteps.indices.filter { inCarSteps[it].method() == "Lbfsd;->s(Lbhxu;Lbhza;[Lbiaw;)Lbiat;" }
    if (placed.size != 2 || placed.any { inCarSteps[it + 1].opcode != Opcode.MOVE_RESULT_OBJECT }) {
        throw PatchException("rjh is laid out differently; Maps changed")
    }
    for (at in placed.reversed()) {
        val part = (inCarSteps[at + 1] as OneRegisterInstruction).registerA
        inCar.addInstructions(
            at + 2,
            """
                invoke-static/range { v$part .. v$part }, $UI->aboveInCar(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$part
                check-cast v$part, Lbiaw;
            """,
        )
    }

    val label = method(
        "Laiob;", "i", "Lbkhz;", "Lcnrb;", "Ljava/lang/String;", "Ljava/lang/String;", "Lbkaz;", "Lcjqg;", "Ljava/lang/Boolean;",
    )
    val labelSteps = label.implementation!!.instructions.toList()
    val filled = labelSteps.indices.singleOrNull { labelSteps[it].method()?.startsWith("Laiob;->n(") == true }
    // Nothing but leaving the lock and the answer comes after it, so v0, v1 and v2 are free.
    if (filled == null || labelSteps[filled + 1].opcode != Opcode.MONITOR_EXIT || labelSteps[filled + 2].opcode != Opcode.MOVE ||
        (labelSteps[filled + 2] as TwoRegisterInstruction).registerB < 3 ||
        (labelSteps[filled + 1] as OneRegisterInstruction).registerA < 3
    ) throw PatchException("aiob.i makes the label differently; Maps changed")
    label.addInstructions(
        filled + 1,
        """
            move-object/from16 v0, p1
            move-object/from16 v1, p6
            move-object/from16 v2, p0
            invoke-static { v2, v0, v1 }, $UI->mark(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        """,
    )
    val holder = mutableClassDefBy("Lblid;").methods.single { it.name == "<init>" && it.parameterTypes.size == 4 }
    holder.addInstructions(
        holder.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
        "invoke-static { p0, p4 }, $UI->labelled(Ljava/lang/Object;Ljava/lang/Object;)V",
    )

    // Where the sizes of a label's layouts are asked for, by either renderer.
    for (type in listOf("Lblox;", "Lblpa;")) {
        val sizes = mutableClassDefBy(type).methods.singleOrNull { it.name == "k" && it.parameterTypes.isEmpty() && it.returnType == "Lbkie;" }
            ?: throw PatchException("$type->k not found; Maps changed")
        sizes.addInstructions(0, "invoke-static { p0 }, $UI->measured(Ljava/lang/Object;)V")
    }

    val cards = method("Lbozi;", "D", "Landroid/content/Context;", "Lbmfy;", "Lbnbm;")
    val cardsSteps = cards.implementation!!.instructions.toList()
    val asked = cardsSteps.indices.firstOrNull { cardsSteps[it].method() == "Lbmra;->M()Z" }
        ?: throw PatchException("bozi.D picks the card differently; Maps changed")
    val prompt = cardsSteps[asked - 1]
    val next = cardsSteps[asked + 2]
    if (prompt.field() != "Lbmgd;->f:Lbmra;" || cardsSteps[asked + 1].opcode != Opcode.MOVE_RESULT || next.field() != "Lbmgd;->f:Lbmra;") {
        throw PatchException("bozi.D picks the card differently; Maps changed")
    }
    val flat = (cardsSteps[asked + 1] as OneRegisterInstruction).registerA
    // Free until it gets the same itself.
    val announcement = (next as TwoRegisterInstruction).registerA
    if (announcement == flat) throw PatchException("bozi.D uses other registers; Maps changed")
    cards.addInstructions(
        asked + 2,
        """
            iget-object v$announcement, v${(prompt as TwoRegisterInstruction).registerB}, Lbmgd;->f:Lbmra;
            invoke-static { v$announcement, v$flat }, $UI->flat(Ljava/lang/Object;Z)Z
            move-result v$flat
        """,
    )

    val card = method("Lbnuu;", "b", "Landroid/content/Context;", "Laiqu;", "Lbmra;", "Lbnfm;", "Lbnfm;", "Lbnfi;")
    val cardSteps = card.implementation!!.instructions.toList()
    val made = cardSteps.last()
    if (made.opcode != Opcode.RETURN_OBJECT || cardSteps.count { it.opcode == Opcode.RETURN_OBJECT } != 1 ||
        (made as OneRegisterInstruction).registerA != 1
    ) throw PatchException("bnuu.b makes the card differently; Maps changed")
    card.addInstructions(
        cardSteps.size - 1,
        """
            move-object/from16 v0, p3
            invoke-static { v1, v0 }, $UI->card(Ljava/lang/Object;Ljava/lang/Object;)V
        """,
    )

    method("Lbngb;", "n", "Ljava/lang/CharSequence;").addInstructions(
        0,
        """
            invoke-static { p0, p1 }, $UI->title(Ljava/lang/Object;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object p1
        """,
    )
    // The older kind of card, which is what the car shows for ours: when it is made, and again once its picture is loaded.
    method("Lbnax;", "Z", "Lbifc;").addInstructions(
        0,
        """
            invoke-static { p0, p1 }, $UI->olderPicture(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p1
            check-cast p1, Lbifc;
        """,
    )

    val loads = mutableClassDefBy("Lbhpy;").methods.mapNotNull { method ->
        val at = method.implementation?.instructions?.withIndex()
            ?.filter { it.value.opcode == Opcode.IPUT_OBJECT && it.value.field() == "Lbngb;->e:Lpay;" }
        if (at.isNullOrEmpty()) null else method to at.single()
    }
    val (load, loaded) = loads.singleOrNull() ?: throw PatchException("bhpy does not set the picture of a card; Maps changed")
    load.addInstructions(
        loaded.index + 1,
        "invoke-static { v${(loaded.value as TwoRegisterInstruction).registerB} }, $UI->picture(Ljava/lang/Object;)V",
    )
}

/**
 * The car has its speedometer, and with it our distance and average, only while Google's servers leave a switch on:
 * qta.aC reads it (cqku.af) and nothing else, tsy.c asks for it only to make the state of the car's speedometer (aipy),
 * where it becomes "isSpeedometerEligible". On the phone that is always true, and here it becomes so as well. The
 * user's own setting (bahe.fa, aipy.q) is asked for beside it and still counts.
 */
private fun BytecodePatchContext.carSpeedometer() {
    val changed = "; Maps changed, and the speedometer in the car with it"
    val switch = mutableClassDefBy("Lqta;").methods.singleOrNull { it.name == "aC" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        ?: throw PatchException("qta.aC() not found$changed")
    if (switch.implementation!!.instructions.mapNotNull { it.field() }.filter { !it.startsWith("Lqta;") } != listOf("Lcqku;->af:Z")) {
        throw PatchException("qta.aC reads another switch$changed")
    }

    val car = classDefByOrNull("Ltsy;")?.methods?.singleOrNull { it.name == "c" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") }
        ?.implementation?.instructions?.toList() ?: throw PatchException("tsy.c(Bundle) not found$changed")
    val asked = car.indices.singleOrNull { car[it].method() == "Lqsy;->aC()Z" } ?: throw PatchException("tsy.c does not ask for the switch once$changed")
    val made = car.drop(asked).firstOrNull { it.method()?.startsWith("Laipy;-><init>(") == true } as? Instruction3rc
    // After the state itself, six objects and another boolean comes the switch.
    if (made?.reference?.toString() != "Laipy;-><init>(Lbagn;Laipv;Laiqa;Laiql;Lbylb;Lbylb;ZZZ)V" ||
        car[asked + 1].opcode != Opcode.MOVE_RESULT || (car[asked + 1] as OneRegisterInstruction).registerA != made.startRegister + 8
    ) throw PatchException("tsy.c uses the switch for something else$changed")

    val state = classDefByOrNull("Laipy;")?.methods?.singleOrNull { it.name == "<init>" }?.implementation
        ?: throw PatchException("aipy not found$changed")
    val kept = state.instructions.singleOrNull { it.opcode == Opcode.IPUT_BOOLEAN && it.field() == "Laipy;->r:Z" } as? TwoRegisterInstruction
    if (kept?.registerA != state.registerCount - 2) throw PatchException("aipy keeps something else in r$changed")
    val told = classDefByOrNull("Lrih;")?.methods?.flatMap { it.implementation?.instructions?.toList().orEmpty() }.orEmpty()
    val name = told.indexOfFirst { it.string() == "isSpeedometerEligible: " }
    if (name < 0 || told.drop(name).firstNotNullOfOrNull { it.field() } != "Laipy;->r:Z") {
        throw PatchException("aipy.r is no longer whether there is a speedometer$changed")
    }
    switch.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
}

private fun Any.method() = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString()

private fun Any.field() = ((this as? ReferenceInstruction)?.reference as? FieldReference)?.toString()

private fun Any.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** The fields NativeCameraEvents reads by name. A missing one would only show at run time, as no cameras. */
private fun BytecodePatchContext.checkFields() {
    for ((type, fields) in mapOf(
        "Lyie;" to mapOf("f" to "Lckpk;", "k" to "Lbkbe;", "j" to "[Lyja;"),
        "Lyja;" to mapOf("j" to "I", "c" to "Lccbp;", "i" to "Ljava/lang/String;", "p" to "Ljava/util/List;"),
        "Lbkbe;" to mapOf("d" to "[I", "h" to "I", "f" to "I", "g" to "I"),
        "Lcjsk;" to mapOf("g" to "Lcnry;"),
        "Lcjqg;" to mapOf("s" to "I", "c" to "I", "d" to "Ljava/lang/Object;"),
        "Lcjpz;" to mapOf("o" to "Lcnry;", "p" to "Lcjpx;"),
        "Lcjpx;" to mapOf("c" to "I", "d" to "Ljava/lang/Object;"),
        "Lcjpt;" to mapOf("c" to "I"),
        "Lyij;" to mapOf("o" to "Lcjsk;"),
        "Lbmqx;" to mapOf("a" to "J"),
        "Lbmgd;" to mapOf("f" to "Lbmra;"),
        "Lbmgp;" to mapOf("a" to "Lbmra;"),
        "Lbnaw;" to mapOf("b" to "Lbnax;"),
        "Lbnax;" to mapOf("s" to "Lbmfy;"),
        "Laipu;" to mapOf("a" to "Laipv;"),
        "Lblzj;" to mapOf("b" to "Lblzz;", "d" to "Lbmph;"),
        "Lblzz;" to mapOf("a" to "Lbmpj;"),
        "Lbmpf;" to mapOf("a" to "Lajua;"),
        "Lajua;" to mapOf("c" to "D", "d" to "D", "h" to "Lj${'$'}/util/OptionalDouble;", "j" to "Lj${'$'}/util/OptionalDouble;"),
        "Lbmdm;" to mapOf("b" to "Lyij;", "q" to "Z"),
        "Lcikf;" to mapOf("a" to "Lcikf;"),
        "Layex;" to mapOf("a" to "Ljava/lang/Object;"),
        "Laipy;" to mapOf("d" to "Lbylb;"),
        "Lcpws;" to mapOf("cF" to "Lbylb;"),
        "Lblid;" to mapOf("a" to "Lblhy;", "c" to "Z", "d" to "Laiml;", "e" to "Lcwms;"),
        "Lblhy;" to mapOf("a" to "Lbkia;", "b" to "Lblhv;"),
        "Lblia;" to mapOf("b" to "Lbkaz;", "d" to "Ljava/lang/Float;", "e" to "Lcigr;", "f" to "Z"),
        "Lblic;" to mapOf("a" to "Ljava/util/Map;"),
        "Lbkde;" to mapOf("b" to "Lblbi;"), "Lblbi;" to mapOf("a" to "F", "b" to "F", "c" to "F", "d" to "F"),
        "Lcwms;" to mapOf("b" to "Ljava/lang/Object;", "e" to "Ljava/lang/Object;"),
        "Laiod;" to mapOf("a" to "Ljava/lang/Object;"),
        "Laiob;" to mapOf("c" to "Landroid/content/Context;", "f" to "Z", "g" to "Z"),
        "Laioc;" to mapOf("a" to "Lcjqg;"),
        "Laiov;" to mapOf("h" to "Lbkbe;"),
        "Lblox;" to mapOf("h" to "Lbloz;"), "Lblpa;" to mapOf("f" to "Lbloz;"),
        "Lbloz;" to mapOf("a" to "Ljava/util/HashMap;", "b" to "Lbkie;", "c" to "Z"),
        "Lbkie;" to mapOf("a" to "Lbxcn;"),
        "Lbkif;" to mapOf("a" to "F", "b" to "F", "c" to "F", "d" to "F"),
        "Lndg;" to listOf("aa", "J", "ah", "lD", "kW").associateWith { "Lcrng;" }, "Lnht;" to listOf("J", "f", "iR").associateWith { "Lcrng;" },
        "Lnvu;" to listOf("D", "S", "aq", "d", "h", "z").associateWith { "Lcrng;" },
        "Lbkii;" to mapOf("a" to "Lbkas;", "h" to "F"), "Lbkas;" to mapOf("a" to "D", "b" to "D"), "Lbkvc;" to mapOf("F" to "Lbkvu;"),
        "Lblhx;" to mapOf("h" to "Ljava/lang/Object;"), "Lblhw;" to mapOf("q" to "Lblhw;"),
        "Lciup;" to mapOf("f" to "Lcnry;"), "Lcium;" to mapOf("e" to "Lcitb;"),
        "Lcitb;" to mapOf("c" to "Lcivm;", "d" to "Lcivm;"), "Lcivm;" to mapOf("b" to "I", "c" to "F", "d" to "F"),
        "Lcikj;" to mapOf("e" to "Lcikf;"),
        "Lbngb;" to mapOf("a" to "Lbhwx;", "e" to "Lpay;", "w" to "Z") +
            listOf("l", "m", "n", "o", "q", "r", "s", "t", "u").associateWith { "Ljava/lang/CharSequence;" },
    )) {
        val found = (classDefByOrNull(type) ?: throw PatchException("$type not found; Maps changed")).fields.associate { it.name to it.type }
        for ((name, wanted) in fields) if (found[name] != wanted) throw PatchException("$type$name is ${found[name]}; Maps changed")
    }
    for ((type, method) in listOf(
        "Lcnrh;" to "parseFrom(Lcnrh;[B)Lcnrh;", "Lcnpm;" to "toByteArray()[B", "Lyja;" to "b()Lyjb;",
        "Lyjb;" to "e()Ljava/lang/String;", "Lyjb;" to "b()Lcjno;", "Lyjb;" to "d()Ljava/lang/String;", "Laipv;" to "a(Lcjnr;)V", "Lbmpj;" to "e()Lbmdm;", "Lbmdm;" to "b()D",
        "Lbfsd;" to "bu(Ljava/lang/Integer;)Lbibj;", "Lbfsd;" to "bf(Ljava/lang/Integer;)Lbibj;",
        "Lbfsd;" to "bR(Ljava/lang/Integer;)Lbibj;", "Lbfsd;" to "ad(Ljava/lang/Boolean;)Lbibj;",
        "Lbfsd;" to "af(Ljava/lang/Boolean;)Lbibj;", "Lbfsd;" to "dk(Landroid/graphics/Bitmap;)Lbkhy;",
        "Lbiao;" to "<init>(Ljava/lang/Class;[Lbiaw;)V", "Lcnrb;" to "ah(Lcnrb;)V",
        "Laiob;" to "a()Lbkhz;", "Lbkhz;" to "a()Lbkia;", "Lblid;" to "e()V", "Lbkia;" to "a()Lbkib;", "Lbkia;" to "d()V",
        "Lblhx;" to "<init>(Lblhy;)V", "Lblhx;" to "c(Lbkia;)V", "Lblhx;" to "f(Lblhv;)V", "Lblhx;" to "a()Lblhy;",
        "Lblhx;" to "h(Lcom/google/common/collect/ImmutableList;)V", "Lblhx;" to "e(Lcigr;)V", "Lbkbe;" to "n(I)Lbkaz;",
        "Lcigr;" to "a(I)Lcigr;", "Lbkdp;" to "<init>()V", "Lbkdp;" to "a()Lbkdr;",
        "Lbkdp;" to "b(ILbkdd;F)V", "Lbkde;" to "<init>()V", "Lblid;" to "a()Lbkib;",
        "Lbkdd;" to "b(Lbkib;Lblhu;Lbkaz;Lcigr;)F", "Lbkdd;" to "c(Lbkib;Lblhu;Lbkaz;Ljava/lang/Float;Lcigr;)F",
        "Laiol;" to "<init>(Lbkaz;Ljava/lang/Float;Lbkdd;Z)V",
        "Lcom/google/common/collect/ImmutableList;" to "of(Ljava/lang/Object;)Lcom/google/common/collect/ImmutableList;",
        "Lbkie;" to "a(Lbkib;Ljava/util/Map;)Lbkie;", "Lbkif;" to "<init>(FFFF)V", "Lcnrh;" to "mutableCopy(Lcnry;)Lcnry;",
        "Lcnrh;" to "toBuilder()Lcnqz;", "Lcnqz;" to "copyOnWrite()V", "Lcnqz;" to "build()Lcnrh;",
        "Laiml;" to "a(Lbkia;)V", "Lbkaz;" to "v()Lbkas;", "Lbkia;" to "f(Lbkas;Ljava/lang/Float;Lcigr;)V",
        "Lcnqz;" to "mergeFrom(Lcnrh;)Lcnqz;",
        "Lbkcg;" to "a()Lbkii;", "Lbkig;" to "d()Lbkii;", "Lbjzn;" to "c()Lbjzl;", "Lbkaz;" to "F(DD)Lbkaz;",
        "Lblhy;" to "a()Lblhx;", "Lblhx;" to "i(Lblhw;)V", "Lblhx;" to "g(I)V", "Lblid;" to "b()V", "Lblid;" to "<init>(Lcwms;Lblhy;Laiml;Laimn;)V",
        "Laiob;" to "<init>(Landroid/content/Context;Lbkha;Lbkid;ZZLbagn;Laxlv;Lbhrb;Laocv;)V",
        "Lbkhz;" to "b(Lbkhy;)Lcnrb;", "Lbkhz;" to "d()Lcnrb;",
        "Lbfry;" to "be(Landroid/graphics/Bitmap;)Lbifc;", "Lpay;" to "<init>(Lbifc;Lbifc;)V",
        "Lbhwx;" to "a(Lbhys;)V", "Lapbp;" to "l()Z", "Lfzx;" to "A(Landroid/content/Context;)Z",
    )) {
        if (classDefByOrNull(type)?.methods?.any { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == method } != true) {
            throw PatchException("$type$method not found; Maps changed")
        }
    }
}
