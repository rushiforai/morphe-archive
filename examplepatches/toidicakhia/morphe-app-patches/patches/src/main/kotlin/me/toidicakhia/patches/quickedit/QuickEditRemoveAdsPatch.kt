package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY

@Suppress("unused")
val quickEditRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner, native and app-open ads along with the Google consent prompt.",
    default = true
) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        // Banner strip: the AdView is built here and attached to the editor.
        QuickEditBannerPlayerFingerprint.matchSingle().method.returnEarly()

        // Native ad request (file list, save dialog).
        QuickEditNativeAdLoadFingerprint.matchSingle().method.returnEarly()

        // Anchor/rect AdView request.
        QuickEditRectAdLoadFingerprint.matchSingle().method.returnEarly()

        // Ad dialog wrapping a native ad.
        QuickEditNativeAdDialogFingerprint.matchSingle().method.returnEarly()

        // "An ad is loaded" flag: keep the editor layout on its ad-free path.
        QuickEditHasAdFingerprint.matchSingle().method.returnEarly(false)

        // App-open ad preloaded when the app comes back to the foreground.
        QuickEditAppOpenAdPreloadFingerprint.matchSingle().method.returnEarly()

        // Google UMP consent form, only needed when ads are requested.
        QuickEditConsentPromptFingerprint.matchSingle().method.returnEarly()
    }
}
