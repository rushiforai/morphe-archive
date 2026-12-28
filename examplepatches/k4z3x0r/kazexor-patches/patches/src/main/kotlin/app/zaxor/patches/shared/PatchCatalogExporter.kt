/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/shared/PatchCatalogExporter.kt
// Kotlin / KazeXor JSON catalog exporter for Morphe-compatible patches-list.json

package app.zaxor.patches.shared

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import java.io.File
import java.util.jar.JarFile

private const val GENERATED_NOTE =
    "Do NOT manually edit this file. This file is automatically updated when " +
        "semantic release (release.yml) runs. Manually editing this file can break " +
        "your releases and break third party tools that use this file."

fun main(args: Array<String>) {
    require(args.size == 1 || (args.size == 4 && args[1] == "--exclude-packages")) {
        "Usage: PatchCatalogExporter <bundle.mpp|jar> [--exclude-packages id,id <output.json>]"
    }
    val excluded = args.getOrNull(2)?.split(',')?.map { it.trim() }?.toSet().orEmpty()
    require(excluded.all { '.' in it }) { "Expected package IDs" }
    val catalog = File("../patches-list.json")
    val destination = args.getOrNull(3)?.let { File(it) } ?: catalog
    require(excluded.isEmpty() || destination.canonicalFile != catalog.canonicalFile) {
        "A filtered export must use a separate output file"
    }
    val bundleFile = File(args[0])
    val bundleVersion = JarFile(bundleFile).use { jar ->
        jar.manifest?.mainAttributes?.getValue("Version")
    } ?: error("Manifest Version attribute missing in $bundleFile")

    val loadedPatches = loadPatchesFromJar(setOf(bundleFile))
    exportCatalogJson(bundleVersion, loadedPatches, destination, excluded)
}

@Suppress("DEPRECATION")
private fun exportCatalogJson(version: String, patches: Set<Patch>, destination: File, excluded: Set<String>) {
    val gson = GsonBuilder()
        .serializeNulls()
        .disableHtmlEscaping()
        .setPrettyPrinting()
        .create()

    // Verify the bundle against the same pinned Booking target used by the patch declarations.
    if ("com.booking" !in excluded) {
        val booking = patches.filter { patch -> patch.compatibility.orEmpty().any { it.packageName == "com.booking" } }
        require(booking.size == 9 && booking.map { it.name }.distinct().size == booking.size) {
            "Expected nine distinct Booking patches, found ${booking.size}"
        }
        booking.forEach { patch ->
            val compat = requireNotNull(patch.compatibility).single()
            val target = compat.targets.single()
            require(compat.apkFileType?.name == "APKS" && target.version == "71.8.1" && target.minSdk == 32 &&
                target.versionCodes?.mapKeys { it.key.name } == mapOf("ARM64_V8A" to 32257) &&
                patch.default == (patch.name != "Booking Isolated Travel Profile")) { "Invalid Booking target: ${patch.name}" }
        }
    }
    val patchesArray = JsonArray()
    patches.sortedBy { it.name.orEmpty() }.forEach { patch ->
        val entry = JsonObject()
        entry.addProperty("name", requireNotNull(patch.name) { "Patch missing required name" })
        entry.addNullableString("description", patch.description)
        entry.addProperty("default", patch.default)
        entry.addNullableString("category", patch.category)

        val compatList = patch.compatibility?.filterNot { it.packageName in excluded }
        if (compatList != null && compatList.isEmpty() && !patch.compatibility.isNullOrEmpty()) return@forEach
        if (compatList == null) {
            entry.add("compatiblePackages", JsonNull.INSTANCE)
        } else {
            val pkgsArray = JsonArray()
            compatList.forEach { compat ->
                val pkgObj = JsonObject()
                pkgObj.addProperty("packageName", requireNotNull(compat.packageName))
                pkgObj.addNullableString("name", compat.name)
                pkgObj.addNullableString("description", compat.description)
                pkgObj.addNullableString("apkFileType", compat.apkFileType?.name)
                pkgObj.addNullableString("appIconColor", compat.appIconColor?.let { "#%06X".format(it) })
                pkgObj.add("signatures", gson.toJsonTree(compat.signatures))
                pkgObj.addNullableString("formFactor", compat.formFactor?.name)

                val targetsArray = JsonArray()
                compat.targets.forEach { target ->
                    val tgtObj = JsonObject()
                    tgtObj.addNullableString("version", target.version)
                    tgtObj.add(
                        "versionCodes",
                        gson.toJsonTree(target.versionCodes?.mapKeys { it.key.name }),
                    )
                    tgtObj.addProperty("isExperimental", target.isExperimental)
                    tgtObj.add("minSdk", gson.toJsonTree(target.minSdk))
                    tgtObj.addNullableString("description", target.description)
                    targetsArray.add(tgtObj)
                }
                pkgObj.add("targets", targetsArray)
                pkgsArray.add(pkgObj)
            }
            entry.add("compatiblePackages", pkgsArray)
        }

        val optionsArray = JsonArray()
        patch.options.values.forEach { opt ->
            val optObj = JsonObject()
            optObj.addProperty("key", opt.key)
            optObj.addNullableString("title", opt.title)
            optObj.addNullableString("description", opt.description)
            optObj.addProperty("required", opt.required)
            optObj.addProperty("type", opt.type.toString())
            optObj.add("default", gson.toJsonTree(opt.default))
            optObj.add("values", gson.toJsonTree(opt.values))
            optionsArray.add(optObj)
        }
        entry.add("options", optionsArray)
        patchesArray.add(entry)
    }

    val root = JsonObject()
    root.addProperty("NOTE", GENERATED_NOTE)
    root.addProperty("version", version)
    root.add("patches", patchesArray)

    require(patchesArray.size() > 0) { "Empty catalog scope" }
    destination.parentFile?.mkdirs()
    destination.writeText(gson.toJson(root), Charsets.UTF_8)
}

private fun JsonObject.addNullableString(key: String, value: String?) {
    if (value == null) add(key, JsonNull.INSTANCE) else addProperty(key, value)
}
