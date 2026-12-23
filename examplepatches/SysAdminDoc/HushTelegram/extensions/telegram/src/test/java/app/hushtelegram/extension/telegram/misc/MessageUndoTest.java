/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.PopupMenu;

import java.time.Duration;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Undo and Redo in the message box's text menu, on a box that takes text the way Android's keyboard gives it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MessageUndoTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final MessageBox.Holders stock = MessageBox.holders;
    private int kind = MessageBox.MESSAGE;
    private Object place = "chat 1";
    private EditText box;
    private InputConnection keyboard;

    @Before public void setUp() {
        clear();
        MessageBox.holders = new MessageBox.Holders() {
            @Override public int kindOf(Object parent) {
                return kind;
            }

            @Override public Object placeOf(Object bar) {
                return place;
            }
        };
        Settings.MESSAGE_UNDO.save(true);
        Context context = RuntimeEnvironment.getApplication();
        box = new EditText(context);
        MessageBox.made(box);
        new FrameLayout(context).addView(box);
        keyboard = box.onCreateInputConnection(new EditorInfo());
    }

    @After public void clear() {
        MessageBox.holders = stock;
        Settings.MESSAGE_UNDO.resetToDefault();
        Settings.TEXT_REPLACEMENTS.resetToDefault();
        Settings.TEXT_REPLACEMENT_LIST.resetToDefault();
        PauseForTests.resume();
    }

    /** An open text menu, as far as its callback can tell. */
    private static final class Mode extends ActionMode {
        boolean finished;

        @Override public void setTitle(CharSequence title) {}
        @Override public void setTitle(int title) {}
        @Override public void setSubtitle(CharSequence subtitle) {}
        @Override public void setSubtitle(int subtitle) {}
        @Override public void setCustomView(View view) {}
        @Override public void invalidate() {}
        @Override public void finish() {
            finished = true;
        }
        @Override public Menu getMenu() {
            return null;
        }
        @Override public CharSequence getTitle() {
            return null;
        }
        @Override public CharSequence getSubtitle() {
            return null;
        }
        @Override public View getCustomView() {
            return null;
        }
        @Override public MenuInflater getMenuInflater() {
            return null;
        }
    }

    private void type(String text) {
        for (int i = 0; i < text.length(); i++) keyboard.commitText(text.substring(i, i + 1), 1);
        ShadowLooper.idleMainLooper();
    }

    private Menu menu(ActionMode.Callback callback) {
        Menu menu = new PopupMenu(box.getContext(), box).getMenu();
        assertTrue("Telegram's own menu always opens", callback.onCreateActionMode(new Mode(), menu));
        assertTrue(callback.onPrepareActionMode(new Mode(), menu));
        return menu;
    }

    private Menu menu() {
        return menu(box.getCustomInsertionActionModeCallback());
    }

    private boolean tap(int id) {
        MenuItem item = menu().findItem(id);
        if (item == null) return false;
        Mode mode = new Mode();
        assertTrue(box.getCustomInsertionActionModeCallback().onActionItemClicked(mode, item));
        assertTrue("the menu closes", mode.finished);
        ShadowLooper.idleMainLooper();
        return true;
    }

    private boolean undo() {
        return tap(MessageUndo.UNDO);
    }

    private boolean redo() {
        return tap(MessageUndo.REDO);
    }

    private String text() {
        return box.getText().toString();
    }

    @Test public void eachWordIsAStepAndRedoGoesBackThroughThem() {
        assertNull("nothing typed yet", menu().findItem(MessageUndo.UNDO));
        type("see you at five");
        assertTrue(undo());
        assertEquals("see you at ", text());
        assertEquals("the cursor is where the text changed", 11, box.getSelectionStart());
        assertTrue(undo());
        assertTrue(undo());
        assertEquals("see ", text());
        assertTrue(redo());
        assertEquals("see you ", text());
        type("all");
        assertNull("typing on ends what Redo had", menu().findItem(MessageUndo.REDO));
        assertTrue(undo());
        assertTrue(undo());
        assertTrue(undo());
        assertEquals("", text());
        assertNull(menu().findItem(MessageUndo.UNDO));
        assertTrue(redo());
        assertTrue(redo());
        assertTrue(redo());
        assertEquals("see you all", text());
        assertNull(menu().findItem(MessageUndo.REDO));
    }

    @Test public void aWordTheKeyboardIsStillComposingIsOneStepAndAStopStartsAnother() {
        for (String so : new String[] {"h", "he", "hel", "hello"}) keyboard.setComposingText(so, 1);
        keyboard.finishComposingText();
        ShadowSystemClock.advanceBy(Duration.ofMillis(MessageUndo.PAUSE_MS + 1));
        type("x");
        assertTrue(undo());
        assertEquals("hello", text());
        assertTrue(undo());
        assertEquals("", text());
    }

    @Test public void deletedTextReturnsInOneStepWithItsFormattingAndEmoji() {
        SpannableString pasted = new SpannableString("bold smile end");
        StyleSpan bold = new StyleSpan(Typeface.BOLD);
        StyleSpan smile = new StyleSpan(Typeface.ITALIC);
        pasted.setSpan(bold, 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        pasted.setSpan(smile, 5, 10, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        box.getText().insert(0, pasted);
        // Down to "bo": all of the smile goes, and half of the bold word.
        box.setSelection(10);
        keyboard.deleteSurroundingText(0, 4);
        for (int i = 0; i < 8; i++) keyboard.deleteSurroundingText(1, 0);
        assertEquals("bo", text());
        assertEquals(-1, box.getText().getSpanStart(smile));
        assertTrue(undo());
        assertEquals("both ways of deleting were one go", "bold smile end", text());
        Editable now = box.getText();
        assertEquals("0-4", now.getSpanStart(bold) + "-" + now.getSpanEnd(bold));
        assertEquals("5-10", now.getSpanStart(smile) + "-" + now.getSpanEnd(smile));
        // Formatting put on after typing goes away with an undo and returns with a redo.
        StyleSpan late = new StyleSpan(Typeface.BOLD);
        now.setSpan(late, 11, 14, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        assertTrue(undo());
        assertEquals("", text());
        assertTrue(redo());
        now = box.getText();
        assertEquals("bold smile end", text());
        assertEquals("11-14", now.getSpanStart(late) + "-" + now.getSpanEnd(late));
        assertEquals("0-4", now.getSpanStart(bold) + "-" + now.getSpanEnd(bold));
    }

    @Test public void aSentMessageReturnsInItsChatAndNowhereElse() {
        type("on my way");
        StyleSpan bold = new StyleSpan(Typeface.BOLD);
        box.getText().setSpan(bold, 3, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        box.setText("");
        assertTrue(undo());
        assertEquals("on my way", text());
        assertEquals("its formatting too", 3, box.getText().getSpanStart(bold));
        box.setText("");
        place = "chat 2";
        assertNull("another chat", menu().findItem(MessageUndo.UNDO));
        place = "chat 1";
        assertNull("and it's gone for good", menu().findItem(MessageUndo.UNDO));
        type("a");
        box.setText("");
        place = "chat 2";
        type("b");
        assertTrue(undo());
        assertEquals("only what this chat had typed after the move, if anything", "", text());
        assertNull(menu().findItem(MessageUndo.UNDO));
    }

    @Test public void aDraftNeverEndsUpInAMessageBeingEdited() {
        type("a draft");
        place = "chat 1, message 7";
        box.setText("the message");
        assertNull(menu().findItem(MessageUndo.UNDO));
        type("s");
        place = "chat 1";
        box.setText("");
        box.setText("a draft");
        assertNull("nor the message in the draft", menu().findItem(MessageUndo.UNDO));
        assertNull(menu().findItem(MessageUndo.REDO));
    }

    @Test public void aDraftThatComesBackIsNothingToUndoAndTheViewersBoxForgetsEachPhoto() {
        box.setText("a draft");
        assertNull(menu().findItem(MessageUndo.UNDO));
        type("!");
        assertTrue(undo());
        assertEquals("a draft", text());
        kind = MessageBox.VIEWER_CAPTION;
        type("?");
        box.setText("the next photo's caption");
        assertNull(menu().findItem(MessageUndo.UNDO));
        type(" more");
        assertTrue(undo());
        assertEquals("the next photo's caption", text().trim());
    }

    /** Telegram sets the whole text again to finish a mention or add an emoji; only what changed is the step. */
    @Test public void aFinishedMentionIsOneStep() {
        type("hi @bo");
        box.setText("hi Bob ");
        box.setSelection(7);
        assertTrue(undo());
        assertEquals("hi @bo", text());
        assertTrue(redo());
        assertEquals("hi Bob ", text());
        // Setting the same text again, as after an emoji from Telegram's panel, changes nothing.
        box.setText(box.getText());
        assertTrue(undo());
        assertEquals("hi @bo", text());
    }

    @Test public void oneEmojiIsNeverCutInHalf() {
        String happy = new String(Character.toChars(0x1F600));
        String grin = new String(Character.toChars(0x1F601));
        String heart = new String(Character.toChars(0x1F400));
        keyboard.commitText(happy, 1);
        box.getText().replace(0, 2, grin);
        assertTrue(undo());
        assertEquals("the same first half", happy, text());
        String other = "\ud83e" + happy.charAt(1);
        box.getText().replace(0, 2, other);
        assertTrue(undo());
        assertEquals("the same second half", happy, text());
        box.getText().replace(0, 2, heart);
        assertTrue(undo());
        assertTrue(redo());
        assertEquals(heart, text());
    }

    @Test public void offOrPausedTheMenuIsAndroidsOwnAndNothingIsRemembered() {
        type("before");
        for (boolean paused : new boolean[] {false, true}) {
            Settings.MESSAGE_UNDO.save(paused);
            if (paused) PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
            for (ActionMode.Callback callback : Arrays.asList(box.getCustomInsertionActionModeCallback(), box.getCustomSelectionActionModeCallback())) {
                Menu menu = menu(callback);
                assertEquals(0, menu.size());
                Mode mode = new Mode();
                assertFalse("Android handles its own", callback.onActionItemClicked(mode, menu.add(Menu.NONE, android.R.id.paste, 0, "Paste")));
                assertTrue("an old item is ours", callback.onActionItemClicked(mode, menu.add(Menu.NONE, MessageUndo.UNDO, 0, "Undo")));
                assertEquals("and does nothing", "before", text().substring(0, 6));
            }
            type("x");
        }
        PauseForTests.resume();
        assertNull("what was typed before and in between is forgotten", menu().findItem(MessageUndo.UNDO));
        type(" y");
        assertTrue(undo());
        assertEquals("beforexx", text().trim());
    }

    @Test public void boxesThatArentForMessagesHaveNoUndo() {
        kind = MessageBox.OTHER;
        type("a group's name");
        assertNull(menu().findItem(MessageUndo.UNDO));
    }

    @Test public void theItemsAreFirstAtTheCursorAndLastWithASelection() {
        type("one two");
        assertTrue(undo());
        Menu atCursor = new PopupMenu(box.getContext(), box).getMenu();
        atCursor.add(Menu.NONE, android.R.id.paste, 6, "Paste");
        box.getCustomInsertionActionModeCallback().onCreateActionMode(new Mode(), atCursor);
        assertEquals("[Undo, Redo, Paste]", titles(atCursor));
        // Telegram can start one menu twice.
        box.getCustomInsertionActionModeCallback().onCreateActionMode(new Mode(), atCursor);
        assertEquals("[Undo, Redo, Paste]", titles(atCursor));
        Menu selected = new PopupMenu(box.getContext(), box).getMenu();
        selected.add(Menu.NONE, android.R.id.copy, 5, "Copy");
        box.getCustomSelectionActionModeCallback().onCreateActionMode(new Mode(), selected);
        assertEquals("[Copy, Undo, Redo]", titles(selected));
    }

    private static String titles(Menu menu) {
        String[] titles = new String[menu.size()];
        for (int i = 0; i < titles.length; i++) titles[i] = String.valueOf(menu.getItem(i).getTitle());
        return Arrays.toString(titles);
    }

    @Test public void aReplacedWordIsAStepOfItsOwnAndUndoNeverSetsOneOff() {
        Settings.TEXT_REPLACEMENTS.save(true);
        Settings.TEXT_REPLACEMENT_LIST.save("omw -> On my way");
        type("omw ");
        assertEquals("On my way ", text());
        assertTrue(undo());
        assertEquals("omw ", text());
        // The space alone taken out and put back would look like typing it.
        keyboard.deleteSurroundingText(1, 0);
        ShadowLooper.idleMainLooper();
        assertTrue(undo());
        assertEquals("omw ", text());
    }

    @Test public void aBoxThatWontTakeTheTextBackForgetsTheRest() {
        type("one two three");
        box.setText("");
        box.setFilters(new InputFilter[] {new InputFilter.LengthFilter(5)});
        assertTrue(undo());
        assertEquals("what fits", "one t", text());
        assertNull(menu().findItem(MessageUndo.UNDO));
        assertNull(menu().findItem(MessageUndo.REDO));
        assertSame(box.getText(), box.getEditableText());
    }
}
