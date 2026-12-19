package patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val MOOD = "Lcom/waze/MoodManager;"
private const val STRING = "Ljava/lang/String;"
private const val NATIVE = "Lcom/waze/NativeManager;"

private fun MutableMethod.anchor(reference: String): Int =
    implementation!!.instructions.withIndex().singleOrNull {
        (it.value as? ReferenceInstruction)?.reference?.toString() == reference
    }?.index ?: throw PatchException("Missing or ambiguous mood anchor: $reference")

internal fun BytecodePatchContext.installMoodMemory() {
    val manager = mutableClassDefBy(MOOD)
    val setter = manager.methods.single { it.parameterTypes == listOf(STRING, "Z", "Z") && it.returnType == "V" &&
        it.implementation != null }
    val listener = mutableClassDefBy("Lcom/waze/mywaze/moods/b;").methods.single { it.name == "onItemClick" }
    val choose = listener.anchor("$MOOD->${setter.name}(${STRING}ZZ)V")
    val call = listener.implementation!!.instructions[choose] as FiveRegisterInstruction
    // Only accepted taps count. The setter is also called by marketplace packages.
    listener.addInstructions(choose, """
        invoke-static {v${call.registerD}}, $WAZE_CUSTOMIZATION->moodPicked($STRING)V
    """.trimIndent())

    // Ask Waze to read the real mood on its native thread once initialization finishes.
    // Its normal callback below also handles profile refreshes later in the session.
    val init = mutableClassDefBy(NATIVE).methods.single { it.name == "InitNativeManager" }
    init.anchor("$MOOD->InitMoodManagerNTV()V")
    val end = init.implementation!!.instructions.last()
    if (end.opcode != Opcode.RETURN_VOID) throw PatchException("Unexpected Waze initialization exit")
    val singleton = manager.methods.single { it.returnType == MOOD && it.parameterTypes.isEmpty() }
    val refresh = mutableClassDefBy("Lcom/waze/MoodManagerBase;").methods.single { it.name == "refreshMoodJNI" }
    val read = refresh.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        .single { it.startsWith("$MOOD->") && it.endsWith("()V") }
    // The public refresh wrapper delegates to the package-private reader.
    val wrapper = manager.methods.single { m ->
        m.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString() == read } == true
    }
    init.addInstructionsWithLabels(init.implementation!!.instructions.size - 1, """
        invoke-static {}, $WAZE_CUSTOMIZATION->hasRememberedMood()Z
        move-result v0
        if-eqz v0, :done
        invoke-static {}, $MOOD->${singleton.name}()$MOOD
        move-result-object v0
        invoke-virtual {v0}, $MOOD->${wrapper.name}()V
    """.trimIndent(), ExternalLabel("done", end))

    val publish = manager.methods.single {
        it.parameterTypes == listOf(MOOD, "Z", "I", "I", "I", STRING, STRING)
    }
    val instructions = publish.implementation!!.instructions
    // All other profile fields have been applied here. p1..p5 are now scratch;
    // p0 is the manager and p6 is the mood about to be sent to observers.
    val at = instructions.size - 3
    if (instructions[at].opcode != Opcode.IGET_OBJECT ||
        instructions[at+1].opcode != Opcode.INVOKE_VIRTUAL ||
        (instructions[at+1] as FiveRegisterInstruction).registerD != 6 ||
        publish.implementation!!.registerCount != 7
    ) throw PatchException("Unexpected mood observer layout")
    val task = setter.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        .single { it.endsWith("-><init>($MOOD${STRING}ZZ)V") }
    // Use Waze's own setMoodNTV runnable with the picker flags (false, true).
    // Calling the public setter here would skip the native write when the last
    // displayed mood already matches the pinned one.
    publish.addInstructionsWithLabels(at, """
        invoke-static {p6}, $WAZE_CUSTOMIZATION->moodForRefresh($STRING)$STRING
        move-result-object p1
        if-eqz p1, :publish
        move-object p6, p1
        invoke-static {}, $WAZE_CUSTOMIZATION->submitMoodRestore()Z
        move-result p2
        if-eqz p2, :publish
        new-instance p2, ${task.substringBefore("->")}
        const/4 p3, 0x0
        const/4 p4, 0x1
        invoke-direct {p2, p0, p1, p3, p4}, $task
        invoke-static {p2}, $NATIVE->Post(Ljava/lang/Runnable;)Z
    """.trimIndent(), ExternalLabel("publish", instructions[at]))
}
