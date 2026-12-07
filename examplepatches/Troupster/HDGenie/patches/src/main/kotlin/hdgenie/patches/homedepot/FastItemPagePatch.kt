package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import hdgenie.patches.homedepot.Constants.EXTENSION
import hdgenie.patches.homedepot.Constants.FAST_ITEM_PAGE
import hdgenie.patches.homedepot.Constants.HOME_DEPOT
import hdgenie.patches.homedepot.Constants.WEB_CLIENTS

/**
 * Item pages are web pages (/p/.../123456789) in one of the app's two web views. When such a load
 * starts, FastItemPage stops it and shows a page of our own, which reads the item straight from the
 * site's data service: numbers, barcode, price, stock, bay, details and specifications. The site's
 * own page is one tap away and is still changed by the "SKU at top of item page" patch.
 */
@Suppress("unused")
val fastItemPagePatch = patch(
    name = "Fast item page",
    description = "Shows item pages as a light page built from the item's data instead of the full site page. " +
        "The full page stays one tap away.",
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
                    "invoke-static/range { p1 .. p2 }, $FAST_ITEM_PAGE->pageStarted(Landroid/webkit/WebView;Ljava/lang/String;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("The app's web view clients were not found")
    }
}
