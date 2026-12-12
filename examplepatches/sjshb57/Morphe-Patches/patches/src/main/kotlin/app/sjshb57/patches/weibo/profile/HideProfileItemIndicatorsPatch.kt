package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.weiboMethod
import app.sjshb57.patches.weibo.forceGone
import app.sjshb57.patches.weibo.referenceIndex
import app.sjshb57.patches.weibo.referenceIndices
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.registersUsed

@Suppress("unused")
val hideProfileItemIndicatorsPatch = patch(
    name = "Hide Profile Item Indicators",
    description = "Hides right-side text and notification badges in profile items.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Profile")

    execute {
        val method = weiboMethod($$"view/node/ProfileItemNode$onUpdate$2", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;")
        val node = "Lcom/weico/international/view/node/ProfileItemNode;"
        val rightText = method.referenceIndex(Opcode.INVOKE_STATIC,
            $$"$$node->access$getMRightTextView$p($$node)Landroid/widget/TextView;"
        )
        val badge = method.referenceIndex(Opcode.INVOKE_STATIC,
            $$"$$node->access$getMBadge$p($$node)Landroid/widget/ImageView;"
        )
        val visibility = method.referenceIndices(Opcode.INVOKE_VIRTUAL, "Landroid/view/View;->setVisibility(I)V")
        val textCall = visibility.first { it > rightText }
        val badgeCall = visibility.last { it > badge }
        val textRegisters = method.implementation!!.instructions[textCall].registersUsed
        val badgeRegisters = method.implementation!!.instructions[badgeCall].registersUsed
        check(textRegisters.size == 2 && textRegisters[0] == 1)
        check(badgeRegisters.size == 2 && badgeRegisters[0] == 1)
        method.forceGone(badgeCall)
        method.forceGone(textCall)
    }
}
