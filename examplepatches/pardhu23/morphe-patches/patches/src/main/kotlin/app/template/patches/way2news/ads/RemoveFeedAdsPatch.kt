package app.template.patches.way2news.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_WAY2NEWS

@Suppress("unused")
val removeFeedAdsPatch = patch(
    name = "Remove feed ads",
    description = "Stops the app from inserting its own ad cards (image, video, banner, webview) into the news feed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WAY2NEWS)

    execute {
        listOf(
            FeedBackfillAdFingerprint,
            FeedWebviewAdFingerprint,
            FeedPanelAdFingerprint,
            FeedBannerAdFingerprint,
        ).forEach { it.method.addInstructions(0, "return-void") }
    }
}
