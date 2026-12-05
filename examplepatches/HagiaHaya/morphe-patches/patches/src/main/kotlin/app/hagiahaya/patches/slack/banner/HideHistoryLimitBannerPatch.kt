package app.hagiahaya.patches.slack.banner

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.p0Register

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/HideHistoryLimitBannerPatch;"

@Suppress("unused")
val hideHistoryLimitBannerPatch = patch(
    name = "Hide history limit banner",
    description = "Hides the banner at the start of conversations that says messages older than " +
        "90 days are hidden on the free plan and offers a Pro trial.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "hideBanner")
        addPatchedFeature("hideHistoryLimitBanner")

        // Hide the banner instead of presenting it. The method suspends, but may return its
        // result right away. The banner parameter can be a high register, which invoke-virtual
        // can not take, so it is copied first.
        PresentFreePlanBannerFingerprint.method.apply {
            // p1 is the banner, which the added code reads.
            val provider = getFreeRegisterProvider(0, 2, p0Register + 1)
            val value = provider.getFreeRegister4Bit()
            val banner = provider.getFreeRegister4Bit()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->hideBanner()Z
                    move-result v$value
                    if-eqz v$value, :present
                    move-object/from16 v$banner, p1
                    const/16 v$value, 0x8
                    invoke-virtual { v$banner, v$value }, Landroid/view/View;->setVisibility(I)V
                    sget-object v$value, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                    return-object v$value
                    :present
                    nop
                """
            )
        }
    }
}
