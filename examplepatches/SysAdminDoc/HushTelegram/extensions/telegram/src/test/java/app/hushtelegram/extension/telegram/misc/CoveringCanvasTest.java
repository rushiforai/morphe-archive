/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;
import android.graphics.RectF;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import app.hushtelegram.extension.shared.SettingsContextRule;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/**
 * The canvas a picture with the names hidden is drawn into (#130). Digits of Android's font are all
 * one width, so two numbers of one shape have to come out as the very same picture.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CoveringCanvasTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int WIDTH = 640, HEIGHT = 160;
    private static final String ONE = "Call 555-010-0123 now", OTHER = "Call 555-010-9876 now";

    private interface Drawn {
        void on(Canvas canvas);
    }

    private static TextPaint ink() {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(32);
        paint.setColor(Color.BLACK);
        return paint;
    }

    private static Bitmap page() {
        Bitmap page = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        page.eraseColor(Color.WHITE);
        return page;
    }

    private static Bitmap plain(Drawn drawn) {
        Bitmap page = page();
        drawn.on(new Canvas(page));
        return page;
    }

    private static Bitmap covered(ScreenshotPeople people, List<String> secrets, Drawn drawn) {
        Bitmap page = page();
        drawn.on(new CoveringCanvas(page, people, secrets));
        return page;
    }

    private static Bitmap covered(Drawn drawn) {
        return covered(new ScreenshotPeople(100), Collections.<String>emptyList(), drawn);
    }

    /** Two numbers can't be told apart in the covered pictures, and could in plain ones. */
    private static void hides(String how, Drawn one, Drawn other) {
        assertFalse(how + ": told apart without the cover", plain(one).sameAs(plain(other)));
        Bitmap cover = covered(one);
        assertTrue(how + ": the same with it", cover.sameAs(covered(other)));
        assertFalse(how + ": something is drawn", cover.sameAs(page()));
    }

    private static void allOf(Bitmap page, int left, int top, int right, int bottom, int color) {
        for (int y = top; y < bottom; y++) {
            for (int x = left; x < right; x++) assertEquals("at " + x + "," + y, Integer.toHexString(color), Integer.toHexString(page.getPixel(x, y)));
        }
    }

    @Test public void everyWayOfDrawingTextCoversANumber() {
        Paint ink = ink();
        hides("text", c -> c.drawText(ONE, 10, 80, ink), c -> c.drawText(OTHER, 10, 80, ink));
        hides("a part of a text", c -> c.drawText(ONE, 2, 15, 10, 80, ink), c -> c.drawText(OTHER, 2, 15, 10, 80, ink));
        hides("a part of other characters", c -> c.drawText(new StringBuilder(ONE), 0, 21, 10, 80, ink), c -> c.drawText(new StringBuilder(OTHER), 0, 21, 10, 80, ink));
        hides("characters", c -> c.drawText(ONE.toCharArray(), 0, 21, 10, 80, ink), c -> c.drawText(OTHER.toCharArray(), 0, 21, 10, 80, ink));
        hides("a run", c -> c.drawTextRun(ONE, 0, 21, 0, 21, 10, 80, false, ink), c -> c.drawTextRun(OTHER, 0, 21, 0, 21, 10, 80, false, ink));
        hides("a run of characters", c -> c.drawTextRun(ONE.toCharArray(), 0, 21, 0, 21, 10, 80, false, ink),
                c -> c.drawTextRun(OTHER.toCharArray(), 0, 21, 0, 21, 10, 80, false, ink));
        hides("right to left", c -> c.drawTextRun(ONE, 0, 21, 0, 21, 10, 80, true, ink), c -> c.drawTextRun(OTHER, 0, 21, 0, 21, 10, 80, true, ink));
        // A run that begins in the middle of the number still belongs to it.
        hides("a run from the middle", c -> c.drawTextRun(ONE, 9, 21, 0, 21, 10, 80, false, ink), c -> c.drawTextRun(OTHER, 9, 21, 0, 21, 10, 80, false, ink));
    }

    @Test public void aLayoutCoversANumberOnOneLineOrAcrossTwo() {
        for (int width : new int[] {600, 170}) {
            hides("a layout " + width + " wide", c -> laidOut(ONE, width).draw(c), c -> laidOut(OTHER, width).draw(c));
        }
    }

    private static Layout laidOut(String text, int width) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), ink(), width).setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE).build();
    }

    @Test public void theBlockIsSolidInTheTextsColorAndTheRestIsUntouched() {
        TextPaint ink = ink();
        ink.setColor(0x80336699);
        Drawn drawn = c -> c.drawText(ONE, 10, 80, ink);
        Bitmap cover = covered(drawn);
        Bitmap bare = plain(drawn);
        int from = 10 + (int) Math.ceil(ink.measureText("Call ")) + 1;
        int to = 10 + (int) ink.measureText("Call 555-010-0123") - 1;
        allOf(cover, from, 80 + (int) ink.ascent() + 1, to, 80 + (int) ink.descent() - 1, 0xFF336699);
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < from - 3; x++) assertEquals(bare.getPixel(x, y), cover.getPixel(x, y));
            for (int x = to + 4; x < WIDTH; x++) assertEquals(bare.getPixel(x, y), cover.getPixel(x, y));
        }
    }

    @Test public void alignedTextIsCoveredWhereItStands() {
        for (Paint.Align align : Paint.Align.values()) {
            TextPaint ink = ink();
            ink.setTextAlign(align);
            hides(align.name(), c -> c.drawText(ONE, 320, 80, ink), c -> c.drawText(OTHER, 320, 80, ink));
            float width = ink.measureText(ONE);
            float left = align == Paint.Align.LEFT ? 320 : align == Paint.Align.CENTER ? 320 - width / 2 : 320 - width;
            int middle = (int) (left + ink.measureText("Call 555-0"));
            assertEquals(align.name(), Color.BLACK, covered(c -> c.drawText(ONE, 320, 80, ink)).getPixel(middle, 70));
        }
    }

    @Test public void aTextWithNothingToHideIsTelegramsOwn() {
        Drawn drawn = c -> {
            c.drawText("See you at 10:30 on 12.21.2026", 10, 50, ink());
            c.translate(10, 60);
            laidOut("It was 1 500 000 views", 600).draw(c);
        };
        assertTrue(covered(drawn).sameAs(plain(drawn)));
    }

    @Test public void clearTextStaysClear() {
        TextPaint ink = ink();
        ink.setColor(Color.TRANSPARENT);
        assertTrue(covered(c -> c.drawText(ONE, 10, 80, ink)).sameAs(page()));
    }

    @Test public void aFullNameInAMessageIsCovered() {
        ScreenshotPeople people = new ScreenshotPeople(100);
        people.person(1, "Ann Lee", false);
        CoveringCanvas canvas = new CoveringCanvas(page(), people, Collections.<String>emptyList());
        List<int[]> ranges = canvas.covered("Is Ann Lee coming?");
        assertEquals(1, ranges.size());
        assertArrayEquals(new int[] {3, 10}, ranges.get(0));
        assertTrue(canvas.covered("Is Ann coming?").isEmpty());
    }

    /** A row draws the lines of a quote and of a file name by themselves, and one may hold half a number. */
    @Test public void aPieceOfANumberOnALineOfItsOwnIsCovered() {
        CoveringCanvas canvas = new CoveringCanvas(page(), new ScreenshotPeople(100), Arrays.asList("555-010-0123", "Mary Ann"));
        assertPieces(canvas, "Call 555-010-", "555-010-");
        assertPieces(canvas, "0123 now", "0123");
        assertPieces(canvas, "010-0123", "010-0123");
        assertPieces(canvas, "Ask Mary Ann.", "Mary Ann");
        assertPieces(canvas, "Mary", "Mary");
        assertPieces(canvas, "Annual report");
        assertPieces(canvas, "I like summary");
        assertPieces(canvas, "Nothing here");
    }

    private static void assertPieces(CoveringCanvas canvas, String line, String... parts) {
        List<String> found = new ArrayList<>();
        for (int[] range : canvas.covered(line)) found.add(line.substring(range[0], range[1]));
        assertEquals(line, Arrays.asList(parts), found);
    }

    @Test public void textThatCantBeCoveredInPlaceIsLeftOut() {
        Path path = new Path();
        path.moveTo(10, 80);
        path.lineTo(600, 80);
        float[] at = new float[ONE.length() * 2];
        for (int i = 0; i < ONE.length(); i++) {
            at[2 * i] = 10 + 20 * i;
            at[2 * i + 1] = 80;
        }
        Paint ink = ink();
        assertTrue(covered(c -> c.drawTextOnPath(ONE, path, 0, 0, ink)).sameAs(page()));
        assertTrue(covered(c -> c.drawTextOnPath(ONE.toCharArray(), 0, ONE.length(), path, 0, 0, ink)).sameAs(page()));
        assertTrue(covered(c -> c.drawPosText(ONE, at, ink)).sameAs(page()));
        assertFalse(covered(c -> c.drawTextOnPath("Nothing here", path, 0, 0, ink)).sameAs(page()));
        Picture picture = new Picture();
        picture.beginRecording(WIDTH, HEIGHT).drawText(ONE, 10, 80, ink);
        picture.endRecording();
        assertTrue("a recording can hold any text", covered(c -> c.drawPicture(picture)).sameAs(page()));
    }

    @Test public void aPhotoIsAPlainCircle() {
        Bitmap page = page();
        CoveringCanvas canvas = new CoveringCanvas(page, new ScreenshotPeople(100), Collections.<String>emptyList());
        Object photo = new Object();
        canvas.photo(photo);
        canvas.photo(null);
        assertTrue(canvas.showsPhoto(photo));
        assertFalse(canvas.showsPhoto(new Object()));
        canvas.drawPlainCircle(new RectF(20, 20, 80, 80));
        assertEquals(0xFF9E9E9E, page.getPixel(50, 50));
        assertEquals("the corner", Color.WHITE, page.getPixel(21, 21));
        assertEquals(Color.WHITE, page.getPixel(90, 50));
    }
}
