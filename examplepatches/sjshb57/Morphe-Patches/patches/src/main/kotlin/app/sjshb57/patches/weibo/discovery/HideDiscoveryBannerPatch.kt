package app.sjshb57.patches.weibo.discovery

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.replaceWeiboBody

@Suppress("unused")
val hideDiscoveryBannerPatch = patch(
    name = "Hide Discovery Banner",
    description = "Replaces the discovery banner with a zero-height view.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Discovery")

    execute {
        replaceWeiboBody(
            "ui/discoverytrend/ui/DTHeaderBanner",
            "onCreateView(Landroid/view/ViewGroup;)Landroid/view/View;",
            4,
            $$"""
                new-instance v0, Landroid/view/View;
                invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;
                move-result-object v1
                invoke-direct {v0, v1}, Landroid/view/View;-><init>(Landroid/content/Context;)V
                new-instance v1, Landroid/view/ViewGroup$LayoutParams;
                const/4 p0, -0x1
                const/4 p1, 0x0
                invoke-direct {v1, p0, p1}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V
                invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V
                return-object v0
            """.trimIndent()
        )
    }
}
