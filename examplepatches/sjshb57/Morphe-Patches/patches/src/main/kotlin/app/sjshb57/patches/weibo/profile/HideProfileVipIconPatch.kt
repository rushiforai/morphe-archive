package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.weiboMethod
import app.sjshb57.patches.weibo.forceGone
import app.sjshb57.patches.weibo.referenceIndex
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideProfileVipIconPatch = patch(
    name = "Hide Profile VIP Icon",
    description = "Hides the VIP icon in the profile header.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Profile")

    execute {
        val method = weiboMethod(
            $$"ui/mainprofile/MainProfileAdapter$Companion$MainProfileHeaderViewHolder$setVipIcon$1$1",
            "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"
        )
        method.forceGone(method.referenceIndex(Opcode.INVOKE_VIRTUAL, "Landroid/view/View;->setVisibility(I)V"))
    }
}
