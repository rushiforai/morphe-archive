package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLM;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Tests candidate ranking, learned pick priority, NFC deduplication, English chip, and toggles. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerAvroSuggesterTest {
    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        RamblerRidmikSettings.resetForTesting();
        RamblerRidmikSettings.clearLearnedPicks(ctx);
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerBanglaLM.loadBlockingForTesting();
    }

    @After
    public void tearDown() {
        RamblerRidmikSettings.resetForTesting();
    }

    @Test
    public void toNfcNormalizesPrecomposedBengaliNuktaLetters() {
        assertEquals("ব\u09A1\u09BC", RamblerAvroSuggester.toNfc("ব\u09DC"));
        assertEquals("\u09A2\u09BC", RamblerAvroSuggester.toNfc("\u09DD"));
        assertEquals("মে\u09AF\u09BCে", RamblerAvroSuggester.toNfc("মে\u09DFে"));
        assertSame("আমি", RamblerAvroSuggester.toNfc("আমি"));
    }

    @Test
    public void exactAvroAndNoNfcDuplicatesAppearInSuggestions() {
        List<RamblerAvroSuggester.SuggestionItem> boRo =
                RamblerAvroSuggester.suggest(ctx, "boRo", null, RamblerRidmikSettings.Config.defaults());
        assertFalse(boRo.isEmpty());
        Set<String> seen = new HashSet<>();
        for (RamblerAvroSuggester.SuggestionItem item : boRo) {
            assertTrue("Duplicate candidate after NFC: " + item.text, seen.add(RamblerAvroSuggester.toNfc(item.text)));
        }
        assertTrue(boRo.stream().anyMatch(it -> it.isExactAvro && "ব\u09A1\u09BC".equals(it.text)));
    }

    @Test
    public void learnedPickPromotesToTopAndSmartSuggestionsToggleWorks() {
        RamblerRidmikSettings.recordLearnedPick(ctx, "ami", "আমিই");
        List<RamblerAvroSuggester.SuggestionItem> withSmart =
                RamblerAvroSuggester.suggest(ctx, "ami", null, RamblerRidmikSettings.Config.defaults());
        assertEquals("আমিই", withSmart.get(0).text);
        assertTrue(withSmart.stream().anyMatch(it -> it.isRawEnglish && "ami".equals(it.text)));

        RamblerRidmikSettings.Config rawOnly = new RamblerRidmikSettings.Config(
                true, false, false, true, true, true, false, true, true, false);
        List<RamblerAvroSuggester.SuggestionItem> disabled = RamblerAvroSuggester.suggest(ctx, "ami", null, rawOnly);
        assertEquals(1, disabled.size());
        assertEquals("আমি", disabled.get(0).text);
        assertTrue(disabled.get(0).isExactAvro);
    }

    @Test
    public void englishChipAppearsWhenEnabledAndOmittedWhenDisabled() {
        RamblerRidmikSettings.Config noEn = new RamblerRidmikSettings.Config(
                true, true, false, true, true, true, false, true, true, false);
        List<RamblerAvroSuggester.SuggestionItem> list = RamblerAvroSuggester.suggest(ctx, "update", null, noEn);
        assertTrue(list.stream().noneMatch(it -> it.isRawEnglish));

        List<RamblerAvroSuggester.SuggestionItem> withEn =
                RamblerAvroSuggester.suggest(ctx, "update", null, RamblerRidmikSettings.Config.defaults());
        assertTrue(withEn.stream().anyMatch(it -> it.isRawEnglish && "update".equals(it.text)));
    }

    @Test
    public void suggestFixedKeepsComposingTextFirst() {
        List<RamblerAvroSuggester.SuggestionItem> items = RamblerAvroSuggester.suggestFixed("বা\u09DF", null, 5);
        assertFalse(items.isEmpty());
        assertEquals("বা\u09AF\u09BC", items.get(0).text);
        assertTrue(items.get(0).isExactAvro);

        List<RamblerAvroSuggester.SuggestionItem> oneChar = RamblerAvroSuggester.suggestFixed("ক", null, 5);
        assertTrue("Expected multi-word completions for 1-char fixed input, got " + oneChar.size(), oneChar.size() >= 3);
        assertEquals("ক", oneChar.get(0).text);
    }

    @Test
    public void oneCharAvroInputsReturnRichBanglaPrefixSuggestions() {
        RamblerRidmikSettings.Config cfg = RamblerRidmikSettings.Config.defaults();
        for (String key : new String[]{"e", "a", "b", "k"}) {
            List<RamblerAvroSuggester.SuggestionItem> items = RamblerAvroSuggester.suggest(ctx, key, null, cfg);
            long bnCount = items.stream().filter(it -> !it.isRawEnglish).count();
            assertTrue("Expected >= 4 Bangla suggestions for '" + key + "', got " + bnCount, bnCount >= 4);
            assertTrue("Expected raw English chip for '" + key + "'",
                    items.stream().anyMatch(it -> it.isRawEnglish && key.equals(it.text)));
        }
    }

    @Test
    public void commonBanglishMidWordPrefixesAndExplicitShiftRankProperly() {
        RamblerRidmikSettings.Config cfg = RamblerRidmikSettings.Config.defaults();
        List<RamblerAvroSuggester.SuggestionItem> ban = RamblerAvroSuggester.suggest(ctx, "ban", null, cfg);
        assertTrue("Expected বাংলা or বাংলাদেশ for 'ban'",
                ban.stream().anyMatch(it -> "বাংলা".equals(it.text) || "বাংলাদেশ".equals(it.text)));

        List<RamblerAvroSuggester.SuggestionItem> shom = RamblerAvroSuggester.suggest(ctx, "shom", null, cfg);
        assertTrue("Expected সময় or সমস্যা for 'shom'",
                shom.stream().anyMatch(it -> "সময়".equals(it.text) || "সমস্যা".equals(it.text)));

        List<RamblerAvroSuggester.SuggestionItem> bhalo = RamblerAvroSuggester.suggest(ctx, "bhalo", null, cfg);
        assertEquals("Expected ভালো first for 'bhalo'", "ভালো", bhalo.get(0).text);

        List<RamblerAvroSuggester.SuggestionItem> somossa = RamblerAvroSuggester.suggest(ctx, "somossa", null, cfg);
        assertTrue("Expected সমস্যা in suggestions for 'somossa'",
                somossa.stream().anyMatch(it -> "সমস্যা".equals(it.text)));

        List<RamblerAvroSuggester.SuggestionItem> taka = RamblerAvroSuggester.suggest(ctx, "taka", null, cfg);
        assertTrue("Expected টাকা in suggestions for 'taka'", taka.stream().anyMatch(it -> "টাকা".equals(it.text)));
        assertTrue("Expected তাকা in suggestions for 'taka'", taka.stream().anyMatch(it -> "তাকা".equals(it.text)));

        List<RamblerAvroSuggester.SuggestionItem> shiftTaka = RamblerAvroSuggester.suggest(ctx, "Taka", null, cfg);
        assertEquals("Explicit Shift 'Taka' must keep টাকা #1", "টাকা", shiftTaka.get(0).text);
    }

    @Test
    public void suggestNextWordsReturnsContextualBengaliWords() {
        List<RamblerAvroSuggester.SuggestionItem> next = RamblerAvroSuggester.suggestNextWords(ctx, null, "আমি", 6);
        assertTrue("Expected >= 3 next-word predictions after আমি, got " + next.size(), next.size() >= 3);
        assertTrue(next.stream().noneMatch(it -> it.isRawEnglish));
    }
}
