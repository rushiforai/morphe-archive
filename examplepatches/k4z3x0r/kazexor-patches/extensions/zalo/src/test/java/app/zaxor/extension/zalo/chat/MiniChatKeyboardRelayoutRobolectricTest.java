package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.zing.zalo.ui.chat.ChatFrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** A Mini Chat window asks Zalo's chat layout to measure again when the keyboard opens or closes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class MiniChatKeyboardRelayoutRobolectricTest {
    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private static void measureAndLayout(View root) {
        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 2400);
    }

    @Test
    public void chatLayoutsAreFoundAndMeasuredAgain() {
        FrameLayout root = new FrameLayout(activity);
        FrameLayout container = new FrameLayout(activity);
        ChatFrameLayout chat = new ChatFrameLayout(activity);
        View other = new View(activity);
        container.addView(chat);
        root.addView(container);
        root.addView(other);
        measureAndLayout(root);
        int measured = chat.measures;
        // Nothing asked for a layout: the same measure specs skip the chat.
        measureAndLayout(root);
        assertEquals(measured, chat.measures);

        assertEquals(1, ChatHeadAction.requestChatLayouts(root));
        assertTrue(chat.isLayoutRequested());
        assertFalse(other.isLayoutRequested());
        measureAndLayout(root);
        assertEquals(measured + 1, chat.measures);
        assertEquals(0, ChatHeadAction.requestChatLayouts(other));
    }

    @Test
    public void onlyAKeyboardChangeInAMiniChatWindowRelaysOutTheChat() {
        HostFrameLayout host = new HostFrameLayout(activity);
        ChatFrameLayout chat = new ChatFrameLayout(activity);
        host.addView(chat);
        activity.setContentView(host, new ViewGroup.LayoutParams(1080, 2400));
        measureAndLayout(host);
        ChatHeadAction.OverlayWindow window = new ChatHeadAction.OverlayWindow(host, 1.0f, 1.0f);

        // First frame, then a steady one: Zalo's own layout stands.
        ChatHeadAction.relayoutChatOnKeyboardChange(window, host);
        ChatHeadAction.relayoutChatOnKeyboardChange(window, host);
        assertFalse(chat.isLayoutRequested());

        // The keyboard top moved since the last frame (as when the keyboard opens).
        window.keyboardTop = 1000;
        ChatHeadAction.relayoutChatOnKeyboardChange(window, host);
        assertTrue(chat.isLayoutRequested());
        int measured = chat.measures;
        measureAndLayout(host);
        assertEquals(measured + 1, chat.measures);
        ChatHeadAction.relayoutChatOnKeyboardChange(window, host);
        assertFalse(chat.isLayoutRequested());
    }

    @Test
    public void otherWindowsAreLeftAlone() {
        FrameLayout root = new FrameLayout(activity);
        ChatFrameLayout chat = new ChatFrameLayout(activity);
        root.addView(chat);
        activity.setContentView(root, new ViewGroup.LayoutParams(1080, 2400));
        measureAndLayout(root);
        ChatHeadAction.OverlayWindow window = new ChatHeadAction.OverlayWindow(root, 1.0f, 1.0f);
        ChatHeadAction.relayoutChatOnKeyboardChange(window, root);
        window.keyboardTop = 1000;
        ChatHeadAction.relayoutChatOnKeyboardChange(window, root);
        assertFalse(chat.isLayoutRequested());
        assertEquals(-1, window.keyboardInset);
    }
}
