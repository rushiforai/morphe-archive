package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import hdgenie.patches.homedepot.Constants.EXTENSION
import hdgenie.patches.homedepot.Constants.FAST_SEARCH_PAGE
import hdgenie.patches.homedepot.Constants.HOME_DEPOT
import hdgenie.patches.homedepot.Constants.WEB_CLIENTS

/**
 * Search results are a web page (/s/words) in one of the app's two web views. When such a load
 * starts, FastSearchPage stops it and shows a list of our own, read straight from the site's data
 * service: picture, title, SKU, model, price, stock and bay of each result. The site's own results,
 * with sorting and filters, are one tap away.
 */
@Suppress("unused")
val fastSearchPagePatch = patch(
    name = "Fast search page",
    description = "Shows search results as a light list built from the results' data (SKU, price, stock, bay) " +
        "instead of the full site page. No ads; the full results stay one tap away.",
) {
    compatibleWith(HOME_DEPOT)

    extendWith(EXTENSION)

    execute {
        var hooked = 0
        for (client in WEB_CLIENTS) {
            val methods = mutableClassDefByOrNull(client)?.methods ?: continue

            // onPageStarted(WebView, String, Bitmap): p1 is the WebView and p2 the address.
            methods.singleOrNull { method ->
                method.name == "onPageStarted" && method.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/webkit/WebView;", "Ljava/lang/String;", "Landroid/graphics/Bitmap;")
            }?.let { method ->
                method.addInstructions(
                    0,
                    "invoke-static/range { p1 .. p2 }, $FAST_SEARCH_PAGE->pageStarted(Landroid/webkit/WebView;Ljava/lang/String;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("The app's web view clients were not found")
    }
}
