package app.mapsvoice.patches

import app.mapsvoice.patches.maps.CodeMap
import app.mapsvoice.patches.maps.isPartOfMaps
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Which voice Maps speaks with. Maps has two: the text-to-speech engine on the device, and Google's online voice. A
// setting from Google's servers says which of them it makes when it starts speaking: 1 the device's, 2 the online one,
// 3 both (and then mostly the online one speaks). While another engine than Google's is chosen, Maps gets a 1, so the
// chosen engine speaks everything.
//
// The setting is an ordinary number among others, so it is recognized by trying it out: CodeMap follows Maps' code with
// a 1 and with a 2 in it, and the setting is the one number with which Maps then makes one voice only, each time the
// other one. No such number, or more than one, fails the patch.

private const val VOICE_FILES = "tts-temp"
private const val DEVICE = 1
private const val ONLINE = 2

/** Passes the setting through [filter] (a static method, number to number) where Maps reads it; returns where. */
internal fun chooseVoice(filter: String): String {
    val (owner, method) = mapsMethodsWhere { it.stringRef() == VOICE_FILES }.singleOrNull()
        ?: throw PatchException("Maps' voices are not made in one place")
    val map = CodeMap(owner, method)
    val voices = voicesMade(map)

    /** The voices made with [value] in [register] from [start] on; null unless they are the same every time. */
    fun madeWith(value: Int, start: Int, register: Int): Set<String>? = map.runs(start, register, value)
        ?.map { run -> run.mapNotNull(voices::get).toSet() }?.distinct()?.singleOrNull()

    val settings = map.code.indices.drop(1).mapNotNull { at ->
        val number = map.code[at]
        if (number.opcode != Opcode.MOVE_RESULT || map.code[at - 1].methodRef()?.returnType != "I") return@mapNotNull null
        val register = (number as OneRegisterInstruction).registerA
        val device = madeWith(DEVICE, at + 1, register)?.singleOrNull() ?: return@mapNotNull null
        val online = madeWith(ONLINE, at + 1, register)?.singleOrNull() ?: return@mapNotNull null
        if (device == online) null else Triple(at, register, device)
    }
    val (at, register, device) = settings.singleOrNull()
        ?: throw PatchException("Expected one voice setting in $method, found ${settings.size}")

    mutable(owner, method).addInstructions(
        at + 1,
        """
            invoke-static/range { v$register .. v$register }, $filter
            move-result v$register
        """,
    )
    return "$method (after $at; 1 makes $device only)"
}

/**
 * The calls in [map] that make a voice, with the class each makes: the two different classes made there that do the
 * same job, being of one interface of Maps.
 */
private fun voicesMade(map: CodeMap): Map<Int, String> {
    val made = map.code.withIndex().mapNotNull { (at, call) ->
        val type = call.methodRef()?.takeIf { call.opcode == Opcode.INVOKE_VIRTUAL }?.returnType ?: return@mapNotNull null
        if (type.startsWith("L") && isPartOfMaps(type)) at to type else null
    }.toMap()
    val jobs = made.values.distinct().flatMap { type ->
        classDefByOrNull(type)?.interfaces.orEmpty().filter(::isPartOfMaps).map { it to type }
    }.groupBy({ it.first }, { it.second })
    val pair = jobs.values.singleOrNull { it.size == 2 }
        ?: throw PatchException("Expected two kinds of voices in ${map.method}, found $jobs")
    return made.filterValues { it in pair }
}
