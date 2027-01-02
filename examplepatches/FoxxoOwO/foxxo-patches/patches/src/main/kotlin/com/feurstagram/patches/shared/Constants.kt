package com.feurstagram.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** Root descriptor of the compiled extension classes. */
    const val EXTENSION_PACKAGE = "Lcom/feurstagram/extension"

    /** Path to the compiled extension bundle, shared by every patch. */
    const val EXTENSION = "extensions/extension.mpe"

    /** Instagram build the patch set is developed and verified against. */
    const val INSTAGRAM_VERSION = "458.0.0.58.163"

    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = "com.instagram.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFC483C,
        // INSTAGRAM_VERSION is the exact build the patches were tested on; the
        // version = null target keeps them applying across future Instagram updates.
        targets = listOf(
            AppTarget(version = INSTAGRAM_VERSION),
            AppTarget(version = null),
        ),
    )

    /** Ascent build the premium patch is developed and verified against. */
    const val ASCENT_VERSION = "5.0.2"

    /**
     * Ascent obfuscates its classes, so the patch matches the names of ASCENT_VERSION only:
     * a new app release renames them and the patch has to be re-verified before it is extended
     * to further targets.
     */
    val COMPATIBILITY_ASCENT = Compatibility(
        name = "Ascent",
        packageName = "com.ascent",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B1B1F,
        targets = listOf(
            AppTarget(version = ASCENT_VERSION),
        ),
    )

    /** Vampire Survivors build the DLC patch is developed and verified against. */
    const val VAMPIRESURVIVORS_VERSION = "1.17.129"

    /**
     * The DLC patch rewrites absolute offsets in the native `libil2cpp.so`, so it is pinned to
     * VAMPIRESURVIVORS_VERSION. The game ships as an app bundle, hence APKM.
     *
     * `minSdk = 32` (Android 12L) selects the Android 12L+ APKMirror variant: the same release is
     * also published as an Android 7.1+ (API 25) bundle with the same version code, and only the
     * 12L+ build was verified against. Declaring the API level also means Morphe Manager offers
     * the patch only on devices that can install that variant.
     */
    val COMPATIBILITY_VAMPIRESURVIVORS = Compatibility(
        name = "Vampire Survivors",
        packageName = "com.poncle.vampiresurvivors",
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = VAMPIRESURVIVORS_VERSION, minSdk = 32),
        ),
    )

    /** Expert RAW build the 200 MP patch is developed and verified against. */
    const val GALAXYRAW_VERSION = "6.0.02.8"

    /**
     * Expert RAW obfuscates its classes, so the patch matches the names of GALAXYRAW_VERSION
     * only and has to be re-verified for every new release.
     */
    val COMPATIBILITY_GALAXYRAW = Compatibility(
        name = "Expert RAW",
        packageName = "com.samsung.android.app.galaxyraw",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = GALAXYRAW_VERSION),
        ),
    )

    /**
     * Version-agnostic companion for the meta patches (Clone, Debug bridge): they
     * only rename the package / expose the settings store, so they must stay
     * usable on any Instagram build instead of being tied to [INSTAGRAM_VERSION].
     */
    val COMPATIBILITY_INSTAGRAM_ANY = Compatibility(
        name = "Instagram",
        packageName = "com.instagram.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFC483C,
        targets = listOf(
            AppTarget(version = null),
        ),
    )
}
