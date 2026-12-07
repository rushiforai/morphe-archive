package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import hdgenie.patches.homedepot.Constants.EXTENSION
import hdgenie.patches.homedepot.Constants.HOME_DEPOT
import hdgenie.patches.homedepot.Constants.ITEM_PAGE
import hdgenie.patches.homedepot.Constants.SDUI_PAGE
import hdgenie.patches.homedepot.Constants.WEB_CLIENTS
import hdgenie.patches.homedepot.Constants.WEB_ITEM_PAGE

/**
 * The app has two item pages, and the remote flag EnableNativePIP decides which one an account
 * gets. Both are covered.
 *
 * The web item page (flag off) prints the item numbers in one line far down the page. A script
 * run in the app's web views draws a card with those numbers and a barcode of the SKU at the top,
 * see WebItemPage. It is
 * started from onPageStarted and onPageFinished of the app's two WebViewClients, and does
 * nothing on pages that have no such line.
 *
 * The native item page (flag on) is a list of components sent by the server and drawn top to
 * bottom in the order of SDUIComponent.Page.children. Every page is built by the Page
 * constructor, also when the app copies a page to update one of its components, so the children
 * are reordered there: the "Product Details" card is moved to the front. Pages without that card
 * (search results, category pages) are left as they are.
 */
@Suppress("unused")
val skuAtTopPatch = patch(
    name = "SKU at top of item page",
    description = "Shows the Store SKU #, Internet # and Model # at the top of each item page, " +
        "with a barcode of the SKU.",
) {
    compatibleWith(HOME_DEPOT)

    extendWith(EXTENSION)

    execute {
        // Web item page.
        var hooked = 0
        for (client in WEB_CLIENTS) {
            val methods = mutableClassDefByOrNull(client)?.methods ?: continue

            // onPageFinished(WebView, String) and onPageStarted(WebView, String, Bitmap): p1 is the WebView.
            methods.singleOrNull { method ->
                method.name == "onPageFinished" && method.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")
            }?.let { method ->
                method.addInstructions(
                    0,
                    "invoke-static/range { p1 .. p1 }, $WEB_ITEM_PAGE->pageFinished(Landroid/webkit/WebView;)V",
                )
                hooked++
            }

            methods.singleOrNull { method ->
                method.name == "onPageStarted" && method.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/webkit/WebView;", "Ljava/lang/String;", "Landroid/graphics/Bitmap;")
            }?.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $WEB_ITEM_PAGE->pageStarted(Landroid/webkit/WebView;)V",
            )
        }

        // Native item page: Page(id: String, keyword: String, totalProducts: Int, children: List)
        val constructor = mutableClassDefByOrNull(SDUI_PAGE)?.methods?.singleOrNull { method ->
            method.name == "<init>" && method.parameterTypes.map { it.toString() } ==
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "I", "Ljava/util/List;")
        }
        constructor?.addInstructions(
            0,
            """
                invoke-static/range { p4 .. p4 }, $ITEM_PAGE->detailsFirst(Ljava/util/List;)Ljava/util/List;
                move-result-object p4
            """.trimIndent(),
        )

        if (hooked == 0 && constructor == null) {
            throw PatchException("Neither of The Home Depot's item pages was found")
        }
    }
}
