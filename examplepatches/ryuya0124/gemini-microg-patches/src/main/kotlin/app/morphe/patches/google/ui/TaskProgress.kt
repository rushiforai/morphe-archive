package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/** Use the current conversation's controller, never a process-wide copy of task data. */
internal fun bindTaskProgress(): Boolean {
    val state = classDefByStrings("AgentTaskPanelUiState(tasks=").single()
    val controller = classDefByStrings("Ma-Robin-AgentTaskPanel").single { owner ->
        owner.instanceFields.any { it.type == state.type }
    }
    val feature = classDefByStrings("output_artifact_action").single { owner ->
        owner.instanceFields.any { it.type == controller.type }
    }
    val target = feature.instanceFields.single { it.type == controller.type }

    // Older builds update the controller directly inside the feature. Only split
    // implementations have a second owner that constructs the panel state.
    fun writesState(owner: ClassDef) =
        owner.methods.any { method ->
            method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == state.type
            } == true
        }
    if (writesState(feature)) return false
    val monitor = classDefByStrings("Ma-Robin-AgentChatMonitor").single { owner ->
        owner.instanceFields.any { it.type == controller.type } &&
            feature.instanceFields.any { it.type == owner.type } && writesState(owner)
    }
    val store = feature.instanceFields.single { it.type == monitor.type }
    val shared = monitor.instanceFields.single { it.type == controller.type }
    check(AccessFlags.PUBLIC.isSet(shared.accessFlags) && AccessFlags.FINAL.isSet(shared.accessFlags))
    val ctor = mutableClassDefBy(feature).methods.single { it.name == "<init>" && controller.type in it.parameterTypes }
    val body = ctor.instructions.toList()
    fun assignment(field: String) = body.indices.single { i ->
        body[i].opcode == Opcode.IPUT_OBJECT && (body[i] as ReferenceInstruction).reference.toString() == field
    }
    val pos = assignment(target.toString())
    val init = assignment(store.toString())
    val write = body[pos] as TwoRegisterInstruction
    val dst = write.registerA
    val self = write.registerB
    check(init < pos && (body[init] as TwoRegisterInstruction).registerB == self && dst != self)
    check(ctor.parameterTypes.none { it == "J" || it == "D" })
    check(self == ctor.implementation!!.registerCount - ctor.parameterTypes.size - 1)
    check(dst == self + 1 + ctor.parameterTypes.indexOf(controller.type))
    ctor.addInstructions(pos, """
        iget-object v$dst, v$self, $store
        iget-object v$dst, v$dst, $shared
    """.trimIndent())
    return true
}
