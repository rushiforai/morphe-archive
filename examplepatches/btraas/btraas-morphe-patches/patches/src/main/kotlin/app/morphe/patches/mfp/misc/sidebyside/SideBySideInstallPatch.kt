package app.morphe.patches.mfp.misc.sidebyside

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.all.misc.clone.cloneAppPatch
import app.morphe.patches.all.misc.clone.setOrGetFallbackPackageName
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import org.w3c.dom.Element

/** Used when "Clone app" keeps its default, com.myfitnesspal.android.morphe. */
private const val DEFAULT_PACKAGE_NAME = "com.myfitnesspal.android.morphe"

/**
 * Names that the system requires to be unique across installed apps. "Clone app" renames
 * them only when its "updatePermissions" and "updateProviders" options are on. Without renaming these, installing next to the
 * original app fails with INSTALL_FAILED_DUPLICATE_PERMISSION or a provider conflict.
 */
private const val C2D_MESSAGE_PERMISSION = "com.myfitnesspal.android.permission.C2D_MESSAGE"
private const val IDENTITY_PROVIDER_AUTHORITY = "io.uacf.identity.provider.myfitnesspal"
private const val FACEBOOK_PROVIDER_AUTHORITY_STRING = "fb_provider_authority"

/**
 * The last part of the package name, so installs with different package names also
 * get different names: ".morphe" for com.myfitnesspal.android.morphe.
 */
private fun suffix() = "." + setOrGetFallbackPackageName(DEFAULT_PACKAGE_NAME).substringAfterLast('.')

private val sideBySideResourcePatch = resourcePatch {
    execute {
        val suffix = suffix()

        document("AndroidManifest.xml").use { document ->
            fun forEachElement(tag: String, block: (Element) -> Unit) {
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) block(nodes.item(i) as Element)
            }

            for (tag in listOf("permission", "uses-permission")) {
                forEachElement(tag) {
                    if (it.getAttribute("android:name") == C2D_MESSAGE_PERMISSION) {
                        it.setAttribute("android:name", C2D_MESSAGE_PERMISSION + suffix)
                    }
                }
            }

            forEachElement("provider") {
                if (it.getAttribute("android:authorities") == IDENTITY_PROVIDER_AUTHORITY) {
                    it.setAttribute("android:authorities", IDENTITY_PROVIDER_AUTHORITY + suffix)
                }
            }
        }

        document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val string = strings.item(i) as Element
                if (string.getAttribute("name") == FACEBOOK_PROVIDER_AUTHORITY_STRING) {
                    string.textContent = string.textContent + suffix
                }
            }
        }
    }
}

@Suppress("unused")
val sideBySideInstallPatch = resourcePatch(
    name = "Allow side-by-side install",
    description = "Renames permissions and providers that conflict with the original app, " +
            "so the patched app can be installed next to it. Includes \"Clone app\", which changes the package name. " +
            "Facebook sharing and sign-in will not work.",
    default = false
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(cloneAppPatch, sideBySideResourcePatch, sharedExtensionPatch)
}
