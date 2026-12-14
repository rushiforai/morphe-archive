package app.amazon.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.packageMetadata
import com.android.tools.smali.dexlib2.AccessFlags

// Self-contained per patch file: cross-file top-level references break
// dependsOn/class-init resolution in the patcher.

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

// Ported from rushiforai/morphe-patches (Amazon Shopping 32.19.0.100) to
// 32.21.0.100. Ad-blocking selectors and WebView injection approach are derived
// from amznkiller by hxreborn (GPL-3.0), vendored in AmazonHelper; all rules
// are fixed at build time and reviewed in this repository.

private const val HELPER = "Ldev/romphe/extension/AmazonHelper;"

private val mShopWebViewClientOnPageFinishedFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebViewClient;",
    name = "onPageFinished",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("onPageFinished_withDuration"),
)

private val interactionWebFragmentSetWebViewFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/InteractionWebFragment;",
    name = "setWebView",
    returnType = "V",
    parameters = listOf("Lcom/amazon/mShop/web/MShopWebView;"),
)

@Suppress("unused")
val amazonRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Hides sponsored and ad content in Amazon Shopping via CSS injection.",
    default = true,
) {
    compatibleWith(amazonCompatibility)

    extendWith("extensions/extension.mpe")

    execute {
        guardAmazonVersion("Remove ads")

        // Normal page loads: p1 = WebView.
        mShopWebViewClientOnPageFinishedFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "invoke-static {p1}, $HELPER->injectAdBlock(Landroid/webkit/WebView;)V",
        )

        // All pages when the WebView is assigned to the fragment: p1 = MShopWebView.
        interactionWebFragmentSetWebViewFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "invoke-static {p1}, $HELPER->injectAdBlock(Landroid/webkit/WebView;)V",
        )
    }
}
