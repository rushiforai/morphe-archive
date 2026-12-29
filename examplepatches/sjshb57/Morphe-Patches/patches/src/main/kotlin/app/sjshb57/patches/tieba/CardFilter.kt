package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

internal fun feedComponentParser(component: String): MutableMethod =
    classDefByStrings(component).flatMap { it.methods }.single {
        it.returnType == "V" && it.hasString(component) && it.hasString("feedExtraData")
    }.getMutableMethod()

internal fun skipHomeThreadsWhen(predicate: String) {
    val thread = "Lcom/baidu/tbadk/core/data/ThreadData;"
    val test = classDefBy(thread).methods.single {
        it.name == predicate && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    val parser = mutableClassDefBy(classDefByStrings("解析page_data").single()).methods.single {
        it.returnType == "Landroid/util/Pair;" && "Ltbclient/Personalized/DataRes\$Builder;" in it.parameterTypes &&
            it.calls(thread)
    }
    val loop = parser.referenceIndex(Opcode.INVOKE_INTERFACE, "Ljava/util/Iterator;->hasNext()Z")
    val position = parser.referenceIndex(Opcode.IPUT, "$thread->floorPosition:I")
    val store = checkNotNull(parser.implementation).instructions[position] as TwoRegisterInstruction
    val item = parser.registerName(store.registerB)
    parser.addInstructions(
        position,
        """
            invoke-virtual {$item}, $test
            move-result t0
            if-nez t0, :next
        """,
        ExternalLabel("next", loop)
    )
}
