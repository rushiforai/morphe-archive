package app.hushmessenger.extension;

import android.app.Application;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import java.util.Collections;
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
import static org.robolectric.Shadows.shadowOf;

/** Hide the keyboard after you send and Thicker cursor in the message box, on a chat's box (#224). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class ComposerBoxTest {
    private Application app;
    private ActivityController<EnterSendsTest.Chat> screen;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        on("", false, false);
    }

    @After public void tidy() {
        if (screen != null) screen.pause().stop().destroy();
        EnterSends.resetForTests();
        ComposerBox.resetForTests();
        Settings.preferences.edit().clear().commit();
    }

    /** The two switches, in [state]: "", "paused", "safe" or "missing". */
    private void on(String state, boolean keyboard, boolean cursor) {
        Settings.initialize(app);
        Settings.preferences.edit().clear().putBoolean(ComposerBox.KEYBOARD, keyboard).putBoolean(ComposerBox.CURSOR, cursor)
            .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(app);
        if (state.equals("missing")) Settings.installed = Collections.emptySet();
        EnterSends.resetForTests();
        ComposerBox.resetForTests();
    }

    /** A chat opened through the chat fragment's view handover, with its box focused and the keyboard up. */
    private EnterSendsTest.Chat opened() {
        screen = Robolectric.buildActivity(EnterSendsTest.Chat.class).setup();
        EnterSendsTest.Chat chat = screen.get();
        ChatJump.chatShown(new Object(), chat.chat);
        chat.box.requestFocus();
        keyboard().showSoftInput(chat.box, 0);
        return chat;
    }

    private InputMethodManager keyboard() {
        return (InputMethodManager) app.getSystemService(Context.INPUT_METHOD_SERVICE);
    }

    private void sent() {
        Settings.noteMessageSent(new Object(), new Object());
        shadowOf(Looper.getMainLooper()).idle();
    }

    @Test public void theKeyboardClosesOnceAMessageGoes() {
        on("", true, false);
        opened();
        assertTrue(shadowOf(keyboard()).isSoftInputVisible());
        sent();
        assertFalse(shadowOf(keyboard()).isSoftInputVisible());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void offPauseSafeModeAndAMissingControlLeaveTheKeyboardUp() {
        for (String state : new String[] {"off", "paused", "safe", "missing"}) {
            on(state.equals("off") ? "" : state, !state.equals("off"), false);
            opened();
            sent();
            assertTrue(state, shadowOf(keyboard()).isSoftInputVisible());
            screen.pause().stop().destroy();
            screen = null;
        }
    }

    @Test public void theSwitchesNeedNoSendWithEnterAndDontTurnItOn() {
        on("", true, true);
        EnterSendsTest.Chat chat = opened();
        chat.box.setText("Hello");
        chat.box.setSelection(5);
        chat.box.dispatchKeyEvent(new KeyEvent(0, 0, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0, 0, 7, 0, 0));
        chat.box.dispatchKeyEvent(new KeyEvent(0, 0, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER, 0, 0, 7, 0, 0));
        assertFalse(chat.actions.contains(EditorInfo.IME_ACTION_SEND));
        sent();
        assertFalse(shadowOf(keyboard()).isSoftInputVisible());
    }

    @Test public void theCursorIsThickerInTheAccentAndGoesBackWhenOff() {
        on("", false, true);
        screen = Robolectric.buildActivity(EnterSendsTest.Chat.class).setup();
        EnterSendsTest.Chat chat = screen.get();
        Drawable stock = Build.VERSION.SDK_INT >= 29 ? chat.box.getTextCursorDrawable() : null;
        ChatJump.chatShown(new Object(), chat.chat);
        chat.box.requestFocus();
        assertTrue(Settings.hookErrors.isEmpty());
        if (Build.VERSION.SDK_INT < 29) return;
        Drawable cursor = chat.box.getTextCursorDrawable();
        assertTrue(cursor instanceof GradientDrawable);
        assertEquals(Math.round(ComposerBox.CURSOR_WIDTH * app.getResources().getDisplayMetrics().density), cursor.getIntrinsicWidth());
        assertEquals(ChatDialogs.accent(), ((GradientDrawable) cursor).getColor().getDefaultColor());
        // With the switch off, the box gets Messenger's own cursor back the next time it takes the focus.
        Settings.preferences.edit().putBoolean(ComposerBox.CURSOR, false).commit();
        ((android.widget.FrameLayout) chat.chat.getParent()).getChildAt(1).requestFocus();
        chat.box.requestFocus();
        assertSame(stock, chat.box.getTextCursorDrawable());
        assertTrue(Settings.hookErrors.isEmpty());
    }
}
