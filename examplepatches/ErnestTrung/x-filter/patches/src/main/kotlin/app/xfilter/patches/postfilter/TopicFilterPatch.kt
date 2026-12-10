package app.xfilter.patches.postfilter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.xfilter.patches.shared.Constants.COMPATIBILITY_X
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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

@Suppress("unused")
val topicFilterPatch = patch(
    name = "Topic filters",
    description = "Hides topics in For You, or shows only one, by changing the topics the app asks X for. " +
        "Settings are under the \"X Filters\" launcher icon.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(postFilterPatch)

    execute {
        HomeRequestParamsFingerprint.let {
            it.method.apply {
                val call = it.instructionMatches.last().index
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
        }
    }
}
