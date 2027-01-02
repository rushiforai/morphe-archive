package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val blockAdsPatch = patch(
    name = "Block Yoosee Ads",
    description = "Blocks Splash, Banner, Floating Banner, and optionally Rewarded ads, H5/Mall tab, and FreeAdButton. Controlled from in-app Mod Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        // 1. Block ad slot resolution in GwAdManager.getPositionId(GwellAdType)
        //    Rewarded ads (value == 6) are controlled separately from Banner/Splash ads.
        GwAdManagerGetPositionIdFingerprint.method.addInstructions(
            0,
            """
                if-eqz p1, :skip_morphe_ad_check
                invoke-virtual { p1 }, Lcom/gwell/GWAdSDK/GwellAdType;->getValue()I
                move-result v0
                invoke-static { v0 }, $EXTENSION_CLASS->shouldBlockAdType(I)Z
                move-result v0
                if-eqz v0, :skip_morphe_ad_check
                const/4 v0, 0x0
                return-object v0
                :skip_morphe_ad_check
                nop
            """
        )

        // 1b. Device list, points and personal center banners can also be loaded by
        //     loadDevBannerAd(), which does not go through getPositionId().
        GwAdLoaderManagerLoadDevBannerAdFingerprint.method.addInstructions(
            0,
            """
                if-eqz p1, :skip_morphe_dev_banner
                invoke-virtual { p1 }, Lcom/gwell/GWAdSDK/GwellAdType;->getValue()I
                move-result v0
                invoke-static { v0 }, $EXTENSION_CLASS->shouldBlockAdType(I)Z
                move-result v0
                if-eqz v0, :skip_morphe_dev_banner
                return-void
                :skip_morphe_dev_banner
                nop
            """
        )

        // 2. Hide H5 / Mall tab when enabled in Mod Settings.
        GwAdManagerIsShowH5AdFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isHideH5Mall()Z
                move-result v0
                if-eqz v0, :skip_morphe_h5_check
                const/4 v0, 0x0
                return v0
                :skip_morphe_h5_check
                nop
            """
        )

        // 3. Hide FreeAdButton widget when enabled in Mod Settings.
        FreeAdButtonInitFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->applyFreeAdButtonVisibility(Landroid/view/View;)V"
        )
    }
}
