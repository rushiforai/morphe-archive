/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.Test;

public class KeywordFilterTest {
    @Test
    public void parsesTrimsAndDropsRepeats() {
        KeywordFilter f = KeywordFilter.parse("  Cat \n\ncat\nbig   dog\n*\n");
        assertEquals(Arrays.asList("Cat", "big dog"), f.entries());
        assertEquals("Cat\nbig dog", f.serialize());
    }

    @Test
    public void matchesWholeWordsIgnoringCase() {
        KeywordFilter f = KeywordFilter.parse("cat");
        assertTrue(f.matches("A CAT sat"));
        assertTrue(f.matches("cat."));
        assertFalse(f.matches("category"));
        assertFalse(f.matches("bobcat"));
        assertFalse(f.matches("cat_food"));
    }

    @Test
    public void matchesPhrases() {
        KeywordFilter f = KeywordFilter.parse("big dog");
        assertTrue(f.matches("That BIG DOG barked"));
        assertFalse(f.matches("big dogs"));
    }

    @Test
    public void starMatchesWordPrefix() {
        KeywordFilter f = KeywordFilter.parse("crypto*");
        assertTrue(f.matches("Cryptocurrency news"));
        assertTrue(f.matches("crypto"));
        assertFalse(f.matches("anticrypto"));
    }

    @Test
    public void slashesMeanRegex() {
        KeywordFilter f = KeywordFilter.parse("/\\bgpt-?\\d\\b/");
        assertTrue(f.matches("GPT-5 is out"));
        assertFalse(f.matches("gpt"));
    }

    @Test
    public void invalidRegexIsKeptButNeverMatches() {
        KeywordFilter f = KeywordFilter.parse("/(unclosed/");
        assertNull(KeywordFilter.compile("/(unclosed/"));
        assertFalse(f.isEmpty());
        assertFalse(f.matches("(unclosed"));
    }

    @Test
    public void unicodeWordsAndCase() {
        KeywordFilter f = KeywordFilter.parse("ärger");
        assertTrue(f.matches("Großer ÄRGER heute"));
        assertFalse(f.matches("verärgert"));
    }

    @Test
    public void symbolEntriesMatchWithoutBoundaryOnTheSymbolSide() {
        KeywordFilter f = KeywordFilter.parse("c++");
        assertTrue(f.matches("Learning C++ today"));
        assertFalse(f.matches("abc++"));
    }

    @Test
    public void matchesTitleOrSelfText() {
        KeywordFilter f = KeywordFilter.parse("spoiler");
        assertTrue(f.matches("Episode 5", "Big spoiler inside"));
        assertFalse(f.matches("Episode 5", null));
    }

    @Test
    public void withAndWithout() {
        KeywordFilter f = KeywordFilter.parse("cat");
        assertSame(f, f.with("CAT"));
        KeywordFilter g = f.with("dog");
        assertEquals(Arrays.asList("cat", "dog"), g.entries());
        assertEquals(Collections.singletonList("dog"), g.without("Cat").entries());
        assertSame(g, g.with("  "));
    }

    @Test
    public void morpheRegexLines() {
        List<Pattern> p = KeywordFilter.compileRegexLines(" foo \n\nfoo\n(bad\nba[rz]");
        assertEquals(2, p.size());
        assertTrue(KeywordFilter.matchesAny(p, "FOOD"));
        assertTrue(KeywordFilter.matchesAny(p, "a baz"));
        assertFalse(KeywordFilter.matchesAny(p, "nothing"));
        assertTrue(KeywordFilter.compileRegexLines(null).isEmpty());
    }

    @Test
    public void appliesEverywhereExceptUserProfiles() {
        assertTrue(KeywordFilter.appliesToPath("/r/all"));
        assertTrue(KeywordFilter.appliesToPath("/r/pics"));
        assertTrue(KeywordFilter.appliesToPath("/user/x/m/feed"));
        assertFalse(KeywordFilter.appliesToPath("/user/x/submitted"));
        assertFalse(KeywordFilter.appliesToPath("/u/x"));
    }
}
