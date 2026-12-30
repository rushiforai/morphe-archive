package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Color;
import android.os.Looper;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowChoreographer;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.time.Duration;

/** Drives the real overlay above a stand-in keyboard toolbar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h900dp-night-xhdpi")
public class RamblerLivePreviewOverlayTest {
    private static final int FULL_PARTIAL_ALPHA = 0x99;
    private View toolbar;

    @Before
    public void setUp() throws Exception {
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16));
        Activity activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        toolbar = new View(activity);
        FrameLayout root = new FrameLayout(activity);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(822, 88, Gravity.BOTTOM);
        params.bottomMargin = 600;
        root.addView(toolbar, params);
        activity.setContentView(root);
        idle(100);
        setToolbar(new WeakReference<View>(toolbar));
    }

    @After
    public void tearDown() throws Exception {
        RamblerLivePreviewOverlay.hide();
        idle(400);
        setToolbar(null);
        ShadowChoreographer.reset();
    }

    @Test
    public void newestWordFadesInWhileYouTalk() throws Exception {
        showWords();
        assertTrue("still fading in", lastWordAlpha() < FULL_PARTIAL_ALPHA);
        idle(400);
        assertEquals(FULL_PARTIAL_ALPHA, lastWordAlpha());
    }

    @Test
    public void lastWordIsNotLeftFaintWhenYouLetGoWhileItFadesIn() throws Exception {
        showWords();
        assertTrue("still fading in", lastWordAlpha() < FULL_PARTIAL_ALPHA);
        RamblerLivePreviewOverlay.markProcessing();
        idle(400);
        assertEquals("move the call to Thursday", text().toString());
        assertEquals(FULL_PARTIAL_ALPHA, lastWordAlpha());
    }


    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void newestWordsStayInsideTheFloatingPill() throws Exception {
        assertNewestWordsStayVisible("wonderful ");
        assertNewestWordsStayVisible("\u0928\u092e\u0938\u094d\u0924\u0947 ");
        assertNewestWordsStayVisible("WWWWWWWW ");
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void newestWordsStayInsideTheDockedBar() throws Exception {
        RamblerEnhancementsSettings.writeLivePreviewStyle(
                toolbar.getContext(), RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED);
        assertNewestWordsStayVisible("wonderful ");
        assertNewestWordsStayVisible("WWWWWWWW ");
    }

    @Test
    @Config(sdk = 34, qualifiers = "w411dp-h900dp-night-xhdpi", fontScale = 1.5f)
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void newestWordsStayInsideWithLargeText() throws Exception {
        assertNewestWordsStayVisible("wonderful ");
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void linesMoveUpWholeInsteadOfWrappingAnew() throws Exception {
        String firstLine = null;
        int changes = 0;
        StringBuilder said = new StringBuilder();
        for (int i = 0; i < 60; i++) {
            said.append("word").append(i).append(' ');
            RamblerLivePreviewOverlay.update("", said.toString());
            idle(200);
            TextView view = (TextView) field("textView");
            String line = view.getText().toString().substring(0, view.getLayout().getLineEnd(0));
            if (view.getLayout().getLineCount() == 2 && !line.equals(firstLine)) {
                firstLine = line;
                changes++;
            }
        }
        assertTrue("moved up " + changes + " times", changes > 3 && changes < 20);
    }

    private static void assertNewestWordsStayVisible(String word) throws Exception {
        StringBuilder said = new StringBuilder();
        for (int i = 0; i < 260; i++) {
            said.append(i % 7 == 0 ? "a " : word);
            if (i % 5 != 0) {
                continue;
            }
            String partial = said + "end" + i;
            RamblerLivePreviewOverlay.update("so", partial);
            idle(200);
            TextView view = (TextView) field("textView");
            assertTrue(view.getText().toString().endsWith("end" + i));
            assertTrue("word " + i + " is on line " + view.getLayout().getLineCount(),
                    view.getLayout().getLineCount() <= 2);
            // The box grows with an animation that doesn't play here, so compare with its final height.
            assertTrue(view.getLayout().getHeight() <= view.getMeasuredHeight());
        }
    }

    private static Object field(String name) throws Exception {
        Field field = RamblerLivePreviewOverlay.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void showWords() {
        RamblerLivePreviewOverlay.showListening();
        idle(300);
        RamblerLivePreviewOverlay.update("", "move the call to");
        idle(400);
        RamblerLivePreviewOverlay.update("", "move the call to Thursday");
        idle(32);
    }

    private static int lastWordAlpha() throws Exception {
        Spanned text = (Spanned) text();
        int last = text.length() - 1;
        ForegroundColorSpan[] spans = text.getSpans(last, last + 1, ForegroundColorSpan.class);
        assertEquals(1, spans.length);
        return Color.alpha(spans[0].getForegroundColor());
    }

    private static CharSequence text() throws Exception {
        return ((TextView) field("textView")).getText();
    }

    private static void setToolbar(WeakReference<View> ref) throws Exception {
        Field field = RamblerPostDictationUndoChip.class.getDeclaredField("headerViewRef");
        field.setAccessible(true);
        field.set(null, ref);
    }

    private static void idle(long ms) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }
}
