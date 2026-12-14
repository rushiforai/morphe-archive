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

// Opens non-Amazon destinations in the default browser instead of the in-app
// WebView. The helper decides using the parsed hostname, not a substring
// match, so hosts that merely contain "amazon." leave the WebView.
// Ported from rushiforai/morphe-patches (32.19.0.100) to 32.21.0.100.

private const val HELPER = "Ldev/romphe/extension/AmazonHelper;"

private val mShopWebViewClientShouldOverrideFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebViewClient;",
    name = "shouldOverrideUrlLoading",
    returnType = "Z",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    strings = listOf("404.html"),
)

@Suppress("unused")
val amazonOpenLinksInBrowserPatch = bytecodePatch(
    name = "Open links in browser",
    description = "Opens non-Amazon URLs in the default browser instead of the in-app WebView.",
    default = true,
) {
    compatibleWith(amazonCompatibility)

    extendWith("extensions/extension.mpe")

    execute {
        guardAmazonVersion("Open links in browser")

        // p1 = WebView, p2 = url. Returns true once the destination has been
        // handed to the browser; otherwise the original loading path runs.
        mShopWebViewClientShouldOverrideFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $HELPER->openExternally(Landroid/webkit/WebView;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :skip
                const/4 v0, 0x1
                return v0
                :skip
                nop
            """.trimIndent(),
        )
    }
}
