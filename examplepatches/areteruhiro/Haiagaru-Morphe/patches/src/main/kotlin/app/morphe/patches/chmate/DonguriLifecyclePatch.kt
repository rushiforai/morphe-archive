package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal fun BytecodePatchContext.patchDonguriLifecycle191() {
    val callback = mutableClassDefBy("Lo/pa\$1;")
    val preflight = callback.methods.single { it.name == "e" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    val instructions = checkNotNull(preflight.implementation).instructions
    val boardCheck = instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "Ljp/syoboi/a2chMate/client/BBSUrlInfo;->m()Z"
    }
    check(boardCheck >= 0 && instructions[boardCheck + 1].opcode == Opcode.MOVE_RESULT &&
        instructions[boardCheck + 2].opcode == Opcode.IF_EQZ)
    check(instructions.any {
        val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
        reference?.toString() == "Lo/getLoadedAd;->b()Ljava/lang/String;"
    })
    preflight.addInstructionsWithLabels(boardCheck + 3, """
        invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/DonguriLifecycleRefresh;->defer(Ljava/lang/Object;)Z
        move-result v1
        if-eqz v1, :native
        return-void
        :native
        nop
    """.trimIndent())
    callback.methods.add(MutableMethod(ImmutableMethod(
        callback.type, "haiagaruRunDonguriPreflight", emptyList(), "V", 0x1,
        emptySet(), emptySet(), ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList())
    )).apply {
        addInstructions(0, """
            invoke-direct {p0}, $preflight
            return-void
        """.trimIndent())
    })
}
