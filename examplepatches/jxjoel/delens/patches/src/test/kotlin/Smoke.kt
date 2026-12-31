import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.zip.ZipFile

/** Applies the actual built artifact. Requires a user-supplied APK. No signing or installation. */
fun main(args: Array<String>) = runBlocking {
    val apk = File(System.getenv("LENS_APK"))
    require(apk.isFile) { "Set LENS_APK to the original APK" }
    val bundle = File(args.single())
    ZipFile(bundle).use {
        check(it.getEntry("classes.dex") != null && it.getEntry("extensions/lens.mpe") != null)
    }
    val catalog = loadPatchesFromJar(setOf(bundle))
    check(catalog.size == 15) { catalog.map { it.name }.toString() }
    val rename = catalog.single { it.name == "Change package name" }
    val defaults = catalog.filter { it.default }
    check(catalog.filterNot { it.default }.single().name == "Offline only")
    val fullStockId = defaults - rename
    val previous = setOf("Search provider selector", "Yandex Images", "Strict privacy mode",
        "Reduce launcher telemetry", "Offline QR and barcode scan")
    val variants = linkedMapOf(
        "default" to defaults,
        "original" to fullStockId,
        "custom" to defaults.reversed(),
        "nonStrict" to defaults.filterNot { it.name == "Strict privacy mode" },
        "renameOnly" to listOf(rename),
        "allOffline" to catalog.toList(),
        "previous" to catalog.filter { it.name in previous },
        "yandex" to catalog.filter { it.name in setOf("Yandex Images", "Strict privacy mode") },
        "screenshots" to catalog.filter { it.name in setOf("Yandex Images", "Strict privacy mode", "Allow screenshots") },
        "camera" to catalog.filter { it.name in previous + setOf("Local camera", "Google Lens") },
        "glass" to catalog.filter { it.name in previous + setOf("Local camera", "Google Lens", "Liquid glass (translucent fallback)") },
        "cameraPrivate" to catalog.filter { it.name in previous + "Local camera" },
        "native" to fullStockId.filterNot { it.name in setOf("Strict privacy mode", "Liquid glass (translucent fallback)") },
        "offline" to catalog.filter { it.name == "Offline only" },
        "telemetry" to catalog.filter { it.name == "Reduce launcher telemetry" }
    )
    // Each public patch must also work as the sole selection. Patcher resolves dependencies.
    for (entry in catalog) {
        if (variants.values.none { it.singleOrNull() == entry }) {
            val fixture = "only" + entry.name!!.filter { it.isLetter() }
            check(variants.put(fixture, listOf(entry)) == null)
        }
    }
    check(catalog.all { entry -> variants.values.any { it.singleOrNull() == entry } })
    for ((fixture, selected) in variants) {
        rename.options["packageName"] = if (fixture == "custom") "org.example.alt_lens2"
            else rename.options["packageName"].default as String
        val dir = File("build/smoke/$fixture").apply { mkdirs() }
        Patcher(PatcherConfig(apk, File(dir, "work"), validate = true)).use { patcher ->
            patcher += selected.toSet()
            patcher().collect { it.exception?.let { cause -> throw cause } }
            patcher.writeApk(File(dir, "output.apk"))
        }
        println("Patched $fixture successfully")
    }
}
