package app.template.patches.nagarik.webviewprovider

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val addInAppWebViewFileProviderPatch = patch(
    name = "Add InAppWebView FileProvider",
    description = "Declares the InAppWebView file provider the plugin already expects, using " +
        "the existing provider_paths resource. Without it, camera capture in the WebView file " +
        "chooser fails.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            application.appendChild("provider") {
                setAttribute(
                    "android:name",
                    "com.pichillilorenzo.flutter_inappwebview_android.InAppWebViewFileProvider",
                )
                // Must match <packageName>.<plugin authority suffix>.
                setAttribute(
                    "android:authorities",
                    "com.yajtech.nagarikapp.flutter_inappwebview_android.fileprovider",
                )
                setAttribute("android:exported", "false")
                setAttribute("android:grantUriPermissions", "true")
            }

            application.children("provider").last().appendChild("meta-data") {
                setAttribute("android:name", "android.support.FILE_PROVIDER_PATHS")
                setAttribute("android:resource", "@xml/provider_paths")
            }
        }
    }
}
