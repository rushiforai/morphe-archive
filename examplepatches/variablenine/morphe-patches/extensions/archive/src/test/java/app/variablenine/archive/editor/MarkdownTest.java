package app.variablenine.archive.editor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * What is found in a text that somebody is writing: the signs, and what they stand
 * around. How Reddit's servers read the same text is not tested here and cannot be.
 */
public class MarkdownTest {

    private static final String[] KINDS = {
            "mark", "bold", "italic", "strike", "code", "spoiler", "super", "link", "quote",
            "h1", "h2", "h3", "h4", "h5", "h6",
    };

    /** What was found, from the front of the text to its end, the longer of two that begin together first. */
    private static List<String> found(String text) {
        List<Markdown.Span> spans = new ArrayList<>(Markdown.scan(text));
        Collections.sort(spans, new Comparator<Markdown.Span>() {
            @Override
            public int compare(Markdown.Span one, Markdown.Span other) {
                if (one.start != other.start) return Integer.compare(one.start, other.start);
                if (one.end != other.end) return Integer.compare(other.end, one.end);
                return Integer.compare(one.kind, other.kind);
            }
        });
        List<String> out = new ArrayList<>();
        for (Markdown.Span span : spans) {
            out.add(KINDS[span.kind] + " '" + text.substring(span.start, span.end) + "'");
        }
        return out;
    }

    private static List<String> list(String... found) {
        return Arrays.asList(found);
    }

    private static final List<String> NOTHING = Collections.emptyList();

    @Test
    public void boldAndItalicsWithEitherSign() {
        assertEquals(
                list("mark '**'", "bold 'bold'", "mark '**'", "mark '*'", "italic 'italic'", "mark '*'",
                        "mark '__'", "bold 'bold'", "mark '__'", "mark '_'", "italic 'italic'", "mark '_'"),
                found("**bold** and *italic* and __bold__ and _italic_"));
    }

    @Test
    public void threeSignsAreBoldAndItalicsAtOnce() {
        assertEquals(
                list("mark '*'", "italic '**both**'", "mark '**'", "bold 'both'", "mark '**'", "mark '*'"),
                found("***both***"));
    }

    @Test
    public void oneInsideTheOther() {
        assertEquals(
                list("mark '**'", "bold 'bold and *italic* inside'", "mark '*'", "italic 'italic'", "mark '*'",
                        "mark '**'"),
                found("**bold and *italic* inside**"));
    }

    @Test
    public void signsThatAreOnlySignsAreLeftAlone() {
        assertEquals(NOTHING, found("snake_case_name, 2 * 3 * 4, ~one~ and 5 > 3"));
        assertEquals(NOTHING, found("**bold that is never closed"));
        assertEquals(NOTHING, found("a * b* c"));
        assertEquals(NOTHING, found(""));
        assertEquals(NOTHING, found("Just words. Nothing else!"));
    }

    @Test
    public void aStarInsideAWordStillWorksAnUnderscoreDoesNot() {
        assertEquals(list("mark '*'", "italic 'b'", "mark '*'"), found("a*b*c"));
        assertEquals(NOTHING, found("a_b_c"));
    }

    @Test
    public void struckThroughTakesTwo() {
        assertEquals(list("mark '~~'", "strike 'gone'", "mark '~~'"), found("~~gone~~"));
    }

    @Test
    public void codeKeepsItsSignsAsTheyAre() {
        assertEquals(list("mark '`'", "code 'code *not*'", "mark '`'"), found("a `code *not*` b"));
        assertEquals(list("mark '``'", "code 'a ` b'", "mark '``'"), found("``a ` b``"));
        assertEquals(NOTHING, found("a ` b"));
        assertEquals(list("mark '`'", "code 'code*'", "mark '`'"), found("*open and `code*`"));
    }

    @Test
    public void spoilers() {
        assertEquals(list("mark '>!'", "spoiler 'secret'", "mark '!<'"), found(">!secret!< rest"));
        assertEquals(
                list("mark '>!'", "spoiler 'a **b**'", "mark '**'", "bold 'b'", "mark '**'", "mark '!<'"),
                found("x >!a **b**!<"));
        assertEquals(NOTHING, found(">!never closed"));
    }

    @Test
    public void linksWithTheirAddressBehindThem() {
        assertEquals(
                list("mark '['", "link 'text'", "mark '](https://example.com/a_(b))'"),
                found("[text](https://example.com/a_(b)) and [not a link] and [x] (y)"));
        assertEquals(
                list("mark '['", "link 'https://example.com'", "mark '](https://example.com)'"),
                found("[https://example.com](https://example.com)"));
    }

    @Test
    public void addressesAndNamesBecomeLinksByThemselves() {
        assertEquals(
                list("link 'https://example.com/a_b'", "link 'r/news'", "link '/u/some-one'"),
                found("see https://example.com/a_b, r/news and /u/some-one or and/or x/r/yz, http:// r/x"));
    }

    @Test
    public void superscriptForAWordOrForWhatIsInParentheses() {
        assertEquals(
                list("mark '^'", "super '2'", "mark '^('", "super 'two words'", "mark ')'"),
                found("x^2 and ^(two words) end"));
        assertEquals(NOTHING, found("a ^ b"));
    }

    @Test
    public void headings() {
        assertEquals(list("mark '# '", "h1 'Title'"), found("# Title"));
        assertEquals(list("mark '## '", "h2 'Two'", "mark '##'"), found("## Two ##"));
        assertEquals(list("mark '###### '", "h6 'Six *six*'", "mark '*'", "italic 'six'", "mark '*'"),
                found("###### Six *six*"));
        assertEquals(NOTHING, found("#hashtag"));
        assertEquals(NOTHING, found("####### seven"));
        assertEquals(list("mark '# '", "h1 'C#'"), found("# C#"));
    }

    @Test
    public void quotes() {
        assertEquals(
                list("mark '>'", "quote 'quoted *text*'", "mark '*'", "italic 'text'", "mark '*'"),
                found("> quoted *text*\nplain"));
        assertEquals(list("mark '>'", "quote 'one'", "mark '>'", "quote 'two'"), found(">one\n> two"));
    }

    @Test
    public void theSignOfAListIsNotTheBeginningOfItalics() {
        assertEquals(NOTHING, found("* one\n* two\n+ three\n- four\n1. five\n2) six"));
        assertEquals(
                list("mark '*'", "italic 'one'", "mark '*'", "mark '**'", "bold '3'", "mark '**'"),
                found("- *one*\n* two\n1. three **3**"));
    }

    @Test
    public void rulesAcrossThePage() {
        assertEquals(list("mark '---'", "mark '* * *'"), found("above\n\n---\n\n* * *\nbelow"));
    }

    @Test
    public void codeBetweenFences() {
        assertEquals(
                list("mark '```java'", "code 'int *a* = 1;'", "mark '```'", "mark '*'", "italic 'x'", "mark '*'"),
                found("```java\nint *a* = 1;\n\n```\nafter *x*"));
        assertEquals(list("mark '~~~'", "code 'code **x**'"), found("~~~\ncode **x**"));
    }

    @Test
    public void codeByFourSpacesButNotInTheMiddleOfAParagraph() {
        assertEquals(list("code 'code *x*'"), found("words\n\n    code *x*\n\nafter"));
        assertEquals(list("mark '*'", "italic 'x'", "mark '*'"), found("words\n    still words *x*"));
    }

    @Test
    public void aBackslashTakesTheMeaningFromASign() {
        assertEquals(list("mark '\\'", "mark '\\'", "mark '\\'"), found("\\*not italic\\* and \\\\ and a\\b"));
    }

    @Test
    public void whatBeginsOnOneLineMayEndOnTheNextButNotBehindAnEmptyOne() {
        assertEquals(list("mark '*'", "italic 'one\ntwo'", "mark '*'"), found("*one\ntwo*"));
        assertEquals(NOTHING, found("*one\n\ntwo*"));
    }

    @Test
    public void whatIsNoTextOrTooLongIsLeftAlone() {
        assertTrue(Markdown.scan(null).isEmpty());
        StringBuilder words = new StringBuilder();
        while (words.length() <= Markdown.LONGEST) words.append("*a* ");
        assertTrue(Markdown.scan(words).isEmpty());
        assertEquals(3, Markdown.scan(words.substring(0, 3)).size());
    }

    @Test
    public void whateverIsTypedEveryPieceFoundLiesInsideTheText() {
        String signs = "*_~`>!<[]()^#\\-+ \n\t1.ab/r:hps";
        Random random = new Random(20261219L);
        for (int round = 0; round < 20_000; round++) {
            StringBuilder text = new StringBuilder();
            int length = random.nextInt(48);
            for (int i = 0; i < length; i++) text.append(signs.charAt(random.nextInt(signs.length())));
            for (Markdown.Span span : Markdown.scan(text)) {
                assertTrue(text + ": " + span, span.start >= 0 && span.start < span.end && span.end <= text.length());
                assertTrue(text + ": " + span, span.kind >= 0 && span.kind < KINDS.length);
            }
        }
    }
}
