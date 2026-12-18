package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** Unit tests for {@link HexSpokenText}: 5 styles, BN/EN punctuation, numbers, smart lists & French spacing. */
public final class HexSpokenTextTest {
    private static HexOfflineSettings.Snapshot withStyle(String style, String lang, boolean frenchSpacing) {
        return new HexOfflineSettings.Snapshot(
                style, lang, List.of("bn", "en"), HexOfflineSettings.ENGINE_AUTO,
                true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, frenchSpacing, "",
                true, 400, 2500, false, true, true);
    }

    @Test
    public void formatsAllFiveHexStylesAndSignatureCleanly() {
        String raw = "um i gonna meet ah first step buy milk, second step send report";
        String casual = HexSpokenText.format("um i want tea period",
                withStyle(HexOfflineSettings.STYLE_CASUAL, "en", false), null, null, false).text;
        assertEquals("I want tea", casual);

        String formal = HexSpokenText.format("i gonna check তোমার রিপোর্ট",
                withStyle(HexOfflineSettings.STYLE_FORMAL, "bn", false), null, null, false).text;
        assertEquals("I going to check আপনার রিপোর্ট।", formal);

        String verbatim = HexSpokenText.format("um   hello   world",
                withStyle(HexOfflineSettings.STYLE_VERBATIM, "en", false), null, null, false).text;
        assertEquals("um hello world", verbatim);

        HexOfflineSettings.Snapshot sigCfg = new HexOfflineSettings.Snapshot(
                HexOfflineSettings.STYLE_POLISHED, "en", List.of("en"), HexOfflineSettings.ENGINE_AUTO,
                true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, false, "- Sent offline",
                true, 400, 2500, false, true, true);
        String withSig = HexSpokenText.format("um hello world", sigCfg, null, null, false).text;
        assertEquals("Hello world.\n- Sent offline", withSig);
    }

    @Test
    public void handlesBanglaDariAndPeriodSeparatelyPlusNumbers() {
        String bn = HexSpokenText.format("আমি বাড়ি যাচ্ছি দাড়ি",
                withStyle(HexOfflineSettings.STYLE_POLISHED, "bn", false), null, null, false).text;
        assertEquals("আমি বাড়ি যাচ্ছি।", bn);

        String num = HexSpokenText.format("Price is twenty five",
                withStyle(HexOfflineSettings.STYLE_POLISHED, "en", false), null, null, true).text;
        assertEquals("Price is ২৫.", num);
    }

    @Test
    public void smartListsNeverCorruptNormalNumberProse() {
        String prose = HexSpokenText.format("I have two cats and three dogs period",
                withStyle(HexOfflineSettings.STYLE_POLISHED, "en", false), null, null, false).text;
        assertFalse(prose.contains("1."));
        assertEquals("I have 2 cats and 3 dogs.", prose);

        String list = HexSpokenText.format("Todo number one buy milk number two call office",
                withStyle(HexOfflineSettings.STYLE_POLISHED, "en", false), null, null, false).text;
        assertEquals("Todo\n1. Buy milk\n2. Call office.", list);
    }

    @Test
    public void preservesFrenchSpacingAfterSpaceBeforePunctClean() {
        String fr = HexSpokenText.format("Bonjour question mark",
                withStyle(HexOfflineSettings.STYLE_POLISHED, "fr", true), null, null, false).text;
        assertEquals("Bonjour ?", fr);
    }

    @Test
    public void appliesCustomReplacementsVocabCasingAndLearnedFixes() {
        HexVocabularyStore.VocabSnapshot vocab = new HexVocabularyStore.VocabSnapshot(
                List.of("OpenAI", "MorpheCLI"),
                List.of(new HexVocabularyStore.WordReplacement("rambler plus", "Rambler+")));
        List<HexLearnedFixesStore.FixRule> fixes = List.of(
                new HexLearnedFixesStore.FixRule("id1", "shobdo", "Shobdo", 2, 0, true, true, 100L));
        String out = HexSpokenText.format("Using rambler plus and shobdo with openai",
                withStyle(HexOfflineSettings.STYLE_POLISHED, "en", false), vocab, fixes, false).text;
        assertTrue(out.contains("Rambler+"));
        assertTrue(out.contains("Shobdo"));
        assertTrue(out.contains("OpenAI"));
    }
}
