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
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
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
import java.lang.reflect.Method;
import java.time.Duration;

/** Drives the real overlay above a stand-in keyboard toolbar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h900dp-night-xhdpi")
public class RamblerLivePreviewOverlayTest {
    private static final int FULL_PARTIAL_ALPHA = 0x99;

    private View toolbar;
    private View bar;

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
        bar = new View(activity);
        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(780, 112, Gravity.BOTTOM);
        barParams.leftMargin = 21;
        barParams.bottomMargin = 40;
        bar.setVisibility(View.GONE);
        root.addView(bar, barParams);
        activity.setContentView(root);
        idle(100);
        setToolbar(new WeakReference<View>(toolbar));
    }

    @After
    public void tearDown() throws Exception {
        // Closing animations don't play here, so close at once.
        Method close = RamblerLivePreviewOverlay.class.getDeclaredMethod("dismissImmediate");
        close.setAccessible(true);
        close.invoke(null);
        idle(400);
        setToolbar(null);
        RamblerLivePreviewOverlay.rememberMinimizedBar(null);
        RamblerEnhancementsSettings.preferencesOrNull(toolbar.getContext()).edit().clear().commit();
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
    public void followsTheKeyboardWhenItIsMinimizedAndOpenedAgain() throws Exception {
        RamblerEnhancementsSettings.writeLivePreviewStyle(
                toolbar.getContext(), RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED);
        RamblerLivePreviewOverlay.rememberMinimizedBar(bar);
        showWords();
        assertSitsOn(toolbar);
        assertEquals(true, field("currentDockedStyle"));

        toolbar.setVisibility(View.GONE);
        bar.setVisibility(View.VISIBLE);
        redraw();
        assertSitsOn(bar);
        assertEquals("floats above the small bar", false, field("currentDockedStyle"));
        assertEquals("move the call to Thursday", text().toString());

        // The bar slides a little while it opens.
        bar.setTranslationY(-30f);
        redraw();
        assertSitsOn(bar);

        RamblerLivePreviewOverlay.markProcessing();
        bar.setVisibility(View.GONE);
        toolbar.setVisibility(View.VISIBLE);
        redraw();
        assertSitsOn(toolbar);
        assertEquals(true, field("currentDockedStyle"));
        assertEquals(true, field("processing"));
    }

    @Test
    public void pausedWordsStayUpUntilYouCarryOn() throws Exception {
        showWords();
        RamblerLivePreviewOverlay.markPaused();
        idle(60_000);
        assertEquals("move the call to Thursday", text().toString());
        assertEquals(true, field("paused"));

        RamblerLivePreviewOverlay.update("move the call to Thursday", "at 3");
        idle(400);
        assertEquals("move the call to Thursday at 3", text().toString());
        assertEquals(false, field("paused"));
    }

    @Test
    public void dockedBarIsPartOfTheKeyboardSoAppsMakeRoom() throws Exception {
        RamblerEnhancementsSettings.writeLivePreviewStyle(
                toolbar.getContext(), RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED);
        FrameLayout root = (FrameLayout) toolbar.getParent();
        root.removeView(toolbar);
        LinearLayout keyboard = new LinearLayout(toolbar.getContext());
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.addView(toolbar, new LinearLayout.LayoutParams(822, 88));
        keyboard.addView(new View(toolbar.getContext()), new LinearLayout.LayoutParams(822, 500));
        root.addView(keyboard, new FrameLayout.LayoutParams(
                822, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        idle(100);
        int height = keyboard.getHeight();

        RamblerLivePreviewOverlay.showListening();
        idle(300);
        assertEquals(null, field("popup"));
        assertEquals("right above the toolbar", 1, keyboard.indexOfChild(toolbar));
        int oneLine = keyboard.getHeight();
        assertTrue(oneLine > height);
        RamblerLivePreviewOverlay.update("", "move the call");
        idle(400);
        assertEquals("no jump for the first words", oneLine, keyboard.getHeight());
        RamblerLivePreviewOverlay.markPaused();
        idle(400);
        assertEquals(oneLine, keyboard.getHeight());

        // Gboard can rebuild its views while the dictation is paused.
        keyboard.removeViewAt(0);
        RamblerLivePreviewOverlay.followAnchor();
        idle(400);
        assertEquals("added again", 1, keyboard.indexOfChild(toolbar));
        redraw();
        assertEquals(oneLine, keyboard.getHeight());
        assertEquals("move the call", text().toString());
        assertEquals(true, field("paused"));

        RamblerLivePreviewOverlay.hide();
        RamblerLivePreviewOverlay.makeWayForQuickActions();
        idle(100);
        assertEquals(height, keyboard.getHeight());
        assertEquals(0, keyboard.indexOfChild(toolbar));
    }

    @Test
    public void staysOffTheSmallBarAtTheCursor() throws Exception {
        RamblerLivePreviewOverlay.rememberMinimizedBar(bar);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(368, 120, Gravity.TOP);
        params.topMargin = 250;
        bar.setLayoutParams(params);
        toolbar.setVisibility(View.GONE);
        bar.setVisibility(View.VISIBLE);
        idle(100);
        showWords();
        assertEquals("under the bar", bottomOf(bar), popupParams().y);

        params.topMargin = bar.getRootView().getHeight() - 200;
        bar.setLayoutParams(params);
        redraw();
        assertEquals("over the bar", bottomOf(bar) - bar.getHeight(),
                popupParams().y + ((PopupWindow) field("popup")).getHeight());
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

    private static int bottomOf(View view) {
        int[] loc = new int[2];
        view.getLocationInWindow(loc);
        return loc[1] + view.getHeight();
    }

    private void redraw() {
        idle(100);
        toolbar.getRootView().getViewTreeObserver().dispatchOnPreDraw();
        idle(400);
    }

    private static void assertSitsOn(View anchor) throws Exception {
        int[] loc = new int[2];
        anchor.getLocationInWindow(loc);
        PopupWindow popup = (PopupWindow) field("popup");
        WindowManager.LayoutParams params = popupParams();
        assertEquals(loc[0], params.x);
        assertEquals(loc[1], params.y + popup.getHeight());
        assertEquals(anchor.getWidth(), popup.getWidth());
    }

    private static WindowManager.LayoutParams popupParams() throws Exception {
        View root = ((PopupWindow) field("popup")).getContentView().getRootView();
        return (WindowManager.LayoutParams) root.getLayoutParams();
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
