package app.template.patches.brave

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val BRAVE_PACKAGE_NAME = "com.brave.browser"
internal const val BRAVE_NIGHTLY_PACKAGE_NAME = "com.brave.browser_nightly"

/**
 * Stable Brave releases whose APK passed the compat check (scripts/compat).
 * .github/workflows/compat-check.yml appends new versions through a pull request.
 */
internal val BRAVE_VERSIONS = listOf(
    "1.100.59",
    "1.101.62",
    "1.101.63",
)

internal fun braveCompatibility() = Compatibility(
    name = "Brave Browser",
    packageName = BRAVE_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    targets = BRAVE_VERSIONS.map { AppTarget(version = it) },
)

internal fun braveNightlyCompatibility() = Compatibility(
    name = "Brave Nightly",
    packageName = BRAVE_NIGHTLY_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    // Nightly ships several builds a day, so no version is pinned. The native font engine
    // validates its hook at runtime, and compat-check tests the newest Nightly on Saturdays.
    targets = listOf(AppTarget(version = null)),
)
