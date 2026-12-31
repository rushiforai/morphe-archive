package app.hushmessenger.extension;

import android.content.res.Configuration;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Send with Enter on a keyboard. In a chat, the Enter key of a keyboard that's plugged in or paired sends the words in
 * the message box, and Shift+Enter still starts a new line. The box of 591's chats sends only on the on-screen
 * keyboard's Send action and takes Enter as a new line; Messenger's own Enter-sends rule is only in its older chat box.
 * Here Enter hands the box that same Send action, so the words go the way a tap on Send takes them. The on-screen
 * keyboard's Enter, an empty box, Off, Pause and safe mode keep Messenger's own behavior.
 *
 * No hook of its own: the chat fragment's view handover Jump to uses tells it a chat opened, and a box in that view gets
 * a key listener of ours as it takes the focus. One Messenger already put there keeps getting every key ours leaves.
 * The same focus watch hands the box to [ComposerBox], for the keyboard and cursor switches under this one.
 */
public final class EnterSends {
    static final String KEY = "enter_sends";
    /** Chat views whose focus is watched already. */
    private static final Map<View, Boolean> chats = Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicBoolean LISTENER_LOGGED = new AtomicBoolean();

    private EnterSends() {}

    /** Forgets every chat, for the tests. */
    static void resetForTests() {
        chats.clear();
        LISTENER_LOGGED.set(false);
    }

    /**
     * From the chat fragment's view handover. While the chat's view is on screen, whichever box in it takes the focus
     * gets the key listener. A chat opened while the switch was off is watched from the next time it opens. The watch
     * also runs for [ComposerBox]'s switches, with this one off.
     */
    static void chatShown(View chat) {
        try {
            if (chat == null || !(Settings.wouldUse(KEY) || ComposerBox.watching()) || chats.put(chat, Boolean.TRUE) != null) return;
            WeakReference<View> held = new WeakReference<>(chat);
            ViewTreeObserver.OnGlobalFocusChangeListener focus = (was, now) -> listen(held.get(), now);
            chat.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View attached) {
                    attached.getViewTreeObserver().removeOnGlobalFocusChangeListener(focus);
                    attached.getViewTreeObserver().addOnGlobalFocusChangeListener(focus);
                    listen(attached, attached.findFocus());
                }

                @Override public void onViewDetachedFromWindow(View detached) {
                    detached.getViewTreeObserver().removeOnGlobalFocusChangeListener(focus);
                }
            });
            if (chat.isAttachedToWindow()) {
                chat.getViewTreeObserver().addOnGlobalFocusChangeListener(focus);
                listen(chat, chat.findFocus());
            }
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't watch the chat's message box", error);
        }
    }

    /**
     * Hands [focused] to [ComposerBox] when it's a box inside [chat], and puts the key listener on it when it doesn't
     * have it yet and this switch would be used.
     */
    private static void listen(View chat, View focused) {
        try {
            if (chat == null || !(focused instanceof EditText) || !inside(focused, chat)) return;
            ComposerBox.focused((EditText) focused);
            if (!Settings.wouldUse(KEY)) return;
            Object had = keyListenerOf(focused);
            if (had instanceof Enter || had == UNREADABLE) return;
            focused.setOnKeyListener(new Enter((View.OnKeyListener) had));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't watch the chat's message box", error);
        }
    }

    private static boolean inside(View view, View chat) {
        for (ViewParent at = view.getParent(); at != null; at = at.getParent()) if (at == chat) return true;
        return false;
    }

    /** Marks a listener View's hidden fields wouldn't give up. */
    private static final Object UNREADABLE = new Object();

    /**
     * The key listener already on [view], read from View's hidden ListenerInfo: null when there's none, [UNREADABLE]
     * when it can't be read. A box whose listener can't be read is left alone, so a listener of Messenger's is never
     * lost.
     */
    @android.annotation.SuppressLint("DiscouragedPrivateApi")
    private static Object keyListenerOf(View view) {
        try {
            Field info = View.class.getDeclaredField("mListenerInfo");
            info.setAccessible(true);
            Object listeners = info.get(view);
            if (listeners == null) return null;
            Field key = listeners.getClass().getDeclaredField("mOnKeyListener");
            key.setAccessible(true);
            return key.get(listeners);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            if (LISTENER_LOGGED.compareAndSet(false, true))
                Settings.hookFailedPrivately(KEY, "The message box's own key listener couldn't be read", error);
            return UNREADABLE;
        }
    }

    /**
     * Whether [event] comes from a keyboard with keys, not the on-screen one: the keyboard app marks its own keys, and
     * a key event from no real device counts only while Android says a keyboard is plugged in or paired, the same test
     * Messenger's own Enter-sends rule makes.
     */
    static boolean physical(View box, KeyEvent event) {
        if ((event.getFlags() & KeyEvent.FLAG_SOFT_KEYBOARD) != 0) return false;
        if (event.getDeviceId() != KeyCharacterMap.VIRTUAL_KEYBOARD) return true;
        Configuration config = box.getResources().getConfiguration();
        return config.keyboard == Configuration.KEYBOARD_QWERTY && config.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO;
    }

    /** The listener on a chat's box: Enter sends, everything else goes on to the listener that was there before. */
    private static final class Enter implements View.OnKeyListener {
        private final View.OnKeyListener messengers;
        /** An Enter press this listener sent with, until its key comes back up, so its repeats add no new lines. */
        private boolean pressed;

        Enter(View.OnKeyListener messengers) {
            this.messengers = messengers;
        }

        @Override public boolean onKey(View box, int code, KeyEvent event) {
            try {
                if (takes(box, code, event)) return true;
            } catch (Throwable error) {
                pressed = false;
                Settings.hookFailed(KEY, "Can't send with Enter", error);
            }
            return messengers != null && messengers.onKey(box, code, event);
        }

        private boolean takes(View box, int code, KeyEvent event) {
            if (code != KeyEvent.KEYCODE_ENTER && code != KeyEvent.KEYCODE_NUMPAD_ENTER) return false;
            if (pressed) {
                if (event.getAction() == KeyEvent.ACTION_UP) pressed = false;
                return true;
            }
            if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() != 0) return false;
            if (!event.hasNoModifiers() || !physical(box, event) || !Settings.enabled(KEY)) return false;
            if (!(box instanceof TextView)) return false;
            CharSequence words = ((TextView) box).getText();
            if (words == null || words.toString().trim().isEmpty()) return false;
            pressed = true;
            ((TextView) box).onEditorAction(EditorInfo.IME_ACTION_SEND);
            return true;
        }
    }
}
