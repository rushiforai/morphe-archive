package app.fyfix.patches.aloha.tracking

import app.morphe.patcher.patch.resourcePatch
import app.fyfix.patches.aloha.shared.Constants.COMPATIBILITY_ALOHA
import org.w3c.dom.Element

/**
 * SDK init providers that start the tracking / crash-reporting SDKs at process
 * start. Disabling them keeps Adjust and Bugsnag from auto-starting before the
 * app gets a chance to configure them.
 *
 * Crash-safe by construction: only `android:enabled` is flipped on a fixed
 * allow-list of content providers. Activities, services and receivers are left
 * alone, so nothing the app starts explicitly can fail because of this patch.
 */
private val TRACKING_PROVIDERS = setOf(
    // Bugsnag: auto-init and performance monitoring.
    "com.bugsnag.android.internal.BugsnagContentProvider",
    "com.bugsnag.android.performance.internal.startup.BugsnagPerformanceProvider",
    // Adjust: lifecycle / session tracking.
    "com.adjust.sdk.SystemLifecycleContentProvider"
)

@Suppress("unused")
val alohaManifestTrackingPatch = resourcePatch(
    name = "Aloha Reduce Tracking (manifest opt-outs)",
    description = "Disables the Bugsnag and Adjust init providers declared in the " +
        "manifest so those SDKs never auto-start at process launch. Activities, " +
        "services and receivers are left untouched, so this patch cannot crash " +
        "the app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALOHA)

    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement

            // Providers live under <application>.
            val application = root.getElementsByTagName("application").item(0) as? Element
                ?: return@use

            val children = application.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i) as? Element ?: continue
                if (node.nodeName != "provider") continue
                val name = node.getAttribute("android:name")
                if (name.isEmpty()) continue
                if (name in TRACKING_PROVIDERS) {
                    node.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}
