package dev.electroundead.gboardvoice.util

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import java.io.File
import java.net.URLClassLoader
import java.util.jar.Manifest

internal fun main() {
    val patchBundle = resolvePatchBundleFile()
    val patchFiles = setOf(patchBundle)
    val loadedPatches = loadPatchesFromJar(patchFiles)
    val patchClassLoader = URLClassLoader(patchFiles.map { it.toURI().toURL() }.toTypedArray())
    val manifests = patchClassLoader.getResources("META-INF/MANIFEST.MF")

    while (manifests.hasMoreElements()) {
        Manifest(manifests.nextElement().openStream())
            .mainAttributes
            .getValue("Version")
            ?.let { version ->
                generatePatchList(version, loadedPatches)
                return
            }
    }
    error("No Version attribute found in META-INF/MANIFEST.MF of ${patchBundle.name}")
}

private fun resolvePatchBundleFile(): File {
    val buildLibs = File("build/libs/")
    val patchBundles = buildLibs.listFiles { file ->
        val fileName = file.name
        !fileName.contains("javadoc") &&
            !fileName.contains("sources") &&
            fileName.endsWith(".mpp")
    }?.toList().orEmpty()

    require(patchBundles.isNotEmpty()) { "No patch bundle found under ${buildLibs.path}" }

    val currentVersion = Regex("""(?m)^\s*version\s*=\s*([^\r\n#]+?)\s*$""")
        .find(File("../gradle.properties").readText())
        ?.groupValues
        ?.getOrNull(1)
        ?.trim()

    return patchBundles.firstOrNull { bundle ->
        currentVersion != null && bundle.name == "gboard-asr-standalone-$currentVersion.mpp"
    } ?: patchBundles.maxByOrNull(File::lastModified)
        ?: error("Unable to resolve patch bundle from ${buildLibs.path}")
}

private fun generatePatchList(version: String, patches: Collection<Patch<*>>) {
    val publishedPatches = patches
        .filter { patch -> patch.name != null }
        .sortedBy { patch -> patch.name }
        .map { patch ->
            PublishedPatch(
                name = patch.name!!,
                description = patch.description,
                use = patch.default,
                dependencies = patch.dependencies.mapNotNull { dependency -> dependency.name }.sorted(),
                compatiblePackages = patch.compatibility?.mapNotNull { compatibility ->
                    compatibility.publishedPackageVersions()
                }?.toMap(),
                options = patch.options.values.map { option ->
                    PublishedPatch.Option(
                        key = option.key,
                        title = option.title,
                        description = option.description,
                        required = option.required,
                        type = option.type.toString(),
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
    val inventory = JsonObject().apply {
        addProperty("version", version)
        add("patches", gson.toJsonTree(publishedPatches))
    }

    File("../patches-list.json").writeText(gson.toJson(inventory) + "\n", Charsets.UTF_8)
}

private fun Compatibility.publishedPackageVersions(): Pair<String, Set<String>?>? {
    val packageName = packageName ?: return null
    val listedTargets = targets.filter { target -> !target.isExperimental }.ifEmpty { targets }
    if (listedTargets.isEmpty() || listedTargets.any { target -> target.version == null }) {
        return packageName to null
    }
    return packageName to listedTargets.mapTo(linkedSetOf()) { target -> target.version!! }
}

private class PublishedPatch(
    val name: String,
    val description: String?,
    val use: Boolean,
    val dependencies: List<String>,
    val compatiblePackages: Map<String, Set<String>?>?,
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
