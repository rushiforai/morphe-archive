package app.crack.patches.hotupdate

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import java.io.DataInputStream
import java.io.File
import java.util.logging.Logger

internal object LaunchesApkBundleFingerprint : Fingerprint(
    definingClass = HOT_UPDATE_EXTENSION_CLASS,
    name = "launchesApkBundle",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * The record of a last-known-good bundle, the `lkg.json` that `fetch-lkg.mjs` writes to `crack/hot-updates/`.
 * It has no [bundleId] while the server serves its app version no hot update.
 */
private class LastKnownGood(private val record: String) {
    val appVersion = field("appVersion")
    val bundleId = optionalField("bundleId")
    val fileUrl get() = field("fileUrl")
    val fileHash get() = field("fileHash")
    val bytecodeVersion
        get() = Regex(""""hermesBytecodeVersion"\s*:\s*(\d+)""").find(record)?.groupValues?.get(1)?.toLong()
            ?: throw PatchException("lkg.json has no hermesBytecodeVersion")

    private fun optionalField(name: String) = Regex(""""$name"\s*:\s*"([^"]+)"""").find(record)?.groupValues?.get(1)

    private fun field(name: String) = optionalField(name) ?: throw PatchException("lkg.json has no $name")
}

/** The record an option names: `lkg.json` itself or its directory, such as `crack/hot-updates`. */
private fun lastKnownGoodAt(path: File): LastKnownGood {
    val record = (if (path.isDirectory) File(path, "lkg.json") else path).takeIf { it.isFile }
        ?: throw PatchException("No lkg.json at $path")
    return LastKnownGood(record.readText())
}

/** The record the patches file carries, if it is for [appVersion]. */
private fun packedLastKnownGood(appVersion: String): LastKnownGood? =
    object {}.javaClass.classLoader.getResourceAsStream("crack-hot-updates/lkg.json")
        ?.use { LastKnownGood(it.readBytes().toString(Charsets.UTF_8)) }
        ?.takeIf { it.appVersion == appVersion }

/** The Hermes bytecode version in the header of a bundle. */
private fun hermesBytecodeVersion(header: ByteArray): Long =
    (0 until 4).fold(0L) { version, i -> version or ((header[8 + i].toLong() and 0xff) shl (8 * i)) }

@Suppress("unused")
val lastKnownGoodPatch = patch(
    name = "Pin last-known-good bundle",
    description = "Pins Crack to the latest verified hot update bundle for its version.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Hot updates")

    // Stops every other download and embeds the plugin, which this patch then configures.
    dependsOn(disableHotUpdatePatch)

    val lastKnownGood by stringOption(
        key = "lastKnownGood",
        title = "Last-known-good bundle",
        description = "Path to lkg.json or its directory. Leave empty to use the bundled record or fall back to the APK.",
    )

    execute {
        val path = lastKnownGood
        val appVersion = packageMetadata.versionName
        val lkg = if (path.isNullOrEmpty()) packedLastKnownGood(appVersion) else lastKnownGoodAt(File(path))
        if (lkg == null) {
            Logger.getLogger(this::class.java.name)
                .warning("No last-known-good bundle for Crack $appVersion; it will run the bundle in the APK")
            return@execute
        }

        if (lkg.appVersion != appVersion) {
            throw PatchException("The last-known-good bundle is for Crack ${lkg.appVersion}, not $appVersion")
        }
        val bundleId = lkg.bundleId
        if (bundleId == null) {
            Logger.getLogger(this::class.java.name)
                .info("Crack $appVersion has no hot update yet; it will run the bundle in the APK")
            return@execute
        }
        if (!lkg.fileUrl.startsWith("https://")) throw PatchException("lkg.json's fileUrl is not an https URL")
        val apkBundleHeader = ByteArray(12).also { header ->
            DataInputStream(resourceFile("assets/index.android.bundle").inputStream()).use { it.readFully(header) }
        }
        val apkBytecodeVersion = hermesBytecodeVersion(apkBundleHeader)
        if (lkg.bytecodeVersion != apkBytecodeVersion) {
            throw PatchException(
                "The last-known-good bundle is Hermes bytecode ${lkg.bytecodeVersion}; this APK runs $apkBytecodeVersion",
            )
        }

        // The plugin answers hot-updater's update check with this bundle whenever another one runs.
        // hot-updater downloads the archive, checks it against the hash, and launches it from its own store.
        embedPalacePlugin(
            HOT_UPDATE_PLUGIN,
            mapOf("bundleId" to bundleId, "fileUrl" to lkg.fileUrl, "fileHash" to lkg.fileHash),
        )
        LaunchesApkBundleFingerprint.method.returnEarly(false)
    }
}
