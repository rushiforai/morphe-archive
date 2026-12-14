package app.amazon.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.packageMetadata

private const val AMAZON_PACKAGE = "com.amazon.mShop.android.shopping"
private const val AMAZON_VERSION = "32.21.0.100"
private const val AMAZON_VERSION_CODE = "1243270506"

private val amazonCompatibility = Compatibility(
    name = "Amazon Shopping",
    packageName = AMAZON_PACKAGE,
    appIconColor = 0xFF9900,
    targets = listOf(
        AppTarget(
            version = AMAZON_VERSION,
            versionCode = AMAZON_VERSION_CODE.toInt(),
            isExperimental = false,
            minSdk = 31,
        ),
    ),
)

private fun guardAmazonVersion(target: String) {
    if (packageMetadata.packageName != AMAZON_PACKAGE ||
        packageMetadata.versionName != AMAZON_VERSION ||
        packageMetadata.versionCode != AMAZON_VERSION_CODE
    ) {
        throw PatchException(
            "$target supports only Amazon Shopping $AMAZON_VERSION (version code $AMAZON_VERSION_CODE).",
        )
    }
}

// Hides the Rufus AI shopping assistant tab from Amazon's bottom navigation
// bar. Ported from rushiforai/morphe-patches (32.19.0.100) to 32.21.0.100.

private val savXTabControllerIsEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/chrome/bottomtabs/SavXTabController;",
    name = "isEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val amazonHideRufusPatch = bytecodePatch(
    name = "Hide Rufus tab",
    description = "Removes the Rufus AI assistant tab from Amazon's bottom navigation bar.",
    default = true,
) {
    compatibleWith(amazonCompatibility)

    execute {
        guardAmazonVersion("Hide Rufus tab")

        savXTabControllerIsEnabledFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
