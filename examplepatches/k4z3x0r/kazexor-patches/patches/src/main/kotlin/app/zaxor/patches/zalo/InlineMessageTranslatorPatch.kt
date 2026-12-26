/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val NATIVE_TRANSLATION = "Lapp/zaxor/extension/zalo/chat/NativeTranslation;"

// The host's result handler is the only method logging this; its class owns the translate entry.
private object NativeTranslationResultFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("Translation error: ")),
)

internal val inlineMessageTranslatorPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INLINE_MESSAGE_TRANSLATOR, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.INLINE_MESSAGE_TRANSLATOR)
        enableMessageMenuContributor("isTranslatorPatchApplied")
        hookNativeTranslate()
        brandTranslations()
        attachZaxorSettings("attachInlineTranslator")
    }
}

// R field names survive obfuscation; every screen crediting the translator reads this one.
private const val BRANDING_STRING = "str_translation_branding"

private object TranslationBrandingFingerprint : Fingerprint(
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = BRANDING_STRING)),
)

private fun brandTranslations() {
    TranslationBrandingFingerprint.matchAll(1..8).forEach { match ->
        val method = match.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val read = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == BRANDING_STRING
        }
        val load = (read until code.size).first {
            (code[it] as? ReferenceInstruction)?.reference?.toString()?.contains("->getString(I)") == true
        } + 1
        check(code[load].opcode == Opcode.MOVE_RESULT_OBJECT) { "Branding text is discarded" }
        val register = (code[load] as OneRegisterInstruction).registerA
        method.addInstructions(
            load + 1,
            """
                invoke-static/range {v$register .. v$register}, $NATIVE_TRANSLATION->brand(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$register
            """,
        )
    }
}

/** Routes the host's own Translate through the extension, resolving every name from the bytecode. */
private fun hookNativeTranslate() {
    val result = NativeTranslationResultFingerprint.matchAll(1..1).single().method
    val message = result.parameterTypes.first().toString()
    val entry = mutableClassDefBy(result.definingClass).methods.single {
        it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.map(CharSequence::toString) ==
            listOf(message, "Ljava/lang/String;", "Ljava/lang/String;", "Z")
    }
    val code = checkNotNull(entry.implementation).instructions.toList()
    // Cache read: message.holder -> holder.map -> get(lang) -> check-cast entry.
    val holder = code.filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .first { field ->
            field.definingClass == message &&
                classDefByOrNull(field.type)?.fields?.any { it.type == "Ljava/util/HashMap;" } == true
        }
    val cacheGet = code.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;"
    }
    check(cacheGet >= 0) { "Translation cache read not found" }
    val entryType = (code.drop(cacheGet).first { it.opcode == Opcode.CHECK_CAST } as ReferenceInstruction)
        .reference.toString()
    bakeStringStub(NATIVE_TRANSLATION, "bakedHolderField", holder.name)
    bakeStringStub(NATIVE_TRANSLATION, "bakedEntryClass", entryType.removeSurrounding("L", ";").replace('/', '.'))
    check(entry.implementation!!.registerCount > 5) { "No free register at the translate entry" }
    entry.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p0 .. p4}, $NATIVE_TRANSLATION->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Z)Z
            move-result v0
            if-eqz v0, :host
            return-void
        """,
        ExternalLabel("host", entry.getInstruction(0)),
    )
}
