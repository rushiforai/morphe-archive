package app.template.patches.guardian.headlines

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_GUARDIAN
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import java.util.logging.Logger

private const val PATCH = "Hide headlines with chosen words"
internal const val HIDE_HEADLINES = "Lapp/template/extension/guardian/HideHeadlines;"
private const val LIST = "Ljava/util/List;"

/** Set on a model that the filter took everything from, for the model around it. What the server sent empty has it off. */
internal const val EMPTIED_FIELD = "hevalEmptied"
internal const val TITLE_PIECE = "COLLECTION_DESIGN_TITLEPIECE"

private val logger = Logger.getLogger("HideHeadlines")

/** The models are filled in inside out, so each list is already without the hidden cards when its owner is built. */
internal enum class ModelList(val model: String, val field: String, val filter: String, val marked: Boolean) {
    SUBLINKS("Card", "sublinks", "hideArticles", marked = false),
    CARDS("Column", "cards", "hideCards", marked = true),
    COLUMNS("Row", "columns", "dropEmptyColumns", marked = true),
    COLLECTION_ROWS("Collection", "rows", "dropEmptyRows", marked = true),
    LIST_ROWS("List", "rows", "dropEmptyListRows", marked = false),
}

/** What else the extension reads: model, field and type. */
private val READ_FIELDS = listOf(
    Triple("Card", "article", mapi("Article")),
    Triple("Article", "title", "Ljava/lang/String;"),
    Triple("Article", "kicker", "Ljava/lang/String;"),
    Triple("Article", "trail_text", "Ljava/lang/String;"),
    Triple("Row", "thrasher", mapi("Thrasher")),
    Triple("Collection", "design", mapi("Collection\$CollectionDesign")),
)

private val wordsOption = stringOption(
    key = "words",
    default = "",
    title = "Words",
    description = "Words or phrases, separated by commas. Only whole words count; capitals do not matter. Search, saved and related articles and web-only cards are not covered.",
    required = false,
) { true }

/** As a smali string literal holds it, whatever was typed. */
internal fun smaliText(text: String) = text.map { c ->
    if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c == ' ' || c == ',') c.toString() else "\\u%04x".format(c.code)
}.joinToString("")

/** Drops the hidden entries from [list] in the constructor of its model, right before the constructor copies it, and gives the model its mark. */
private fun BytecodePatchContext.filterInConstructor(list: ModelList) {
    val type = mapi(list.model)
    val model = mutableClassDefBy(type)
    if (list.marked) {
        model.fields.add(
            ImmutableField(type, EMPTIED_FIELD, "Z", AccessFlags.PUBLIC.value or AccessFlags.TRANSIENT.value, null, null, null).toMutable(),
        )
    }
    val constructor = model.methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("$PATCH: $type has more or less than one constructor")
    val code = constructor.implementation!!.instructions.toList()
    // this.cards = immutableCopyOf("cards", cards)
    val name = code.indices.singleOrNull { ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == list.field }
        ?: throw PatchException("$PATCH: $type does not name \"${list.field}\" once")
    val copy = code.getOrNull(name + 1)
    val copied = (copy as? ReferenceInstruction)?.reference as? MethodReference
    if (copy?.opcode != Opcode.INVOKE_STATIC || copied?.parameterTypes?.joinToString("") != "Ljava/lang/String;$LIST") {
        throw PatchException("$PATCH: $type does not copy \"${list.field}\"")
    }
    val register = (copy as FiveRegisterInstruction).registerD
    constructor.requireNoBranchTargetAt(name + 1, PATCH)
    constructor.addInstructionChecked(name + 1, "invoke-static { p0, v$register }, $HIDE_HEADLINES->${list.filter}(Ljava/lang/Object;$LIST)V")
}

/**
 * Leaves out the articles whose title, kicker or trail text has one of the chosen words, on the fronts and in the lists
 * of articles. That happens where the app builds its models from the server's answer, so the related article,
 * column, row and heading that the filter leaves empty go too; what the server sends empty stays. Cards without an article (web blocks, puzzles, podcasts) stay.
 * Search, saved and related articles come from other models and stay stock.
 */
@Suppress("unused")
val hideHeadlinesPatch = bytecodePatch(
    name = PATCH,
    description = "Hides articles in sections and topic lists when the headline or summary has a word you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GUARDIAN)
    extendWith("extensions/guardian.mpe")
    wordsOption()

    execute {
        val words = wordsOption.value.orEmpty()
        if (words.none { it.isLetterOrDigit() }) {
            logger.warning("$PATCH: no words were chosen, so nothing will be hidden. Fill in the \"Words\" option.")
            return@execute
        }

        // 1. The words.
        mutableClassDefBy(HIDE_HEADLINES).methods.single { it.name == "words" }.addInstructionsChecked(
            0,
            """
                const-string v0, "${smaliText(words)}"
                return-object v0
            """,
        )

        // 2. The fields the extension reads by name.
        for ((model, field, type) in READ_FIELDS + ModelList.entries.map { Triple(it.model, it.field, LIST) }) {
            if (classDefBy(mapi(model)).fields.none { it.name == field && it.type == type }) {
                throw PatchException("$PATCH: ${mapi(model)} has no $field")
            }
        }
        val designs = classDefBy(mapi("Collection\$CollectionDesign")).methods.single { it.name == "<clinit>" }
        if (designs.implementation!!.instructions.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == TITLE_PIECE }) {
            throw PatchException("$PATCH: there is no $TITLE_PIECE")
        }

        // 3. The lists of cards, columns and rows.
        ModelList.entries.forEach { filterInConstructor(it) }

        // 4. A collection the filter took everything from would still show its heading. It takes the way of a collection that could not
        // be loaded, which the app leaves out: new FailedCollection(id, exception), and on to the next.
        CollectionsFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val failedInit = code.indices.singleOrNull { code[it].isFailedCollectionInit() }
                ?: throw PatchException("$PATCH: more or less than one failed collection is made")
            val init = code[failedInit] as FiveRegisterInstruction
            val (failed, id, exception) = Triple(init.registerC, init.registerD, init.registerE)
            val failedType = ((init as ReferenceInstruction).reference as MethodReference).definingClass
            val at = 1 + (code.indices.singleOrNull {
                code[it].opcode == Opcode.CHECK_CAST && ((code[it] as ReferenceInstruction).reference as TypeReference).type == mapi("Collection")
            } ?: throw PatchException("$PATCH: the loaded collection is not read once"))
            val collection = (code[at - 1] as OneRegisterInstruction).registerA
            // The register of the exception held the loaded result, and is written again before it is read.
            val result = (code[at - 2] as? TwoRegisterInstruction)?.registerB
            val nextUse = code.drop(at).firstOrNull { (it as? OneRegisterInstruction)?.registerA == exception }
            if (collection != failed || result != exception || nextUse?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("$PATCH: a loaded and a failed collection no longer share their registers")
            }
            requireNoBranchTargetAt(at, PATCH)
            requireNoBranchTargetAt(failedInit + 1, PATCH)

            addInstructionsWithLabelsChecked(
                at,
                """
                    invoke-static/range { v$collection .. v$collection }, $HIDE_HEADLINES->isHidden(Ljava/lang/Object;)Z
                    move-result v$exception
                    if-eqz v$exception, :stock
                    new-instance v$failed, $failedType
                    const/4 v$exception, 0x0
                    invoke-direct { v$failed, v$id, v$exception }, $failedType-><init>(Ljava/lang/String;Ljava/lang/Exception;)V
                    goto/16 :failed
                """,
                ExternalLabel("stock", getInstruction(at)),
                ExternalLabel("failed", getInstruction(failedInit + 1)),
            )
        }
    }
}
