/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.TimeZone;

import app.hushtelegram.extension.telegram.misc.SearchQuery.Fault;
import app.hushtelegram.extension.telegram.misc.SearchQuery.Kind;

/** What a search bar's text means: its operators, what the server is asked for and what the phone picks. */
public class SearchQueryTest {
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");
    /** The first seconds of 2026-01-31 and 2026-02-28 in Greenwich. */
    private static final int JANUARY_31 = 1769817600;
    private static final int FEBRUARY_28 = 1772236800;

    private static SearchQuery words(String typed) {
        return SearchQuery.parse(typed, false, false, UTC);
    }

    private static SearchQuery regex(String typed) {
        return SearchQuery.parse(typed, true, false, UTC);
    }

    private static SearchQuery.Facts text(String text) {
        SearchQuery.Facts facts = new SearchQuery.Facts();
        facts.text = text;
        facts.date = JANUARY_31;
        return facts;
    }

    private static SearchQuery.Facts file(String name, Kind... kinds) {
        SearchQuery.Facts facts = text("");
        facts.file = name;
        facts.kinds.addAll(Arrays.asList(kinds));
        return facts;
    }

    private static boolean finds(SearchQuery query, SearchQuery.Facts message) {
        return query.matches(message, false, true);
    }

    @Test public void plainWordsAreLeftToTelegram() {
        for (String typed : new String[]{"", "  ", "holiday photos", "10:30", "https://example.org/a", "from:", "type:sofa", "after:soon",
                "after:2026-02-30", "before:26-01-31", "ext:", "note: buy milk", "-", "--", "-5"}) {
            assertFalse(typed, words(typed).active());
        }
        assertEquals("a value this can't read stays in the text", "type:sofa after:soon", words("type:sofa after:soon").serverText());
        assertEquals("a minus on its own is a search for it", "-5", words("-5").serverText());
    }

    @Test public void eachOperatorIsReadAndLeavesTheText() {
        SearchQuery query = words("From:@Anna type:photo TYPE:link ext:.PDF after:2026-01-31 before:2026-02-28 trip -work \"red car\" -\"to do\"");
        assertEquals("Anna", query.from);
        assertTrue(query.username);
        assertEquals(EnumSet.of(Kind.PHOTO, Kind.LINK), query.kinds);
        assertEquals("pdf", query.ext);
        assertEquals(JANUARY_31, query.after);
        assertEquals(FEBRUARY_28, query.before);
        assertEquals(Collections.singletonList("trip"), query.words);
        assertEquals(Collections.singletonList("red car"), query.phrases);
        assertEquals(Arrays.asList("work", "to do"), query.without);
        assertEquals("trip red car", query.serverText());
        assertTrue(query.active());
    }

    @Test public void aSenderMayBeAnIdOrANameInQuotes() {
        assertEquals("777000", words("from:777000 code").from);
        assertFalse(words("from:777000").username);
        assertEquals("Anna Lee", words("from:\"Anna Lee\" code").from);
        assertEquals("code", words("from:\"Anna Lee\" code").serverText());
        // A keyboard may put curly quotes in, and the second one isn't there yet while it's typed.
        String open = String.valueOf((char) 0x201c), close = String.valueOf((char) 0x201d);
        assertEquals(Collections.singletonList("red car"), words(open + "red car" + close).phrases);
        assertEquals(Collections.singletonList("red c"), words("\"red c").phrases);
    }

    @Test public void aDayStartsAtThisPhonesMidnight() {
        assertEquals(JANUARY_31, SearchQuery.day("2026-01-31", UTC));
        assertEquals(JANUARY_31 + 5 * 3600, SearchQuery.day("2026-01-31", NEW_YORK));
        for (String bad : new String[]{"2026-13-01", "2026-02-30", "2026-1", "2026-01-", "01-31-2026", "1960-01-01", "2026-01-3a", "9999-01-01"}) {
            assertEquals(bad, 0, SearchQuery.day(bad, UTC));
        }
        SearchQuery query = words("after:2026-01-31 before:2026-02-28");
        SearchQuery.Facts message = text("x");
        for (int[] each : new int[][]{{JANUARY_31 - 1, 0}, {JANUARY_31, 1}, {FEBRUARY_28 - 1, 1}, {FEBRUARY_28, 0}}) {
            message.date = each[0];
            assertEquals(String.valueOf(each[0]), each[1] == 1, finds(query, message));
        }
    }

    @Test public void aKindGoesToTheServerWhenItHasAFilterForIt() {
        String[][] filters = {{"photo", "Photos"}, {"video", "Video"}, {"round", "RoundVideo"}, {"voice", "Voice"}, {"music", "Music"},
                {"gif", "Gif"}, {"file", "Document"}, {"link", "Url"}};
        for (String[] each : filters) {
            SearchQuery query = words("type:" + each[0]);
            assertEquals("TL_inputMessagesFilter" + each[1], query.serverFilter());
            assertTrue(each[0] + " is answered by the server alone", query.onServer(true));
        }
        for (String none : new String[]{"type:sticker", "type:forwarded", "type:photo type:file"}) {
            assertNull(none, words(none).serverFilter());
            assertFalse(none, words(none).onServer(true));
        }
        assertEquals("TL_inputMessagesFilterPhotoVideo", words("type:photo type:video").serverFilter());
        assertEquals("TL_inputMessagesFilterRoundVoice", words("type:voice type:round").serverFilter());
        // An ending narrows the server's kind and is then read off the file's name.
        assertEquals("TL_inputMessagesFilterDocument", words("ext:pdf").serverFilter());
        assertEquals("TL_inputMessagesFilterMusic", words("ext:mp3").serverFilter());
        assertEquals("TL_inputMessagesFilterVideo", words("ext:mp4").serverFilter());
        assertFalse(words("ext:pdf").onServer(true));
        assertEquals("the kind asked for wins", "TL_inputMessagesFilterUrl", words("ext:pdf type:link").serverFilter());
    }

    @Test public void onlyWhatTheServerCantDoIsPickedHere() {
        assertTrue(words("trip type:photo after:2026-01-31").onServer(true));
        assertFalse("the sender isn't one the request can name", words("from:anna trip").onServer(false));
        for (String typed : new String[]{"\"red car\"", "trip -work", "trip ext:pdf"}) assertFalse(typed, words(typed).onServer(true));
        assertFalse(SearchQuery.parse("Trip", false, true, UTC).onServer(true));
        assertTrue(SearchQuery.parse("Trip", false, true, UTC).active());
        assertFalse(regex("trip").onServer(true));
    }

    @Test public void phrasesLeftOutWordsAndCaseAreMatchedHere() {
        assertTrue(finds(words("\"red car\""), text("A RED\n  car went by")));
        assertFalse(finds(words("\"red car\""), text("a car, red")));
        assertTrue(finds(words("trip -work"), text("trip home")));
        assertFalse(finds(words("trip -work"), text("Work trip")));
        SearchQuery cased = SearchQuery.parse("Trip \"Red Car\"", false, true, UTC);
        assertTrue(finds(cased, text("Trip in a Red Car")));
        assertFalse(finds(cased, text("trip in a Red Car")));
        assertFalse(finds(cased, text("Trip in a red car")));
        // The server also finds a word's other forms, so its word for it is taken.
        assertTrue(words("trip -work").matches(text("two trips"), true, true));
        assertTrue(words("run -work").matches(text("she ran"), true, true));
        assertFalse(words("run -work").matches(text("she ran"), false, true));
        assertFalse("but not for the case", SearchQuery.parse("Trip", false, true, UTC).matches(text("two trips"), true, true));
        assertFalse("nor for someone else's message", words("from:anna trip").matches(text("trip"), true, false));
    }

    @Test public void fileNamesAndLinkAddressesAreSearchedToo() {
        SearchQuery.Facts pdf = file("Invoice 2026.PDF", Kind.FILE);
        assertTrue(finds(words("ext:pdf"), pdf));
        assertTrue(finds(words("ext:pdf -draft"), pdf));
        assertFalse(finds(words("ext:pdf -invoice"), pdf));
        assertFalse(finds(words("ext:df"), pdf));
        assertTrue(finds(words("\"invoice 2026\""), pdf));
        assertTrue(finds(regex("^invoice \\d{4}\\.pdf$"), pdf));
        SearchQuery.Facts link = text("read this");
        link.links.add("https://example.org/Deep/page");
        link.kinds.add(Kind.LINK);
        assertTrue(finds(words("type:link \"example.org/deep\""), link));
        assertTrue(finds(regex("example\\.org/\\w+/page"), link));
        assertFalse(finds(words("type:photo"), link));
    }

    @Test public void aPatternKeepsItsSpacesAndItsOperatorsApart() {
        SearchQuery query = regex("type:photo  ^two  spaces$ from:@anna");
        assertEquals("anna", query.from);
        assertEquals(EnumSet.of(Kind.PHOTO), query.kinds);
        assertNotNull(query.pattern);
        assertEquals("^two  spaces$", query.pattern.pattern());
        // A minus and a quote are the pattern's own.
        assertEquals("-\\d+ \"a\"", regex("-\\d+ \"a\"").pattern.pattern());
        assertTrue(finds(regex("ORDER \\d+"), text("your order 551")));
        assertFalse(finds(SearchQuery.parse("ORDER \\d+", true, true, UTC), text("your order 551")));
        assertFalse("nothing typed yet", regex("").active());
        assertFalse(regex("  ").active());
    }

    @Test public void aBadPatternIsNamedAndFindsNothing() {
        for (String bad : new String[]{"(", "[a-", "*", "a{2", "(?<n"}) {
            SearchQuery query = regex(bad);
            assertEquals(bad, Fault.UNREADABLE, query.fault);
            assertNull(bad, query.pattern);
            assertTrue(bad + " still isn't Telegram's search", query.active());
            assertFalse(bad, finds(query, text("( [a- * a{2")));
        }
    }

    @Test public void aPatternThatCouldHoldUpThePhoneNeverRuns() {
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < 40; i++) digits.append("\\d?");
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i <= SearchQuery.LONGEST_PATTERN; i++) tooLong.append('a');
        for (String slow : new String[]{"(a+)+$", "(a|aa)+$", "(.*)*x", "(\\w+\\s?)*$", digits + "x", tooLong.toString()}) {
            SearchQuery query = regex(slow);
            assertEquals(slow, Fault.SLOW, query.fault);
            assertNull(slow, query.pattern);
        }
        for (String fine : new String[]{"order \\d+", "^[a-z]+@[a-z.]+$", "(cat|dog)s?", "\\bbuild-\\d{2,4}\\b"}) {
            assertEquals(fine, Fault.NONE, regex(fine).fault);
        }
    }

    @Test public void aLongMessageIsReadAPieceAtATimeWithNothingLostAtTheEdges() {
        StringBuilder text = new StringBuilder();
        while (text.length() < SearchQuery.WINDOW - 5) text.append('.');
        text.append("order 551");
        while (text.length() < 3 * SearchQuery.WINDOW) text.append('.');
        text.append("the end");
        assertTrue("across the first edge", finds(regex("order \\d+"), text(text.toString())));
        assertTrue("at the very end", finds(regex("the end"), text(text.toString())));
        assertFalse(finds(regex("order x"), text(text.toString())));
    }

    @Test public void theServerIsAskedForThePlainTextOfAPattern() {
        String[][] asked = {{"order \\d+", "order"}, {"^invoice (a|b)+$", "invoice"}, {"colou?r", "colo"}, {"cat|dog", ""}, {"(cat|dog) food", "food"},
                {"\\d+", ""}, {"ab.c", ""}, {"build[0-9]{2}", "build"}, {"files{2}", "file"}, {"x[]abc]y", ""}, {"\\Qhello\\E", "hello"}};
        for (String[] each : asked) assertEquals(each[0], each[1], SearchQuery.literal(each[0]));
        assertEquals("order", regex("order \\d+ type:photo").serverText());
        assertEquals("a pattern that can't be used asks for nothing", "", regex("order (").serverText());
    }
}
