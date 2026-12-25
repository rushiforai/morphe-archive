package app.knection.patches.yahoomail.ad

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach

/**
 * Yahoo publishes a build for older Android versions, with the same version number, that only shows Yahoo's mobile
 * website. This is the screen it opens. The real app does not have it.
 */
private const val WEBSITE_ACTIVITY = "Lcom/yahoo/mail/ui/activities/BasicActivity;"

/**
 * Stops the patching if this is the website build. Its ads are part of the web page, so blocking the app's own ad
 * code would seem to work, but would not remove any ads.
 */
internal fun requireRealApp() {
    var isWebsiteBuild = false
    classDefForEach { if (it.type == WEBSITE_ACTIVITY) isWebsiteBuild = true }

    if (isWebsiteBuild) {
        throw PatchException(
            "Wrong Yahoo Mail file. This one only shows Yahoo's website, and its ads cannot be removed. " +
                "Use the APKS file from APKCube (Android 10+), or the BUNDLE for Android 12L+ from APKMirror."
        )
    }
}
