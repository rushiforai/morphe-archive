package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val VOICE = "Ltw/maps/MapsVoice;"

/**
 * Lets tw.maps.MapsVoice say sentences with the voice guidance of Maps. In Maps 26.49 names:
 *  - bnhj is that guidance, made once. l has something said (bnlv) of a kind (bnks) that is ready to be played (bnkk), and
 *    tells a bnko when it begins and ends; D says whether there is nothing to say, I whether a kind is not muted.
 *  - bnhj.J (bnke) has the sound of a text: d asks the server for it, as urgent as a bmsa says, f says whether it is there,
 *    a gives it.
 *  - bnhj.I (bniw) makes a file ready to be played, as loud (bnkz) as the setting of Maps (bagn) says.
 *  - bmkx.g is told once a second when the next turn will be spoken, by which Maps chooses the time for its own reports.
 */
internal fun BytecodePatchContext.spokenAlerts() {
    voiceNames()

    val made = mutableClassDefBy("Lbnhj;").methods.singleOrNull { it.name == "<init>" } ?: throw PatchException("bnhj is made in several ways; Maps changed")
    val begun = made.implementation!!.instructions.indexOfFirst {
        it.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) && (it as ReferenceInstruction).reference.toString() == "Ljava/lang/Object;-><init>()V"
    }
    if (begun < 0) throw PatchException("bnhj is made differently; Maps changed")
    made.addInstructions(begun + 1, "invoke-static/range { p0 .. p0 }, $VOICE->made(Ljava/lang/Object;)V")

    val next = mutableClassDefBy("Lbmkx;").methods.singleOrNull { it.name == "g" && it.parameterTypes.map(CharSequence::toString) == listOf("J") }
        ?: throw PatchException("bmkx.g(long) not found; Maps changed")
    if (next.implementation!!.instructions.none { (it as? ReferenceInstruction)?.reference?.toString() == "Lbmeo;->e(J)V" }) {
        throw PatchException("bmkx.g does something else; Maps changed")
    }
    next.addInstructions(0, "invoke-static/range { p1 .. p2 }, $VOICE->nextAt(J)V")
}

/** What tw.maps.MapsVoice finds by name. A missing one would only show at run time, as tones. */
private fun BytecodePatchContext.voiceNames() {
    fun type(name: String): ClassDef = classDefByOrNull(name) ?: throw PatchException("$name not found; Maps changed")

    val fields = type("Lbnhj;").fields.associate { it.name to it.type }
    for ((name, wanted) in mapOf("I" to "Lbnit;", "e" to "Lbagn;")) if (fields[name] != wanted) throw PatchException("bnhj.$name is ${fields[name]}; Maps changed")

    for ((name, method) in listOf(
        "Lbnhj;" to "l(Lbnlv;Lbnks;Lbnkk;Lbnko;)Lcom/google/common/util/concurrent/ListenableFuture;", "Lbnhj;" to "D()Z", "Lbnhj;" to "I(Lbnks;)Z", "Lbnhj;" to "J()Lbnke;",
        "Lbnke;" to "d(Lbnlv;Lbnjv;Lbmsa;Lbnks;)V", "Lbnke;" to "f(Lbnlv;)Z", "Lbnke;" to "a(Lbnlv;)Lbnkk;",
        "Lbniw;" to "a(Ljava/io/File;Lbnkz;Lbnkj;)Lbnkk;", "Lbnkz;" to "a(Lbagn;)Lbnkz;",
        "Lbnkk;" to "f()Z", "Lbnkk;" to "j()J", "Lbnkk;" to "l()V", "Lbnko;" to "a(Lbnkn;Lbnkj;)V", "Lbnko;" to "b(JLbnkj;)V",
    )) {
        if (type(name).methods.none { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == method }) throw PatchException("$name$method not found; Maps changed")
    }
    if ("Lbnit;" !in type("Lbniw;").interfaces || type("Lbnko;").methods.count() != 2) throw PatchException("bniw or bnko is something else; Maps changed")

    val spec = type("Lbnlv;").methods.filter { it.name == "<init>" }.map { it.parameterTypes.joinToString("") }
    if (spec != listOf("Lbnlu;Lyjd;Ljava/lang/String;Ljava/lang/String;Lyhm;Lcnqd;ILccbp;Lcjru;Lbkas;Z")) throw PatchException("bnlv is made differently; Maps changed")

    for ((name, constant) in listOf("Lbnlu;" to "OTHER", "Lbnks;" to "TRAFFIC_REPORT", "Lbnkj;" to "LOCAL", "Lbmsa;" to "SOON")) {
        val texts = type(name).methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()
        if (type(name).superclass != "Ljava/lang/Enum;" || constant !in texts) throw PatchException("$name has no $constant; Maps changed")
    }
}
