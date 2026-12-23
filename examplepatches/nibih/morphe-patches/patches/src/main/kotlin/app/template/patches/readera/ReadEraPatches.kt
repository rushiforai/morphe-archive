package app.template.patches.readera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.READERA_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val MINIMUM_DESCRIPTION_LENGTH = 50L
private const val MAXIMUM_DESCRIPTION_LENGTH = 1500L
private const val READ_LAYOUT_MAIN = "Lorg/readera/read/widget/ReadLayoutMain;"
private const val CHAPTER_PAGE_LIMIT = 1000L

/**
 * Deliberately does not filter on the 50/1500 literals: another patch bundle may already
 * have replaced them, and we still want to find the method and no-op instead of failing.
 */
private val BookDescriptionFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        string("DocMetaUtils normalizeAnnotation: len: %d, input: "),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "Ljava/lang/String;"),
        methodCall(definingClass = "Ljava/lang/String;", name = "substring", parameters = listOf("I", "I")),
    ),
)

private val endsWith = methodCall(definingClass = "Ljava/lang/String;", name = "endsWith")
private val contains = methodCall(definingClass = "Ljava/lang/String;", name = "contains")

private val LogNamedTextFileFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "toLowerCase", parameters = listOf("Ljava/util/Locale;")),
        endsWith,
        endsWith,
        endsWith,
        endsWith,
        endsWith,
        endsWith,
        contains,
        contains,
        contains,
    ),
)

private val RETURN_OPCODES = setOf(Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_VOID, Opcode.RETURN_WIDE)

/**
 * These three patches overlap with patches from hxreborn's bundle. They are off by default
 * and skip silently when the target method is already patched, so both bundles can be used.
 */
@Suppress("unused")
val readEraFullBookDescriptionsPatch = bytecodePatch(
    name = "Full book descriptions",
    description = "Shows the whole book description in About document, including very short and very long ones.",
    default = false,
) {
    compatibleWith(READERA_COMPATIBILITY)

    execute {
        val method = BookDescriptionFingerprint.methodOrNull ?: return@execute
        val instructions = method.implementation?.instructions ?: return@execute
        var minimumIndex = -1
        var maximumIndex = -1
        instructions.forEachIndexed { index, instruction ->
            val literal = (instruction as? WideLiteralInstruction)?.wideLiteral ?: return@forEachIndexed
            if (literal == MINIMUM_DESCRIPTION_LENGTH && minimumIndex < 0) minimumIndex = index
            if (literal == MAXIMUM_DESCRIPTION_LENGTH && maximumIndex < 0) maximumIndex = index
        }
        // A previous patch already replaced one or both literals.
        if (minimumIndex < 0 || maximumIndex < 0) return@execute
        val minimumRegister = (instructions.elementAt(minimumIndex) as OneRegisterInstruction).registerA
        val maximumRegister = (instructions.elementAt(maximumIndex) as OneRegisterInstruction).registerA
        method.replaceInstruction(minimumIndex, "const/4 v$minimumRegister, 0x0")
        method.replaceInstruction(maximumIndex, "const v$maximumRegister, ${Int.MAX_VALUE}")
    }
}

@Suppress("unused")
val readEraPageCounterInLongChaptersPatch = bytecodePatch(
    name = "Page counter in long chapters",
    description = "Keeps the page counter next to the chapter title in chapters of 1,000 pages or more.",
    default = false,
) {
    compatibleWith(READERA_COMPATIBILITY)

    execute {
        val classDef = mutableClassDefByOrNull(READ_LAYOUT_MAIN) ?: return@execute
        val targets = classDef.methods.asSequence().flatMap { method ->
            val instructions = method.implementation?.instructions ?: return@flatMap emptySequence()
            instructions.asSequence().mapIndexedNotNull { index, instruction ->
                if ((instruction as? WideLiteralInstruction)?.wideLiteral == CHAPTER_PAGE_LIMIT) {
                    method to index
                } else {
                    null
                }
            }
        }.toList()
        // Only patch the unambiguous single site; more than one means the layout changed.
        val (method, index) = targets.singleOrNull() ?: return@execute
        val register = (method.implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
        method.replaceInstruction(index, "const v$register, ${Int.MAX_VALUE}")
    }
}

@Suppress("unused")
val readEraImportLogNamedTextFilesPatch = bytecodePatch(
    name = "Import log-named text files",
    description = "Adds .txt files to the library even when their name ends in log.txt or json.txt, or they sit in a logs folder.",
    default = false,
) {
    compatibleWith(READERA_COMPATIBILITY)

    execute {
        val method = LogNamedTextFileFingerprint.methodOrNull ?: return@execute
        val instructions = method.implementation?.instructions ?: return@execute
        // Another bundle may already have prepended an early return.
        if (instructions.take(4).any { it.opcode in RETURN_OPCODES }) return@execute
        method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
