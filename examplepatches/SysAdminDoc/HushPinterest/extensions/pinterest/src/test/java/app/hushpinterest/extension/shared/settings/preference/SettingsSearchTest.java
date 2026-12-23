/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The settings search's matching, over rows given as (title, summary, key) and their extra words. */
public class SettingsSearchTest {
    private static final List<SettingsSearch.Entry> ROWS = Arrays.asList(
            new SettingsSearch.Entry("hide_ads", "Hide ads", "Removes promoted pins from your home feed.", "Feed"),
            new SettingsSearch.Entry("strip", "Strip link tracking", "Removes tracking tags from copied links.", "Privacy"),
            new SettingsSearch.Entry("header", "Hide header buttons", "Hides the icon buttons at the end of the top bar.",
                    "Interface", "Toolbar icons"),
            new SettingsSearch.Entry("cafe", "Café mode", null, "Interface"),
            new SettingsSearch.Entry("bare", "Bare row", null));

    @Test
    public void everyWordHasToMatchInAnyOrderAndAnyText() {
        assertEquals(keys("strip"), keys(SettingsSearch.filter(ROWS, "tracking strip")));
        // One word in the title, one in the summary, one in the section's name.
        assertEquals(keys("hide_ads"), keys(SettingsSearch.filter(ROWS, "feed promoted ads")));
        assertEquals(keys("hide_ads", "strip"), keys(SettingsSearch.filter(ROWS, "removes")));
        assertEquals(keys(), keys(SettingsSearch.filter(ROWS, "tracking ads")));
    }

    @Test
    public void accentsCaseAndSpacesDoNotMatter() {
        assertEquals(keys("cafe"), keys(SettingsSearch.filter(ROWS, "  CAFE   Mode ")));
        assertEquals(keys("cafe"), keys(SettingsSearch.filter(ROWS, "café")));
        assertEquals("cafe", SettingsSearch.normalized("CAFÉ"));
        assertEquals(Arrays.asList("icons", "toolbar"), SettingsSearch.terms("  ÍCONS \t toolbar "));
    }

    /** Ukrainian writes an apostrophe inside words, and keyboards type three different ones for it. */
    @Test
    public void everyApostropheIsTheSameOne() {
        String curly = "im" + (char) 0x2019 + "ja";
        for (char typed : new char[]{'\'', (char) 0x2019, (char) 0x02BC}) {
            assertTrue(SettingsSearch.matches("im" + typed + "ja", curly));
            assertTrue(SettingsSearch.matches("don" + typed + "t", "Don't autoplay pin videos"));
        }
        assertFalse(SettingsSearch.matches("im'ja", "imja"));
    }

    /** The Polish l with a stroke isn't an l with an accent to Unicode, so it's folded on its own. */
    @Test
    public void thePolishLWithAStrokeIsFoundByAPlainL() {
        String withStroke = "Za" + (char) 0x0142 + "ataj";
        assertTrue(SettingsSearch.matches("zalataj", withStroke));
        assertTrue(SettingsSearch.matches("ZA" + (char) 0x0141 + "ATAJ", withStroke));
        assertTrue(SettingsSearch.matches(withStroke, "zalataj"));
    }

    @Test
    public void extraWordsFindARowButTheKeyDoesNot() {
        assertEquals(keys("header"), keys(SettingsSearch.filter(ROWS, "toolbar")));
        assertEquals(keys(), keys(SettingsSearch.filter(ROWS, "hide_ads")));
    }

    @Test
    public void textARowDoesNotHaveAddsNothing() {
        // A row with no summary used to carry the word "null" into the search text.
        assertEquals(keys(), keys(SettingsSearch.filter(ROWS, "null")));
        assertTrue(SettingsSearch.matches("bare", "Bare row", null));
        assertFalse(SettingsSearch.matches("null", (CharSequence) null));
    }

    /** One screen's texts are kept between searches: the next word gets its own answer all the same. */
    @Test
    public void textsKeptBetweenSearchesAnswerEachOneAfresh() {
        SettingsSearch.Texts texts = new SettingsSearch.Texts();
        for (String query : new String[]{"cafe", "", "row", "cafe row", "tea", "null", "cafe"}) {
            assertEquals(query, SettingsSearch.matches(query, "Caf" + (char) 0x00E9, null, "A row"),
                    texts.match(SettingsSearch.terms(query), "Caf" + (char) 0x00E9, null, "A row"));
        }
    }

    @Test
    public void aBlankQueryKeepsEveryRow() {
        assertEquals(ROWS.size(), SettingsSearch.filter(ROWS, "   ").size());
        assertEquals(ROWS.size(), SettingsSearch.filter(ROWS, null).size());
        assertEquals(Collections.emptyList(), SettingsSearch.terms(""));
        assertTrue(SettingsSearch.matches("", "anything"));
    }

    private static List<String> keys(String... keys) {
        return Arrays.asList(keys);
    }

    private static List<String> keys(List<SettingsSearch.Entry> entries) {
        List<String> keys = new ArrayList<>();
        for (SettingsSearch.Entry entry : entries) keys.add(entry.key);
        return keys;
    }
}
