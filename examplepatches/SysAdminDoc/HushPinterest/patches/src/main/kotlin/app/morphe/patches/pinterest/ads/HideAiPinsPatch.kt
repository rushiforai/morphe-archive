/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.ui.PIN_CLOSEUP_BASE_MODULE
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.methodsWithString
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.one
import app.morphe.patches.pinterest.ui.optionalTarget
import app.morphe.patches.pinterest.ui.parameters
import app.morphe.patches.pinterest.ui.strings
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide AI-labeled pins"

/** The pin's JSON name for the text of its AI label, such as "AI modified" (#48). */
private const val AI_LABEL = "digital_media_source_type_label"

internal const val AI_LABEL_HOOK = "$EXTENSION_PACKAGE/ads/AiPins;->label(Ljava/lang/String;)Ljava/lang/String;"

/** The request field for the label's text, which only a pin page's own request names (#48). */
internal const val AI_LABEL_FIELD = "pin.$AI_LABEL"

/** The request field for the pin's AI kind, which the pin field list every pin list shares names. */
internal const val AI_TYPE_FIELD = "pin.digital_media_source_type"

/** Whether the AI label should come with the pin, on the pin page's first bind (#48). */
internal const val AI_LABEL_FIRST_HOOK = "$EXTENSION_PACKAGE/ads/AiPins;->labelFirst()Z"

/**
 * The pin model's getter for [AI_LABEL]: every reader of the JSON name sits in the model or one of
 * its inner classes, the model holds the one String field with that name, and the getter is the
 * instance method taking nothing that reads it. Pinterest's own writer reads the field through a
 * separate accessor, so the hook changes what's shown and never what's saved. Throws when any
 * part isn't there in that shape.
 */
internal fun aiLabelGetter(): Method {
    val owners = classDefByStrings(AI_LABEL).map { it.type.substringBefore('$').removeSuffix(";") + ";" }.distinct()
    val field = owners.mapNotNull { classDefByOrNull(it) }.flatMap { model ->
        model.fields.filter { it.type == "Ljava/lang/String;" && it.isJson(AI_LABEL) }
    }.one("$PATCH: the pin's $AI_LABEL field")
    return classDefBy(field.definingClass).methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            method.returnType == "Ljava/lang/String;" && method.instructions().any {
                val read = (it as? ReferenceInstruction)?.reference as? FieldReference
                it.opcode == Opcode.IGET_OBJECT && read != null && read.definingClass == field.definingClass &&
                    read.name == field.name && read.type == field.type
            }
    }.one("$PATCH: the pin's $AI_LABEL getter")
}

/** Hands the getter's answer to [AI_LABEL_HOOK] on its way out, on the return's label. Goes in once. */
private fun installAiLabel(getter: Method) {
    val body = getter.instructions()
    val returnAt = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }.one("$PATCH: the $AI_LABEL getter's return")
    val register = (body[returnAt] as OneRegisterInstruction).registerA
    val method = mutable(getter)
    if (method.calls().any { "$it" == AI_LABEL_HOOK }) return
    method.addInstructionsAtControlFlowLabel(returnAt, """
        invoke-static/range { v$register .. v$register }, $AI_LABEL_HOOK
        move-result-object v$register
    """)
}

/** Where the shared pin field list answers, the register holding the list, and the call that adds a field to it. */
internal class AiLabelFields(val method: Method, val returnAt: Int, val list: Int, val add: String)

/**
 * The pin field list every pin list Pinterest asks for shares (#48): of the static methods that take
 * a field list alone and add [AI_TYPE_FIELD] to it, the one that calls none of the others. Home,
 * search, related pins and the pin page all build on it. It doesn't add [AI_LABEL_FIELD]; only the
 * pin page's own request does, so a pin opened from a list has no label text until that request
 * comes back with the likes. It adds the type with one call on the list, answers once, and nothing
 * writes the list on the way there. Throws when any part isn't there in that shape.
 */
internal fun aiLabelFields(): AiLabelFields {
    val adders = methodsWithString(AI_TYPE_FIELD).filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.size == 1 && method.parameterTypes[0].toString().startsWith("L")
    }
    val shared = adders.filter { adder ->
        adder.calls().none { called -> adders.any { it.definingClass == called.definingClass && it.name == called.name && it.parameters() == called.parameters() } }
    }.one("$PATCH: the pin field list every pin list shares")
    if (AI_LABEL_FIELD in shared.strings()) throw PatchException("$PATCH: the shared pin field list already asks for $AI_LABEL_FIELD")
    val code = shared.implementation!!
    if (code.tryBlocks.isNotEmpty()) throw PatchException("$PATCH: the shared pin field list catches something now")
    val body = shared.instructions()
    val list = code.registerCount - 1
    val named = body.indices.filter { ((body[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == AI_TYPE_FIELD }
        .one("$PATCH: the shared pin field list's $AI_TYPE_FIELD")
    val call = body.getOrNull(named + 1) as? FiveRegisterInstruction
    val add = ((call as? ReferenceInstruction)?.reference as? MethodReference)
    if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL || add == null || add.definingClass != shared.parameterTypes[0].toString() ||
        add.parameters() != listOf("Ljava/lang/String;") || add.returnType != "V" || call.registerCount != 2 ||
        call.registerC != list || call.registerD != (body[named] as OneRegisterInstruction).registerA) {
        throw PatchException("$PATCH: the shared pin field list no longer adds $AI_TYPE_FIELD with one call on the list")
    }
    val returnAt = body.indices.filter { body[it].opcode == Opcode.RETURN_VOID }.one("$PATCH: the shared pin field list's return")
    // A write of the list has to run straight on to an end of its own, so the return only ever sees the list it was handed.
    val kept = body.indices.filter { writesRegister(body[it], list) }.all { write ->
        val end = (write until body.size).firstOrNull { body[it].opcode in FIELD_LIST_ENDS } ?: return@all false
        returnAt !in write..end && (write until end).none { body[it] is OffsetInstruction }
    }
    if (!kept || list == 0 || list > 15) throw PatchException("$PATCH: the shared pin field list's list doesn't reach its return in a register the hook can name")
    return AiLabelFields(shared, returnAt, list, add.toString())
}

private val FIELD_LIST_ENDS = setOf(Opcode.RETURN_VOID, Opcode.THROW)

/** The image module, the place its label is bound, the field its view is kept in, and a local free there. */
internal class AiLabelModule(val method: Method, val labelAt: Int, val view: String, val scratch: Int)

/**
 * The pin page's image module (#48): the one closeup module whose updatePin reads the pin's AI label
 * before it hands the pin on to [PIN_CLOSEUP_BASE_MODULE]'s updatePin. That call keeps the pin and
 * makes the module's view the first time, and the label goes in a row of that view, so on a pin's
 * first bind the row isn't there yet and the label waits for the next bind. [view] is the field of
 * the module the label code reads the view from, the one its createView fills. The pin and the
 * module itself stay in their parameter registers up to the label. Throws when any part isn't
 * there in that shape.
 */
internal fun aiLabelModule(getter: Method): AiLabelModule {
    val pin = getter.definingClass
    val read = "$pin->${getter.name}()${getter.returnType}"
    val base = "$PIN_CLOSEUP_BASE_MODULE->updatePin($pin)V"
    val found = mutableListOf<Pair<Method, Int>>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in owner.methods) {
            if (method.name != "updatePin" || AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" ||
                method.parameters() != listOf(pin)) continue
            val body = method.instructions()
            val labelAt = body.indexOfFirst { "${(it as? ReferenceInstruction)?.reference}" == read }
            val handedOn = body.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER && "${(it as ReferenceInstruction).reference}" == base }
            if (labelAt >= 0 && handedOn > labelAt) found += method to labelAt
        }
    }
    val (method, labelAt) = found.one("$PATCH: the pin page module that binds the AI label before it keeps the pin")
    val body = method.instructions()
    val self = method.implementation!!.registerCount - 2
    val label = body[labelAt] as? FiveRegisterInstruction
    if (label == null || label.opcode != Opcode.INVOKE_VIRTUAL || label.registerCount != 1 || label.registerC != self + 1 || self + 1 > 15 ||
        body.take(labelAt).any { writesRegister(it, self) || writesRegister(it, self + 1) }) {
        throw PatchException("$PATCH: the image module's pin or the module itself has moved by its AI label")
    }
    val views = classDefBy(method.definingClass).methods.filter { it.name == "createView" && it.parameters().isEmpty() }
        .flatMap { create -> create.instructions().filter { it.opcode == Opcode.IPUT_OBJECT } }
        .mapNotNull { ((it as ReferenceInstruction).reference as? FieldReference)?.takeIf { field -> field.definingClass == method.definingClass } }
        .map { "$it" }.toSet()
    val view = body.drop(labelAt + 1).firstOrNull { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerB == self }
        ?.let { "${(it as ReferenceInstruction).reference}" }
    if (view == null || view !in views) throw PatchException("$PATCH: the image module's label row no longer sits in the view its createView makes")
    val missing = listOf("setPin($pin)V", "shouldShowForPin()Z", "createViewIfNecessary()V").filter { shape ->
        classDefByOrNull(PIN_CLOSEUP_BASE_MODULE)?.methods?.none { "${it.name}(${it.parameters().joinToString("")})${it.returnType}" == shape } != false
    }
    if (missing.isNotEmpty()) throw PatchException("$PATCH: $PIN_CLOSEUP_BASE_MODULE has no ${missing.joinToString()}")
    val scratch = method.freeLocalsAt("$PATCH: the image module's label", labelAt, 1).single()
    return AiLabelModule(method, labelAt, view, scratch)
}

/**
 * The AI label with the pin (#48), in two parts that find everything before either changes anything.
 * The shared pin field list asks for the label's text too, so a pin in any list already carries it,
 * and the image module makes its view in time to put the label in on the pin's first bind: it keeps
 * the pin and asks [PIN_CLOSEUP_BASE_MODULE]'s createViewIfNecessary first, as its own updatePin
 * would right after, when nothing has made the view yet and the pin page shows the module. Both ask
 * [AI_LABEL_FIRST_HOOK] each time and do nothing on no.
 */
internal fun installAiLabelFirst(getter: Method) {
    val fields = aiLabelFields()
    val module = aiLabelModule(getter)
    val list = mutable(fields.method)
    val bind = mutable(module.method)
    list.addInstructionsAtControlFlowLabel(fields.returnAt, """
        invoke-static {}, $AI_LABEL_FIRST_HOOK
        move-result v0
        if-eqz v0, :hush_label_unasked
        const-string v0, "$AI_LABEL_FIELD"
        invoke-virtual { v${fields.list}, v0 }, ${fields.add}
    """, ExternalLabel("hush_label_unasked", list.getInstruction(fields.returnAt)))
    val self = module.method.implementation!!.registerCount - 2
    val scratch = module.scratch
    bind.addInstructionsAtControlFlowLabel(module.labelAt, """
        invoke-static {}, $AI_LABEL_FIRST_HOOK
        move-result v$scratch
        if-eqz v$scratch, :hush_label_bound
        iget-object v$scratch, v$self, ${module.view}
        if-nez v$scratch, :hush_label_bound
        invoke-virtual { v$self, v${self + 1} }, $PIN_CLOSEUP_BASE_MODULE->setPin(${getter.definingClass})V
        invoke-virtual { v$self }, $PIN_CLOSEUP_BASE_MODULE->shouldShowForPin()Z
        move-result v$scratch
        if-eqz v$scratch, :hush_label_bound
        invoke-virtual { v$self }, $PIN_CLOSEUP_BASE_MODULE->createViewIfNecessary()V
    """, ExternalLabel("hush_label_bound", bind.getInstruction(module.labelAt)))
}

/**
 * Takes the pins Pinterest labels as made or changed with AI out of the same lists Hide ads works
 * on, through the shared list hook ([feedListHookPatch]). The label is read by JSON name at run time;
 * an AI image Pinterest hasn't labeled carries nothing to go by, and stays.
 *
 * Off when you patch unless you pick it: it changes what you see, not just what's sold to you.
 *
 * 14.40.0 draws "AI modified" from `digital_media_source_type_label` and treats any
 * `digital_media_source_type` (an enum of AI kinds) as an AI pin; its old `ai_disclosures` readers
 * have no callers left. 14.39.0 read `ai_disclosures` for 1 (AI modified) and 2 (synthetic
 * performer). The extension takes any of the three.
 *
 * Hide pins that say they're AI is a second switch on the same hook: it also takes an unlabeled pin
 * whose own title or description uses one of a few AI art phrases, or whose site only hosts AI images.
 *
 * The AI label choice (#48) rides along: the pin's getter for its label text hands it to the
 * extension, which keeps it, shortens it to "AI" or answers none. So does the label first switch
 * (#48), which has every pin list ask for the label's text and the pin page put it in on the pin's
 * first bind, where stock waits for the pin page's own request, the one that brings the likes.
 *
 * Blur AI pins instead keeps the pins those two switches take out and has each pin grid cell ask
 * first thing in its draw, touch and click ([installBlurCells]), so the cell draws blurred and a tap
 * shows the pin. A build without such a cell leaves just that switch out.
 */
@Suppress("unused")
val hideAiPinsPatch = patch(
    name = PATCH,
    description = "Removes pins that Pinterest labels as made or changed with AI from your home feed, search, " +
        "related pins and other people's boards. A second switch also takes unlabeled pins whose title or description calls " +
        "them AI art, or that come from an AI image site. Other AI images still show. A third leaves those pins in place, " +
        "blurred, until you tap one. All three start off. Turn " +
        "them on in HushPinterest settings > Feed, where you can also have a labeled pin say just \"AI\" or show no label, " +
        "and have the label show as soon as a pin opens instead of after its likes load.",
) {
    category("Feed")
    dependsOn(settingsPatch, pinterestExtensionPatch, feedListHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("hideAiPins")
        requireStatusMethod("feedAiPins")
        requireStatusMethod("aiLabel")
        requireStatusMethod("aiLabelFirst")
        requireStatusMethod("blurAiPins")
        if (feedListHoldersHooked == 0) throw PatchException("$PATCH: no list holder was hooked")
        enableCapability("feedAiPins")
        optionalTarget(PATCH, "the AI label choice") {
            installAiLabel(aiLabelGetter())
            enableCapability("aiLabel")
        }
        optionalTarget(PATCH, "the AI label with the pin") {
            installAiLabelFirst(aiLabelGetter())
            enableCapability("aiLabelFirst")
        }
        // Blur AI pins: the pin grid cell's draw, touch and click ask first, all three or none.
        optionalTarget(PATCH, "blurred pins") {
            installBlurCells(blurCells())
            enableCapability("blurAiPins")
        }
        enableStatus("hideAiPins")
    }
}
