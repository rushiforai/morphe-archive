package semicoloncolonel.mobilestream.patches.amcplus.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.amcplus.shared.Constants
import semicoloncolonel.mobilestream.patches.amcplus.shared.requireNativeLibrariesPatch
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// AMC+ 2.1.0 ships mParticle, AppsFlyer, Sentry, Datazoom, Rokt, and the
// player's own Mux and Conviva video analytics.
//
// Layers: the player never attaches Mux or Conviva (the property factories
// return null, which ExoDoris already checks for), plus the shared manifest
// kill switches and host blocklist (see BlockTrackers.kt). The app keeps
// OkHttp's public API, so the blocklist covers its OkHttp clients, including
// React Native's networking, as well as URL.openConnection().
//
// mParticle is blocked by host rather than by stopping MParticle.start(),
// because the React Native mParticle module expects an instance.
//
// Not touched: OneTrust consent, PubNub messaging, sign-in, playback, DRM.
internal object CreateMuxPropertiesFingerprint : Fingerprint(
    definingClass = "Lcom/vesper/sdk/android/source/analytics/AnalyticsPropertiesFactory;",
    name = "createMuxProperties",
    returnType = "Ljava/util/Map;",
)

internal object CreateConvivaPropertiesFingerprint : Fingerprint(
    definingClass = "Lcom/vesper/sdk/android/source/analytics/AnalyticsPropertiesFactory;",
    name = "createConvivaProperties",
    returnType = "Ljava/util/Map;",
)

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibrariesPatch, analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        listOf(CreateMuxPropertiesFingerprint, CreateConvivaPropertiesFingerprint).forEach {
            it.method.returnEarly(
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }

        blockTrackers()
    }
}
