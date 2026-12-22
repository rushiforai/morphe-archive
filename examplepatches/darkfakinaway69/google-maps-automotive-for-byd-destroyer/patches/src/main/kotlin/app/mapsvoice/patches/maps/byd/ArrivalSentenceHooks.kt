package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// The place card's sentences "Arrive with 20%" and "Return with 9%" (owner's photo, 2026-12-20: on a hybrid the engine
// keeps the battery, so 9% never happens). They don't go through BatteryOnArrivalInfo: Maps writes them with one helper,
// getString(the sentence, the percentage). Its result passes through HybridBattery.arrivalSentence: in Hybrid never
// below the kept level, with the fuel after it, as everywhere else.
//
// Found by the sentences' string ids: the call returning a String that takes them (as an Integer) right after they are
// loaded. Both must lead to the same one helper; otherwise the patch fails.

private const val STRING = "Ljava/lang/String;"
private const val INTEGER = "Ljava/lang/Integer;"
private val SENTENCES = listOf("CAR_EV_ARRIVE_WITH_BATTERY_TEXT", "CAR_EV_RETURN_WITH_BATTERY_TEXT")
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.ArrivalSentenceHooks")

internal fun passArrivalSentences(hybrid: String) {
    val ids = SENTENCES.map { resourceId(ResourceType.STRING, it).toInt() }.toSet()
    val helpers = mutableSetOf<String>()
    var helper: MethodReference? = null
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { at, instruction ->
                val literal = (instruction as? NarrowLiteralInstruction)?.narrowLiteral ?: return@forEachIndexed
                if (literal !in ids) return@forEachIndexed
                // The id, boxed, then the helper taking it: within the next few instructions.
                code.subList(at + 1, minOf(code.size, at + 8)).firstNotNullOfOrNull { next ->
                    next.methodRef()?.takeIf {
                        it.returnType == STRING && it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == INTEGER
                    }
                }?.let {
                    helpers += "${it.definingClass}->${it.name}"
                    helper = it
                }
            }
        }
    }
    val call = helper?.takeIf { helpers.size == 1 }
        ?: throw PatchException("Expected one helper writing the arrival sentences, found $helpers")
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type != call.definingClass) return@classDefForEach
        classDef.methods.filter {
            it.name == call.name && it.returnType == STRING &&
                it.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString)
        }.forEach { found += classDef to it }
    }
    val (classDef, method) = found.singleOrNull()
        ?: throw PatchException("Expected one ${call.definingClass}->${call.name}, found ${found.size}")
    val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) throw PatchException("No return in $method")
    val m = mutable(classDef, method)
    returns.reversed().forEach { (at, instruction) ->
        val register = (instruction as OneRegisterInstruction).registerA
        m.addInstructionsAtControlFlowLabel(
            at,
            """
                invoke-static/range { v$register .. v$register }, $hybrid->arrivalSentence($STRING)$STRING
                move-result-object v$register
            """,
        )
    }
    logger.info("Arrival sentences: ${classDef.type}->${method.name} (${returns.size} returns)")
}
