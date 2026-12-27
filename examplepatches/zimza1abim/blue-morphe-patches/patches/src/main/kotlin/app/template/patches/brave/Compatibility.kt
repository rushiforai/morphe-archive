package app.template.patches.brave

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val BRAVE_PACKAGE_NAME = "com.brave.browser"

/**
 * Stable Brave releases whose APK passed the compat check (scripts/compat).
 * .github/workflows/compat-check.yml appends new versions through a pull request.
 */
internal val BRAVE_VERSIONS = listOf(
    "1.101.62",
    "1.101.63",
    "1.102.72",
)

internal fun braveCompatibility() = Compatibility(
    name = "Brave Browser",
    packageName = BRAVE_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    targets = BRAVE_VERSIONS.map { AppTarget(version = it) },
)

/** The supported releases that are [first] or newer. */
internal fun braveVersionsFrom(first: String): List<String> {
    fun parts(version: String) = version.split('.').map(String::toInt)
    val minimum = parts(first)
    return BRAVE_VERSIONS.filter { version ->
        val candidate = parts(version)
        val difference = candidate.indices.firstOrNull { candidate[it] != minimum.getOrElse(it) { 0 } }
        difference == null || candidate[difference] > minimum.getOrElse(difference) { 0 }
    }
}
