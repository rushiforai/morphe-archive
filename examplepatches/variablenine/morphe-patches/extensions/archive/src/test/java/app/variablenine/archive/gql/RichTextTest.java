package app.variablenine.archive.gql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Random;

public class RichTextTest {

    private static JSONArray blocks(String markdown) throws Exception {
        return blocks(null, markdown);
    }

    private static JSONArray blocks(String note, String markdown) throws Exception {
        String document = RichText.document(note, markdown, true);
        assertEquals("the same with the safety net", document, RichText.document(note, markdown));
        JSONObject parsed = new JSONObject(document);
        JSONArray blocks = parsed.getJSONArray("document");
        for (int i = 0; i < blocks.length(); i++) checkBlock(blocks.getJSONObject(i), 0);
        return blocks;
    }

    /** The parts of the one paragraph a text is made of. */
    private static JSONArray inline(String markdown) throws Exception {
        JSONArray blocks = blocks(markdown);
        assertEquals(blocks.toString(), 1, blocks.length());
        assertEquals("par", blocks.getJSONObject(0).getString("e"));
        return blocks.getJSONObject(0).getJSONArray("c");
    }

    /** The one text a paragraph is made of. */
    private static JSONObject text(String markdown) throws Exception {
        JSONArray parts = inline(markdown);
        assertEquals(parts.toString(), 1, parts.length());
        assertEquals("text", parts.getJSONObject(0).getString("e"));
        return parts.getJSONObject(0);
    }

    /** The styled stretches of a text as "style:words", in order. */
    private static String styled(JSONObject text) throws Exception {
        StringBuilder out = new StringBuilder();
        JSONArray f = text.optJSONArray("f");
        String t = text.getString("t");
        for (int i = 0; f != null && i < f.length(); i++) {
            JSONArray one = f.getJSONArray(i);
            if (out.length() > 0) out.append(' ');
            out.append(one.getInt(0)).append(':').append(t, one.getInt(1), one.getInt(1) + one.getInt(2));
        }
        return out.toString();
    }

    // What the app's own reader of this takes, as it was read in version 2026.40.0. A document
    // that passes here was also run through that reader itself while this was written.
    private static void checkBlock(JSONObject block, int depth) throws Exception {
        assertTrue("not deeper than the app is known to draw", depth <= 14);
        String e = block.getString("e");
        switch (e) {
            case "par":
                checkInline(block.getJSONArray("c"), false);
                break;
            case "blockquote": {
                JSONArray c = block.getJSONArray("c");
                assertTrue(c.length() > 0);
                for (int i = 0; i < c.length(); i++) checkBlock(c.getJSONObject(i), depth + 1);
                break;
            }
            case "list": {
                assertTrue(block.get("o") instanceof Boolean);
                JSONArray items = block.getJSONArray("c");
                assertTrue(items.length() > 0);
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    assertEquals("li", item.getString("e"));
                    JSONArray c = item.getJSONArray("c");
                    assertTrue(c.length() > 0);
                    for (int k = 0; k < c.length(); k++) checkBlock(c.getJSONObject(k), depth + 1);
                }
                break;
            }
            case "h": {
                int level = block.getInt("l");
                assertTrue(level >= 1 && level <= 6);
                JSONArray c = block.getJSONArray("c");
                for (int i = 0; i < c.length(); i++) {
                    assertEquals("raw", c.getJSONObject(i).getString("e"));
                    assertNotNull(c.getJSONObject(i).getString("t"));
                }
                break;
            }
            case "code": {
                JSONArray c = block.getJSONArray("c");
                assertTrue(c.length() > 0);
                for (int i = 0; i < c.length(); i++) {
                    assertEquals("raw", c.getJSONObject(i).getString("e"));
                    assertFalse(c.getJSONObject(i).getString("t").contains("\n"));
                }
                break;
            }
            case "hr":
                break;
            case "table": {
                JSONArray h = block.getJSONArray("h");
                assertTrue(h.length() > 0);
                for (int i = 0; i < h.length(); i++) {
                    assertTrue("LCR".contains(h.getJSONObject(i).getString("a")));
                    checkInline(h.getJSONObject(i).getJSONArray("c"), false);
                }
                JSONArray rows = block.getJSONArray("c");
                for (int i = 0; i < rows.length(); i++) {
                    JSONArray row = rows.getJSONArray(i);
                    assertEquals("as many cells as columns", h.length(), row.length());
                    for (int k = 0; k < row.length(); k++) checkInline(row.getJSONObject(k).getJSONArray("c"), false);
                }
                break;
            }
            default:
                fail("a block the app does not know: " + e);
        }
    }

    private static void checkInline(JSONArray parts, boolean hidden) throws Exception {
        for (int i = 0; i < parts.length(); i++) {
            JSONObject part = parts.getJSONObject(i);
            String e = part.getString("e");
            switch (e) {
                case "text":
                    checkStyles(part);
                    break;
                case "link":
                    assertFalse(hidden);
                    checkStyles(part);
                    assertFalse(part.getString("t").isEmpty());
                    String u = part.getString("u");
                    assertTrue(u, u.startsWith("https://") || u.startsWith("http://") || u.startsWith("mailto:"));
                    assertFalse(u, u.contains(" "));
                    break;
                case "r/":
                case "u/":
                    assertFalse(hidden);
                    assertTrue(part.getString("t").matches("[A-Za-z0-9_-]{2,21}"));
                    break;
                case "br":
                    assertFalse(hidden);
                    break;
                case "spoilertext":
                    assertFalse(hidden);
                    assertTrue(part.getJSONArray("c").length() > 0);
                    checkInline(part.getJSONArray("c"), true);
                    break;
                default:
                    fail("a part the app does not know: " + e);
            }
        }
    }

    private static void checkStyles(JSONObject text) throws Exception {
        String t = text.getString("t");
        JSONArray f = text.optJSONArray("f");
        int end = 0;
        for (int i = 0; f != null && i < f.length(); i++) {
            JSONArray one = f.getJSONArray(i);
            assertEquals(3, one.length());
            int style = one.getInt(0);
            assertTrue(style > 0 && (style & ~(1 | 2 | 8 | 32 | 64)) == 0);
            assertTrue("in order and not on top of each other", one.getInt(1) >= end);
            assertTrue(one.getInt(2) > 0);
            end = one.getInt(1) + one.getInt(2);
            assertTrue("inside the text", end <= t.length());
        }
    }

    @Test
    public void plainWordsAreOneParagraphAndLinesOfItAreJoined() throws Exception {
        JSONObject text = text("Just some words,\nand some more.");
        assertEquals("Just some words, and some more.", text.getString("t"));
        assertFalse(text.has("f"));

        JSONArray two = blocks("One.\n\nTwo.\n\n\n");
        assertEquals(2, two.length());
        assertEquals("Two.", two.getJSONObject(1).getJSONArray("c").getJSONObject(0).getString("t"));
    }

    @Test
    public void aTextWithoutWordsIsStillADocumentTheAppCanRead() throws Exception {
        for (String nothing : new String[]{null, "", "   ", "\n\n"}) {
            JSONArray blocks = blocks(nothing);
            assertEquals(1, blocks.length());
            assertEquals("", blocks.getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));
        }
    }

    @Test
    public void theNoteComesFirstAndInItalics() throws Exception {
        JSONArray blocks = blocks("Removed by moderators", "The words.");
        assertEquals(2, blocks.length());
        JSONObject note = blocks.getJSONObject(0).getJSONArray("c").getJSONObject(0);
        assertEquals("Removed by moderators", note.getString("t"));
        assertEquals("2:Removed by moderators", styled(note));
        assertEquals("The words.", blocks.getJSONObject(1).getJSONArray("c").getJSONObject(0).getString("t"));
        // The note is not read as markdown.
        assertEquals("a *b*", blocks("a *b*", "x").getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));
    }

    @Test
    public void boldItalicStruckCodeAndRaisedAreStretchesOfTheText() throws Exception {
        JSONObject text = text("a **bold** b *it* c ***both*** d ~~gone~~ e `co*de*` f __b__ g _i_ x^2 ^(up here)");
        assertEquals("a bold b it c both d gone e co*de* f b g i x2 up here", text.getString("t"));
        assertEquals("1:bold 2:it 3:both 8:gone 64:co*de* 1:b 2:i 32:2 32:up here", styled(text));
    }

    @Test
    public void stylesInsideStyles() throws Exception {
        JSONObject text = text("**bold and *both* and bold** ~~gone **and bold**~~");
        assertEquals("bold and both and bold gone and bold", text.getString("t"));
        assertEquals("1:bold and  3:both 1: and bold 8:gone  9:and bold", styled(text));
    }

    @Test
    public void marksThatDoNotCloseAreShownAsTyped() throws Exception {
        assertEquals("2 * 3 * 4 and a_snake_case_name and *this", text("2 * 3 * 4 and a_snake_case_name and *this").getString("t"));
        assertFalse(text("2 * 3 * 4 and a_snake_case_name and *this").has("f"));
        assertEquals("~one~ and `tick", text("~one~ and `tick").getString("t"));
        assertEquals("a ** b", text("a ** b").getString("t"));
        // A mark with a backslash in front is that character.
        JSONObject escaped = text("\\*not italic\\* and \\[no](link)");
        assertEquals("*not italic* and [no](link)", escaped.getString("t"));
        assertFalse(escaped.has("f"));
    }

    @Test
    public void whatTheArchiveWroteAsEntitiesIsReadAsTyped() throws Exception {
        assertEquals("a < b && c > d \"q\"", text("a &lt; b &amp;&amp; c &gt; d &quot;q&quot;").getString("t"));
        // And only once: what somebody typed as an entity stays one.
        assertEquals("&lt;", text("&amp;lt;").getString("t"));
        assertEquals("blockquote", blocks("&gt; quoted").getJSONObject(0).getString("e"));
    }

    @Test
    public void aLinkIsSomethingToTapWithItsWordsAndItsAddress() throws Exception {
        JSONArray parts = inline("See [the **docs**](https://example.com/a_(b)?x=1&amp;y=2 \"title\") now");
        assertEquals(3, parts.length());
        assertEquals("See ", parts.getJSONObject(0).getString("t"));
        JSONObject link = parts.getJSONObject(1);
        assertEquals("link", link.getString("e"));
        assertEquals("the docs", link.getString("t"));
        assertEquals("https://example.com/a_(b)?x=1&y=2", link.getString("u"));
        assertEquals("1:docs", styled(link));
        assertEquals(" now", parts.getJSONObject(2).getString("t"));

        // A link inside something bold is bold.
        JSONObject bold = inline("**[words](https://example.com/)**").getJSONObject(0);
        assertEquals("1:words", styled(bold));
        // Addresses inside Reddit are written out in full.
        assertEquals("https://www.reddit.com/r/test/wiki/rules",
                inline("[rules](/r/test/wiki/rules)").getJSONObject(0).getString("u"));
        assertEquals("https://www.example.com/x", inline("[x](www.example.com/x)").getJSONObject(0).getString("u"));
    }

    @Test
    public void anAddressThatIsNoneOfTheWebStaysText() throws Exception {
        for (String bad : new String[]{"[x](javascript:alert(1))", "[x](intent://scan/#Intent;end)", "[x](file:///etc/hosts)",
                "[x](#anchor)", "[x]()", "[x](content://media/1)"}) {
            JSONArray parts = inline(bad);
            for (int i = 0; i < parts.length(); i++) {
                assertEquals(bad, "text", parts.getJSONObject(i).getString("e"));
            }
        }
    }

    @Test
    public void addressesAndMentionsThatAreWrittenOutAreThingsToTap() throws Exception {
        JSONArray parts = inline("Go to https://example.com/path?q=1. Or www.example.org, r/AskReddit, /u/some-user and u/abc.");
        assertEquals(parts.toString(), 11, parts.length());
        assertEquals("https://example.com/path?q=1", parts.getJSONObject(1).getString("u"));
        assertEquals("https://example.com/path?q=1", parts.getJSONObject(1).getString("t"));
        assertEquals(". Or ", parts.getJSONObject(2).getString("t"));
        assertEquals("https://www.example.org", parts.getJSONObject(3).getString("u"));
        assertEquals("www.example.org", parts.getJSONObject(3).getString("t"));
        assertEquals("r/", parts.getJSONObject(5).getString("e"));
        assertEquals("AskReddit", parts.getJSONObject(5).getString("t"));
        assertFalse(parts.getJSONObject(5).getBoolean("l"));
        assertEquals("u/", parts.getJSONObject(7).getString("e"));
        assertEquals("some-user", parts.getJSONObject(7).getString("t"));
        assertTrue(parts.getJSONObject(7).getBoolean("l"));
        assertEquals("abc", parts.getJSONObject(9).getString("t"));
        assertEquals(".", parts.getJSONObject(10).getString("t"));

        // Not every r/ is a community.
        for (String none : new String[]{"for/r/eal", "a/r/b", "colour/red", "https//x.r/abc", "r/a", "u/ab", "r/name/comments/abc/"}) {
            JSONArray plain = inline(none);
            for (int i = 0; i < plain.length(); i++) {
                String e = plain.getJSONObject(i).getString("e");
                assertFalse(none + ": " + plain, "r/".equals(e) || "u/".equals(e));
            }
        }
    }

    @Test
    public void somethingHiddenStaysHiddenUntilItIsTapped() throws Exception {
        JSONArray parts = inline("The ending: >!he **dies** at r/all!< sadly");
        assertEquals(3, parts.length());
        JSONObject hidden = parts.getJSONObject(1);
        assertEquals("spoilertext", hidden.getString("e"));
        assertEquals(1, hidden.getJSONArray("c").length());
        assertEquals("he dies at r/all", hidden.getJSONArray("c").getJSONObject(0).getString("t"));
        assertEquals("1:dies", styled(hidden.getJSONArray("c").getJSONObject(0)));
        // At the start of a line too, where > would begin a quote.
        assertEquals("spoilertext", inline("&gt;!all of it!&lt;").getJSONObject(0).getString("e"));
        // Not closed: a quote, as Reddit has it.
        assertEquals("blockquote", blocks("&gt;!not closed").getJSONObject(0).getString("e"));
    }

    @Test
    public void picturesInsideATextAreNamedInWords() throws Exception {
        JSONArray parts = inline("look ![gif](giphy|l0MYt5jPR6QX5pnqM|downsized) and ![img](abc123xyz) and ![gif](emote|free_emotes_pack|grin)");
        assertEquals("link", parts.getJSONObject(1).getString("e"));
        assertEquals("[GIF]", parts.getJSONObject(1).getString("t"));
        assertEquals("https://giphy.com/gifs/l0MYt5jPR6QX5pnqM", parts.getJSONObject(1).getString("u"));
        assertEquals(" and [picture] and [GIF]", parts.getJSONObject(2).getString("t"));
    }

    @Test
    public void aLineThatEndsInTwoSpacesOrABackslashBreaksThere() throws Exception {
        JSONArray parts = inline("one  \ntwo\\\nthree\nfour");
        assertEquals(5, parts.length());
        assertEquals("one", parts.getJSONObject(0).getString("t"));
        assertEquals("br", parts.getJSONObject(1).getString("e"));
        assertEquals("two", parts.getJSONObject(2).getString("t"));
        assertEquals("br", parts.getJSONObject(3).getString("e"));
        assertEquals("three four", parts.getJSONObject(4).getString("t"));
    }

    @Test
    public void quotesAndQuotesInsideQuotes() throws Exception {
        JSONArray blocks = blocks("&gt; first line\nsecond line\n&gt;\n&gt; &gt; deeper\n\nafter");
        assertEquals(2, blocks.length());
        JSONObject quote = blocks.getJSONObject(0);
        assertEquals("blockquote", quote.getString("e"));
        JSONArray inside = quote.getJSONArray("c");
        assertEquals(2, inside.length());
        assertEquals("first line second line", inside.getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));
        assertEquals("blockquote", inside.getJSONObject(1).getString("e"));
        assertEquals("deeper", inside.getJSONObject(1).getJSONArray("c").getJSONObject(0).getJSONArray("c")
                .getJSONObject(0).getString("t"));
        assertEquals("after", blocks.getJSONObject(1).getJSONArray("c").getJSONObject(0).getString("t"));
    }

    @Test
    public void listsWithAndWithoutNumbersAndListsInsideThem() throws Exception {
        JSONArray blocks = blocks("* one\n* two\n  goes on\n    * inner a\n    * inner b\n* three\n\n1. first\n2. second\n\nwords");
        assertEquals(3, blocks.length());
        JSONObject list = blocks.getJSONObject(0);
        assertEquals("list", list.getString("e"));
        assertFalse(list.getBoolean("o"));
        JSONArray items = list.getJSONArray("c");
        assertEquals(3, items.length());
        JSONArray two = items.getJSONObject(1).getJSONArray("c");
        assertEquals("two goes on", two.getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));
        assertEquals("list", two.getJSONObject(1).getString("e"));
        assertEquals(2, two.getJSONObject(1).getJSONArray("c").length());
        assertEquals("three", items.getJSONObject(2).getJSONArray("c").getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));

        JSONObject numbered = blocks.getJSONObject(1);
        assertTrue(numbered.getBoolean("o"));
        assertEquals(2, numbered.getJSONArray("c").length());
        assertEquals("par", blocks.getJSONObject(2).getString("e"));

        // Items with an empty line between them are one list.
        assertEquals(1, blocks("- a\n\n- b\n\n- c").length());
        // A dash without a space is no item, and neither is a number without a dot.
        assertEquals("par", blocks("-not an item\n3 apples").getJSONObject(0).getString("e"));
    }

    @Test
    public void headingsRulesAndCode() throws Exception {
        JSONArray blocks = blocks("# Big *one*\n### Third ###\n#1 is no heading\n\n---\n\n    indented code\n      more of it\n\n"
                + "```\nfenced &lt;code&gt;\n  **not bold**\n```\nwords");
        assertEquals(blocks.toString(), 7, blocks.length());
        assertEquals("h", blocks.getJSONObject(0).getString("e"));
        assertEquals(1, blocks.getJSONObject(0).getInt("l"));
        assertEquals("Big one", blocks.getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));
        assertEquals(3, blocks.getJSONObject(1).getInt("l"));
        assertEquals("Third", blocks.getJSONObject(1).getJSONArray("c").getJSONObject(0).getString("t"));
        assertEquals("#1 is no heading", blocks.getJSONObject(2).getJSONArray("c").getJSONObject(0).getString("t"));
        assertEquals("hr", blocks.getJSONObject(3).getString("e"));
        JSONArray indented = blocks.getJSONObject(4).getJSONArray("c");
        assertEquals("code", blocks.getJSONObject(4).getString("e"));
        assertEquals(2, indented.length());
        assertEquals("indented code", indented.getJSONObject(0).getString("t"));
        assertEquals("  more of it", indented.getJSONObject(1).getString("t"));
        JSONArray fenced = blocks.getJSONObject(5).getJSONArray("c");
        assertEquals("fenced <code>", fenced.getJSONObject(0).getString("t"));
        assertEquals("  **not bold**", fenced.getJSONObject(1).getString("t"));
        assertEquals("words", blocks.getJSONObject(6).getJSONArray("c").getJSONObject(0).getString("t"));
    }

    @Test
    public void aTableHasAsManyCellsInEveryRowAsItHasColumns() throws Exception {
        JSONArray blocks = blocks("before\nName|Count|Note\n:--|:-:|--:\nfoo|1|**x**\nbar|2\n|baz|3|y|extra|\n\nafter");
        assertEquals(3, blocks.length());
        JSONObject table = blocks.getJSONObject(1);
        assertEquals("table", table.getString("e"));
        JSONArray head = table.getJSONArray("h");
        assertEquals(3, head.length());
        assertEquals("L", head.getJSONObject(0).getString("a"));
        assertEquals("C", head.getJSONObject(1).getString("a"));
        assertEquals("R", head.getJSONObject(2).getString("a"));
        assertEquals("Count", head.getJSONObject(1).getJSONArray("c").getJSONObject(0).getString("t"));
        JSONArray rows = table.getJSONArray("c");
        assertEquals(3, rows.length());
        assertEquals("1:x", styled(rows.getJSONArray(0).getJSONObject(2).getJSONArray("c").getJSONObject(0)));
        assertEquals(0, rows.getJSONArray(1).getJSONObject(2).getJSONArray("c").length());
        assertEquals("baz", rows.getJSONArray(2).getJSONObject(0).getJSONArray("c").getJSONObject(0).getString("t"));
    }

    @Test
    public void aTextThatIsFarTooLongIsCut() throws Exception {
        StringBuilder words = new StringBuilder();
        while (words.length() < 200_000) words.append("word ");
        JSONObject text = text(words.toString());
        assertTrue(text.getString("t").length() <= 60_000);
        assertTrue(text.getString("t").length() > 50_000);
    }

    @Test(timeout = 20_000)
    public void aTextMadeToBeSlowIsNot() throws Exception {
        String[] pieces = {"[", "![", "(", "^(", ">!", "*a ", "_a ", "**", "~~a", "`", "``a`", "[a](", "[a](b", "> ", "* ", "    ",
                "|", "-|-\n", "#", "\\", "www.", "https://", "r/", "!<", "1. ", "```\n", "&gt;", "&amp;", "a*", " *", "\n"};
        for (String piece : pieces) {
            StringBuilder text = new StringBuilder();
            while (text.length() < 60_000) text.append(piece);
            long started = System.nanoTime();
            blocks(text.toString());
            long ms = (System.nanoTime() - started) / 1_000_000;
            assertTrue("\"" + piece.replace("\n", "\\n") + "\" over and over took " + ms + " ms", ms < 3_000);
        }
    }

    @Test(timeout = 60_000)
    public void whateverIsTypedBecomesADocumentTheAppCanRead() throws Exception {
        String[] pieces = {"word", " ", " ", "\n", "\n\n", "*", "**", "_", "~~", "`", "[", "]", "(", ")", "](", "![", ">", ">!", "!<",
                "&gt;", "&lt;", "&amp;", "#", "# ", "- ", "* ", "1. ", "    ", "|", "-|-", ":-:", "---", "```", "^", "^(", "\\",
                "https://example.com/a", "www.example.com", "r/test", "/u/someone", "u/x", "é", "😀", "\t", "\r\n",
                "\"", "<", ".", "!", "giphy|abc", "/r/", "http://"};
        Random random = new Random(20261213);
        for (int round = 0; round < 3_000; round++) {
            StringBuilder text = new StringBuilder();
            int length = 1 + random.nextInt(60);
            for (int i = 0; i < length; i++) text.append(pieces[random.nextInt(pieces.length)]);
            try {
                blocks(round % 5 == 0 ? "A note" : null, text.toString());
            } catch (Throwable t) {
                throw new AssertionError("round " + round + ": " + text.toString().replace("\n", "\\n"), t);
            }
        }
    }
}
