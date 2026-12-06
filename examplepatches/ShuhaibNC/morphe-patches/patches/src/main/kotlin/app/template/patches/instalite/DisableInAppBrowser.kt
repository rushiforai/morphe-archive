package app.template.patches.instalite

import app.template.patches.shared.Constants.INSTA_LITE_COMPATIBILITY
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val IN_APP_BROWSER_ACTIVITIES = setOf(
    "com.facebook.lite.inappbrowser.activity.FBLiteBrowserLiteInMainProcessActivity",
)

@Suppress("unused")
val disableInAppBrowserPatch = resourcePatch(
    name = "Disable in-app browser",
    description = "Opens links in the phone's default browser instead of Instagram Lite's built-in browser.",
    default = true
) {
    compatibleWith(INSTA_LITE_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            var disabled = 0
            val activities = document.getElementsByTagName("activity")
            for (index in 0 until activities.length) {
                val activity = activities.item(index) as? Element ?: continue
                if (activity.getAttribute("android:name") !in IN_APP_BROWSER_ACTIVITIES) continue
                activity.setAttributeNS(ANDROID_NS, "android:enabled", "false")
                disabled++
            }
            if (disabled == 0) throw PatchException("No in-app browser activity found in the manifest")
        }
    }
}