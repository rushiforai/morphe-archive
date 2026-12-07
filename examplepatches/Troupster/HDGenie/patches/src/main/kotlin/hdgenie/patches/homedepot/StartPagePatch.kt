package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.rawResourcePatch
import hdgenie.patches.homedepot.Constants.EXTENSION
import hdgenie.patches.homedepot.Constants.HOME_DEPOT
import hdgenie.patches.homedepot.Constants.START_PAGE
import hdgenie.patches.homedepot.Constants.STARTUP_ASSET
import hdgenie.patches.homedepot.Constants.STARTUP_RESOURCE
import hdgenie.patches.homedepot.Constants.WEB_CLIENTS

// The startup animation is copied into the app as an asset, where StartPage reads it.
private val startupAnimationPatch = rawResourcePatch {
    execute {
        val bytes = object {}.javaClass.getResourceAsStream(STARTUP_RESOURCE)?.use { it.readBytes() }
            ?: throw PatchException("The startup animation is missing from the patches")
        val asset = get(STARTUP_ASSET)
        asset.parentFile?.mkdirs()
        asset.writeBytes(bytes)
    }
}

/**
 * The app's home page is a web page (path "/") shown in one of its two web views. When such a load
 * starts, StartPage stops it and shows a blank page with the startup animation
 * instead, so none of the real home page is fetched. A search goes to the site's search page.
 */
@Suppress("unused")
val startPagePatch = bytecodePatch(
    name = "Blank start page with animation",
    description = "Replaces the home page with a blank page that has the startup animation.",
) {
    compatibleWith(HOME_DEPOT)

    dependsOn(startupAnimationPatch)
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
                    "invoke-static/range { p1 .. p2 }, $START_PAGE->pageStarted(Landroid/webkit/WebView;Ljava/lang/String;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("The app's web view clients were not found")
    }
}
