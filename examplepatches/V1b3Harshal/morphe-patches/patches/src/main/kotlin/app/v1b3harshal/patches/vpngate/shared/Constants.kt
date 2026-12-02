package app.v1b3harshal.patches.vpngate.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * App versions the patch is known to work with.
     *
     * When VPN Gate updates, add the new version string here (newest first),
     * then run `tools/check.sh <new.apk>` and `tools/release.sh <version>`.
     * Nothing else usually needs to change: the patch matches classes and
     * strings, not byte offsets.
     */
    val SUPPORTED_VERSIONS = listOf(
        "20261212",
        "20261202",
        "20261111",
    )

    /** Original Play signing certificate; the config server expects this hash. */
    const val PLAY_CERT_SHA256 = "777EAC47EE6356F1E13EB1D4E57BFD982E14C7442E77515D2AA43244DCBD0638"

    val COMPATIBILITY_VPN_GATE = Compatibility(
        name = "VPN Gate",
        packageName = "com.giamping.sevpn",
        // Source is an APKM/XAPK bundle; Morphe merges the splits first.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2196F3,
        targets = SUPPORTED_VERSIONS.map { AppTarget(version = it) },
    )
}
