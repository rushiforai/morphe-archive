package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings id; `controls/ClipFilters.java` reads the same one. */
internal const val CLIP_FILTERS = "samsungkeyboard.clip_filters"

/** The kinds in the note Samsung's sorter leaves with a clip; the clip's own reader of that note tests for them. */
internal val CLIP_KIND_STRINGS = setOf("map_address", "url", "phone_number", "email_address")

private const val CLIP_FILTERS_CLASS = "${SAMSUNG_CONTROLS_PACKAGE}ClipFilters;"
private const val CLIP_ENTITY = "Lcom/samsung/android/honeyboard/icecone/clipboard/data/entity/Clip;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.register() = (this as OneRegisterInstruction).registerA
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.sig() = "$definingClass->$name"

/** The answer of the only call of [flag] in this method: the index behind its move-result, and the register. */
private fun MutableMethod.answerOf(flag: Method, what: String): Pair<Int, Int> {
    val code = code()
    val call = code.indices.singleOrNull { code[it].call()?.let { c -> c.definingClass == flag.definingClass && c.name == flag.name && c.parameterTypes.isEmpty() } == true }
        ?: throw PatchException("$what: ${sig()} does not ask ${flag.sig()} once")
    if (code[call + 1].opcode != Opcode.MOVE_RESULT) throw PatchException("$what: ${sig()} does not use the answer of ${flag.sig()}")
    requireNoBranchTargetAt(call + 2, what)
    return call + 2 to code[call + 1].register()
}

/** The keyboard's one question whether its clipboard has the filters, as the panel asks it before it shows the chips. */
private fun BytecodePatchContext.filtersFlag(what: String): MutableMethod {
    val shows = classDefBy(CLIPBOARD_VIEW_MODEL).methods.singleOrNull { it.descriptor() == "getCategoryLayoutVisibility()Z" }
        ?: throw PatchException("$what: $CLIPBOARD_VIEW_MODEL has no getCategoryLayoutVisibility()")
    val asked = shows.code().firstNotNullOfOrNull { it.call() }?.takeIf { it.returnType == "Z" && it.parameterTypes.isEmpty() }
    val flag = asked?.let { a -> classDefByOrNull(a.definingClass)?.methods?.singleOrNull { it.descriptor() == "${a.name}()Z" } }
        ?: throw PatchException("$what: ${shows.sig()} does not start with one question")
    return mutableOf(flag)
}

@Suppress("unused")
val clipboardFiltersPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = CLIP_FILTERS,
        name = "Clipboard filters",
        description = "Shows only phone numbers, websites, emails or images in the clipboard when you tap a filter above it.",
        category = SamsungKeyboardControlsCategory.CLIPBOARD,
        default = false,
        // The keyboard makes its list of filters once.
        restartRequired = true,
        icon = "tag",
    ),
    description = "Adds filters for phone numbers, websites, emails and images to the clipboard. Turn it on in Patch settings.",
    default = true,
    // Pins are counted per filter, so with filters more can be pinned than the usual limit leaves room for.
    dependencies = setOf(emptyClipboardListGuardPatch),
) {
    val what = "Clipboard filters"

    // Validate every site first, then edit.
    // 1. The question and the static field with Samsung's own answer: true on phones for China.
    val flag = filtersFlag(what)
    val stock = flag.code().let { code ->
        code.firstOrNull()?.fieldRef()?.takeIf {
            code.size == 2 && code[0].opcode == Opcode.SGET_BOOLEAN && code[1].opcode == Opcode.RETURN && code[1].register() == code[0].register()
        }
    } ?: throw PatchException("$what: ${flag.sig()} does more than return a field")
    classDefBy(stock.definingClass).requirePublic(what, fields = listOf(stock.name))

    // 2. The clip reads its kinds from the note of Samsung's sorter, only while the answer is true.
    val clip = FormattedClipPasteFingerprint.method.parameterNames()[0]
    val sort = classDefBy(clip).methods.singleOrNull { m -> m.descriptor().endsWith("($STRING)V") && m.code().mapNotNull { it.string() }.containsAll(CLIP_KIND_STRINGS) }
        ?.let { mutableOf(it) } ?: throw PatchException("$what: $clip does not read its kinds")
    val kinds = sort.code().filter { it.opcode == Opcode.IPUT }.mapNotNull { it.fieldRef() }.distinctBy { it.name }.singleOrNull()
        ?.takeIf { it.definingClass == clip && it.type == "I" } ?: throw PatchException("$what: ${sort.sig()} does not keep the kinds in one field")
    val text = clipTextField(what)
    val self = sort.implementation!!.registerCount - 2
    if (self !in 1..15) throw PatchException("$what: ${sort.sig()} has no free first register")

    // 3. Samsung's sorter, its "AI writer": not asked for our filters.
    val writers = mutableListOf<Method>()
    classDefForEach { c ->
        c.methods.filterTo(writers) { m ->
            m.returnType == "V" && m.parameterNames() == listOf(CLIP_ENTITY) && m.code().any { it.call()?.let { r -> r.definingClass == flag.definingClass && r.name == flag.name } == true } &&
                m.code().any { it.call()?.let { r -> r.definingClass == CLIP_ENTITY && r.name == "setExtraStr3" } == true }
        }
    }
    val writer = writers.singleOrNull()?.let { mutableOf(it) } ?: throw PatchException("$what: expected one sorter, found ${writers.map { it.sig() }}")
    val (writes, writerAnswer) = writer.answerOf(flag, what)

    // 4. The class with the size of the clipboard history (200 instead of 40 with filters), the chips and their names in the log.
    val clinit = mutableClassDefBy(clipboardCapField(what).definingClass).methods.singleOrNull { it.name == "<clinit>" }
        ?: throw PatchException("$what: the class of the clipboard history's size has no <clinit>")
    val (sizes, sizeAnswer) = clinit.answerOf(flag, what)
    val code = clinit.code()
    val lists = code.indices.filter { code[it].opcode == Opcode.SPUT_OBJECT && code[it].fieldRef()?.type == LIST }
    if (lists.size != 2 || lists.any { it < sizes || code[it - 1].opcode != Opcode.MOVE_RESULT_OBJECT || code[it - 1].register() != code[it].register() || code[it].register() > 15 }) {
        throw PatchException("$what: ${clinit.sig()} does not keep two lists of chips")
    }
    lists.forEach { clinit.requireNoBranchTargetAt(it, what) }

    val answer = flag.code()[0].register()
    flag.addInstructionsChecked(
        1,
        """
            invoke-static {v$answer}, $CLIP_FILTERS_CLASS->on(Z)Z
            move-result v$answer
        """,
    )
    sort.addInstructionsWithLabelsChecked(
        0,
        """
            iget-object v0, p0, $text
            invoke-static {v0}, $CLIP_FILTERS_CLASS->sort($STRING)I
            move-result v0
            if-ltz v0, :morphe_stock
            iput v0, p0, $kinds
            return-void
        """,
        ExternalLabel("morphe_stock", sort.getInstruction(0)),
    )
    // Here Samsung's own answer counts: no sorter, and the size of the history does not change.
    writer.addInstructionsChecked(writes, "sget-boolean v$writerAnswer, $stock")
    for (index in lists.sortedDescending()) {
        val register = code[index].register()
        clinit.addInstructionsChecked(
            index,
            """
                invoke-static {v$register}, $CLIP_FILTERS_CLASS->chips($LIST)$LIST
                move-result-object v$register
            """,
        )
    }
    clinit.addInstructionsChecked(sizes, "sget-boolean v$sizeAnswer, $stock")
    log.info("$what: ${flag.sig()} (stock ${stock.name}), kinds in $kinds, sorter ${writer.sig()}, chips in ${clinit.definingClass}")
}
