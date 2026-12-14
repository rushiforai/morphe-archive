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

// Prevents search keypress and focus events from being sent with suggestion
// requests. Ported from rushiforai/morphe-patches (32.19.0.100) to 32.21.0.100.

private val searchSuggestionsSetEventFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/search/resources/dependency/client/suggestions/SearchSuggestionsV2Request\$Builder;",
    name = "setEvent",
    returnType = "Lcom/amazon/search/resources/dependency/client/suggestions/SearchSuggestionsV2Request\$Builder;",
    parameters = listOf("Lcom/amazon/search/resources/dependency/client/suggestions/Event;"),
)

@Suppress("unused")
val amazonDisableSearchSuggestionsTrackingPatch = bytecodePatch(
    name = "Disable search suggestions tracking",
    description = "Prevents search keypress and focus events from being sent with suggestion requests.",
    default = true,
) {
    compatibleWith(amazonCompatibility)

    execute {
        guardAmazonVersion("Disable search suggestions tracking")

        // Return the builder without storing the event. The method declares
        // zero locals; p0 is the builder parameter.
        searchSuggestionsSetEventFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            "return-object p0",
        )
    }
}
