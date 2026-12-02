package app.bbcpatches.patches.content

import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.BbcBundleEdit
import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.rewriteBbcBundle
import app.bbcpatches.shared.enableLiveFeature
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch

// Hermes v98: jump to the existing `return undefined` at +0x11, before
// addListener("PIANO_TEMPLATE", setTemplate). Unreachable pads the old instruction.
internal val subscriptionEdits = listOf(BbcBundleEdit(0xA7BBEB, "340200", "ae1100"))

internal fun hideSubscriptionPrompts(stock: ByteArray): ByteArray =
    rewriteBbcBundle(stock, subscriptionEdits)

@Suppress("unused")
val hideSubscriptionPromptsPatch = bytecodePatch(
    name = "Hide subscription prompts",
    description = "Hides native Piano subscription prompts and live-page purchase overlays without changing your subscription status.",
    default = false,
) {
    category("Content")
    compatibleWith(bbcCompatibility)
    enableLiveFeature("promptsEnabled")

    dependsOn(rawResourcePatch {
        execute {
            val bundle = get(BBC_BUNDLE)
            if (!bundle.isFile) {
                throw PatchException("$BBC_BUNDLE not found. Select the complete BBC APKM or its base APK.")
            }
            bundle.writeBytes(hideSubscriptionPrompts(bundle.readBytes()))
        }
    })
}
