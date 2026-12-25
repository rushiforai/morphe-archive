package app.aapam.patches.truephone.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * CRC32 of the original True Phone signing certificate used to XOR-decode @ri/@qy resource IDs.
     */
    const val ORIGINAL_SIGNATURE_CRC32 = 0x1d8b353e

    val COMPATIBILITY_TRUE_PHONE = Compatibility(
        packageName = "com.hb.dialer.free",
        name = "True Phone Dialer & Contacts",
        description = "True Phone Dialer & Contacts",
        appIconColor = 0x2196F3,
        signatures = setOf(
            "864270e26967543a5ef1922087c2576c12ba42c68cc9990e11d8f7f83b06992f",
        ),
        targets = listOf(
            AppTarget(
                version = "2.0.24",
                minSdk = 23,
            ),
            AppTarget(
                version = null,
                minSdk = 23,
                isExperimental = true,
            ),
        ),
    )
}
