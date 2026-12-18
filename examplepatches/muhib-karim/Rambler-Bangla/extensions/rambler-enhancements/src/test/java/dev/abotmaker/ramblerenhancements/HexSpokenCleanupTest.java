package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Set;

/** Unit tests for {@link HexSpokenCleanup}: EN/ES/DE/NO/BN fillers, Bangla reduplication, stutters & voice edits. */
public final class HexSpokenCleanupTest {
    @Test
    public void stripsEnglishFillersAndStuttersWhilePreservingIntentionalRepeats() {
        HexSpokenCleanup.CleanupResult res = HexSpokenCleanup.clean(
                "um I I think uh we had had a plan, bye bye", "en", true, true, false, Set.of());
        assertFalse(res.clearedAll);
        assertEquals(0, res.deletePrecedingWords);
        assertEquals("I think we had had a plan, bye bye", res.text);
    }

    @Test
    public void preservesBanglaGrammaticalReduplicationWhileCollapsingTripleStutters() {
        HexSpokenCleanup.CleanupResult res = HexSpokenCleanup.clean(
                "উম সে ধীরে ধীরে হেঁটে আমি আমি আমি বাসায় গেলাম আহ",
                "bn", true, true, false, Set.of());
        assertFalse(res.clearedAll);
        assertEquals("সে ধীরে ধীরে হেঁটে আমি বাসায় গেলাম", res.text);
    }

    @Test
    public void selfCorrectionReplacesPriorWordWithoutBreakingWhatIMeanProse() {
        HexSpokenCleanup.CleanupResult fixed = HexSpokenCleanup.clean(
                "Meet Tuesday wait no Wednesday morning", "en", true, true, false, Set.of());
        assertEquals("Meet Wednesday morning", fixed.text);

        HexSpokenCleanup.CleanupResult preserved = HexSpokenCleanup.clean(
                "Tell me what I mean today", "en", true, true, false, Set.of());
        assertEquals("Tell me what I mean today", preserved.text);

        HexSpokenCleanup.CleanupResult bnFixed = HexSpokenCleanup.clean(
                "আমি ঢাকায় সরি মানে চট্টগ্রামে যাচ্ছি", "bn", true, true, false, Set.of());
        assertEquals("আমি চট্টগ্রামে যাচ্ছি", bnFixed.text);
    }

    @Test
    public void voiceEditCommandsClearOrDropLastWord() {
        HexSpokenCleanup.CleanupResult cleared = HexSpokenCleanup.clean(
                "বাতিল করো", "bn", true, true, false, Set.of());
        assertTrue(cleared.clearedAll);
        assertEquals("", cleared.text);

        HexSpokenCleanup.CleanupResult scratchInline = HexSpokenCleanup.clean(
                "Send to Rajibul scratch that", "en", true, true, false, Set.of());
        assertEquals("Send to", scratchInline.text);

        HexSpokenCleanup.CleanupResult scratchSolo = HexSpokenCleanup.clean(
                "delete last word", "en", true, true, false, Set.of());
        assertEquals(1, scratchSolo.deletePrecedingWords);
    }

    @Test
    public void respectsProtectedVocabularyAndEuropeanFillers() {
        HexSpokenCleanup.CleanupResult es = HexSpokenCleanup.clean(
                "eh hola este amigo", "es", true, false, false, Set.of());
        assertEquals("hola amigo", es.text);

        HexSpokenCleanup.CleanupResult protectedFiller = HexSpokenCleanup.clean(
                "um Rambler um works", "en", true, false, false, Set.of("um"));
        assertEquals("um Rambler um works", protectedFiller.text);
    }
}
