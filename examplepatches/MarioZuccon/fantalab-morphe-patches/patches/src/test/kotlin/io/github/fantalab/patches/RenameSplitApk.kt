/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches

import com.reandroid.apk.ApkModule
import java.io.File

/**
 * Renames the package of a split APK with ARSCLib. Splits have no `versionName`, which the
 * patcher needs to read package metadata, so the binary manifest is edited directly; only the
 * `package` attribute has to match the renamed base.
 *
 * Usage: `RenameSplitApkKt <split-apk> <output-apk> <new-package-name>`
 */
fun main(arguments: Array<String>) {
    require(arguments.size == 3) { "Usage: RenameSplitApkKt <split-apk> <output-apk> <new-package-name>" }

    val input = File(arguments[0]).canonicalFile
    require(input.isFile) { "Split APK does not exist: $input" }

    val output = File(arguments[1]).canonicalFile
    output.parentFile?.mkdirs()
    val newPackageName = arguments[2]

    ApkModule.loadApkFile(input).use { module ->
        val oldPackageName = module.packageName ?: error("$input has no package name")
        // Renames the manifest and the resource table package, so the split's resources stay
        // resolvable by the renamed base (Firebase reads its options through the table package).
        module.setPackageName(newPackageName)
        module.refreshManifest()
        println("${input.name}: $oldPackageName -> ${module.packageName}")
        module.writeApk(output)
    }

    println("Renamed split written to $output")
}
