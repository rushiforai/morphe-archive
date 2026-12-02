/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches

import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.io.File
import java.util.zip.ZipFile

private const val PATCH_TYPE = "Lapp/morphe/patcher/patch/Patch;"

/**
 * Checks a built patches file by reading its manifest, signature comment, DEX classes and patch
 * fields. `DexClassLoader` is unavailable on the desktop JVM, so the bundle is inspected rather
 * than loaded.
 *
 * Usage: `InspectBundleKt <patches.mpp>`
 */
fun main(arguments: Array<String>) {
    require(arguments.size == 1) { "Usage: InspectBundleKt <patches.mpp>" }

    val bundle = File(arguments[0]).canonicalFile
    require(bundle.isFile) { "Patches file does not exist: $bundle" }

    ZipFile(bundle).use { zip ->
        val manifest = zip.getEntry("META-INF/MANIFEST.MF")
            ?: error("The bundle has no manifest")
        val manifestText = zip.getInputStream(manifest).bufferedReader().readText()

        println("Bundle: ${bundle.name}")
        manifestText.lineSequence()
            .filter { it.isNotBlank() }
            .forEach { line ->
                if (line.startsWith("Name:") || line.startsWith("Version:") ||
                    line.startsWith("Patcher-Version:") || line.startsWith("License:")
                ) {
                    println("  $line")
                }
            }

        val comment = zip.comment?.trim().orEmpty()
        check(comment.startsWith("MorpheSig1 ")) {
            "The bundle is not signed with a Morphe signing key"
        }
        println("  signature: MorpheSig1 (${comment.substringAfter(' ').substringBefore(' ').length} byte public key)")

        val dexEntry = zip.getEntry("classes.dex") ?: error("The bundle has no classes.dex")
        val dex = zip.getInputStream(dexEntry).use { stream ->
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), stream.buffered())
        }

        val classes = dex.classes.associateBy { it.type }
        val patchClasses = classes.filterKeys { it.startsWith("Lio/github/fantalab/patches/") }
        check(patchClasses.isNotEmpty()) { "The bundle has no patch classes" }

        println("  patch classes:")
        patchClasses.forEach { (type, classDef) ->
            val patchFields = classDef.fields.filter { it.type == PATCH_TYPE }
            println("    $type" + if (patchFields.isEmpty()) "" else " -> ${patchFields.joinToString { it.name }}")
        }

        val patchFieldCount = patchClasses.values.sumOf { classDef ->
            classDef.fields.count { it.type == PATCH_TYPE }
        }
        check(patchFieldCount >= 4) {
            "Expected at least 4 patches in the bundle, found $patchFieldCount"
        }
        println("  patches in bundle: $patchFieldCount")
    }
}
