package app.zdrgon.patches.vidtv.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.vidtv.shared.Constants.COMPATIBILITY_VID_TV
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * Vid TV — Remove telemetry.
 *
 * Census (verified 2026-11-26 against the exact 2.0 XAPK; full
 * detail in the workdir RECON.md):
 *
 *   - Firebase Analytics / AppMeasurement: ABSENT — no classes in
 *     any dex, no FirebaseInitProvider, no measurement components
 *     in the manifest (the play-services-measurement-base
 *     properties file in the APK is an ads-dependency stub with no
 *     code behind it in this build).
 *   - Crashlytics: ABSENT. Datatransport: ABSENT (no classes, no
 *     manifest components).
 *   - Attribution / analytics SDKs: NONE — no Adjust, AppsFlyer,
 *     Singular, Amplitude, Mixpanel or Sentry anywhere in the
 *     build.
 *   - The ONLY tracking surface in the app is the ads stack's own:
 *     the AdMob SDK auto-initializes at app start through its
 *     MobileAdsInitProvider content provider (before any app code
 *     runs) and the manifest grants it the advertising ID through
 *     four permissions. The 'Remove ads' patch stops the app from
 *     ever initializing or loading through the manager, but the
 *     provider would still wake the SDK up on every launch.
 *
 * What this patch cuts:
 *   - MobileAdsInitProvider is disabled in the manifest, so the
 *     ads SDK never auto-initializes.
 *   - All four advertising-ID permissions are removed, so no SDK
 *     in the app can obtain the advertising ID at all.
 *
 * The app's first-party functional traffic (the TMDB API for its
 * catalog and posters) is not telemetry and is untouched; the app
 * does not work without it. Every edit is verified as it is
 * applied: a build whose manifest differs fails the patch instead
 * of silently shipping with part of the machinery still enabled.
 */
@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Stops the ads system from starting at launch and removes all four advertising ID permissions, so no part of the app can get the advertising ID. This app has no analytics or crash reporting of its own; the ads system was its only tracking. The app's own catalogue traffic is not touched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VID_TV)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val removedPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )

        document("AndroidManifest.xml").use { doc ->

            var providerDisabled = 0
            val providers = doc.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val el = providers.item(i) as Element
                if (el.getAttribute("android:name") ==
                    "com.google.android.gms.ads.MobileAdsInitProvider"
                ) {
                    el.setAttribute("android:enabled", "false")
                    providerDisabled++
                }
            }
            if (providerDisabled != 1) {
                throw PatchException(
                    "Vid TV telemetry: expected exactly one " +
                        "MobileAdsInitProvider declaration, found " +
                        "$providerDisabled."
                )
            }

            val permissions = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val el = permissions.item(i) as Element
                if (el.getAttribute("android:name") in removedPermissions) {
                    toRemove.add(el)
                }
            }
            if (toRemove.size != removedPermissions.size) {
                throw PatchException(
                    "Vid TV telemetry: found ${toRemove.size} of " +
                        "${removedPermissions.size} advertising-ID " +
                        "permissions; refusing to ship with any of " +
                        "them still granted."
                )
            }
            for (el in toRemove) {
                el.parentNode.removeChild(el)
            }

            logger.info("Vid TV telemetry: MobileAdsInitProvider disabled, ${toRemove.size} advertising-ID permissions removed.")
        }
    }
}
