package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Insets;
import android.graphics.Rect;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.WindowInsets;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class BubbleKeyboardTest {
    /** The S22's usable screen height, which Messenger's keyboard check adds to the frame's top. */
    private static final int SCREEN = 2199;

    /** A chat Android opened in a bubble. */
    public static class BubbleActivity extends Activity {
        @Override public boolean isLaunchedFromBubble() {
            return true;
        }
    }

    /** Android 11 runs a bubble as a multi-window task. */
    public static class MultiWindowActivity extends Activity {
        @Override public boolean isInMultiWindowMode() {
            return true;
        }
    }

    /** A view whose window reports the given insets, or throws when there are none. */
    private static final class InsetView extends View {
        private final WindowInsets insets;

        InsetView(Context context, WindowInsets insets) {
            super(context);
            this.insets = insets;
        }

        @Override public WindowInsets getRootWindowInsets() {
            if (insets == null) throw new IllegalStateException("no window");
            return insets;
        }
    }

    @Before public void setUp() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().putBoolean("bubbles", true).commit();
        CrashGuard.resetForTests();
        HostScreens.started = true;
        HostScreens.failed = false;
        Settings.hookErrors.clear();
    }

    @After public void tearDown() {
        Settings.hookErrors.clear();
        Settings.hookErrorLogged.clear();
    }

    private static WindowInsets keyboardOpen(int keyboard, int navigation) {
        return new WindowInsets.Builder()
            .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, keyboard)).setVisible(WindowInsets.Type.ime(), true)
            .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, navigation)).setVisible(WindowInsets.Type.navigationBars(), true)
            .build();
    }

    /** What Messenger's check makes of the height it's handed: the frame's top plus it, less the frame's bottom. */
    private static int seenKeyboard(Rect frame, int height) {
        return frame.top + height - frame.bottom;
    }

    /**
     * #249: the S22's bubble window runs from 294 to 2122, so the stock sum read a 371 pixel keyboard with none open
     * and the gallery button opened one. In a bubble the sum comes out as no keyboard, or as the one that's open.
     */
    @Test public void aBubbleSeesOnlyTheKeyboardAndroidReports() {
        Activity bubble = Robolectric.buildActivity(BubbleActivity.class).setup().get();
        Rect frame = new Rect(0, 294, 1080, 2122);
        assertEquals("the phantom keyboard", 371, seenKeyboard(frame, SCREEN));

        assertEquals(0, seenKeyboard(frame, BubbleKeyboard.screenHeight(SCREEN, new View(bubble), frame)));
        assertEquals(0, seenKeyboard(frame, BubbleKeyboard.screenHeight(SCREEN, new View(new ContextThemeWrapper(bubble, 0)), frame)));
        Rect typing = new Rect(0, 294, 1080, 1300);
        assertEquals(774, seenKeyboard(typing, BubbleKeyboard.screenHeight(SCREEN, new InsetView(bubble, keyboardOpen(900, 126)), typing)));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** The app's own screens, chat heads and the switch turned off all keep Messenger's own sum. */
    @Test public void everywhereElseMessengerKeepsItsOwnHeight() {
        Rect frame = new Rect(0, 294, 1080, 2122);
        Activity app = Robolectric.buildActivity(Activity.class).setup().get();
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new View(app), frame));
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new View(RuntimeEnvironment.getApplication()), frame));

        Activity bubble = Robolectric.buildActivity(BubbleActivity.class).setup().get();
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new View(bubble), null));
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, null, frame));
        Settings.preferences.edit().putBoolean(Settings.BUBBLE_CHAT_HEADS, true).commit();
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new View(bubble), frame));
        Settings.preferences.edit().putBoolean(Settings.BUBBLE_CHAT_HEADS, false).putBoolean("bubbles", false).commit();
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new View(bubble), frame));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** Android 11 has no launched-from-bubble answer, so a multi-window task counts as the bubble. */
    @Test @Config(sdk = 30) public void androidElevenTakesTheMultiWindowTask() {
        Rect frame = new Rect(0, 294, 1080, 2122);
        Activity bubble = Robolectric.buildActivity(MultiWindowActivity.class).setup().get();
        assertEquals(frame.height(), BubbleKeyboard.screenHeight(SCREEN, new View(bubble), frame));
        Activity app = Robolectric.buildActivity(Activity.class).setup().get();
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new View(app), frame));
    }

    @Test public void aClosedOrMissingKeyboardIsNone() {
        assertEquals(774, BubbleKeyboard.keyboard(keyboardOpen(900, 126)));
        assertEquals(0, BubbleKeyboard.keyboard(keyboardOpen(100, 126)));
        WindowInsets closed = new WindowInsets.Builder().setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, 900)).build();
        assertEquals(0, BubbleKeyboard.keyboard(closed));
        assertEquals(0, BubbleKeyboard.keyboard(null));
    }

    /** A failure inside the check keeps Messenger's sum and is recorded under the bubbles control. */
    @Test public void aFailureKeepsMessengersHeight() {
        Activity bubble = Robolectric.buildActivity(BubbleActivity.class).setup().get();
        Rect frame = new Rect(0, 294, 1080, 2122);
        assertEquals(SCREEN, BubbleKeyboard.screenHeight(SCREEN, new InsetView(bubble, null), frame));
        assertTrue(Settings.hookErrors.containsKey("bubbles"));
    }
}
