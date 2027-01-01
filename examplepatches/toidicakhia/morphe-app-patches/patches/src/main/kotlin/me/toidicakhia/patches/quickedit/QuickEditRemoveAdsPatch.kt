package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY
import me.toidicakhia.patches.util.removePermissions
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val AD_SDK_COMPONENTS = setOf(
    "com.google.android.libraries.ads.mobile.sdk.common.AdActivity",
    "com.facebook.ads.AudienceNetworkActivity",
    "com.facebook.ads.AudienceNetworkContentProvider",
)

private val AD_SDK_META_DATA = setOf(
    "com.google.android.gms.ads.APPLICATION_ID",
)

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

private val FINISH_ACTIVITY_SMALI =
    """
    invoke-virtual {p1}, Landroid/app/Activity;->finish()V
    return-void
    """.trimIndent()

@Suppress("unused")
val quickEditRemoveAdsPatch = patch(name = "Remove ads",
    description = "Removes the banner, native, interstitial and app-open ads along with the Google consent prompt, the Google Mobile Ads and Meta Audience Network SDK components, ad-ID permissions and SDK startup.",
    default = true) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        // Strip the ad SDKs' automatic startup paths and identifiers: the Meta
        // AudienceNetworkContentProvider and the GMA app-id metadata are what
        // initialize the SDKs on every launch even when no ad is requested. The
        // Privacy Sandbox AD_SERVICES_CONFIG property and the optional
        // android.ext.adservices uses-library go with the ad-ID permissions.
        document(ANDROID_MANIFEST).use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$ANDROID_MANIFEST has no application element")
            val children = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }
            var removed = 0
            for (child in children) {
                val name = child.getAttribute("android:name")
                val shouldRemove = when (child.tagName) {
                    "activity", "activity-alias", "service", "receiver", "provider" ->
                        name in AD_SDK_COMPONENTS
                    "meta-data" -> name in AD_SDK_META_DATA
                    "property" -> name == "android.adservices.AD_SERVICES_CONFIG"
                    "uses-library" -> name == "android.ext.adservices"
                    else -> false
                }
                if (shouldRemove) {
                    application.removeChild(child)
                    removed++
                }
            }
            if (removed == 0) {
                throw PatchException("Could not find ad SDK components in $ANDROID_MANIFEST")
            }
            document.removePermissions(AD_ID_PERMISSIONS)
        }

        // Banner strip: the AdView is built here and attached to the editor.
        QuickEditBannerPlayerFingerprint.matchSingle().method.returnEarly()

        // Native ad request (file list, save dialog).
        QuickEditNativeAdLoadFingerprint.matchSingle().method.returnEarly()

        // Anchor/rect AdView request.
        QuickEditRectAdLoadFingerprint.matchSingle().method.returnEarly()

        // Exit confirmation ad dialog. Both exit paths (WQ.b callers) return right
        // after it, so replacing the dialog with a no-op would leave Exit unable
        // to close the app; close the activity directly instead.
        QuickEditNativeAdDialogFingerprint.matchSingle().method.addInstructions(0, FINISH_ACTIVITY_SMALI)

        // Native/rect selector and its cooldown state.
        QuickEditNativeAdSelectorFingerprint.matchSingle().method.returnEarly()

        // App-open ad preloaded when the app comes back to the foreground.
        QuickEditAppOpenAdPreloadFingerprint.matchSingle().method.returnEarly()
        QuickEditAppOpenAdShowFingerprint.matchSingle().method.returnEarly()

        // Interstitial ad shown after saving or leaving with unsaved text.
        QuickEditInterstitialAdLoadFingerprint.matchSingle().method.returnEarly()
        QuickEditInterstitialAdShowFingerprint.matchSingle().method.returnEarly(false)

        // Google Mobile Ads SDK initialization scheduled at startup: return
        // before it touches MobileAds so the SDK never spawns its threads or
        // fetches its config from doubleclick.
        QuickEditMobileAdsInitFingerprint.matchSingle().method.returnEarly()

        // Google UMP consent form, only needed when ads are requested.
        QuickEditConsentPromptFingerprint.matchSingle().method.returnEarly()
    }
}
