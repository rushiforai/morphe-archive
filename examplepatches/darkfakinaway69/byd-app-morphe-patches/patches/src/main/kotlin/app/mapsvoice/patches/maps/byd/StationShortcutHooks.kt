package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

// The search card's shortcut row (owner, 2026-12-20: fuel stations or charging stations in the shortcuts, chosen in the
// settings). Maps takes the row from one of three lists in its server settings: the electric car's (charging stations),
// the plug-in hybrid's, or everyone else's (fuel stations), with a number of shortcuts for each. It picks the list, and
// the number, with two questions to the vehicle:
//
//     if (vehicle.isElectricOnly()) row = electric list
//     else if (vehicle.isPlugInHybrid()) row = hybrid list
//     else row = regular list
//
// (26.11: three places, the list and the number twice, all reading the same server settings.) The battery planner
// makes Maps see its demo electric car, so the row has charging stations. Both answers, in those places only, pass
// through HybridBattery.shortcutElectric / shortcutHybrid: Fuel says no to both (the regular list), Charging says yes to
// the first, Automatic keeps Maps' answers. The planner and every other question stay Maps'.
//
// Found in Maps' own structure:
// 1. the vehicle interface: the one implemented by the demo electric car, the class logging "no EvConnectorType named";
// 2. its plug-in hybrid question: the demo car answers it with a plain false (its only boolean that does);
// 3. the places asking it right where the first question, answered no, branches to: the row's choices. They must all
//    read fields of one class (the server settings with the three lists) and be at most four.
// Steps 1 and 2 must find exactly one; otherwise the patch fails.

private const val DEMO_CAR_LOG = "no EvConnectorType named"
// Instance field reads. (Not by name: in Kotlin, Opcode.name is dexlib2's own "iget-object", not the enum's name.)
private val FIELD_READS = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.StationShortcutHooks")

private fun Instruction.booleanCallOn(type: String) = methodRef()?.takeIf {
    opcode == Opcode.INVOKE_INTERFACE && it.definingClass == type && it.parameterTypes.isEmpty() && it.returnType == "Z"
}

internal fun chooseStationShortcuts(hybrid: String) {
    // 1. The demo electric car and its vehicle interface.
    val demo = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        if (classDef.methods.any { m ->
                m.implementation?.instructions?.any { it.stringRef()?.contains(DEMO_CAR_LOG) == true } == true
            }
        ) {
            demo += classDef
        }
    }
    val car = demo.singleOrNull() ?: throw PatchException("Expected one class logging '$DEMO_CAR_LOG', found ${demo.map { it.type }}")
    val vehicle = car.interfaces.singleOrNull()
        ?: throw PatchException("Expected the demo car ${car.type} to implement one interface, found ${car.interfaces}")

    // 2. The question the demo car answers with a plain false.
    val falses = car.methods.filter { m ->
        val code = m.implementation?.instructions?.toList()
        m.returnType == "Z" && m.parameterTypes.isEmpty() && code != null && code.size == 2 &&
            code[0].opcode == Opcode.CONST_4 && code[1].opcode == Opcode.RETURN &&
            (code[0] as NarrowLiteralInstruction).narrowLiteral == 0
    }.map { it.name }
    val hybridQuestion = falses.singleOrNull()
        ?: throw PatchException("Expected one boolean the demo car ${car.type} answers with false, found $falses")

    // 3. The places that ask it where the first question, answered no, goes.
    data class Site(val classDef: ClassDef, val method: Method, val electricResult: Int, val hybridResult: Int)
    val sites = mutableListOf<Site>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            if (code.none { it.booleanCallOn(vehicle)?.name == hybridQuestion }) return@forEach
            val address = IntArray(code.size + 1)
            code.forEachIndexed { i, instruction -> address[i + 1] = address[i] + instruction.codeUnits }
            val indexAt = address.withIndex().associate { (i, a) -> a to i }
            for (i in 0 until code.size - 2) {
                val first = code[i].booleanCallOn(vehicle) ?: continue
                if (first.name == hybridQuestion || code[i + 1].opcode != Opcode.MOVE_RESULT ||
                    code[i + 2].opcode != Opcode.IF_EQZ ||
                    (code[i + 1] as OneRegisterInstruction).registerA != (code[i + 2] as OneRegisterInstruction).registerA
                ) {
                    continue
                }
                val target = indexAt[address[i + 2] + (code[i + 2] as OffsetInstruction).codeOffset] ?: continue
                if (code[target].booleanCallOn(vehicle)?.name != hybridQuestion) continue
                if (code.getOrNull(target + 1)?.opcode != Opcode.MOVE_RESULT) continue
                sites += Site(classDef, method, i + 1, target + 1)
            }
        }
    }
    val names = sites.map { "${it.classDef.type}->${it.method.name}" }
    if (sites.isEmpty() || sites.size > 4 || sites.distinctBy { it.classDef.type to it.method }.size != sites.size) {
        throw PatchException("Expected one to four shortcut-row choices asking $vehicle->$hybridQuestion, found $names")
    }
    val shared = sites.map { site ->
        site.method.implementation!!.instructions.mapNotNull { i ->
            i.fieldRef()?.definingClass?.takeIf { i.opcode in FIELD_READS && isMapsCode(it) }
        }.toSet()
    }.reduce { a, b -> a intersect b }
    if (shared.isEmpty()) throw PatchException("The shortcut-row choices $names read no settings class in common")

    sites.forEach { site ->
        val method = mutable(site.classDef, site.method)
        // The later one first, so the earlier index stays right.
        listOf(site.hybridResult to "shortcutHybrid", site.electricResult to "shortcutElectric").forEach { (at, hook) ->
            val register = (method.implementation!!.instructions.toList()[at] as OneRegisterInstruction).registerA
            method.addInstructions(
                at + 1,
                """
                    invoke-static/range { v$register .. v$register }, $hybrid->$hook(Z)Z
                    move-result v$register
                """.trimIndent(),
            )
        }
    }
    logger.info("Station shortcuts: $names ($vehicle, hybrid question $hybridQuestion, settings $shared)")
}
