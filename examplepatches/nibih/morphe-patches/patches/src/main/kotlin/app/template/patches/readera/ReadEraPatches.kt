package app.template.patches.readera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.READERA_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MINIMUM_DESCRIPTION_LENGTH = 50L
private const val MAXIMUM_DESCRIPTION_LENGTH = 1500L

private val BookDescriptionFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        app.morphe.patcher.string("DocMetaUtils normalizeAnnotation: len: %d, input: "),
        literal(MINIMUM_DESCRIPTION_LENGTH),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "Ljava/lang/String;"),
        literal(MAXIMUM_DESCRIPTION_LENGTH),
        methodCall(definingClass = "Ljava/lang/String;", name = "substring", parameters = listOf("I", "I")),
    ),
)

private val ChapterPageCounterFingerprint = Fingerprint(
    definingClass = "Lorg/readera/read/widget/ReadLayoutMain;",
    filters = listOf(literal(1000L)),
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

@Suppress("unused")
val readEraFullBookDescriptionsPatch = bytecodePatch(
    name = "Full book descriptions",
    description = "Shows the whole book description in About document, including very short and very long ones.",
    default = true,
) {
    compatibleWith(READERA_COMPATIBILITY)

    execute {
        val match = BookDescriptionFingerprint.matchAll(1..1).single()
        val (_, minimumLength, _, maximumLength) = match.instructionMatches
        val minimumRegister = (minimumLength.instruction as OneRegisterInstruction).registerA
        val maximumRegister = (maximumLength.instruction as OneRegisterInstruction).registerA
        match.method.apply {
            replaceInstruction(minimumLength.index, "const/4 v$minimumRegister, 0x0")
            replaceInstruction(maximumLength.index, "const v$maximumRegister, ${Int.MAX_VALUE}")
        }
    }
}

@Suppress("unused")
val readEraPageCounterInLongChaptersPatch = bytecodePatch(
    name = "Page counter in long chapters",
    description = "Keeps the page counter next to the chapter title in chapters of 1,000 pages or more.",
    default = true,
) {
    compatibleWith(READERA_COMPATIBILITY)

    execute {
        val pageCounter = ChapterPageCounterFingerprint.matchAll(1..1).single()
        val (pageLimit) = pageCounter.instructionMatches
        val limitRegister = (pageLimit.instruction as OneRegisterInstruction).registerA
        pageCounter.method.replaceInstruction(pageLimit.index, "const v$limitRegister, ${Int.MAX_VALUE}")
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
        LogNamedTextFileFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
