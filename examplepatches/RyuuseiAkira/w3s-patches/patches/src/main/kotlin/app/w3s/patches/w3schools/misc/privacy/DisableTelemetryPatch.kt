// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/privacy/DisableTelemetryPatch.kt
package app.w3s.patches.w3schools.misc.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.ChunkRule
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_PRIVACY
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.Constants.IDENT
import app.w3s.patches.w3schools.shared.JsChunkWorkspace
import app.w3s.patches.w3schools.shared.jsChunkWorkspacePatch
import app.w3s.patches.w3schools.shared.requireMinMatches
import app.w3s.patches.w3schools.shared.stubReturnBoolean
import app.w3s.patches.w3schools.shared.stubReturnNull
import app.w3s.patches.w3schools.shared.stubVoid

private const val AD_SERVICES_CONFIG_PATH = "res/xml/ad_services_config.xml"

private val GTM_INIT_REGEX = Regex(
    """(($IDENT)\.current\|\|\(\2\.current=!0),$IDENT\.default\.initialize\(\{gtmId:"dev"===\(0,$IDENT\.getEnv\)\(\)\?"GTM-NRVTS9TF":"GTM-KTCFC3S"\}\)(\))""",
)

internal fun googleTagManagerBlockRules(): List<ChunkRule> = listOf(
    ChunkRule(
        id = "DisableTelemetry.googleTagManager",
        prefilter = { it.contains("GTM-KTCFC3S") },
        regex = GTM_INIT_REGEX,
        transform = { match ->
            "${match.groupValues[1]}${match.groupValues[3]}"
        },
    ),
)

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable tracking and analytics",
    description = "Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer harvesting, RevenueCat diagnostic telemetry, and WebView Google Tag Manager while preserving login and billing. Applied at APK build time (not runtime-toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_PRIVACY)

    val disableMetaSdk by booleanOption(
        key = "disableMetaSdk",
        default = true,
        title = "Disable Meta AppEvents & AdServices",
        description = "Stubs Meta/Facebook AppEvents, AAID/InstallReferrer harvesting, manifest auto-logging flags, and AdServices attribution config.",
    )

    val disableRevenueCatTelemetry by booleanOption(
        key = "disableRevenueCatTelemetry",
        default = true,
        title = "Disable RevenueCat diagnostics & events",
        description = "Stubs RevenueCat DiagnosticsTracker and EventsManager telemetry while preserving billing purchases.",
    )

    val disableGoogleTagManager by booleanOption(
        key = "disableGoogleTagManager",
        default = true,
        title = "Disable Google Tag Manager",
        description = "Blocks WebView Google Tag Manager (googletagmanager.com/gtm.js) initialization in RootLayout.",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val metaEnabled = disableMetaSdk != false
        val rcEnabled = disableRevenueCatTelemetry != false
        val gtmEnabled = disableGoogleTagManager != false
        if (!metaEnabled && !rcEnabled && !gtmEnabled) {
            throw PatchException(
                "At least one option (disableMetaSdk, disableRevenueCatTelemetry, or disableGoogleTagManager) must be enabled.",
            )
        }

        if (metaEnabled) {
            var metaMatched = 0
            metaMatched += listOf(
                FacebookAutoLogAppEventsEnabledFingerprint,
                FacebookAdvertiserIdCollectionEnabledFingerprint,
                FacebookCodelessSetupEnabledFingerprint,
                FacebookImplicitPurchaseLoggingEnabledFingerprint,
            ).count { it.stubReturnBoolean(false) }

            metaMatched += listOf(
                FacebookAndroidIdViaReflectionFingerprint,
                FacebookAndroidIdViaServiceFingerprint,
            ).count { it.stubReturnNull() }

            metaMatched += listOf(
                FacebookPublishInstallAsyncFingerprint,
                FacebookAppEventsManagerStartFingerprint,
                FacebookLogActivateAppEventFingerprint,
                FacebookStartIapLoggingFingerprint,
                FacebookGpsAraEnableFingerprint,
                FacebookGpsPaEnableFingerprint,
                FacebookGpsTopicsEnableFingerprint,
                FacebookInstallReferrerTryUpdateFingerprint,
            ).count { it.stubVoid() }

            requireMinMatches("Meta SDK telemetry", metaMatched, minRequired = 1)

            resourceXml("AndroidManifest.xml").use { manifest ->
                val application = manifest.elements("application").first()
                val optOutMeta = mapOf(
                    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
                    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
                    "com.facebook.sdk.CodelessDebugLogEnabled" to "false",
                )
                val existingByName = application.children("meta-data")
                    .mapNotNull { element -> element.attribute("android:name")?.let { it to element } }
                    .toMap()

                for ((metaName, metaValue) in optOutMeta) {
                    val existing = existingByName[metaName]
                    if (existing != null) {
                        existing.setAttribute("android:value", metaValue)
                    } else {
                        application.appendChild("meta-data") {
                            setAttribute("android:name", metaName)
                            setAttribute("android:value", metaValue)
                        }
                    }
                }
            }

            if (AD_SERVICES_CONFIG_PATH in listApkEntries("res/xml/")) {
                resourceXml(AD_SERVICES_CONFIG_PATH).use { adServicesConfig ->
                    listOf("attribution", "custom-audiences", "topics").forEach { tagName ->
                        adServicesConfig.elements(tagName).forEach { element ->
                            element.setAttribute("allowAllToAccess", "false")
                        }
                    }
                }
            }
        }

        if (rcEnabled) {
            val rcMatched = listOf(
                RevenueCatDiagnosticsTrackEntryFingerprint,
                RevenueCatDiagnosticsTrackNameMapFingerprint,
                RevenueCatEventsTrackFingerprint,
                RevenueCatEventsFlushFingerprint,
            ).count { it.stubVoid() }

            requireMinMatches("RevenueCat telemetry", rcMatched, minRequired = 1)
        }

        if (gtmEnabled) {
            JsChunkWorkspace.registerRules("Disable tracking and analytics", googleTagManagerBlockRules())
        }
    }
}
