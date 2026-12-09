package tools.sunbird.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element

/** Discord's native host library, which the loader replaces `liblog.so` in. */
private const val HOST_LIBRARY = "liblibdiscord_wasm_host.so"

/** The bundle entry the loader reads plugins from, empty when none are bundled. */
private const val PLUGIN_BUNDLE = "libplm.plugins.so"

/** The loader built for each ABI, under the patch's resources. */
private val LOADER_RESOURCE = mapOf(
    "arm64-v8a" to "/loader/libphoenix-arm64.so",
    "armeabi-v7a" to "/loader/libphoenix-armv7.so",
)

@Suppress("unused")
val injectLoaderPatch = patch(
    name = "Sunbird",
    description = "Loads Sunbird into Discord by replacing the host's liblog.so dependency.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_DISCORD)

    execute {
        val abis = listApkEntries("lib/")
            .mapNotNull { it.removePrefix("lib/").substringBefore('/').takeIf(String::isNotEmpty) }
            .distinct()
            .filter { "lib/$it/$HOST_LIBRARY" in listApkEntries("lib/$it/") }

        if (abis.isEmpty()) {
            throw PatchException("No Discord host library found. Patch a bundle that carries lib/<abi>/$HOST_LIBRARY.")
        }

        for (abi in abis) {
            val loaderResource = LOADER_RESOURCE[abi]
                ?: throw PatchException("No Sunbird loader bundled for $abi.")
            // An anonymous class resolves the patch bundle's own class loader, which
            // carries the loader resources. The execute receiver's class loader does not.
            val loader = object {}.javaClass.getResourceAsStream(loaderResource)?.readBytes()
                ?: throw PatchException("Missing loader resource $loaderResource.")

            // Default copy = true. copy = false never extracts a native library, so a read returns nothing.
            val host = resourceFile("lib/$abi/$HOST_LIBRARY")
            val bytes = host.readBytes()
            renameHostDependency(bytes)
            host.writeBytes(bytes)

            resourceFile("lib/$abi/$INJECTED", copy = false).writeBytes(loader)
            resourceFile("lib/$abi/$PLUGIN_BUNDLE", copy = false).writeBytes("{}".toByteArray())
        }

        // The patcher has no way to add a native library uncompressed, and this build maps libraries
        // from the APK, which needs them uncompressed. Extracting on install sidesteps both.
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:extractNativeLibs", "true")
        }

        val aliases = resourceFile(ICON_ALIASES_PATH, copy = false)
        if (aliases.exists()) {
            restoreIconAliases(aliases.readText())?.let(aliases::writeText)
        }
    }
}
