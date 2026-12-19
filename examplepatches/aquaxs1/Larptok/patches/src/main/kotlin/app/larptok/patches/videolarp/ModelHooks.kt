package app.larptok.patches.videolarp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val VIDEO_LARP = "Lapp/larptok/extension/videolarp/VideoLarp;"
internal const val AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
internal const val AWEME_STATISTICS = "Lcom/ss/android/ugc/aweme/feed/model/AwemeStatistics;"
private const val PATCH = "Video Larp"

/** The counts Video Larp answers, by AwemeStatistics' accessor name and VideoLarp's hook name. */
private val COUNTS = listOf(
    "DiggCount" to "Likes",
    "CommentCount" to "Comments",
    "CollectCount" to "Saves",
    "ShareCount" to "Shares",
)

private fun BytecodePatchContext.method(type: String, name: String, parameters: String, returnType: String): MutableMethod {
    val owner = mutableClassDefBy(type)
    return owner.methods.firstOrNull {
        it.name == name && it.returnType == returnType &&
            it.parameterTypes.joinToString("") == parameters
    } ?: throw PatchException("$PATCH: $type has no $name($parameters)$returnType.")
}

/** Hands the getter's result to [hook] right before it returns. Only for the model's small getters. */
private fun MutableMethod.answerReturn(returnOpcode: Opcode, hook: (Int) -> String) {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == returnOpcode }.map { it.index }
    if (returns.isEmpty()) throw PatchException("$PATCH: $definingClass->$name has no ${returnOpcode.name}.")
    for (index in returns.asReversed()) {
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        if (register > 14 || implementation!!.registerCount > 15) {
            throw PatchException("$PATCH: $definingClass->$name uses high registers; expected a plain getter.")
        }
        addInstructions(index, hook(register))
    }
}

/**
 * AwemeStatistics' four count getters return the larped count, and its setters turn TikTok's own
 * "+1 on a like" back into a step on the real count. The getters only read; no larped value is
 * ever stored in TikTok's model.
 */
internal fun BytecodePatchContext.hookCounts() {
    COUNTS.forEach { (accessor, hook) ->
        method(AWEME_STATISTICS, "get$accessor", "", "J").answerReturn(Opcode.RETURN_WIDE) { r ->
            """
                invoke-static { v$r, v${r + 1}, p0 }, $VIDEO_LARP->count$hook(JLjava/lang/Object;)J
                move-result-wide v$r
            """
        }
        // set*(J): p0 is the model, p1/p2 the long. Rewriting the parameter is safe: the setter
        // only stores it.
        method(AWEME_STATISTICS, "set$accessor", "J", "V").apply {
            if (implementation!!.registerCount > 15) throw PatchException("$PATCH: $definingClass->$name uses high registers.")
            addInstructions(
                0,
                """
                    invoke-static { p1, p2, p0 }, $VIDEO_LARP->store$hook(JLjava/lang/Object;)J
                    move-result-wide p1
                """,
            )
        }
    }
}

/** Aweme.getStatistics() tells its statistics which video they belong to (see VideoLarp.link). */
internal fun BytecodePatchContext.hookStatisticsLink() {
    method(AWEME, "getStatistics", "", AWEME_STATISTICS).answerReturn(Opcode.RETURN_OBJECT) { r ->
        "invoke-static { v$r, p0 }, $VIDEO_LARP->link(Ljava/lang/Object;Ljava/lang/Object;)V"
    }
}

/**
 * Aweme.getDesc() only links the video's statistics (VideoLarp.link) and returns TikTok's own
 * text: TikTok logs the caption's length in its analytics, so the larped caption is applied
 * where the feed draws it (CaptionHooks), never in the model.
 */
internal fun BytecodePatchContext.hookDescLink() {
    method(AWEME, "getDesc", "", "Ljava/lang/String;").answerReturn(Opcode.RETURN_OBJECT) { r ->
        """
            invoke-static { v$r, p0 }, $VIDEO_LARP->linkDesc(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v$r
        """
    }
}
