package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.replaceWeiboBody

@Suppress("unused")
val hideWeiboProfileBadgePatch = patch(
    name = "Hide Profile Badge",
    description = "Hides the profile tab badge.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Profile")

    execute {
        replaceWeiboBody(
            "activity/MainFragmentActivity",
            "showProfileBadge(Z)V",
            3,
            """
                iget-object v0, p0, Lcom/weico/international/activity/MainFragmentActivity;->cNewProfile:Landroid/widget/TextView;
                if-eqz v0, :done
                const/16 p1, 0x8
                invoke-virtual {v0, p1}, Landroid/widget/TextView;->setVisibility(I)V
                :done
                return-void
            """.trimIndent()
        )
    }
}
