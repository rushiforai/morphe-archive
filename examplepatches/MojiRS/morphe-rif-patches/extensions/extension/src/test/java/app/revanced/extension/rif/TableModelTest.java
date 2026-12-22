package app.revanced.extension.rif;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** JVM tests for the pure table logic in {@link TableModel}. */
public class TableModelTest {

    private static final String REDDIT_TABLE =
            "<table><thead>\n<tr>\n<th align=\"left\">Name</th>\n<th align=\"center\">Qty</th>\n"
                    + "<th align=\"right\">Price</th>\n</tr>\n</thead><tbody>\n"
                    + "<tr>\n<td align=\"left\">Apple</td>\n<td align=\"center\">3</td>\n<td align=\"right\">1.50</td>\n</tr>\n"
                    + "<tr>\n<td align=\"left\"><strong>Pear</strong></td>\n<td align=\"center\">10</td>\n"
                    + "<td align=\"right\"><a href=\"https://example.com/p\">link</a></td>\n</tr>\n"
                    + "</tbody></table>";

    // ---- popoutIndex ----

    @Test
    public void popoutIndexReadsTheTableNumber() {
        assertEquals(0, TableModel.popoutIndex("/redditisfun-popout-0"));
        assertEquals(12, TableModel.popoutIndex("https://www.reddit.com/redditisfun-popout-12"));
        assertEquals(-1, TableModel.popoutIndex("https://example.com/x"));
        assertEquals(-1, TableModel.popoutIndex("/redditisfun-popout-"));
        assertEquals(-1, TableModel.popoutIndex(null));
    }

    // ---- cutTable ----

    @Test
    public void cutTableFindsTheNthTableLikeRif() {
        String html = "<div><table><tr><td>a</td></tr></table><p>x</p><table><tr><td>b</td></tr></table></div>";
        assertEquals("<table><tr><td>a</td></tr></table>", TableModel.cutTable(html, 0, false));
        assertEquals("<table><tr><td>b</td></tr></table>", TableModel.cutTable(html, 1, false));
        assertNull(TableModel.cutTable(html, 2, false));
        assertNull(TableModel.cutTable(html, -1, false));
        assertNull(TableModel.cutTable("<table><tr>", 0, false)); // never closed
    }

    @Test
    public void cutTableOfEscapedHtmlIsUnescapedOnce() {
        String html = "&lt;div class=&quot;md&quot;&gt;&lt;table&gt;&lt;tr&gt;&lt;td align=&quot;left&quot;&gt;"
                + "a &amp;amp; b &amp;lt;i&amp;gt;&lt;/td&gt;&lt;/tr&gt;&lt;/table&gt;&lt;/div&gt;";
        assertEquals("<table><tr><td align=\"left\">a &amp; b &lt;i&gt;</td></tr></table>",
                TableModel.cutTable(html, 0, true));
        // Escaped bodies hold no real "<table"; unescaped bodies hold no "&lt;table".
        assertNull(TableModel.cutTable(html, 0, false));
    }

    @Test
    public void unescapeNumericAndNamed() {
        assertEquals("a<b>\"c\"&'d' e f", TableModel.unescape("a&lt;b&gt;&quot;c&quot;&amp;&#39;d&#x27; e&nbsp;f"));
        assertEquals("&unknown; &#xZZ;", TableModel.unescape("&unknown; &#xZZ;"));
    }

    // ---- parse ----

    @Test
    public void parseHeaderAndBodyCellsWithAlignment() {
        TableModel.Table t = TableModel.parse(REDDIT_TABLE);
        assertNotNull(t);
        assertEquals(3, t.columns);
        assertEquals(3, t.rows.size());
        TableModel.Cell name = t.rows.get(0).get(0);
        assertEquals("Name", name.html);
        assertTrue(name.header);
        assertEquals(TableModel.LEFT, name.align);
        assertEquals(TableModel.CENTER, t.rows.get(0).get(1).align);
        assertEquals(TableModel.RIGHT, t.rows.get(0).get(2).align);
        TableModel.Cell apple = t.rows.get(1).get(0);
        assertEquals("Apple", apple.html);
        assertEquals(false, apple.header);
        assertEquals(TableModel.RIGHT, t.rows.get(1).get(2).align);
    }

    @Test
    public void parseKeepsNestedInlineHtmlOfCells() {
        TableModel.Table t = TableModel.parse(REDDIT_TABLE);
        assertEquals("<strong>Pear</strong>", t.rows.get(2).get(0).html);
        assertEquals("<a href=\"https://example.com/p\">link</a>", t.rows.get(2).get(2).html);
    }

    @Test
    public void parseKeepsEntitiesAndQuotedAngleBracketsInAttributes() {
        TableModel.Table t = TableModel.parse(
                "<table><tr><td>a &amp; b &lt;c&gt;</td><td><a href=\"/x?a=1&amp;b=>2\">go</a></td></tr></table>");
        assertEquals("a &amp; b &lt;c&gt;", t.rows.get(0).get(0).html);
        assertEquals("<a href=\"/x?a=1&amp;b=>2\">go</a>", t.rows.get(0).get(1).html);
    }

    @Test
    public void parseReadsStyleAlignmentAndPrefersIt() {
        TableModel.Table t = TableModel.parse(
                "<table><tr><td style=\"text-align:right\">a</td><td align=\"center\" style=\"text-align: left\">b</td>"
                        + "<TD ALIGN=RIGHT>c</TD></tr></table>");
        assertEquals(TableModel.RIGHT, t.rows.get(0).get(0).align);
        assertEquals(TableModel.LEFT, t.rows.get(0).get(1).align);
        assertEquals(TableModel.RIGHT, t.rows.get(0).get(2).align);
    }

    @Test
    public void parsePadsShortRowsAndToleratesMissingCloseTags() {
        TableModel.Table t = TableModel.parse(
                "<table><tr><td>a<td>b<td>c<tr><td>d</table>");
        assertEquals(3, t.columns);
        assertEquals("a", t.rows.get(0).get(0).html);
        assertEquals("c", t.rows.get(0).get(2).html);
        assertEquals("d", t.rows.get(1).get(0).html);
        assertEquals("", t.rows.get(1).get(2).html);
    }

    @Test
    public void parseEmptyCellsAndNoCells() {
        TableModel.Table t = TableModel.parse("<table><tr><td></td><td> </td></tr></table>");
        assertEquals(2, t.columns);
        assertEquals("", t.rows.get(0).get(1).html);
        assertNull(TableModel.parse("<table></table>"));
        assertNull(TableModel.parse(null));
    }

    @Test
    public void parseRefusesNestedTables() {
        assertNull(TableModel.parse("<table><tr><td><table><tr><td>x</td></tr></table></td></tr></table>"));
    }

    // ---- flattenedRange ----

    /** What rif's body holds for a table: break, link line, break, rows each ending in a space and break. */
    private static String flattened(String before, String[][] rows, String after) {
        StringBuilder b = new StringBuilder(before).append("\n\n").append(TableModel.LINK_TEXT).append("\n\n");
        for (String[] row : rows) {
            for (String cell : row) b.append(cell).append(' ');
            b.append("\n\n");
        }
        return b.append(after).toString();
    }

    private static List<String> texts(String[][] rows) {
        List<String> out = new ArrayList<>();
        for (String[] row : rows) out.addAll(Arrays.asList(row));
        return out;
    }

    private static final String[][] ROWS = {{"Name", "Qty"}, {"Apple", "3"}, {"Two words", "10"}};

    @Test
    public void rangeCoversLinkAndCellsButNotTheBreaks() {
        String body = flattened("Intro text", ROWS, "After text");
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int[] range = TableModel.flattenedRange(body, linkStart, linkStart + TableModel.LINK_TEXT.length(), texts(ROWS));
        assertNotNull(range);
        assertEquals(linkStart, range[0]);
        // Ends before the closing "\n\n" (the space after the last cell goes with the range).
        assertEquals("After text", body.substring(range[1] + 2));
        assertEquals("Two words 10 ", body.substring(range[1] - 13, range[1]));
        assertEquals("Intro text\n\n", body.substring(0, range[0]));
    }

    @Test
    public void rangeOfTableAtTheEndOfTheBody() {
        // rif trims trailing whitespace, then appends one space.
        String body = flattened("", ROWS, "").trim() + " ";
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int[] range = TableModel.flattenedRange(body, linkStart, linkStart + TableModel.LINK_TEXT.length(), texts(ROWS));
        assertNotNull(range);
        assertEquals(body.length() - 1, range[1]); // the final space stays
    }

    @Test
    public void rangeIgnoresWhitespaceDifferencesAndEmptyCells() {
        String[][] rows = {{"a", ""}, {"", "b c"}};
        String body = "x\n\n" + TableModel.LINK_TEXT + "\n\na \n\nb c \n\ntail";
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int[] range = TableModel.flattenedRange(body, linkStart, linkStart + TableModel.LINK_TEXT.length(), texts(rows));
        assertNotNull(range);
        assertEquals("tail", body.substring(range[1] + 2));
    }

    @Test
    public void rangeNeedsCellsRepairedLikeTheBody() {
        // "Fix broken markdown links" moved the ')' of "[Mercury](.../Mercury_(planet))" into
        // the link and out of the body's text, but the raw cell still says "Mercury)": no
        // match until the cell is repaired the same way (InlineTables does that on a miss).
        String body = "x\n\n" + TableModel.LINK_TEXT + "\n\nMercury 1 \n\ntail";
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int linkEnd = linkStart + TableModel.LINK_TEXT.length();
        String[][] raw = {{"Mercury)", "1"}};
        String[][] repaired = {{"Mercury", "1"}};
        assertNull(TableModel.flattenedRange(body, linkStart, linkEnd, texts(raw)));
        int[] range = TableModel.flattenedRange(body, linkStart, linkEnd, texts(repaired));
        assertNotNull(range);
        assertEquals("tail", body.substring(range[1] + 2));
    }

    @Test
    public void rangeNeverEatsFollowingTextEvenWhenItLooksLikeACell() {
        // The next paragraph starts with what the table's last cell says; only the table's own
        // characters are consumed.
        String[][] rows = {{"a", "b"}};
        String body = "\n\n" + TableModel.LINK_TEXT + "\n\na b \n\nb is next";
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int[] range = TableModel.flattenedRange(body, linkStart, linkStart + TableModel.LINK_TEXT.length(), texts(rows));
        assertNotNull(range);
        assertEquals("b is next", body.substring(range[1] + 2));
    }

    @Test
    public void mismatchLeavesTheTableUntouched() {
        String body = flattened("Intro", ROWS, "After");
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int linkEnd = linkStart + TableModel.LINK_TEXT.length();
        // A cell's text differs.
        List<String> wrong = texts(ROWS);
        wrong.set(3, "Pear");
        assertNull(TableModel.flattenedRange(body, linkStart, linkEnd, wrong));
        // The body is shorter than the table.
        assertNull(TableModel.flattenedRange(body.substring(0, body.indexOf("Two")), linkStart, linkEnd, texts(ROWS)));
        // Not the placeholder link's text.
        assertNull(TableModel.flattenedRange(body, linkStart + 1, linkEnd, texts(ROWS)));
        assertNull(TableModel.flattenedRange(body, linkStart, linkStart, texts(ROWS)));
    }

    @Test
    public void tableWithNoTextEndsAtTheLink() {
        String body = "a\n\n" + TableModel.LINK_TEXT + "\n\nnext";
        int linkStart = body.indexOf(TableModel.LINK_TEXT);
        int linkEnd = linkStart + TableModel.LINK_TEXT.length();
        int[] range = TableModel.flattenedRange(body, linkStart, linkEnd, Arrays.asList("", ""));
        assertNotNull(range);
        assertEquals(linkEnd, range[1]);
    }

    // ---- columnWidths ----

    private static int sum(int[] a) {
        int s = 0;
        for (int v : a) s += v;
        return s;
    }

    @Test
    public void widthsFitAsIsWhenTheyFit() {
        int[] nat = {100, 50};
        int[] whole = {60, 40};
        int[] once = {30, 20};
        assertArrayEquals(nat, TableModel.columnWidths(nat, whole, once, 200));
        assertArrayEquals(nat, TableModel.columnWidths(nat, whole, once, 150));
    }

    @Test
    public void wholeWordsFitSoNoColumnGoesBelowItsLongestWord() {
        int[] nat = {400, 100, 100};
        int[] whole = {100, 50, 50};
        int[] once = {50, 25, 25};
        int[] w = TableModel.columnWidths(nat, whole, once, 300);
        assertEquals(300, sum(w));
        for (int i = 0; i < 3; i++) assertTrue("column " + i, w[i] >= whole[i] && w[i] <= nat[i]);
        // The column with the most to give gives the most.
        assertTrue(w[0] - whole[0] > w[1] - whole[1]);
        // Exactly the whole words' sum: nothing is left to give.
        assertArrayEquals(whole, TableModel.columnWidths(nat, whole, once, 200));
    }

    @Test
    public void wordsBreakOnlyOnceWholeWordsCantFit() {
        // Whole words sum to 260 > 240 > once minimums' 130: shrink between them.
        int[] nat = {500, 300, 200};
        int[] whole = {100, 100, 60};
        int[] once = {50, 50, 30};
        int[] w = TableModel.columnWidths(nat, whole, once, 240);
        assertEquals(240, sum(w));
        for (int i = 0; i < 3; i++) assertTrue("column " + i, w[i] >= once[i] && w[i] <= whole[i]);
        assertArrayEquals(once, TableModel.columnWidths(nat, whole, once, 130));
    }

    @Test
    public void overflowGivesTheOnceMinimumsEvenWhenTheyExceedTheTarget() {
        int[] nat = {300, 400, 200, 300};
        int[] whole = {120, 140, 100, 90};
        int[] once = {80, 90, 70, 60};
        int[] w = TableModel.columnWidths(nat, whole, once, 200);
        assertArrayEquals(once, w);
        assertTrue(sum(w) > 200);
    }

    @Test
    public void aMinimumAboveItsNaturalWidthIsClamped() {
        assertArrayEquals(new int[]{20, 400},
                TableModel.columnWidths(new int[]{20, 500}, new int[]{50, 450}, new int[]{50, 400}, 100));
    }

    @Test
    public void shortWordsStayWhole() {
        // Fewer than 6 characters: the whole word's width, however wide.
        assertEquals(37, TableModel.wordMinimum(5, 37, 20, 17));
        assertEquals(1, TableModel.wordMinimum(1, 1, 1, 1));
        assertEquals(-1, TableModel.breakPoint("Fifth", 0, 5));
        assertEquals(-1, TableModel.breakPoint("a-b-c", 0, 5));
    }

    @Test
    public void longWordsNeedTheirLongerFragmentPlusSlack() {
        // 6 or more characters: the wider fragment (plus the slack), never above the whole word.
        assertEquals(30 + TableModel.WORD_SLACK, TableModel.wordMinimum(6, 55, 30, 25));
        assertEquals(30 + TableModel.WORD_SLACK, TableModel.wordMinimum(7, 60, 25, 30));
        assertEquals(10, TableModel.wordMinimum(6, 10, 9, 9));
    }

    // ---- break points ----

    @Test
    public void aWordWithNoPunctuationBreaksInTheMiddle() {
        assertEquals(4, TableModel.breakPoint("Seventh", 0, 7)); // 7 chars: first half is 4
        assertEquals(3, TableModel.breakPoint("Sixths", 0, 6));
        assertEquals(10, TableModel.breakPoint("abcdefghijklmnopqrst", 0, 20));
        // Inside a longer text, offsets are in that text.
        assertEquals(3 + 4, TableModel.breakPoint("a  Seventh", 3, 10));
    }

    @Test
    public void aSurrogatePairIsNotSplit() {
        String word = "ab😀cdef"; // 7 code points, 8 chars: first half = 4 code points
        int at = TableModel.breakPoint(word, 0, word.length());
        assertEquals(5, at); // a b <pair> c: the pair counts as one
        assertFalse(Character.isLowSurrogate(word.charAt(at)));
    }

    @Test
    public void aCombiningMarkStaysWithItsLetter() {
        String word = "abcdef́ghijk"; // 12 chars; the middle (6 in) is just before the accent
        int at = TableModel.breakPoint(word, 0, word.length());
        assertEquals(7, at); // after the accent, not between f and it
        assertFalse(Character.getType(word.charAt(at)) == Character.NON_SPACING_MARK);
    }

    @Test
    public void aWordBreaksAfterTheHyphenNotInTheMiddleOfAHalf() {
        String word = "well-established";
        assertArrayEquals(new int[]{5}, TableModel.boundaries(word, 0, word.length()));
        assertEquals(5, TableModel.breakPoint(word, 0, word.length()));
    }

    @Test
    public void thePunctuationNearestTheMiddleWins() {
        String word = "example.com/some/long_path"; // 26 chars, middle 13
        assertArrayEquals(new int[]{8, 12, 17, 22}, TableModel.boundaries(word, 0, word.length()));
        assertEquals(12, TableModel.breakPoint(word, 0, word.length()));
    }

    @Test
    public void punctuationLeavingTooLittleIsSkipped() {
        // The only candidate leaves 2 characters: fall back to the middle.
        String near = "a-bcdefghij"; // 11 chars
        assertEquals(6, TableModel.breakPoint(near, 0, near.length()));
        assertFalse(TableModel.isBoundary(TableModel.boundaries(near, 0, near.length()), 6));
        // A farther candidate that does leave 3 on both sides beats the middle.
        String far = "ab-cdefghijklmnop-q"; // candidates after 3 (valid) and 17 (leaves 1)
        assertEquals(3, TableModel.breakPoint(far, 0, far.length()));
    }

    @Test
    public void punctuationBoundariesSkipRunsAndEnds() {
        // No boundary before more punctuation, after a word's leading punctuation or at its end.
        assertArrayEquals(new int[]{5, 9}, TableModel.boundaries("foo--bar-baz", 0, 12));
        assertArrayEquals(new int[0], TableModel.boundaries("-foobarbaz", 0, 10));
        assertArrayEquals(new int[0], TableModel.boundaries("foobarbaz-", 0, 10));
        assertArrayEquals(new int[]{8}, TableModel.boundaries("https://example", 0, 15));
        // Short words have no punctuation boundaries.
        assertArrayEquals(new int[0], TableModel.boundaries("a.b-c", 0, 5));
    }

    @Test
    public void everyCjkCharacterIsABreakPoint() {
        String run = "日本語日本語日本語日本語"; // 12 characters
        int[] bounds = TableModel.boundaries(run, 0, run.length());
        assertEquals(11, bounds.length);
        int at = TableModel.breakPoint(run, 0, run.length());
        assertEquals(6, at);
        assertTrue(TableModel.isBoundary(bounds, at)); // no hyphen for it
        // Even a short run: its pieces are single characters (no break point of its own).
        String shortRun = "日本語";
        assertEquals(2, TableModel.boundaries(shortRun, 0, 3).length);
        assertEquals(-1, TableModel.breakPoint(shortRun, 0, 3));
        // Closing punctuation stays with the character before it.
        assertArrayEquals(new int[]{2}, TableModel.boundaries("日。本", 0, 3));
    }

    // ---- word plans ----

    /** 5 to 11 px per char (uneven on purpose); additive, so a word is as wide as its pieces together. */
    private static TableModel.Measure perChar(final CharSequence t) {
        return perChar(t, 6);
    }

    /** As {@link #perChar(CharSequence)}, with a hyphen [hyphen] px wide (a bold one is wider than a plain one). */
    private static TableModel.Measure perChar(final CharSequence t, final int hyphen) {
        return new TableModel.Measure() {
            @Override
            public int width(int a, int b) {
                int w = 0;
                for (int i = a; i < b; i++) w += 5 + t.charAt(i) % 7; // 5..11 px, uneven on purpose
                return w;
            }

            @Override
            public int widthWithHyphen(int a, int b) {
                return width(a, b) + hyphen;
            }
        };
    }

    private static TableModel.WordPlan plan(String word) {
        return TableModel.planWord(word, 0, word.length(), perChar(word));
    }

    @Test
    public void aWordWithNoPunctuationNeedsAHyphen() {
        String word = "abcdefghijklmnopqrst";
        TableModel.WordPlan p = plan(word);
        assertEquals(10, p.split);
        assertTrue(p.fallback);
        TableModel.Measure m = perChar(word);
        int first = m.width(0, 10) + 6;
        int second = m.width(10, 20);
        assertEquals(Math.max(first, second) + TableModel.WORD_SLACK, p.minimum);
        assertEquals(p.full, p.whole); // no break unless it must
        // Too wide for its column: a break at the split. Fits: none.
        assertEquals(10, TableModel.breakAt(p, p.minimum));
        assertEquals(-1, TableModel.breakAt(p, p.full));
    }

    @Test
    public void theHyphenIsMeasuredInTheCellsOwnStyle() {
        // A bold hyphen is wider than the plain one: the minimum follows what the measure says.
        String word = "Seventh";
        TableModel.WordPlan plain = TableModel.planWord(word, 0, 7, perChar(word, 6));
        TableModel.WordPlan bold = TableModel.planWord(word, 0, 7, perChar(word, 9));
        TableModel.Measure m = perChar(word, 9);
        assertEquals(Math.max(m.width(0, 4) + 9, m.width(4, 7)) + TableModel.WORD_SLACK, bold.minimum);
        assertTrue(bold.minimum > plain.minimum);
    }

    @Test
    public void aWordWithPunctuationNeedsNoHyphenAndWrapsOnceThere() {
        String word = "well-established";
        TableModel.WordPlan p = plan(word);
        assertEquals(5, p.split);
        assertFalse(p.fallback);
        TableModel.Measure m = perChar(word);
        assertEquals(p.full, p.whole);
        // "established" is the wider fragment.
        assertEquals(m.width(5, 16) + TableModel.WORD_SLACK, p.minimum);
        assertEquals(5, TableModel.breakAt(p, p.minimum)); // a space-like break there, no hyphen
        assertEquals(-1, TableModel.breakAt(p, p.full)); // fits on one line: untouched
    }

    @Test
    public void severalPunctuationMarksStillWrapOnce() {
        // Not squeezed to the widest piece: the column holds the wider of two fragments.
        for (String word : new String[]{"another-very-long-link", "example.com/some/long_path"}) {
            TableModel.WordPlan p = plan(word);
            TableModel.Measure m = perChar(word);
            assertEquals(word, p.full, p.whole);
            assertEquals(word, Math.max(m.width(0, p.split), m.width(p.split, word.length()))
                    + TableModel.WORD_SLACK, p.minimum);
            assertTrue(word, p.minimum > m.width(0, word.length()) / 3); // far above the widest piece
        }
    }

    @Test
    public void aSixCharacterWordIsSplitInTheMiddle() {
        TableModel.WordPlan p = plan("abcdef");
        assertEquals(3, p.split);
        assertTrue(p.fallback);
        assertEquals(plan("abcde").full, plan("abcde").minimum); // five: whole
        assertEquals(-1, plan("abcde").split);
    }

    @Test
    public void aCjkRunNeedsOnlyItsWidestCharacter() {
        String run = "日本語日本語日本語日本語";
        TableModel.WordPlan p = plan(run);
        TableModel.Measure m = perChar(run);
        int widest = 0;
        for (int i = 0; i < run.length(); i++) widest = Math.max(widest, m.width(i, i + 1));
        assertEquals(widest, p.whole);
        assertEquals(widest, p.minimum); // not half the run
        assertEquals(-1, TableModel.breakAt(p, widest)); // the platform already breaks there
        assertEquals(widest, plan("日本語").minimum);
    }

    @Test
    public void aWordWrapsAtMostOnceInAColumnAtItsMinimum() {
        String[] words = {"abcdefghijklmnopqrst", "well-established", "example.com/some/long_path", "abcdef",
                "a-bcdefghijklmnopqrstuvwxyz", "https://www.example.com/a/very/long/path/to/file.html",
                "ab-cdefghijklmnop-q", "snake_case_identifier_name", "another-very-long-link", "Seventh",
                "user@example.com", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx", "e.g.,thisisoneword",
                "(parenthesised-text)", "Eighth"};
        for (String word : words) {
            TableModel.WordPlan p = plan(word);
            TableModel.Measure m = perChar(word);
            int len = word.length();
            assertEquals(word, p.full, p.whole); // no word breaks while the whole word fits
            assertTrue(word, p.split >= 0 && p.minimum <= p.full);
            // The chosen fragments, the first with its hyphen if it needs one, each fit the minimum
            // (unless that is the whole word, which then needs no break at all).
            int first = p.fallback ? m.widthWithHyphen(0, p.split) : m.width(0, p.split);
            assertTrue(word, p.minimum == p.full || first <= p.minimum);
            assertTrue(word, p.minimum == p.full || m.width(p.split, len) <= p.minimum);
            // And a layout there breaks only at the split: two lines.
            for (int w = p.minimum; w < p.full; w += 2) {
                assertEquals(word, p.split, TableModel.breakAt(p, w));
            }
            assertEquals(word, -1, TableModel.breakAt(p, p.full));
        }
    }

    @Test
    public void aSplitNeverLeavesLessThanThreeCharactersWhereverItIs() {
        for (String word : new String[]{"abcdef", "a-bcdefgh", "abcdefg-h", "ab.cdefghij", "abcdefghi.jk"}) {
            int at = TableModel.breakPoint(word, 0, word.length());
            assertTrue(word, Character.codePointCount(word, 0, at) >= 3);
            assertTrue(word, Character.codePointCount(word, at, word.length()) >= 3);
        }
    }
}
