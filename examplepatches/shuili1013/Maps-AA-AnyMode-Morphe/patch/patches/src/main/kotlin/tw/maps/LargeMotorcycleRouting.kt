package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

private const val ROUTE = "Ltw/maps/MotorcycleRoute;"

private const val ROADS = "tw_large_motorcycle/roads.json"

private val barredRoadsPatch = resourcePatch(description = "Adds the roads a large motorcycle may not take.") {
    execute {
        val bytes = object {}.javaClass.getResourceAsStream("/$ROADS")?.use { it.readBytes() }
            ?: throw PatchException("$ROADS is missing from the patches")
        get("assets/$ROADS", false).apply { parentFile.mkdirs() }.writeBytes(bytes)
    }
}

/**
 * tw.maps.MotorcycleRoute does the work and explains it; this only calls it, in Maps 26.49 names:
 *  - caud.aq(xsi): the one place that sends a directions request (cqzl) online: searches, tab
 *    refreshes, reroutes, navigation updates, Android Auto;
 *  - xsj.qX / xsj.pw: its answer (cqzm) or failure, before anything reads the travel mode. An answer that
 *    goes where a large motorcycle may not stops there, and caud.aq is called again with the same order (xsi)
 *    but for the request: the taker (xsj) is in the order, so the next answer comes to the same place;
 *  - aapl.aj, .ak and .al: what the server says of the streaming service, which answers in parts that cannot be held
 *    back. For a large motorcycle it is off, and all goes the way above;
 *  - bfvk.cu(ceso) and weo.f: the same pair for that service, if it is used all the same;
 *  - ahkd.b and awms.al: directions that arrive with a link or a place search.
 * Offline and on-device routing (apro.c, avdm) stays as it is: it takes no "avoid" options.
 */
@Suppress("unused")
val largeMotorcycleRouting = bytecodePatch(
    name = "Large motorcycle routes (experimental)",
    description = "Experimental. For a motorcycle over 250 cc chosen in Pamogug, two-wheeler routes are " +
        "calculated as car routes and still shown as two-wheeler. Freeways and the closed sections of seven expressways " +
        "are left out or gone round. Off until chosen there: an ordinary motorcycle and the car mode are not changed. " +
        "It does not know all roads closed to large motorcycles; follow the signs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(managerSettingsAccessPatch, sharedExtensionPatch, barredRoadsPatch)
    execute {
        checkMessages()

        inject("Lcaud;", "aq", "Lxsi;") { code ->
            code.filter { it.readsField("Lxsi;", "a") }.also {
                if (it.size != 2) throw PatchException("caud.aq reads the request ${it.size} times; Maps changed")
            }.map { read ->
                val register = (read as TwoRegisterInstruction).registerA
                code.indexOf(read) + 1 to """
                    invoke-static {v$register}, $ROUTE->request(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, Lcqzl;
                """
            } + (0 to "invoke-static {p0, p1}, $ROUTE->sending(Ljava/lang/Object;Ljava/lang/Object;)V")
        }

        // azyn.a is given back the app's own request when the answer arrives.
        mutableClassDefBy("Lazyn;").fields.single { it.name == "a" }.let {
            it.accessFlags = it.accessFlags and AccessFlags.FINAL.value.inv()
        }
        goingOn("qX", "Ljava/lang/Object;", 1) { code ->
            code.requireString("RpcCallbackImpl.onSuccess()")
            if (code[0].opcode != Opcode.CHECK_CAST) throw PatchException("xsj.qX changed")
            """
                invoke-static {p1, p2}, $ROUTE->response(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                if-eqz p2, :held
                check-cast p2, Lcqzm;
                goto :on
                :held
                return-void
            """
        }
        goingOn("pw", "Lazyr;", 0) {
            """
                invoke-static {p0, p1, p2}, $ROUTE->failed(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                if-eqz p2, :held
                check-cast p2, Lazyr;
                goto :on
                :held
                return-void
            """
        }

        for ((name, field) in listOf("aj" to "r", "ak" to "s", "al" to "t")) inject("Laapl;", name) { code ->
            val read = code.singleOrNull { it.opcode == Opcode.IGET_BOOLEAN && it.reference() == "Lcgfi;->$field:Z" }
                ?: throw PatchException("aapl.$name reads another switch; Maps changed")
            val register = (read as TwoRegisterInstruction).registerA
            listOf(
                code.indexOf(read) + 1 to """
                    invoke-static {v$register}, $ROUTE->streaming(Z)Z
                    move-result v$register
                """,
            )
        }

        inject("Lbfvk;", "cu", "Lceso;") {
            listOf(
                0 to """
                    invoke-static {p1}, $ROUTE->envelope(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, Lceso;
                """,
            )
        }
        inject("Lweo;", "f", "Lceso;", "Lcesp;", "Lykl;", "Lj$/time/Duration;", "Ljava/util/Set;", "Lcuny;") { code ->
            code.requireString("StreamingDirectionsFetcherImpl.onOnlineResponseChunkSuccess()")
            // The request is what is cast to cqzl; the parsed part is the only yho built here.
            val request = code.filter { it.opcode == Opcode.CHECK_CAST && it.reference() == "Lcqzl;" }.single()
                .let { (it as OneRegisterInstruction).registerA }
            val built = code.builtResult()
            listOf(
                code.indexOf(built) + 1 to
                    "invoke-static {v$request, v${built.registerC}}, $ROUTE->streamed(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        inject("Lahkd;", "b", "Landroid/content/Intent;", "Lcqzl;", "Lykg;", "Lyho;", "I") {
            listOf(0 to "invoke-static {p4}, $ROUTE->delivered(Ljava/lang/Object;)V")
        }
        inject("Lawms;", "al", "Lcrbs;", "Landroid/app/Application;", "I", "Laxlv;", "Ljava/lang/String;", "I") { code ->
            if (code.none { it.readsField("Lcrbs;", "l") }) throw PatchException("awms.al reads no directions; Maps changed")
            val built = code.builtResult()
            listOf(code.indexOf(built) + 1 to "invoke-static {v${built.registerC}}, $ROUTE->delivered(Ljava/lang/Object;)V")
        }
    }
}

/** Puts [smali] into one of xsj's two methods, which goes on at ":on" with what was there. */
private fun BytecodePatchContext.goingOn(name: String, second: String, at: Int, smali: (List<Instruction>) -> String) {
    val method = mutableClassDefBy("Lxsj;").methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == listOf("Lazyn;", second)
    } ?: throw PatchException("xsj.$name not found; Maps changed")
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("xsj.$name has no body")
    if (code.any { (it.methodReference())?.definingClass == ROUTE }) throw PatchException("Already applied")
    method.addInstructionsWithLabels(at, smali(code), ExternalLabel("on", code[at]))
}

/** Adds each smali text before its index. Fails when the method is missing or was changed already. */
private fun BytecodePatchContext.inject(
    type: String, name: String, vararg parameters: String, places: (List<Instruction>) -> List<Pair<Int, String>>,
) {
    val method = mutableClassDefBy(type).methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters.toList()
    } ?: throw PatchException("$type$name not found; Maps changed")
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("$type$name has no body")
    if (code.any { (it.methodReference())?.definingClass == ROUTE }) throw PatchException("Already applied")
    places(code).sortedByDescending { it.first }.forEach { (index, smali) -> method.addInstructions(index, smali) }
}

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.readsField(owner: String, name: String) = opcode == Opcode.IGET_OBJECT &&
    ((this as ReferenceInstruction).reference as FieldReference).let { it.definingClass == owner && it.name == name }

private fun List<Instruction>.requireString(text: String) {
    if (none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text }) {
        throw PatchException("\"$text\" not found; Maps changed")
    }
}

private fun List<Instruction>.builtResult() = singleOrNull {
    it.methodReference()?.let { m -> m.definingClass == "Lyho;" && m.name == "<init>" } == true
} as? Instruction35c ?: throw PatchException("no single yho is built here; Maps changed")

/** The fields MotorcycleRoute reaches by name. A missing one would only show at run time, as no change at all. */
private fun BytecodePatchContext.checkMessages() {
    val list = "Lcnry;"
    val bytes = "Lcnqd;"
    mapOf(
        "Lcqzl;" to mapOf("b" to "I", "c" to "Lcqzd;"),
        "Lcqzd;" to mapOf("b" to "I", "e" to list, "i" to "Lcqzi;", "k" to list),
        "Lcjuf;" to mapOf("a" to "Lcjuf;", "b" to "I", "c" to "I", "d" to "Lcjap;"),
        "Lcjap;" to mapOf("a" to "Lcjap;", "b" to "I", "c" to "D", "d" to "D"),
        "Lxsi;" to mapOf("a" to "Lcqzl;", "b" to "Lazyg;", "c" to "Lazyi;", "d" to "Z", "e" to "Z", "f" to "J"),
        "Lbkas;" to mapOf("a" to "D", "b" to "D"),
        "Lcjns;" to mapOf("c" to "I"),
        "Lccbm;" to mapOf("c" to "I"),
        "Lcqzi;" to mapOf("b" to "I", "f" to "Lcjts;", "h" to "Lcjnz;", "x" to "Lcjqu;", "z" to "Lcjqs;"),
        "Lcjts;" to mapOf("b" to "I", "c" to "I", "d" to "I"),
        "Lcjnz;" to mapOf("a" to "Lcjnz;", "b" to "I", "c" to "Z"),
        "Lcjqu;" to mapOf("c" to bytes),
        "Lcjqs;" to mapOf("c" to bytes),
        "Lceso;" to mapOf("c" to "I", "d" to "Ljava/lang/Object;"),
        "Lazyn;" to mapOf("a" to "Ljava/lang/Object;"),
        "Lyho;" to mapOf("a" to "Lcqzm;"),
        "Lcqzm;" to mapOf("c" to "Lcqze;"),
        "Lcqze;" to mapOf("c" to "Lcqzc;"),
        "Lcqzc;" to mapOf("b" to "I", "d" to "I", "e" to list, "g" to "I", "n" to list, "z" to list),
        "Lcjty;" to mapOf("b" to "I", "f" to "I", "h" to "Lcjsb;", "i" to list, "o" to "I", "y" to bytes, "z" to bytes),
        "Lcjqy;" to mapOf("c" to "Lcjsb;", "e" to list),
        "Lcjrz;" to mapOf("d" to "Lcjsb;", "e" to list),
        "Lcjrw;" to mapOf("d" to "Lcjsb;", "o" to list, "s" to "I"),
        "Lcjnp;" to mapOf("c" to "I", "d" to "Ljava/lang/String;", "e" to "Ljava/lang/String;"),
        "Lcjsb;" to mapOf("a" to "Lcjsb;", "b" to "I", "c" to "I", "e" to "Lcjns;", "f" to "Lccbm;"),
        "Lcjnf;" to mapOf("a" to "Lcjnf;", "b" to "I", "c" to "I"),
        "Lcnqz;" to mapOf("instance" to "Lcnrh;"),
    ).forEach { (type, fields) ->
        val present = classDefBy(type).fields.associate { it.name to it.type }
        fields.forEach { (name, wanted) ->
            if (present[name] != wanted) throw PatchException("$type$name is ${present[name]}, not $wanted; Maps changed")
        }
    }
    mapOf(
        "Lcnrh;" to listOf("toBuilder", "clearMemoizedSerializedSize", "clearMemoizedHashCode"),
        "Lcnqz;" to listOf("copyOnWrite", "build"),
    ).forEach { (type, names) ->
        val present = classDefBy(type).methods.filter { it.parameterTypes.isEmpty() }.map { it.name }
        (names - present.toSet()).firstOrNull()?.let { throw PatchException("$type$it() not found; Maps changed") }
    }
    for ((type, method) in listOf(
        "Lcnrh;" to "mutableCopy(Lcnry;)Lcnry;", "Lcnpm;" to "toByteArray()[B", "Lbkbe;" to "p(Lcqza;)Lbkbe;", "Lbkbe;" to "g()I",
        "Lbkbe;" to "n(I)Lbkaz;", "Lbkaz;" to "v()Lbkas;", "Lxsi;" to "<init>(Lcqzl;Lazyg;ZJLazyi;Z)V",
    )) {
        if (classDefBy(type).methods.none { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == method }) {
            throw PatchException("$type$method not found; Maps changed")
        }
    }
}
