package app.bbcpatches

import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.Patch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.io.File
import java.util.jar.JarFile

private fun publicDependencies(patch: Patch<*>): List<String> {
    val visited = mutableSetOf<Patch<*>>(patch)
    val names = sortedSetOf<String>()
    fun visit(dependency: Patch<*>) {
        if (!visited.add(dependency)) return
        val name = dependency.name
        if (name != null) names += name
        else dependency.dependencies.forEach(::visit)
    }
    patch.dependencies.forEach(::visit)
    return names.toList()
}

fun main(args: Array<String>) {
    require(args.size == 2) { "Expected patch bundle and output JSON paths." }
    val bundle = File(args[0])
    val version = JarFile(bundle).use {
        requireNotNull(it.manifest.mainAttributes.getValue("Version")) { "Bundle version missing." }
    }
    val patches = loadPatchesFromJar(setOf(bundle)).sortedWith(
        compareBy({ it.compatibility?.firstOrNull()?.packageName }, { it.category }, { it.name }),
    )
    check(patches.isNotEmpty()) { "No public patches found in $bundle." }
    val metadata = buildJsonObject {
        put("version", version)
        putJsonArray("patches") {
            for (patch in patches) {
                check(patch.options.isEmpty()) {
                    "Patch-list option export must be implemented before adding options to ${patch.name}."
                }
                add(buildJsonObject {
                    put("name", patch.name)
                    put("description", patch.description)
                    put("default", patch.default)
                    put("category", patch.category)
                    put("dependencies", JsonArray(
                        publicDependencies(patch).map(::JsonPrimitive),
                    ))
                    put("compatiblePackages", patch.compatibility?.let { compatibility ->
                        buildJsonArray {
                            for (app in compatibility) {
                                add(buildJsonObject {
                                    put("packageName", app.packageName)
                                    put("name", app.name)
                                    put("description", app.description)
                                    put("apkFileType", app.apkFileType?.name)
                                    put("appIconColor", app.appIconColor?.let {
                                        "#%06X".format(it and 0xFFFFFF)
                                    })
                                    put("signatures", app.signatures?.let { signatures ->
                                        JsonArray(signatures.sorted().map(::JsonPrimitive))
                                    } ?: JsonNull)
                                    putJsonArray("targets") {
                                        for (target in app.targets) {
                                            add(buildJsonObject {
                                                put("version", target.version)
                                                put("versionCodes", target.versionCodes?.let { codes ->
                                                    buildJsonObject {
                                                        for ((abi, code) in codes.entries.sortedBy { it.key.name }) {
                                                            put(abi.name, code)
                                                        }
                                                    }
                                                } ?: JsonNull)
                                                put("isExperimental", target.isExperimental)
                                                put("minSdk", target.minSdk)
                                                put("description", target.description)
                                            })
                                        }
                                    }
                                })
                            }
                        }
                    } ?: JsonNull)
                    putJsonArray("options") {}
                })
            }
        }
    }
    File(args[1]).writeText(Json { prettyPrint = true }.encodeToString(JsonObject.serializer(), metadata) + "\n")
}
