package app.x70ny0.patches.noticiasaominuto

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.noOp

// n5/i and its method b are obfuscated, pinned to 2.0.7.
private const val CMP = "Ln5/i;"
private const val CONTEXT_WRAPPER = "Landroid/content/ContextWrapper;"

// The consent prompt is the InMobi Choice CMP. Its singleton n5/i has a static method
// b(contextWrapper, boolean) that builds the intent for
// com.inmobi.cmp.presentation.components.CmpActivity and calls startActivity, which puts the
// TCF consent dialog on screen on first launch. No-opping it means the dialog is never shown.
// With ads and analytics already removed there is nothing to consent to, and the app keeps the
// denied consent defaults it already declares in the manifest.
@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Stops the InMobi Choice consent dialog from being shown on first launch, so " +
        "no consent prompt appears. The app keeps its denied consent defaults.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTICIASAOMINUTO)

    execute {
        noOp(CMP, "b", CONTEXT_WRAPPER, "Z")
    }
}
