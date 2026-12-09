package app.sjshb57.patches.weibo.messages

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.sjshb57.patches.weibo.weiboMethod
import app.sjshb57.patches.weibo.referenceIndex
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideMessageHelpMenuPatch = patch(
    name = "Hide Message Help Menu",
    description = "Hides the help menu on the messages page.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Messages")

    execute {
        val method = weiboMethod("fragment/SeaMessageFragment", "enableOptionMenu()V")
        val index = method.referenceIndex(Opcode.IPUT_OBJECT,
            "Lcom/weico/international/fragment/SeaMessageFragment;->helpMenu:Landroidx/appcompat/widget/AppCompatImageView;")
        method.addInstructions(index + 1, """
            if-eqz v2, :skip
            const/16 v3, 0x8
            invoke-virtual {v2, v3}, Landroid/widget/ImageView;->setVisibility(I)V
            :skip
        """.trimIndent())
    }
}
