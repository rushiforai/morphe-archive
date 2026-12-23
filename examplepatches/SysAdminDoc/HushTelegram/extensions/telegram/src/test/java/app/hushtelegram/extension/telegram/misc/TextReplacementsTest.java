/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Typeface;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Selection;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.URLSpan;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.shared.SettingsContextRule;

/** Text replacements, typed the way a keyboard types: through the editor's own input connection. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TextReplacementsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Telegram's message bar, as far as the box can tell. */
    private static final class Bar extends FrameLayout {
        Bar(Context context) {
            super(context);
        }
    }

    private EditText box;
    private InputConnection keyboard;

    @Before public void setUp() {
        clear();
        MessageBox.holders = parent -> parent instanceof Bar ? MessageBox.MESSAGE : MessageBox.OTHER;
        Settings.TEXT_REPLACEMENTS.save(true);
        Settings.TEXT_REPLACEMENT_LIST.save("omw -> On my way\nbrb -> be right back\nbr -> best regards\n:) -> \uD83D\uDE42\n"
                + "adr -> 1 Main St\\nVenice\n\u0634 -> \u0634\u0643\u0631\u0627");
        box = box(true);
        keyboard = keyboard(box);
    }

    @After public void tearDown() {
        clear();
    }

    private static void clear() {
        Settings.TEXT_REPLACEMENTS.resetToDefault();
        Settings.TEXT_REPLACEMENT_LIST.resetToDefault();
        HookStatus.clear();
    }

    private static EditText box(boolean inMessageBar) {
        Context context = RuntimeEnvironment.getApplication();
        EditText made = new EditText(context);
        made.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        MessageBox.made(made);
        FrameLayout row = new FrameLayout(context);
        row.addView(made);
        FrameLayout bar = inMessageBar ? new Bar(context) : new FrameLayout(context);
        bar.addView(row);
        return made;
    }

    private static InputConnection keyboard(EditText box) {
        return box.onCreateInputConnection(new EditorInfo());
    }

    private static void settle() {
        ShadowLooper.idleMainLooper();
    }

    /** Types [text] a key at a time, with the looper running between keys. */
    private void type(String text) {
        for (int at = 0; at < text.length(); ) {
            int next = text.offsetByCodePoints(at, 1);
            keyboard.commitText(text.substring(at, next), 1);
            settle();
            at = next;
        }
    }

    private void backspace() {
        keyboard.deleteSurroundingText(1, 0);
        settle();
    }

    private String text() {
        return box.getText().toString();
    }

    private void start(String text) {
        box.setText(text);
        Selection.setSelection(box.getText(), box.length());
        settle();
    }

    @Test public void aShortTextTurnsIntoTheLongerOneAtASpaceANewLineOrPunctuation() {
        for (String after : new String[] {" ", "\n", ".", ",", "!", "?", ")", ":", "\u061F", "\u3002"}) {
            start("");
            type("ok brb");
            assertEquals("not before the word ends", "ok brb", text());
            type(after);
            assertEquals("ok be right back" + after, text());
            assertEquals("the cursor stays after what was typed", box.length(), box.getSelectionEnd());
        }
        assertTrue(HookStatus.report().toString().contains("text replacement"));
    }

    @Test public void theLongestShortTextWinsAndACapitalFirstCarriesOver() {
        type("br ");
        assertEquals("best regards ", text());
        start("");
        type("Brb ");
        assertEquals("Be right back ", text());
        start("");
        type("BRB ");
        assertEquals("only the first letter's case is let go", "BRB ", text());
        start("");
        type("adr ");
        assertEquals("1 Main St\nVenice ", text());
    }

    @Test public void onlyAWordOfItsOwnIsReplaced() {
        for (String typed : new String[] {"xbrb ", "4brb ", "_brb ", "@brb ", "/brb ", "#brb ", "$brb ", "e\u0301brb ", "a-brb ", "*brb "}) {
            start("");
            type(typed);
            assertEquals(typed, text());
        }
        for (String before : new String[] {"(", "\"", "\u00AB", "\uD83D\uDE00", "\u2764\uFE0F", "\u00A0", "\n"}) {
            start("");
            type(before + "brb ");
            assertEquals(before + "be right back ", text());
        }
    }

    @Test public void emojiAndRightToLeftTextAreSafe() {
        type("hi :)");
        assertEquals("hi :)", text());
        type(" ");
        assertEquals("hi \uD83D\uDE42 ", text());
        start("\u0645\u0631\u062D\u0628\u0627 ");
        type("\u0634\u060C");
        assertEquals("\u0645\u0631\u062D\u0628\u0627 \u0634\u0643\u0631\u0627\u060C", text());
        // Between two emoji of one text, neither is split.
        start("\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67");
        type("brb ");
        assertEquals("\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67be right back ", text());
    }

    @Test public void linksCodeCommandsAndMentionsAreLeftAlone() {
        for (String typed : new String[] {"https://x.com/a?brb ", "www.x.com,brb ", "x.com?brb ", "`brb ", "```\nbrb ", "`a` `brb "}) {
            start("");
            type(typed);
            assertEquals(typed, text());
        }
        start("");
        type("`a` brb ");
        assertEquals("closed code is over", "`a` be right back ", text());
        for (Object style : new Object[] {new URLSpan("tg://user?id=1"), new TypefaceSpan("monospace")}) {
            start("brb");
            box.getText().setSpan(style, 0, 3, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
            type(" ");
            assertEquals(style.getClass().getSimpleName(), "brb ", text());
        }
    }

    @Test public void anAddressTypedAfterADotGetsItsShortTextBack() {
        type("br.");
        assertEquals("best regards.", text());
        type("c");
        assertEquals("br.c", text());
        type("om/brb ");
        assertEquals("br.com/brb ", text());
        // A sentence that goes on after a space keeps the longer text.
        start("");
        type("br. C");
        assertEquals("best regards. C", text());
    }

    @Test public void styledTextKeepsItsStyle() {
        start("so brb");
        StyleSpan bold = new StyleSpan(Typeface.BOLD);
        box.getText().setSpan(bold, 3, 6, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        type(" ");
        assertEquals("so be right back ", text());
        assertEquals(3, box.getText().getSpanStart(bold));
        assertEquals(16, box.getText().getSpanEnd(bold));
    }

    @Test public void theKeyboardFinishesTheWordFirst() {
        keyboard.setComposingText("brb", 1);
        settle();
        assertEquals("brb", text());
        // A keyboard that still holds the word keeps it, space and all.
        keyboard.setComposingText("brb ", 1);
        settle();
        assertEquals("brb ", text());
        // The usual one lets go of the word with the space.
        start("");
        keyboard.setComposingText("brb", 1);
        keyboard.commitText("brb ", 1);
        assertEquals("nothing moves under the keyboard's own edit", "brb ", text());
        settle();
        assertEquals("be right back ", text());
        start("");
        keyboard.beginBatchEdit();
        keyboard.setComposingText("brb", 1);
        keyboard.finishComposingText();
        keyboard.commitText(" ", 1);
        keyboard.endBatchEdit();
        settle();
        assertEquals("be right back ", text());
    }

    @Test public void backspaceRightAfterPutsTheTypedTextBackAndLeavesItAlone() {
        type("ok brb ");
        assertEquals("ok be right back ", text());
        backspace();
        assertEquals("ok brb ", text());
        assertEquals(7, box.getSelectionEnd());
        backspace();
        assertEquals("ok brb", text());
        type(" ");
        assertEquals("the word that was put back stays", "ok brb ", text());
        type("brb ");
        assertEquals("typed again it's a new word", "ok brb be right back ", text());
        // Anything in between makes Backspace a plain Backspace again.
        type("a");
        backspace();
        backspace();
        assertEquals("ok brb be right back", text());
    }

    @Test public void pastedRestoredAndEditedTextIsNeverTouched() {
        keyboard.commitText("brb brb ", 1);
        settle();
        assertEquals("brb brb ", text());
        start("brb ");
        assertEquals("brb ", text());
        start("");
        box.getText().append("brb").append(" and more ");
        settle();
        assertEquals("brb and more ", text());
    }

    @Test public void aWordThatIsGoneByThenIsLeftAlone() {
        type("br");
        keyboard.commitText("b", 1);
        keyboard.commitText(" ", 1);
        // Sent before the swap's turn came: the box is empty.
        box.setText("");
        settle();
        assertEquals("", text());
    }

    @Test public void aBoxTooShortForTheLongerTextKeepsTheShortOne() {
        box.setFilters(new InputFilter[] {new InputFilter.LengthFilter(10)});
        type("ok brb ");
        assertEquals("ok brb ", text());
        backspace();
        assertEquals("ok brb", text());
    }

    @Test public void offOrInAnotherFieldNothingHappens() {
        Settings.TEXT_REPLACEMENTS.save(false);
        type("brb ");
        assertEquals("brb ", text());
        Settings.TEXT_REPLACEMENTS.save(true);
        EditText name = box(false);
        keyboard(name).commitText("brb", 1);
        keyboard(name).commitText(" ", 1);
        settle();
        assertEquals("a group's name is no message", "brb ", name.getText().toString());
        Settings.TEXT_REPLACEMENT_LIST.save("");
        start("");
        type("brb ");
        assertEquals("brb ", text());
        assertFalse(HookStatus.report().toString().contains("text replacement"));
    }

    @Test public void switchedOffAfterASwapBackspaceIsPlain() {
        type("brb ");
        Settings.TEXT_REPLACEMENTS.save(false);
        backspace();
        assertEquals("be right back", text());
    }

    @Test public void theListKeepsWhatIsAReplacementAndCountsTheRest() {
        TextReplacements.Parsed list = TextReplacements.parse("omw->On my way\n  brb   ->  be right back \n\nnothing here\n"
                + "OMW -> again\n-> -> \u2192\na -> a\n/cmd -> x\n@me -> x\n#tag -> x\nx.com -> y\n`x` -> y\n"
                + "path -> C:\\\\temp\\nnext\\q\n" + "much too long a short text to be one here".replace(' ', '_') + " -> x");
        assertEquals("omw -> On my way\nbrb -> be right back\n-> -> \u2192\npath -> C:\\\\temp\\nnext\\\\q", list.text());
        assertEquals("C:\\temp\nnext\\q", list.rules.get(3).to);
        assertEquals(9, list.skipped);
        assertTrue(TextReplacements.allowed(list.text()));
        assertTrue("an empty list is one", TextReplacements.allowed(""));
        for (String bad : new String[] {null, "omw->x", "omw -> x\n", "omw -> x\nnope", "omw -> x\nOmw -> y"}) {
            assertFalse(String.valueOf(bad), TextReplacements.allowed(bad));
        }
        StringBuilder long200 = new StringBuilder();
        for (int at = 0; at < 201; at++) long200.append("w").append(at).append(" -> x\n");
        assertEquals(TextReplacements.MAX_RULES, TextReplacements.parse(long200.toString()).rules.size());
        assertEquals(1, TextReplacements.parse(long200.toString()).skipped);
        assertEquals("a longer text has its limit too", 0,
                TextReplacements.parse("a -> " + new String(new char[1_001]).replace('\0', 'b')).rules.size());
    }
}
