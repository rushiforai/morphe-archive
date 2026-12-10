package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import android.app.Application;
import android.graphics.Rect;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** The keyboard height hook only changes the Mini Chat window's height, and only with a keyboard up. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class MiniChatKeyboardRobolectricTest {
    private final Application app = RuntimeEnvironment.getApplication();

    /** A Mini Chat window {@code height} tall with a chat view laid out from y 400 to its bottom. */
    private View[] miniChat(int height) {
        HostFrameLayout host = new HostFrameLayout(app);
        FrameLayout chat = new FrameLayout(app);
        host.addView(chat);
        host.layout(0, 0, 1080, height);
        chat.layout(0, 400, 1080, height);
        return new View[] { host, chat };
    }

    private int visibleBottom(View view) {
        Rect r = new Rect();
        view.getWindowVisibleDisplayFrame(r);
        return r.bottom;
    }

    @Test
    public void otherWindowsKeepZalosHeight() {
        FrameLayout root = new FrameLayout(app);
        FrameLayout chat = new FrameLayout(app);
        root.addView(chat);
        root.layout(0, 0, 1080, 2000);
        chat.layout(0, 0, 1080, 2000);
        ChatHeadAction.beginKeyboardHeight(chat);
        assertEquals(900, ChatHeadAction.miniChatKeyboardHeight(root, 900));
        ChatHeadAction.beginKeyboardHeight(chat);
        assertEquals(700, ChatHeadAction.miniChatKeyboardHeight(null, 700));
    }

    @Test
    public void withoutTheMeasuredViewZalosHeightIsKept() {
        ChatHeadAction.miniChatKeyboardHeight(null, 0);
        int bottom = visibleBottom(new View(app));
        View[] w = miniChat(bottom + bottom / 2);
        assertEquals(500, ChatHeadAction.miniChatKeyboardHeight(w[0], 500));
        // The view is used once: a second call without a new start keeps Zalo's height.
        ChatHeadAction.beginKeyboardHeight(w[1]);
        ChatHeadAction.miniChatKeyboardHeight(w[0], 500);
        assertEquals(500, ChatHeadAction.miniChatKeyboardHeight(w[0], 500));
    }

    @Test
    public void miniChatComposerGoesToTheTopOfTheKeyboard() {
        // Make the window reach a third of its height below the visible frame: a keyboard.
        int bottom = visibleBottom(new View(app));
        int keyboard = bottom / 2;
        View[] w = miniChat(bottom + keyboard);
        ChatHeadAction.beginKeyboardHeight(w[1]);
        assertEquals(keyboard, ChatHeadAction.miniChatKeyboardHeight(w[0], 140));
        // An animated translation does not move the height: Zalo places the composer by layout.
        w[1].setTranslationY(250);
        ChatHeadAction.beginKeyboardHeight(w[1]);
        assertEquals(keyboard, ChatHeadAction.miniChatKeyboardHeight(w[0], 140));
    }

    @Test
    public void miniChatWithoutAKeyboardKeepsZalosHeight() {
        // The window ends at the visible frame: nothing below it.
        View[] w = miniChat(visibleBottom(new View(app)));
        ChatHeadAction.beginKeyboardHeight(w[1]);
        assertEquals(0, ChatHeadAction.miniChatKeyboardHeight(w[0], 0));
        // A chat view that has no size yet.
        HostFrameLayout host = new HostFrameLayout(app);
        FrameLayout chat = new FrameLayout(app);
        host.addView(chat);
        ChatHeadAction.beginKeyboardHeight(chat);
        assertEquals(800, ChatHeadAction.miniChatKeyboardHeight(host, 800));
    }

    @Test
    @Config(sdk = 29)
    public void android10KeepsZalosHeight() {
        int bottom = visibleBottom(new View(app));
        View[] w = miniChat(bottom + bottom / 2);
        ChatHeadAction.beginKeyboardHeight(w[1]);
        assertEquals(140, ChatHeadAction.miniChatKeyboardHeight(w[0], 140));
    }
}
