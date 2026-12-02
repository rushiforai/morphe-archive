package app.v1b3harshal.patches.vpngate.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.v1b3harshal.patches.vpngate.shared.Constants.COMPATIBILITY_VPN_GATE
import app.v1b3harshal.patches.vpngate.shared.Constants.PLAY_CERT_SHA256

/**
 * Enables VPN Gate premium and removes ads by pinning the app's own
 * entitlement and ad code paths. Each pin is independent so a change in
 * one area does not break the others:
 *
 * - BaseViewModel.isZeroAds -> true. Single premium gate: unlimited VPN
 *   time, no "(ads)" labels, startup ad preload skipped.
 * - Ads.load* -> return-void. Dashboard and server-list observers load
 *   ads without checking isZeroAds.
 * - initializeAdMobSdk -> initializeNext. Avoids a startup hang when the
 *   Google ads service is unavailable.
 * - requestConsentInformation -> initializeAdMobSdk. Same reason for the
 *   UMP consent callback.
 * - sendConnectLog -> stubbed. 20261202 rejects a premium session without
 *   a server-side purchase record, then stops the tunnel and closes the
 *   app. The tunnel is already running by then.
 * - Utils.getPackageSignature -> original Play certificate SHA-256, which
 *   the startup config endpoint expects.
 *
 * Verified against VPN Gate 20261111, 20261202 and 20261212.
 */
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable premium",
    description = "Enables premium: removes all ads and unlocks unlimited VPN session time " +
        "(free sessions are capped at 30 to 60 minutes). VPN Gate 20261111, 20261202 and 20261212.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VPN_GATE)

    execute {
        IsZeroAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        PackageSignatureFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$PLAY_CERT_SHA256"
                return-object v0
            """,
        )

        RequestConsentInformationFingerprint.method.addInstructions(
            0,
            """
                invoke-direct {p0, p1, p2}, Lcom/giamping/sevpn/ScreenLoadingViewModel;->initializeAdMobSdk(Landroid/app/Activity;Lcom/giamping/sevpn/viewMain;)V
                return-void
            """,
        )

        InitializeAdMobSdkFingerprint.method.addInstructions(
            0,
            """
                invoke-direct {p0, p1, p2}, Lcom/giamping/sevpn/ScreenLoadingViewModel;->initializeNext(Landroid/app/Activity;Lcom/giamping/sevpn/viewMain;)V
                return-void
            """,
        )

        AdLoadFingerprints.forEach { fingerprint ->
            fingerprint.method.addInstructions(0, "return-void")
        }

        SendConnectLogFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
