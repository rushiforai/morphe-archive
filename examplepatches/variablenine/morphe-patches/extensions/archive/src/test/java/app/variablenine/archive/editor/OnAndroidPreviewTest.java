package app.variablenine.archive.editor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;

/**
 * The preview on the simulated Android: which text gets the marks of how it will be
 * drawn, which marks, and that every other text goes back as it came. The app's editor is
 * stood in for by things that say of themselves what Compose's classes say. What a real
 * phone draws from these marks inside the app's editor, this cannot tell.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidPreviewTest {

    /** Says of itself what Compose's value of a text field says. */
    private static Object value(final String text) {
        return new Object() {
            @Override
            public String toString() {
                return "TextFieldValue(text='" + text + "', selection=TextRange(0, 0), composition=null)";
            }
        };
    }

    /** Says of itself what Compose's state of a text field says, of the text it holds just then. */
    private static final class State {
        String text;

        State(String text) {
            this.text = text;
        }

        @Override
        public String toString() {
            return "TextFieldState(selection=TextRange(0, 0), text=\"" + text + "\")";
        }
    }

    /** The marks on a text, each with what it is and the letters it lies on, from the front to the end. */
    private static List<String> marks(CharSequence text) {
        List<String> out = new ArrayList<>();
        if (!(text instanceof Spanned)) return out;
        Spanned spanned = (Spanned) text;
        for (Object span : spanned.getSpans(0, text.length(), Object.class)) {
            String what = span.getClass().getSimpleName();
            if (span instanceof StyleSpan) {
                what = ((StyleSpan) span).getStyle() == Typeface.BOLD ? "bold" : "italic";
            } else if (span instanceof ForegroundColorSpan) {
                int color = ((ForegroundColorSpan) span).getForegroundColor();
                what = color == Preview.GREY ? "grey" : color == Preview.BLUE ? "blue" : "colour";
            } else if (span instanceof RelativeSizeSpan) {
                what = "size " + ((RelativeSizeSpan) span).getSizeChange();
            }
            int start = spanned.getSpanStart(span);
            out.add(String.format("%03d %s '%s'", start, what, text.subSequence(start, spanned.getSpanEnd(span))));
        }
        Collections.sort(out);
        return out;
    }

    private static List<String> list(String... marks) {
        return Arrays.asList(marks);
    }

    @Before
    public void setUp() {
        Preview.reset();
        SwitchesTesting.restore();
    }

    @After
    public void tearDown() {
        Preview.reset();
        SwitchesTesting.restore();
    }

    @Test
    public void theCommentBeingWrittenIsDrawnTheWayItWillComeOut() {
        String text = "**bold** and *it*";
        Preview.value(value(text));

        CharSequence drawn = Preview.styled(text);

        assertNotSame(text, drawn);
        assertEquals("not a letter is changed", text, drawn.toString());
        assertEquals(
                list("000 grey '**'", "002 bold 'bold'", "006 grey '**'", "013 grey '*'", "014 italic 'it'",
                        "016 grey '*'"),
                marks(drawn));
    }

    @Test
    public void noOtherTextIsTouched() {
        Preview.value(value("**mine**"));

        String other = "**somebody else's**";
        String longer = "**mine** ";
        assertSame(other, Preview.styled(other));
        assertSame(longer, Preview.styled(longer));
        assertNull(Preview.styled(null));
    }

    @Test
    public void aCommentWithoutAnySignGoesBackAsItCame() {
        String text = "Just words, and a > b.";
        Preview.value(value(text));

        assertSame(text, Preview.styled(text));
    }

    @Test
    public void nothingIsDrawnDifferentlyBeforeAnEditorWasSeen() {
        String text = "**bold**";

        assertSame(text, Preview.styled(text));
    }

    @Test
    public void switchedOffInTheSettingsNothingIsDrawnDifferently() {
        String text = "**bold**";
        Preview.value(value(text));
        SwitchesTesting.off(Switch.PREVIEW);

        assertSame(text, Preview.styled(text));
    }

    @Test
    public void anEditorThatKeepsItsTextInOnePlaceIsAskedEachTime() {
        State state = new State("*a*");
        Preview.state(state);
        Preview.state(state);
        assertEquals(list("000 grey '*'", "001 italic 'a'", "002 grey '*'"), marks(Preview.styled("*a*")));

        state.text = "*b* c";

        String before = "*a*";
        assertSame("what was written before is the editor's no more", before, Preview.styled(before));
        assertEquals(list("000 grey '*'", "001 italic 'b'", "002 grey '*'"), marks(Preview.styled("*b* c")));
    }

    @Test
    public void bothKindsOfEditorAreKnownAtOnce() {
        Preview.value(value("~~one~~"));
        Preview.state(new State("^two"));

        assertEquals(3, marks(Preview.styled("~~one~~")).size());
        assertEquals(3, marks(Preview.styled("^two")).size());
    }

    @Test
    public void aTextThatHoldsTheWordsThatStandAroundItIsStillReadWhole() {
        String inValue = "it's', selection= **x**";
        Preview.value(value(inValue));
        assertEquals(list("018 grey '**'", "020 bold 'x'", "021 grey '**'"), marks(Preview.styled(inValue)));

        String inState = "say \", text=\"hi\") *x*";
        Preview.state(new State(inState));
        assertEquals(list("018 grey '*'", "019 italic 'x'", "020 grey '*'"), marks(Preview.styled(inState)));
    }

    @Test
    public void whatSaysSomethingElseOfItselfIsNoEditor() {
        String text = "**bold**";

        Preview.value(text);
        Preview.state(text);
        assertSame(text, Preview.styled(text));

        Preview.value(null);
        Preview.state(null);
        assertSame(text, Preview.styled(text));

        Preview.value(new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("not now");
            }
        });
        assertSame("the app draws its text as it would without this", text, Preview.styled(text));

        assertNull(Preview.valueText("TextFieldValue(text=abc)"));
        assertNull(Preview.valueText(null));
        assertNull(Preview.stateText("TextFieldState(selection=TextRange(0, 0))"));
        assertNull(Preview.stateText("TextFieldState(selection=TextRange(0, 0), text=\"abc"));
        assertEquals("", Preview.valueText("TextFieldValue(text='', selection=TextRange(0, 0), composition=null)"));
        assertEquals("", Preview.stateText("TextFieldState(selection=TextRange(0, 0), text=\"\")"));
    }

    @Test
    public void aTextThatCarriesMarksAlreadyKeepsThem() {
        String text = "_it_ is";
        Preview.value(value(text));

        SpannableString marked = new SpannableString(text);
        marked.setSpan(new UnderlineSpan(), 5, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        List<String> expected =
                list("000 grey '_'", "001 italic 'it'", "003 grey '_'", "005 UnderlineSpan 'is'");
        SpannedString fixed = new SpannedString(marked);
        assertEquals(expected, marks(Preview.styled(marked)));

        CharSequence drawn = Preview.styled(fixed);
        assertNotSame(fixed, drawn);
        assertEquals(expected, marks(drawn));
        assertEquals(text, drawn.toString());
    }

    @Test
    public void everyKindHasALookOfItsOwn() {
        String text = "# Head\n> quoted\n`code` ~~gone~~ >!hidden!< x^up [words](address) r/news";
        Preview.value(value(text));

        CharSequence drawn = Preview.styled(text);

        assertEquals(text, drawn.toString());
        TreeSet<String> looks = new TreeSet<>();
        for (String mark : marks(drawn)) looks.add(mark.substring(4, mark.indexOf(" '")));
        assertEquals(
                new TreeSet<>(Arrays.asList("BackgroundColorSpan", "QuoteSpan", "StrikethroughSpan",
                        "SuperscriptSpan", "TypefaceSpan", "UnderlineSpan", "blue", "bold", "grey", "size 0.8",
                        "size 1.5")),
                looks);
        assertTrue(marks(drawn).contains("002 size 1.5 'Head'"));
        assertTrue(marks(drawn).contains("009 QuoteSpan 'quoted'"));
        assertTrue(marks(drawn).contains("065 blue 'r/news'"));
    }

    @Test
    public void headingsGrowSmallerDownToTheSixth() {
        String text = "## Two\n###### Six";
        Preview.value(value(text));

        assertEquals(
                list("000 grey '## '", "003 bold 'Two'", "003 size 1.35 'Two'", "007 grey '###### '",
                        "014 bold 'Six'"),
                marks(Preview.styled(text)));
    }

    @Test
    public void aTextOfOneLetterOrOneTooLongForACommentIsLeftAlone() {
        String one = "*";
        Preview.value(value(one));
        assertSame(one, Preview.styled(one));

        StringBuilder words = new StringBuilder();
        while (words.length() <= Markdown.LONGEST) words.append("*a* ");
        String tooLong = words.toString();
        Preview.value(value(tooLong));
        assertSame(tooLong, Preview.styled(tooLong));
    }
}
