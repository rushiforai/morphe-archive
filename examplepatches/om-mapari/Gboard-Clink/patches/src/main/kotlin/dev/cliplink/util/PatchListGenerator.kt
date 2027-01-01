package dev.cliplink.util

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.jar.JarFile
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.KVariance

/** Generates `patches-list.json` from the built `.mpp` bundle for Morphe directory indexing. */
fun main(args: Array<String>) {
    require(args.size == 2) { "Expected <patch-bundle.mpp> <output-patches-list.json>." }
    val patchBundle = File(args[0])
    val outputFile = File(args[1])
    val version = JarFile(patchBundle).use {
        it.manifest?.mainAttributes?.getValue("Version")
    } ?: error("Patch bundle has no Version in its manifest: $patchBundle")

    generatePatchList(version, loadPatchesFromJar(setOf(patchBundle)), outputFile)
}

private fun generatePatchList(version: String, patches: Set<Patch>, outputFile: File) {
    val patchesMap = patches.sortedBy { it.name }.map { patch ->
        JsonPatch(
            name = patch.name!!,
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

    val gson = GsonBuilder()
        .serializeNulls()
        .disableHtmlEscaping()
        .setPrettyPrinting()
        .create()

    val root = JsonObject()
    root.addProperty(
        "NOTE",
        "Do NOT manually edit this file. Regenerate it via \"./gradlew :patches:generatePatchesList\"."
    )
    root.addProperty("version", version)
    root.add("patches", gson.toJsonTree(patchesMap))

    outputFile.writeText(gson.toJson(root) + "\n", StandardCharsets.UTF_8)
}

private fun KType.kotlinName(): String {
    val name = (classifier as? KClass<*>)?.qualifiedName ?: classifier.toString()
    val arguments = if (arguments.isEmpty()) {
        ""
    } else {
        arguments.joinToString(prefix = "<", postfix = ">") {
            val argumentName = it.type?.kotlinName() ?: return@joinToString "*"
            when (it.variance) {
                KVariance.IN -> "in $argumentName"
                KVariance.OUT -> "out $argumentName"
                else -> argumentName
            }
        }
    }
    return name + arguments + if (isMarkedNullable) "?" else ""
}

@Suppress("unused")
private class JsonPatch(
    val name: String? = null,
    val description: String? = null,
    val default: Boolean = true,
    val category: String? = null,
    val compatiblePackages: List<JsonCompatibility>? = null,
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
