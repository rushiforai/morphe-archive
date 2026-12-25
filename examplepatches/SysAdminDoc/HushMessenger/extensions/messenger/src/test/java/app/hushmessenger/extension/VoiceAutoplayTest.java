package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Play the next voice message (#309): a clip that plays to its end taps the next voice bubble down the chat. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class VoiceAutoplayTest {
    /** A voice bubble that keeps the touches it gets. */
    public static class Bubble extends FrameLayout {
        final List<Integer> actions = new ArrayList<>();
        final List<Float> xs = new ArrayList<>();
        public Bubble(Context context) { super(context); }
        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            actions.add(event.getActionMasked());
            xs.add(event.getX());
            return true;
        }
    }

    /** Another kind of bubble, a photo say, that keeps its touches too. */
    public static class OtherBubble extends Bubble {
        public OtherBubble(Context context) { super(context); }
    }

    /** Messenger's listener, holding its bubble in its one Object field (LX/cNZ on 591). */
    static final class Listener {
        final int $t = 0;
        final Object A00;
        Listener(Object bubble) { A00 = bubble; }
    }

    private Activity activity;
    private Bubble above, played, photo, next, last;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        VoiceAutoplay.resetForTests();
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout chat = new LinearLayout(activity);
        chat.setOrientation(LinearLayout.VERTICAL);
        above = add(chat, new Bubble(activity));
        played = add(chat, new Bubble(activity));
        TextView text = new TextView(activity);
        text.setText("ok");
        chat.addView(text, new LinearLayout.LayoutParams(400, 80));
        photo = add(chat, new OtherBubble(activity));
        next = add(chat, new Bubble(activity));
        last = add(chat, new Bubble(activity));
        activity.setContentView(chat);
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static Bubble add(LinearLayout chat, Bubble bubble) {
        chat.addView(bubble, new LinearLayout.LayoutParams(400, 100));
        return bubble;
    }

    private static void settle() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VoiceAutoplay.SETTLE_MS + 50));
    }

    @Test public void theNextVoiceBubbleDownTheChatGetsAFingersTapAtItsPlayButton() {
        Settings.preferences.edit().putBoolean(VoiceAutoplay.KEY, true).commit();
        VoiceAutoplay.finished(new Listener(played));
        settle();
        assertEquals(List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP), next.actions);
        assertEquals(List.of(50f, 50f), next.xs);
        assertTrue(above.actions.isEmpty());
        assertTrue(played.actions.isEmpty());
        assertTrue("another kind of bubble in between is passed over", photo.actions.isEmpty());
        assertTrue(last.actions.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void offTheLastBubbleOrALeftChatTapsNothing() {
        VoiceAutoplay.finished(new Listener(played));
        settle();
        assertTrue("off", next.actions.isEmpty());

        Settings.preferences.edit().putBoolean(VoiceAutoplay.KEY, true).commit();
        VoiceAutoplay.finished(new Listener(last));
        settle();
        for (Bubble bubble : List.of(above, played, photo, next, last)) assertTrue(bubble.actions.isEmpty());

        VoiceAutoplay.finished(new Listener(played));
        ((LinearLayout) played.getParent()).removeView(played);
        settle();
        assertTrue("the chat was left before the tap", next.actions.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }
}
