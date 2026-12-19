package app.template.patches.meesho.sortbyratingscount

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.Constants.MEESHO_COMPATIBILITY
import app.template.patches.shared.HELPER

@Suppress("unused")
val meeshoSortByRatingsCountPatch = patch(
    name = "Sort by number of ratings",
    description = "Adds Sort (off / most / top / best rated), 4★+, Hide ads, remembered search filters, " +
        "a 'Ranked' list, and Price History lookup to Meesho listings and product pages.",
    default = false,
) {
    compatibleWith(MEESHO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Remembered search filters: capture/inject at the one point every
        // search listing POST passes through (p1 = Request, replaced in place).
        OkHttpNewCallFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $HELPER->meeshoHttpRequest(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, Lokhttp3/Request;
            """.trimIndent(),
        )

        // Our "Most rated" / "Top rated" sort entries: tell the extension when the app
        // sends one of them (p2 = SortOption).
        SortOptionToJsonFingerprint.method.addInstructions(
            0,
            "invoke-static {p2}, $HELPER->meeshoSortWritten(Ljava/lang/Object;)V",
        )

        // Bigger pages while "Most rated" is on: limit (p5) goes through the helper.
        CatalogsRequestBodyConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p5 .. p5}, $HELPER->meeshoPageLimit(I)I
                move-result p5
            """.trimIndent(),
        )

        // p1 = ResponseBody. v0/v1 are free at the top of the method (it is
        // reassigned before any use). Read the body, rewrite it, and hand the
        // converter a fresh body with the same content type.
        MoshiResponseBodyConverterFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p1}, Lokhttp3/ResponseBody;->contentType()Lokhttp3/MediaType;
                move-result-object v0
                invoke-virtual {p1}, Lokhttp3/ResponseBody;->string()Ljava/lang/String;
                move-result-object v1
                invoke-static {v1}, $HELPER->processMeeshoResponse(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v1
                invoke-static {v0, v1}, Lokhttp3/ResponseBody;->create(Lokhttp3/MediaType;Ljava/lang/String;)Lokhttp3/ResponseBody;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
