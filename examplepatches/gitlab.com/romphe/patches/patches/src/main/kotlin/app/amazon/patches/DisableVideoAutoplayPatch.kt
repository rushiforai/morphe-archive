package app.amazon.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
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

// MShopWebView.initialize() runs once per WebView instantiation. Setting
// setMediaPlaybackRequiresUserGesture(true) at creation time prevents videos
// from autoplaying in Amazon's in-app WebView pages. Ported from
// rushiforai/morphe-patches (32.19.0.100) to 32.21.0.100.

private val mShopWebViewInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebView;",
    name = "initialize",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/amazon/mShop/mash/api/MShopMASHService;",
            name = "setWebViewSettings",
        ),
    ),
)

@Suppress("unused")
val amazonDisableVideoAutoplayPatch = bytecodePatch(
    name = "Disable video autoplay",
    description = "Prevents videos from autoplaying in Amazon's in-app WebView pages.",
    default = true,
) {
    compatibleWith(amazonCompatibility)

    execute {
        guardAmazonVersion("Disable video autoplay")

        mShopWebViewInitializeFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
                move-result-object v0
                const/4 v1, 0x1
                invoke-virtual {v0, v1}, Landroid/webkit/WebSettings;->setMediaPlaybackRequiresUserGesture(Z)V
            """.trimIndent(),
        )
    }
}
