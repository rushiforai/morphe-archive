package app.sjshb57.patches.weibo.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideCommentRecommendationsPatch = patch(
    name = "Hide Comment Recommendations",
    description = "Prevents recommendation cards from being inserted between comments.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Feed")

    execute {
        val owner = "Lcom/weico/international/manager/uvead/CommentAdManager;"
        val method = mutableClassDefBy(owner).methods.single { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map { it.toString() } == listOf(owner, "Z", "Lio/reactivex/Observable;") &&
                method.returnType == "Lio/reactivex/ObservableSource;" &&
                method.instructionsOrNull?.any {
                    it.getReference<StringReference>()?.string == "detail_comment"
                } == true
        }
        // 原始评论流直接传递，不执行推荐查询和插入。
        method.addInstruction(0, "return-object p2")
    }
}
