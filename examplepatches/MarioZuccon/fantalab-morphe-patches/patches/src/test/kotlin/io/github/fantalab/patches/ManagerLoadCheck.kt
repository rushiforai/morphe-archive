/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchBundleManifest
import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File

/** The apps the bundle patches, and the versions it names for each. */
private val PACKAGE_VERSIONS = mapOf(
    "com.fantalab.app" to "2.11.6",
)

/** The patches the bundle has to enumerate, by name. */
private val EXPECTED_PATCHES = setOf(
    "Block promotional popups",
    "Change package name",
    "Clean home screen",
    "Disable analytics",
    "Disable CodePush (use embedded bundle)",
    "Hide Manager button",
    "Unlock premium",
)

/**
 * Loads the built .mpp through Morphe Patcher's Jar loader, the path Morphe Manager uses to
 * enumerate a source. `DexClassLoader` does not exist on the desktop JVM; Patcher 2.7.0 reads
 * class names from the same entries before opening the DEX, so discovery matches.
 *
 * Usage: `ManagerLoadCheckKt <patches.mpp>`
 */
fun main(arguments: Array<String>) {
    require(arguments.size == 1) { "Usage: ManagerLoadCheckKt <patches.mpp>" }
    val bundle = File(arguments[0]).canonicalFile
    require(bundle.isFile) { "Patches file does not exist: $bundle" }

    val manifest = PatchBundleManifest.of(bundle)
        ?: error("The bundle has no readable manifest")
    println("bundle: ${bundle.name}")
    println("  name: ${manifest.name}")
    println("  version: ${manifest.version}")
    println("  patcher: ${manifest.patcherVersion}")
    check(manifest.name == "FantaLab Morphe patches") {
        "Unexpected bundle name: ${manifest.name}"
    }
    // Morphe Manager 2.9.0 ships Morphe Patcher 2.7.0. A bundle requiring anything newer is
    // listed without patches and cannot be applied.
    check(manifest.requiresNewerPatcher("2.7.0").not()) {
        "The bundle requires patcher ${manifest.patcherVersion}, newer than Manager 2.9.0's 2.7.0"
    }

    val byFile = try {
        loadPatchesFromJar(setOf(bundle)).byPatchesFile
    } catch (t: Throwable) {
        throw IllegalStateException("Patch bundle is corrupted or incomplete", t)
    }
    val patches = byFile.entries.singleOrNull()?.value
        ?: error("Unexpected patch bundle load result: ${byFile.keys}")

    println("  patches (${patches.size}):")
    patches.sortedBy { it.name }.forEach { patch ->
        println("    ${patch.name}")
    }
    check(patches.mapNotNullTo(mutableSetOf()) { it.name } == EXPECTED_PATCHES) {
        "Expected $EXPECTED_PATCHES, found ${patches.map { it.name }}"
    }

    val listedApps = patches
        .flatMap { it.compatibility.orEmpty() }
        .mapNotNullTo(mutableSetOf()) { it.packageName }
    check(listedApps == PACKAGE_VERSIONS.keys) {
        "Expected the bundle to list only ${PACKAGE_VERSIONS.keys}, found $listedApps"
    }

    patches.forEach { patch ->
        val compatibilities = patch.compatibility.orEmpty()
        check(compatibilities.isNotEmpty()) { "\"${patch.name}\" declares no compatibility" }
        compatibilities.forEach { compatibility ->
            val packageName = compatibility.packageName
            val version = PACKAGE_VERSIONS[packageName]
            check(version != null) {
                "\"${patch.name}\" targets unexpected package $packageName"
            }
            val targets = compatibility.targets.mapNotNull { it.version }
            check(version in targets) {
                "\"${patch.name}\" does not target $packageName $version, only $targets"
            }
        }
    }

    println("  lists: $PACKAGE_VERSIONS for all ${patches.size} patches")
    println("OK")
}
