// Based on semicoloncolonel/mobile-morphe-patches (GPL-3.0), https://github.com/semicoloncolonel/mobile-morphe-patches:
// patches/src/main/kotlin/semicoloncolonel/mobilestream/patches/wsj/privacy/IncognitoReadingPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored on 15.15.0, only the recommendations request
// is changed.

package app.template.patches.wsj.misc.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_WSJ
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt

// getThenFetchRecommendationsAsFlow(articleUrl, CxenseChannelInput, cxenseId) builds the related-
// articles query (ArticleCxenseRecommendationsQuery) for the article being read. The reader's Cxense
// ID is optional by design: the query wraps it in Optional.presentIfNotNull, so a null ID is simply
// left out of the request and the recommendations are not tied to the reader's Cxense profile.
// DJArticleViewModel.fetchRecommendationsFlow is the caller (direct and through the interface's
// $default bridge).
internal object CxenseRecommendationsFingerprint : Fingerprint(
    definingClass = "Lcom/dowjones/network/DJGraphQLClient;",
    name = "getThenFetchRecommendationsAsFlow",
    returnType = "Lkotlinx/coroutines/flow/Flow;",
    parameters = listOf("Ljava/lang/String;", "Lcom/dowjones/schema/type/CxenseChannelInput;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/apollographql/apollo/api/Optional\$Companion;", name = "presentIfNotNull"),
    ),
)

/**
 * The Cxense ID parameter is cleared on entry; the article URL and channel stay, so the related
 * articles still load. Piano's inline experience request is deliberately not touched: it decides the
 * inline or full-screen paywall.
 */
@Suppress("unused")
val incognitoReadingPatch = bytecodePatch(
    name = "Incognito reading",
    description = "Experimental: leaves your reader ID out of the related-articles request.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WSJ)

    execute {
        val method = CxenseRecommendationsFingerprint.method
        method.requireNoBranchTargetAt(0, "Incognito reading: Cxense ID cleared")
        // const/16 takes an 8-bit register, so this works wherever p3 lands.
        method.addInstructionChecked(0, "const/16 p3, 0x0")
    }
}
