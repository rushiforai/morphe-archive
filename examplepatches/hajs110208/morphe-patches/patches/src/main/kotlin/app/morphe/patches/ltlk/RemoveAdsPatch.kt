package app.morphe.patches.ltlk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val ENDING_FRAGMENT = "Lmar/sx2/t0/business/ending/ui/fragment/EndingSuperFragment;"
private const val REWARD_TYPE = "Lmar/sx2/t0/business/ads/model/RewardAdTypeEnum;"
private const val BOX_TYPE = "Lmar/sx2/t0/business/ending/model/BoxTypeEnum;"

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the ending screen banner / medium ads, ad boxes and the reward ad requirement.",
    default = true,
) {
    compatibleWith(ltlkCompatibility)

    execute {
        // Ad boxes (BoxAdMedia / BoxAdPopup) are reported as BoxAdNone.
        BoxDataGetTypeFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lmar/sx2/t0/business/ending/model/BoxData;->d:$BOX_TYPE
                sget-object p0, $BOX_TYPE->BoxAdMedia:$BOX_TYPE
                if-eq v0, p0, :ad
                sget-object p0, $BOX_TYPE->BoxAdPopup:$BOX_TYPE
                if-ne v0, p0, :done
                :ad
                sget-object v0, $BOX_TYPE->BoxAdNone:$BOX_TYPE
                :done
                return-object v0
            """,
        )

        // Banner ad on the ending screen: hide the ad containers and go straight on.
        EndingShowBannerAdFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Lcom/sv/framework/base/s;->p()Z
                move-result v0
                if-eqz v0, :skip
                const/16 v1, 0x8
                invoke-virtual {p0}, Lcom/sv/framework/base/s;->l()Landroidx/viewbinding/ViewBinding;
                move-result-object v0
                check-cast v0, Lyg/z3;
                iget-object v0, v0, Lyg/z3;->J:Landroid/widget/RelativeLayout;
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                invoke-virtual {p0}, Lcom/sv/framework/base/s;->l()Landroidx/viewbinding/ViewBinding;
                move-result-object v0
                check-cast v0, Lyg/z3;
                iget-object v0, v0, Lyg/z3;->m:Landroid/widget/FrameLayout;
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                invoke-virtual {p0}, $ENDING_FRAGMENT->I2()V
                :skip
                return-void
            """,
        )

        // Never (re)create the BidmadBannerAd.
        EndingReloadBannerAdFingerprint.method.addInstructions(0, "return-void")

        // Reward ad: skip the AdmobRewardedAdActivity and grant the reward immediately.
        EndingRewardAdFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                iput-boolean v0, p0, $ENDING_FRAGMENT->C0:Z
                sget-object v0, $REWARD_TYPE->EndingSuccess:$REWARD_TYPE
                invoke-static {p0, v0}, $ENDING_FRAGMENT->Q3(${ENDING_FRAGMENT}$REWARD_TYPE)Lkotlin/d2;
                return-void
            """,
        )

        // Medium ad area: just hide the container.
        EndingMediumAdFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $ENDING_FRAGMENT->E:Lyg/h7;
                if-eqz v0, :skip
                iget-object v0, v0, Lyg/h7;->g:Landroidx/constraintlayout/widget/ConstraintLayout;
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                :skip
                return-void
            """,
        )
    }
}
