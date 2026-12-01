package arpit.morphe.patches.cricfy.permissions

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.cricfy.shared.Constants.COMPATIBILITY_CRICFY_TV
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import com.reandroid.arsc.chunk.xml.ResXmlElement
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile

/**
 * Drops the permissions the patched build cannot use: boot persistence (the only receiver
 * that asked for it is the CashRaven one, which the bandwidth-sharing patch stubs), the
 * advertising IDs (the ads are removed by the ad patch) and the install-referrer /
 * query-all-packages access the bundled trackers request.
 *
 * The app ships a manipulated `resources.arsc`, so a full-resource patch cannot be used (the
 * resource table fails to parse) and the manifest is never decoded to text. The binary AXML
 * entry is read from the input APK, edited with ARSCLib (`AndroidManifestBlock`, no
 * decode/encode round trip, so the rest of the document stays byte-identical) and written to
 * the raw coder's `root/` overlay, which the patcher writes over the APK entry.
 */
@Suppress("unused")
val removeUnnecessaryPermissionsPatch = rawResourcePatch(
    name = "Remove unnecessary permissions",
    description = "Removes the boot-persistence, advertising-ID, install-referrer and " +
        "package-query permissions the patched build no longer needs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICFY_TV)

    execute {
        val inputApk = inputApkFile()
        val manifest = ZipFile(inputApk).use { zip ->
            val entry = zip.getEntry(ANDROID_MANIFEST)
                ?: error("The input APK has no $ANDROID_MANIFEST entry.")
            zip.getInputStream(entry).use { stream -> AndroidManifestBlock.load(stream) }
        }

        val removals = mutableListOf<ResXmlElement>()
        val elements = manifest.manifestElement.getElements("uses-permission")
        while (elements.hasNext()) {
            val element = elements.next() as? ResXmlElement ?: continue
            if (AndroidManifestBlock.getAndroidNameValue(element) in UNNECESSARY_PERMISSIONS) {
                removals += element
            }
        }
        check(removals.isNotEmpty()) {
            "None of the permissions to remove is declared by the input APK."
        }
        removals.forEach { it.removeSelf() }
        manifest.refreshFull()

        // Root entries a patch changes travel through the coder's `root/` directory: it detects
        // the new file and writes it over the matching APK entry.
        val workingDir = get(ANDROID_MANIFEST).parentFile
            ?: error("The raw resource coder did not provide a working directory.")
        val manifestOverlay = File(File(workingDir, "root"), ANDROID_MANIFEST)
            .apply { parentFile.mkdirs() }
        FileOutputStream(manifestOverlay).use { manifest.writeBytes(it) }
    }
}

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * The input APK the patcher works on. The patch context does not expose it, so it is read
 * from the patcher configuration. Read-only: the APK itself is never modified.
 */
private fun ResourcePatchContext.inputApkFile(): File {
    val field = generateSequence(javaClass as Class<*>?) { it.superclass }
        .flatMap { type -> type.declaredFields.asSequence() }
        .firstOrNull { it.name == "config" }
        ?: error("The patcher configuration field was not found.")
    field.isAccessible = true
    val config = field.get(this) ?: error("The patcher configuration is null.")

    val accessor = config.javaClass.methods.firstOrNull {
        it.parameterCount == 0 && it.name.startsWith("getApkFile$")
    }
    if (accessor != null) {
        accessor.isAccessible = true
        return accessor.invoke(config) as File
    }

    val apkField = config.javaClass.declaredFields.firstOrNull { it.name == "apkFile" }
        ?: error("The input APK path was not found in the patcher configuration.")
    apkField.isAccessible = true
    return apkField.get(config) as File
}

private val UNNECESSARY_PERMISSIONS = listOf(
    "android.permission.RECEIVE_BOOT_COMPLETED",
    "android.permission.FOREGROUND_SERVICE_DATA_SYNC",
    "android.permission.Ad_ID",
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.QUERY_ALL_PACKAGES",
)
