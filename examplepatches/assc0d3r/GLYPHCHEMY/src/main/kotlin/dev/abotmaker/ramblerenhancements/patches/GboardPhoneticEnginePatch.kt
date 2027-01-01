/*
 * Generalized Rambler Phonetic & Multilingual Engine patch for Gboard.
 *
 * Post-processes committed dictation text for English, Hindi/Devanagari and Hinglish:
 * Unicode NFC normalization, optional Hinglish (Romanized Hindi) to Devanagari
 * transliteration, optional Devanagari to Hinglish romanization, and optional Devanagari
 * digit conversion. Sensitive/password/incognito fields are bypassed fail-closed.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val ramblerPhoneticEnginePatch = bytecodePatch(
    name = "Rambler Phonetic & Multilingual Engine",
    description = "Deterministic post-ASR phonetic and multilingual engine for English, " +
        "Hindi/Devanagari and Hinglish voice typing. Normalizes Devanagari and mixed-script " +
        "text (Unicode NFC), optionally transliterates Romanized Hinglish words into Devanagari " +
        "(keeping common English words in Latin script), optionally romanizes Devanagari into " +
        "Hinglish, and optionally converts digits to Devanagari numerals for Devanagari text. " +
        "Preserves URLs, emails, #hashtags and @handles and bypasses sensitive fields. Controls " +
        "live in Rambler Enhancements > Rambler output script.",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerPhoneticEngineResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.PHONETIC_ENGINE)
    }
}
