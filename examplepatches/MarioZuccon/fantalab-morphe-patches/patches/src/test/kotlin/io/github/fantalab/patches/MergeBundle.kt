/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches

import app.morphe.patcher.apk.ApkMerger
import java.io.File

/**
 * Joins the APKs of a split bundle into one file with `ApkMerger`. The result keeps native
 * libraries and all resource configurations, and declares no required splits, so it installs
 * alone.
 *
 * Usage: `MergeBundleKt <bundle-directory|bundle-zip> <merged-apk>`
 */
fun main(arguments: Array<String>) {
    require(arguments.size == 2) { "Usage: MergeBundleKt <bundle-directory|bundle-zip> <merged-apk>" }

    val input = File(arguments[0]).canonicalFile
    require(input.exists()) { "Bundle does not exist: $input" }

    val output = File(arguments[1]).canonicalFile
    output.parentFile?.mkdirs()

    ApkMerger().merge(input, output)

    println("Merged bundle written to $output")
}
