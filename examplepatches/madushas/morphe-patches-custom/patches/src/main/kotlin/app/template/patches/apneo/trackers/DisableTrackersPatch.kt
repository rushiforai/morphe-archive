package app.template.patches.apneo.trackers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.APNEO_COMPATIBILITY
import app.template.patches.shared.clearBody
import org.w3c.dom.Element

private const val MANIFEST = "AndroidManifest.xml"

/** Attribution / analytics components disabled in the manifest. */
private val TRACKER_COMPONENTS = listOf(
    "com.adjust.sdk.AdjustReferrerReceiver",
    "com.adjust.sdk.SystemLifecycleContentProvider",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
)

/**
 * Collection opt-outs applied as manifest meta-data. Firebase core stays initialized so
 * Firebase Authentication (Google/Apple login) continues to work; only the analytics and
 * Facebook auto-event/advertiser-ID collection switches are forced off.
 */
private val OPT_OUTS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_data_collection_default_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

private val REMOVED_PERMISSIONS = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/**
 * Manifest-side tracker cleanup: disables Adjust and Google Analytics measurement
 * components, writes the documented Firebase/Facebook opt-out metadata, and removes
 * advertising-ID/install-referrer/AdServices permissions. Facebook init stays in place
 * so Facebook login still works; its auto app events and advertiser-ID collection are off.
 */
internal val apneoTrackerManifestPatch = resourcePatch {
    compatibleWith(APNEO_COMPATIBILITY)

    execute {
        document(MANIFEST).use { doc ->
            val disabled = mutableSetOf<String>()
            val elements = doc.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val el = elements.item(i) as? Element ?: continue
                val name = el.attributes?.getNamedItem("android:name")?.nodeValue ?: continue
                if (name in TRACKER_COMPONENTS) {
                    el.setAttribute("android:enabled", "false")
                    if (el.tagName == "provider" || el.tagName == "receiver") {
                        el.setAttribute("android:exported", "false")
                    }
                    disabled += name
                }
            }
            val missingComponents = TRACKER_COMPONENTS.filterNot { it in disabled }
            if (missingComponents.isNotEmpty()) {
                throw PatchException(
                    "Disable trackers: manifest components not found: " +
                        missingComponents.joinToString(", "),
                )
            }

            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Disable trackers: AndroidManifest.xml has no application element")
            val metas = doc.getElementsByTagName("meta-data")
            val handled = mutableSetOf<String>()
            for (i in 0 until metas.length) {
                val el = metas.item(i) as? Element ?: continue
                val name = el.attributes?.getNamedItem("android:name")?.nodeValue ?: continue
                if (name in OPT_OUTS) {
                    el.setAttribute("android:value", OPT_OUTS.getValue(name))
                    handled += name
                }
            }
            for ((name, value) in OPT_OUTS) {
                if (name in handled) continue
                val meta = doc.createElement("meta-data")
                meta.setAttribute("android:name", name)
                meta.setAttribute("android:value", value)
                application.appendChild(meta)
            }

            val removed = mutableSetOf<String>()
            val permissions = doc.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val el = permissions.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                // GmsCore support may have renamed the AD_ID permission to its vendor
                // group (e.g. app.revanced.android.gms.permission.AD_ID) before this
                // manifest patch runs; strip whichever spelling is present.
                val logical = when {
                    name == "com.google.android.gms.permission.AD_ID" ||
                        name.endsWith(".android.gms.permission.AD_ID") ->
                        "com.google.android.gms.permission.AD_ID"
                    else -> name
                }
                if (logical in REMOVED_PERMISSIONS) {
                    removed += logical
                    el.parentNode.removeChild(el)
                }
            }
            val missingPermissions = REMOVED_PERMISSIONS.filterNot { it in removed }
            if (missingPermissions.isNotEmpty()) {
                throw PatchException(
                    "Disable trackers: expected permissions not found: " +
                        missingPermissions.joinToString(", "),
                )
            }
        }
    }
}

private fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.resolveAndReturn() {
    clearBody()
    addInstructions(0, "invoke-virtual {p1}, Lcom/getcapacitor/PluginCall;->resolve()V\nreturn-void")
}

/**
 * Native telemetry shutdown for the two JS-driven SDKs:
 *
 * - Adjust: [com.adjust.sdk.AdjustCordova.execute] handles every Cordova Adjust call
 *   (`initSdk`, `trackEvent`, ...). Returning true immediately makes the SDK a no-op;
 *   the manifest also disables the Adjust referrer receiver and lifecycle provider.
 * - Firebase Analytics: every `@PluginMethod` on `FirebaseAnalyticsPlugin` resolves the
 *   Capacitor call without touching Google Analytics; manifest flags and disabled
 *   measurement components stop native collection.
 * - Facebook: `FacebookLogin.logEvent` and the two collection setters become no-ops;
 *   login/Graph profile methods stay intact. Manifest metadata disables auto events and
 *   advertiser-ID collection at SDK initialization.
 */
@Suppress("unused")
val apneoDisableTrackersPatch = bytecodePatch(
    name = "Disable trackers",
    description = "Disables Adjust attribution/analytics (Cordova plugin calls, referrer " +
        "receiver and lifecycle provider), Google Analytics for Firebase collection (plugin " +
        "methods, measurement components and documented opt-out flags), and Facebook auto " +
        "app events/advertiser-ID collection while keeping Facebook login working. Removes " +
        "AD_ID, install-referrer and AdServices advertising permissions.",
    default = true,
) {
    compatibleWith(APNEO_COMPATIBILITY)

    dependsOn(apneoTrackerManifestPatch)

    execute {
        val adjustCordova = mutableClassDefBy("Lcom/adjust/sdk/AdjustCordova;")
        val adjustExecute = adjustCordova.methods.singleOrNull {
            it.name == "execute" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(
                    "Ljava/lang/String;",
                    "Lorg/json/JSONArray;",
                    "Lorg/apache/cordova/CallbackContext;",
                )
        } ?: throw PatchException("Disable trackers: AdjustCordova.execute anchor not found")
        adjustExecute.clearBody()
        adjustExecute.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        val analyticsPlugin = mutableClassDefBy(
            "Lio/capawesome/capacitorjs/plugins/firebase/analytics/FirebaseAnalyticsPlugin;",
        )
        val analyticsMethods = analyticsPlugin.methods.filter { m ->
            m.parameterTypes.map { it.toString() } == listOf("Lcom/getcapacitor/PluginCall;") &&
                m.returnType == "V" &&
                !m.name.startsWith("<")
        }
        if (analyticsMethods.size < 8) {
            throw PatchException(
                "Disable trackers: FirebaseAnalyticsPlugin @PluginMethod anchors not found " +
                    "(expected at least 8, got ${analyticsMethods.size})",
            )
        }
        analyticsMethods.forEach { it.resolveAndReturn() }

        val facebookLogin = mutableClassDefBy(
            "Lcom/getcapacitor/community/facebooklogin/FacebookLogin;",
        )
        val facebookNoops = listOf(
            "logEvent",
            "setAutoLogAppEventsEnabled",
            "setAdvertiserIDCollectionEnabled",
        )
        facebookNoops.forEach { name ->
            val method = facebookLogin.methods.singleOrNull {
                it.name == name &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/getcapacitor/PluginCall;") &&
                    it.returnType == "V"
            } ?: throw PatchException(
                "Disable trackers: FacebookLogin.$name(PluginCall) anchor not found",
            )
            method.resolveAndReturn()
        }
    }
}
