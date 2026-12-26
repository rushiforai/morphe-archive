package app.notknownn.patches.afv

import app.morphe.patcher.patch.PatchException
import java.io.DataInputStream
import java.io.InputStream

// Bundled resources of the patch file. The jar holding the patches is the class loader of the
// patch classes, so a resource under patches/src/main/resources/afv is reachable from here.
internal fun bundledResourceStream(path: String): InputStream =
    object {}.javaClass.classLoader.getResourceAsStream(path)
        ?: throw PatchException("Bundled resource $path is missing from the patches file.")

internal const val PAIRIP_C_CLASSES_EXTENSION = "afv/pairip_c_classes.dex"
private const val PAIRIP_SEED_RESOURCE = "afv/pairip_seed.bin"
private const val PAIRIP_SEED_MAGIC = "AFVSEED1"

/**
 * The fields of one PairIP string-holder class: the field name and the value already escaped the
 * way the manual smali bake escaped it (quotes, backslashes, control characters and non-ASCII).
 */
internal class SeedStringHolder(
    val descriptor: String,
    val fields: List<Pair<String, String>>,
)

internal class SeedMethodEntry(
    val field: String,
    val targetDescriptor: String,
    val methodName: String,
    val parameterTypes: List<String>,
)

/** The fields of one PairIP java.lang.reflect.Method holder class. */
internal class SeedMethodHolder(
    val descriptor: String,
    val entries: List<SeedMethodEntry>,
)

internal class PairipSeed(
    val stringHolders: List<SeedStringHolder>,
    val methodHolders: List<SeedMethodHolder>,
)

/**
 * Reads the 32 string-holder classes (1,440 fields) and the 3 Method-holder classes (8 fields)
 * recovered from the original app (AFV 5.2.1), with the values captured from the PairIP VM at
 * runtime.
 */
internal fun loadPairipSeed(): PairipSeed = bundledResourceStream(PAIRIP_SEED_RESOURCE).use { stream ->
    val input = DataInputStream(stream)
    val magic = input.readFixedBytes(PAIRIP_SEED_MAGIC.length)
    if (String(magic, Charsets.US_ASCII) != PAIRIP_SEED_MAGIC) {
        throw PatchException("Unexpected PairIP seed header in $PAIRIP_SEED_RESOURCE.")
    }

    val stringHolderCount = input.readUnsignedShort()
    val stringHolders = ArrayList<SeedStringHolder>(stringHolderCount)
    repeat(stringHolderCount) {
        val descriptor = input.readBoundedString()
        if (!descriptor.startsWith("L") || !descriptor.endsWith(";")) {
            throw PatchException("Invalid PairIP string holder descriptor \"$descriptor\" in $PAIRIP_SEED_RESOURCE.")
        }
        val fieldCount = input.readUnsignedShort()
        val fields = ArrayList<Pair<String, String>>(fieldCount)
        repeat(fieldCount) {
            val name = input.readBoundedString()
            val escapedValue = input.readBoundedString()
            if (name.isEmpty() || escapedValue.contains(";;")) {
                throw PatchException("Invalid PairIP seed field $descriptor->$name in $PAIRIP_SEED_RESOURCE.")
            }
            fields += name to escapedValue
        }
        stringHolders += SeedStringHolder(descriptor, fields)
    }

    val methodHolderCount = input.readUnsignedShort()
    val methodHolders = ArrayList<SeedMethodHolder>(methodHolderCount)
    repeat(methodHolderCount) {
        val descriptor = input.readBoundedString()
        if (!descriptor.startsWith("L") || !descriptor.endsWith(";")) {
            throw PatchException("Invalid PairIP method holder descriptor \"$descriptor\" in $PAIRIP_SEED_RESOURCE.")
        }
        val entryCount = input.readUnsignedShort()
        val entries = ArrayList<SeedMethodEntry>(entryCount)
        repeat(entryCount) {
            val field = input.readBoundedString()
            val targetDescriptor = input.readBoundedString()
            val methodName = input.readBoundedString()
            val parameterCount = input.readUnsignedByte()
            if (parameterCount > 7) {
                throw PatchException("Unsupported PairIP method holder parameter count $parameterCount in $PAIRIP_SEED_RESOURCE.")
            }
            if (methodName.contains('"') || methodName.contains(";;")) {
                throw PatchException("Invalid PairIP method holder method name \"$methodName\" in $PAIRIP_SEED_RESOURCE.")
            }
            val parameterTypes = ArrayList<String>(parameterCount)
            repeat(parameterCount) { parameterTypes += input.readBoundedString() }
            entries += SeedMethodEntry(field, targetDescriptor, methodName, parameterTypes)
        }
        methodHolders += SeedMethodHolder(descriptor, entries)
    }

    if (input.read() != -1) {
        throw PatchException("Unexpected trailing data in $PAIRIP_SEED_RESOURCE.")
    }
    PairipSeed(stringHolders, methodHolders)
}

/**
 * Builds the initializer that assigns every VM-only static String field of one holder class.
 * The values are stored already smali-escaped in the seed resource.
 */
internal fun buildStringClinitSmali(holder: SeedStringHolder): String = buildString {
    for ((name, escapedValue) in holder.fields) {
        append("const-string v0, \"").append(escapedValue).append("\"\n")
        append("sput-object v0, ${holder.descriptor}->$name:Ljava/lang/String;\n")
    }
    append("return-void\n")
}

/**
 * Builds the initializer that reflects the recovered `$c` lifecycle methods into the holder's
 * java.lang.reflect.Method fields (getDeclaredMethod + setAccessible(true)).
 */
internal fun buildMethodClinitSmali(holder: SeedMethodHolder): String = buildString {
    for (entry in holder.entries) {
        append("const-class v0, ${entry.targetDescriptor}\n")
        append("const-string v1, \"${entry.methodName}\"\n")
        append("const/4 v2, 0x").append(entry.parameterTypes.size.toString(16)).append("\n")
        append("new-array v2, v2, [Ljava/lang/Class;\n")
        entry.parameterTypes.forEachIndexed { index, parameter ->
            append("const/4 v3, 0x").append(index.toString(16)).append("\n")
            append("const-class v4, $parameter\n")
            append("aput-object v4, v2, v3\n")
        }
        append("invoke-virtual {v0, v1, v2}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;\n")
        append("move-result-object v0\n")
        append("const/4 v1, 0x1\n")
        append("invoke-virtual {v0, v1}, Ljava/lang/reflect/AccessibleObject;->setAccessible(Z)V\n")
        append("sput-object v0, ${holder.descriptor}->${entry.field}:Ljava/lang/reflect/Method;\n")
    }
    append("return-void\n")
}

private fun DataInputStream.readFixedBytes(length: Int): ByteArray {
    if (length < 0) {
        throw PatchException("Invalid length in PairIP seed resource $PAIRIP_SEED_RESOURCE.")
    }
    val bytes = ByteArray(length)
    readFully(bytes)
    return bytes
}

private fun DataInputStream.readBoundedString(): String {
    val length = readUnsignedShort()
    val bytes = ByteArray(length)
    readFully(bytes)
    return String(bytes, Charsets.UTF_8)
}
