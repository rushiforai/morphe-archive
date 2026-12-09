package com.custom.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
private const val FAVEMOJI_HELPER_CLASS = "Lcom/custom/gboard/extension/FavemojiHelper;"

private val favemojiStartInputViewFingerprint = Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

@Suppress("unused")
val favemojiPatch = bytecodePatch(
    name = "Favemoji",
    description = "Pins your favorite emojis in Gboard's Recent Emojis tab in exact order, configured via Tweaks -> Favemoji Settings.",
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = GBOARD_PACKAGE))
    extendWith("extensions/gboard-custom-actions.mpe")

    execute {
        // Ensure favorites and SQLite write-freeze triggers are synced once on Gboard startup.
        runCatching {
            favemojiStartInputViewFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, $FAVEMOJI_HELPER_CLASS->ensureSyncedOnStartup(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }
    }
}
