package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.Collections;

public final class HexSpokenCleanupTest {
    @Test
    public void stripsEnglishFillersAndStuttersWhilePreservingIntentionalRepeats() {
        HexSpokenCleanup.CleanupResult res = HexSpokenCleanup.clean("um I I think uh we had had a plan, bye bye", "en", true, true, false, Collections.<String>emptySet());
        assertFalse(res.clearedAll); assertEquals(0, res.deletePrecedingWords);
        assertEquals("I think we had had a plan, bye bye", res.text);
    }

    @Test
    public void preservesBanglaGrammaticalReduplicationWhileCollapsingTripleStutters() {
        HexSpokenCleanup.CleanupResult res = HexSpokenCleanup.clean("উম সে ধীরে ধীরে হেঁটে আমি আমি আমি বাসায় গেলাম আহ", "bn", true, true, false, Collections.<String>emptySet());
        assertFalse(res.clearedAll); assertEquals("সে ধীরে ধীরে হেঁটে আমি বাসায় গেলাম", res.text);
    }

    @Test
    public void selfCorrectionReplacesPriorWordWithoutBreakingWhatIMeanProse() {
        assertEquals("Meet Wednesday morning", HexSpokenCleanup.clean("Meet Tuesday wait no Wednesday morning", "en", true, true, false, Collections.<String>emptySet()).text);
        assertEquals("Tell me what I mean today", HexSpokenCleanup.clean("Tell me what I mean today", "en", true, true, false, Collections.<String>emptySet()).text);
        assertEquals("আমি চট্টগ্রামে যাচ্ছি", HexSpokenCleanup.clean("আমি ঢাকায় সরি মানে চট্টগ্রামে যাচ্ছি", "bn", true, true, false, Collections.<String>emptySet()).text);
    }

    @Test
    public void voiceEditCommandsClearOrDropLastWord() {
        HexSpokenCleanup.CleanupResult cleared = HexSpokenCleanup.clean("বাতিল করো", "bn", true, true, false, Collections.<String>emptySet());
        assertTrue(cleared.clearedAll); assertEquals("", cleared.text);
        assertEquals("Send to", HexSpokenCleanup.clean("Send to Rajibul scratch that", "en", true, true, false, Collections.<String>emptySet()).text);
        assertEquals(1, HexSpokenCleanup.clean("delete last word", "en", true, true, false, Collections.<String>emptySet()).deletePrecedingWords);
    }

    @Test
    public void respectsProtectedVocabularyAndEuropeanFillers() {
        assertEquals("hola amigo", HexSpokenCleanup.clean("eh hola este amigo", "es", true, false, false, Collections.<String>emptySet()).text);
        assertEquals("um Rambler um works", HexSpokenCleanup.clean("um Rambler um works", "en", true, false, false, Collections.singleton("um")).text);
    }
}
