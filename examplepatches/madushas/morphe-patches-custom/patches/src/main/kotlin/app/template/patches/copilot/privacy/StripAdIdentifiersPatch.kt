package app.template.patches.copilot.privacy

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val COPILOT_AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.singular.preinstall.READ_PERMISSION_SINGULAR",
)

/**
 * Static manifest privacy cleanup for Copilot: strips the advertising-ID and install-referrer
 * permissions. Telemetry SDK initialization is not disabled by this patch; this only removes
 * the manifest permissions users can see under Android's privacy controls.
 */
@Suppress("unused")
val copilotStripAdIdentifiersPatch = patch(
    name = "Strip ad identifiers",
    description = "Removes Microsoft Copilot's advertising-ID and install-referrer permissions " +
        "from the manifest. Static manifest change: does not disable the app's telemetry SDKs " +
        "or advertising services.",
    default = true,
) {
    compatibleWith(COPILOT_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyCopilotAdPermissions)
    }
}

internal fun applyCopilotAdPermissions(document: Document) {
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val element = permissions.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in COPILOT_AD_PERMISSIONS) {
            element.parentNode.removeChild(element)
        }
    }
}
