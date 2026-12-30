package app.bbcpatches.patches.appearance

import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.BbcBundleEdit
import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.enableLiveFeature
import app.bbcpatches.shared.rewriteBbcBundle
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch

internal val loadingThemeEdits = listOf(
    // Reuse the bundle's full-size, absolutely positioned, centered style without a background.
    // Only the loading renderer changes; the error renderer retains its original opaque surface.
    BbcBundleEdit(0x88BBE5, "3b060604440606027245060603e4b8", "0206b4070000002204009300100606"),
)

internal fun themeLoadingSurface(stock: ByteArray): ByteArray = rewriteBbcBundle(stock, loadingThemeEdits)

private val loadingSurfacePatch = rawResourcePatch {
    execute {
        val bundle = get(BBC_BUNDLE)
        if (!bundle.isFile) {
            throw PatchException("$BBC_BUNDLE not found. Select the complete BBC APKM or its base APK.")
        }
        bundle.writeBytes(themeLoadingSurface(bundle.readBytes()))
    }
}

@Suppress("unused")
val darkLiveReportingPatch = bytecodePatch(
    name = "Dark live reporting",
    description = "Makes embedded BBC News and Sport content pages and the BBC privacy policy follow the app theme. Themes Flourish card panels without recoloring map images on supported WebViews. Leaves account and sign-in pages unchanged.",
    default = false,
) {
    category("Appearance")
    compatibleWith(bbcCompatibility)
    dependsOn(loadingSurfacePatch)
    enableLiveFeature("themeEnabled")
}
