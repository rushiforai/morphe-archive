package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls

@Suppress("unused")
val hidePostFallingAdsPatch = patch(
    name = "Hide Post Falling Ads",
    description = "Prevents falling ad animations on regular and video posts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        mutableClassDefBy("Lcom/baidu/tieba/pb/view/PbFallingView;").methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Lcom/baidu/tbadk/data/AdverSegmentData;", "Lcom/baidu/tbadk/TbPageContext;", "I", "Z"
            ) && it.calls("Ljava/util/concurrent/ConcurrentLinkedQueue;")
        }.returnEarly()
    }
}
