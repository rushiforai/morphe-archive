package app.template.patches.cricpk

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_CRICPK_BUILD8
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal val cricPkHidePromoMarqueeOption = booleanOption(
    key = "hidePromoMarquee",
    default = true,
    title = "Hide promo announcement bar",
    description = "Hides CricPK's scrolling notice bar on the Events and Player screens.",
)

internal val cricPkRemovePushNotificationsOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables CricPK push delivery and skips Android notification permission prompts.",
)

internal val cricPkBypassUpdateGateOption = booleanOption(
    key = "bypassUpdateGate",
    default = true,
    title = "Bypass update & force-update screen",
    description = "Skips configured update lockouts on Splash startup and Player exit.",
)

internal val cricPkBypassEnvironmentChecksOption = booleanOption(
    key = "bypassEnvironmentChecks",
    default = false,
    title = "Bypass root & sniffer checks",
    description = "Bypasses root, capture-app, proxy-certificate and startup tamper lockouts. Enable only if CricPK blocks this device.",
)

internal val cricPkStripNativeAndTelemetryBloatOption = booleanOption(
    key = "stripNativeAndTelemetryBloat",
    default = false,
    title = "Strip native & telemetry bloat",
    description = "Removes selected telemetry components and unused native libraries; Firebase Remote Config and core startup providers are retained.",
)

/** Build-8-only manifest/layout/native resource changes controlled by the CricPK options. */
internal val cricPkOptionsResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_CRICPK_BUILD8)

    execute {
        check(
            packageMetadata.packageName == "com.pro.cricpk" &&
                packageMetadata.versionName == "2.5" &&
                packageMetadata.versionCode == "8",
        ) { "These CricPK options only support version 2.5 (build 8)." }

        val hidePromo = cricPkHidePromoMarqueeOption.value == true
        val removePush = cricPkRemovePushNotificationsOption.value == true
        val bypassUpdate = cricPkBypassUpdateGateOption.value == true
        val bypassEnvironment = cricPkBypassEnvironmentChecksOption.value == true
        val stripBloat = cricPkStripNativeAndTelemetryBloatOption.value == true

        if (hidePromo) {
            // Build 8's scrolling app notice is message_txt in the event list and player layout.
            listOf("res/i8.xml", "res/zQ.xml").forEach { path ->
                document(path).use { layout ->
                    val message = layout.elementsByAndroidId("message_txt")
                    check(message.size == 1) { "Expected one CricPK message_txt in $path, found ${message.size}." }
                    message.single().setAttributeNS(ANDROID_NS, "android:visibility", "gone")
                }
            }
        }

        val removePermissions = buildSet {
            if (stripBloat) {
                add("com.google.android.gms.permission.AD_ID")
                add("android.permission.ACCESS_ADSERVICES_ATTRIBUTION")
                add("android.permission.ACCESS_ADSERVICES_AD_ID")
                add("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE")
            }
            if (removePush) {
                add("android.permission.POST_NOTIFICATIONS")
                add("com.google.android.c2dm.permission.RECEIVE")
            }
            if (bypassUpdate) add("android.permission.REQUEST_INSTALL_PACKAGES")
        }

        val removeComponents = buildSet {
            if (removePush) {
                add("com.pro.cricpk.firebase.PushService")
                add("com.google.firebase.iid.FirebaseInstanceIdReceiver")
                add("com.google.firebase.messaging.FirebaseMessagingService")
            }
            if (stripBloat) {
                add("com.google.android.gms.measurement.AppMeasurementReceiver")
                add("com.google.android.gms.measurement.AppMeasurementService")
                add("com.google.android.gms.measurement.AppMeasurementJobService")
                add("androidx.profileinstaller.ProfileInstallReceiver")
            }
        }

        if (removePermissions.isNotEmpty() || removeComponents.isNotEmpty() || (stripBloat && bypassUpdate)) {
            document("AndroidManifest.xml").use { manifest ->
                manifest.removeAndroidNamed("uses-permission", removePermissions)
                manifest.removeAndroidNamed("activity", removeComponents)
                manifest.removeAndroidNamed("service", removeComponents)
                manifest.removeAndroidNamed("receiver", removeComponents)
                if (stripBloat && bypassUpdate) {
                    manifest.removeAndroidNamed("uses-library", setOf("android.ext.adservices"))
                }
            }
        }

        if (stripBloat) {
            // MyApp's native implementation is replaced in DEX for re-signed response decoding.
            // Keep RootBeer native code unless its environment bypass is also enabled.
            val removable = buildList {
                add("/libnative-lib.so")
                if (bypassEnvironment) add("/libtoolChecker.so")
            }
            listApkEntries("lib/").filter { entry -> removable.any(entry::endsWith) }.forEach(::delete)
        }
    }
}

private fun Element.androidName(): String =
    getAttributeNS(ANDROID_NS, "name").ifEmpty { getAttribute("android:name") }

private fun Document.removeAndroidNamed(tag: String, names: Set<String>) {
    if (names.isEmpty()) return
    val nodes = getElementsByTagName(tag)
    val matches = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
        .filter { it.androidName() in names }
    matches.forEach { node -> node.parentNode.removeChild(node) }
}

private fun Document.elementsByAndroidId(idName: String): List<Element> {
    val all = getElementsByTagName("*")
    val aliases = setOf("@id/$idName", "@+$idName", "@+id/$idName", "@0x7f0a01c6")
    return (0 until all.length).mapNotNull { all.item(it) as? Element }
        .filter { element ->
            val value = element.getAttributeNS(ANDROID_NS, "id").ifEmpty { element.getAttribute("android:id") }
            value in aliases
        }
}
