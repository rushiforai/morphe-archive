package app.sjshb57.patches.weibo.discovery

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.replaceWeiboBody

@Suppress("unused")
val hideDiscoveryVipLiteIconPatch = patch(
    name = "Hide Discovery VIP Lite Icon",
    description = "Hides the VIP Lite icon on the discovery page.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Discovery")

    execute {
        val iconId = resourceId(ResourceType.ID, "toolbar_lite").toString(16)
        replaceWeiboBody(
            "fragment/DiscoveryFragment",
            "displayVipLiteIcon()V",
            4,
            """
                invoke-virtual {p0}, Lcom/weico/international/fragment/DiscoveryFragment;->getView()Landroid/view/View;
                move-result-object v0
                if-eqz v0, :cond_0
                const v1, 0x$iconId
                invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
                move-result-object v0
                if-eqz v0, :cond_0
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                :cond_0
                return-void
            """.trimIndent()
        )
    }
}
