package app.template.patches.joplin

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Joplin releases whose APK passed the compat check (scripts/compat) with the font patch.
 * .github/workflows/compat-check.yml appends new versions through a pull request.
 * The theme and highlight patches follow their prebuilt adapters instead.
 */
internal val JOPLIN_VERSIONS = listOf(
    "3.7.12",
    "3.7.15",
    "3.7.16",
)

internal fun joplinCompatibility(versions: List<String> = JOPLIN_VERSIONS) = Compatibility(
    name = "Joplin",
    packageName = "net.cozic.joplin",
    apkFileType = ApkFileType.APK,
    targets = versions.map { AppTarget(version = it) },
)
