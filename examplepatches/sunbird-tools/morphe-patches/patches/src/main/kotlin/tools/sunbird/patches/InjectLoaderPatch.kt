package tools.sunbird.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element

/**
 * Where builds keep the guest, newest first, as `host.rs` in Sunbird lists them. From 358207 it is
 * `libapp.so`, which `liblibdiscord_wasm_host.so` opens, and only it needs `liblog.so`.
 */
private val HOST_LIBRARIES = listOf("libapp.so", "liblibdiscord_wasm_host.so")

/** The bundle entry the loader reads plugins from, empty when none are bundled. */
private const val PLUGIN_BUNDLE = "libplm.plugins.so"

/** The loader built for each ABI, under the patch's resources. */
private val LOADER_RESOURCE = mapOf(
    "arm64-v8a" to "/loader/libphoenix-arm64.so",
    "armeabi-v7a" to "/loader/libphoenix-armv7.so",
)

/**
 * ShadowHook's linker init opens this companion to read the linker's symbol offsets, so it must sit
 * beside the loader or the access gate and every inline hook fail to install.
 */
private const val PROBE = "libshadowhook_nothing.so"

/** The probe built for each ABI, under the patch's resources. */
private val PROBE_RESOURCE = mapOf(
    "arm64-v8a" to "/loader/libshadowhook_nothing-arm64.so",
    "armeabi-v7a" to "/loader/libshadowhook_nothing-armv7.so",
)

@Suppress("unused")
val injectLoaderPatch = patch(
    name = "Sunbird",
    description = "Loads Sunbird into Discord by replacing the host's liblog.so dependency.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_DISCORD)
    dependsOn(launcherPatch)

    execute {
        val entries = listApkEntries("lib/")
        val host = HOST_LIBRARIES.firstOrNull { library -> entries.any { it.endsWith("/$library") } }
            ?: throw PatchException("No Discord host library found. Patch a bundle that carries lib/<abi>/libapp.so.")
        // APKMirror's universal bundles also carry x86 and x86_64, which Sunbird has no loader for,
        // so those ABIs stay unpatched.
        val abis = entries
            .mapNotNull { it.removePrefix("lib/").substringBefore('/').takeIf(String::isNotEmpty) }
            .distinct()
            .filter { it in LOADER_RESOURCE && "lib/$it/$host" in entries }

        if (abis.isEmpty()) {
            throw PatchException("Sunbird has loaders for ${LOADER_RESOURCE.keys.joinToString()} only.")
        }

        for (abi in abis) {
            val loaderResource = LOADER_RESOURCE.getValue(abi)
            // An anonymous class resolves the patch bundle's own class loader, which
            // carries the loader resources. The execute receiver's class loader does not.
            val loader = object {}.javaClass.getResourceAsStream(loaderResource)?.readBytes()
                ?: throw PatchException("Missing loader resource $loaderResource.")

            val probeResource = PROBE_RESOURCE.getValue(abi)
            val probe = object {}.javaClass.getResourceAsStream(probeResource)?.readBytes()
                ?: throw PatchException("Missing probe resource $probeResource.")

            // Default copy = true. copy = false never extracts a native library, so a read returns nothing.
            val library = resourceFile("lib/$abi/$host")
            val bytes = library.readBytes()
            renameHostDependency(bytes)
            library.writeBytes(bytes)

            resourceFile("lib/$abi/$INJECTED", copy = false).writeBytes(loader)
            resourceFile("lib/$abi/$PROBE", copy = false).writeBytes(probe)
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
