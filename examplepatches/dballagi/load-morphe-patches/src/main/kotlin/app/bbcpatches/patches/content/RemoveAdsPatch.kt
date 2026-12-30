package app.bbcpatches.patches.content

import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.BbcBundleEdit
import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.enableLiveFeature
import app.bbcpatches.shared.rewriteBbcBundle
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch

internal val legacyAdEdits = listOf(
    // Remove the article dictionary's advertisement component. renderComponent then
    // returns null before mounting its SingleColumnContainer/MultiColumnContainer.
    BbcBundleEdit(0x679989, "5a181a00", "5a180000"),
    // Return null before constructing the feed, Google sponsorship, and Prebid wrappers.
    BbcBundleEdit(0x86D32D, "340100890201", "940076000000"),
    BbcBundleEdit(0x8BBD54, "34050040060f", "940076000000"),
    BbcBundleEdit(0x8C18F7, "340600400418", "940076000000"),
    // Disable IMA tag generation, preserving its undefined return type.
    BbcBundleEdit(0x84B833, "3403003b060300", "93007600000000"),
    // The Triton memo already returns null when audio advertising is disabled.
    BbcBundleEdit(0xA340BA, "3404003b050402", "94007600000000"),
)

internal val videoReadinessEdits = listOf(
    // Keep model/metadata readiness checks, but do not wait for a disabled ad tag.
    BbcBundleEdit(0x8E13C5, "b2060a", "ae0300"),
    BbcBundleEdit(0x886D25, "b20a05", "ae0a00"),
)

internal val adEdits = legacyAdEdits + videoReadinessEdits

internal fun removeAds(stock: ByteArray): ByteArray = rewriteBbcBundle(stock, adEdits)

@Suppress("unused")
val removeAdsPatch = rawResourcePatch(
    name = "Remove ads",
    description = "Removes BBC display ads and their layout containers, disables client-side media ad tags, and hides ad slots and Undertone overlays in embedded News and Sport content pages.",
    default = false,
) {
    category("Content")
    compatibleWith(bbcCompatibility)
    dependsOn(bytecodePatch { enableLiveFeature("adsEnabled") })

    execute {
        val bundle = get(BBC_BUNDLE)
        if (!bundle.isFile) {
            throw PatchException("$BBC_BUNDLE not found. Select the complete BBC APKM or its base APK.")
        }
        bundle.writeBytes(removeAds(bundle.readBytes()))
    }
}
