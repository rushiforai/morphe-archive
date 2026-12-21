package app.template.patches.mydialog.trackers

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Conservative telemetry-permission strip for MyDialog: exactly the over-reaching
 * ad/attribution cluster goes, everything a user-facing feature needs stays.
 *
 * What goes (verified present in the 18.7.3 manifest):
 *  - `com.google.android.gms.permission.AD_ID` — the advertising id permission.
 *    Its runtime read is empty under the AppsFlyer/CleverTap gates; removing the
 *    permission hard-fails ad-id reads instead of begging for consent.
 *  - `ACCESS_ADSERVICES_AD_ID` / `_ATTRIBUTION` / `_CUSTOM_AUDIENCE` / `_TOPICS`
 *    — Privacy Sandbox attribution surfaces, no consumer in the app's screens.
 *  - `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE` —
 *    the Play install-referrer binding; AppsFlyer carries its own
 *    `com.appsflyer.referrer.INSTALL_PROVIDER` fallback and the Play
 *    referrer is only ever used for install attribution.
 *
 * What stays deliberately: SMS/OTP, phone-state (the runtime permission dialog
 * the app raises — a feature gate, not telemetry), calendar, location, FCM,
 * and every feature permission. The consent-privacy toast app flow keeps its
 * SMS/phone reads; only the advertising identity surface is removed.
 *
 * `firebase_analytics_collection_enabled=false` is added as the official
 * off-switch for Firebase Analytics auto-init — FCM/messaging is unaffected.
 */
internal object MyDialogTelemetryPermissions {

    /** Permissions removed at patch time — present in every 18.7.x fixture. */
    val REMOVE = setOf(
        "com.google.android.gms.permission.AD_ID",
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
        "android.permission.ACCESS_ADSERVICES_TOPICS",
        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    )

    private const val AD_ID_PERMISSION = "com.google.android.gms.permission.AD_ID"

    /** GmsCore support rewrites com.google.* permissions to the selected vendor group. */
    private fun isVendorAdId(name: String): Boolean =
        name != AD_ID_PERMISSION && name.endsWith(".android.gms.permission.AD_ID")

    private val FIREBASE_SWITCHES = setOf(
        "firebase_analytics_collection_enabled",
        "google_analytics_adid_collection_enabled",
    )

    /**
     * Removes the [REMOVE] permissions. With [failClosed] (the patch default) a
     * missing entry throws — the manifest changed and the change must be
     * re-audited rather than half-applied.
     */
    fun remove(doc: Document, failClosed: Boolean = true): Set<String> {
        val manifest = doc.documentElement
        val removed = LinkedHashSet<String>()
        val children = (0 until manifest.childNodes.length)
            .map { manifest.childNodes.item(it) }
            .filterIsInstance<Element>()
        for (child in children) {
            if (child.tagName != "uses-permission") continue
            val name = child.getAttribute("android:name")
            if (name in REMOVE || isVendorAdId(name)) {
                manifest.removeChild(child)
                removed.add(name)
            }
        }
        val missing = REMOVE.filter { expected ->
            when (expected) {
                AD_ID_PERMISSION -> removed.none { it == AD_ID_PERMISSION || isVendorAdId(it) }
                else -> expected !in removed
            }
        }
        if (failClosed && missing.isNotEmpty()) {
            throw PatchException(
                "Telemetry permission strip: expected ${REMOVE.size} permissions, " +
                    "found ${removed.size} — missing $missing — the manifest layout " +
                    "changed, re-audit before shipping.",
            )
        }
        return removed
    }

    /**
     * Flips the official analytics collection off-switches in place (the 18.7.3
     * manifest already ships them as `value="true"`; flipping avoids duplicate
     * entries). Idempotent. FCM/messaging is unaffected — only collection.
     */
    fun disableAnalyticsCollection(doc: Document) {
        val application = doc.getElementsByTagName("application").item(0) as Element
        val entries = application.getElementsByTagName("meta-data")
        val pending = LinkedHashSet(FIREBASE_SWITCHES)
        for (i in 0 until entries.length) {
            val entry = entries.item(i) as Element
            if (entry.getAttribute("android:name") in pending) {
                entry.setAttribute("android:value", "false")
                pending.remove(entry.getAttribute("android:name"))
            }
        }
        // Only if the fixture stopped shipping them: add the missing ones.
        for (name in pending) {
            val switch = doc.createElement("meta-data")
            switch.setAttribute("android:name", name)
            switch.setAttribute("android:value", "false")
            application.appendChild(switch)
        }
    }
}