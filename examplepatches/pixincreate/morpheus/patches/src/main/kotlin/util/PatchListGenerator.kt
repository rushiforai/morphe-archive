/*
 * Ather Morphe patches.
 * Copyright 2026 pixincreate.
 * SPDX-License-Identifier: Apache-2.0
 */

package util

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import java.io.File
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.KVariance

private const val NOTE =
    "Do NOT manually edit this file. This file is automatically updated when the release " +
        "workflow runs. Manually editing this file can break your releases and break third " +
        "party tools that use this file."

fun main(args: Array<String>) {
    val version = args.firstOrNull() ?: error("Usage: PatchListGenerator <version>")
    val bundle = findBundle(version)
    val patches = loadPatchesFromJar(setOf(bundle))

    writePatchList(version, patches)
    println("Wrote patches-list.json for $version with ${patches.size} patches from ${bundle.name}")
}

private fun findBundle(version: String): File {
    val bundle = File("build/libs/patches-$version.mpp")
    check(bundle.isFile) {
        "${bundle.path} does not exist. Run :patches:build before :patches:generatePatchesList."
    }
    return bundle
}

private fun writePatchList(version: String, patches: Set<Patch>) {
    val gson = GsonBuilder()
        .serializeNulls()
        .disableHtmlEscaping()
        .setPrettyPrinting()
        .create()

    val entries = patches
        .sortedBy { it.name }
        .map { patch ->
            JsonPatch(
                name = patch.name,
                description = patch.description,
                default = patch.default,
                category = patch.category,
                compatiblePackages = patch.compatibility?.map { compat ->
                    JsonCompatibility(
                        packageName = compat.packageName!!,
                        name = compat.name,
                        description = compat.description,
                        apkFileType = compat.apkFileType?.name,
                        appIconColor = compat.appIconColor?.let { "#%06X".format(it) },
                        signatures = compat.signatures,
                        formFactor = compat.formFactor?.name,
                        targets = compat.targets.map { target ->
                            JsonCompatibility.Target(
                                version = target.version,
                                versionCodes = target.versionCodes?.mapKeys { it.key.name },
                                isExperimental = target.isExperimental,
                                minSdk = target.minSdk,
                                description = target.description,
                            )
                        },
                    )
                },
                options = patch.options.values.map { option ->
                    JsonPatch.Option(
                        key = option.key,
                        title = option.title,
                        description = option.description,
                        required = option.required,
                        type = option.type.kotlinName(),
                        default = option.default,
                        values = option.values,
                    )
                },
            )
        }

    val root = JsonObject()
    root.addProperty("NOTE", NOTE)
    root.addProperty("version", version)
    root.add("patches", gson.toJsonTree(entries))

    File("../patches-list.json").writeText(gson.toJson(root) + "\n")
}

private fun KType.kotlinName(): String {
    val name = (classifier as? KClass<*>)?.qualifiedName ?: classifier.toString()
    if (arguments.isEmpty()) {
        return name + if (isMarkedNullable) "?" else ""
    }
    val arguments = arguments.joinToString(prefix = "<", postfix = ">") { argument ->
        val argumentType = argument.type
        val argumentName = if (argumentType != null) argumentType.kotlinName() else "*"
        when (argument.variance) {
            KVariance.IN -> "in $argumentName"
            KVariance.OUT -> "out $argumentName"
            else -> argumentName
        }
    }
    return name + arguments + if (isMarkedNullable) "?" else ""
}

@Suppress("unused")
private class JsonPatch(
    val name: String?,
    val description: String?,
    val default: Boolean,
    val category: String?,
    val compatiblePackages: List<JsonCompatibility>?,
    val options: List<Option>,
) {
    class Option(
        val key: String,
        val title: String?,
        val description: String?,
        val required: Boolean,
        val type: String,
        val default: Any?,
        val values: Map<String, Any?>?,
    )
}

@Suppress("unused")
private class JsonCompatibility(
    val packageName: String,
    val name: String?,
    val description: String?,
    val apkFileType: String?,
    val appIconColor: String?,
    val signatures: Set<String>?,
    val formFactor: String?,
    val targets: List<Target>,
) {
    class Target(
        val version: String?,
        val versionCodes: Map<String, Int>?,
        val isExperimental: Boolean,
        val minSdk: Int?,
        val description: String?,
    )
}
