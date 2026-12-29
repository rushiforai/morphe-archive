package dev.jason.gboardpatches.util

import app.morphe.patcher.patch.loadPatchesFromJar
import dev.jason.gboardpatches.patches.gboard.registry.GboardPublishedPatchCatalog
import java.io.File
import java.net.URLClassLoader
import java.util.jar.Manifest

internal fun main() {
    val patchBundle = resolvePatchBundleFile()
    val patchFiles = setOf(patchBundle)
    val loadedPatches = loadPatchesFromJar(patchFiles)
    val loadedPatchNames = loadedPatches.mapNotNull { patch -> patch.name }.toSet()
    val catalogPatchNames = GboardPublishedPatchCatalog.morpheRegistrations
        .mapNotNull { patch -> patch.name }
        .toSet()
    require(loadedPatchNames.containsAll(catalogPatchNames)) {
        "Published catalog patches missing from Morphe registrations in ${patchBundle.name}: " +
            (catalogPatchNames - loadedPatchNames)
    }
    val patchClassLoader = URLClassLoader(patchFiles.map { it.toURI().toURL() }.toTypedArray())
    val manifest = patchClassLoader.getResources("META-INF/MANIFEST.MF")

    while (manifest.hasMoreElements()) {
        Manifest(manifest.nextElement().openStream())
            .mainAttributes
            .getValue("Version")
            ?.let {
                generatePatchList(it, loadedPatches)
            }
    }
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
        currentVersion != null && bundle.name == "patches-$currentVersion.mpp"
    } ?: patchBundles.maxByOrNull(File::lastModified)
    ?: error("Unable to resolve patch bundle from ${buildLibs.path}")
}

private fun generatePatchList(version: String, patches: Collection<app.morphe.patcher.patch.Patch<*>>) {
    val listJson = File("../patches-list.json")
    listJson.writeText(GboardPublishedPatchCatalog.publishedInventory(version, patches))
}
