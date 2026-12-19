package app.template.patches.myntra.sortbyratingscount

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.Constants.MYNTRA_COMPATIBILITY
import app.template.patches.shared.HELPER
import app.template.patches.shared.filterByteArrayResults
import app.template.patches.shared.filterStringResults

private const val PROCESS = "processMyntraResponse"

@Suppress("unused")
val myntraSortByRatingsCountPatch = patch(
    name = "Sort by number of ratings",
    description = "Adds Sort (off / most / top / best rated), 4★+, Hide ads, remembered search filters, " +
        "a 'Ranked' list, and Price History lookup to Myntra listings and product pages.",
    default = false,
) {
    compatibleWith(MYNTRA_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Myntra's JS gets listings through several native paths; rewrite the body
        // on each before it crosses the bridge.
        ApiRequestResponseFingerprint.method.filterStringResults(PROCESS) {
            it.definingClass == "Lokhttp3/ResponseBody;" && it.parameterTypes.isEmpty()
        }
        ApiRequestPrefetchedFingerprint.method.filterStringResults(PROCESS) {
            it.name == "toString" && it.parameterTypes.isEmpty()
        }
        ReactNetworkingCallbackFingerprint.method.filterStringResults(PROCESS) {
            it.definingClass == "Lokhttp3/ResponseBody;" && it.parameterTypes.isEmpty()
        }
        // Layout engine pages (search / listing), p1 = page JSON.
        val rewritePage = """
            invoke-static {p1}, $HELPER->$PROCESS(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """.trimIndent()
        LayoutEngineBridgePageDataFingerprint.method.addInstructions(0, rewritePage)
        LayoutEngineProcessSuccessFingerprint.method.addInstructions(0, rewritePage)
        // The page request (sort/filter changes go through here as CHANGE_URI requests).
        LayoutEngineGetPageFromCoreFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $HELPER->myntraPageRequest(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, Lcom/facebook/react/bridge/ReadableMap;
            """.trimIndent(),
        )
        // Rewrite navigation URLs for remembered filters so JS initializes filter badges/checkmarks.
        val rewriteNav = """
            invoke-static {p1}, $HELPER->myntraNavigateUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """.trimIndent()
        MyntraNavigateToFingerprint.method.addInstructions(0, rewriteNav)
        MyntraNavigateWithBundleFingerprint.method.addInstructions(0, rewriteNav)
        // fetch() / XHR blob responses: search and listing pages arrive here.
        BlobResponseHandlerFingerprint.method.filterByteArrayResults("processMyntraBytes") {
            it.definingClass == "Lokhttp3/ResponseBody;" && it.parameterTypes.isEmpty()
        }
    }
}
