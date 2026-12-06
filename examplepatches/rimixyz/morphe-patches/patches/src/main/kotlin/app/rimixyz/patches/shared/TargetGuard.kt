package app.rimixyz.patches.shared

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.packageMetadata

/**
 * Verifies that the APK being patched matches the package name, version name, and (when declared)
 * version code from [compatibility].
 *
 * Morphe's `compatibleWith(...)` already restricts package, version, versionCode, and signing
 * certificate; repeating this check at the start of `execute` prevents silently generating a
 * broken APK if a patch is forced onto an unexpected build.
 */
internal fun verifyTarget(compatibility: Compatibility) {
    val metadata = packageMetadata
    verifyTargetMetadata(
        compatibility = compatibility,
        packageName = metadata.packageName,
        versionName = metadata.versionName,
        versionCode = metadata.versionCode,
    )
}

internal fun verifyTargetMetadata(
    compatibility: Compatibility,
    packageName: String,
    versionName: String,
    versionCode: String,
) {
    val expectedPackage = requireNotNull(compatibility.packageName) {
        "Compatibility '${compatibility.name}' must declare a packageName."
    }

    val matchesPackage = packageName == expectedPackage
    val matchesTarget = compatibility.targets.isEmpty() || compatibility.targets.any { target ->
        val versionMatches = target.version == null || versionName == target.version
        val allowedCodes = target.versionCodes?.values?.map(Int::toString)?.toSet()
        val versionCodeMatches = allowedCodes.isNullOrEmpty() || versionCode in allowedCodes
        versionMatches && versionCodeMatches
    }

    check(matchesPackage && matchesTarget) {
        val label = compatibility.name ?: expectedPackage
        val expectedTargets = compatibility.targets.joinToString(", ") { target ->
            val codes = target.versionCodes?.values?.distinct()?.joinToString("/")
            buildString {
                append(target.version ?: "*")
                if (!codes.isNullOrEmpty()) {
                    append(" versionCode=")
                    append(codes)
                }
            }
        }
        "$label: alvo inesperado " +
            "($packageName $versionName versionCode=$versionCode); " +
            "esperado $expectedPackage $expectedTargets"
    }
}
