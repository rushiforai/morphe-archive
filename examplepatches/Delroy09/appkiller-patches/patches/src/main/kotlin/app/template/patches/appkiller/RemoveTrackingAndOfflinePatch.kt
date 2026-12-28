package app.template.patches.appkiller

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_APP_KILLER
import org.w3c.dom.Document
import org.w3c.dom.Element

private val removedPermissions = setOf(
    "android.permission.INTERNET",
    "android.permission.ACCESS_WIFI_STATE",
    "android.permission.READ_LOGS",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.amazon.privacypass.ATTEST",
)

private val removedPermissionPrefixes = listOf(
    "android.permission.ACCESS_ADSERVICES_",
)

private val removedQueryActions = setOf(
    "com.attribution.REFERRAL_PROVIDER",
)

private val removedUsesLibraries = setOf(
    "android.ext.adservices",
    "com.amazon.privacypass",
)

private val removedComponentPrefixes = listOf(
    "com.google.android.gms.ads.",
    "com.google.android.gms.measurement.",
    "com.google.android.datatransport.",
    "com.applovin.",
    "com.bytedance.sdk.",
    "com.unity3d.",
    "com.vungle.ads.",
    "com.mbridge.msdk.",
)

private val removedStartupInitializers = setOf(
    "com.unity3d.services.core.configuration.AdsSdkInitializer",
    "com.applovin.sdk.AppLovinInitProvider",
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.vungle.ads.VungleProvider",
    "com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider",
)

private val removedApplicationMetaDataPrefixes = listOf(
    "com.google.android.gms.ads.",
    "com.bytedance.sdk.",
    "com.applovin.",
    "com.unity3d.",
    "com.vungle.",
    "com.mbridge.",
)

private val firebaseOptOutMetaData = linkedMapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
)

private val removeTrackingAndOfflineResourcePatch = resourcePatch(default = false) {
    compatibleWith(COMPATIBILITY_APP_KILLER)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement

            root.directChildElements("uses-permission").forEach { element ->
                val name = element.getAttribute("android:name")
                if (name in removedPermissions || removedPermissionPrefixes.any { name.startsWith(it) }) {
                    root.removeChild(element)
                }
            }

            root.directChildElements("queries").forEach { queries ->
                queries.directChildElements("intent").forEach { intent ->
                    val matchesRemovedAction = intent.directChildElements("action").any {
                        it.getAttribute("android:name") in removedQueryActions
                    }
                    if (matchesRemovedAction) {
                        queries.removeChild(intent)
                    }
                }
            }

            val application = root.directChildElements("application").singleOrNull()
                ?: throw IllegalStateException("AndroidManifest.xml is missing <application>.")
            application.setAttribute("android:usesCleartextTraffic", "false")

            application.directChildElements("uses-library").forEach { library ->
                if (library.getAttribute("android:name") in removedUsesLibraries) {
                    application.removeChild(library)
                }
            }

            listOf("activity", "activity-alias", "service", "receiver", "provider").forEach { tag ->
                application.directChildElements(tag).forEach { component ->
                    val name = component.getAttribute("android:name")
                    if (tag == "provider" && name == "androidx.startup.InitializationProvider") {
                        component.directChildElements("meta-data").forEach { meta ->
                            if (meta.getAttribute("android:name") in removedStartupInitializers) {
                                component.removeChild(meta)
                            }
                        }
                    } else if (removedComponentPrefixes.any { name.startsWith(it) }) {
                        application.removeChild(component)
                    }
                }
            }

            application.directChildElements("meta-data").forEach { meta ->
                val name = meta.getAttribute("android:name")
                if (removedApplicationMetaDataPrefixes.any { name.startsWith(it) }) {
                    application.removeChild(meta)
                }
            }

            firebaseOptOutMetaData.forEach { (name, value) ->
                manifest.upsertApplicationMetaData(application, name, value)
            }
        }
    }
}

@Suppress("unused")
val removeTrackingAndOfflinePatch = bytecodePatch(
    name = "Remove tracking & force offline",
    description = "Removes ad/telemetry permissions and SDK components, disables tracking initializers, and forces App Killer offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APP_KILLER)
    dependsOn(removeTrackingAndOfflineResourcePatch)

    execute {
        listOf(
            appLovinInitProviderOnCreateFingerprint(),
            mobileAdsInitProviderOnCreateFingerprint(),
            vungleProviderOnCreateFingerprint(),
            mbridgeLifecycleProviderOnCreateFingerprint(),
        ).forEach { fingerprint ->
            val method = fingerprint.methodOrNull ?: return@forEach
            val registerCount = method.implementation?.registerCount ?: 0
            check(registerCount >= 1) {
                "Cannot stub ${method.definingClass}->${method.name}: registerCount=$registerCount."
            }
            method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        unityAdsSdkInitializerFingerprint().methodOrNull?.addInstructions(0, "return-void")
        googleMobileAdsConsentGatherFingerprint().methodOrNull?.addInstructions(0, "return-void")

        jobInfoSchedulerOnStartJobFingerprint().methodOrNull?.let { method ->
            val registerCount = method.implementation?.registerCount ?: 0
            check(registerCount >= 1) {
                "Cannot stub ${method.definingClass}->${method.name}: registerCount=$registerCount."
            }
            method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }

        advertisingIdInfoFingerprint().methodOrNull?.let { method ->
            val registerCount = method.implementation?.registerCount ?: 0
            check(registerCount >= 3) {
                "Cannot stub ${method.definingClass}->${method.name}: registerCount=$registerCount."
            }
            method.addInstructions(
                0,
                """
                new-instance v0, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;
                const-string v1, "00000000-0000-0000-0000-000000000000"
                const/4 v2, 0x1
                invoke-direct {v0, v1, v2}, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;-><init>(Ljava/lang/String;Z)V
                return-object v0
                """.trimIndent(),
            )
        }
    }
}

private fun appLovinInitProviderOnCreateFingerprint() = Fingerprint(
    definingClass = "Lcom/applovin/sdk/AppLovinInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList(),
)

private fun mobileAdsInitProviderOnCreateFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList(),
)

private fun vungleProviderOnCreateFingerprint() = Fingerprint(
    definingClass = "Lcom/vungle/ads/VungleProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList(),
)

private fun mbridgeLifecycleProviderOnCreateFingerprint() = Fingerprint(
    definingClass = "Lcom/mbridge/msdk/config/component/status/MBComponentLifecycleProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList(),
)

private fun unityAdsSdkInitializerFingerprint() = Fingerprint(
    definingClass = "Lcom/unity3d/services/core/configuration/AdsSdkInitializer;",
    name = "create",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private fun googleMobileAdsConsentGatherFingerprint() = Fingerprint(
    definingClass = "Lcom/wifi/adsdk/GoogleMobileAdsConsentManager;",
    name = "gatherConsent",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/wifi/adsdk/GoogleMobileAdsConsentManager\$OnConsentGatheringCompleteListener;",
    ),
)

private fun jobInfoSchedulerOnStartJobFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/JobInfoSchedulerService;",
    name = "onStartJob",
    returnType = "Z",
    parameters = listOf("Landroid/app/job/JobParameters;"),
)

private fun advertisingIdInfoFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;",
    name = "getAdvertisingIdInfo",
    returnType = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    parameters = listOf("Landroid/content/Context;"),
)

private fun Element.directChildElements(tagName: String): List<Element> {
    val matches = mutableListOf<Element>()
    val children = childNodes
    for (index in 0 until children.length) {
        val node = children.item(index) as? Element ?: continue
        if (node.tagName == tagName) matches += node
    }
    return matches
}

private fun Document.upsertApplicationMetaData(application: Element, name: String, value: String) {
    val existing = application.directChildElements("meta-data").firstOrNull {
        it.getAttribute("android:name") == name
    }
    if (existing != null) {
        existing.setAttribute("android:value", value)
        return
    }
    createElement("meta-data").apply {
        setAttribute("android:name", name)
        setAttribute("android:value", value)
        application.appendChild(this)
    }
}
