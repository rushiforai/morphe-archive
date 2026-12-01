/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.DISABLE_EDITOR_WRAPPING
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EDITOR_LINE_WRAP = "Lapp/fakh/extension/github/EditorLineWrap;"

private const val EDIT_TEXT = "Landroid/widget/EditText;"

/** The factory of the file editor's native text field. */
private object FileEditorFieldFingerprint : Fingerprint(
    returnType = EDIT_TEXT,
    filters = listOf(string("file_editor_text_field")),
)

/** The app's check of whether one of its feature flags is on. */
private object RuntimeFeatureFlagFingerprint : Fingerprint(
    definingClass = "Lcom/github/commonandroid/featureflag/RuntimeFeatureFlag;",
    returnType = "Z",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

@Suppress("unused")
val disableEditorWrappingPatch = patch(
    name = "Disable line wrapping in the editor",
    description = "Keeps each line on one row while editing a file, and long lines scroll sideways.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch, codeOptionsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(DISABLE_EDITOR_WRAPPING)

        // Only the native text field can stop wrapping, and the app picks it over its Compose one by a feature flag.
        RuntimeFeatureFlagFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EDITOR_LINE_WRAP->forcesNativeField(Ljava/lang/Enum;)Z
                move-result v0
                if-eqz v0, :app
                return v0
                :app
                nop
            """,
        )

        FileEditorFieldFingerprint.method.apply {
            val returnAt = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val field = (instructions[returnAt] as OneRegisterInstruction).registerA
            addInstructions(
                returnAt,
                "invoke-static/range { v$field .. v$field }, $EDITOR_LINE_WRAP->apply($EDIT_TEXT)V",
            )
        }
    }
}
