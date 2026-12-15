package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideTaxiResultMyEntryPatch = patch(
    name = "Hide Taxi Result My Entry",
    description = "Hides the My shortcut on the taxi route result page while retaining it on the taxi home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/homepage/scene/card/MidCardNoTab;"
        val view = "Lmap/android/baidu/rentcaraar/homepage/entry/my/HomePageUserCenterView;"
        val method = classDefBy(owner).methods.single {
            it.name == "onShow" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I")
        }.getMutableMethod()
        val index = method.referenceIndex(Opcode.INVOKE_VIRTUAL, "$view->setResultPage(Z)V")
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        val (receiver, result) = instructions[index].registersUsed
        check(receiver != result && maxOf(receiver, result) < method.p0Register &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.RETURN_VOID) {
            "Unexpected taxi result entry visibility flow"
        }

        method.addInstructions(index + 1, """
            if-eqz v$result, :visibility_ready
            const/16 v$result, 0x8
            :visibility_ready
            invoke-virtual {v$receiver}, $view->getMyEntryIcon()Landroid/view/View;
            move-result-object v$receiver
            invoke-virtual {v$receiver, v$result}, Landroid/view/View;->setVisibility(I)V
        """.trimIndent())
    }
}
