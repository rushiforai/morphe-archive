package app.template.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

/** Advertising-id, AdServices and install-referrer permissions shared across Phase AI apps. */
val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.android.vending.INSTALL_REFERRER",
)

/** Attribution receivers and services that exist only to consume those surfaces. */
val AD_ID_COMPONENTS = setOf(
    "com.google.android.gms.ads.identifier.internal.AttributionReceiver",
    "com.google.android.gms.measurement.internal.AppMeasurementInstallReferrerReceiver",
    "com.google.android.gms.analytics.CampaignTrackingReceiver",
    "com.google.android.gms.analytics.CampaignTrackingService",
)

/** Removes the shared ad-identifier and install-referrer manifest surfaces. */
fun applyStripAdIdentifiers(document: Document, extraPermissions: Set<String> = emptySet()) {
    val targets = AD_ID_PERMISSIONS + extraPermissions
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val el = permissions.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") in targets) {
            el.parentNode.removeChild(el)
        }
    }

    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.tagName in setOf("receiver", "service") &&
            element.getAttribute("android:name") in AD_ID_COMPONENTS
        ) {
            element.parentNode.removeChild(element)
        }
    }
}
