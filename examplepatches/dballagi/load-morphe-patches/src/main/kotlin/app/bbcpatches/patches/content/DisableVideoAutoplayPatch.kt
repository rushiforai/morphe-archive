package app.bbcpatches.patches.content

import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.BbcBundleEdit
import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.rewriteBbcBundle
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

internal val videoAutoplayEdits = listOf(
    // Always use VideoPlayer's existing autoPlay=false default; leave manual Play intact.
    BbcBundleEdit(0x8E02F4, "d5062101", "ae040000"),
    // The video-only end listener must not start the five-second next-video timer.
    BbcBundleEdit(0xA3DE1B, "340100", "ae1800"),
)

internal fun disableVideoAutoplay(stock: ByteArray): ByteArray = rewriteBbcBundle(stock, videoAutoplayEdits)

@Suppress("unused")
val disableVideoAutoplayPatch = rawResourcePatch(
    name = "Disable video autoplay",
    description = "Requires tapping Play for article videos and prevents automatic next-video playback.",
    default = false,
) {
    category("Playback")
    compatibleWith(bbcCompatibility)

    execute {
        val bundle = get(BBC_BUNDLE)
        if (!bundle.isFile) {
            throw PatchException("$BBC_BUNDLE not found. Select the complete BBC APKM or its base APK.")
        }
        bundle.writeBytes(disableVideoAutoplay(bundle.readBytes()))
    }
}
