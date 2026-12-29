package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.readsObject
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideHorizontalRecommendationsPatch = patch(
    name = "Hide Horizontal Recommendations",
    description = "Hides horizontal strips of vertical recommendation cards in feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        val layout = "Ltbclient/LayoutFactory;"
        val sideway = "Ltbclient/SidewayLayout;"
        val key = "sideway_vertical"
        val field = "$layout->$key:$sideway"
        val body = feedRegistry(key).instructions.toList()
        val put = body.feedRegistration(key)
        val init = body[put - 2]
        val constructor = init.getReference<MethodReference>()
        check(init.opcode == Opcode.INVOKE_DIRECT && constructor?.name == "<init>" &&
            init.registersUsed.single() == body[put].registersUsed[2]) { "Unexpected factory for $key" }
        val factory = mutableClassDefBy(constructor.definingClass)
        check(factory.superclass == "Lcom/baidu/tieba/feed/data/factory/BaseSidewayDataFactory;")
        factory.methods.single {
            it.parameterTypes == listOf(layout) && it.returnType == sideway && it.readsObject(field)
        }.returnEarly(null)
    }
}
