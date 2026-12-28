package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.resourcePatch
import kotlinx.coroutines.runBlocking
import org.w3c.dom.Element
import java.io.File

private const val ANDROID = "http://schemas.android.com/apk/res/android"

/** A separate copy for device tests, so they never touch the installed app. See tests/motion-cues. */
private fun testCopy(name: String) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val original = root.getAttribute("package")
            root.setAttribute("package", name)
            for (tag in listOf("provider", "permission", "uses-permission")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) for (key in listOf("authorities", "name")) {
                    val node = nodes.item(i) as Element
                    val value = node.getAttributeNS(ANDROID, key)
                    if (value.startsWith("$original.") && (key == "authorities" || tag != "provider"))
                        node.setAttributeNS(ANDROID, "android:$key", name + value.removePrefix(original))
                }
            }
            val inject = manifest.createElement("receiver")
            inject.setAttributeNS(ANDROID, "android:name", "xyz.urro.motioncues.Inject")
            inject.setAttributeNS(ANDROID, "android:exported", "true")
            inject.setAttributeNS(ANDROID, "android:permission", "android.permission.DUMP")
            manifest.getElementsByTagName("application").item(0).appendChild(inject)
        }
    }
}

/** Private integration validation against a local APK. Nothing it writes may be published. */
fun main(args: Array<String>) = runBlocking {
    require(args.size in 3..4) { "Urro bundle, input APK, empty work directory, optional test package name" }
    val root = File(args[2])
    check(!root.exists()) { "Refusing to overwrite existing output" }
    root.mkdirs()
    val selected = loadPatchesFromJar(setOf(File(args[0]))).filter { it.name in setOf("Vehicle auto-start fix", "Show cues over every app") }.toMutableSet()
    check(selected.size == 2)
    if (args.size == 4) selected += testCopy(args[3])
    Patcher(PatcherConfig(File(args[1]), root)).use { patcher ->
        patcher += selected
        patcher().collect { result ->
            check(result.exception == null) { "Patch ${result.patch.name} failed: ${result.exception?.stackTraceToString()}" }
            println("Applied ${result.patch.name ?: "dependency"}")
        }
        val result = patcher.get()
        for (dex in result.dexFiles) File(root, dex.name).outputStream().use { output -> dex.stream.use { it.copyTo(output) } }
        val resources = result.resources?.resourcesApk ?: error("No rebuilt resources")
        resources.copyTo(File(root, "resources.apk"), overwrite = true)
        println("PASS: ${result.dexFiles.size} DEX files and rebuilt resources")
    }
}
