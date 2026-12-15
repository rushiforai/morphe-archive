package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.baidumap.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val FOOT_BIKE_FLOATING_VIEW = "Lcom/baidu/baidumaps/route/footbike/widget/PubtravBannerFloatingEntryView;"

internal fun hideFootBikeFloatingEntry(owner: String, sourceName: String) {
    val view = FOOT_BIKE_FLOATING_VIEW
    val from = "Lcom/baidu/baidumaps/route/footbike/widget/PubtravBannerFloatingEntryView\$From;"
    val targets = listOf(
        "initCarbonEntryView" to "init($from)V",
        "refreshTabType" to "refreshTabType(Z$from)V"
    )

    val methods = classDefBy(owner).methods
    for ((name, signature) in targets) {
        val method = methods.single {
            it.name == name && it.returnType == "V" && it.parameterTypes.isEmpty()
        }.getMutableMethod()
        val index = method.referenceIndex(Opcode.INVOKE_VIRTUAL, "$view->$signature")
        val instructions = checkNotNull(method.implementation).instructions
        val registers = instructions[index].registersUsed
        val receiver = registers.first()
        val visibility = registers.last()
        val source = instructions.getOrNull(index - 1)
        check(source?.opcode == Opcode.SGET_OBJECT &&
            source.getReference<FieldReference>()?.toString() == "$from->$sourceName:$from" &&
            source.registersUsed == listOf(visibility) && receiver != visibility &&
            !instructions.hasBranchTargetIn(index..index)) {
            "Unexpected floating entry flow: $sourceName/$name"
        }

        method.replaceInstruction(index, "invoke-virtual {v$receiver, v$visibility}, Landroid/view/View;->setVisibility(I)V")
        method.replaceInstruction(index - 1, "const/16 v$visibility, 0x8")
    }
}
