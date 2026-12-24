// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.ads.disableads

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.disableProvider
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.localRegisters
import app.edbfi.patches.shared.preference
import app.edbfi.patches.shared.provider
import app.edbfi.patches.shared.withDocuments
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly

// Not the app's ADS_ENABLED setting: on the free app it also unlocks the "pro" features (galleries, Imgur albums, theme
// scripts, moderator tools, notifications). Each ad path is turned off where it starts instead.
@Suppress("unused")
val disableAdsPatch =
    patch(
        name = "Disable ads",
        description = "Removes ads and the ad consent form, and keeps the ad SDKs from starting.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)

        execute {
            val adHelpers = AdHelpersFingerprint.matchSingle().method
            val initAdsSdk = InitAdsSdkFingerprint.matchSingle().method
            val feedAdCheck = FeedAdCheckFingerprint.matchSingle().method
            val bannerCheck = BannerCheckFingerprint.matchSingle().method
            if (bannerCheck.localRegisters() < 1) throw PatchException("The banner check has no register for its result")
            val refuseSavedAdRow = SavedAdRowFingerprint.matchSingle().method.insert(
                0,
                """
                    new-instance p1, Ljava/io/IOException;
                    invoke-direct { p1 }, Ljava/io/IOException;-><init>()V
                    throw p1
                """,
            )
            withDocuments(listOf("AndroidManifest.xml", "res/xml/$SECURITY_PRIVACY.xml")) { (manifest, privacy) ->
                // The SDKs' manifest providers start them at process start, before the app runs any code of its own.
                val providers = SDK_INIT_PROVIDERS.map { manifest.provider(it) }
                val revokeConsent = privacy.preference(REVOKE_CONSENT)
                if (revokeConsent.tagName != "Preference") throw PatchException("$REVOKE_CONSENT is a ${revokeConsent.tagName}, not a Preference")

                // No feed or album ad helper, and so no consent form, ad loader or SDK, and albums keep their own adapter.
                // The app goes on without a helper it couldn't make.
                adHelpers.returnEarly()
                // Revoking consent would start the SDK too, and then do nothing: the setting goes, and with it the
                // result in Settings Search, which reads the same screen.
                initAdsSdk.returnEarly()
                revokeConsent.parentNode.removeChild(revokeConsent)
                // No feed ad row: the list would crash asking the missing helper for its view.
                feedAdCheck.returnEarly(false)
                // Nor one from a list saved before an update that added this patch. The app loads a list it can't read again.
                refuseSavedAdRow.apply()
                // No banner: the pane layout then hides the banner's frame, as it does on a layout without room for it.
                bannerCheck.returnEarly(false)
                providers.forEach { it.disableProvider() }
            }
        }
    }

private const val SECURITY_PRIVACY = "security_privacy_preferences"
private const val REVOKE_CONSENT = "REVOKE_ADS_GDPR_CONSENT"
private val SDK_INIT_PROVIDERS = listOf("com.applovin.sdk.AppLovinInitProvider", "com.google.android.gms.ads.MobileAdsInitProvider")
