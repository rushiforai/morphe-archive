package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.app.Activity;
import android.app.NotificationManager;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import java.time.Duration;

/** Android hides a keyboard's toasts when it may not send notifications. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerKeyboardMessageTest {
    private Activity window;

    @Before
    public void setUp() {
        window = Robolectric.buildActivity(Activity.class).setup().get();
        ShadowToast.reset();
    }

    @After
    public void tearDown() {
        allowNotifications(true);
        RamblerPostDictationUndoChip.clearForTesting();
    }

    private void allowNotifications(boolean allowed) {
        Shadows.shadowOf(window.getSystemService(NotificationManager.class))
                .setNotificationsEnabled(allowed);
    }

    private void openKeyboard() {
        FrameLayout root = new FrameLayout(window);
        View toolbar = new View(window);
        int height = Math.round(48 * window.getResources().getDisplayMetrics().density);
        root.addView(toolbar, new FrameLayout.LayoutParams(400, height));
        window.setContentView(root);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        RamblerPostDictationUndoChip.rememberFallbackHost(toolbar);
    }

    @Test
    public void showsABubbleWhenAndroidWouldDropTheToast() {
        openKeyboard();
        allowNotifications(false);
        RamblerKeyboardMessage.show(window, "Couldn't reach Groq");
        assertEquals("Couldn't reach Groq", RamblerKeyboardMessage.bubbleTextForTesting());
        assertNull(ShadowToast.getTextOfLatestToast());

        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertNull(RamblerKeyboardMessage.bubbleTextForTesting());
    }

    @Test
    public void usesANormalToastOtherwise() {
        openKeyboard();
        RamblerKeyboardMessage.show(window, "Saved");
        assertNull(RamblerKeyboardMessage.bubbleTextForTesting());
        assertEquals("Saved", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void fallsBackToAToastWhenTheKeyboardIsClosed() {
        allowNotifications(false);
        RamblerKeyboardMessage.show(window, "Saved");
        assertEquals("Saved", ShadowToast.getTextOfLatestToast());
    }
}
