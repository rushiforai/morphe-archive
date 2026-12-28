package app.pebblepatches.patches.pdgalive
import app.morphe.patcher.patch.*
import app.pebblepatches.patches.shared.Constants.COMPATIBILITY_PDGA_LIVE
@Suppress("unused")
val devMockPatch = patch(name = "DEV mock", default = true) {
    compatibleWith(COMPATIBILITY_PDGA_LIVE)
    dependsOn(pebbleSupportPatch)
    execute {
        resourceFile("assets/public/index.html").let { it.writeText(it.readText().replaceFirst("<head>", "<head><script src=\"/mock.js\"></script>")) }
        resourceFile("assets/public").resolve("mock.js").writeBytes(object {}.javaClass.getResource("/devmock/mock.js")!!.readBytes())
        resourceXml("AndroidManifest.xml").use { it.elements("application").first().apply {
            setAttribute("android:debuggable", "true"); setAttribute("android:usesCleartextTraffic", "true") } }
    }
}
