package dev.zioyre.ramblercustomendpoint.util

import app.morphe.patcher.patch.loadPatchesFromJar
import dev.zioyre.ramblercustomendpoint.patches.PatchCatalog
import java.io.File
import java.net.URLClassLoader
import java.util.jar.Manifest

/** Loads the built .mpp exactly like Morphe Manager does and writes ../patches-list.json. */
internal fun main() {
    val bundle = resolvePatchBundleFile()
    val loaded = loadPatchesFromJar(setOf(bundle)).mapNotNull { it.name }.toSet()
    val catalog = PatchCatalog.morpheRegistrations.mapNotNull { it.name }.toSet()
    require(loaded == catalog) {
        "Published catalog ($catalog) does not match Morphe registrations ($loaded) in ${bundle.name}"
    }
    val loader = URLClassLoader(arrayOf(bundle.toURI().toURL()))
    var version: String? = null
    val manifests = loader.getResources("META-INF/MANIFEST.MF")
    while (manifests.hasMoreElements() && version == null) {
        version = Manifest(manifests.nextElement().openStream()).mainAttributes.getValue("Version")
    }
    requireNotNull(version) { "No Version attribute in ${bundle.name}" }
    File("../patches-list.json").writeText(PatchCatalog.publishedInventory(version))
    println("Wrote patches-list.json for ${bundle.name} (version $version, patches=$loaded)")
}

private fun resolvePatchBundleFile(): File {
    val libs = File("build/libs/")
    val bundles = libs.listFiles { f ->
        f.name.endsWith(".mpp") && !f.name.contains("javadoc") && !f.name.contains("sources")
    }?.toList().orEmpty()
    require(bundles.isNotEmpty()) { "No patch bundle found under ${libs.path}" }
    val version = Regex("""(?m)^\s*version\s*=\s*([^\r\n#]+?)\s*$""")
        .find(File("../gradle.properties").readText())?.groupValues?.getOrNull(1)?.trim()
    return bundles.firstOrNull { version != null && it.name == "patches-$version.mpp" }
        ?: bundles.maxBy(File::lastModified)
}
