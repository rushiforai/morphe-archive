/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.one
import app.morphe.patches.pinterest.ui.optionalTarget
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Hide AI-labeled pins"

/** The pin's JSON name for the text of its AI label, such as "AI modified" (#48). */
private const val AI_LABEL = "digital_media_source_type_label"

internal const val AI_LABEL_HOOK = "$EXTENSION_PACKAGE/ads/AiPins;->label(Ljava/lang/String;)Ljava/lang/String;"

/**
 * The pin model's getter for [AI_LABEL]: every reader of the JSON name sits in the model or one of
 * its inner classes, the model holds the one String field with that name, and the getter is the
 * instance method taking nothing that reads it. Pinterest's own writer reads the field through a
 * separate accessor, so the hook changes what's shown and never what's saved. Throws when any
 * part isn't there in that shape.
 */
private fun BytecodePatchContext.aiLabelGetter(): Method {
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
private fun BytecodePatchContext.installAiLabel(getter: Method) {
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
 * extension, which keeps it, shortens it to "AI" or answers none.
 */
@Suppress("unused")
val hideAiPinsPatch = bytecodePatch(
    name = PATCH,
    description = "Removes pins that Pinterest labels as made or changed with AI from your home feed, search, " +
        "related pins and other people's boards. A second switch also takes unlabeled pins whose title or description calls " +
        "them AI art, or that come from an AI image site. Other AI images still show. Both start off. Turn " +
        "them on in HushPinterest settings > Feed, where you can also have a labeled pin say just \"AI\" or show no label.",
) {
    category("Feed")
    dependsOn(settingsPatch, pinterestExtensionPatch, feedListHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("hideAiPins")
        requireStatusMethod("feedAiPins")
        requireStatusMethod("aiLabel")
        if (feedListHoldersHooked == 0) throw PatchException("$PATCH: no list holder was hooked")
        enableCapability("feedAiPins")
        optionalTarget(PATCH, "the AI label choice") {
            installAiLabel(aiLabelGetter())
            enableCapability("aiLabel")
        }
        enableStatus("hideAiPins")
    }
}
