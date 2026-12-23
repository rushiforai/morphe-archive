/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** A message's file size on its picture or after its length (#169). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MediaSizesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int TEXT = 0;
    private static final int FILE = 9;
    private static final float DP = 1;

    private static final class Message {
        int type;
        long document;
        List<Integer> photo;
        boolean live;

        Message(int type, long document, Integer... photo) {
            this.type = type;
            this.document = document;
            this.photo = photo.length == 0 ? null : Arrays.asList(photo);
        }
    }

    private static final class Cell extends View {
        final Message message;
        RectF picture = new RectF(100, 200, 400, 600);

        Cell(Message message) {
            super(RuntimeEnvironment.getApplication());
            this.message = message;
        }
    }

    /** Keeps what was drawn on it. */
    private static final class Drawn extends Canvas {
        final List<String> texts = new ArrayList<>();
        final List<RectF> boxes = new ArrayList<>();
        final List<Float> lefts = new ArrayList<>();
        final List<Integer> backs = new ArrayList<>();
        final List<Integer> inks = new ArrayList<>();

        Drawn() { super(Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)); }

        @Override public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
            boxes.add(new RectF(rect));
            backs.add(paint.getAlpha());
        }

        @Override public void drawText(String text, float x, float y, Paint paint) {
            texts.add(text);
            lefts.add(x);
            inks.add(paint.getColor());
        }
    }

    private final TextPaint ink = new TextPaint();
    private final Paint back = new Paint();
    private float shown = 1;
    private int written;

    private final class Telegram implements MediaSizes.Host {
        @Override public Object message(Object cell) { return ((Cell) cell).message; }
        @Override public int type(Object message) { return ((Message) message).type; }
        @Override public boolean live(Object message) { return ((Message) message).live; }
        @Override public long documentBytes(Object message) { return ((Message) message).document; }
        @Override public List<?> photoSizes(Object message) { return ((Message) message).photo; }
        @Override public int photoSizeBytes(Object size) { return (Integer) size; }
        @Override public String words(long bytes) { written++; return bytes / 1000 + " KB"; }
        @Override public boolean picture(Object cell, RectF out) {
            if (((Cell) cell).picture == null) return false;
            out.set(((Cell) cell).picture);
            return true;
        }
        @Override public float shown(Object cell) { return shown; }
        @Override public Paint back(Object cell) { return back; }
        @Override public TextPaint ink() { return ink; }
        @Override public int inkColor(Object cell) { return Color.WHITE; }
    }

    @Before
    public void setUp() {
        MediaSizes.resetForTests();
        MediaSizes.host = new Telegram();
        for (BooleanSetting setting : Arrays.asList(Settings.MEDIA_SIZES, Settings.STICKER_SIZES)) {
            SettingReadsForTests.mend(setting);
            setting.resetToDefault();
        }
        ink.setColor(Color.RED);
        back.setAlpha(100);
    }

    @After
    public void tearDown() {
        MediaSizes.resetForTests();
        SettingReadsForTests.mend(Settings.MEDIA_SIZES);
        Settings.MEDIA_SIZES.resetToDefault();
        Settings.STICKER_SIZES.resetToDefault();
    }

    private static Drawn draw(Cell cell) {
        Drawn canvas = new Drawn();
        MediaSizes.draw(cell, canvas);
        return canvas;
    }

    private static Drawn draw(Message message) { return draw(new Cell(message)); }

    @Test
    public void nothingIsDrawnOrWrittenUntilTheSwitchIsOn() {
        assertFalse(Settings.MEDIA_SIZES.get());
        assertFalse(Settings.STICKER_SIZES.get());
        assertEquals(0, draw(new Message(MediaSizes.VIDEO, 5_000_000)).texts.size());
        assertEquals("0:12", MediaSizes.length(new Cell(new Message(MediaSizes.VOICE, 45_000)), "0:12"));
        assertEquals("nothing is even formatted", 0, written);
    }

    @Test
    public void photosVideosAndGifsGetTheirSizeInTheTopCorner() {
        Settings.MEDIA_SIZES.save(true);
        // A photo comes in several sizes; the biggest is the one a full download fetches.
        Drawn photo = draw(new Message(MediaSizes.PHOTO, 0, 1_000, 240_000, 90_000));
        assertEquals(List.of("240 KB"), photo.texts);
        assertEquals(104f, photo.boxes.get(0).left, 0.01f);
        assertEquals(204f, photo.boxes.get(0).top, 0.01f);
        assertEquals("one line high, like Telegram's", 16.5f, photo.boxes.get(0).height(), 0.01f);
        assertEquals(110f, photo.lefts.get(0), 0.01f);
        assertEquals(List.of(Color.WHITE), photo.inks);
        assertEquals(List.of("5000 KB"), draw(new Message(MediaSizes.VIDEO, 5_000_000)).texts);
        assertEquals(List.of("700 KB"), draw(new Message(MediaSizes.GIF, 700_000)).texts);
    }

    @Test
    public void everyItemOfAnAlbumGetsItsOwnSize() {
        Settings.MEDIA_SIZES.save(true);
        Drawn canvas = new Drawn();
        List<Cell> album = new ArrayList<>();
        for (int item = 1; item <= 3; item++) {
            Cell cell = new Cell(new Message(item == 2 ? MediaSizes.VIDEO : MediaSizes.PHOTO, item * 100_000, item * 100_000));
            cell.picture = new RectF(item * 200, 0, item * 200 + 190, 190);
            album.add(cell);
        }
        for (Cell cell : album) MediaSizes.draw(cell, canvas);
        assertEquals(List.of("100 KB", "200 KB", "300 KB"), canvas.texts);
        for (int item = 0; item < 3; item++) {
            assertTrue("each on its own picture", album.get(item).picture.contains(canvas.boxes.get(item)));
        }
    }

    @Test
    public void stickersNeedTheirOwnSwitchAndTheMainOne() {
        Message sticker = new Message(MediaSizes.STICKER, 30_000);
        Message moving = new Message(MediaSizes.MOVING_STICKER, 31_000);
        Settings.STICKER_SIZES.save(true);
        assertEquals("the main switch is off", 0, draw(sticker).texts.size());
        Settings.MEDIA_SIZES.save(true);
        assertEquals(List.of("30 KB"), draw(sticker).texts);
        assertEquals(List.of("31 KB"), draw(moving).texts);
        Settings.STICKER_SIZES.save(false);
        assertEquals(0, draw(sticker).texts.size());
        assertEquals(0, draw(moving).texts.size());
        assertEquals("other media keeps its size", 1, draw(new Message(MediaSizes.GIF, 700_000)).texts.size());
    }

    @Test
    public void onlyVoiceRoundVideosAndMusicWriteTheSizeAfterTheirLength() {
        Settings.MEDIA_SIZES.save(true);
        Settings.STICKER_SIZES.save(true);
        assertEquals("0:12 · 45 KB", MediaSizes.length(new Cell(new Message(MediaSizes.VOICE, 45_000)), "0:12"));
        assertEquals("0:30 · 1200 KB", MediaSizes.length(new Cell(new Message(MediaSizes.ROUND, 1_200_000)), "0:30"));
        assertEquals("0:00 / 3:45 · 4000 KB", MediaSizes.length(new Cell(new Message(MediaSizes.MUSIC, 4_000_000)), "0:00 / 3:45"));
        for (int type : new int[]{TEXT, MediaSizes.PHOTO, MediaSizes.VIDEO, MediaSizes.GIF, FILE, MediaSizes.STICKER}) {
            assertEquals("type " + type, "0:12", MediaSizes.length(new Cell(new Message(type, 45_000, 45_000)), "0:12"));
        }
        // Their pictures get no label as well, and neither does a document, which prints its own size.
        for (int type : new int[]{TEXT, MediaSizes.VOICE, MediaSizes.ROUND, MediaSizes.MUSIC, FILE}) {
            assertEquals("type " + type, 0, draw(new Message(type, 45_000, 45_000)).texts.size());
        }
    }

    /** The size ran into a sent song's time, since Telegram's own room there leaves out the ticks (S22, 2026-12-22). */
    @Test
    public void aSongIsMeasuredWithRoomForTheTicksAndNothingElseIs() {
        Cell song = new Cell(new Message(MediaSizes.MUSIC, 4_000_000));
        assertEquals("the switch off", "0:00 / 3:45", MediaSizes.measured(song, "0:00 / 3:45"));
        Settings.MEDIA_SIZES.save(true);
        String written = MediaSizes.length(song, "0:00 / 3:45"), measured = MediaSizes.measured(song, "0:00 / 3:45");
        assertTrue(measured, measured.startsWith(written));
        String room = measured.substring(written.length());
        assertEquals(3, room.length());
        for (char each : room.toCharArray()) assertEquals("an em space", 0x2003, each);
        assertEquals("0:12 · 45 KB", MediaSizes.measured(new Cell(new Message(MediaSizes.VOICE, 45_000)), "0:12"));
        assertEquals("0:30 · 1200 KB", MediaSizes.measured(new Cell(new Message(MediaSizes.ROUND, 1_200_000)), "0:30"));
        assertEquals("no size to add", "0:12", MediaSizes.measured(new Cell(new Message(MediaSizes.MUSIC, 0)), "0:12"));
        assertNull(MediaSizes.measured(song, null));
    }

    @Test
    public void aMessageWithoutASizeIsLeftAlone() {
        Settings.MEDIA_SIZES.save(true);
        // A view-once photo that's gone has no sizes left, and a video no document.
        assertEquals(0, draw(new Message(MediaSizes.PHOTO, 90_000)).texts.size());
        assertEquals(0, draw(new Message(MediaSizes.PHOTO, 0, 0)).texts.size());
        assertEquals(0, draw(new Message(MediaSizes.VIDEO, 0, 90_000)).texts.size());
        assertEquals("0:12", MediaSizes.length(new Cell(new Message(MediaSizes.VOICE, 0)), "0:12"));
        assertEquals("", MediaSizes.length(new Cell(new Message(MediaSizes.VOICE, 45_000)), ""));
        assertNull(MediaSizes.length(new Cell(new Message(MediaSizes.VOICE, 45_000)), null));
        assertEquals("0:12", MediaSizes.length(null, "0:12"));
        Cell hidden = new Cell(new Message(MediaSizes.VIDEO, 90_000));
        hidden.picture = null;
        assertEquals(0, draw(hidden).texts.size());
    }

    /** Telegram's label sits in the same corner: ours goes under it, and stays out when it prints the size already. */
    @Test
    public void theLabelKeepsClearOfTelegramsOwn() {
        Settings.MEDIA_SIZES.save(true);
        Cell video = new Cell(new Message(MediaSizes.VIDEO, 5_000_000));
        MediaSizes.labelAt(new RectF(104, 204, 160, 220.5f));
        Drawn under = draw(video);
        assertEquals(List.of("5000 KB"), under.texts);
        assertEquals("two below Telegram's", 222.5f, under.boxes.get(0).top, 0.01f);
        MediaSizes.labelAt(new RectF(104, 204, 160, 236));
        assertEquals("Telegram's second line is the size", 0, draw(video).texts.size());
        // The next picture has no label of Telegram's, so nothing carries over to it.
        assertEquals(204f, draw(video).boxes.get(0).top, 0.01f);
        MediaSizes.labelAt(new RectF(104, 204, 160, 220.5f));
        Settings.MEDIA_SIZES.save(false);
        draw(video);
        Settings.MEDIA_SIZES.save(true);
        assertEquals("nor from a picture drawn with the switch off", 204f, draw(video).boxes.get(0).top, 0.01f);
    }

    @Test
    public void aLivePhotosBadgeKeepsItsCorner() {
        Settings.MEDIA_SIZES.save(true);
        Message photo = new Message(MediaSizes.PHOTO, 0, 240_000);
        photo.live = true;
        assertEquals(232f, draw(photo).boxes.get(0).top, 0.01f);
    }

    @Test
    public void aPictureTooSmallForTheLabelGetsNone() {
        RectF out = new RectF();
        assertTrue(MediaSizes.place(new RectF(0, 0, 100, 100), null, false, 40, DP, out));
        assertEquals(new RectF(4, 4, 56, 20.5f), out);
        assertFalse("too narrow", MediaSizes.place(new RectF(0, 0, 59, 100), null, false, 40, DP, out));
        assertFalse("too low", MediaSizes.place(new RectF(0, 0, 100, 24), null, false, 40, DP, out));
        assertTrue(MediaSizes.place(new RectF(0, 0, 200, 200), null, false, 40, 2, out));
        assertEquals("everything but the text grows with the screen", new RectF(8, 8, 72, 41), out);
    }

    @Test
    public void telegramsPaintsGoBackAsTheyWere() {
        Settings.MEDIA_SIZES.save(true);
        shown = 0.5f;
        Drawn canvas = draw(new Message(MediaSizes.GIF, 700_000));
        assertEquals("fades with the cell's own labels", List.of(50), canvas.backs);
        assertEquals(127, Color.alpha(canvas.inks.get(0)));
        assertEquals(100, back.getAlpha());
        assertEquals(Color.RED, ink.getColor());
    }

    @Test
    public void aSizeIsPutIntoWordsOnceHoweverOftenItsDrawn() {
        Settings.MEDIA_SIZES.save(true);
        Cell cell = new Cell(new Message(MediaSizes.VIDEO, 5_000_000));
        for (int frame = 0; frame < 5; frame++) assertEquals(1, draw(cell).texts.size());
        assertEquals(1, written);
    }

    @Test
    public void aPauseAndABrokenReadKeepTelegramsLayout() {
        Settings.MEDIA_SIZES.save(true);
        Cell video = new Cell(new Message(MediaSizes.VIDEO, 5_000_000));
        Cell voice = new Cell(new Message(MediaSizes.VOICE, 45_000));
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        try {
            assertEquals(0, draw(video).texts.size());
            assertEquals("0:12", MediaSizes.length(voice, "0:12"));
        } finally {
            PauseForTests.resume();
        }
        assertEquals(1, draw(video).texts.size());
        SettingReadsForTests.breakReads(Settings.MEDIA_SIZES);
        assertEquals(0, draw(video).texts.size());
        assertEquals("0:12", MediaSizes.length(voice, "0:12"));
    }

    /** A build whose stubs were never filled in answers nothing, and the hooks still hand Telegram its own text back. */
    @Test
    public void unpatchedStubsChangeNothing() {
        MediaSizes.resetForTests();
        Settings.MEDIA_SIZES.save(true);
        assertEquals(0, draw(new Message(MediaSizes.VIDEO, 5_000_000)).texts.size());
        String length = "0:12";
        assertSame(length, MediaSizes.length(new Cell(new Message(MediaSizes.VOICE, 45_000)), length));
    }
}
