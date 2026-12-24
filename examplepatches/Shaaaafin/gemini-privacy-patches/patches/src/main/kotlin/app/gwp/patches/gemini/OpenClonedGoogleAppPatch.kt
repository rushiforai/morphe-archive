package app.gwp.patches.gemini

import app.gwp.patches.shared.Constants.COMPATIBILITY_GEMINI
import app.gwp.patches.shared.Constants.GOOGLE_CLONE_PACKAGE
import app.gwp.patches.shared.Constants.GOOGLE_PACKAGE
import app.gwp.patches.shared.clonePackagePatch
import app.gwp.patches.shared.replaceStringConstants
import app.gwp.patches.shared.standaloneInstallPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element
import java.util.logging.Logger

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val supportedRedirectCounts = mapOf(
    "1.0.995038376" to 4,
    "1.0.1029085851" to 5,
    "1.0.411.1041356000.0-release" to 5,
)

/**
 * The Gemini app is a thin launcher: the assistant UI lives in the Google app. The clone has to open the
 * cloned Google app ("Google (Morphe)"), which signs in with microG and works in work profiles.
 */
@Suppress("unused")
val openClonedGoogleAppPatch = patch(
    name = "Open cloned Google app",
    description = "Installs Gemini as a separate clone that opens the patched Google app " +
        "(patch the Google app with this bundle too).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEMINI)
    dependsOn(clonePackagePatch, standaloneInstallPatch)

    execute {
        val replaced = replaceStringConstants(GOOGLE_PACKAGE, GOOGLE_CLONE_PACKAGE)
        val expected = supportedRedirectCounts[packageMetadata.versionName]
        if (replaced == 0 || expected != null && replaced != expected) {
            throw PatchException("Unexpected Google app reference count: found $replaced, expected ${expected ?: "at least one"}")
        }
        Logger.getLogger("OpenClonedGoogleAppPatch").info("Redirected $replaced references to $GOOGLE_CLONE_PACKAGE")

        document("AndroidManifest.xml").use { document ->
            // Android's package visibility filter also applies to the cloned package.
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { document.documentElement.appendChild(it) }
            val packages = queries.getElementsByTagName("package")
            val alreadyVisible = (0 until packages.length).any {
                (packages.item(it) as Element).getAttributeNS(ANDROID_NS, "name") == GOOGLE_CLONE_PACKAGE
            }
            if (!alreadyVisible) {
                queries.appendChild(document.createElement("package").apply {
                    setAttributeNS(ANDROID_NS, "android:name", GOOGLE_CLONE_PACKAGE)
                })
            }
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttributeNS(ANDROID_NS, "android:label", "Gemini (Morphe)")
            val activities = application.getElementsByTagName("activity")
            for (index in 0 until activities.length) {
                val activity = activities.item(index) as Element
                if (activity.getAttributeNS(ANDROID_NS, "name") == "${packageMetadata.packageName}.shellapp.BardEntryPointActivity") {
                    activity.setAttributeNS(ANDROID_NS, "android:label", "Gemini (Morphe)")
                }
            }
        }

        // The stock error logo comes from a density split that may be absent in a base-only input.
        document("res/values/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            for (index in 0 until styles.length) {
                val style = styles.item(index) as Element
                if (style.getAttribute("name") != "BardErrorLogo") continue
                val items = style.getElementsByTagName("item")
                for (itemIndex in 0 until items.length) {
                    val item = items.item(itemIndex) as Element
                    if (item.getAttribute("name") == "android:src") {
                        item.textContent = "@android:drawable/ic_dialog_info"
                    }
                }
            }
        }
    }
}
