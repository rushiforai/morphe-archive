package app.sjshb57.patches.weibo.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.replaceWeiboBody

@Suppress("unused")
val disableSplashAdsPatch = patch(
    name = "Disable Splash Ads",
    description = "Disables splash ads on cold and warm starts.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Ads")

    execute {
        replaceWeiboBody(
            "activity/LaunchRouter",
            "shouldShowSplashAd()Z",
            2,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        replaceWeiboBody(
            "ui/ad/AdActivity\$Companion",
            "onBackgroundToForeground(JJLandroid/app/Activity;)V",
            6,
            "return-void"
        )
    }
}
