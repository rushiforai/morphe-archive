/*
 * PairipPatches.kt - gemeinsame PairIP-Entfernung für alle Morphe-Patches.
 *
 * Portiert und zusammengeführt aus:
 *   - sjshb57/Pairip-Patches (S_RemovePairipPatch, S_RestoreExtractedMethodsPatch,
 *     S_InlineCallWrappersPatch, S_ReferenceChecks, S_FixPairipManifestPatch,
 *     S_RemovePairipResourcePatch, S_ClassReferenceIndex)
 *   - hxreborn/morphe-patches (H_RemovePairipVirtualizationPatch, H_Fingerprints,
 *     H_PairipMethods, H_VirtualizedMethods, H_NativeLibraryKey, H_ElfImage)
 *
 * Alle Funktionen sind top-level und mit "pairip" bzw. "Pairip" benannt, damit
 * jeder App-Patch sie direkt ausführen oder eigene Fingerprints daraus bauen kann.
 */
package at.libmatti.morphe.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.BasicAnnotation
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodHandleReference
import com.android.tools.smali.dexlib2.iface.reference.MethodProtoReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.EncodedValue
import com.android.tools.smali.dexlib2.iface.value.EnumEncodedValue
import com.android.tools.smali.dexlib2.iface.value.FieldEncodedValue
import com.android.tools.smali.dexlib2.iface.value.MethodEncodedValue
import com.android.tools.smali.dexlib2.iface.value.MethodHandleEncodedValue
import com.android.tools.smali.dexlib2.iface.value.MethodTypeEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.iface.value.TypeEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.Opcodes
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.function.Supplier

/* =====================================================================
 * Konstanten
 * ===================================================================== */

const val PAIRIP_PREFIX = "Lcom/pairip/"
const val PAIRIP_JAVA_PREFIX = "com.pairip."
const val PAIRIP_APPLICATION_CLASS = "Lcom/pairip/application/Application;"
const val PAIRIP_STARTUP_LAUNCHER_CLASS = "Lcom/pairip/StartupLauncher;"
const val PAIRIP_VM_RUNNER_CLASS = "Lcom/pairip/VMRunner;"
const val PAIRIP_OBJECT_CLASS = "Lcom/aantik/vmrunnerlogger/Object;"
const val PAIRIP_OBJECT_PACKAGE_PREFIX = "Lcom/aantik/vmrunnerlogger/"
const val PAIRIP_LICENSE_CLIENT_CLASS = "Lcom/pairip/licensecheck/LicenseClient;"
const val PAIRIP_LICENSE_PREFIX = "Lcom/pairip/licensecheck/"
const val PAIRIP_SIGNATURE_CLASS = "Lcom/pairip/SignatureCheck;"
const val PAIRIP_ASSET_SPLITS_XML = "res/xml/splits0.xml"
const val PAIRIP_EXTENSION_CLASS = "Lat/libmatti/netflixed/morphe/PairipMethods;"
const val PAIRIP_STRING_TYPE = "Ljava/lang/String;"
const val PAIRIP_METHOD_TYPE = "Ljava/lang/reflect/Method;"
const val PAIRIP_RUNTIME_LIBRARY = "libpairipcore.so"
const val PAIRIP_ASSET_MAGIC_HEX = "0049415002"

val PAIRIP_ASSET_MAGIC = byteArrayOf(0x00, 0x49, 0x41, 0x50, 0x02)
val PAIRIP_RESTORE_SOURCE_CLASSES = setOf(
    PAIRIP_APPLICATION_CLASS,
    PAIRIP_STARTUP_LAUNCHER_CLASS,
    PAIRIP_OBJECT_CLASS,
)
val PAIRIP_HOISTED_TYPES = setOf(PAIRIP_STRING_TYPE, PAIRIP_METHOD_TYPE)

/* =====================================================================
 * Fingerprints - direkt von jedem Patch verwendbar
 * ===================================================================== */

object PairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT_CLASS,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

object PairipVMRunnerStaticInitializerFingerprint : Fingerprint(
    definingClass = PAIRIP_VM_RUNNER_CLASS,
    name = "<clinit>",
)

object PairipVMRunnerInvokeFingerprint : Fingerprint(
    definingClass = PAIRIP_VM_RUNNER_CLASS,
    name = "invoke",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

object PairipVMRunnerExecuteVMFingerprint : Fingerprint(
    definingClass = PAIRIP_VM_RUNNER_CLASS,
    name = "executeVM",
    parameters = listOf("[B", "[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

object PairipVMRunnerSetContextFingerprint : Fingerprint(
    definingClass = PAIRIP_VM_RUNNER_CLASS,
    name = "setContext",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

object PairipStartupLauncherLaunchFingerprint : Fingerprint(
    definingClass = PAIRIP_STARTUP_LAUNCHER_CLASS,
    name = "launch",
    returnType = "V",
    parameters = emptyList(),
)

object PairipAttachBaseContextFingerprint : Fingerprint(
    definingClass = PAIRIP_APPLICATION_CLASS,
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/* =====================================================================
 * Zustand (pro Patch-Lauf über resetPairipState() zurücksetzen)
 * ===================================================================== */

private val pairipRecoveredDexes = mutableListOf<ByteArray>()
private val pairipRecoveredStringHolders = mutableSetOf<String>()
private val pairipRecoveredMethodHolders = mutableSetOf<String>()
private val pairipRestoredHostTypes = mutableSetOf<String>()
private var pairipOriginalApplicationTypeValue: String? = null
private var pairipPackedDetected: Boolean? = null

fun resetPairipState() {
    pairipRecoveredDexes.clear()
    pairipRecoveredStringHolders.clear()
    pairipRecoveredMethodHolders.clear()
    pairipRestoredHostTypes.clear()
    pairipOriginalApplicationTypeValue = null
    pairipPackedDetected = null
}

/** Vom letzten extrahierten Durchlauf. */
fun recoveredPairipDexes(): List<ByteArray> = pairipRecoveredDexes.toList()

/** Host-Klassen, in die $c-Methoden zurückgebaut wurden. */
fun restoredPairipHostTypes(): Set<String> = pairipRestoredHostTypes.toSet()

/* =====================================================================
 * Erkennung
 * ===================================================================== */

fun pairipClassTypes(): List<String> {
    val types = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(PAIRIP_PREFIX)) types += classDef.type
    }
    return types
}

fun isPairipPresent(): Boolean {
    if (pairipClassTypes().isNotEmpty()) return true
    if (pairipAssetEntries().isNotEmpty()) return true
    return pairipHasRuntimeLibrary()
}

fun pairipHasRuntimeLibrary(): Boolean =
    resourceFile("lib").listFiles { file -> file.isDirectory }
        ?.any { architecture -> architecture.resolve(PAIRIP_RUNTIME_LIBRARY).exists() } == true

fun isPairipPacked(): Boolean {
    pairipPackedDetected?.let { return it }
    val packed = pairipHasRuntimeLibrary()
    pairipPackedDetected = packed
    return packed
}

fun isPairipAssetBytes(bytes: ByteArray): Boolean =
    bytes.size >= PAIRIP_ASSET_MAGIC.size &&
        bytes.copyOf(PAIRIP_ASSET_MAGIC.size).contentEquals(PAIRIP_ASSET_MAGIC)

fun isPairipAsset(path: String): Boolean {
    val file = resourceFile(path)
    if (!file.exists() || !file.isFile) return false
    val header = ByteArray(PAIRIP_ASSET_MAGIC.size)
    return file.inputStream().use { input ->
        var offset = 0
        while (offset < header.size) {
            val count = input.read(header, offset, header.size - offset)
            if (count <= 0) return@use false
            offset += count
        }
        header.contentEquals(PAIRIP_ASSET_MAGIC)
    }
}

fun pairipAssetEntries(): List<String> =
    listApkEntries("assets/").filter(::isPairipAsset)

/* =====================================================================
 * Eingebettete Dex-Dateien wiederherstellen (PairIP Assets)
 * ===================================================================== */

private const val DEX_HEADER_SIZE = 112
private const val DEX_FILE_SIZE_OFFSET = 32
private val DEX_MAGIC = "dex\n".toByteArray(Charsets.US_ASCII)

fun recoverEmbeddedPairipDex(asset: ByteArray): ByteArray? {
    if (asset.size < PAIRIP_ASSET_MAGIC.size) return null
    if (!isPairipAssetBytes(asset)) return null
    val dexOffset = asset.indexOfPairipSequence(DEX_MAGIC)
    if (dexOffset < 0) return null
    val available = asset.size - dexOffset
    check(available >= DEX_HEADER_SIZE) { "Embedded PairIP dex header is truncated" }
    val dexSize = ByteBuffer.wrap(asset, dexOffset + DEX_FILE_SIZE_OFFSET, 4)
        .order(ByteOrder.LITTLE_ENDIAN).int
    check(dexSize in DEX_HEADER_SIZE..available) {
        "Embedded PairIP dex declares $dexSize bytes but the asset holds only $available from the dex offset"
    }
    return asset.copyOfRange(dexOffset, dexOffset + dexSize)
}

private fun ByteArray.indexOfPairipSequence(sequence: ByteArray): Int {
    if (sequence.isEmpty() || size < sequence.size) return -1
    outer@ for (start in 0..size - sequence.size) {
        for (offset in sequence.indices) {
            if (this[start + offset] != sequence[offset]) continue@outer
        }
        return start
    }
    return -1
}

/** Liest alle PairIP-Assets und merkt die enthaltenen Dex-Dateien. */
fun extractPairipEmbeddedDexes(paths: List<String> = pairipAssetEntries()): List<ByteArray> {
    val result = mutableListOf<ByteArray>()
    paths.forEach { path ->
        val bytes = resourceFile(path).readBytes()
        recoverEmbeddedPairipDex(bytes)?.let(result::add)
    }
    return result
}

/** Für extendWithAll { pairipDexSuppliers() }. */
fun pairipDexSuppliers(): List<Supplier<InputStream>> =
    pairipRecoveredDexes.map { dex -> Supplier { ByteArrayInputStream(dex) as InputStream } }

/**
 * Extrahiert PairIP-Dex-Dateien und hängt sie als zusätzliche Dexen an die APK.
 * Andere Patches können `dependsOn(pairipMergeDexPatch)` setzen und danach
 * `$c...`-Klassen normal über classDefByOrNull erreichen.
 */
val pairipExtractDexPatch = patch {
    execute {
        resetPairipState()
        pairipRecoveredDexes += extractPairipEmbeddedDexes()
    }
}

val pairipMergeDexPatch = patch {
    dependsOn(pairipExtractDexPatch)
    extendWithAll { pairipDexSuppliers() }
}

/* =====================================================================
 * Referenzindex (verhindert das Löschen noch benutzter Klassen)
 * ===================================================================== */

class PairipClassReferenceIndex(
    private val incoming: Map<String, Set<String>>,
) {
    fun isReferencedOutside(type: String, ignoredTypes: Set<String>): Boolean =
        incoming[type]?.any { it != type && it !in ignoredTypes } == true

    fun removableSubset(
        candidates: Set<String>,
        ignoredTypes: Set<String> = emptySet(),
    ): Set<String> {
        val remaining = candidates.toMutableSet()
        while (remaining.isNotEmpty()) {
            val ignored = ignoredTypes + remaining
            val blocked = remaining.filter { isReferencedOutside(it, ignored) }
            if (blocked.isEmpty()) break
            remaining.removeAll(blocked.toSet())
        }
        return remaining
    }
}

fun pairipClassReferenceIndex(candidates: Set<String>): PairipClassReferenceIndex {
    val incoming = HashMap<String, MutableSet<String>>()
    if (candidates.isEmpty()) return PairipClassReferenceIndex(incoming)

    val javaNames = candidates.associateBy { it.removePrefix("L").removeSuffix(";").replace('/', '.') }
    fun record(source: String, target: String) {
        val type = target.trimStart('[')
        if (type != source && type in candidates) {
            incoming.getOrPut(type) { HashSet() }.add(source)
        }
    }
    pairipScanReferences(
        onType = ::record,
        onString = { source, value ->
            javaNames[value]?.let { record(source, it) }
            var start = value.indexOf('L')
            while (start >= 0) {
                val end = value.indexOf(';', start + 1)
                if (end < 0) break
                record(source, value.substring(start, end + 1))
                start = value.indexOf('L', start + 1)
            }
        },
    )
    return PairipClassReferenceIndex(incoming)
}

fun pairipReferencedMethods(candidates: Set<MethodReference>): Set<MethodReference> {
    if (candidates.isEmpty()) return emptySet()
    val referenced = HashSet<MethodReference>()
    pairipScanReferences(onMethod = { _, method ->
        if (method in candidates) referenced += method
    })
    return referenced
}

private fun pairipScanReferences(
    onType: (String, String) -> Unit = { _, _ -> },
    onMethod: (String, MethodReference) -> Unit = { _, _ -> },
    onString: (String, String) -> Unit = { _, _ -> },
) {
    classDefForEach { classDef ->
        val source = classDef.type
        val visitor = PairipReferenceVisitor(
            type = { onType(source, it) },
            method = { onMethod(source, it) },
            text = { onString(source, it) },
        )
        classDef.superclass?.let(visitor.type)
        classDef.interfaces.forEach(visitor.type)
        classDef.annotations.forEach(visitor::annotation)
        classDef.fields.forEach { field ->
            visitor.type(field.type)
            field.annotations.forEach(visitor::annotation)
            field.initialValue?.let(visitor::encoded)
        }
        classDef.methods.forEach { method ->
            visitor.type(method.returnType)
            method.parameterTypes.forEach { visitor.type(it.toString()) }
            method.annotations.forEach(visitor::annotation)
            method.parameters.forEach { parameter ->
                parameter.annotations.forEach(visitor::annotation)
            }
            method.implementation?.let { implementation ->
                implementation.tryBlocks.forEach { block ->
                    block.exceptionHandlers.forEach { handler ->
                        handler.exceptionType?.let(visitor.type)
                    }
                }
                implementation.instructions.forEach { instruction ->
                    if (instruction is ReferenceInstruction) visitor.reference(instruction.reference)
                    if (instruction is DualReferenceInstruction) visitor.reference(instruction.reference2)
                }
            }
        }
    }
}

private class PairipReferenceVisitor(
    val type: (String) -> Unit,
    private val method: (MethodReference) -> Unit,
    private val text: (String) -> Unit,
) {
    fun reference(ref: Reference) {
        when (ref) {
            is TypeReference -> type(ref.type)
            is FieldReference -> {
                type(ref.definingClass)
                type(ref.type)
            }
            is MethodReference -> {
                method(ref)
                type(ref.definingClass)
                type(ref.returnType)
                ref.parameterTypes.forEach { type(it.toString()) }
            }
            is MethodProtoReference -> {
                type(ref.returnType)
                ref.parameterTypes.forEach { type(it.toString()) }
            }
            is MethodHandleReference -> reference(ref.memberReference)
            is CallSiteReference -> {
                reference(ref.methodHandle)
                reference(ref.methodProto)
                ref.extraArguments.forEach(::encoded)
            }
            is StringReference -> text(ref.string)
        }
    }

    fun annotation(value: BasicAnnotation) {
        type(value.type)
        value.elements.forEach { encoded(it.value) }
    }

    fun encoded(value: EncodedValue) {
        when (value) {
            is TypeEncodedValue -> type(value.value)
            is FieldEncodedValue -> reference(value.value)
            is EnumEncodedValue -> reference(value.value)
            is MethodEncodedValue -> reference(value.value)
            is MethodTypeEncodedValue -> reference(value.value)
            is MethodHandleEncodedValue -> reference(value.value)
            is StringEncodedValue -> text(value.value)
            is AnnotationEncodedValue -> annotation(value)
            is ArrayEncodedValue -> value.value.forEach(::encoded)
        }
    }
}

/* =====================================================================
 * Hoisted String-/Method-Felder (hxreborn TSV-Variante)
 * ===================================================================== */

data class PairipHoistedField(
    val type: String,
    val className: String,
    val fieldName: String,
    val value: String,
    val assignedByApp: Boolean = false,
)

private const val PAIRIP_ENCODING_STRING = "string"
private const val PAIRIP_ENCODING_METHOD = "method"
private const val PAIRIP_ENCODING_ASSIGNED = "assigned"
private const val PAIRIP_ENCODING_HASHED = "hash"

fun parsePairipFieldTable(text: String): List<String> =
    text.lines().map { it.trimEnd('\r') }.filter { it.isNotEmpty() }

private fun String.pairipUnescape(): String {
    val source = this
    return buildString {
        var index = 0
        while (index < source.length) {
            val character = source[index++]
            if (character != '\\' || index == source.length) {
                append(character)
                continue
            }
            when (val escaped = source[index++]) {
                'n' -> append('\n')
                'r' -> append('\r')
                't' -> append('\t')
                else -> append(escaped)
            }
        }
    }
}

private fun String.pairipClassDescriptor() = "L${replace('.', '/')};"

private fun pairipFindDexStrings(dexFiles: List<ByteArray>, hashes: Set<Long>): Map<Long, Set<String>> {
    val found = mutableMapOf<Long, MutableSet<String>>()
    if (hashes.isEmpty()) return found
    val digest = MessageDigest.getInstance("SHA-256")
    dexFiles.forEach { dexFile ->
        DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(dexFile)).stringReferences.forEach { reference ->
            val prefix = ByteBuffer.wrap(digest.digest(reference.string.toByteArray(Charsets.UTF_8))).long
            if (prefix in hashes) found.getOrPut(prefix) { mutableSetOf() } += reference.string
        }
    }
    return found
}

fun resolvePairipHoistedFields(
    tableName: String,
    rows: List<String>,
    dexFiles: List<ByteArray>,
): List<PairipHoistedField> {
    val columns = rows.map { it.split('\t', limit = 4) }
    val dexStrings = pairipFindDexStrings(
        dexFiles,
        columns.filter { it[0] == PAIRIP_ENCODING_HASHED }
            .map { it[3].toULong(16).toLong() }.toSet(),
    )
    return columns.map { (encoding, className, fieldName, value) ->
        when (encoding) {
            "string" -> PairipHoistedField(PAIRIP_STRING_TYPE, className, fieldName, value.pairipUnescape())
            "method" -> PairipHoistedField(PAIRIP_METHOD_TYPE, className, fieldName, value.pairipUnescape())
            PAIRIP_ENCODING_ASSIGNED -> PairipHoistedField(value, className, fieldName, "", assignedByApp = true)
            PAIRIP_ENCODING_HASHED -> {
                val matches = dexStrings[value.toULong(16).toLong()].orEmpty()
                check(matches.size == 1) {
                    "$className.$fieldName: ${matches.size} strings in the app's dex match hash $value in $tableName"
                }
                PairipHoistedField(PAIRIP_STRING_TYPE, className, fieldName, matches.single())
            }
            else -> throw IllegalStateException("Unknown encoding $encoding in $tableName")
        }
    }
}

private fun MutableMethodImplementation.addPairipStringAssignment(
    classDescriptor: String,
    field: PairipHoistedField,
) {
    addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(field.value)))
    addInstruction(
        BuilderInstruction21c(
            Opcode.SPUT_OBJECT,
            0,
            ImmutableFieldReference(classDescriptor, field.fieldName, PAIRIP_STRING_TYPE),
        ),
    )
}

private fun MutableMethodImplementation.addPairipMethodBinding(
    classDescriptor: String,
    field: PairipHoistedField,
) {
    val signature = field.value.substringBefore('(').substringAfterLast(' ')
    val targetClass = signature.substringBeforeLast('.')
    val targetMethod = signature.substringAfterLast('.')
    val parameters = field.value.substringAfter('(').substringBeforeLast(')')

    addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(targetClass)))
    addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(targetMethod)))
    addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference(parameters)))
    addInstruction(
        BuilderInstruction35c(
            Opcode.INVOKE_STATIC,
            3,
            0,
            1,
            2,
            0,
            0,
            ImmutableMethodReference(
                PAIRIP_EXTENSION_CLASS,
                "find",
                listOf(PAIRIP_STRING_TYPE, PAIRIP_STRING_TYPE, PAIRIP_STRING_TYPE),
                PAIRIP_METHOD_TYPE,
            ),
        ),
    )
    addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3))
    addInstruction(
        BuilderInstruction21c(
            Opcode.SPUT_OBJECT,
            3,
            ImmutableFieldReference(classDescriptor, field.fieldName, PAIRIP_METHOD_TYPE),
        ),
    )
}

/**
 * Schreibt für alle Holder-Klassen ein <clinit>, das String-Felder setzt und
 * Method-Felder über PairipMethods.find(...) bindet.
 */
fun restorePairipHoistedFields(fields: List<PairipHoistedField>): Int {
    val table = fields.groupBy { it.className.pairipClassDescriptor() }
    var restored = 0

    table.forEach { (classDescriptor, records) ->
        val classDef = mutableClassDefByOrNull(classDescriptor) ?: return@forEach
        val staticFields = classDef.staticFields.map { it.name }.toSet()
        val hoistedFields = classDef.staticFields
            .filter { it.initialValue == null && it.type in PAIRIP_HOISTED_TYPES }
            .associate { it.name to it.type }
        val recordedFields = records.associate { it.fieldName to it.type }

        check(recordedFields.size == records.size) { "$classDescriptor has duplicate rows in PairIP table" }
        check(recordedFields.keys.containsAll(hoistedFields.keys) && staticFields.containsAll(recordedFields.keys)) {
            "$classDescriptor does not match PairIP table: " +
                "not in the table ${hoistedFields.keys - recordedFields.keys}, " +
                "not in the app ${recordedFields.keys - staticFields}"
        }

        val assignments = records.filter { it.fieldName in hoistedFields && !it.assignedByApp }
        if (assignments.isEmpty()) return@forEach

        check(classDef.directMethods.none { it.name == "<clinit>" }) {
            "$classDescriptor already has a static initializer"
        }

        val implementation = MutableMethodImplementation(4)
        assignments.forEach { field ->
            if (field.type == PAIRIP_METHOD_TYPE) {
                implementation.addPairipMethodBinding(classDescriptor, field)
            } else {
                implementation.addPairipStringAssignment(classDescriptor, field)
            }
        }
        implementation.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))

        classDef.directMethods.add(
            ImmutableMethod(
                classDescriptor,
                "<clinit>",
                emptyList<ImmutableMethodParameter>(),
                "V",
                AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                implementation,
            ).toMutable(),
        )
        restored += assignments.size
    }
    return restored
}

fun restorePairipHoistedFieldTable(
    tableName: String,
    rows: List<String>,
    dexFiles: List<ByteArray>,
): Int = restorePairipHoistedFields(resolvePairipHoistedFields(tableName, rows, dexFiles))

/* =====================================================================
 * String-Felder aus App-eigenen PairIP-Restore-Klassen wiederherstellen
 * (sjshb57-Variante, für Builds ohne externe TSV)
 * ===================================================================== */

private val PAIRIP_STRING_OPCODES = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)

fun collectPairipStringRestores(): Pair<Map<String, String>, Set<String>> {
    val values = LinkedHashMap<String, String>()
    val holders = LinkedHashSet<String>()

    classDefForEach { classDef ->
        if (classDef.type !in PAIRIP_RESTORE_SOURCE_CLASSES) return@classDefForEach
        classDef.methods.forEach { method ->
            val insns = method.instructionsOrNull?.toList() ?: return@forEach
            insns.forEachIndexed { index, insn ->
                if (insn.opcode !in PAIRIP_STRING_OPCODES || index + 1 >= insns.size) return@forEachIndexed
                val stringRef = (insn as? ReferenceInstruction)?.reference as? StringReference
                    ?: return@forEachIndexed
                val write = insns[index + 1]
                if (write.opcode != Opcode.SPUT_OBJECT) return@forEachIndexed
                val valueRegister = (insn as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                val targetRegister = (write as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                if (valueRegister != targetRegister) return@forEachIndexed
                val field = (write as? ReferenceInstruction)?.reference as? FieldReference
                    ?: return@forEachIndexed
                if (field.type != PAIRIP_STRING_TYPE) return@forEachIndexed

                val key = field.toString()
                val oldValue = values.putIfAbsent(key, stringRef.string)
                if (oldValue != null && oldValue != stringRef.string) {
                    throw IllegalStateException("Conflicting PairIP string values for $key")
                }
                holders += field.definingClass
            }
        }
    }
    return values to holders
}

private fun String.pairipSmaliLiteral(): String = buildString {
    for (c in this@pairipSmaliLiteral) when (c) {
        '\\' -> append("\\\\")
        '"' -> append("\\\"")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> append(c)
    }
}

fun restorePairipStringUses(stringMap: Map<String, String>, holderTypes: Set<String>) {
    if (stringMap.isEmpty()) return
    classDefForEach { classDef ->
        if (classDef.type.startsWith(PAIRIP_PREFIX) ||
            classDef.type.startsWith(PAIRIP_OBJECT_PACKAGE_PREFIX) ||
            classDef.type in PAIRIP_RESTORE_SOURCE_CLASSES ||
            classDef.type in holderTypes
        ) return@classDefForEach
        classDef.methods.forEach methods@{ method ->
            val insns = method.instructionsOrNull?.toList() ?: return@methods
            val edits = ArrayList<Triple<Int, Int, String>>()
            insns.forEachIndexed { index, insn ->
                if (insn.opcode != Opcode.SGET_OBJECT || index == 0) return@forEachIndexed
                val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    ?: return@forEachIndexed
                val value = stringMap[field.toString()] ?: return@forEachIndexed
                val previous = insns[index - 1]
                if (previous.opcode != Opcode.CONST_4 && previous.opcode != Opcode.CONST_16) return@forEachIndexed
                val register = (insn as OneRegisterInstruction).registerA
                if ((previous as? OneRegisterInstruction)?.registerA != register) return@forEachIndexed
                edits += Triple(
                    index - 1,
                    index,
                    "const-string/jumbo v$register, \"${value.pairipSmaliLiteral()}\"",
                )
            }
            if (edits.isEmpty()) return@methods
            val mutableClass = mutableClassDefByOrNull(classDef.type) ?: return@methods
            val label = "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
            val mutableMethod = mutableClass.methods.firstOrNull {
                "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == label
            } ?: return@methods
            edits.sortedByDescending { it.second }.forEach { (constIndex, sgetIndex, smali) ->
                mutableMethod.replaceInstruction(sgetIndex, smali)
                mutableMethod.removeInstruction(constIndex)
            }
        }
    }
}

private fun pairipIsDedicatedStringHolder(type: String, mappedFields: Set<String>): Boolean {
    val classDef = classDefByOrNull(type) ?: return false
    if (classDef.instanceFields.any()) return false
    if (classDef.staticFields.none()) return false
    if (classDef.staticFields.any { it.type != PAIRIP_STRING_TYPE || it.toString() !in mappedFields }) return false
    return classDef.methods.all { it.name == "<clinit>" }
}

/** Führt die sjshb57-String-Wiederherstellung komplett aus. Gibt Anzahl der Strings zurück. */
fun restorePairipStrings(): Int {
    val (stringMap, stringHolderTypes) = collectPairipStringRestores()
    val mappedStringFields = stringMap.keys
    val dedicatedHolders = stringHolderTypes.filterTo(LinkedHashSet()) {
        pairipIsDedicatedStringHolder(it, mappedStringFields)
    }
    restorePairipStringUses(stringMap, dedicatedHolders)
    pairipRecoveredStringHolders += dedicatedHolders
    return stringMap.size
}

/* =====================================================================
 * In $c<digits>-Helpern extrahierte Methoden zurückbauen
 * ===================================================================== */

private const val PAIRIP_REFLECT_INVOKE = "Ljava/lang/reflect/Method;->invoke("

fun isPairipExtractedHelperType(type: String): Boolean {
    val idx = type.lastIndexOf("\$c")
    if (idx < 0) return false
    val digits = type.substring(idx + 2).removeSuffix(";")
    return digits.isNotEmpty() && digits.all { it.isDigit() }
}

fun pairipHostTypeOfExtracted(extractedType: String): String =
    extractedType.substringBeforeLast("\$c") + ";"

fun pairipExtractedHelperTypes(): List<String> {
    val types = mutableListOf<String>()
    classDefForEach { classDef ->
        if (isPairipExtractedHelperType(classDef.type)) types += classDef.type
    }
    return types
}

/** Erkennt Methoden, die per VMRunner.invoke virtualisiert wurden. */
fun pairipVirtualizedMethodsOf(classDef: com.android.tools.smali.dexlib2.iface.ClassDef): List<com.android.tools.smali.dexlib2.iface.Method> {
    if (classDef.type.startsWith(PAIRIP_PREFIX)) return emptyList()
    return classDef.methods.filter { method ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == PAIRIP_VM_RUNNER_CLASS
        } == true
    }
}

/** Ersetzt den Body einer virtualisierten Methode durch rohen Smali. */
fun restorePairipVirtualizedMethod(hostType: String, name: String, smali: String) {
    val mutableClass = mutableClassDefBy(hostType)
    val method = mutableClass.methods.single { it.name == name }
    val isVirtualized = method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == PAIRIP_VM_RUNNER_CLASS
    } == true
    check(isVirtualized) { "$hostType->$name is not a PairIP stub in this build" }
    method.removeInstructions(0, method.instructionsOrNull?.count() ?: 0)
    method.addInstructions(0, smali)
}

/** Port von RestoreExtractedMethodsPatch: kopiert $c-Methoden in die Host-Stubs. */
fun restorePairipExtractedMethods(): Set<String> {
    val restoredHosts = LinkedHashSet<String>()

    classDefForEach { classDef ->
        if (!isPairipExtractedHelperType(classDef.type)) return@classDefForEach
        val hostType = pairipHostTypeOfExtracted(classDef.type)
        val extractedMethod = classDef.methods.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null &&
                m.parameterTypes.firstOrNull()?.toString() == hostType
        } ?: return@classDefForEach

        val originalHost = classDefByOrNull(hostType) ?: return@classDefForEach
        val hostParams = extractedMethod.parameterTypes.map { it.toString() }.drop(1)

        val originalStub = originalHost.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == extractedMethod.name &&
                m.returnType == extractedMethod.returnType &&
                m.parameterTypes.map { it.toString() } == hostParams &&
                m.implementation?.instructions?.any { insn ->
                    (insn as? ReferenceInstruction)?.reference?.toString()?.contains(PAIRIP_REFLECT_INVOKE) == true
                } == true
        } ?: return@classDefForEach

        val hostClass = mutableClassDefByOrNull(hostType) ?: return@classDefForEach
        val stub = hostClass.methods.firstOrNull {
            it == originalStub || (
                it.name == originalStub.name &&
                    it.returnType == originalStub.returnType &&
                    it.parameterTypes.map { p -> p.toString() } == hostParams
                )
        } ?: return@classDefForEach

        stub.implementation?.instructions?.forEach { insn ->
            if (insn.opcode == Opcode.SGET_OBJECT) {
                val ref = (insn as? ReferenceInstruction)?.reference
                if (ref is FieldReference && ref.type == PAIRIP_METHOD_TYPE) {
                    pairipRecoveredMethodHolders += ref.definingClass
                }
            }
        }

        val restoredMethod = ImmutableMethod(
            hostClass.type,
            stub.name,
            stub.parameters,
            stub.returnType,
            stub.accessFlags,
            extractedMethod.annotations,
            stub.hiddenApiRestrictions,
            extractedMethod.implementation,
        ).toMutable()

        hostClass.methods.remove(stub)
        hostClass.methods.add(restoredMethod)
        restoredHosts += classDef.type
        pairipRestoredHostTypes += hostType
    }

    val dedicatedHolders = pairipRecoveredMethodHolders.filterTo(LinkedHashSet()) { type ->
        val holder = classDefByOrNull(type) ?: return@filterTo false
        holder.instanceFields.none() && holder.staticFields.any() &&
            holder.staticFields.all { it.type == PAIRIP_METHOD_TYPE } &&
            holder.methods.all { it.name == "<clinit>" }
    }
    removeUnreferencedPairipClasses(restoredHosts, dedicatedHolders)
    return restoredHosts
}

private fun removeUnreferencedPairipClasses(helpers: Set<String>, holders: Set<String>) {
    val candidates = helpers + holders
    if (candidates.isEmpty()) return
    val removable = pairipClassReferenceIndex(candidates).removableSubset(candidates)
    removeClasses(helpers.intersect(removable))
    removeClasses(holders.intersect(removable))
}

/* =====================================================================
 * PairIP Call-Wrapper ($<suffix>) inline setzen
 * ===================================================================== */

private val PAIRIP_WRAPPER_NAME = Regex("""\$[A-Za-z0-9]+$""")

private val PAIRIP_INVOKE_OPCODES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE,
    Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE,
    Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
)
private val PAIRIP_MOVE_RESULT_OPCODES = setOf(
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
)
private val PAIRIP_RETURN_OPCODES = setOf(
    Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.RETURN_VOID,
)

private fun pairipRealOpcodeFor(stubInvoke: Opcode, callSiteRange: Boolean): Opcode? {
    val (base, range) = when (stubInvoke) {
        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> Opcode.INVOKE_VIRTUAL to Opcode.INVOKE_VIRTUAL_RANGE
        Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE -> Opcode.INVOKE_SUPER to Opcode.INVOKE_SUPER_RANGE
        Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> Opcode.INVOKE_DIRECT to Opcode.INVOKE_DIRECT_RANGE
        Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE -> Opcode.INVOKE_STATIC to Opcode.INVOKE_STATIC_RANGE
        Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE -> Opcode.INVOKE_INTERFACE to Opcode.INVOKE_INTERFACE_RANGE
        else -> return null
    }
    return if (callSiteRange) range else base
}

private class PairipParsedWrapper(val realOpcode: Opcode, val realTarget: MethodReference)

private fun pairipParseWrapper(ref: MethodReference): PairipParsedWrapper? {
    val classDef = classDefByOrNull(ref.definingClass) ?: return null
    val method = classDef.methods.firstOrNull { m ->
        m.name == ref.name && m.returnType == ref.returnType &&
            m.parameterTypes.map { it.toString() } == ref.parameterTypes.map { it.toString() }
    } ?: return null
    if (!AccessFlags.STATIC.isSet(method.accessFlags)) return null
    val insns = method.implementation?.instructions?.toList() ?: return null
    val invokes = insns.filter { it.opcode in PAIRIP_INVOKE_OPCODES }
    if (invokes.size != 1) return null
    val realInvoke = invokes[0]
    if (!insns.all {
            it === realInvoke || it.opcode in PAIRIP_MOVE_RESULT_OPCODES || it.opcode in PAIRIP_RETURN_OPCODES
        }) return null
    val realTarget = (realInvoke as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return PairipParsedWrapper(realInvoke.opcode, realTarget)
}

private fun pairipBuildInlined(callSite: Instruction, parsed: PairipParsedWrapper): BuilderInstruction? =
    when (callSite) {
        is BuilderInstruction35c -> {
            val newOpcode = pairipRealOpcodeFor(parsed.realOpcode, false) ?: return null
            BuilderInstruction35c(
                newOpcode,
                callSite.registerCount,
                callSite.registerC, callSite.registerD, callSite.registerE,
                callSite.registerF, callSite.registerG,
                parsed.realTarget,
            )
        }
        is BuilderInstruction3rc -> {
            val newOpcode = pairipRealOpcodeFor(parsed.realOpcode, true) ?: return null
            BuilderInstruction3rc(newOpcode, callSite.startRegister, callSite.registerCount, parsed.realTarget)
        }
        else -> null
    }

/** Inlined PairIP-Wrapper-Aufrufe in den wiederhergestellten Host-Klassen und löscht die Stubs. */
fun inlinePairipCallWrappers(hostTypes: Set<String> = pairipRestoredHostTypes): Pair<Int, Int> {
    var inlined = 0
    var removedMethods = 0
    val usedWrappers = LinkedHashSet<MethodReference>()
    val cache = HashMap<String, PairipParsedWrapper?>()

    fun resolve(insn: Instruction): PairipParsedWrapper? {
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return null
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return null
        if (!PAIRIP_WRAPPER_NAME.containsMatchIn(ref.name)) return null
        return cache.getOrPut(ref.toString()) { pairipParseWrapper(ref) }
    }

    hostTypes.forEach { type ->
        val mutableClass = mutableClassDefByOrNull(type) ?: return@forEach
        mutableClass.methods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            val replacements = ArrayList<Pair<Int, BuilderInstruction>>()
            impl.instructions.forEachIndexed { index, insn ->
                val parsed = resolve(insn) ?: return@forEachIndexed
                val newInsn = pairipBuildInlined(insn, parsed) ?: return@forEachIndexed
                replacements += index to newInsn
                usedWrappers += (insn as ReferenceInstruction).reference as MethodReference
            }
            replacements.forEach { (index, newInsn) ->
                impl.replaceInstruction(index, newInsn)
                inlined++
            }
        }
    }

    val referenced = pairipReferencedMethods(usedWrappers)
    (usedWrappers - referenced).groupBy { it.definingClass }.forEach { (classType, refs) ->
        val mutableClass = mutableClassDefByOrNull(classType) ?: return@forEach
        refs.forEach { ref ->
            val stub = mutableClass.methods.firstOrNull { m ->
                m.name == ref.name && m.returnType == ref.returnType &&
                    m.parameterTypes.map { it.toString() } == ref.parameterTypes.map { it.toString() }
            }
            if (stub != null && mutableClass.methods.remove(stub)) removedMethods++
        }
    }
    return inlined to removedMethods
}

/* =====================================================================
 * Direkte Referenzen auf PairIP aus Anwendungs-Klassen entfernen
 * ===================================================================== */

private val PAIRIP_MOVE_RESULT_OPCODES_SET = setOf(
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
)
private val PAIRIP_FIELD_GET_OPCODES = setOf(
    Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT,
    Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT,
    Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)
private val PAIRIP_FIELD_PUT_OPCODES = setOf(
    Opcode.SPUT, Opcode.SPUT_WIDE, Opcode.SPUT_OBJECT,
    Opcode.SPUT_BOOLEAN, Opcode.SPUT_BYTE, Opcode.SPUT_CHAR, Opcode.SPUT_SHORT,
    Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT,
    Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE, Opcode.IPUT_CHAR, Opcode.IPUT_SHORT,
)

private fun pairipMinimalReturnFor(returnType: String): String = when (returnType) {
    "V" -> "return-void"
    "Z", "B", "C", "S", "I", "F" -> "const/4 v0, 0x0\nreturn v0"
    "J", "D" -> "const-wide/16 v0, 0x0\nreturn-wide v0"
    else -> "const/4 v0, 0x0\nreturn-object v0"
}

private fun pairipMethodKey(method: com.android.tools.smali.dexlib2.iface.Method): String =
    "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

private fun pairipDefaultResultInstruction(opcode: Opcode, register: Int): String? {
    if (register > 255) return null
    return when (opcode) {
        Opcode.MOVE_RESULT_WIDE -> "const-wide/16 v$register, 0x0"
        Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> "const/16 v$register, 0x0"
        else -> null
    }
}

fun removePairipApplicationReferences(hasObjectRestore: Boolean = false) {
    classDefForEach { classDef ->
        if (classDef.type.startsWith(PAIRIP_PREFIX) ||
            classDef.type.startsWith(PAIRIP_OBJECT_PACKAGE_PREFIX)
        ) return@classDefForEach

        classDef.methods.toList().forEach { method ->
            val insns = method.instructionsOrNull?.toList() ?: return@forEach
            fun mutableMethod() = mutableClassDefByOrNull(classDef.type)?.methods?.firstOrNull {
                pairipMethodKey(it) == pairipMethodKey(method)
            }

            val hasVirtualizedInvoke = insns.any { insn ->
                if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@any false
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                val isVmRunnerInvoke = ref.definingClass == PAIRIP_VM_RUNNER_CLASS
                val isObjectInvoke = hasObjectRestore && ref.definingClass == PAIRIP_OBJECT_CLASS &&
                    ref.name == "invoke" && ref.returnType == "Ljava/lang/Object;" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "[Ljava/lang/Object;")
                isVmRunnerInvoke || isObjectInvoke
            }

            if (hasVirtualizedInvoke) {
                val mutable = mutableMethod() ?: return@forEach
                val count = mutable.instructionsOrNull?.count() ?: 0
                mutable.removeInstructions(0, count)
                mutable.addInstructions(0, pairipMinimalReturnFor(method.returnType))
                if (mutable.name == "<clinit>" && mutable.isOnlyReturnVoid()) {
                    mutableClassDefByOrNull(classDef.type)?.methods?.remove(mutable)
                }
                return@forEach
            }

            val remove = LinkedHashSet<Int>()
            val replacements = LinkedHashMap<Int, String>()
            insns.forEachIndexed { index, insn ->
                val ref = (insn as? ReferenceInstruction)?.reference ?: return@forEachIndexed
                if (ref is MethodReference &&
                    (ref.definingClass.startsWith(PAIRIP_PREFIX) ||
                        ref.definingClass.startsWith(PAIRIP_OBJECT_PACKAGE_PREFIX)) &&
                    insn.opcode in PAIRIP_INVOKE_OPCODES
                ) {
                    if (ref.returnType != "V" && index + 1 < insns.size &&
                        insns[index + 1].opcode in PAIRIP_MOVE_RESULT_OPCODES_SET
                    ) {
                        val moveResult = insns[index + 1]
                        val register = (moveResult as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                        val replacement = pairipDefaultResultInstruction(moveResult.opcode, register)
                            ?: return@forEachIndexed
                        replacements[index + 1] = replacement
                    }
                    remove += index
                    return@forEachIndexed
                }
                if (ref is FieldReference &&
                    (ref.definingClass.startsWith(PAIRIP_PREFIX) ||
                        ref.definingClass.startsWith(PAIRIP_OBJECT_PACKAGE_PREFIX))
                ) {
                    when (insn.opcode) {
                        in PAIRIP_FIELD_GET_OPCODES -> {
                            val register = (insn as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                            if (register > 255) return@forEachIndexed
                            replacements[index] = if (ref.type == "J" || ref.type == "D") {
                                "const-wide/16 v$register, 0x0"
                            } else {
                                "const/16 v$register, 0x0"
                            }
                        }
                        in PAIRIP_FIELD_PUT_OPCODES -> remove += index
                        else -> Unit
                    }
                }
            }

            val emptyClinit = method.name == "<clinit>" && insns.singleOrNull()?.opcode == Opcode.RETURN_VOID
            if (replacements.isEmpty() && remove.isEmpty() && !emptyClinit) return@forEach

            val mutable = mutableMethod() ?: return@forEach
            replacements.forEach { (index, smali) -> mutable.replaceInstruction(index, smali) }
            remove.sortedDescending().forEach { index -> mutable.removeInstruction(index) }
            if (mutable.name == "<clinit>" && mutable.isOnlyReturnVoid()) {
                mutableClassDefByOrNull(classDef.type)?.methods?.remove(mutable)
            }
        }
    }
}

private fun com.android.tools.smali.dexlib2.iface.Method.isOnlyReturnVoid(): Boolean {
    val insns = implementation?.instructions?.toList() ?: return false
    return insns.size == 1 && insns[0].opcode == Opcode.RETURN_VOID
}

/* =====================================================================
 * PairIP-Klassen sicher entfernen
 * ===================================================================== */

private fun pairipConstCandidates(): Set<String> {
    val result = LinkedHashSet<String>()
    classDefForEach { classDef ->
        if (classDef.superclass != "Ljava/lang/Object;") return@classDefForEach
        if (classDef.annotations.any() || classDef.methods.any() || classDef.instanceFields.any()) return@classDefForEach
        val simpleName = classDef.type.substringAfterLast('/').removeSuffix(";")
        if (simpleName.length < 24 || !simpleName.all { it in 'a'..'z' }) return@classDefForEach
        val fields = classDef.staticFields.toList()
        if (fields.size < 2) return@classDefForEach
        if (fields.all {
                it.type == "I" && AccessFlags.FINAL.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
            }) result += classDef.type
    }
    return result
}

/**
 * Entfernt PairIP-Klassen unter Berücksichtigung externer Referenzen.
 * keepLicenseCheck/keepSignatureCheck schützen die Klassen, falls spätere Patches
 * (EnablePremium, RemoveSignatureCheck) noch Fingerprints darauf anwenden.
 */
fun removePairipClasses(
    keepTypes: Set<String> = emptySet(),
    keepLicenseCheck: Boolean = false,
    keepSignatureCheck: Boolean = false,
    removeConstCandidates: Boolean = true,
): Int {
    val pairipTypes = LinkedHashSet<String>()
    val objectPackageTypes = LinkedHashSet<String>()
    classDefForEach { classDef ->
        if (classDef.type in keepTypes) return@classDefForEach
        if (keepLicenseCheck && classDef.type.startsWith(PAIRIP_LICENSE_PREFIX)) return@classDefForEach
        if (keepSignatureCheck && classDef.type == PAIRIP_SIGNATURE_CLASS) return@classDefForEach
        if (classDef.type.startsWith(PAIRIP_PREFIX)) pairipTypes += classDef.type
        if (classDef.type.startsWith(PAIRIP_OBJECT_PACKAGE_PREFIX)) objectPackageTypes += classDef.type
    }

    val dedicatedHolders = (pairipRecoveredStringHolders + pairipRecoveredMethodHolders)
        .filterTo(LinkedHashSet()) { it !in keepTypes }
    val constCandidates: MutableSet<String> =
        if (removeConstCandidates) pairipConstCandidates().toMutableSet() else mutableSetOf()

    val references = pairipClassReferenceIndex(pairipTypes + objectPackageTypes + dedicatedHolders + constCandidates)
    val protectionTypes = pairipTypes + objectPackageTypes
    val canRemoveBoth = protectionTypes.none { references.isReferencedOutside(it, protectionTypes) }
    val canRemovePairip = canRemoveBoth || pairipTypes.none { references.isReferencedOutside(it, pairipTypes) }
    val canRemoveObject = canRemoveBoth || objectPackageTypes.none { references.isReferencedOutside(it, objectPackageTypes) }

    val removedSources = buildSet {
        if (canRemovePairip) addAll(pairipTypes)
        if (canRemoveObject) addAll(objectPackageTypes)
    }
    val removableHolders = if (canRemovePairip && canRemoveObject) {
        references.removableSubset(dedicatedHolders, removedSources)
    } else emptySet()

    val typesToRemove = LinkedHashSet<String>()
    if (canRemovePairip) typesToRemove += pairipTypes
    if (canRemoveObject) typesToRemove += objectPackageTypes
    typesToRemove += removableHolders

    constCandidates.removeAll { it in typesToRemove || references.isReferencedOutside(it, typesToRemove) }
    var removed = removeClasses(typesToRemove)
    constCandidates.firstOrNull()?.let { candidate ->
        if (removeClasses(candidate) > 0) removed++
    }
    return removed
}

/** Entfernt PairIP-Verweise und -Klassen in einem Rutsch. */
fun removePairipProtectionClasses(
    hasObjectRestore: Boolean = false,
    keepTypes: Set<String> = emptySet(),
    keepLicenseCheck: Boolean = false,
    keepSignatureCheck: Boolean = false,
): Int {
    removePairipApplicationReferences(hasObjectRestore)
    return removePairipClasses(keepTypes, keepLicenseCheck, keepSignatureCheck)
}

/* =====================================================================
 * Manifest reparieren
 * ===================================================================== */

private fun pairipDexTypeToJava(type: String) =
    type.removePrefix("L").removeSuffix(";").replace('/', '.')

private fun pairipResolveClassName(name: String, packageName: String): String = when {
    name.startsWith(".") -> packageName + name
    !name.contains('.') -> "$packageName.$name"
    else -> name
}

/** Muss vor dem Löschen der Shell-Klasse aufgerufen werden. */
fun resolvePairipOriginalApplication(shellType: String = PAIRIP_APPLICATION_CLASS): String? {
    pairipOriginalApplicationTypeValue = null
    classDefByOrNull(shellType)?.let { shell ->
        val superType = shell.superclass ?: "Landroid/app/Application;"
        pairipOriginalApplicationTypeValue = superType
        return superType
    }

    val superOf = HashMap<String, String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(PAIRIP_PREFIX)) return@classDefForEach
        classDef.superclass?.let { superOf[classDef.type] = it }
    }

    fun isApplicationSubclass(type: String): Boolean {
        var current: String? = superOf[type]
        var depth = 0
        while (current != null && depth++ < 32) {
            if (current == "Landroid/app/Application;") return true
            current = superOf[current]
        }
        return false
    }
    val appClasses = superOf.keys.filter(::isApplicationSubclass).toSet()
    val parents = appClasses.mapNotNullTo(HashSet()) { superOf[it] }
    val leaves = appClasses.filter { it !in parents }
    pairipOriginalApplicationTypeValue = when (leaves.size) {
        0 -> "Landroid/app/Application;"
        1 -> leaves.single()
        else -> null
    }
    return pairipOriginalApplicationTypeValue
}

val pairipOriginalApplicationType: String?
    get() = pairipOriginalApplicationTypeValue

fun pairipFixManifest() {
    val original = pairipOriginalApplicationTypeValue
    val componentTags = listOf("activity", "activity-alias", "service", "receiver", "provider")
    resourceXml("AndroidManifest.xml").use { xml ->
        val root = xml.root
        val packageName = root.attribute("package") ?: ""
        val application = root.children("application").firstOrNull() ?: return@use

        fun XmlElement.isPairipAttr(attr: String): Boolean {
            val v = attribute(attr) ?: return false
            return v.isNotEmpty() && pairipResolveClassName(v, packageName).startsWith(PAIRIP_JAVA_PREFIX)
        }

        if (application.isPairipAttr("android:name")) {
            val resolved = original ?: throw PatchException(
                "AndroidManifest.xml uses pairip application " +
                    "\"${application.attribute("android:name")}\" but the original Application class could not be determined."
            )
            if (resolved == "Landroid/app/Application;" || resolved.startsWith(PAIRIP_PREFIX)) {
                application.removeAttribute("android:name")
            } else {
                application.setAttribute("android:name", pairipDexTypeToJava(resolved))
            }
        }

        listOf("android:appComponentFactory", "android:backupAgent").forEach { attr ->
            if (application.isPairipAttr(attr)) application.removeAttribute(attr)
        }

        componentTags.forEach { tag ->
            xml.elements(tag).toList()
                .filter { it.isPairipAttr("android:name") || it.isPairipAttr("android:targetActivity") }
                .forEach { element -> element.remove() }
        }
    }
    pairipOriginalApplicationTypeValue = null
}

/** Als hängender Patch verwendbar: repariert das Manifest nach allen executes. */
val pairipFixManifestPatch = patch {
    finalize { pairipFixManifest() }
}

/* =====================================================================
 * Assets, Ressourcen, native Bibliotheken
 * ===================================================================== */

fun removePairipAssets(deleteSplitsXml: Boolean = true): Int {
    var removed = 0
    pairipAssetEntries().forEach { path ->
        deleteResource(path)
        removed++
    }
    if (deleteSplitsXml && resourceFile(PAIRIP_ASSET_SPLITS_XML).exists()) {
        deleteResource(PAIRIP_ASSET_SPLITS_XML)
        removed++
    }
    return removed
}

fun removePairipNativeLibraries(): Int {
    var removed = 0
    resourceFile("lib").listFiles { file -> file.isDirectory }?.forEach { architecture ->
        val runtime = architecture.resolve(PAIRIP_RUNTIME_LIBRARY)
        if (runtime.exists()) {
            runtime.delete()
            removed++
        }
    }
    return removed
}

val pairipResourceCleanupPatch = patch {
    dependsOn(pairipMergeDexPatch)
    execute {
        if (!isPairipPacked()) return@execute
        removePairipNativeLibraries()
        removePairipAssets()
    }
}

/* =====================================================================
 * Native Wrapped-Library-Erkennung und Entpacken
 * (Port aus hxreborn/morphe-patches: NativeLibraryKey + ElfImage)
 * ===================================================================== */

private val PAIRIP_KEY_MAGIC = "MKEY\u0001".toByteArray(Charsets.ISO_8859_1)
private const val PAIRIP_KEY_DIGEST_BYTES = 32
private const val PAIRIP_KEY_BLOCK_SIZE = 1704
private const val PAIRIP_KEY_WINDOW_BYTES = 8
private const val PAIRIP_KEY_PATTERN_HEADER_BYTES = 2
private const val PAIRIP_KEY_RECORD_BYTES = 9
private const val PAIRIP_KEY_IMPORT_BYTES = 10

class PairipKeyWindow(val offset: Int, val length: Int, val patterns: List<ByteArray>)
enum class PairipKeyRecordOperation { XOR, ZERO, WRAPPED }
class PairipKeyRecord(val offset: Int, val length: Int, val operation: PairipKeyRecordOperation, val bytes: ByteArray, val source: Int)
class PairipHiddenImport(val slot: Long, val name: String)

class PairipNativeLibraryKey private constructor(
    val wrappedDigest: ByteArray,
    val resultDigest: ByteArray,
    val windows: List<PairipKeyWindow>,
    val records: List<PairipKeyRecord>,
    val imports: List<PairipHiddenImport>,
) {
    fun decryptContent(wrapped: ByteArray): ByteArray {
        check(MessageDigest.getInstance("SHA-256").digest(wrapped).contentEquals(wrappedDigest)) {
            "Library does not match the key it is unwrapped with"
        }
        windows.forEach { checkPairipRange(it.offset, it.length, wrapped.size, "Key window") }
        records.forEach { record ->
            checkPairipRange(record.offset, record.length, wrapped.size, "Key record")
            if (record.operation == PairipKeyRecordOperation.WRAPPED) {
                checkPairipRange(record.source, record.length, wrapped.size, "Key record source")
            }
        }
        val content = wrapped.copyOf()
        windows.forEach { window ->
            var blockStart = window.offset
            window.patterns.forEach { pattern ->
                val blockEnd = minOf(blockStart + PAIRIP_KEY_BLOCK_SIZE, window.offset + window.length)
                for (position in blockStart until blockEnd) {
                    content[position] = (content[position].toInt() xor pattern[(position - blockStart) % pattern.size].toInt()).toByte()
                }
                blockStart = blockEnd
            }
        }
        records.forEach { record ->
            for (index in 0 until record.length) {
                val position = record.offset + index
                content[position] = when (record.operation) {
                    PairipKeyRecordOperation.ZERO -> 0
                    PairipKeyRecordOperation.XOR -> (content[position].toInt() xor record.bytes[index].toInt()).toByte()
                    PairipKeyRecordOperation.WRAPPED -> (content[position].toInt() xor wrapped[record.source + index].toInt()).toByte()
                }
            }
        }
        return content
    }

    companion object {
        fun parse(bytes: ByteArray): PairipNativeLibraryKey {
            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            check(buffer.remaining() >= PAIRIP_KEY_MAGIC.size + 2 * PAIRIP_KEY_DIGEST_BYTES) { "Truncated native library key" }
            check(ByteArray(PAIRIP_KEY_MAGIC.size).also(buffer::get).contentEquals(PAIRIP_KEY_MAGIC)) { "Not a native library key" }
            val wrappedDigest = ByteArray(PAIRIP_KEY_DIGEST_BYTES).also(buffer::get)
            val resultDigest = ByteArray(PAIRIP_KEY_DIGEST_BYTES).also(buffer::get)

            val windows = List(buffer.readPairipCount("window", PAIRIP_KEY_WINDOW_BYTES)) {
                check(buffer.remaining() >= PAIRIP_KEY_WINDOW_BYTES) { "Truncated native library key" }
                val offset = buffer.int
                val length = buffer.int
                check(offset >= 0 && length > 0) { "Invalid key window at $offset with length $length" }
                val blocks = (length.toLong() + PAIRIP_KEY_BLOCK_SIZE - 1) / PAIRIP_KEY_BLOCK_SIZE
                val patterns = List(blocks.toInt()) {
                    check(buffer.remaining() >= PAIRIP_KEY_PATTERN_HEADER_BYTES) { "Truncated native library key" }
                    val period = buffer.short.toInt() and 0xFFFF
                    check(period > 0) { "Empty key pattern in window at $offset" }
                    buffer.readPairipBytes(period)
                }
                PairipKeyWindow(offset, length, patterns)
            }

            val records = List(buffer.readPairipCount("record", PAIRIP_KEY_RECORD_BYTES)) {
                check(buffer.remaining() >= PAIRIP_KEY_RECORD_BYTES) { "Truncated native library key" }
                val offset = buffer.int
                val length = buffer.int
                val operationIndex = buffer.get().toInt()
                check(offset >= 0 && length > 0) { "Invalid key record at $offset with length $length" }
                check(operationIndex in PairipKeyRecordOperation.entries.indices) { "Unknown key record operation $operationIndex" }
                when (val operation = PairipKeyRecordOperation.entries[operationIndex]) {
                    PairipKeyRecordOperation.ZERO -> PairipKeyRecord(offset, length, operation, ByteArray(0), 0)
                    PairipKeyRecordOperation.XOR -> PairipKeyRecord(offset, length, operation, buffer.readPairipBytes(length), 0)
                    PairipKeyRecordOperation.WRAPPED -> {
                        check(buffer.remaining() >= Int.SIZE_BYTES) { "Truncated native library key" }
                        val source = buffer.int
                        check(source >= 0) { "Invalid key record source $source" }
                        PairipKeyRecord(offset, length, operation, ByteArray(0), source)
                    }
                }
            }

            val imports = List(buffer.readPairipCount("import", PAIRIP_KEY_IMPORT_BYTES)) {
                check(buffer.remaining() >= Long.SIZE_BYTES + 1) { "Truncated native library key" }
                val slot = buffer.long
                val nameLength = buffer.get().toInt() and 0xFF
                check(slot >= 0 && nameLength > 0) { "Invalid hidden import at slot $slot" }
                PairipHiddenImport(slot, buffer.readPairipBytes(nameLength).toString(Charsets.US_ASCII))
            }
            check(!buffer.hasRemaining()) { "Trailing bytes in native library key" }
            return PairipNativeLibraryKey(wrappedDigest, resultDigest, windows, records, imports)
        }

        private fun ByteBuffer.readPairipCount(what: String, minimumBytes: Int): Int {
            check(remaining() >= Int.SIZE_BYTES) { "Truncated native library key" }
            val count = int
            check(count in 0..remaining() / minimumBytes) { "Invalid $what count $count in native library key" }
            return count
        }

        private fun ByteBuffer.readPairipBytes(length: Int): ByteArray {
            check(remaining() >= length) { "Truncated native library key" }
            return ByteArray(length).also(::get)
        }

        private fun checkPairipRange(offset: Int, length: Int, size: Int, what: String) {
            check(offset >= 0 && length >= 0 && offset.toLong() + length <= size) {
                "$what at $offset with length $length is outside the $size byte library"
            }
        }
    }
}

private const val PAIRIP_PT_LOAD = 1
private const val PAIRIP_PT_DYNAMIC = 2
private const val PAIRIP_PF_WRITE = 2
private const val PAIRIP_SHT_NOBITS = 8
private const val PAIRIP_SHF_ALLOC = 2L
private const val PAIRIP_DT_NULL = 0L
private const val PAIRIP_DT_NEEDED = 1L
private const val PAIRIP_DT_PLTRELSZ = 2L
private const val PAIRIP_DT_HASH = 4L
private const val PAIRIP_DT_STRTAB = 5L
private const val PAIRIP_DT_SYMTAB = 6L
private const val PAIRIP_DT_STRSZ = 10L
private const val PAIRIP_DT_INIT = 12L
private const val PAIRIP_DT_VERSYM = 0x6FFFFFF0L
private const val PAIRIP_MACHINE_ARM = 40
private const val PAIRIP_MACHINE_X86_64 = 62
private const val PAIRIP_MACHINE_AARCH64 = 183
private const val PAIRIP_ELF32_HEADER_SIZE = 52
private const val PAIRIP_ELF32_PROGRAM_TABLE_OFFSET_FIELD = 0x1C
private const val PAIRIP_ELF64_PROGRAM_TABLE_OFFSET_FIELD = 0x20
private const val PAIRIP_ELF32_SECTION_TABLE_OFFSET_FIELD = 0x20
private const val PAIRIP_ELF64_SECTION_TABLE_OFFSET_FIELD = 0x28
private val PAIRIP_ELF_MAGIC = byteArrayOf(0x7F, 'E'.code.toByte(), 'L'.code.toByte(), 'F'.code.toByte())
private const val PAIRIP_RUNNER_SYMBOL = "ExecuteProgram"
private const val PAIRIP_GLOBAL_FUNCTION_SYMBOL = (1 shl 4) or 2
private const val PAIRIP_SYMBOL_VERSION_GLOBAL = 1
private const val PAIRIP_HASH_ALIGNMENT = 4
private const val PAIRIP_HASH_ENTRY_BYTES = 4

private class PairipElfSegment(
    var type: Int, var flags: Int, var offset: Long, var vaddr: Long,
    var paddr: Long, var fileSize: Long, var memorySize: Long, var align: Long,
)
private class PairipElfSection(
    var name: Int, var type: Int, var flags: Long, var address: Long, var offset: Long,
    var size: Long, var link: Int, var info: Int, var addressAlign: Long, var entrySize: Long,
)
private class PairipRelocation(var offset: Long, var info: Long, var addend: Long)
private class PairipDynamicEntry(val tag: Long, var value: Long)
private class PairipPlacement(val offset: Long, val address: Long, val size: Long)

class PairipElfImage(private val bytes: ByteArray) {
    private val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    private val wide = bytes[4].toInt() == 2
    private val wordSize = if (wide) 8 else 4
    private val machine = buffer.getShort(0x12).toInt() and 0xFFFF
    private val sectionTableOffsetField = if (wide) PAIRIP_ELF64_SECTION_TABLE_OFFSET_FIELD else PAIRIP_ELF32_SECTION_TABLE_OFFSET_FIELD
    private val programOffset = word(if (wide) PAIRIP_ELF64_PROGRAM_TABLE_OFFSET_FIELD else PAIRIP_ELF32_PROGRAM_TABLE_OFFSET_FIELD).toInt()
    private val sectionOffset = word(sectionTableOffsetField).toInt()
    private val headerFieldsAt = if (wide) 0x36 else 0x2A
    private val programEntrySize = u16(headerFieldsAt)
    private val programCount = u16(headerFieldsAt + 2)
    private val sectionEntrySize = u16(headerFieldsAt + 4)
    private val sectionCount = u16(headerFieldsAt + 6)
    private val sectionNamesIndex = u16(headerFieldsAt + 8)

    private val programs = List(programCount) { readSegment(programOffset + it * programEntrySize) }
    private val sections = List(sectionCount) { readSection(sectionOffset + it * sectionEntrySize) }
    private val sectionsByName by lazy { sections.associateBy { cString(sections[sectionNamesIndex].offset.toInt() + it.name) } }
    private val jumpSlotType by lazy {
        when (machine) {
            PAIRIP_MACHINE_AARCH64 -> 1026L
            PAIRIP_MACHINE_X86_64 -> 7L
            PAIRIP_MACHINE_ARM -> 22L
            else -> throw IllegalStateException("Unsupported ELF machine $machine")
        }
    }
    private val relocationSection = if (wide) ".rela.plt" else ".rel.plt"
    private val relocationSize = if (wide) 24 else 8
    private val symbolSize = if (wide) 24 else 16
    private val dynamicEntrySize = if (wide) 16 else 8

    fun needsPairipRuntime(): Boolean {
        val dynamic = programs.singleOrNull { it.type == PAIRIP_PT_DYNAMIC } ?: return false
        val entries = readDynamicEntries(dynamic.offset.toInt(), (dynamic.fileSize / dynamicEntrySize).toInt())
        val stringTable = entries.singleOrNull { it.tag == PAIRIP_DT_STRTAB }?.value ?: return false
        val strings = fileOffset(stringTable) ?: return false
        return entries.any { it.tag == PAIRIP_DT_NEEDED && cString(strings + it.value.toInt()) == PAIRIP_RUNTIME_LIBRARY }
    }

    private fun fileOffset(address: Long) = programs
        .firstOrNull { it.type == PAIRIP_PT_LOAD && address >= it.vaddr && address < it.vaddr + it.fileSize }
        ?.let { (it.offset + address - it.vaddr).toInt() }

    fun withoutPairipRuntime(imports: List<PairipHiddenImport>): ByteArray {
        val dynamic = programs.single { it.type == PAIRIP_PT_DYNAMIC }
        val dynamicCapacity = (dynamic.fileSize / dynamicEntrySize).toInt()
        val dynamicEntries = readDynamicEntries(dynamic.offset.toInt(), dynamicCapacity)
        val originalStrings = section(".dynstr").offset.toInt()
        val runtimeNeeded = dynamicEntries.single {
            it.tag == PAIRIP_DT_NEEDED && cString(originalStrings + it.value.toInt()) == PAIRIP_RUNTIME_LIBRARY
        }
        val init = dynamicEntries.single { it.tag == PAIRIP_DT_INIT }

        val relocations = readRelocations().toMutableList()
        val runner = relocations.single { symbolName(symbolIndex(it.info)) == PAIRIP_RUNNER_SYMBOL }
        relocations.remove(runner)

        val strings = ByteArrayOutputStream().apply { write(sectionBytes(".dynstr")) }
        val symbols = ByteArrayOutputStream().apply { write(sectionBytes(".dynsym")) }
        val versions = ByteArrayOutputStream().apply { write(sectionBytes(".gnu.version")) }
        val symbolIndexByName = mutableMapOf<String, Int>()
        imports.map { it.name }.distinct().sorted().forEach { name ->
            symbolIndexByName[name] = symbols.size() / symbolSize
            symbols.write(symbolEntry(strings.size()))
            strings.write(name.toByteArray(Charsets.US_ASCII))
            strings.write(0)
            versions.write(byteArrayOf(PAIRIP_SYMBOL_VERSION_GLOBAL.toByte(), 0))
        }
        imports.sortedWith(compareBy<PairipHiddenImport> { it.slot }.thenBy { it.name }).forEach {
            relocations += PairipRelocation(it.slot, relocationInfo(symbolIndexByName.getValue(it.name), jumpSlotType), 0)
        }

        val relocationTable = section(relocationSection)
        val relocationLimit = following(relocationTable)
        check(relocationTable.offset + relocations.size * relocationSize <= relocationLimit) {
            "${relocations.size} PLT relocations do not fit before $relocationLimit"
        }
        bytes.fill(0, relocationTable.offset.toInt(), relocationLimit.toInt())
        relocations.forEachIndexed { index, relocation ->
            writeRelocation(relocationTable.offset.toInt() + index * relocationSize, relocation)
        }
        relocationTable.size = relocations.size.toLong() * relocationSize

        val lastLoad = programs.filter { it.type == PAIRIP_PT_LOAD }.maxBy { it.vaddr }
        val segmentEnd = lastLoad.offset + lastLoad.fileSize
        check(
            lastLoad.flags and PAIRIP_PF_WRITE != 0 && lastLoad.offset <= dynamic.offset &&
                dynamic.offset + dynamicCapacity * dynamicEntrySize <= segmentEnd && lastLoad.memorySize == lastLoad.fileSize
        ) { "The last segment does not hold .dynamic" }
        val trailingSections = sections
            .filter { it.offset >= segmentEnd && it.size > 0 && it.type != PAIRIP_SHT_NOBITS && it.flags and PAIRIP_SHF_ALLOC == 0L }
            .sortedBy { it.offset }
        val trailingEnd = trailingSections.fold(segmentEnd) { end, section ->
            check(section.offset >= end && isZeroFilled(end, section.offset)) {
                "Unexpected bytes between 0x${end.toString(16)} and the section at 0x${section.offset.toString(16)}"
            }
            section.offset + section.size
        }
        check(
            sectionOffset >= trailingEnd && isZeroFilled(trailingEnd, sectionOffset.toLong()) &&
                bytes.size.toLong() == sectionOffset.toLong() + sectionCount * sectionEntrySize
        ) { "Unexpected layout between the last section at 0x${trailingEnd.toString(16)} and the section table at 0x${sectionOffset.toString(16)}" }
        check(sections.none { it.offset + it.size > segmentEnd && it.type != PAIRIP_SHT_NOBITS && it !in trailingSections }) {
            "A section lies past the last segment"
        }

        val tail = ByteArrayOutputStream()
        val placed = mutableMapOf<String, PairipPlacement>()
        val blobs = mutableListOf(
            Triple(".dynstr", strings.toByteArray(), 1),
            Triple(".dynsym", symbols.toByteArray(), wordSize),
            Triple(".gnu.version", versions.toByteArray(), 2),
        )
        if (dynamicEntries.any { it.tag == PAIRIP_DT_HASH }) {
            blobs += Triple(".hash", extendedHashTable(symbols.size() / symbolSize), PAIRIP_HASH_ALIGNMENT)
        }
        blobs.forEach { (name, blob, alignment) ->
            tail.write(ByteArray(((alignment - (segmentEnd + tail.size()) % alignment) % alignment).toInt()))
            placed[name] = PairipPlacement(
                segmentEnd + tail.size(),
                lastLoad.vaddr + lastLoad.fileSize + tail.size(),
                blob.size.toLong(),
            )
            tail.write(blob)
        }
        placed.forEach { (name, placement) ->
            section(name).apply {
                offset = placement.offset
                address = placement.address
                size = placement.size
            }
        }

        val updates = mapOf(
            PAIRIP_DT_STRTAB to placed.getValue(".dynstr").address,
            PAIRIP_DT_STRSZ to placed.getValue(".dynstr").size,
            PAIRIP_DT_SYMTAB to placed.getValue(".dynsym").address,
            PAIRIP_DT_VERSYM to placed.getValue(".gnu.version").address,
            PAIRIP_DT_HASH to (placed[".hash"]?.address ?: 0L),
            PAIRIP_DT_PLTRELSZ to relocationTable.size,
        )
        val remaining = dynamicEntries.filter { it !== runtimeNeeded && it !== init }
        remaining.forEach { entry -> updates[entry.tag]?.let { entry.value = it } }
        for (index in 0 until dynamicCapacity) {
            val entry = remaining.getOrNull(index)
            writeDynamicEntry(dynamic.offset.toInt() + index * dynamicEntrySize, entry?.tag ?: PAIRIP_DT_NULL, entry?.value ?: 0)
        }

        lastLoad.fileSize += tail.size()
        lastLoad.memorySize = lastLoad.fileSize
        val output = ByteArrayOutputStream()
        output.write(bytes, 0, segmentEnd.toInt())
        output.write(tail.toByteArray())
        trailingSections.forEach { section ->
            output.write(ByteArray((alignUp(output.size().toLong(), maxOf(section.addressAlign, 1L)) - output.size()).toInt()))
            val sourceOffset = section.offset.toInt()
            section.offset = output.size().toLong()
            output.write(bytes, sourceOffset, section.size.toInt())
        }
        output.write(ByteArray((wordSize - output.size() % wordSize) % wordSize))
        return appendHeaderTables(output)
    }

    private fun appendHeaderTables(output: ByteArrayOutputStream): ByteArray {
        val sectionTableOffset = output.size()
        sections.forEach { output.write(encodeSection(it)) }
        val result = output.toByteArray()
        val resultBuffer = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
        writeWord(resultBuffer, sectionTableOffsetField, sectionTableOffset.toLong())
        programs.forEachIndexed { index, segment ->
            writeSegment(resultBuffer, programOffset + index * programEntrySize, segment)
        }
        return result
    }

    private fun writeWord(target: ByteBuffer, at: Int, value: Long) {
        if (wide) target.putLong(at, value) else target.putInt(at, value.toInt())
    }

    private fun alignUp(value: Long, alignment: Long) = (value + alignment - 1) / alignment * alignment

    private fun extendedHashTable(symbolCount: Int): ByteArray {
        val table = sectionBytes(".hash")
        val original = ByteBuffer.wrap(table).order(ByteOrder.LITTLE_ENDIAN)
        val chainCount = original.getInt(4)
        check(symbolCount >= chainCount) { "$symbolCount symbols are fewer than the $chainCount in .hash" }
        val extended = ByteBuffer.allocate(table.size + (symbolCount - chainCount) * PAIRIP_HASH_ENTRY_BYTES)
            .order(ByteOrder.LITTLE_ENDIAN)
        extended.put(table).putInt(4, symbolCount)
        return extended.array()
    }

    private fun section(name: String) = sectionsByName[name] ?: throw IllegalStateException("No $name section")
    private fun sectionBytes(name: String) = section(name).let { bytes.copyOfRange(it.offset.toInt(), (it.offset + it.size).toInt()) }
    private fun following(section: PairipElfSection) =
        sections.filter { it.offset > section.offset && it.flags != 0L }.minOf { it.offset }
    private fun isZeroFilled(from: Long, to: Long) = (from until to).all { bytes[it.toInt()].toInt() == 0 }
    private fun u16(at: Int) = buffer.getShort(at).toInt() and 0xFFFF
    private fun u32(at: Int) = buffer.getInt(at).toLong() and 0xFFFFFFFFL
    private fun word(at: Int) = if (wide) buffer.getLong(at) else u32(at)
    private fun cString(offset: Int): String {
        val end = (offset until bytes.size).first { bytes[it].toInt() == 0 }
        return String(bytes, offset, end - offset, Charsets.US_ASCII)
    }

    private fun symbolIndex(info: Long) = (if (wide) info ushr 32 else info ushr 8).toInt()
    private fun relocationInfo(symbol: Int, type: Long) =
        if (wide) (symbol.toLong() shl 32) or type else (symbol.toLong() shl 8) or type

    private fun symbolName(index: Int): String {
        val entry = section(".dynsym").offset.toInt() + index * symbolSize
        return cString(section(".dynstr").offset.toInt() + u32(entry).toInt())
    }

    private fun symbolEntry(nameOffset: Int): ByteArray {
        val entry = ByteBuffer.allocate(symbolSize).order(ByteOrder.LITTLE_ENDIAN)
        entry.putInt(nameOffset)
        if (wide) entry.put(PAIRIP_GLOBAL_FUNCTION_SYMBOL.toByte())
        else entry.putInt(0).putInt(0).put(PAIRIP_GLOBAL_FUNCTION_SYMBOL.toByte())
        return entry.array()
    }

    private fun readSegment(at: Int) = if (wide) {
        PairipElfSegment(
            buffer.getInt(at), buffer.getInt(at + 4), buffer.getLong(at + 8), buffer.getLong(at + 16),
            buffer.getLong(at + 24), buffer.getLong(at + 32), buffer.getLong(at + 40), buffer.getLong(at + 48),
        )
    } else {
        PairipElfSegment(
            buffer.getInt(at), buffer.getInt(at + 24), u32(at + 4), u32(at + 8),
            u32(at + 12), u32(at + 16), u32(at + 20), u32(at + 28),
        )
    }

    private fun writeSegment(target: ByteBuffer, at: Int, segment: PairipElfSegment) {
        if (wide) {
            target.putInt(at, segment.type).putInt(at + 4, segment.flags).putLong(at + 8, segment.offset)
                .putLong(at + 16, segment.vaddr).putLong(at + 24, segment.paddr).putLong(at + 32, segment.fileSize)
                .putLong(at + 40, segment.memorySize).putLong(at + 48, segment.align)
        } else {
            target.putInt(at, segment.type).putInt(at + 4, segment.offset.toInt()).putInt(at + 8, segment.vaddr.toInt())
                .putInt(at + 12, segment.paddr.toInt()).putInt(at + 16, segment.fileSize.toInt())
                .putInt(at + 20, segment.memorySize.toInt()).putInt(at + 24, segment.flags).putInt(at + 28, segment.align.toInt())
        }
    }

    private fun readSection(at: Int) = if (wide) {
        PairipElfSection(
            buffer.getInt(at), buffer.getInt(at + 4), buffer.getLong(at + 8), buffer.getLong(at + 16),
            buffer.getLong(at + 24), buffer.getLong(at + 32), buffer.getInt(at + 40), buffer.getInt(at + 44),
            buffer.getLong(at + 48), buffer.getLong(at + 56),
        )
    } else {
        PairipElfSection(
            buffer.getInt(at), buffer.getInt(at + 4), u32(at + 8), u32(at + 12), u32(at + 16),
            u32(at + 20), buffer.getInt(at + 24), buffer.getInt(at + 28), u32(at + 32), u32(at + 36),
        )
    }

    private fun encodeSection(section: PairipElfSection): ByteArray {
        val entry = ByteBuffer.allocate(sectionEntrySize).order(ByteOrder.LITTLE_ENDIAN)
        entry.putInt(section.name).putInt(section.type)
        if (wide) {
            entry.putLong(section.flags).putLong(section.address).putLong(section.offset).putLong(section.size)
                .putInt(section.link).putInt(section.info).putLong(section.addressAlign).putLong(section.entrySize)
        } else {
            entry.putInt(section.flags.toInt()).putInt(section.address.toInt()).putInt(section.offset.toInt())
                .putInt(section.size.toInt()).putInt(section.link).putInt(section.info)
                .putInt(section.addressAlign.toInt()).putInt(section.entrySize.toInt())
        }
        return entry.array()
    }

    private fun readDynamicEntries(at: Int, capacity: Int): List<PairipDynamicEntry> {
        val entries = mutableListOf<PairipDynamicEntry>()
        for (index in 0 until capacity) {
            val entryAt = at + index * dynamicEntrySize
            val tag = if (wide) buffer.getLong(entryAt) else buffer.getInt(entryAt).toLong()
            if (tag == PAIRIP_DT_NULL) break
            entries += PairipDynamicEntry(tag, word(entryAt + wordSize))
        }
        return entries
    }

    private fun writeDynamicEntry(at: Int, tag: Long, value: Long) {
        if (wide) buffer.putLong(at, tag).putLong(at + 8, value)
        else buffer.putInt(at, tag.toInt()).putInt(at + 4, value.toInt())
    }

    private fun readRelocations(): List<PairipRelocation> {
        val table = section(relocationSection)
        return List((table.size / relocationSize).toInt()) {
            val at = table.offset.toInt() + it * relocationSize
            if (wide) PairipRelocation(buffer.getLong(at), buffer.getLong(at + 8), buffer.getLong(at + 16))
            else PairipRelocation(u32(at), u32(at + 4), 0)
        }
    }

    private fun writeRelocation(at: Int, relocation: PairipRelocation) {
        if (wide) {
            buffer.putLong(at, relocation.offset).putLong(at + 8, relocation.info).putLong(at + 16, relocation.addend)
        } else {
            buffer.putInt(at, relocation.offset.toInt()).putInt(at + 4, relocation.info.toInt())
        }
    }
}

fun isPairipWrappedLibraryBytes(bytes: ByteArray): Boolean =
    bytes.size >= PAIRIP_ELF32_HEADER_SIZE &&
        bytes.copyOf(PAIRIP_ELF_MAGIC.size).contentEquals(PAIRIP_ELF_MAGIC) &&
        PairipElfImage(bytes).needsPairipRuntime()

fun unwrapPairipNativeLibrary(wrapped: ByteArray, keyBytes: ByteArray): ByteArray {
    val key = PairipNativeLibraryKey.parse(keyBytes)
    val unwrapped = PairipElfImage(key.decryptContent(wrapped)).withoutPairipRuntime(key.imports)
    check(MessageDigest.getInstance("SHA-256").digest(unwrapped).contentEquals(key.resultDigest)) {
        "Unwrapped library does not match the expected result"
    }
    return unwrapped
}

/**
 * Optionaler vollständiger Native-Cleanup:
 *   - entfernt libpairipcore.so
 *   - entpackt PairIP-gewrappte Bibliotheken, wenn keyProvider den Key liefert
 *   - sonst bleiben gewrappte Bibliotheken unangetastet (Warnung)
 */
fun removePairipNativeLibrariesWithKeys(
    keyProvider: (architecture: String, libraryName: String, digestPrefix: String) -> ByteArray?,
): Pair<Int, Int> {
    var removedRuntimes = 0
    var unwrappedLibraries = 0
    resourceFile("lib").listFiles { file -> file.isDirectory }?.forEach { architecture ->
        architecture.listFiles { file -> file.name.endsWith(".so") }?.forEach { library ->
            if (library.name == PAIRIP_RUNTIME_LIBRARY) return@forEach
            val bytes = library.readBytes()
            if (!isPairipWrappedLibraryBytes(bytes)) return@forEach
            val digestPrefix = MessageDigest.getInstance("SHA-256").digest(bytes)
                .copyOf(8).joinToString("") { "%02x".format(it) }
            val key = keyProvider(architecture.name, library.name.removeSuffix(".so"), digestPrefix)
            if (key != null) {
                library.writeBytes(unwrapPairipNativeLibrary(bytes, key))
                unwrappedLibraries++
            } else {
                println("[PairipPatches] WARNUNG: gewrappte Bibliothek ohne Key: ${library.path}")
            }
        }
        val runtime = architecture.resolve(PAIRIP_RUNTIME_LIBRARY)
        if (runtime.exists()) {
            runtime.delete()
            removedRuntimes++
        }
    }
    return removedRuntimes to unwrappedLibraries
}

/* =====================================================================
 * Universelle Anwendung: Checks neutralisieren + Entfernung starten
 * ===================================================================== */

/** Neutralisiert alle generischen PairIP-Lizenz-, Paywall- und Dialog-Checks. */
fun neutralizePairipChecks() {
    PairipInitializeLicenseCheckFingerprint.method.returnEarly()
    ProcessResponseFingerprint.method.returnEarly()
    StartPaywallActivityFingerprint.method.returnEarly()
    LambdaStartPaywallActivity0Fingerprint.method.returnEarly()
    StartLicenseActivityFingerprint.method.returnEarly()
    InitiateFreshLicensingServiceConnectionFingerprint.method.returnEarly()
    LambdaRetryOrThrow1Fingerprint.method.returnEarly()
    CheckLicenseInternalFingerprint.method.returnEarly()
    OnServiceConnectedFingerprint.method.returnEarly()
    OnServiceDisconnectedFingerprint.method.returnEarly()
    StopTrialFingerprint.method.returnEarly()
    StartErrorDialogActivityFingerprint.method.returnEarly()
    LambdaHandleError0Fingerprint.method.returnEarly()
    LicenseActivityOnStartFingerprint.method.returnEarly()
    ShowPaywallAndCloseAppFingerprint.method.returnEarly()
    LambdaShowPaywallAndCloseApp0Fingerprint.method.returnEarly()
    ShowErrorDialogFingerprint.method.returnEarly()
    LambdaShowErrorDialog0Fingerprint.method.returnEarly()
    LambdaShowErrorDialog1Fingerprint.method.returnEarly()
    LicenseContentProviderOnCreateFingerprint.method.returnEarly(true)
    TrialClientStopTrialFingerprint.method.returnEarly()
    TrialClientCheckTrialStatusFingerprint.method.returnEarly(0)
}

/**
 * Entfernt PairIP vollständig. Der Aufrufer neutralisiert vorher mit
 * `neutralizePairipChecks()` und ruft danach bei Bedarf `pairipFixManifest()` auf.
 */
fun applyPairipRemoval(
    fieldTableName: String? = null,
    keepLicenseCheck: Boolean = true,
    keepSignatureCheck: Boolean = true,
    fixManifest: Boolean = false,
): PairipRemovalResult? {
    if (!isPairipPresent()) return null
    val hoistedFields = fieldTableName?.let { name ->
        val table = object {}.javaClass.classLoader
            .getResourceAsStream(name.removePrefix("/"))
            ?.use { it.readBytes().toString(Charsets.UTF_8) }
        table?.let {
            resolvePairipHoistedFields(name, parsePairipFieldTable(it), emptyList())
        }.orEmpty()
    }.orEmpty()
    return removePairipProtection(
        keepLicenseCheck = keepLicenseCheck,
        keepSignatureCheck = keepSignatureCheck,
        hoistedFields = hoistedFields,
        fixManifest = fixManifest,
    )
}

/* =====================================================================
 * Ergebnis + Orchestrator
 * ===================================================================== */

data class PairipRemovalResult(
    val detected: Boolean,
    val restoredStrings: Int,
    val restoredHoistedFields: Int,
    val restoredMethods: Int,
    val inlinedCallSites: Int,
    val removedWrapperMethods: Int,
    val removedClasses: Int,
    val removedAssets: Int,
    val removedNativeRuntimes: Int,
)

/**
 * Ein-Schritt-Entfernung für Standardfälle (ohne app-spezifische Hoisted-Tabelle).
 * Reihenfolge: Strings -> $c-Methoden -> Call-Wrapper -> Referenzen -> Klassen ->
 * Assets/Native -> Manifest.
 *
 * Für Apps mit PairIP-Assets muss vorher `pairipMergeDexPatch` als dependency laufen,
 * damit die eingebetteten Dex-Klassen sichtbar sind.
 */
fun removePairipProtection(
    keepTypes: Set<String> = emptySet(),
    keepLicenseCheck: Boolean = false,
    keepSignatureCheck: Boolean = false,
    hoistedFields: List<PairipHoistedField> = emptyList(),
    removeAssets: Boolean = true,
    removeNativeRuntime: Boolean = true,
    fixManifest: Boolean = true,
): PairipRemovalResult {
    val detected = isPairipPresent()
    val restoredStrings = if (detected) restorePairipStrings() else 0
    val restoredHoisted = if (detected && hoistedFields.isNotEmpty()) restorePairipHoistedFields(hoistedFields) else 0
    val (restoredHosts, wrappersInlined, wrappersRemoved) = if (detected) {
        val hosts = restorePairipExtractedMethods()
        val (inlined, removed) = inlinePairipCallWrappers(hosts)
        Triple(hosts.size, inlined, removed)
    } else Triple(0, 0, 0)

    if (detected) {
        removePairipApplicationReferences()
        resolvePairipOriginalApplication()
    }
    val removedClasses = if (detected) {
        removePairipClasses(keepTypes, keepLicenseCheck, keepSignatureCheck)
    } else 0
    val removedAssets = if (detected && removeAssets) removePairipAssets() else 0
    val removedNative = if (detected && removeNativeRuntime) removePairipNativeLibraries() else 0
    if (fixManifest && detected) pairipFixManifest()

    return PairipRemovalResult(
        detected = detected,
        restoredStrings = restoredStrings,
        restoredHoistedFields = restoredHoisted,
        restoredMethods = restoredHosts,
        inlinedCallSites = wrappersInlined,
        removedWrapperMethods = wrappersRemoved,
        removedClasses = removedClasses,
        removedAssets = removedAssets,
        removedNativeRuntimes = removedNative,
    )
}
