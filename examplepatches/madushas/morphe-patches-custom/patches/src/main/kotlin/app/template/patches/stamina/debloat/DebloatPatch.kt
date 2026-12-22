package app.template.patches.stamina.debloat

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.STAMINA_COMPATIBILITY
import app.template.patches.stamina.disableComponents
import app.template.patches.stamina.removePermissions

private const val MANIFEST = "AndroidManifest.xml"

/**
 * Components that only serve the Amazon Appstore billing fallback bundled by
 * RevenueCat: the exported Amazon IAP response receiver and the Amazon proxy
 * billing activity. On a Play/GMS device neither is ever used, and an exported
 * receiver is unnecessary attack surface.
 */
private val UNUSED_COMPONENTS = listOf(
    "com.amazon.device.iap.ResponseReceiver",
    "com.revenuecat.purchases.amazon.purchasing.ProxyAmazonBillingActivity",
)

/**
 * `SYSTEM_ALERT_WINDOW` is an RN dev-overlay leftover with no release-code use.
 * `DETECT_SCREEN_CAPTURE` is deliberately kept: expo-screen-capture registers its
 * screen-capture observer at JS startup and throws a permission denial if removed
 * (confirmed on-device: black screen / "main" has not been registered).
 */
private val UNUSED_PERMISSIONS = listOf(
    "android.permission.SYSTEM_ALERT_WINDOW",
)

/**
 * Removes inert manifest surface from Stamina: the Amazon IAP fallback components
 * and the unused SYSTEM_ALERT_WINDOW permission. Every anchor is required, so a
 * future build that stops shipping one fails the patch instead of drifting.
 */
@Suppress("unused")
val staminaDebloatPatch = resourcePatch(
    name = "Debloat unused components",
    description = "Disables the unused Amazon IAP fallback receiver/activity bundled by " +
        "RevenueCat and drops the unused SYSTEM_ALERT_WINDOW permission. Keeps " +
        "DETECT_SCREEN_CAPTURE because expo-screen-capture requires it at startup.",
    default = true,
) {
    compatibleWith(STAMINA_COMPATIBILITY)

    execute {
        document(MANIFEST).use { doc ->
            doc.disableComponents(UNUSED_COMPONENTS)
            doc.removePermissions(UNUSED_PERMISSIONS)
        }
    }
}
