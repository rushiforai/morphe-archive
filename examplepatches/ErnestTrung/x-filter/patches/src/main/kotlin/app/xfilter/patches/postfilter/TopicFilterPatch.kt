package app.xfilter.patches.postfilter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.xfilter.patches.shared.Constants.COMPATIBILITY_X
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * The home timeline's request params (com.twitter.home.args.a.g() in 12.19.1), built for every request.
 * It reads the built-in topic picker's ids from the timeline's arguments bundle and sends them as topic_ids.
 */
internal object HomeRequestParamsFingerprint : Fingerprint(
    definingClass = "Lcom/twitter/home/args/",
    returnType = "Lcom/twitter/model/core/entity/urt/",
    parameters = listOf(),
    filters = listOf(
        string("home_timeline_arg_topic_filter_ids"),
        methodCall(definingClass = "Landroid/os/Bundle;", name = "getStringArrayList"),
    ),
)

/**
 * toString() of NewX's HomeTimeline query (com.x.android.main.nw in 12.48.1), the For You request.
 * The last match reads its topic_ids field.
 */
internal object HomeTimelineQueryToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("HomeTimelineQuery(count="),
        string(", topic_ids="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/List;"),
    ),
)

@Suppress("unused")
val topicFilterPatch = patch(
    name = "Topic filters",
    description = "Hides topics in For You, or shows only one, by changing the topics the app asks X for. " +
        "Settings are under the \"X Filters\" launcher icon.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(postFilterPatch)

    execute {
        val requestParams = HomeRequestParamsFingerprint.methodOrNull
        if (requestParams != null) {
            requestParams.apply {
                val call = HomeRequestParamsFingerprint.instructionMatches.last().index
                val bundle = getInstruction<FiveRegisterInstruction>(call).registerC
                val ids = getInstruction<OneRegisterInstruction>(call + 1).registerA
                addInstructions(
                    call + 2,
                    """
                        invoke-static { v$bundle, v$ids }, Lapp/xfilter/extension/TopicFilter;->topicIds(Landroid/os/Bundle;Ljava/util/ArrayList;)Ljava/util/ArrayList;
                        move-result-object v$ids
                    """,
                )
            }
        } else {
            // NewX: change the value the constructor stores, so every use of the query sees it.
            // No second write to the field: Piko's For You topic patch requires exactly one.
            val topicIds = HomeTimelineQueryToStringFingerprint.instructionMatches.last().fieldReference!!
            HomeTimelineQueryToStringFingerprint.classDef.methods.single { it.name == "<init>" }.apply {
                val write = instructions.indexOfFirst {
                    it.opcode == Opcode.IPUT_OBJECT && (it as ReferenceInstruction).reference == topicIds
                }
                val ids = getInstruction<TwoRegisterInstruction>(write).registerA
                addInstructions(
                    write,
                    """
                        invoke-static/range { v$ids .. v$ids }, Lapp/xfilter/extension/TopicFilter;->forYouTopicIds(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$ids
                    """,
                )
            }
        }
    }
}
