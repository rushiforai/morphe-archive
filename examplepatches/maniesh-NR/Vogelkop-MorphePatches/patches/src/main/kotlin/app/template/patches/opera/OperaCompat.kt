package app.template.patches.opera

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Compatibility targets for the Opera browser family.
 *
 * One [Compatibility] is declared per distribution file type:
 *
 *  - `APKM`: Google Play split bundles of Opera / Opera Beta / Opera GX. Play
 *    builds download the Chromium core at first run; all patched code (ad
 *    blocker list loading, suggested sites, ad module wiring) lives in
 *    `base.apk`, so patching the base (or a merged universal APK) works.
 *  - `APK`: the single full "generic" APK from get.opera.com
 *    (`Opera_103_3_5234_91185_Generic_Opera_arm8_LZMA.apk`) — the recommended
 *    input for Opera stable.
 *
 * Opera GX 3.x is a standalone WebView-based app, not a Chromium build, and has
 * its own ad-blocker configuration (see `gx/GxRemoveSponsoredTilesPatch.kt`).
 *
 * Direct-download snapshot targets are kept separate from Play split targets.
 * Experimental targets indicate static reconnaissance only, not patch-apply
 * success or device validation. Do not promote them without both.
 */
private val OPERA_TARGETS = listOf(
    // Version confirmed working (recon + string verification in evidence/ANALYSIS.md).
    AppTarget(version = "103.3.5234.91185"),
    // Future versions: string fingerprints are expected to survive, but untested.
    AppTarget(version = null, isExperimental = true),
)

private val OPERA_DIRECT_TARGETS = listOf(
    AppTarget(version = "103.3.5234.91185"),
    // Official arm64 APK, build 1910508408; static reconnaissance only.
    AppTarget(version = "105.1.5290.92006", isExperimental = true),
    AppTarget(version = null, isExperimental = true),
)

private val OPERA_BETA_TARGETS = listOf(
    AppTarget(version = "104.0.5262.91143"),
    // User-provided APKM. The pangle_ads split also declares AD_ID.
    AppTarget(version = "105.1.5290.91889", isExperimental = true),
    AppTarget(version = null, isExperimental = true),
)

private val OPERA_GX_TARGETS = listOf(
    AppTarget(version = "3.3.18"),
    AppTarget(version = null, isExperimental = true),
)

/** Opera Browser — Play split bundle (.apkm on APKMirror). */
val OPERA_COMPATIBILITY = Compatibility(
    name = "Opera Browser",
    packageName = "com.opera.browser",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFF1B36,
    targets = OPERA_TARGETS,
)

/** Opera Browser — direct-download full APK from get.opera.com. */
val OPERA_DIRECT_COMPATIBILITY = Compatibility(
    name = "Opera Browser",
    packageName = "com.opera.browser",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF1B36,
    targets = OPERA_DIRECT_TARGETS,
)

/** Opera Browser Beta — Play split bundle (.apkm on APKMirror). */
val OPERA_BETA_COMPATIBILITY = Compatibility(
    name = "Opera Browser Beta",
    packageName = "com.opera.browser.beta",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xC15746,
    targets = OPERA_BETA_TARGETS,
)

/** Opera GX — Play split bundle (.apkm on APKMirror). */
val OPERA_GX_COMPATIBILITY = Compatibility(
    name = "Opera GX",
    packageName = "com.opera.gx",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xF81C4C,
    targets = OPERA_GX_TARGETS,
)

/** Opera GX — official standalone APK, statically inspected only. */
val OPERA_GX_DIRECT_COMPATIBILITY = Compatibility(
    name = "Opera GX",
    packageName = "com.opera.gx",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xF81C4C,
    targets = listOf(AppTarget(version = "3.3.19", isExperimental = true)),
)

/** Mini settings are pinned to the measured 99.8 layout. */
val OPERA_MINI_DIRECT_COMPATIBILITY = Compatibility(
    name = "Opera Mini",
    packageName = "com.opera.mini.native",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF1B36,
    targets = listOf(AppTarget(version = "99.8.2254.3041", isExperimental = true)),
)

// These optional changes depend on the exact class layouts or asset catalogs
// measured on the 105.1 snapshot. Do not inherit the generic wildcard.
internal val SNAPSHOT_STABLE = Compatibility(
    name = "Opera Browser",
    packageName = "com.opera.browser",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF1B36,
    targets = listOf(AppTarget(version = "105.1.5290.92006", isExperimental = true)),
)

internal val SNAPSHOT_BETA = Compatibility(
    name = "Opera Browser Beta",
    packageName = "com.opera.browser.beta",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xC15746,
    targets = listOf(AppTarget(version = "105.1.5290.91889", isExperimental = true)),
)

// Stable and Beta 105.1 have three boot failure calls. The patch expects two.
// Keep all distributions on explicit previously measured versions.
internal val BOOT_STABLE_APK = Compatibility(
    name = "Opera Browser",
    packageName = "com.opera.browser",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF1B36,
    targets = listOf(AppTarget(version = "103.3.5234.91185")),
)

internal val BOOT_STABLE_APKM = Compatibility(
    name = "Opera Browser",
    packageName = "com.opera.browser",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFF1B36,
    targets = listOf(AppTarget(version = "103.3.5234.91185")),
)

internal val BOOT_BETA_APKM = Compatibility(
    name = "Opera Browser Beta",
    packageName = "com.opera.browser.beta",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xC15746,
    targets = listOf(AppTarget(version = "104.0.5262.91143")),
)

// Only these two Mini patches passed application on both snapshots.
internal val MINI_PERMISSIONS_AND_MEASUREMENT = Compatibility(
    name = "Opera Mini",
    packageName = "com.opera.mini.native",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF1B36,
    targets = listOf(
        AppTarget(version = "99.8.2254.3041", isExperimental = true),
        AppTarget(version = "99.9.2254.3456", isExperimental = true),
    ),
)
