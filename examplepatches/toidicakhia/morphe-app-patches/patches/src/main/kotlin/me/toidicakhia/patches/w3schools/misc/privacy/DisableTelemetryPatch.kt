// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/privacy/DisableTelemetryPatch.kt
package me.toidicakhia.patches.w3schools.misc.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.util.addMetaData
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_PRIVACY
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import org.w3c.dom.Document
import org.w3c.dom.Element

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

internal object DisableTelemetryResourceSession {
    @Volatile
    var applyMetaXml: Boolean = false

    fun reset() {
        applyMetaXml = false
    }
}

internal fun applyMetaOptOutToManifest(doc: Document) {
    doc.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
    doc.addMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
    doc.addMetaData("com.facebook.sdk.CodelessDebugLogEnabled", "false")
}

internal fun applyAdServicesOptOut(doc: Document) {
    listOf("attribution", "custom-audiences", "topics").forEach { tagName ->
        val nodes = doc.getElementsByTagName(tagName)
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as? Element ?: continue
            element.setAttribute("allowAllToAccess", "false")
        }
    }
}

private val disableTelemetryResourcePatch = resourcePatch {
    execute {
        DisableTelemetryResourceSession.reset()
    }

    finalize {
        try {
            if (!DisableTelemetryResourceSession.applyMetaXml) return@finalize

            document("AndroidManifest.xml").use(::applyMetaOptOutToManifest)

            if (AD_SERVICES_CONFIG_PATH in listApkEntries("res/xml/")) {
                document(AD_SERVICES_CONFIG_PATH).use(::applyAdServicesOptOut)
            }
        } finally {
            DisableTelemetryResourceSession.reset()
        }
    }
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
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

    val disableGoogleTagManager by booleanOption(key = "disableGoogleTagManager", default = true,
        title = "Disable Google Tag Manager",
        description = "Blocks WebView Google Tag Manager (googletagmanager.com/gtm.js) initialization in RootLayout.")

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch, disableTelemetryResourcePatch)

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
            val metaFlagsMatched = listOf(
                FacebookAutoLogAppEventsEnabledFingerprint,
                FacebookAdvertiserIdCollectionEnabledFingerprint,
                FacebookCodelessSetupEnabledFingerprint,
                FacebookImplicitPurchaseLoggingEnabledFingerprint,
            ).count { fp -> fp.methodOrNull?.apply { returnEarly(false) } != null }
            requireMinMatches("Meta SDK flags", metaFlagsMatched, minRequired = 2)

            val metaAaidMatched = listOf(
                FacebookAndroidIdViaReflectionFingerprint,
                FacebookAndroidIdViaServiceFingerprint,
            ).count { fp -> fp.methodOrNull?.apply { returnEarly(null) } != null }
            requireMinMatches("Meta AAID", metaAaidMatched, minRequired = 1)

            val metaAppEventsMatched = listOf(FacebookPublishInstallAsyncFingerprint,
                FacebookAppEventsManagerStartFingerprint, FacebookLogActivateAppEventFingerprint,
                FacebookStartIapLoggingFingerprint).count { fp -> fp.methodOrNull?.apply { returnEarly() } != null }
            requireMinMatches("Meta AppEvents", metaAppEventsMatched, minRequired = 2)

            val metaAdServicesMatched = listOf(
                FacebookGpsAraEnableFingerprint,
                FacebookGpsPaEnableFingerprint,
                FacebookGpsTopicsEnableFingerprint,
                FacebookInstallReferrerTryUpdateFingerprint,
            ).count { fp -> fp.methodOrNull?.apply { returnEarly() } != null }
            requireMinMatches("Meta AdServices & InstallReferrer", metaAdServicesMatched, minRequired = 1)
        }

        if (rcEnabled) {
            val rcDiagnosticsMatched = listOf(
                RevenueCatDiagnosticsTrackEntryFingerprint,
                RevenueCatDiagnosticsTrackNameMapFingerprint,
            ).count { fp -> fp.methodOrNull?.apply { returnEarly() } != null }
            requireMinMatches("RevenueCat DiagnosticsTracker", rcDiagnosticsMatched, minRequired = 1)

            val rcEventsMatched = listOf(RevenueCatEventsTrackFingerprint,
                RevenueCatEventsFlushFingerprint).count { fp -> fp.methodOrNull?.apply { returnEarly() } != null }
            requireMinMatches("RevenueCat EventsManager", rcEventsMatched, minRequired = 1)
        }

        if (gtmEnabled) {
            JsChunkWorkspace.registerRules("Disable tracking and analytics", googleTagManagerBlockRules())
        }

        if (metaEnabled) {
            DisableTelemetryResourceSession.applyMetaXml = true
        }
    }
}
