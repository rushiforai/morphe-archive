package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.samsungkeyboard.controls.KeyboardServiceWindowShownFingerprint
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.requireLocal
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.Constants.COMPATIBILITY_SAMSUNG_KEYBOARD
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings ids; `controls/PlainPaste.java`, `ClipPreviews.java` and `ClipExpiry.java` read the same ones. */
internal const val PASTE_PLAIN = "samsungkeyboard.paste_plain"
internal const val HIDE_CLIP_PREVIEWS = "samsungkeyboard.hide_clip_previews"
internal const val CLIP_EXPIRY_PREFIX = "samsungkeyboard.clip_expiry_"

/** The offered ages in hours; `controls/ClipExpiry.java` lists the same ones. */
internal val CLIP_EXPIRY_HOURS = mapOf(1 to "1 hour", 24 to "1 day", 168 to "7 days", 720 to "30 days")

/** The clipboard's stored clip and the suggestion strip's view model, both kept by the app. */
private const val CLIP_ENTITY = "Lcom/samsung/android/honeyboard/icecone/clipboard/data/entity/Clip;"
internal const val STRIP_VIEW_MODEL = "Lcom/samsung/android/honeyboard/textboard/smartcandidate/viewmodel/SmartCandidateViewModel;"

/** The parameter names Kotlin leaves in the method that fills a clipboard card. */
internal val CARD_BIND_STRINGS = setOf("clipItem", "clipboardViewListener", "category")

private const val PLAIN_PASTE = "${SAMSUNG_CONTROLS_PACKAGE}PlainPaste;"
private const val CLIP_PREVIEWS = "${SAMSUNG_CONTROLS_PACKAGE}ClipPreviews;"
private const val CLIP_EXPIRY = "${SAMSUNG_CONTROLS_PACKAGE}ClipExpiry;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val URI = "Landroid/net/Uri;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.register() = (this as OneRegisterInstruction).registerA
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.sig() = "$definingClass->$name"
private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)

/** The register of parameter [index] of an instance method without wide parameters, checked to not be written before [until]. */
private fun MutableMethod.untouchedParameter(index: Int, what: String, until: Int = Int.MAX_VALUE): Int {
    val register = implementation!!.registerCount - parameterTypes.size + index
    if (register > 15) throw PatchException("$what: v$register of ${sig()} does not fit the inserted call")
    if (code().take(until).any { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register }) {
        throw PatchException("$what: ${sig()} writes its parameter $index")
    }
    return register
}

/** The text of a clip in the clipboard panel: what the card of a formatted clip commits without its formatting. */
internal fun BytecodePatchContext.clipTextField(what: String): FieldReference {
    val paste = FormattedClipPasteFingerprint.method
    val clip = paste.parameterNames()[0]
    val texts = classDefBy(paste.definingClass).methods.flatMap { method ->
        val body = method.code()
        body.indices.filter { it > 0 && body[it].call()?.let { c -> c.name == "commitText" && c.params() == listOf(STRING) } == true }
            .map { body[it - 1].takeIf { read -> read.opcode == Opcode.IGET_OBJECT }?.fieldRef() }
    }
    val text = texts.singleOrNull()?.takeIf { it.definingClass == clip && it.type == STRING }
        ?: throw PatchException("$what: ${paste.definingClass} does not commit one text field of $clip")
    classDefBy(clip).requirePublic(what, fields = listOf(text.name))
    return text
}

@Suppress("unused")
val pasteAsPlainTextPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = PASTE_PLAIN,
        name = "Paste as plain text",
        description = "Pastes an item you tap in the clipboard without its formatting, also with the Paste button of Text editing buttons.",
        category = SamsungKeyboardControlsCategory.CLIPBOARD,
        default = false,
        icon = "text",
    ),
    description = "Pastes an item you tap in the clipboard without its formatting. Turn it on in Patch settings.",
    default = true,
) {
    val what = "Paste as plain text"

    // 1. The card of a clip with formatted text: its second value decides between ClipData and the text alone.
    val paste = FormattedClipPasteFingerprint.method
    val mode = paste.implementation!!.registerCount - 1
    val code = paste.code()
    val ask = code.indexOfFirst { it.opcode == Opcode.IF_EQZ && it.register() == mode }
    val main = code.indexOfFirst { it.call()?.name == "isMainInputConnection" }
    // The keyboard's own fallback (not the main text field) must be the same branch: there the text is committed.
    fun target(index: Int) = (code[index] as BuilderOffsetInstruction).target.location.index
    val shapeOk = ask in 0 until main && code.take(ask).none { it.opcode.setsRegister() && it.register() == mode } &&
        code[main + 1].opcode == Opcode.MOVE_RESULT && code[main + 2].opcode == Opcode.IF_EQZ &&
        code[main + 2].register() == code[main + 1].register() && target(ask) == target(main + 2)
    if (!shapeOk) throw PatchException("$what: ${paste.sig()} chooses between text and formatting in another way")
    val item = paste.untouchedParameter(0, what, until = ask)
    paste.requireNoBranchTargetAt(ask, what)

    // 2. The text that branch commits is a field of the clip.
    val text = clipTextField(what)

    val scratch = paste.findFreeRegister(ask, item, mode)
    if (scratch > 15 || scratch >= paste.implementation!!.registerCount - 3 || mode > 15) {
        throw PatchException("$what: no low free register in ${paste.sig()}")
    }
    paste.addInstructionsChecked(
        ask,
        """
            iget-object v$scratch, v$item, $text
            invoke-static {v$mode, v$scratch}, $PLAIN_PASTE->mode(I$STRING)I
            move-result v$mode
        """,
    )
    log.info("$what: ${paste.sig()} asks at $ask (text $text)")
}

/** The clipboard panel's cards: the base class with the views, and the method of each kind that fills one. */
private class ClipCards(val base: Method, val binds: List<MutableMethod>)

private fun BytecodePatchContext.clipCards(what: String): ClipCards {
    val fills = mutableListOf<Method>()
    classDefForEach { c ->
        c.methods.filterTo(fills) { m ->
            m.returnType == c.type && m.parameterTypes.size == 6 && m.code().mapNotNull { it.string() }.toSet().containsAll(CARD_BIND_STRINGS)
        }
    }
    val base = fills.singleOrNull() ?: throw PatchException("$what: expected one base class of the clipboard cards, found ${fills.map { it.sig() }}")
    val binds = mutableListOf<Method>()
    classDefForEach { c ->
        if (c.superclass == base.definingClass) c.methods.filterTo(binds) { it.descriptor() == base.descriptor() && it.implementation != null }
    }
    return ClipCards(base, binds.map { mutableOf(it) })
}

/** A place where [method] shows a text or loads a picture of the clip in register [item]. */
private class CardSite(val method: MutableMethod, val index: Int, val item: Int, val picture: Boolean)

/**
 * The places of one card. A shown text also goes into the card's content description, from the same register: a hook
 * right before setText covers both, and this fails when that is no longer so.
 */
private fun cardSites(bind: MutableMethod, card: String, loader: Method, what: String): List<CardSite> {
    val code = bind.code()
    return code.indices.mapNotNull { i ->
        val call = code[i].call() ?: return@mapNotNull null
        val shows = call.definingClass == TEXT_VIEW && call.name == "setText"
        val loads = call.name == loader.name && call.params() == listOf(URI) && call.definingClass in setOf(card, bind.definingClass)
        if (!shows && !loads) return@mapNotNull null
        val item = bind.untouchedParameter(0, what)
        val registers = code[i] as? FiveRegisterInstruction ?: throw PatchException("$what: ${bind.sig()} at $i is a range call")
        if (shows) {
            if (call.params() != listOf(CHAR_SEQUENCE)) throw PatchException("$what: ${bind.sig()} sets a text in another way: $call")
            val described = code.drop(i + 1).any {
                it.call()?.let { c -> c.name == "append" && c.params().singleOrNull() in setOf(OBJECT, CHAR_SEQUENCE) } == true &&
                    (it as? FiveRegisterInstruction)?.registerD == registers.registerD
            }
            if (!described) throw PatchException("$what: the content description of ${bind.sig()} does not follow the text at $i")
            bind.requireNoBranchTargetAt(i, what)
        }
        CardSite(bind, i, item, loads)
    }
}

@Suppress("unused")
val hideClipboardPreviewsPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_CLIP_PREVIEWS,
        name = "Hide clipboard previews",
        description = "Shows when an item was copied instead of its text or picture, in the clipboard and on the suggestion strip. " +
            "Tapping it still pastes it.",
        category = SamsungKeyboardControlsCategory.CLIPBOARD,
        default = false,
        icon = "eye_off",
    ),
    description = "Hides copied text and pictures in the clipboard and on the suggestion strip. Turn it on in Patch settings.",
    default = true,
) {
    val what = "Hide clipboard previews"

    // Validate every site first, then edit.
    // 1. The cards, their two views and the way they load a picture.
    val cards = clipCards(what)
    val card = classDefBy(cards.base.definingClass)
    card.requirePublic(what, methods = listOf("getTextView()$TEXT_VIEW", "getImageView()$IMAGE_VIEW"))
    val loader = card.methods.singleOrNull { it.parameterNames() == listOf(URI) && it.returnType == "V" }
        ?: throw PatchException("$what: ${card.type} has no single method that loads a picture")
    card.requirePublic(what, methods = listOf(loader.descriptor()))

    // 2. When a clip was copied: the field its constructor fills from the stored clip.
    val clip = cards.base.parameterNames()[0]
    val copied = classDefBy(clip).methods.singleOrNull { it.name == "<init>" && it.parameterNames() == listOf(CLIP_ENTITY) }?.code().orEmpty().let { code ->
        val read = code.indexOfFirst { it.call()?.let { c -> c.definingClass == CLIP_ENTITY && c.name == "getTimestamp" && c.returnType == "J" } == true }
        val time = code.getOrNull(read + 1)?.takeIf { read >= 0 && it.opcode == Opcode.MOVE_RESULT_WIDE }?.register()
        code.firstOrNull { it.opcode == Opcode.IPUT_WIDE && it.register() == time }?.fieldRef()
    } ?: throw PatchException("$what: $clip does not keep the time it was copied")
    classDefBy(clip).requirePublic(what, fields = listOf(copied.name))

    // 3. Every place where a card shows a text or loads a picture.
    val sites = cards.binds.flatMap { cardSites(it, card.type, loader, what) }
    val texts = sites.count { !it.picture }
    val pictures = sites.count { it.picture }
    // 5.9.50.48: a plain text card, a formatted one with and without a picture, and an image card.
    if (texts != 3 || pictures != 3) throw PatchException("$what: expected 3 texts and 3 pictures on the cards, found $texts and $pictures")

    // 4. The copied item on the suggestion strip. A text and something found in one share the description "copied text".
    val viewModel = mutableClassDefBy(STRIP_VIEW_MODEL)
    fun strip(descriptor: String) = viewModel.methods.singleOrNull { it.descriptor() == descriptor }
        ?: throw PatchException("$what: $STRIP_VIEW_MODEL has no $descriptor")
    fun Method.kinds() = code().filter { it.opcode == Opcode.INSTANCE_OF }.map { (it as ReferenceInstruction).reference.toString() }
    val label = strip("getContentDescription()$STRING")
    val kinds = label.kinds()
    val candidate = label.code().firstOrNull { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()?.takeIf { it.definingClass == STRIP_VIEW_MODEL }
    val fromClipboard = kinds.take(3).map { classDefByOrNull(it) }
    if (candidate == null || fromClipboard.size != 3 || fromClipboard.any { it == null } || fromClipboard.map { it!!.superclass }.toSet().size != 1 ||
        kinds[0] != strip("getDivideTextIconVisibility()Z").kinds().firstOrNull() || kinds[2] != strip("setTextData()V").kinds().firstOrNull()
    ) {
        throw PatchException("$what: the suggestion strip tells a copied text and a copied image apart in another way: $kinds")
    }
    fromClipboard.forEach { it!!.requirePublic(what) }
    val stripText = strip("getTextCandidate()$STRING")
    stripText.requireLocal()
    val stripImage = strip("getImageCandidateUri()$URI")
    val answer = stripImage.code().indices.singleOrNull { stripImage.code()[it].opcode == Opcode.RETURN_OBJECT }
        ?: throw PatchException("$what: ${stripImage.sig()} has more than one answer")
    stripImage.requireNoBranchTargetAt(answer, what)

    // The parts of our class that need the keyboard's classes.
    finishStub(CLIP_PREVIEWS, "copied($OBJECT)J", 2, "check-cast p0, $clip\niget-wide v0, p0, $copied\nreturn-wide v0")
    finishStub(CLIP_PREVIEWS, "load($OBJECT$URI)V", 0, "check-cast p0, ${card.type}\ninvoke-virtual {p0, p1}, $loader\nreturn-void")
    for ((stub, view) in listOf("textOf($OBJECT)$TEXT_VIEW" to "getTextView()$TEXT_VIEW", "pictureOf($OBJECT)$IMAGE_VIEW" to "getImageView()$IMAGE_VIEW")) {
        finishStub(
            CLIP_PREVIEWS, stub, 0,
            """
                check-cast p0, ${card.type}
                invoke-virtual {p0}, ${card.type}->$view
                move-result-object p0
                return-object p0
            """,
        )
    }
    finishStub(
        CLIP_PREVIEWS, "isCopiedText($OBJECT)Z", 1,
        """
            instance-of v0, p0, ${kinds[0]}
            instance-of p0, p0, ${kinds[1]}
            or-int/2addr v0, p0
            return v0
        """,
    )

    // The cards, last site first so the indexes stay right.
    for (site in sites.sortedByDescending { it.index }) {
        val call = site.method.getInstruction<FiveRegisterInstruction>(site.index)
        if (site.picture) {
            site.method.replaceInstruction(
                site.index,
                "invoke-static {v${call.registerC}, v${call.registerD}, v${site.item}}, $CLIP_PREVIEWS->image($OBJECT$URI$OBJECT)V",
            )
        } else {
            site.method.addInstructionsChecked(
                site.index,
                """
                    invoke-static {v${call.registerD}, v${site.item}}, $CLIP_PREVIEWS->text($CHAR_SEQUENCE$OBJECT)$CHAR_SEQUENCE
                    move-result-object v${call.registerD}
                """,
            )
        }
    }
    // The suggestion strip: our label for a copied text (its content description reads the same method), no picture.
    stripText.addInstructionsWithLabelsChecked(
        0,
        """
            iget-object v0, p0, $candidate
            invoke-static {v0}, $CLIP_PREVIEWS->strip($OBJECT)$STRING
            move-result-object v0
            if-eqz v0, :morphe_stock
            return-object v0
        """,
        ExternalLabel("morphe_stock", stripText.getInstruction(0)),
    )
    val image = stripImage.getInstruction<OneRegisterInstruction>(answer).registerA
    stripImage.addInstructionsChecked(
        answer,
        """
            invoke-static {v$image}, $CLIP_PREVIEWS->stripImage($URI)$URI
            move-result-object v$image
        """,
    )
    log.info("$what: $texts texts and $pictures pictures of ${card.type}, copied at $copied; suggestion strip: ${kinds.take(3)}")
}

@Suppress("unused")
val deleteUnpinnedClipsPatch = bytecodePatch(
    name = "Delete unpinned clips",
    description = "Lets you pick an age in Patch settings after which unpinned clipboard items are deleted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SAMSUNG_KEYBOARD)
    dependsOn(samsungKeyboardControls.patch)

    execute {
        classDefBy(CLIP_EXPIRY)
        // Reads the choice and at most starts a thread. Behind the keyboard's own "a restore is running" return, so
        // nothing is deleted meanwhile.
        val shown = KeyboardServiceWindowShownFingerprint.method
        val code = shown.code()
        val back = code.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
        if (back < 1 || code[back - 1].opcode != Opcode.IF_EQZ || (code[back - 1] as BuilderOffsetInstruction).target.location.index != back + 1) {
            throw PatchException("Delete unpinned clips: ${shown.sig()} does not start with its restore check")
        }
        // -1 = this. The keyboard itself fills this register with something else further down.
        val service = shown.untouchedParameter(-1, "Delete unpinned clips", until = back + 1)
        shown.addInstructionsAtControlFlowLabelChecked(back + 1, "invoke-static {v$service}, $CLIP_EXPIRY->opened(Landroid/content/Context;)V")
        // It deletes, so no age is picked to begin with.
        CLIP_EXPIRY_HOURS.forEach { (hours, age) ->
            samsungKeyboardControls.register(
                HevalFeature(
                    id = "$CLIP_EXPIRY_PREFIX$hours",
                    name = age,
                    description = "Deletes copied texts and images for good once they are older than $age, each time the keyboard opens. " +
                        "Pinned items stay.",
                    category = SamsungKeyboardControlsCategory.CLIPBOARD,
                    default = false,
                    icon = "clock",
                    choice = "Delete unpinned items after",
                ),
            )
        }
    }
}
