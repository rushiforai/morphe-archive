/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe/commit/e1fb74c7
 */
package app.morphe.patches.pinedrama.misc.commentsort

import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.util.indexOfLiteralCallResult

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/pinedrama/commentsort/CommentSortControls;"

@Suppress("unused")
val commentSortControlsPatch = bytecodePatch(
    name = "Comment sort controls",
    description = "Shows PineDrama's full comment sort menu on every video, with hot, newest, " +
        "media and creator options, even when your account only got a cut-down version. Starts " +
        "off. Turn it on in HushPine settings > Comments.",
) {
    category("Comments")
    dependsOn(settingsPatch, sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableCommentSortControls()V",
        )

        // The style the rollout hands out decides whether the full sheet or the cut-down row is
        // built, so the value is read on its way out of the settings lookup, in every method that
        // looks it up (48.0.3 had a lazy read and an eager one, 48.0.4 only the lazy). The
        // extension call does not throw; the insert sits inside the lookup's own try or monitor
        // block either way.
        val styleReads = CommentSortOptionStyleFingerprint.matchAll().map { it.method }
        if (styleReads.isEmpty()) {
            throw PatchException("Comment sort controls: PineDrama's $COMMENT_SORT_STYLE_KEY read is not where it was.")
        }
        styleReads.forEach { style ->
            val styleInstructions = style.implementation!!.instructions.toList()
            val stringIndex = styleInstructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    it.getReference<StringReference>()?.string == COMMENT_SORT_STYLE_KEY
            }
            check(stringIndex >= 0) {
                "$COMMENT_SORT_STYLE_KEY is not in the method the fingerprint matched"
            }
            // The answer of the call the key is handed to, followed through the key's register
            // rather than the first move-result after the string, which any call in between
            // would own.
            val resultIndex = style.indexOfLiteralCallResult(stringIndex)
            val styleRegister = (styleInstructions[resultIndex] as OneRegisterInstruction).registerA
            style.addInstructions(
                resultIndex + 1,
                """
                    invoke-static/range {v$styleRegister .. v$styleRegister}, $EXTENSION_CLASS_DESCRIPTOR->forceOptionStyle(I)I
                    move-result v$styleRegister
                """,
            )
        }

        // A post also has to pass an eligibility check of its own, so the style alone is not
        // enough. Answering true early leaves the original body in place for the switch-off case.
        resolveCommentSortEligibility().apply {
            // v0 is written and then, with the switch off, the original body runs on. It has to
            // be a local: on a frame with none, v0 is the first parameter the body still reads.
            requireLocals("Comment sort controls", 1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->shouldForceSortEligibility()Z
                    move-result v0
                    if-eqz v0, :morphe_stock_comment_sort_eligibility
                    return v0
                """,
                ExternalLabel("morphe_stock_comment_sort_eligibility", getInstruction(0)),
            )
        }
    }
}
