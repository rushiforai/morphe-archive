package me.toidicakhia.patches.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import java.io.InputStream
import java.nio.ByteBuffer
import java.util.Base64

/**
 * PairIP 2.x startup VM metadata. The VM writes these static `String` fields
 * at runtime; the patches bake the captured values into the dex as field
 * initial values so the app does not need the native interpreter.
 */
internal data class PairIpVmString(
    val type: String,
    val name: String,
    val value: String,
)

internal const val PAIRIP_PACKAGE_PREFIX = "Lcom/pairip/"

private const val IAP_HEADER_0 = 0x00
private const val IAP_HEADER_1 = 'I'.code
private const val IAP_HEADER_2 = 'A'.code
private const val IAP_HEADER_3 = 'P'.code
private const val IAP_HEADER_4 = 0x02

/** Minimum DEX header size in bytes. */
private const val DEX_HEADER_SIZE = 112

/** PairIP 2.x wraps VM-extracted methods in `L<original>$c<digits>;` classes. */
private val BRIDGE_CLASS_NAME = Regex("""^(L.+)\${'$'}c\d+;$""")

/** Random top-level asset names that carry PairIP VM programs. */
internal val PAIRIP_RANDOM_ASSET_NAME = Regex("""^[A-Za-z0-9+/_-]{8,40}$""")

// ---------------------------------------------------------------------------
// PairIP entry points (generic; class names are not obfuscated by PairIP)
// ---------------------------------------------------------------------------

internal object PairIpUniversalSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

internal object PairIpUniversalVmStaticInitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
)

internal object PairIpUniversalVmInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

internal object PairIpUniversalStartupLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    parameters = emptyList(),
    returnType = "V",
)

/** Class markers that identify a PairIP-protected APK. */
internal val PAIRIP_CLASS_MARKERS = listOf(
    "Lcom/pairip/SignatureCheck;",
    "Lcom/pairip/VMRunner;",
    "Lcom/pairip/StartupLauncher;",
    "Lcom/pairip/application/Application;",
    "Lcom/pairip/licensecheck/LicenseClient;",
    "Lcom/pairip/licensecheck/LicenseActivity;",
)

// ---------------------------------------------------------------------------
// VM string resources (`pairip/vm-strings/<package>.tsv`)
// ---------------------------------------------------------------------------

internal object PairIpResources

internal fun parsePairIpVmStrings(lines: Sequence<String>): List<PairIpVmString> =
    lines.filter { it.isNotBlank() }.map { line ->
        val parts = line.split('\t')
        require(parts.size == 3) { "Malformed PairIP VM string row: $line" }
        PairIpVmString(
            type = parts[0],
            name = parts[1],
            value = String(Base64.getDecoder().decode(parts[2]), Charsets.UTF_8),
        )
    }.toList()

internal fun loadPairIpVmStrings(input: InputStream?): List<PairIpVmString>? =
    input?.bufferedReader(Charsets.UTF_8)?.useLines { parsePairIpVmStrings(it) }

internal fun loadBundledPairIpVmStrings(packageName: String): List<PairIpVmString>? =
    loadPairIpVmStrings(
        PairIpResources::class.java.getResourceAsStream(
            "/pairip/vm-strings/$packageName.tsv",
        ),
    )

// ---------------------------------------------------------------------------
// PairIP 2.x VM bridge classes embedded in IAP program assets
// ---------------------------------------------------------------------------

/**
 * Extracts embedded DEX files from a PairIP 2.x IAP program asset.
 *
 * The asset starts with the 5-byte IAP header (`\0IAP\2`) and embeds one or
 * more regular DEX files; each DEX is located by its `dex\n` magic and uses
 * the header's `file_size` field at offset 32 as its length.
 */
internal fun extractPairIpEmbeddedDexes(assetBytes: ByteArray): List<ByteArray> {
    if (assetBytes.size < DEX_HEADER_SIZE + 5) return emptyList()
    if (!hasIapHeader(assetBytes)) return emptyList()

    val result = mutableListOf<ByteArray>()
    var index = 5
    while (index <= assetBytes.size - DEX_HEADER_SIZE) {
        if (hasDexMagic(assetBytes, index)) {
            val size = readIntLe(assetBytes, index + 32)
            if (size in DEX_HEADER_SIZE..(assetBytes.size - index)) {
                val candidate = assetBytes.copyOfRange(index, index + size)
                try {
                    DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(candidate))
                    result.add(candidate)
                } catch (_: Throwable) {
                    // Not a valid DEX (false magic match inside VM bytecode).
                }
            }
        }
        index++
    }
    return result
}

private fun hasIapHeader(bytes: ByteArray): Boolean =
    bytes[0].toInt() == IAP_HEADER_0 &&
        bytes[1].toInt() == IAP_HEADER_1 &&
        bytes[2].toInt() == IAP_HEADER_2 &&
        bytes[3].toInt() == IAP_HEADER_3 &&
        bytes[4].toInt() == IAP_HEADER_4

private fun hasDexMagic(bytes: ByteArray, offset: Int): Boolean =
    bytes[offset].toInt() == 'd'.code &&
        bytes[offset + 1].toInt() == 'e'.code &&
        bytes[offset + 2].toInt() == 'x'.code &&
        bytes[offset + 3].toInt() == '\n'.code

private fun readIntLe(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or
        ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
        ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
        ((bytes[offset + 3].toInt() and 0xFF) shl 24)

/** Parses the PairIP bridge classes (`...$c<digits>`) out of one IAP asset. */
internal fun extractPairIpBridgeClasses(assetBytes: ByteArray): List<ClassDef> {
    val classes = mutableListOf<ClassDef>()
    for (dexBytes in extractPairIpEmbeddedDexes(assetBytes)) {
        val dex = try {
            DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(dexBytes))
        } catch (_: Throwable) {
            continue
        }
        classes += dex.classes.filter { BRIDGE_CLASS_NAME.matches(it.type) }
    }
    return classes
}

/** Returns the original class descriptor for a `...$c<digits>;` bridge class. */
internal fun pairIpBridgeTargetType(bridgeType: String): String? =
    BRIDGE_CLASS_NAME.matchEntire(bridgeType)?.let { it.groupValues[1] + ";" }

// ---------------------------------------------------------------------------
// VM string holders
// ---------------------------------------------------------------------------

/**
 * Returns true when the dex contains classes that look like PairIP VM
 * string junk holders: public `Object` subclasses with no methods and only
 * uninitialized `public static` `String` fields (at least [minFields]).
 */
internal fun hasPairIpStringHolders(minFields: Int = 8): Boolean {
    var found = false
    classDefForEach { classDef ->
        if (found) return@classDefForEach
        if (classDef.superclass != "Ljava/lang/Object;") return@classDefForEach
        if (classDef.accessFlags != (0x1)) return@classDefForEach
        if (classDef.methods.any()) return@classDefForEach
        val fields = classDef.fields.toList()
        if (fields.size < minFields) return@classDefForEach
        if (fields.all(::isPairIpStringHolderField)) found = true
    }
    return found
}

private fun isPairIpStringHolderField(field: Field): Boolean =
    field.name != "" &&
        field.accessFlags == 0x9 &&
        field.type == "Ljava/lang/String;" &&
        field.initialValue == null

/** Reads `StartupLauncher.startupProgramName` when the class is present. */
internal fun pairIpStartupProgramName(): String? {
    val launcher = classDefByOrNull("Lcom/pairip/StartupLauncher;") ?: return null
    val field = launcher.staticFields.firstOrNull { it.name == "startupProgramName" } ?: return null
    return (field.initialValue as? StringEncodedValue)?.value?.takeIf { it.isNotBlank() }
}

// ---------------------------------------------------------------------------
// Patch-time helpers shared by the universal and app-specific PairIP patches
// ---------------------------------------------------------------------------

private fun readPairIpAsset(entry: String): ByteArray? = try {
    val file = resourceFile(entry, copy = true)
    if (file.isFile) file.readBytes() else null
} catch (_: Throwable) {
    null
}

/**
 * Finds the PairIP 2.x startup asset and reads its embedded bridge classes.
 *
 * [pairIpStartupProgramName] (from `StartupLauncher.startupProgramName`)
 * points at the exact asset; PairIP also stores other VM programs under
 * random-named top-level assets, so those are scanned as a fallback. The
 * asset is read from the APK being patched, so no bridge dex needs to be
 * bundled with the patch.
 */
internal fun findPairIpBridgeClasses(): List<ClassDef> {
    val candidates = LinkedHashSet<String>()
    pairIpStartupProgramName()?.let { candidates.add("assets/$it") }
    listApkEntries("assets/").forEach { entry ->
        val name = entry.removePrefix("assets/")
        if (!name.contains('/') && PAIRIP_RANDOM_ASSET_NAME.matches(name)) {
            candidates.add(entry)
        }
    }
    for (entry in candidates) {
        val bytes = readPairIpAsset(entry) ?: continue
        val classes = extractPairIpBridgeClasses(bytes)
        if (classes.isNotEmpty()) return classes
    }
    return emptyList()
}

/**
 * Replaces the reflective PairIP stubs of the app lifecycle methods with the
 * real method bodies from the VM bridge classes. The bridge method is static
 * with the original instance as its first parameter, so its registers map
 * 1:1 onto the original instance method (`p0` is `this`).
 */
internal fun restorePairIpBridgeMethods(bridgeClasses: List<ClassDef>, patchName: String) {
    val failures = mutableListOf<String>()
    var restored = 0

    for (bridgeClass in bridgeClasses) {
        val targetType = pairIpBridgeTargetType(bridgeClass.type) ?: continue
        val targetClass = mutableClassDefByOrNull(targetType)
        if (targetClass == null) {
            failures.add("${bridgeClass.type} (target class $targetType not found)")
            continue
        }
        for (bridgeMethod in bridgeClass.methods) {
            if (bridgeMethod.name.startsWith("<")) continue
            val bridgeParams = bridgeMethod.parameterTypes.map { it.toString() }
            if (bridgeParams.isEmpty() || bridgeParams.first() != targetType) continue
            val bridgeImpl = bridgeMethod.implementation ?: continue
            val originalParams = bridgeParams.drop(1)

            val original = targetClass.methods.firstOrNull { method ->
                method.name == bridgeMethod.name &&
                    method.returnType == bridgeMethod.returnType &&
                    method.parameterTypes.map { it.toString() } == originalParams
            }
            if (original == null) {
                failures.add("$targetType->${bridgeMethod.name}(${originalParams.joinToString("")})${bridgeMethod.returnType}")
                continue
            }

            val replacement = ImmutableMethod(
                original.definingClass,
                original.name,
                original.parameters,
                original.returnType,
                original.accessFlags,
                original.annotations,
                original.hiddenApiRestrictions,
                ImmutableMethodImplementation.of(bridgeImpl),
            ).toMutable()
            targetClass.methods.remove(original)
            targetClass.methods.add(replacement)
            restored++
        }
    }

    if (failures.isNotEmpty()) {
        throw PatchException(
            "$patchName: could not restore ${failures.size} PairIP VM bridge method(s): " +
                failures.joinToString(),
        )
    }
    if (restored == 0) {
        throw PatchException(
            "$patchName: PairIP VM bridge classes were found but no bridge method matched the app dex.",
        )
    }
}

/** Writes the captured PairIP VM strings into their static dex fields. */
internal fun bakePairIpVmStrings(strings: List<PairIpVmString>, patchName: String) {
    strings.groupBy { it.type }.forEach { (type, entries) ->
        val mutableClass = mutableClassDefByOrNull(type)
            ?: throw PatchException("$patchName: PairIP VM string holder class not found: $type")
        entries.forEach { entry ->
            val field = mutableClass.fields.firstOrNull { it.name == entry.name }
                ?: throw PatchException("$patchName: PairIP VM string field not found: $type->${entry.name}")
            field.initialValue = MutableStringEncodedValue(ImmutableStringEncodedValue(entry.value))
        }
    }
}
