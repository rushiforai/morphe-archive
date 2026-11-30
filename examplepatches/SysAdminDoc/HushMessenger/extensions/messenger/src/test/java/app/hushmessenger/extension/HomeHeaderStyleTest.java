package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Switch;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

/** #266: Center it and a color of your own for the home header, Messenger's wordmark included. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class HomeHeaderStyleTest {
    private static final int PINK = 0xFFE1306C;
    private Context context;

    @Before public void reset() {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        HomeHeader.file(context).delete();
        HomeHeader.forget();
    }

    @After public void forget() {
        HomeHeader.file(context).delete();
        HomeHeader.forget();
    }

    private static GradientDrawable wordmark(int color) {
        GradientDrawable mark = new GradientDrawable();
        mark.setColor(color);
        mark.setSize(300, 60);
        return mark;
    }

    @Test public void centerOrAColorAloneDressesMessengersOwnWordmark() {
        Drawable mark = wordmark(Color.BLUE);
        Settings.preferences.edit().putBoolean(HomeHeader.KEY, true).commit();
        assertSame("nothing picked keeps the wordmark", mark, HomeHeader.dress(mark));
        assertEquals("", HomeHeader.inUse(context));

        Settings.preferences.edit().putBoolean(HomeHeader.CENTER, true).commit();
        Drawable centered = HomeHeader.dress(mark);
        assertTrue(centered instanceof HomeHeader.WordmarkMark);
        assertTrue(((HomeHeader.WordmarkMark) centered).centered);
        assertNull(((HomeHeader.WordmarkMark) centered).color);
        assertEquals("wordmark\ncenter", HomeHeader.inUse(context));
        assertEquals("it measures as the wordmark does", 300, centered.getIntrinsicWidth());
        assertSame(centered, HomeHeader.dress(mark));

        Settings.preferences.edit().putInt(HomeHeader.COLOR, PINK).commit();
        Drawable colored = HomeHeader.dress(mark);
        assertNotSame(centered, colored);
        assertEquals(Integer.valueOf(PINK), ((HomeHeader.WordmarkMark) colored).color);
        assertEquals("wordmark\ncenter\ncolor\n#E1306C", HomeHeader.inUse(context));

        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertSame("Pause keeps the wordmark as Messenger has it", mark, HomeHeader.dress(mark));
        Settings.preferences.edit().putBoolean("paused", false).putBoolean(HomeHeader.KEY, false).commit();
        assertSame("so does the header's switch", mark, HomeHeader.dress(mark));
        assertEquals("", HomeHeader.inUse(context));
    }

    @Test public void theWordsTakeTheColorAndCenterToo() {
        Drawable mark = wordmark(Color.BLUE);
        Settings.preferences.edit().putBoolean(HomeHeader.KEY, true).putString(HomeHeader.TEXT, "Chats")
            .putBoolean(HomeHeader.CENTER, true).putInt(HomeHeader.COLOR, PINK).commit();
        Drawable shown = HomeHeader.dress(mark);
        assertTrue(shown instanceof HomeHeader.TextMark);
        HomeHeader.TextMark words = (HomeHeader.TextMark) shown;
        assertTrue(words.centered);
        assertArrayEquals(new int[] {PINK}, words.colors);
        assertEquals("text\nChats\ncenter\ncolor\n#E1306C", HomeHeader.inUse(context));
        // Messenger's dark mode tint is for its own colors, so it doesn't paint over the one picked.
        words.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN));
        assertNull(words.getColorFilter());
        // Words named like a setting are still just words.
        Settings.preferences.edit().putString(HomeHeader.TEXT, "center").remove(HomeHeader.COLOR).putBoolean(HomeHeader.CENTER, false).commit();
        assertEquals("text\ncenter", HomeHeader.inUse(context));
        assertEquals("center", ((HomeHeader.TextMark) HomeHeader.dress(mark)).text);
    }

    @Test public void aPictureKeepsItsColorsSoOnlyCenterChangesIt() throws Exception {
        Bitmap picture = Bitmap.createBitmap(40, 20, Bitmap.Config.ARGB_8888);
        picture.eraseColor(Color.GREEN);
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(HomeHeader.file(context))) {
            assertTrue(picture.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        Settings.preferences.edit().putBoolean(HomeHeader.KEY, true).putInt(HomeHeader.COLOR, PINK).commit();
        String plain = HomeHeader.inUse(context);
        assertTrue(plain.startsWith("picture\n"));
        assertFalse("a color changes nothing a restart would show", plain.contains("color"));
        Settings.preferences.edit().putBoolean(HomeHeader.CENTER, true).commit();
        assertEquals(plain + "\ncenter", HomeHeader.inUse(context));
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aPickedColorPaintsTheWordmarksLettersAndNothingAroundThem() {
        GradientDrawable mark = wordmark(Color.BLUE);
        HomeHeader.WordmarkMark colored = new HomeHeader.WordmarkMark(mark, PINK, false);
        colored.setBounds(0, 0, 300, 60);
        Bitmap drawn = Bitmap.createBitmap(300, 60, Bitmap.Config.ARGB_8888);
        colored.draw(new Canvas(drawn));
        assertEquals(PINK, drawn.getPixel(150, 30));

        HomeHeader.WordmarkMark own = new HomeHeader.WordmarkMark(mark, null, false);
        own.setBounds(0, 0, 300, 60);
        Bitmap stock = Bitmap.createBitmap(300, 60, Bitmap.Config.ARGB_8888);
        own.draw(new Canvas(stock));
        assertEquals("without a color it draws as Messenger's does", Color.BLUE, stock.getPixel(150, 30));

        // A smaller wordmark in a wider slot: the color stays on its shape, the rest stays clear.
        GradientDrawable narrow = wordmark(Color.BLUE);
        HomeHeader.WordmarkMark small = new HomeHeader.WordmarkMark(narrow, PINK, false);
        small.setBounds(0, 0, 100, 60);
        Bitmap wide = Bitmap.createBitmap(300, 60, Bitmap.Config.ARGB_8888);
        small.draw(new Canvas(wide));
        assertEquals(PINK, wide.getPixel(50, 30));
        assertEquals(Color.TRANSPARENT, wide.getPixel(200, 30));
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void centeringMovesTheDrawingToTheMiddleOfTheScreen() {
        Activity screen = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(screen);
        View host = new View(screen);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(200, 50);
        place.leftMargin = 30;
        root.addView(host, place);
        screen.setContentView(root);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        int across = host.getRootView().getWidth();
        assertTrue(across > 0);
        int[] at = new int[2];
        host.getLocationInWindow(at);

        GradientDrawable mark = wordmark(Color.BLUE);
        Canvas canvas = new Canvas(Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888));
        assertEquals("no view to measure from leaves it where it is", 0f, HomeHeader.centerShift(mark, canvas, 10, 110), 0f);

        mark.setCallback(host);
        assertEquals(across / 2f - (at[0] + 60f), HomeHeader.centerShift(mark, canvas, 10, 110), 0.01f);
        // Through a drawable the header wraps it in, and with the canvas scaled the way the header scales it.
        HomeHeader.WordmarkMark wrapper = new HomeHeader.WordmarkMark(wordmark(Color.BLUE), null, true);
        wrapper.setCallback(host);
        mark.setCallback(wrapper);
        canvas.scale(2f, 2f);
        assertEquals((across / 2f - (at[0] + 120f)) / 2f, HomeHeader.centerShift(mark, canvas, 10, 110), 0.01f);
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void centeredWordsDrawAroundTheMiddleOfTheScreen() {
        Activity screen = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(screen);
        View host = new View(screen);
        root.addView(host, new FrameLayout.LayoutParams(-1, 60));
        screen.setContentView(root);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        int across = host.getRootView().getWidth();
        int[] at = new int[2];
        host.getLocationInWindow(at);

        HomeHeader.TextMark words = new HomeHeader.TextMark("HH", 60, 2000, new HomeHeader.Look(new int[] {Color.RED}, 0f, 1f, 0f));
        words.centered = true;
        words.setCallback(host);
        words.setBounds(0, 0, words.getIntrinsicWidth(), 60);
        Bitmap drawn = Bitmap.createBitmap(host.getWidth(), 60, Bitmap.Config.ARGB_8888);
        words.draw(new Canvas(drawn));
        int first = -1, last = -1;
        for (int x = 0; x < drawn.getWidth(); x++) {
            if (Color.alpha(drawn.getPixel(x, 30)) < 128) continue;
            if (first < 0) first = x;
            last = x;
        }
        assertTrue("the words drew", first >= 0);
        float middle = at[0] + (first + last) / 2f;
        assertEquals(across / 2f, middle, 3f);
        assertTrue("they moved off the start of the bar", first > 0);
    }

    @Test public void theColorRowsSaveAPickOrACodeAndCenterItIsASwitchUnderTheHeader() {
        assertEquals(HomeHeader.KEY, Settings.SUB_SWITCHES.get(HomeHeader.CENTER));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            Switch center = root.findViewWithTag(HomeHeader.CENTER);
            assertNotNull("Center it sits under the header", center);
            assertNotNull(root.findViewWithTag(MessageLogButton.HIDE_NEW_MESSAGE));

            View pink = root.findViewWithTag(String.format("%s_%06X", HomeHeader.COLOR, PINK & 0xFFFFFF));
            assertNotNull(pink);
            pink.performClick();
            assertEquals(PINK, Settings.preferences.getInt(HomeHeader.COLOR, 0));
            assertTrue(pink.isSelected());
            EditText code = root.findViewWithTag(HomeHeader.COLOR + "_code");
            assertEquals("#E1306C", code.getText().toString());

            code.setText("#12345");
            root.findViewWithTag(HomeHeader.COLOR + "_use").performClick();
            assertEquals("a wrong code saves nothing", PINK, Settings.preferences.getInt(HomeHeader.COLOR, 0));
            code.setText("#123456");
            root.findViewWithTag(HomeHeader.COLOR + "_use").performClick();
            assertEquals(0xFF123456, Settings.preferences.getInt(HomeHeader.COLOR, 0));
            assertFalse(pink.isSelected());

            View own = root.findViewWithTag(HomeHeader.COLOR + "_own");
            own.performClick();
            assertFalse(Settings.preferences.contains(HomeHeader.COLOR));
            assertTrue(own.isSelected());
            assertEquals("", code.getText().toString());
        }
    }

    @Test public void aBackupCarriesTheColor() {
        boolean listed = false;
        for (ChoiceCodec.Value value : ChoiceCodec.VALUES) {
            if (!HomeHeader.COLOR.equals(value.key)) continue;
            listed = true;
            assertEquals('i', value.type);
            assertEquals(HomeHeader.KEY, value.owner);
        }
        assertTrue(listed);
    }
}
