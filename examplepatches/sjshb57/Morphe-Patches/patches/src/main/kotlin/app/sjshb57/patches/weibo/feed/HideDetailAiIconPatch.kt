package app.sjshb57.patches.weibo.feed

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.replaceWeiboBody

@Suppress("unused")
val hideDetailAiIconPatch = patch(
    name = "Hide Detail AI Icon",
    description = "Hides the AI icon on the post detail page.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Feed")

    execute {
        replaceWeiboBody(
            "ui/detail/StatusDetailFragment",
            "showHeadAi(Landroid/widget/ImageView;)V",
            3,
            """
                if-eqz p1, :done
                const/16 v0, 0x8
                invoke-virtual {p1, v0}, Landroid/widget/ImageView;->setVisibility(I)V
                :done
                return-void
            """.trimIndent()
        )
    }
}
