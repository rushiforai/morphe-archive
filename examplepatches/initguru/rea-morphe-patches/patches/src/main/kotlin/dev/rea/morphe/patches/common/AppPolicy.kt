package dev.rea.morphe.patches.common

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.compareVersions

/**
 * Builds Morphe Manager compatibility metadata for the bundle's declared spec mode.
 *
 * Pinned specs advertise their exact known versions. Portable specs advertise one version-less
 * target so Manager can offer them for untested versions, with the tested versions listed as a
 * recommendation in the description.
 *
 * Manager metadata controls discoverability only; write authorization is decided by [SpecRegistry]
 * selection and signer trust at runtime.
 */
internal fun compatibilityTargets(mode: SpecMode, knownVersions: Set<String>): List<AppTarget> {
    require(knownVersions.isNotEmpty() && knownVersions.none { it.isBlank() }) {
        "knownVersions must contain at least one non-blank version"
    }
    val orderedVersions = knownVersions.sortedWith { left, right -> compareVersions(left, right) }
    return when (mode) {
        SpecMode.PINNED -> orderedVersions.map { AppTarget(version = it) }
        SpecMode.PORTABLE -> listOf(
            AppTarget(
                version = null,
                description = "Tested versions: " + orderedVersions.joinToString(", "),
            ),
        )
    }
}
