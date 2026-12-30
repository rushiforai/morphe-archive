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

    /*
     * MeroShare (CDSC / Mero Share, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.meroshare.app.
     *
     * The APK declares minSdkVersion 21 and targetSdkVersion 35 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK bundle (base + config splits).
     */
    val COMPATIBILITY_MEROSHARE = Compatibility(
        name = "MeroShare",
        packageName = "com.meroshare.app",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "2.0.5", minSdk = 21),
        ),
    )

    /*
     * IME Pay digital wallet (IME Pay / Swift Technology, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.swifttechnology.imepay.
     *
     * The APK declares minSdkVersion 21 and targetSdkVersion 34 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as a standalone multi-ABI APK.
     */
    val COMPATIBILITY_IME_PAY = Compatibility(
        name = "IME Pay",
        packageName = "com.swifttechnology.imepay",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "3.3.4", minSdk = 21),
        ),
    )

    /*
     * Hamro Nepali Keyboard (Hamro Patro Inc., Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.hamrokeyboard.
     *
     * The APK declares minSdkVersion 21 and targetSdkVersion 35 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as a standalone multi-ABI APK.
     */
    val COMPATIBILITY_HAMRO_NEPALI_KEYBOARD = Compatibility(
        name = "Hamro Nepali Keyboard",
        packageName = "com.hamrokeyboard",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "5.4.4", minSdk = 21),
        ),
    )

    /*
     * Ncell App (Ncell / mventus, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.mventus.ncell.activity.
     *
     * The APK declares minSdkVersion 24 and targetSdkVersion 36 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK split set (base + arm64-v8a + locales + hdpi).
     */
    val COMPATIBILITY_NCELL_APP = Compatibility(
        name = "Ncell App",
        packageName = "com.mventus.ncell.activity",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "8.4.0.0", minSdk = 24),
        ),
    )

    /*
     * Nepal Telecom (Nepal Telecom / shirantech, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: shirantech.android.nepaltelecom.
     *
     * The APK declares minSdkVersion 24 and targetSdkVersion 36 (recon.md).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK split set (base + arm64-v8a + locales + hdpi).
     */
    val COMPATIBILITY_NEPAL_TELECOM = Compatibility(
        name = "Nepal Telecom",
        packageName = "shirantech.android.nepaltelecom",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "4.0.50", minSdk = 24),
        ),
    )

    /*
     * myWorldLink (WorldLink Communications, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: np.com.worldlink.worldlinkapp.
     *
     * The APK declares minSdkVersion 28 and targetSdkVersion 36 (apktool.yml,
     * base manifest). AppTarget only carries minSdk; targetSdk is kept in recon.
     * Distributed as an XAPK split set (base + arm64-v8a/armeabi-v7a + dpi/locales).
     */
    val COMPATIBILITY_MYWORLDLINK = Compatibility(
        name = "myWorldLink",
        packageName = "np.com.worldlink.worldlinkapp",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "6.1.5", minSdk = 28),
        ),
    )

    /*
     * Hamrobazar (hamrobazar.com, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.hamrobazar.android.
     *
     * The APK declares minSdkVersion 29 and targetSdkVersion 37 (apktool.yml,
     * base manifest). AppTarget only carries minSdk; targetSdk is kept in recon.
     * Distributed as an XAPK split set (base + locales + density + armeabi_v7a).
     */
    val COMPATIBILITY_HAMROBAZAR = Compatibility(
        name = "Hamrobazar",
        packageName = "com.hamrobazar.android",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "5.0.14", minSdk = 29),
        ),
    )



    /*
     * QFX Cinemas (QFX Cinemas / Exolutus, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.exolutus.qfxcinemas.
     *
     * The APK declares minSdkVersion 24 and targetSdkVersion 36 (recon.json,
     * XAPK manifest). AppTarget only carries minSdk; targetSdk is kept in recon.
     * Distributed as an XAPK split set (base + armeabi-v7a + locales + mdpi).
     */
    val COMPATIBILITY_QFX_CINEMAS = Compatibility(
        name = "QFX Cinemas",
        packageName = "com.exolutus.qfxcinemas",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "3.5.41", minSdk = 24),
        ),
    )


    /*
     * Foodmandu (Foodmandu Pvt. Ltd., Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.app.foodmandu (assumed same as package; not separately verified).
     *
     * The APK declares minSdkVersion 28 and targetSdkVersion 36 (apktool.yml,
     * AndroidManifest.xml). AppTarget only carries minSdk; targetSdk is kept in recon.
     * Distributed as a standalone multi-ABI APK.
     */
    val COMPATIBILITY_FOODMANDU = Compatibility(
        name = "Foodmandu",
        packageName = "com.app.foodmandu",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "5.4.2", minSdk = 28),
        ),
    )

    /*
     * Mobile Legends: Bang Bang (Moonton, global).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.mobile.legends.
     *
     * The APK declares minSdkVersion 21 and targetSdkVersion 36 (XAPK manifest.json).
     * AppTarget only carries minSdk; targetSdk is kept in the recon notes.
     * Distributed as an XAPK split set (base + arm64-v8a + PlayAssetPack).
     *
     * Marked experimental (pre-release) so the community can test the patch set on
     * a wide range of devices before it is promoted to a stable target.
     */
    val COMPATIBILITY_MOBILE_LEGENDS = Compatibility(
        name = "Mobile Legends: Bang Bang",
        packageName = "com.mobile.legends",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "2.2.38.12583", isExperimental = true, minSdk = 21),
        ),
    )

    /*
     * Vianet (Vianet Communications, Nepal).
     *
     * packageName is the APK manifest package. The Google Play listing uses the
     * same ID: com.app.vianet.
     *
     * The APK declares versionName 3.2.3 (versionCode 214), minSdkVersion 23 and
     * targetSdkVersion 37 (recon.json). AppTarget only carries minSdk; targetSdk
     * is kept in the recon notes.
     * Distributed as an XAPK split set (base + arm64_v8a + en + hdpi + zh).
     */
    val COMPATIBILITY_VIANET = Compatibility(
        name = "Vianet",
        packageName = "com.app.vianet",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "3.2.3", minSdk = 23),
        ),
    )
}
