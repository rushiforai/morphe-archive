package semicoloncolonel.mobilestream.patches.libby.privacy

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.libby.shared.Constants

// Libby 9.6.0 has no ads, analytics SDK, or advertising ID. The one native
// usage report is Firebase Sessions, which comes in with Crashlytics and logs
// a session event through DataTransport. The SDK reads this manifest switch.
//
// blockTrackers() is left out on purpose: none of Libby's native hosts are on
// the shared blocklist, and its other connections fetch borrowed titles.
// What libbyapp.com collects inside the WebView is out of reach of a patch.
//
// Not touched: Crashlytics, push notifications, sign-in, and downloads.

private const val SESSIONS_SWITCH = "firebase_sessions_enabled"

@Suppress("unused")
val blockAnalyticsPatch = resourcePatch(
    name = "Block analytics & tracking",
    description = "Stops Libby's Firebase session reporting. Crash reporting stays on.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val metaData = application.getElementsByTagName("meta-data")
            val element = (0 until metaData.length)
                .mapNotNull { metaData.item(it) as? Element }
                .firstOrNull { it.getAttribute("android:name") == SESSIONS_SWITCH }
                ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", SESSIONS_SWITCH)
                    application.appendChild(it)
                }
            element.setAttribute("android:value", "false")
        }
    }
}
