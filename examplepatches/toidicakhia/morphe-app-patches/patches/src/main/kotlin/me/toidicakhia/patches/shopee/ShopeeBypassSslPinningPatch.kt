package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors

private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

private val shopeeTrustUserCertificatesPatch = patch(description = "Trust user-added certificates") {
    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            val pinSets = config.getElementsByTagName("pin-set")
            for (index in pinSets.length - 1 downTo 0) {
                val pinSet = pinSets.item(index)
                pinSet.parentNode?.removeChild(pinSet)
            }
            config.addUserTrustAnchors(createIfMissing = true)
        }
    }
}

@Suppress("unused")
val shopeeBypassSslPinningPatch = patch(
    name = "Bypass SSL pinning",
    description = "Disables OkHttp and Shopee shpssdk certificate pinning, strips network security config pin-sets and trusts user-installed certificates for TLS inspection.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)
    dependsOn(shopeeTrustUserCertificatesPatch)

    execute {
        ShopeeOkHttpPinnerCheckFingerprint.matchSingle().method.returnEarly()
        ShopeeShpSslTrustFingerprint.matchSingle().method.returnEarly()
    }
}
