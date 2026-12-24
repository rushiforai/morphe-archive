package app.template.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object Constants {
    /*
     * Nagarik App (Government of Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.yajtech.nagarikapp.
     *
     * The APK declares minSdkVersion 32 and targetSdkVersion 36 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     */
    val COMPATIBILITY_NAGARIK_APP = Compatibility(
        name = "Nagarik App",
        packageName = "com.yajtech.nagarikapp",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "2.0.112", minSdk = 32),
        ),
    )

    /*
     * Khalti digital wallet (IME Khalti Limited, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.khalti.
     *
     * The APK declares minSdkVersion 32 and targetSdkVersion 36 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK split set (base + arm64-v8a + locales + mdpi).
     */
    val COMPATIBILITY_KHALTI = Compatibility(
        name = "Khalti",
        packageName = "com.khalti",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "3.48.01", minSdk = 32),
        ),
    )

    /*
     * eSewa digital wallet (eSewa Limited, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.f1soft.esewa.
     *
     * The APK declares minSdkVersion 29 and targetSdkVersion 36 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK split set (base + ABI + density + dynamic feature).
     */
    val COMPATIBILITY_ESEWA = Compatibility(
        name = "eSewa",
        packageName = "com.f1soft.esewa",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "4.9.1.5", minSdk = 29),
        ),
    )

    /*
     * Hamro Patro (Hamro Patro Inc., Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.hamropatro.
     *
     * The APK declares minSdkVersion 24 and targetSdkVersion 35 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK split set (base + ABI + density).
     */
    val COMPATIBILITY_HAMRO_PATRO = Compatibility(
        name = "Hamro Patro",
        packageName = "com.hamropatro",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "10.7.34", minSdk = 24),
        ),
    )
}
