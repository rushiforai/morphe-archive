/*
 * Copyright (C) 2026 Proteus Patches
 *
 * GPL-3.0-only. See LICENSE for details.
 */

package app.template.patches.instagram.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.INSTAGRAM_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/template/extension/extension/InstagramReelsFlirtyComments;"

private const val COMPOSER_CLASS_DESCRIPTOR =
    "Lcom/instagram/ui/widget/textview/ComposerAutoCompleteTextView;"

private object ComposerAutoCompleteTextViewInitFingerprint : Fingerprint(
    definingClass = COMPOSER_CLASS_DESCRIPTOR,
    name = "<init>",
    returnType = "V",
)

@Suppress("unused")
val instagramReelsFlirtyCommentsPatch = bytecodePatch(
    name = "Reels flirty comment picker",
    description = "Adds a quick-picker button in the Reels comment section with multiple " +
        "flirty comment options tailored to the current reel.",
    default = false,
) {
    compatibleWith(INSTAGRAM_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(instagramSettingsPatch)

    execute {
        val composerClass = mutableClassDefByOrNull(COMPOSER_CLASS_DESCRIPTOR)
            ?: ComposerAutoCompleteTextViewInitFingerprint.classDef

        val constructors = composerClass.methods.filter { it.name == "<init>" }
        if (constructors.isEmpty()) {
            throw PatchException("Expected at least one constructor on $COMPOSER_CLASS_DESCRIPTOR")
        }

        var hookedAny = false
        for (constructor in constructors) {
            val returnIndices = constructor.instructions
                .withIndex()
                .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_VOID }
                .map { (index, _) -> index }
                .asReversed()

            for (returnIndex in returnIndices) {
                constructor.addInstruction(
                    returnIndex,
                    "invoke-static/range {p0 .. p0}, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->attachToComposer(Landroid/widget/EditText;)V",
                )
                hookedAny = true
            }
        }

        if (!hookedAny) {
            throw PatchException("Expected a return-void instruction in $COMPOSER_CLASS_DESCRIPTOR.<init>")
        }
    }
}
