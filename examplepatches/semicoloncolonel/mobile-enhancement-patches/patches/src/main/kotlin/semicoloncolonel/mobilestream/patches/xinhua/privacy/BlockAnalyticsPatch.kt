package semicoloncolonel.mobilestream.patches.xinhua.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.xinhua.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// Xinhua News 5.4.2 and 5.4.3. The app bundles many SDKs, and its network
// calls go through OkHttp 3 and Retrofit. OkHttp 3's OkHttpClient(Builder)
// is not public, so the shared interceptor does not attach. The DNS layer
// covers OkHttp anyway: OkHttp's default Dns resolves through
// InetAddress.getAllByName, which the patch routes through the blocklist.
// The URL.openConnection layer attaches as well.
//
// Covered: AppsFlyer, Firebase Analytics, Segment, Amplitude, and mParticle.
//
// Not touched: stories, media playback, sign-in, push alerts (Getui), and
// crash reporting (Bugly).

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, attribution, and audience-measurement services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
        blockTrackersAtDns()
    }
}
