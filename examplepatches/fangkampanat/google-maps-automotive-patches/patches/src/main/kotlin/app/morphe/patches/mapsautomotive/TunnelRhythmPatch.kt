package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Tunnel rhythm: without GPS, Maps publishes a dead-reckoned position about every second instead of every
// 1300 ms plus the computing time. See TunnelRhythm.
// - The timer task: the Runnable whose run() holds "LocationPipeline lackOfGps" (odw in 26.10.120003.E). Its
//   start calls TunnelRhythm.taskStart().
// - The restart: the one method of the pipeline class (the task's field type, oec) that creates the task
//   (new-instance), reads a long field (the timeout, af) and schedules the task with
//   ScheduledExecutorService.schedule(Runnable, long, TimeUnit). The long passes through TunnelRhythm.delay(long).

private const val TUNNEL_RHYTHM = "Lapp/morphe/extension/mapsautomotive/patches/TunnelRhythm;"
private const val LACK_OF_GPS = "LocationPipeline lackOfGps"
private const val SCHEDULE = "Ljava/util/concurrent/ScheduledExecutorService;->schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;"
private val rhythmLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.TunnelRhythmPatch")

@Suppress("unused")
val tunnelRhythmPatch = bytecodePatch(
    name = "Tunnel rhythm",
    description = "Without GPS (tunnels), Maps places the arrow about every second instead of every 1.5-2 s. " +
        "A switch in the Position and arrow row in Settings.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(TUNNEL_RHYTHM, "taskStart", listOf(), "V")
        requireExtensionMethod(TUNNEL_RHYTHM, "delay", listOf("J"), "J")

        val task = lackOfGpsTask()
        mutableMethodOf(task).addInstruction(0, "invoke-static {}, $TUNNEL_RHYTHM->taskStart()V")

        val (restart, read) = timerRestart(task.definingClass)
        val register = (restart.implementation!!.instructions.elementAt(read) as TwoRegisterInstruction).registerA
        mutableMethodOf(restart).addInstructions(
            read + 1,
            """
                invoke-static/range { v$register .. v${register + 1} }, $TUNNEL_RHYTHM->delay(J)J
                move-result-wide v$register
            """,
        )
        IncludedFeatures.features += "tunnel_rhythm"
        addPositionArrowRow()
        rhythmLogger.info("Tunnel rhythm: task ${task.definingClass}, restart ${restart.definingClass}->${restart.name} at $read")
    }
}

private fun Method.strings(): List<String> =
    implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string } ?: emptyList()

/** run()V of the Runnable that holds "LocationPipeline lackOfGps". */
private fun BytecodePatchContext.lackOfGpsTask(): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/") || "Ljava/lang/Runnable;" !in classDef.interfaces) return@classDefForEach
        classDef.methods.filter { it.name == "run" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            .filter { LACK_OF_GPS in it.strings() }
            .forEach { found += it }
    }
    return found.singleOrNull() ?: throw PatchException("Tunnel rhythm: expected one lackOfGps task, found ${found.map { it.definingClass }}")
}

/** The pipeline method that creates the task, reads a long field of its own class and schedules the task; the read's index. */
private fun BytecodePatchContext.timerRestart(taskType: String): Pair<Method, Int> {
    val pipeline = classDefBy(taskType).fields.singleOrNull { it.type.startsWith("L") }?.type
        ?: throw PatchException("Tunnel rhythm: $taskType has no single object field (the pipeline)")
    val found = mutableListOf<Pair<Method, Int>>()
    classDefBy(pipeline).methods.forEach { method ->
        val code = method.implementation?.instructions?.toList() ?: return@forEach
        val creates = code.any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == taskType }
        if (!creates) return@forEach
        val schedule = code.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.let { r -> r is MethodReference && "${r.definingClass}->${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}" == SCHEDULE }
        }
        if (schedule < 0) return@forEach
        val reads = (0 until schedule).filter { i ->
            code[i].opcode == Opcode.IGET_WIDE && ((code[i] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == pipeline && it.type == "J" }
        }
        val read = reads.singleOrNull() ?: return@forEach
        found += method to read
    }
    return found.singleOrNull()
        ?: throw PatchException("Tunnel rhythm: expected one timer restart in $pipeline, found ${found.map { it.first.name }}")
}
