package com.leverageinventions.gboardtweaks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
private const val APP_BAR_LAYOUT = "Lcom/google/android/material/appbar/AppBarLayout;"
private const val FAVEMOJI_HELPER_CLASS = "Lcom/leverageinventions/gboardtweaks/extension/FavemojiHelper;"
private const val CUSTOM_SETTINGS_HELPER_CLASS =
    "Lcom/leverageinventions/gboardtweaks/extension/CustomSettingsHelper;"

private val favemojiStartInputViewFingerprint = Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

@Suppress("unused")
val favemojiPatch = patch(
    name = "Favemoji",
    description = "Pins your favorite emojis in Gboard's Recent Emojis tab in exact order, renames Recent Emoji to Favorite Emoji when active, and optionally keeps Emoji Kitchen collapsed at the top.",
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = GBOARD_PACKAGE))
    dependsOn(customSettingsPatch)
    extendWith("extensions/gboard-tweaks.mpe")

    execute {
        // 1. Sync favorites on Gboard startup and re-collapse Emoji Kitchen when reopening input.
        runCatching {
            favemojiStartInputViewFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, $FAVEMOJI_HELPER_CLASS->onStartInputView(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }

        // 2. Hook Emoji Kitchen AppBarLayout attach to collapse it and rename Recent Emoji dynamically.
        runCatching { mutableClassDefBy(APP_BAR_LAYOUT) }
            .getOrNull()
            ?.methods
            ?.firstOrNull { method ->
                method.name == "onAttachedToWindow" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V"
            }?.let { attachMethod ->
                val impl = attachMethod.implementation ?: return@let
                val invokeOp = if (impl.registerCount >= 16) {
                    "invoke-static/range {p0 .. p0}"
                } else {
                    "invoke-static {p0}"
                }
                impl.instructions
                    .withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                    .reversed()
                    .forEach { returnIndex ->
                        attachMethod.addInstructions(
                            returnIndex,
                            """
                                $invokeOp, $FAVEMOJI_HELPER_CLASS->onAppBarAttached(Landroid/view/ViewGroup;)V
                            """.trimIndent(),
                        )
                    }
            }
    }

    finalize {
        // Mark FavemojiPatch as installed so Tweaks displays the Favemoji Settings section.
        runCatching { mutableClassDefBy(CUSTOM_SETTINGS_HELPER_CLASS) }
            .getOrNull()
            ?.methods
            ?.firstOrNull { method ->
                method.name == "isFavemojiInstalled" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "Z"
            }?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
    }
}
