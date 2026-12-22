package app.threadripper.patches.youtube.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val BUFFER = "Lapp/threadripper/extension/youtube/PlaybackBuffer;"

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * LoadControl may not run again while the current load hangs. The existing playback loop
 * updates PlaybackInfo on every iteration, including while rendering the last buffered frames.
 */
internal fun hookPlaybackUpdates(player: MutableClass, loop: MutableMethod) {
    fun missing(what: String): Nothing = throw PatchException("Cannot identify $what in ${player.type}")
    val work = loop.implementation!!.instructions.toList()
    val updateIndex = work.indices.singleOrNull { i ->
        i > 0 && work[i - 1].call()?.let {
            it.definingClass == "Landroid/os/Trace;" && it.name == "beginSection"
        } == true && work[i].opcode == Opcode.INVOKE_DIRECT && work[i].call()?.definingClass == player.type
    } ?: missing("updatePlaybackPositions")
    val update = player.methods.single { it == work[updateIndex].call() }
    val positions = update.implementation!!.instructions.toList()

    // The second of two consecutive duration stores uses getTotalBufferedDurationUs(),
    // followed by the playWhenReady && playbackState == READY check.
    val store = positions.indices.singleOrNull { i ->
        i >= 4 && i + 4 < positions.size &&
            positions[i - 4].opcode == Opcode.IPUT_WIDE && positions[i - 3].opcode == Opcode.IGET_OBJECT &&
            positions[i - 2].opcode == Opcode.INVOKE_DIRECT && positions[i - 1].opcode == Opcode.MOVE_RESULT_WIDE &&
            positions[i].opcode == Opcode.IPUT_WIDE && positions[i + 2].opcode == Opcode.IGET_BOOLEAN &&
            positions[i + 4].opcode == Opcode.IGET
    } ?: missing("totalBufferedDurationUs")
    val info = positions[store - 3].field()!!
    val end = positions[store - 4].field()!!
    val buffered = positions[store].field()!!
    val playWhenReady = positions[store + 2].field()!!
    val state = positions[store + 4].field()!!
    if (info.definingClass != player.type || state.type != "I" ||
        listOf(end, buffered, playWhenReady, state).any { it.definingClass != info.type }
    ) missing("PlaybackInfo")
    val speedIndex = (store + 1 until positions.lastIndex).firstOrNull { i ->
        positions[i].field()?.definingClass == info.type && positions[i + 1].field()?.type == "F" &&
            positions[i].field()?.type == positions[i + 1].field()?.definingClass
    } ?: missing("playback speed")
    val parameters = positions[speedIndex].field()!!
    val speed = positions[speedIndex + 1].field()!!

    // shouldPlayWhenReady() checks both the user's intent and playback suppression.
    val playing = player.methods.singleOrNull { method ->
        method.returnType == "Z" && method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.take(5)?.let { code ->
                code.size == 5 && code[0].field() == info && code[1].field() == playWhenReady &&
                    code[2].opcode == Opcode.IF_EQZ && code[3].field()?.type == "I" &&
                    code[4].opcode == Opcode.IF_NEZ
            } == true
    } ?: missing("shouldPlayWhenReady")
    // The stuck-buffering check tests !isLoading before reading the buffered duration.
    val loading = work.indices.singleOrNull { i ->
        i + 2 < work.size && work[i].opcode == Opcode.IGET_BOOLEAN &&
            work[i].field()?.definingClass == info.type && work[i + 1].opcode == Opcode.IF_NEZ &&
            work[i + 2].field() == buffered
    }?.let { work[it].field() } ?: missing("isLoading")
    // The final boolean passed to LoadControl.Parameters is isRebuffering.
    val constructor = work.indices.singleOrNull { i ->
        work[i].call()?.let { it.name == "<init>" && it.parameterTypes.joinToString("").endsWith("JJFZJ") } == true
    } ?: missing("LoadControl.Parameters")
    val rebuffer = work.take(constructor).lastOrNull { it.opcode == Opcode.IGET_BOOLEAN }?.field()
        ?.takeIf { it.definingClass == player.type } ?: missing("isRebuffering")

    // Use a private method with its own locals. No assumptions about registers still live
    // across the trace section in the original method.
    val sample = ImmutableMethod(
        player.type, "trPlaybackUpdate", emptyList(), "V",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(12, emptyList(), null, null),
    ).toMutable()
    sample.addInstructions(
        0,
        """
            move-object v0, p0
            iget-object v10, p0, $info
            iget-wide v1, v10, $end
            iget-wide v3, v10, $buffered
            iget-object v5, v10, $parameters
            iget v5, v5, $speed
            invoke-direct {p0}, $playing
            move-result v6
            iget-boolean v7, v10, $loading
            iget v8, v10, $state
            iget-boolean v9, p0, $rebuffer
            invoke-static/range {v0 .. v9}, $BUFFER->update(Ljava/lang/Object;JJFZZIZ)V
            return-void
        """,
    )
    player.methods.add(sample)
    loop.addInstruction(updateIndex + 1, "invoke-direct/range {p0 .. p0}, $sample")
}
