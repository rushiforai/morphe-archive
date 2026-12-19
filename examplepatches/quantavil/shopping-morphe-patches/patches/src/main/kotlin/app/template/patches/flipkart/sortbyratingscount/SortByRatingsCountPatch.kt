package app.template.patches.flipkart.sortbyratingscount

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.Constants.FLIPKART_COMPATIBILITY
import app.template.patches.shared.HELPER


@Suppress("unused")
val flipkartSortByRatingsCountPatch = patch(
    name = "Sort by number of ratings",
    description = "Adds Sort (off / most / top / best rated), 4★+, Hide ads, remembered search filters, " +
        "a 'Ranked' list, and Price History lookup to Flipkart listings and product pages.",
    default = false,
) {
    compatibleWith(FLIPKART_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // The page URI of each page fetch: a sort chosen from our entries shows up as sort=morphe_*.
        AddUriAndActionHeadersFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $HELPER->flipkartPageUri(Ljava/lang/String;)V",
        )

        // Static method: p0 = com.flipkart.rome.datatypes.request.page.v4.m
        MapiPageFetchFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $HELPER->flipkartPageRequest(Ljava/lang/Object;)V",
        )

        // Instance method: p1 = com.flipkart.rome.datatypes.request.page.v4.m
        ReactMultiWidgetPageFetchFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $HELPER->flipkartPageRequest(Ljava/lang/Object;)V",
        )

        // Instance method: p1 = android.net.Uri
        MultiWidgetContentProviderQueryFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $HELPER->flipkartContentUri(Landroid/net/Uri;)V",
        )

        // Instance method: p1 = String pageUrl, p2 = boolean forceFetch
        ReactRepositoryFetchPageDataFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $HELPER->flipkartReactPageUrl(Ljava/lang/String;Z)Ljava/lang/String;
                move-result-object p1
            """.trimIndent(),
        )

        // Every NetworkCaller variant resolves the JS Promise from a
        // `OnSuccess(String)` callback.  Transform the raw JSON in place before
        // the original code resolves it (and, for the *AndCache variants,
        // before it is written to the disk cache).
        //
        // p0 = this (callback holding the Promise), p1 = raw JSON response.
        val sortCallback = """
            invoke-static {p1}, $HELPER->processFlipkartSearchResponse(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """.trimIndent()

        NetworkCallerResponseFingerprint.method.addInstructions(0, sortCallback)
        NetworkCallerAsyncResponseFingerprint.method.addInstructions(0, sortCallback)
        NetworkCallerResponseCacheFingerprint.method.addInstructions(0, sortCallback)
        NetworkCallerAsyncResponseCacheFingerprint.method.addInstructions(0, sortCallback)

        // Generic mapi Gson converter: wrap the response reader so every mapi
        // page (search, category, browse, PDP, ...) gets its product maps
        // sorted and ad entries removed before Gson builds the models.
        //
        // p1 = okhttp3 ResponseBody, p2 = java.io.Reader.  Replacing p2 at the
        // top of the method hands Gson the rewritten JSON.
        MapiGsonConvertFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p2}, $HELPER->processResponseReader(Ljava/io/Reader;)Ljava/io/Reader;
                move-result-object p2
            """.trimIndent(),
        )

        // Belt-and-braces: the raw response string is attached to
        // `mapi.model.o.m` in exactly one place, and that object is what the
        // NetworkCaller resolver reads.  Sort the field there as well so any
        // path that bypasses the four callbacks above is still covered.
        //
        // Just before `return-object p1`, p1 holds the mapi.model.o instance;
        // v0 is a free local register.
        MapiRawResponseConverterFingerprint.method.apply {
            addInstructions(
                implementation!!.instructions.lastIndex,
                """
                    iget-object v0, p1, Lcom/flipkart/mapi/model/o;->m:Ljava/lang/String;
                    invoke-static {v0}, $HELPER->processFlipkartSearchResponse(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    iput-object v0, p1, Lcom/flipkart/mapi/model/o;->m:Ljava/lang/String;
                """.trimIndent(),
            )
        }
    }
}
