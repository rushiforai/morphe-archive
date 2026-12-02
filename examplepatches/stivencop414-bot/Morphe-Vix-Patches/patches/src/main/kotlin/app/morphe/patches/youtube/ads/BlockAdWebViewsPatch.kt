package app.morphe.patches.youtube.ads

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.keepViewHidden

@Suppress("unused")
val blockAdWebViewsPatch = patch(
    name = "Block ad WebViews",
    description = "Keeps `AdsWebView` and `PlayableAdWebView` hidden so display and playable ad pages never " +
        "become visible, and stops `AdsWebView` from resizing itself to fill its container when it is attached.",
    default = true,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // Every constructor of the class is patched, so one fingerprint of it is enough.
        AdsWebViewContextCtorFingerprint.classDef.keepViewHidden()
        // Return right after `WebView.onAttachedToWindow()`: the WebView still attaches normally,
        // but the ad no longer resizes itself to the height of its container.
        AdsWebViewAttachFingerprint.let {
            it.method.addInstruction(it.instructionMatches.first().index + 1, "return-void")
        }
        PlayableAdWebViewCtorFingerprint.classDef.keepViewHidden()
    }
}