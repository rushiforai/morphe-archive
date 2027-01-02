package app.maxproultraunicorn.patches.t3code

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import java.io.File
import java.security.MessageDigest

/**
 * One official T3 Code release this bundle can patch. The list is generated from the
 * `targets/` folder by scripts/build-patches.sh (see Targets.kt in the build folder).
 */
class Target(
    /** The store version name, such as "2.3.0". */
    val version: String,
    /** The store version code, such as 784. This is what picks the target. */
    val versionCode: Int,
    /** SHA-256 of the official app's own JavaScript bundle, to be sure the APK is that release. */
    val storeBundleSha256: String,
    /** Where our JavaScript bundle for this release sits inside the patch file. */
    val bundleResource: String,
)

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val APP_CONFIG_PATH = "assets/app.config"

private fun File.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().use { input ->
        val buffer = ByteArray(1 shl 16)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

private val supportedVersions = TARGETS.joinToString(", ") { "${it.version} (${it.versionCode})" }

/** The official app this bundle patches, and the releases it supports. */
val T3_CODE = Compatibility(
    name = "T3 Code",
    packageName = "com.t3tools.t3code",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x000000,
    targets = TARGETS.map { AppTarget(version = it.version, versionCode = it.versionCode) },
)

/**
 * Turns the official T3 Code app into MaxProUltraUnicorn.
 *
 * T3 Code is a React Native app: nearly all of it is one JavaScript (Hermes) bundle. This patch
 * swaps that bundle for one built from the MaxProUltraUnicorn fork at the exact source the
 * official release was built from, so it runs on the app's own native code unchanged.
 */
@Suppress("unused")
val maxProUltraUnicornPatch = patch(
    name = "MaxProUltraUnicorn",
    description = "Each project is its chat, with an unread dot and a read-aloud voice. " +
        "Adds the intro and a self-hosted T3 Connect relay setting, and turns telemetry off.",
    default = true,
) {
    compatibleWith(T3_CODE)

    execute {
        // 1. Only releases we built a bundle for. Any other one fails here, before anything changes.
        val versionCode = packageMetadata.versionCode.toIntOrNull()
        val target = TARGETS.firstOrNull { it.versionCode == versionCode }
            ?: throw PatchException(
                "MaxProUltraUnicorn does not support T3 Code ${packageMetadata.versionName} " +
                    "(${packageMetadata.versionCode}). Supported: $supportedVersions. " +
                    "Use one of those APKs, or update the patches.",
            )

        val bundle = resourceFile(BUNDLE_PATH)
        val storeSha256 = bundle.sha256()
        if (storeSha256 != target.storeBundleSha256) {
            throw PatchException(
                "This APK says it is T3 Code ${target.version} (${target.versionCode}) but its " +
                    "JavaScript is not the official one (or it is already patched). " +
                    "Start from the official APK.",
            )
        }

        // 2. Our JavaScript in place of the official one.
        val ours = object {}.javaClass.classLoader.getResourceAsStream(target.bundleResource)
            ?: throw PatchException("The patch file is missing ${target.bundleResource}.")
        ours.use { input -> bundle.outputStream().use { output -> input.copyTo(output) } }

        // 3. No over-the-air updates: they would put the official JavaScript back.
        resourceXml("AndroidManifest.xml").use { manifest ->
            fun setMetaData(name: String, value: String) {
                manifest.elementByAttribute("android:name", name).setAttribute("android:value", value)
            }
            setMetaData("expo.modules.updates.ENABLED", "false")
            setMetaData("expo.modules.updates.EXPO_UPDATES_CHECK_ON_LAUNCH", "NEVER")
        }

        // 4. Telemetry off: without the dataset and token the app sends no traces.
        val appConfig = resourceFile(APP_CONFIG_PATH)
        var config = appConfig.readText()
        for (key in listOf("tracesDataset", "tracesToken")) {
            val setting = Regex("\"$key\"\\s*:\\s*\"[^\"]*\"")
            if (!setting.containsMatchIn(config)) {
                throw PatchException("Could not turn telemetry off: $APP_CONFIG_PATH has no $key.")
            }
            config = setting.replace(config, "\"$key\":null")
        }
        appConfig.writeText(config)
    }
}
