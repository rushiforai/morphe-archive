package app.sjshb57.patches.weibo.feed

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.replaceWeiboBody

@Suppress("unused")
val hideWeiboFeedVipIconPatch = patch(
    name = "Hide Feed VIP Icon",
    description = "Hides VIP icons in feeds without changing membership state.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Feed")

    execute {
        replaceWeiboBody(
            "utility/KotlinUtilKt",
            "displayVipInFeed(Landroid/widget/ImageView;Lcom/weico/international/model/sina/User;Z)V",
            4,
            """
                if-nez p0, :cond_0
                return-void
                :cond_0
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/widget/ImageView;->setVisibility(I)V
                return-void
            """.trimIndent()
        )
    }
}
