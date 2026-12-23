/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.View;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/** The box under a voice message (#124): the room it takes in Telegram's message row, and when it takes none. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 33, qualifiers = "w411dp-h891dp-420dpi", shadows = {VoiceTextBubbleTest.Row.class, VoiceTextBubbleTest.Menu.class, VoiceTextBubbleTest.Kind.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class VoiceTextBubbleTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int WIDTH = 1000, NATURAL = 180, LEFT = 30, RIGHT = 640;

    static final class Message {
        final int kind;
        final int id;
        final boolean mine;

        Message(int kind, int id, boolean mine) {
            this.kind = kind;
            this.id = id;
            this.mine = mine;
        }

        VoiceTextStore.Key key() { return new VoiceTextStore.Key(12L, id, 900L + id); }
    }

    /** Telegram's message row: it measures and draws through the two hooks. */
    static final class Cell extends View {
        Message message;
        /** Telegram's own height, over {@link #NATURAL} when it keeps space under a short last message. */
        int height = NATURAL;
        int asked;

        Cell(Context context) { super(context); }

        @Override protected void onMeasure(int width, int spec) {
            setMeasuredDimension(MeasureSpec.getSize(width), VoiceTextBubble.measured(this, NATURAL, height, width));
        }

        @Override protected void onDraw(Canvas canvas) { VoiceTextBubble.draw(this, canvas); }

        @Override public void requestLayout() {
            asked++;
            super.requestLayout();
        }

        int measure() {
            forceLayout();
            measure(MeasureSpec.makeMeasureSpec(WIDTH, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            layout(0, 0, WIDTH, getMeasuredHeight());
            return getMeasuredHeight();
        }

        Bitmap picture() {
            Bitmap bitmap = Bitmap.createBitmap(WIDTH, Math.max(getHeight(), NATURAL + 400), Bitmap.Config.ARGB_8888);
            draw(new Canvas(bitmap));
            return bitmap;
        }
    }

    @Implements(value = VoiceTextBubble.class, isInAndroidSdk = false)
    public static class Row {
        @Implementation protected static Object message(Object cell) { return ((Cell) cell).message; }
        @Implementation protected static int left(Object cell) { return LEFT; }
        @Implementation protected static int right(Object cell) { return RIGHT; }
        @Implementation protected static boolean outgoing(Object message) { return ((Message) message).mine; }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        @Implementation protected static int id(Object message) { return ((Message) message).id; }
        @Implementation protected static long dialog(Object message) { return 12L; }
    }

    @Implements(value = VoiceText.class, isInAndroidSdk = false)
    public static class Kind {
        @Implementation protected static int kind(Object message) { return ((Message) message).kind; }
        @Implementation protected static long sound(Object message) { return 900L + ((Message) message).id; }
    }

    private Cell cell;

    @Before public void setUp() throws Exception {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.READ_AS_TEXT);
        Settings.MESSAGE_MENU_READ_AS_TEXT.save(true);
        cell = new Cell(RuntimeEnvironment.getApplication());
        cell.message = new Message(VoiceText.VOICE, 1, false);
    }

    @After public void restore() throws Exception {
        VoiceText.clearForTests();
        VoiceTextBubble.clearForTests();
        settle();
        VoiceTextStore.forgetAll(RuntimeEnvironment.getApplication());
        VoiceTextStore.restartForTests();
        Settings.MESSAGE_MENU_READ_AS_TEXT.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    /** The first and last row and column with anything drawn, or null for an empty picture. */
    private static int[] drawn(Bitmap picture) {
        int top = -1, bottom = -1, left = picture.getWidth(), right = -1;
        int[] line = new int[picture.getWidth()];
        for (int y = 0; y < picture.getHeight(); y++) {
            picture.getPixels(line, 0, line.length, 0, y, line.length, 1);
            for (int x = 0; x < line.length; x++) {
                if (line[x] == 0) continue;
                if (top < 0) top = y;
                bottom = y;
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
        }
        return top < 0 ? null : new int[] {top, bottom, left, right};
    }

    @Test public void theRowKeepsTelegramsHeightWhileTheSwitchIsOff() {
        VoiceTextStore.keep(cell.message.key(), "words", true);
        Settings.MESSAGE_MENU_READ_AS_TEXT.save(false);
        assertEquals(NATURAL, cell.measure());
        cell.height = 700;
        assertEquals("with the space under a short last message", 700, cell.measure());
        assertNull(drawn(cell.picture()));
    }

    @Test public void aRowWithNothingReadAndAnyOtherMessageKeepTheirHeightToo() {
        assertEquals("a voice message nobody asked to read", NATURAL, cell.measure());
        cell.message = new Message(0, 1, false);
        VoiceTextStore.keep(cell.message.key(), "words", true);
        assertEquals("a photo", NATURAL, cell.measure());
        cell.message = null;
        assertEquals("a row with no message yet", NATURAL, cell.measure());
        assertNull(drawn(cell.picture()));
        assertEquals("something that isn't a view", 55, VoiceTextBubble.measured(new Object(), 20, 55, WIDTH));
    }

    @Test public void theTextSitsUnderTheBubbleAndNothingIsDrawnOnTheMessage() {
        VoiceTextStore.keep(cell.message.key(), "see you at five", true);
        int height = cell.measure();
        VoiceTextBubble.Box box = VoiceTextBubble.boxForTests(cell);
        assertEquals("room for the box", NATURAL + box.taken(), height);
        int[] drawn = drawn(cell.picture());
        assertNotNull(drawn);
        assertTrue("starts under the message: " + drawn[0], drawn[0] >= NATURAL);
        assertTrue("ends inside the row: " + drawn[1] + " of " + height, drawn[1] < height);
        assertTrue("under the bubble's start: " + drawn[2], drawn[2] >= LEFT && drawn[2] < LEFT + 40);
    }

    @Test public void yourOwnMessagesBoxEndsWhereItsBubbleDoes() {
        cell.message = new Message(VoiceText.VOICE, 1, true);
        VoiceTextStore.keep(cell.message.key(), "ok", true);
        cell.measure();
        int[] drawn = drawn(cell.picture());
        assertTrue("under the bubble's end: " + drawn[3], drawn[3] <= RIGHT && drawn[3] > RIGHT - 40);
        assertEquals("all of it drawn", VoiceTextBubble.boxForTests(cell).width, drawn[3] - drawn[2] + 1, 2);
    }

    @Test public void theSpaceUnderAShortLastMessageIsUsedBeforeTheRowGrows() {
        VoiceTextStore.keep(cell.message.key(), "ok", true);
        cell.height = 900;
        assertEquals(900, cell.measure());
        assertEquals(NATURAL, VoiceTextBubble.boxForTests(cell).top);
    }

    @Test public void aLongTextTakesMoreLinesUpToTheLimit() {
        VoiceTextStore.keep(cell.message.key(), "ok", true);
        int one = cell.measure();
        StringBuilder words = new StringBuilder();
        for (int i = 0; i < 60; i++) words.append("quite a lot to say ");
        VoiceTextStore.keep(cell.message.key(), words.toString(), true);
        int more = cell.measure();
        assertTrue(one + " then " + more, more > one * 2);
        for (int i = 0; i < 2000; i++) words.append("quite a lot to say ");
        VoiceTextStore.keep(cell.message.key(), words.toString(), true);
        cell.measure();
        assertEquals(VoiceTextBubble.MOST_LINES, VoiceTextBubble.boxForTests(cell).body.getLineCount());
    }

    @Test public void aRowReusedForAnotherMessageDrawsNothingOfTheLastOne() throws Exception {
        VoiceTextStore.keep(cell.message.key(), "words", true);
        assertTrue(cell.measure() > NATURAL);
        cell.message = new Message(VoiceText.VOICE, 2, false);
        cell.asked = 0;
        assertNull("drawn before it's measured again", drawn(cell.picture()));
        settle();
        assertTrue("and measured again for it", cell.asked > 0);
        assertEquals(NATURAL, cell.measure());
    }

    @Test public void onlyTheMessagesOwnRowIsMeasuredAgainWhenItsTextChanges() {
        Cell other = new Cell(RuntimeEnvironment.getApplication());
        other.message = new Message(VoiceText.VOICE, 2, false);
        cell.measure();
        other.measure();
        cell.asked = other.asked = 0;
        VoiceTextBubble.changed(cell.message.key());
        assertEquals(1, cell.asked);
        assertEquals(0, other.asked);
    }

    @Test public void textsFromLastTimeAppearOnceTheyreRead() throws Exception {
        VoiceTextStore.keep(cell.message.key(), "from yesterday", false);
        settle();
        VoiceTextStore.restartForTests();
        assertEquals("not read yet", NATURAL, cell.measure());
        cell.asked = 0;
        settle();
        assertTrue("the row is measured again", cell.asked > 0);
        assertTrue(cell.measure() > NATURAL);
    }
}
