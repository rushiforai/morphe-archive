package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Send with Enter on a keyboard: a keyboard's Enter sends in a chat, Shift+Enter and the on-screen keyboard don't. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class EnterSendsTest {
    /** A device id a keyboard plugged in or paired gets. The on-screen keyboard's keys come from no device at all. */
    private static final int KEYBOARD = 7;

    /** A chat screen: the chat's view with its message box, which sends on the on-screen keyboard's Send action. */
    public static final class Chat extends Activity {
        FrameLayout chat;
        EditText box;
        final List<Integer> actions = new ArrayList<>();

        @Override protected void onCreate(Bundle state) {
            super.onCreate(state);
            FrameLayout root = new FrameLayout(this);
            chat = new FrameLayout(this);
            box = new EditText(this);
            box.setOnEditorActionListener((view, action, event) -> {
                actions.add(action);
                if (action != EditorInfo.IME_ACTION_SEND) return false;
                view.setText("");
                return true;
            });
            chat.addView(box);
            root.addView(chat);
            root.addView(new EditText(this));
            setContentView(root);
        }
    }

    private Application app;
    private ActivityController<Chat> screen;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        on(false, "");
        EnterSends.resetForTests();
    }

    @After public void tidy() {
        if (screen != null) screen.pause().stop().destroy();
        EnterSends.resetForTests();
        Settings.preferences.edit().clear().commit();
    }

    /** The switch on or off, in [state]: "", "paused", "safe" or "missing". */
    private void on(boolean on, String state) {
        Settings.initialize(app);
        Settings.preferences.edit().clear().putBoolean(EnterSends.KEY, on)
            .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(app);
        if (state.equals("missing")) Settings.installed = Collections.emptySet();
    }

    /** A chat opened through the chat fragment's view handover, with [words] typed and the box focused. */
    private Chat opened(String words) {
        screen = Robolectric.buildActivity(Chat.class).setup();
        Chat chat = screen.get();
        ChatJump.chatShown(new Object(), chat.chat);
        chat.box.requestFocus();
        chat.box.setText(words);
        chat.box.setSelection(words.length());
        return chat;
    }

    private static KeyEvent key(int action, int code, int meta, int device, int flags) {
        long now = SystemClock.uptimeMillis();
        return new KeyEvent(now, now, action, code, 0, meta, device, 0, flags);
    }

    /** One press of [code] with [meta] held, from [device]: down then up. Whether either was taken before the box. */
    private static boolean press(View box, int code, int meta, int device, int flags) {
        boolean down = box.dispatchKeyEvent(key(KeyEvent.ACTION_DOWN, code, meta, device, flags));
        boolean up = box.dispatchKeyEvent(key(KeyEvent.ACTION_UP, code, meta, device, flags));
        return down || up;
    }

    @Test public void aKeyboardsEnterSendsWhatsTyped() {
        on(true, "");
        Chat chat = opened("Hello");
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
        assertEquals(List.of(EditorInfo.IME_ACTION_SEND), chat.actions);
        assertEquals("", chat.box.getText().toString());
        // The number pad's Enter too, once something new is typed.
        chat.box.setText("Again");
        press(chat.box, KeyEvent.KEYCODE_NUMPAD_ENTER, 0, KEYBOARD, 0);
        assertEquals(List.of(EditorInfo.IME_ACTION_SEND, EditorInfo.IME_ACTION_SEND), chat.actions);
    }

    @Test public void shiftEnterStartsANewLine() {
        on(true, "");
        Chat chat = opened("Hello");
        press(chat.box, KeyEvent.KEYCODE_ENTER, KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON, KEYBOARD, 0);
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        // The box gets the key as it always did. Robolectric's key map gives Shift+Enter no character of its own, so
        // what's checked is that the words stayed.
        assertTrue(chat.box.getText().toString().startsWith("Hello"));
    }

    @Test public void theOnScreenKeyboardsEnterIsLeftAlone() {
        on(true, "");
        Chat chat = opened("Hello");
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KeyCharacterMap.VIRTUAL_KEYBOARD,
            KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE);
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        assertEquals("Hello\n", chat.box.getText().toString());
        // A key from no device counts only while Android says a keyboard is plugged in or paired.
        chat.box.setText("Hello");
        chat.box.setSelection(5);
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0);
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        Configuration keyboard = new Configuration(app.getResources().getConfiguration());
        keyboard.keyboard = Configuration.KEYBOARD_QWERTY;
        keyboard.hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_NO;
        KeyEvent plugged = key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0);
        assertFalse(EnterSends.physical(chat.box, plugged));
        chat.box.getResources().updateConfiguration(keyboard, null);
        assertTrue(EnterSends.physical(chat.box, plugged));
    }

    @Test public void offPauseSafeModeAndAMissingControlKeepMessengersEnter() {
        for (String state : new String[] {"off", "paused", "safe", "missing"}) {
            on(!state.equals("off"), state.equals("off") ? "" : state);
            EnterSends.resetForTests();
            Chat chat = opened("Hello");
            press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
            assertFalse(state, chat.actions.contains(EditorInfo.IME_ACTION_SEND));
            assertEquals(state, "Hello\n", chat.box.getText().toString());
            screen.pause().stop().destroy();
            screen = null;
        }
    }

    @Test public void pausingAfterTheChatOpenedGivesEnterBack() {
        on(true, "");
        Chat chat = opened("Hello");
        Settings.preferences.edit().putBoolean("paused", true).commit();
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        assertEquals("Hello\n", chat.box.getText().toString());
    }

    @Test public void anEmptyBoxAndOtherKeysAreLeftToMessenger() {
        on(true, "");
        Chat chat = opened("  ");
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        chat.box.setText("Hi");
        chat.box.setSelection(2);
        press(chat.box, KeyEvent.KEYCODE_A, 0, KEYBOARD, 0);
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        assertEquals("Hia", chat.box.getText().toString());
    }

    @Test public void holdingEnterSendsOnceAndAddsNoNewLines() {
        on(true, "");
        Chat chat = opened("Hello");
        long now = SystemClock.uptimeMillis();
        assertTrue(chat.box.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0, 0, KEYBOARD, 0)));
        for (int repeat = 1; repeat <= 3; repeat++)
            assertTrue(chat.box.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, repeat, 0, KEYBOARD, 0)));
        assertTrue(chat.box.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER, 0, 0, KEYBOARD, 0)));
        assertEquals(List.of(EditorInfo.IME_ACTION_SEND), chat.actions);
        assertEquals("", chat.box.getText().toString());
    }

    @Test public void aBoxOutsideTheChatIsLeftAlone() {
        on(true, "");
        Chat chat = opened("Hello");
        EditText other = (EditText) ((FrameLayout) chat.chat.getParent()).getChildAt(1);
        other.requestFocus();
        other.setText("Search");
        other.setSelection(6);
        press(other, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
        assertEquals("Search\n", other.getText().toString());
    }

    @Test public void aKeyListenerMessengerSetKeepsEveryKeyOursLeaves() {
        on(true, "");
        screen = Robolectric.buildActivity(Chat.class).setup();
        Chat chat = screen.get();
        List<Integer> theirs = new ArrayList<>();
        chat.box.setOnKeyListener((view, code, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN) theirs.add(code);
            return false;
        });
        ChatJump.chatShown(new Object(), chat.chat);
        chat.box.requestFocus();
        chat.box.setText("Hello");
        chat.box.setSelection(5);
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
        assertEquals(List.of(EditorInfo.IME_ACTION_SEND), chat.actions);
        chat.box.setText("Hi");
        chat.box.setSelection(2);
        press(chat.box, KeyEvent.KEYCODE_ENTER, KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON, KEYBOARD, 0);
        assertEquals("Shift+Enter still reaches Messenger's listener", List.of(KeyEvent.KEYCODE_ENTER), theirs);
        // Focus coming back doesn't wrap our listener in another one.
        chat.chat.requestFocus();
        chat.box.requestFocus();
        Settings.preferences.edit().putBoolean(EnterSends.KEY, false).commit();
        press(chat.box, KeyEvent.KEYCODE_ENTER, 0, KEYBOARD, 0);
        assertEquals(List.of(KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_ENTER), theirs);
    }
}
