package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Keeps Maps on its older map renderer, part of the core patch (MapRenderer has the why). In 26.11.300005.E:
// - Google's server has a switch for the newer one (ague.c). A task (rbp.run) stores it for the next start as the start-up
//   switch ENABLE_GEOXP_MAPCORE (rbn.bf). It reads the two next to each other, which is how the server's one is found here.
// - At start Maps reads the stored one (sbl.mC and ukn.mC, through sck.p). These reads go through MapRenderer.atStart.
// - The server's one is read for a start without stored switches (njd.b), and for the requests for Google's settings and
//   for offline maps, which say which renderer is in use (qzf.a). These reads go through MapRenderer.now. The task still
//   stores Google's own switch.
// - Maps asks one method which renderer is in use (wmd.c). It is found by the map's dump, which prints "Legacy Renderer" or
//   "Shared Renderer" by its answer. The answer goes to MapRenderer.draws, for the problem report.
// Every count must match, and no jump may lead behind one of the four reads.

private const val MAP_RENDERER = "Lapp/morphe/extension/mapsautomotive/patches/MapRenderer;"
private const val NEWER_RENDERER_SWITCH = "ENABLE_GEOXP_MAPCORE"
private const val OLDER_RENDERER = "Legacy Renderer"
private const val NEWER_RENDERER = "Shared Renderer"
private val DUMP_PARAMETERS = listOf("Ljava/lang/String;", "Ljava/io/PrintWriter;")
private val rendererLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.MapRendererPatch")

private fun noRenderer(message: String): Nothing = throw PatchException("Map renderer: $message")
private fun Method.rendererCode() = implementation?.instructions?.toList() ?: emptyList()
private fun Instruction.rendererField() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.rendererCall() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.rendererText() = stringReferenceOf(this)?.string
private fun FieldReference.rendererKey() = "$definingClass->$name:$type"

internal fun BytecodePatchContext.keepOlderRenderer() {
    requireExtensionMethod(MAP_RENDERER, "atStart", listOf("Z"), "Z")
    requireExtensionMethod(MAP_RENDERER, "now", listOf("Z"), "Z")
    requireExtensionMethod(MAP_RENDERER, "draws", listOf("Z"), "V")
    val stored = storedSwitch()
    val (startReads, task, server) = switchReads(stored)
    val serverReads = mapsReads(server).filter { (method, _) -> method.definingClass != task.definingClass }
    if (serverReads.size != 2 || serverReads.any { (method, index) -> method.rendererCode()[index].opcode != Opcode.IGET_BOOLEAN }) {
        noRenderer("expected two reads of ${server.rendererKey()} beside $task, found ${serverReads.joinToString { "${it.first}" }}")
    }
    val answer = rendererAnswer()

    passRead(startReads, "atStart")
    passRead(serverReads, "now")
    reportAnswer(answer)
    rendererLogger.info(
        "Map renderer: ${stored.rendererKey()} in ${startReads.joinToString { "${it.first}" }}, ${server.rendererKey()} in " +
            "${serverReads.joinToString { "${it.first}" }}, answer $answer",
    )
}

private fun BytecodePatchContext.mapsMethods(wanted: (Method) -> Boolean = { true }): List<Method> {
    val methods = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lapp/morphe/extension/")) classDef.methods.filterTo(methods, wanted)
    }
    return methods
}

/** Every use of [field] in Maps' code. */
private fun BytecodePatchContext.mapsReads(field: FieldReference): List<Pair<Method, Int>> {
    val key = field.rendererKey()
    return mapsMethods { method ->
        method.implementation?.instructions?.any { it.rendererField()?.rendererKey() == key } == true
    }.flatMap { method ->
        val code = method.rendererCode()
        code.indices.filter { code[it].rendererField()?.rendererKey() == key }.map { method to it }
    }
}

/** The constant of the start-up switch: its name, the constructor call and the store of the new constant. */
private fun BytecodePatchContext.storedSwitch(): FieldReference {
    val constants = mapsMethods { it.name == "<clinit>" }.flatMap { method ->
        val code = method.rendererCode()
        code.indices.filter { code[it].rendererText() == NEWER_RENDERER_SWITCH }.map { name ->
            val store = (name + 1..minOf(code.lastIndex, name + 5)).firstOrNull { code[it].opcode == Opcode.SPUT_OBJECT }
            val field = store?.let { code[it].rendererField() }
            if (field == null || field.definingClass != method.definingClass || field.type != method.definingClass ||
                code[store - 1].rendererCall()?.let { it.name == "<init>" && it.definingClass == field.type } != true
            ) {
                noRenderer("unexpected use of $NEWER_RENDERER_SWITCH in $method")
            }
            field
        }
    }
    return constants.singleOrNull() ?: noRenderer("expected one $NEWER_RENDERER_SWITCH, found ${constants.size}")
}

/** The two reads of the [stored] switch (the index of each result), the task that stores it, and the server's switch it stores. */
private fun BytecodePatchContext.switchReads(stored: FieldReference): Triple<List<Pair<Method, Int>>, Method, FieldReference> {
    val reads = mutableListOf<Pair<Method, Int>>()
    val tasks = mutableListOf<Pair<Method, FieldReference>>()
    mapsReads(stored).filter { (method, _) -> method.definingClass != stored.definingClass }.forEach { (method, index) ->
        val code = method.rendererCode()
        val next = (index + 1..minOf(code.lastIndex, index + 2))
        val ask = next.firstOrNull { at ->
            code[at].rendererCall()?.let { it.returnType == "Z" && it.parameterTypes.map { type -> type.toString() } == listOf(stored.type) } == true
        }
        val server = next.firstOrNull { code[it].opcode == Opcode.IGET_BOOLEAN }
        when {
            ask != null && code.getOrNull(ask + 1)?.opcode == Opcode.MOVE_RESULT -> reads += method to ask + 1
            server != null -> tasks += method to code[server].rendererField()!!
            else -> noRenderer("unexpected use of ${stored.rendererKey()} in $method at $index")
        }
    }
    val task = tasks.singleOrNull()
    if (reads.size != 2 || task == null) {
        noRenderer("expected two reads of ${stored.rendererKey()} and one store, found ${reads.joinToString { "${it.first}" }} and ${tasks.joinToString { "${it.first}" }}")
    }
    return Triple(reads, task.first, task.second)
}

/** Maps' answer to which renderer is in use: the ()Z call right before the dump's two names. */
private fun BytecodePatchContext.rendererAnswer(): Method {
    val dumps = mapsMethods { method -> method.parameterTypes.map { it.toString() } == DUMP_PARAMETERS }.filter { method ->
        method.rendererCode().mapNotNull { it.rendererText() }.containsAll(listOf(OLDER_RENDERER, NEWER_RENDERER))
    }
    val dump = dumps.singleOrNull() ?: noRenderer("expected one dump of the renderer, found ${dumps.joinToString()}")
    val code = dump.rendererCode()
    val older = code.indexOfFirst { it.rendererText() == OLDER_RENDERER }
    val answer = (older - 1 downTo maxOf(0, older - 4)).firstNotNullOfOrNull { code[it].rendererCall() }
    if (answer == null || answer.returnType != "Z" || answer.parameterTypes.isNotEmpty()) noRenderer("unexpected dump in $dump")
    return classDefByOrNull(answer.definingClass)?.methods?.singleOrNull {
        it.name == answer.name && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: noRenderer("no $answer")
}

/** Each read's value goes through MapRenderer.[hook]. */
private fun BytecodePatchContext.passRead(reads: List<Pair<Method, Int>>, hook: String) {
    if (reads.map { "${it.first}" }.toSet().size != reads.size) noRenderer("two reads in one method: ${reads.joinToString { "${it.first}" }}")
    reads.forEach { (method, index) ->
        val code = method.rendererCode()
        if (index + 1 in jumpTargets(method, code)) noRenderer("a jump leads behind the read in $method at $index")
        val register = (code[index] as OneRegisterInstruction).registerA
        mutableMethodOf(method).addInstructions(
            index + 1,
            """
                invoke-static/range { v$register .. v$register }, $MAP_RENDERER->$hook(Z)Z
                move-result v$register
            """.trimIndent(),
        )
    }
}

/** At every return the answer goes to MapRenderer.draws and stays as it is. */
private fun BytecodePatchContext.reportAnswer(answer: Method) {
    val code = answer.rendererCode()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN }
    if (returns.isEmpty()) noRenderer("$answer returns nothing")
    val method = mutableMethodOf(answer)
    returns.sortedDescending().forEach { index ->
        val register = (code[index] as OneRegisterInstruction).registerA
        // In place of the return, so jumps to it pass here too.
        method.replaceInstruction(index, "invoke-static/range { v$register .. v$register }, $MAP_RENDERER->draws(Z)V")
        method.addInstructions(index + 1, "return v$register")
    }
}
