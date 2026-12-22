/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.pinterest.ui.ArrowMark;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Long-press View over a grid (#48): it opens on the picture the cell already shows, a sideways
 * swipe or an arrow moves to the pin before or after it in the grid, a swipe up or down closes it,
 * and Open pin opens the pin's own page. Every picture comes from a table, so nothing reaches the
 * network, and the grid's cells carry their pins as tags.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = GridDownloadsTest.Cells.class,
        instrumentedPackages = "app.hushpinterest.extension.pinterest.actions")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PinViewerFeedTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final List<String> urls = new CopyOnWriteArrayList<>();
    private Activity activity;
    private RecyclerView grid;
    private PinTransfer.Connection previousConnection;

    @Before public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        Utils.setActivity(activity);
        PauseForTests.resume();
        grid = new RecyclerView(activity);
        activity.setContentView(grid);
        grid.layout(0, 0, 400, 600);
        previousConnection = CopyImage.connection;
        byte[] picture = FileHostForTests.picture(40, 30, Bitmap.CompressFormat.PNG);
        CopyImage.connection = new PinTransfer.Connection() {
            @Override public HttpURLConnection open(URI uri) throws java.io.IOException {
                urls.add(uri.toString());
                boolean known = uri.toString().endsWith(".png");
                return new FileHostForTests.Answer(uri.toURL(), known ? 200 : 404,
                        new FileHostForTests.Body(known ? picture : new byte[0]))
                        .header("Content-Type", "image/png").header("Content-Length", String.valueOf(known ? picture.length : 0));
            }
        };
        ShadowToast.reset();
        File[] left = CopiedImages.viewDir(activity).listFiles();
        if (left != null) for (File file : left) file.delete();
    }

    @After public void tearDown() throws Exception {
        Dialog open = ShadowDialog.getLatestDialog();
        if (open != null) open.dismiss();
        settle();
        CopyImage.connection = previousConnection;
        Settings.VIEWER_ARROWS.resetToDefault();
        Settings.PLAIN_ARROWS.resetToDefault();
        Settings.VOLUME_KEYS_CHANGE_PINS.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Utils.setActivity(null);
    }

    private static Map<String, Object> picture(String id) {
        return Map.of("id", id, "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/originals/" + id + ".png", "width", 40, "height", 30)));
    }

    private static Map<String, Object> video(String id) {
        return Map.of("id", id, "videos", Map.of("video_list", Map.of(
                "large", Map.of("url", "https://v.pinimg.com/" + id + ".mp4", "width", 1920, "height", 1080))));
    }

    private View cell(Object pin, int top) {
        View cell = new View(activity);
        cell.setTag(pin);
        grid.addView(cell);
        cell.layout(0, top, 200, top + 100);
        return cell;
    }

    /** The first picture, a video, then two more pictures, top to bottom. */
    private void fourCells() {
        cell(picture("1"), 0);
        cell(video("2"), 100);
        cell(picture("3"), 200);
        cell(picture("4"), 300);
    }

    /**
     * Lays the cells out again where {@link #fourCells} put them. The stand-in grid is a plain
     * LinearLayout, so the layout pass a settle runs lines them up side by side, the first one
     * filling the grid and the rest off it, and a viewer opened after that reads one pin.
     */
    private void restack() {
        grid.layout(0, 0, 400, 600);
        for (int i = 0; i < grid.getChildCount(); i++) grid.getChildAt(i).layout(0, i * 100, 200, i * 100 + 100);
    }

    private PinViewer.Screen screen() {
        Dialog latest = ShadowDialog.getLatestDialog();
        assertTrue("the viewer's screen", latest instanceof PinViewer.Screen);
        return (PinViewer.Screen) latest;
    }

    private static String shownId(PinViewer.Screen screen) {
        return PinMedia.id(screen.pin());
    }

    /** A swipe the finger made from right to left, as a fling reports it. */
    private static boolean swipeLeft(PinViewer.Screen screen) {
        return screen.picture.swiped(-400, 10, -3000, 50);
    }

    private static boolean swipeRight(PinViewer.Screen screen) {
        return screen.picture.swiped(400, -10, 3000, -50);
    }

    @Test public void aSidewaysSwipeMovesThroughTheGridAndPassesVideosOver() throws Exception {
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        settle();
        assertNotNull(screen.picture.bitmap());

        assertTrue(swipeLeft(screen));
        assertEquals("the video is passed over", "3", shownId(screen));
        assertEquals(View.VISIBLE, screen.spinner.getVisibility());
        settle();
        assertNotNull(screen.picture.bitmap());
        assertEquals(View.GONE, screen.spinner.getVisibility());
        assertTrue(urls.contains("https://i.pinimg.com/originals/3.png"));
        assertTrue("no video is fetched", urls.stream().noneMatch(url -> url.contains(".mp4")));

        assertTrue(swipeLeft(screen));
        assertEquals("4", shownId(screen));
        settle();
        assertTrue("the last pin stays", swipeLeft(screen));
        assertEquals("4", shownId(screen));
        assertTrue(swipeRight(screen));
        assertEquals("3", shownId(screen));
        assertTrue(swipeRight(screen));
        assertEquals("1", shownId(screen));
        settle();
        assertTrue(screen.isShowing());
        assertEquals("nothing went wrong, no toast", 0, ShadowToast.shownToastCount());
        assertEquals("nothing of them stays on disk", 0, CopiedImages.count(CopiedImages.viewDir(activity)));
    }

    /** Swipes while a picture is still on its way: only the pin the screen ends on is shown, and the next one is fetched once that lands. */
    @Test public void swipingOnBeforeAPictureLandsShowsTheLastPinSwipedTo() throws Exception {
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        swipeLeft(screen);
        swipeLeft(screen);
        assertEquals("4", shownId(screen));
        settle();
        assertNotNull(screen.picture.bitmap());
        assertFalse("the pin passed on the way isn't fetched", urls.contains("https://i.pinimg.com/originals/3.png"));
        assertTrue(urls.contains("https://i.pinimg.com/originals/4.png"));
    }

    @Test public void aSwipeUpOrDownCloses() throws Exception {
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        settle();
        assertTrue(screen.picture.swiped(5, 500, 40, 4000));
        assertFalse(screen.isShowing());

        assertTrue(PinViewer.open(picture("3"), activity));
        PinViewer.Screen again = screen();
        settle();
        assertTrue(again.picture.swiped(-5, -500, -40, -4000));
        assertFalse(again.isShowing());
    }

    @Test public void aZoomedPictureTakesASwipeAsADrag() throws Exception {
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        settle();
        screen.picture.layout(0, 0, 400, 800);
        screen.picture.zoomBy(3f, 200, 400);
        assertTrue(screen.picture.zoomed());
        assertFalse(swipeLeft(screen));
        assertFalse(screen.picture.swiped(0, 500, 0, 4000));
        assertEquals("1", shownId(screen));
        assertTrue(screen.isShowing());
    }

    @Test public void itOpensOnThePictureTheCellShowsAndTheFullOneTakesItsPlace() throws Exception {
        FrameLayout pictured = new FrameLayout(activity);
        pictured.setTag(picture("1"));
        ImageView shown = new ImageView(activity);
        Bitmap small = Bitmap.createBitmap(20, 15, Bitmap.Config.ARGB_8888);
        shown.setImageDrawable(new BitmapDrawable(activity.getResources(), small));
        pictured.addView(shown);
        grid.addView(pictured);
        pictured.layout(0, 0, 200, 150);
        shown.layout(0, 0, 200, 150);

        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        Bitmap first = screen.picture.bitmap();
        assertNotNull("the grid's own picture shows at once", first);
        assertNotSame("the viewer keeps its own copy", small, first);
        assertEquals(20, first.getWidth());
        assertEquals("no spinner over it", View.GONE, screen.spinner.getVisibility());
        settle();
        assertEquals("the full-size picture took its place", 40, screen.picture.bitmap().getWidth());
        assertEquals(List.of("https://i.pinimg.com/originals/1.png"), urls);
    }

    /**
     * A cell that paints itself, the way Pinterest's grid cells do, paints the title and the
     * three-dot button under the picture (#48). View opens on the picture alone, cut at the pin's
     * own proportions, here and after an arrow or swipe, and keeps only that if the fetch fails.
     */
    @Test public void aCellThatPaintsItsTitleAndDotsOpensOnThePictureAlone() throws Exception {
        Map<String, Object> missing = Map.of("id", "9", "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/originals/9.jpg", "width", 40, "height", 30)));
        paintedCell(picture("1"), 0);
        paintedCell(missing, 250);

        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        assertPictureOnly(screen.picture.bitmap());
        assertEquals("no spinner over it", View.GONE, screen.spinner.getVisibility());
        settle();
        // The settle's layout pass lines the stand-in grid's cells up its own way: put them back.
        grid.layout(0, 0, 400, 600);
        grid.getChildAt(0).layout(0, 0, 200, 250);
        grid.getChildAt(1).layout(0, 250, 200, 500);

        assertTrue(swipeLeft(screen));
        assertEquals("9", shownId(screen));
        assertPictureOnly(screen.picture.bitmap());
        settle();
        assertTrue("a failed fetch keeps the picture", screen.isShowing());
        assertPictureOnly(screen.picture.bitmap());
    }

    /** Without the pin's size there's no telling where its picture ends, so View waits for the full one. */
    @Test public void aPaintedCellWithoutASizeGivesNoStandIn() throws Exception {
        Map<String, Object> unsized = Map.of("id", "1", "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/originals/1.png")));
        paintedCell(unsized, 0);

        assertTrue(PinViewer.open(unsized, activity));
        PinViewer.Screen screen = screen();
        assertNull("no title and dots while it loads", screen.picture.bitmap());
        assertEquals(View.VISIBLE, screen.spinner.getVisibility());
        settle();
        assertEquals("the full picture lands", 40, screen.picture.bitmap().getWidth());
    }

    /** 200 wide, a 4:3 picture in red on top (150 tall) and the title and dots in blue under it. */
    private void paintedCell(Object pin, int top) {
        View cell = new View(activity) {
            @Override protected void onDraw(android.graphics.Canvas canvas) {
                android.graphics.Paint paint = new android.graphics.Paint();
                paint.setColor(0xFFCC2233);
                canvas.drawRect(0, 0, 200, 150, paint);
                paint.setColor(0xFF2233CC);
                canvas.drawRect(0, 150, 200, 250, paint);
            }
        };
        cell.setWillNotDraw(false);
        cell.setTag(pin);
        grid.addView(cell);
        cell.layout(0, top, 200, top + 250);
    }

    private static void assertPictureOnly(Bitmap shown) {
        assertNotNull("the cell's picture shows at once", shown);
        assertEquals(200, shown.getWidth());
        assertEquals("cut at the picture's 4:3", 150, shown.getHeight());
        assertEquals(0xFFCC2233, shown.getPixel(100, 75));
        assertEquals("no title or dots at the bottom", 0xFFCC2233, shown.getPixel(100, 149));
    }

    /** With the picture already on the screen, a failed fetch keeps it rather than closing. */
    @Test public void aFailedFetchKeepsThePictureAlreadyShowing() throws Exception {
        Map<String, Object> missing = Map.of("id", "9", "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/originals/9.jpg", "width", 40, "height", 30)));
        FrameLayout pictured = new FrameLayout(activity);
        pictured.setTag(missing);
        ImageView shown = new ImageView(activity);
        shown.setImageDrawable(new BitmapDrawable(activity.getResources(), Bitmap.createBitmap(20, 15, Bitmap.Config.ARGB_8888)));
        pictured.addView(shown);
        grid.addView(pictured);
        pictured.layout(0, 0, 200, 150);
        shown.layout(0, 0, 200, 150);

        assertTrue(PinViewer.open(missing, activity));
        PinViewer.Screen screen = screen();
        settle();
        assertTrue(screen.isShowing());
        assertEquals(20, screen.picture.bitmap().getWidth());
        assertEquals(0, ShadowToast.shownToastCount());
    }

    @Test public void openPinOpensThePinsPageInPinterestAndCloses() throws Exception {
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        assertNotNull(screen.openPin);
        assertEquals("Open pin", String.valueOf(screen.openPin.getText()));
        swipeLeft(screen);
        assertTrue(screen.openPin.performClick());
        Intent opened = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull(opened);
        assertEquals(Intent.ACTION_VIEW, opened.getAction());
        assertEquals("the pin shown now", "https://www.pinterest.com/pin/3/", String.valueOf(opened.getData()));
        assertEquals("Pinterest itself opens it", activity.getPackageName(), opened.getPackage());
        assertFalse(screen.isShowing());
    }

    @Test public void arrowsShowOnlyWithTheirSwitchAndMoveLikeASwipe() throws Exception {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_MENU, PatchFamily.Capability.LONG_PRESS_VIEW));
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen off = screen();
        assertNull("arrows start off", off.next);
        assertNull(off.previous);
        off.dismiss();
        settle();
        restack();

        Settings.VIEWER_ARROWS.save(true);
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        assertNotNull(screen.next);
        assertEquals("Next pin", String.valueOf(screen.next.getContentDescription()));
        assertEquals("Previous pin", String.valueOf(screen.previous.getContentDescription()));
        assertFalse(((ArrowMark) screen.next).pointsLeft());
        assertTrue(((ArrowMark) screen.previous).pointsLeft());
        assertTrue(screen.next.performClick());
        assertEquals("the next arrow passes the video over like a swipe", "3", shownId(screen));
        assertTrue(screen.previous.performClick());
        assertEquals("1", shownId(screen));
        screen.dismiss();
        settle();

        grid.removeAllViews();
        assertTrue("a pin with no grid around it still opens", PinViewer.open(picture("1"), activity));
        assertNull("with nothing to move to, no arrows", screen().next);
    }

    /** #67: `Plain arrows` draws View's arrows without their circle too, the way it draws a pin page's. */
    @Test public void arrowsFollowPlainArrows() throws Exception {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_MENU, PatchFamily.Capability.LONG_PRESS_VIEW));
        Settings.VIEWER_ARROWS.save(true);
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen circled = screen();
        assertFalse("Plain arrows off, the arrows keep their circle", ((ArrowMark) circled.next).plain());
        assertFalse(((ArrowMark) circled.previous).plain());
        circled.dismiss();
        settle();
        restack();

        Settings.PLAIN_ARROWS.save(true);
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen plain = screen();
        assertTrue("Plain arrows on, View draws them plain", ((ArrowMark) plain.next).plain());
        assertTrue(((ArrowMark) plain.previous).plain());
    }

    private static boolean key(PinViewer.Screen screen, int code, int repeat) {
        long now = SystemClock.uptimeMillis();
        return screen.onKeyDown(code, new KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, repeat));
    }

    private static boolean keyUp(PinViewer.Screen screen, int code) {
        long now = SystemClock.uptimeMillis();
        return screen.onKeyUp(code, new KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0));
    }

    @Test public void volumeButtonsMoveTheViewerOnlyWithTheirSwitch() throws Exception {
        int down = KeyEvent.KEYCODE_VOLUME_DOWN, up = KeyEvent.KEYCODE_VOLUME_UP;
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_MENU,
                PatchFamily.Capability.LONG_PRESS_VIEW, PatchFamily.Capability.VOLUME_KEYS));
        fourCells();
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen off = screen();
        assertFalse("off, the press goes on to change the volume", key(off, down, 0));
        assertFalse(keyUp(off, down));
        assertEquals("1", shownId(off));
        off.dismiss();
        settle();
        restack();

        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        assertTrue(PinViewer.open(picture("1"), activity));
        PinViewer.Screen screen = screen();
        assertTrue(key(screen, down, 0));
        assertTrue("a held button moves one pin", key(screen, down, 1));
        assertTrue(keyUp(screen, down));
        assertEquals("volume down passes the video over like a swipe", "3", shownId(screen));
        assertTrue(key(screen, up, 0));
        assertTrue(keyUp(screen, up));
        assertEquals("1", shownId(screen));
        assertFalse("other keys go on as always", key(screen, KeyEvent.KEYCODE_MEDIA_NEXT, 0));
        screen.dismiss();
        settle();

        grid.removeAllViews();
        assertTrue(PinViewer.open(picture("1"), activity));
        assertFalse("with no grid to move through, the volume changes", key(screen(), down, 0));
    }

    /** The order of the grid's pins, kept as the viewer scrolls it and reads it again. */
    @Test public void readingTheGridAgainKeepsItsOrder() {
        PinViewer.Feed feed = new PinViewer.Feed(grid);
        feed.merge(List.of(picture("1"), picture("2"), picture("3")), true);
        feed.merge(List.of(picture("2"), picture("3"), picture("4"), picture("5")), true);
        assertEquals(List.of("1", "2", "3", "4", "5"), feed.ids());
        feed.merge(List.of(picture("0"), picture("1")), false);
        assertEquals(List.of("0", "1", "2", "3", "4", "5"), feed.ids());
        feed.merge(List.of(picture("8")), true);
        feed.merge(List.of(picture("7")), false);
        assertEquals("nothing in common goes on the end it scrolled to",
                List.of("7", "0", "1", "2", "3", "4", "5", "8"), feed.ids());
    }

    private void settle() throws Exception {
        for (int i = 0; i < 6; i++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }
}
