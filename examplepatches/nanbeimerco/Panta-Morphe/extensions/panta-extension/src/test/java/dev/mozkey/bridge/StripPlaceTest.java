package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.google.android.apps.inputmethod.libs.expression.header.FakeTabs;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** Where the strip rests over a keyboard, and what room the app is told to leave for it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xxhdpi")
public class StripPlaceTest {
    private static final int W = 1200, H = 2400, HEADER = 132, BODY = 720, TOP = H - HEADER - BODY;

    private Activity activity;
    private View root;
    private FrameLayout header;
    private LinearLayout keyboard;
    private int notch;  // PixelBoard's inverted corners: a padding over the rows
    private android.graphics.Region touch;

    @Before public void setUp() throws Exception {
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        hide(true);
        FrameLayout gboard = new FrameLayout(activity);
        keyboard = new LinearLayout(activity);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        header = new FrameLayout(activity);
        candidates();
        keyboard.addView(header, new LinearLayout.LayoutParams(W, HEADER));
        keyboard.addView(new View(activity), new LinearLayout.LayoutParams(W, BODY));
        gboard.addView(keyboard, new FrameLayout.LayoutParams(W, HEADER + BODY, Gravity.BOTTOM));
        root = SegmentStrip.wrap(new InputMethodService() {}, gboard);
        activity.setContentView(root, new ViewGroup.LayoutParams(W, H));
        place();
    }

    @After public void tearDown() throws Exception {
        sentence(-1);
        state(WordOffer.NONE);
        field(WordStore.class, "words").set(null, null);  // read once per process: not for the next test
    }

    private void hide(boolean on) {
        Settings.prefs(activity).edit().putBoolean(Settings.STRIP_HIDE_CANDIDATES, on).commit();
    }

    private void candidates() {
        header.removeAllViews();
        header.addView(new View(activity));
    }

    /** An emoji or symbol page: other views in the same top row. */
    private void page() {
        header.removeAllViews();
        FrameLayout in = new FrameLayout(activity);
        in.addView(new FakeTabs(activity));
        header.addView(in);
    }

    private static Field field(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /** The open sentence, with segment [focused] selected (-1: none); no arguments: no sentence. */
    @SuppressWarnings("unchecked")
    private void sentence(int focused, String... values) throws Exception {
        List<String[]> l = (List<String[]>) field(SegmentStrip.class, "segments").get(null);
        l.clear();
        for (int i = 0; i < values.length; i++) l.add(new String[] {values[i], values[i], i == focused ? "1" : "0"});
        Method m = SegmentStrip.class.getDeclaredMethod("render");
        m.setAccessible(true);
        m.invoke(null);
    }

    private static void state(int s) throws Exception {
        field(WordOffer.class, "state").setInt(null, s);
    }

    private static int strip(String name) throws Exception {
        return field(SegmentStrip.class, name).getInt(null);
    }

    /** Layout and insets until both are at rest; the room taken from the app over the keyboard. */
    private int place() {
        int room = 0;
        for (int i = 0; i < 6; i++) {
            room = insets();
            ShadowLooper.idleMainLooper(500, TimeUnit.MILLISECONDS);
        }
        return room;
    }

    /** One pass of layout and insets; the room taken. */
    private int insets() {
        root.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, W, H);
        InputMethodService.Insets in = new InputMethodService.Insets();
        int[] at = new int[2];
        root.getLocationInWindow(at);
        int edge = at[1] + TOP - notch;
        in.contentTopInsets = in.visibleTopInsets = edge;
        in.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_VISIBLE;
        if (notch > 0) {
            in.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
            in.touchableRegion.set(at[0], edge, at[0] + W, at[1] + H);
        }
        SegmentStrip.fixInsets(null, in);
        assertEquals("visible follows content", in.contentTopInsets, in.visibleTopInsets);
        if (notch > 0 && in.contentTopInsets == edge) {  // as PixelBoard's adjustKeyboardInsets
            in.contentTopInsets = edge + notch;
            in.touchableRegion.op(at[0], edge, at[0] + W, edge + notch, android.graphics.Region.Op.DIFFERENCE);
        }
        touch = in.touchableRegion;
        touch.translate(-at[0], -at[1]);
        in.contentTopInsets -= at[1];
        return TOP - in.contentTopInsets;
    }

    /** How far the strip's bottom is over the keyboard's top (negative: it lies on the top row). */
    private int above() throws Exception {
        View s = (View) field(SegmentStrip.class, "strip").get(null);
        return Math.round(TOP - (s.getTranslationY() + strip("stripHeight")));
    }

    @Test public void idleTakesNoRoom() throws Exception {
        assertEquals(0, place());
        hide(false);
        SegmentStrip.onSettingsChanged();
        assertEquals(0, place());
    }

    @Test public void hiddenRowKeepsTheAppStill() throws Exception {
        sentence(-1, "今日は", "晴れる");
        int typing = place();
        assertEquals("on the candidate row", -HEADER, above());
        assertEquals(Math.max(0, strip("stripHeight") - HEADER), typing);
        sentence(1, "今日は", "晴れる");
        assertEquals("a selected segment does not move the app", typing, place());
        assertEquals("raised off the candidates", 0, above());
    }

    /** PixelBoard's inverted corners put 28dp over the rows: the strip still lies on the candidates. */
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)  // Region
    @Test public void invertedCornersAreNotTheRow() throws Exception {
        notch = 84;
        keyboard.setPadding(0, notch, 0, 0);
        keyboard.getLayoutParams().height = HEADER + BODY + notch;
        keyboard.requestLayout();
        assertEquals("idle", 0, place());
        assertEquals(TOP, touch.getBounds().top);
        sentence(-1, "今日は", "晴れる");
        int typing = place();
        assertEquals("on the candidate row", -HEADER, above());
        assertEquals(Math.max(0, strip("stripHeight") - HEADER), typing);
        assertEquals("the app has its touches down to the strip", TOP - typing, touch.getBounds().top);
        sentence(1, "今日は", "晴れる");
        assertEquals("a selected segment does not move the app", typing, place());
        assertEquals("raised off the candidates", 0, above());
        assertEquals("the strip has its touches", TOP - strip("stripHeight"), touch.getBounds().top);
        hide(false);
        SegmentStrip.onSettingsChanged();
        assertEquals(strip("stripHeight"), place());
        sentence(-1);
        assertEquals("nothing left behind", 0, place());
    }

    @Test public void shownRowGetsRoomForTheStrip() throws Exception {
        hide(false);
        SegmentStrip.onSettingsChanged();
        sentence(-1, "今日は", "晴れる");
        assertEquals(strip("stripHeight"), place());
        assertEquals(0, above());
        int one = strip("stripHeight");
        String[] many = new String[14];
        java.util.Arrays.fill(many, "天気予報");
        sentence(-1, many);
        int two = place();
        assertTrue("two lines", strip("stripHeight") > one);
        assertEquals(strip("stripHeight"), two);
        sentence(-1);
        assertEquals("nothing left behind", 0, place());
    }

    /** [n] words, [more] after them: a segment of its own (a letter just typed), or the last word's end. */
    private static String[] words(int n, String more, boolean own) {
        String[] w = new String[own ? n + 1 : n];
        java.util.Arrays.fill(w, "天気予報");
        w[w.length - 1] = own ? more : "天気予報" + more;
        return w;
    }

    /** The room a sentence takes that was not there before. */
    private int fresh(String... values) throws Exception {
        sentence(-1);
        place();
        sentence(-1, values);
        return place();
    }

    /** Near a line's end a typed letter takes a line and the next key gives it back: the app stays. */
    @Test public void linesStayWhileTyping() throws Exception {
        hide(false);
        SegmentStrip.onSettingsChanged();
        int one = fresh("天気予報");
        int n = 1;
        while (fresh(words(n, "h", true)) == one) n++;
        int two = place();
        assertTrue("a second line", two > one);
        assertEquals("the letter is what takes it", one, fresh(words(n, "は", false)));
        int moved = 0;
        int last = one;
        for (int i = 0; i < 6; i++) {
            sentence(-1, words(n, i % 2 == 0 ? "h" : "は", i % 2 == 0));
            for (int k = 0; k < 2; k++) {
                int now = insets();
                if (now != last) moved++;
                last = now;
                ShadowLooper.idleMainLooper(60, TimeUnit.MILLISECONDS);
            }
        }
        assertEquals("the app moves once", 1, moved);
        assertEquals(two, last);
        // Shorter: one line again, but not at once.
        sentence(-1, "天気");
        insets();
        assertEquals("not at once", two, insets());
        assertEquals("then on one line", one, place());
        // The sentence is done: nothing of it stays, and the next one starts on one line.
        sentence(-1, words(n, "h", true));
        assertEquals(two, place());
        sentence(-1);
        insets();
        assertEquals("no empty strip", 0, insets());
        sentence(-1, "天気");
        insets();
        assertEquals("a new sentence", one, insets());
    }

    @Test public void pageTabsStayInView() throws Exception {
        sentence(-1, "今日は");
        int typing = place();
        page();
        assertEquals(strip("stripHeight"), place());
        assertEquals("over the tabs", 0, above());
        candidates();
        assertEquals("back on the letters", typing, place());
        assertEquals(-HEADER, above());
    }

    @Test public void pageWithoutASentenceTakesNoRoom() throws Exception {
        page();
        assertEquals(0, place());
    }

    @Test public void registerFieldGetsRoom() throws Exception {
        state(WordOffer.EDIT);
        sentence(-1);
        int room = place();
        View s = (View) field(SegmentStrip.class, "strip").get(null);
        assertEquals(View.VISIBLE, s.getVisibility());
        assertEquals("all of it that is over the keyboard", Math.max(0, strip("stripHeight") + above()), room);
    }
}
