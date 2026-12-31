package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.CodeMap
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsClassesWhere
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.maps.written
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Charging stops Maps adds by itself on a route longer than the battery lasts. A switch of Google's turns that on, and
// several parts of Maps ask for it, so its answer is what changes: HybridBattery.withoutChargingStops comes first, and
// when it says so everybody gets Google's own "off".
//
// The switch has no name, but what it decides has: with it off, a route screen gets a stand-in that adds nothing and
// calls itself NoopAddChargingStopStateManager. From there the question goes back: what decides that the stand-in is
// made (CodeMap.decisions)? The answer is a question to another class; what decides that class's answer? The switch.

private const val STAND_IN = "NoopAddChargingStopStateManager"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.ChargingStopsHooks")

/** A yes-or-no question Maps asks another part of itself. */
private fun MethodReference.isQuestion() = returnType == "Z" && parameterTypes.isEmpty()

private fun List<MethodReference>.theOne(what: String): MethodReference = distinctBy { it.key() }.let { found ->
    found.singleOrNull() ?: throw PatchException("Charging stops: expected one $what, found ${found.map { it.key() }}")
}

/** Where Maps answers [question]: the methods with code in the classes that take it on. */
private fun answers(question: MethodReference): List<Pair<ClassDef, Method>> =
    mapsClassesWhere { question.definingClass in it.interfaces }.flatMap { owner ->
        owner.methods.filter { it.name == question.name && it.isQuestion() && it.implementation != null }.map { owner to it }
    }

internal fun passChargingStops(hybrid: String) {
    val standIn = mapsMethodsWhere { it.stringRef() == STAND_IN }.map { it.first.type }.distinct().singleOrNull()
        ?: throw PatchException("Charging stops: no single class is called $STAND_IN")

    val whetherMade = mapsMethodsWhere { it.opcode == Opcode.NEW_INSTANCE && it.typeName() == standIn }.mapNotNull { (owner, method) ->
        val map = CodeMap(owner, method)
        val made = map.code.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.typeName() == standIn }
        map.decisions(made).firstOrNull()?.let(map::testedCall)?.takeIf { it.isQuestion() }
    }.theOne("question before the stand-in is made")

    val switch = answers(whetherMade).flatMap { (owner, answer) -> behindAnswer(owner, answer) }.theOne("switch")
    val (owner, method) = answers(switch).singleOrNull()
        ?: throw PatchException("Charging stops: the switch ${switch.key()} is not answered in one place")
    val body = mutable(owner, method)
    if (body.implementation!!.registerCount < 2) throw PatchException("Charging stops: no register to spare in $method")
    body.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $hybrid->withoutChargingStops()Z
            move-result v0
            if-eqz v0, :google
            const/4 v0, 0x0
            return v0
        """,
        ExternalLabel("google", body.implementation!!.instructions.first()),
    )
    logger.info("Charging stops: Google's switch is $method")
}

/** The questions that decide what [answer] says, when it reads it from a field its class sets once, at the start. */
private fun behindAnswer(owner: ClassDef, answer: Method): List<MethodReference> {
    val field = answer.implementation!!.instructions.firstNotNullOfOrNull { it.takeIf { i -> i.opcode == Opcode.IGET_BOOLEAN }?.fieldRef() }
        ?: return emptyList()
    return owner.methods.filter { it.name == "<init>" && it.implementation != null }.flatMap { start ->
        val map = CodeMap(owner, start)
        val stored = map.code.indices.filter { at ->
            map.code[at].opcode == Opcode.IPUT_BOOLEAN && map.code[at].fieldRef()?.name == field.name
        }
        stored.flatMap { at ->
            val register = (map.code[at] as OneRegisterInstruction).registerA
            // What is stored: a question's answer itself, or a yes or no put there on the way.
            val asked = listOfNotNull(map.callBehind(register, at))
            val onTheWay = (0 until at).filter { map.code[it].written == register }.flatMap(map::decisions).mapNotNull(map::testedCall)
            (asked + onTheWay).filter { it.isQuestion() }
        }
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.typeName() = (this as ReferenceInstruction).reference.toString()
