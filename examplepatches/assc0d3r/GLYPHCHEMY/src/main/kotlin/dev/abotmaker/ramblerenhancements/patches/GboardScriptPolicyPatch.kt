/*
 * Generalized Rambler Script Policy patch for Gboard.
 *
 * Selects the language-requirements script rule for Gboard Rambler / Jetson Lite cleanup
 * prompts from the enabled languages and the user's Script Policy mode (Auto, Native Indic,
 * Hinglish, English/Latin or Off). Supports English, Hindi/Devanagari and Hinglish output.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val ramblerScriptPolicyPatch = bytecodePatch(
    name = "Rambler Script Policy",
    description = "Controls the script rule used by Gboard Rambler / Jetson Lite cleanup prompts " +
        "for English, Hindi/Devanagari and Hinglish. Auto mode preserves native Indic scripts " +
        "(Devanagari for Hindi) when a native Indic language is enabled, keeps Romanized Hinglish " +
        "when only a Latin-script Indic variant (such as hi-Latn) is enabled, and drops the " +
        "Hinglish override when no Indic language is enabled. Additional modes force native Indic " +
        "script preservation, Romanized Hinglish, or strict English/Latin output. Controls live in " +
        "Rambler Enhancements > Rambler output script.",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerScriptPolicyResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.SCRIPT_POLICY)
    }
}
