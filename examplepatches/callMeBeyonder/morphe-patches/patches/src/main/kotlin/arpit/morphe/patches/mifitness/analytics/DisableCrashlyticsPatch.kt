package arpit.morphe.patches.mifitness.analytics

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.mifitness.shared.Constants.COMPATIBILITY_MIFITNESS
import arpit.morphe.util.requireSideload
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import com.reandroid.arsc.chunk.xml.ResXmlAttribute
import com.reandroid.arsc.chunk.xml.ResXmlElement
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile

/**
 * Disables Firebase Crashlytics collection through the SDK's own manifest opt-out flag.
 *
 * Standard non-root re-signed sideload installs only (`requireSideload`): the patch is
 * unavailable for root mount installs. Signature-gated Xiaomi system services (account
 * token/profile avatar, system Mi Connect service) remain unavailable under non-root
 * re-signing; the local-core device connection patch is what keeps band Connect
 * working without root.
 *
 * Crashlytics is eagerly registered whenever the default `FirebaseApp` exists
 * (`CrashlyticsRegistrar.getComponents()` in classes7 calls `eagerInDefaultApp()`), and
 * `FirebaseApp` is initialized for FCM push even when analytics is patched, so a
 * bytecode hook on the facade does not stop it. `DataCollectionArbiter.
 * readCrashlyticsDataCollectionEnabledFromManifest` (classes7 line 264) reads
 * `firebase_crashlytics_collection_enabled` from the application meta-data (key at line
 * 267) and returns `Boolean(false)` when the value is false, which makes
 * `isAutomaticDataCollectionEnabled()` return false.
 *
 * The input manifest currently has no such meta-data (and no
 * `firebase_data_collection_default_enabled`). The binary AXML entry is read from the
 * input APK, edited with ARSCLib `AndroidManifestBlock` (no decode/encode round trip)
 * and written to the raw coder's `root/` overlay.
 *
 * Optional `keepCrashlytics` boolean (default `false` = the behavior above): when
 * `true`, `execute` returns before reading or editing the manifest, leaving it stock so
 * Crashlytics stays enabled whenever `FirebaseApp` is initialized (including for FCM
 * push).
 */
@Suppress("unused")
val disableCrashlyticsPatch = rawResourcePatch(
    name = "Disable Crashlytics",
    description = "Adds firebase_crashlytics_collection_enabled=false to the manifest so " +
        "Crashlytics does not collect crash reports even when Firebase is initialized " +
        "for push messaging. The keepCrashlytics option (default off) skips the manifest " +
        "edit so stock Crashlytics collection stays enabled. For standard non-root " +
        "re-signed installs only (unavailable on root mount installs); signature-gated " +
        "Xiaomi account and system services remain unavailable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MIFITNESS)

    // Standard non-root re-signed sideload only; never offered for root mount installs.
    availability(requireSideload)

    val keepCrashlytics by booleanOption(
        key = "keepCrashlytics",
        default = false,
        title = "Keep Firebase Crashlytics",
        description = "Skip the manifest edit so Crashlytics collects crash reports as " +
            "stock whenever FirebaseApp is initialized (including for FCM push). " +
            "Privacy: crash and ANR reports are uploaded to Firebase Crashlytics. Off by " +
            "default, which adds firebase_crashlytics_collection_enabled=false.",
    )

    execute {
        if (keepCrashlytics ?: false) return@execute

        val inputApk = inputApkFile()
        val manifest = ZipFile(inputApk).use { zip ->
            val entry = zip.getEntry(ANDROID_MANIFEST)
                ?: error("The input APK has no $ANDROID_MANIFEST entry.")
            zip.getInputStream(entry).use { stream -> AndroidManifestBlock.load(stream) }
        }

        val application = manifest.applicationElement
            ?: error("The input APK manifest has no <application> element.")

        val metaDataElements = application.getElements("meta-data")
        var existing: ResXmlElement? = null
        while (metaDataElements.hasNext()) {
            val element = metaDataElements.next()
            if (AndroidManifestBlock.getAndroidNameValue(element) == CRASHLYTICS_COLLECTION_KEY) {
                existing = element
                break
            }
        }

        val existingElement = existing
        if (existingElement == null) {
            val metaData = application.newElement("meta-data")
            setAttributeStringValue(
                metaData.getOrCreateAndroidAttribute("name", ANDROID_ATTR_NAME),
                CRASHLYTICS_COLLECTION_KEY,
            )
            metaData.getOrCreateAndroidAttribute("value", ANDROID_ATTR_VALUE)
                .setValueAsBoolean(false)
        } else {
            val value = attributeStringValue(existingElement)
            check(value == "false") {
                "The input APK already declares $CRASHLYTICS_COLLECTION_KEY with an " +
                    "unexpected value: $value."
            }
        }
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
private const val CRASHLYTICS_COLLECTION_KEY = "firebase_crashlytics_collection_enabled"

/** `android:name` attribute resource id in the framework resource table. */
private const val ANDROID_ATTR_NAME = 0x01010003

/** `android:value` attribute resource id in the framework resource table. */
private const val ANDROID_ATTR_VALUE = 0x01010024

/**
 * Sets a string attribute value across ARSCLib versions: newer builds expose
 * `setValueAsString(String)`, while older desktop runtimes expose
 * `setDataAsString(String)`. Reflection keeps the patch working on both.
 */
private fun setAttributeStringValue(
    attribute: ResXmlAttribute,
    value: String,
) {
    val setter = attribute.javaClass.methods.firstOrNull {
        (it.name == "setValueAsString" || it.name == "setDataAsString") &&
            it.parameterTypes.contentEquals(arrayOf(String::class.java))
    } ?: error("ARSCLib ResXmlAttribute has no String value setter.")
    setter.invoke(attribute, value)
}

/** Reads a string attribute value across the same ARSCLib naming variants. */
private fun attributeStringValue(attribute: ResXmlElement): String? {
    val valueAttribute = attribute.searchAttributeByResourceId(ANDROID_ATTR_VALUE)
        ?: return null
    val getter = valueAttribute.javaClass.methods.firstOrNull {
        it.parameterCount == 0 &&
            (it.name == "getValueAsString" || it.name == "getDataAsString")
    } ?: return null
    return getter.invoke(valueAttribute) as? String
}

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
