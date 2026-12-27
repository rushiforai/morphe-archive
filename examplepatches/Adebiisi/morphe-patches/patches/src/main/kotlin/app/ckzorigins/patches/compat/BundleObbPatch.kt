package app.ckzorigins.patches.compat

import app.adebisi.patches.shared.collectSdkPrefixTypes
import app.adebisi.patches.shared.nopAllReferencesTo
import app.adebisi.patches.shared.removeSdkPrefixes
import app.adebisi.patches.shared.replaceBodyWithStub
import app.adebisi.patches.shared.requireNoRefsTo
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.zip.ZipFile

private const val OBB_LIB_PREFIX = "assets/libs/armeabi-v7a/"
private const val PROPERTIES_PATH = "res/raw/properties.dat"

internal const val EXPANSION_PREFIX = "Lcom/google/android/vending/expansion/"

/**
 * `Helpers` still reads `properties.dat` from UnityLauncherActivity. `Helpers.Log` is
 * only debug prints. Play LVL still calls it, so [emptyExpansionDownloader] nops those
 * invokes and deletes the log class with the rest of the downloader.
 */
internal val KEPT_EXPANSION_TYPES = setOf(
    "Lcom/google/android/vending/expansion/downloader/Helpers;",
)

internal const val HELPERS_LOG = "Lcom/google/android/vending/expansion/downloader/Helpers\$Log;"

/** How many expansion classes Glu's 2.0.1 ships besides [KEPT_EXPANSION_TYPES]. */
internal const val EMPTIED_EXPANSION_CLASSES = 65

private const val HELPERS = "Lcom/google/android/vending/expansion/downloader/Helpers;"

internal val HELPERS_KEEP_METHODS = setOf("<init>", "<clinit>", "GetProperty", "doesFileExist")

internal const val HELPERS_STUBBED_METHODS = 15

/**
 * Play LVL logs through Helpers$Log. This patch does not remove licensing, so
 * [emptyExpansionDownloader] nops those invokes before it deletes the log class.
 */
internal val HELPERS_LOG_LVL_REFERRERS = listOf(
    "Lcom/google/android/vending/licensing/APKExpansionPolicy;",
    "Lcom/google/android/vending/licensing/LicenseChecker;",
    "Lcom/google/android/vending/licensing/LicenseChecker\$ResultListener;",
    "Lcom/google/android/vending/licensing/LicenseChecker\$ResultListener\$1;",
    "Lcom/google/android/vending/licensing/LicenseChecker\$ResultListener\$2;",
    "Lcom/google/android/vending/licensing/LicenseValidator;",
    "Lcom/google/android/vending/licensing/PreferenceObfuscator;",
    "Lcom/google/android/vending/licensing/ServerManagedPolicy;",
)

/**
 * Copies the Origins OBB into the APK, moves the real Unity/Mono libraries under `lib/`,
 * turns OBB_ENABLED off, and skips the Glu signature check. The Play expansion downloader
 * is then dead: its 65 download classes are deleted, and the launcher jumps straight to
 * Unity. Unnamed, so it is not a toggle: [gluBackupPatch] depends on it, and every
 * visible Origins patch depends on that.
 *
 * Also drops the expansion downloader VirusTotal flags as a false positive.
 */
internal val bundleObbPatch = patch {
    execute {
        val obb = packageMetadata.obbFiles.values.singleOrNull()
            ?: throw PatchException("Patch a split app bundle that includes the OBB, not a single APK")

        ZipFile(obb).use { zip ->
            val entries = zip.entries()
            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                if (entry.isDirectory) continue
                val dest = remapObbEntry(entry.name)
                val file = resourceFile(dest, copy = false)
                file.parentFile?.mkdirs()
                zip.getInputStream(entry).use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }

        val properties = resourceFile(PROPERTIES_PATH, copy = true)
        if (!properties.exists()) throw PatchException("$PROPERTIES_PATH is missing from this APK")
        properties.writeBytes(PropertiesDat.disableObb(properties.readBytes()))

        VerifySignatureFingerprint.method.replaceBodyWithStub()
        emptyExpansionDownloader()
        document("AndroidManifest.xml").use { ExpansionDownloaderManifest.strip(it) }
    }
}

internal fun emptyExpansionDownloader() {
    rewriteExpansionHelpers()
    nopAllReferencesTo(setOf(HELPERS_LOG))
    val doomed = collectSdkPrefixTypes(
        listOf(EXPANSION_PREFIX to EMPTIED_EXPANSION_CLASSES),
        KEPT_EXPANSION_TYPES,
    ).toSet()
    requireNoRefsTo(doomed, KEPT_EXPANSION_TYPES)
    removeSdkPrefixes(listOf(EXPANSION_PREFIX to EMPTIED_EXPANSION_CLASSES), KEPT_EXPANSION_TYPES)
}

/**
 * `GetProperty` still reads `OBB_ENABLED`. `doesFileExist` keeps `File.exists` so
 * [skipExpansionSizeCheck] can return that result. The other Helpers methods named
 * `Constants` and the downloader impl; stub them so those types can be deleted.
 */
private fun rewriteExpansionHelpers() {
    skipExpansionSizeCheck(ExpansionFileExistsFingerprint.method)
    val c = mutableClassDefBy(HELPERS)
    var count = 0
    for (method in c.methods.toList()) {
        if (method.name in HELPERS_KEEP_METHODS || method.implementation == null) continue
        method.replaceBodyWithStub()
        count++
    }
    if (count != HELPERS_STUBBED_METHODS) {
        throw PatchException("$HELPERS expected $HELPERS_STUBBED_METHODS methods to stub, found $count")
    }
}

/** Return File.exists() and skip the expansion size check. */
internal fun skipExpansionSizeCheck(method: MutableMethod) {
    val exists = ExpansionFileExistsFingerprint.instructionMatches[0]
    val move = method.getInstruction(exists.index + 1)
    if (move.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("${method.name}: expected move-result after File.exists")
    }
    val dest = (move as OneRegisterInstruction).registerA
    method.addInstruction(exists.index + 2, "return v$dest")
}

internal fun remapObbEntry(name: String): String {
    val normalized = name.replace('\\', '/')
    if (normalized.startsWith("/") || normalized.split('/').any { it == ".." }) {
        throw PatchException("OBB entry has an unsafe path: $name")
    }
    if (normalized.startsWith(OBB_LIB_PREFIX) && normalized.endsWith(".so")) {
        return "lib/armeabi-v7a/" + normalized.removePrefix(OBB_LIB_PREFIX)
    }
    return normalized
}
