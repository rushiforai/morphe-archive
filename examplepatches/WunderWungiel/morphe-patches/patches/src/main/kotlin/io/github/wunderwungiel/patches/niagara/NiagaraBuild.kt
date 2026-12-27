package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch

/** The package of the extension code that the patches call. */
internal const val RUNTIME_PACKAGE = "Lio/github/wunderwungiel/patches/niagara/runtime"

/** Stops before any edit unless the app is the analyzed build, also when Desktop is told to ignore the version. */
internal val analyzedBuildCheck = patch {
    execute { NiagaraBuild.validate(packageMetadata) }
}

internal object NiagaraBuild {
    const val packageName = "bitpit.launcher"
    const val version = "1.16.42"
    const val versionCode = 1649

    val compatibility = Compatibility(
        packageName = packageName,
        name = "Niagara Launcher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x02193A,
        signatures = setOf("ccb918002c40334b416899258de4f730a36c5d38821b3cb6fcb8c15a4b8198ed"),
        targets = listOf(AppTarget(
            version = version,
            // One universal APK. The patches never touch native libraries, so every ABI shares the same edits.
            versionCode = versionCode,
            minSdk = 26,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) = validate(metadata.packageName, metadata.versionName, metadata.versionCode)

    fun validate(packageName: String, versionName: String, versionCode: String) {
        if (packageName != NiagaraBuild.packageName || versionName != version ||
            versionCode != NiagaraBuild.versionCode.toString()) {
            throw PatchException("Only the analyzed Niagara Launcher $version (${NiagaraBuild.versionCode}) build is accepted.")
        }
    }
}
