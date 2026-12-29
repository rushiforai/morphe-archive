package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideHotTopicCardsPatch = feedCardPatch(
    "Hide Hot Topic Cards",
    "Hides trending topics and hot thread cards in home and forum feeds.",
    "hot_topic_card", "hot_card"
) {
    mutableClassDefBy(classDefByStrings("HotCard").single()).methods.single {
        it.returnType == "Z" && it.parameterTypes == listOf("Ljava/util/List;") && it.hasString("HotCard")
    }.returnEarly(false)
}

@Suppress("unused")
val hideDiscussionCardsPatch = feedCardPatch(
    "Hide Discussion Cards",
    "Hides discussion recommendation cards in feeds.",
    "discuss_card"
)

@Suppress("unused")
val hideForumFeedbackCardsPatch = feedCardPatch(
    "Hide Forum Feedback Cards",
    "Hides forum moderation rating cards while keeping pinned threads.",
    "bawu_feedback_card"
)

internal fun feedRegistry(vararg layouts: String) =
    classDefByStrings(layouts.first()).flatMap { it.methods }.single {
        it.name == "<clinit>" && it.hasString("feed") && layouts.all(it::hasString)
    }

internal fun List<Instruction>.feedRegistration(layout: String): Int {
    val key = indices.single { this[it].getReference<StringReference>()?.string == layout }
    val call = this[key + 1]
    check(call.getReference<MethodReference>()?.toString() ==
        "Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;" &&
        call.registersUsed[1] == this[key].registersUsed.single() &&
        this[key + 2].opcode != Opcode.MOVE_RESULT_OBJECT) { "Unexpected feed registration for $layout" }
    return key + 1
}

private fun feedCardPatch(name: String, description: String, vararg layouts: String, extra: () -> Unit = {}) =
    patch(name = name, description = description, default = true) {
        compatibleWith(AppCompatibilities.BAIDU_TIEBA)
        category("Feed")

        execute {
            val init = feedRegistry(*layouts).getMutableMethod()
            for (layout in layouts) {
                init.removeInstruction(init.instructions.feedRegistration(layout))
            }
            extra()
        }
    }
