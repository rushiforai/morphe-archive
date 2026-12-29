package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideForumTopicBubblePatch = patch(
    name = "Hide Forum Topic Bubble",
    description = "Hides topic inspiration prompts in forums without affecting message bubbles.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val marker = "NAFrsTopicInspirationGuide, fid = "
        classDefByStrings(marker).flatMap { it.methods }.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.hasString(marker)
        }.getMutableMethod().returnEarly(false)
    }
}
