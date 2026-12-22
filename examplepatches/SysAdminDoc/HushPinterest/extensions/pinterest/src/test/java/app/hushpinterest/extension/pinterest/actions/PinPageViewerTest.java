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
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.viewpager.widget.ViewPager;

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

import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * The full screen button on a pin page (#48): the shown pin's picture opens in View, a sideways
 * swipe turns the page's own pager under it and passes videos over, a pin that isn't loaded yet is
 * waited for, and a swipe that comes to nothing leaves the pager where it was. The pages stand in
 * for Pinterest's fragments, each tagged on its own view the way androidx tags them, and every
 * picture comes from a table, so nothing reaches the network.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PinPageViewerTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int TAG_ID = 0x7f0a0988;
    /** Longer than a page's pin is waited for. */
    private static final Duration PAST_THE_WAIT = Duration.ofMillis(PinPageViewer.WAIT_MS + 2 * PinPageViewer.POLL_MS);

    /** One pin page, which has no pin until Pinterest loads it. */
    public static final class PinPage {
        private volatile Object pin;

        PinPage(Object pin) { this.pin = pin; }

        public Object getPin() { return pin; }
    }

    /** A page that isn't a pin's. */
    public static final class OtherPage {}

    /** The screen that holds the pager, which knows the page in front. */
    public static final class Pages {
        private final List<Object> pages = new ArrayList<>();
        private final ViewPager pager;

        Pages(ViewPager pager) { this.pager = pager; }

        public Object getActiveFragment() {
            return pager.getCurrentItem() < pages.size() ? pages.get(pager.getCurrentItem()) : null;
        }
    }

    /** Pinterest's own pager can be locked, when it says it scrolls neither way and still takes a key. */
    private static final class LockablePager extends ViewPager {
        boolean locked;

        LockablePager(Activity activity) { super(activity); }

        @Override public boolean canScrollHorizontally(int direction) {
            return !locked && super.canScrollHorizontally(direction);
        }
    }

    private final List<String> urls = new CopyOnWriteArrayList<>();
    private Activity activity;
    private FrameLayout screenView;
    private LockablePager pager;
    private Pages pages;
    private PinTransfer.Connection previousConnection;

    @Before public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        Utils.setActivity(activity);
        PauseForTests.resume();
        PinPageViewer.tagForTests = TAG_ID;
        screenView = new FrameLayout(activity);
        pager = new LockablePager(activity);
        pages = new Pages(pager);
        screenView.addView(pager);
        screenView.setTag(TAG_ID, pages);
        activity.setContentView(screenView);
        previousConnection = CopyImage.connection;
        byte[] picture = FileHostForTests.picture(40, 30, Bitmap.CompressFormat.PNG);
        CopyImage.connection = new PinTransfer.Connection() {
            @Override public HttpURLConnection open(URI uri) throws java.io.IOException {
                urls.add(uri.toString());
                return new FileHostForTests.Answer(uri.toURL(), 200, new FileHostForTests.Body(picture))
                        .header("Content-Type", "image/png").header("Content-Length", String.valueOf(picture.length));
            }
        };
        ShadowToast.reset();
        HookStatus.snapshotAndClear();
    }

    @After public void tearDown() throws Exception {
        Dialog open = ShadowDialog.getLatestDialog();
        if (open != null) open.dismiss();
        settle();
        PinPageViewer.tagForTests = 0;
        CopyImage.connection = previousConnection;
        PauseForTests.resume();
        Utils.setActivity(null);
        HookStatus.snapshotAndClear();
    }

    private static Map<String, Object> picture(String id) {
        return Map.of("id", id, "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/originals/" + id + ".png", "width", 40, "height", 30)));
    }

    private static Map<String, Object> video(String id) {
        return Map.of("id", id, "videos", Map.of("video_list", Map.of(
                "large", Map.of("url", "https://v.pinimg.com/" + id + ".mp4", "width", 1920, "height", 1080))));
    }

    /** The pager's pages in order, the first one in front. */
    private void pages(Object... all) {
        for (Object page : all) pages.pages.add(page);
        pager.pages(all.length);
    }

    private static PinPage page(Object pin) {
        return new PinPage(pin);
    }

    private PinViewer.Screen opened() {
        PinPageViewer.open(screenView, pager);
        return screen();
    }

    private static PinViewer.Screen screen() {
        Dialog latest = ShadowDialog.getLatestDialog();
        assertTrue("the viewer's screen", latest instanceof PinViewer.Screen);
        return (PinViewer.Screen) latest;
    }

    private static String shownId(PinViewer.Screen screen) {
        return PinMedia.id(screen.pin());
    }

    private static void swipeLeft(PinViewer.Screen screen) {
        assertTrue(screen.picture.swiped(-400, 10, -3000, 50));
    }

    private static void swipeRight(PinViewer.Screen screen) {
        assertTrue(screen.picture.swiped(400, -10, 3000, -50));
    }

    private static void later(Duration time) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(time);
    }

    private static void settle() throws Exception {
        for (int i = 0; i < 6; i++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static boolean counted(String what) {
        return String.join("\n", HookStatus.report()).contains(what);
    }

    @Test public void theShownPinOpensAndASwipeTurnsThePagerUnderIt() throws Exception {
        pages(page(picture("1")), page(video("2")), page(picture("3")));
        PinViewer.Screen screen = opened();
        assertEquals("1", shownId(screen));
        assertNull("the pin's page is right under it", screen.openPin);
        settle();
        assertNotNull(screen.picture.bitmap());

        swipeLeft(screen);
        assertEquals("the video is passed over", "3", shownId(screen));
        assertEquals("the page under the viewer came along", 2, pager.getCurrentItem());
        settle();
        assertTrue(urls.contains("https://i.pinimg.com/originals/3.png"));
        assertTrue("no video is fetched", urls.stream().noneMatch(url -> url.contains(".mp4")));

        swipeRight(screen);
        assertEquals("1", shownId(screen));
        assertEquals(0, pager.getCurrentItem());
        swipeLeft(screen);
        settle();
        screen.close();
        assertFalse(screen.isShowing());
        assertEquals("closing leaves the last pin seen", 2, pager.getCurrentItem());
        assertEquals("nothing went wrong, no toast", 0, ShadowToast.shownToastCount());
        assertTrue(counted("full screen opened from a pin page"));
    }

    @Test public void aPinThatIsNotLoadedYetIsWaitedForAndASecondSwipeWaitsWithIt() throws Exception {
        PinPage slow = page(null);
        pages(page(picture("1")), slow, page(picture("3")));
        PinViewer.Screen screen = opened();
        settle();

        swipeLeft(screen);
        assertEquals("the shown pin stays meanwhile", "1", shownId(screen));
        assertEquals(View.VISIBLE, screen.spinner.getVisibility());
        swipeLeft(screen);
        assertEquals("a second swipe doesn't run past the page still loading", 1, pager.getCurrentItem());

        slow.pin = picture("2");
        later(Duration.ofMillis(2 * PinPageViewer.POLL_MS));
        assertEquals("2", shownId(screen));
        settle();
        assertNotNull(screen.picture.bitmap());
        assertEquals(View.GONE, screen.spinner.getVisibility());
        assertEquals(1, pager.getCurrentItem());
    }

    @Test public void aPinThatNeverLoadsTurnsThePagerBack() throws Exception {
        pages(page(picture("1")), page(video("2")), page(null));
        PinViewer.Screen screen = opened();
        settle();

        swipeLeft(screen);
        assertEquals("past the video, on the page still loading", 2, pager.getCurrentItem());
        later(PAST_THE_WAIT);
        assertEquals("1", shownId(screen));
        assertEquals("the pager is back on the pin the viewer shows", 0, pager.getCurrentItem());
        assertEquals("the spinner stops", View.GONE, screen.spinner.getVisibility());
        assertTrue(screen.isShowing());
        assertTrue(counted("full screen gave up on a pin that didn't load"));

        pages.pages.set(2, page(picture("3")));
        swipeLeft(screen);
        assertEquals("the next swipe tries again", "3", shownId(screen));
    }

    @Test public void onlyVideosAheadLeavesThePagerWhereItWas() throws Exception {
        pages(page(picture("1")), page(video("2")), page(video("3")));
        PinViewer.Screen screen = opened();
        settle();
        swipeLeft(screen);
        assertEquals("1", shownId(screen));
        assertEquals(0, pager.getCurrentItem());
        assertEquals(View.GONE, screen.spinner.getVisibility());
        swipeRight(screen);
        assertEquals("the first pin has none before it", "1", shownId(screen));
        assertEquals(0, pager.getCurrentItem());
    }

    @Test public void oneSwipePassesOverOnlySoManyVideos() throws Exception {
        Object[] all = new Object[PinPageViewer.MOST_PASSED + 3];
        for (int i = 0; i < all.length; i++) all[i] = page(video(String.valueOf(i)));
        all[0] = page(picture("0"));
        all[all.length - 1] = page(picture("last"));
        pages(all);
        PinViewer.Screen screen = opened();
        settle();
        swipeLeft(screen);
        assertEquals("0", shownId(screen));
        assertEquals(0, pager.getCurrentItem());
    }

    @Test public void closingMidWaitTurnsThePagerBack() throws Exception {
        PinPage slow = page(null);
        pages(page(picture("1")), slow);
        PinViewer.Screen screen = opened();
        settle();
        swipeLeft(screen);
        assertEquals(1, pager.getCurrentItem());
        screen.close();
        settle();
        assertEquals("the page the viewer still showed", 0, pager.getCurrentItem());

        slow.pin = picture("2");
        later(PAST_THE_WAIT);
        assertEquals("nothing goes on looking", 0, pager.getCurrentItem());
        assertEquals("1", shownId(screen));
    }

    @Test public void aPagerPinterestLockedStaysPut() throws Exception {
        pages(page(picture("1")), page(picture("2")));
        PinViewer.Screen screen = opened();
        settle();
        pager.locked = true;
        swipeLeft(screen);
        assertEquals("1", shownId(screen));
        assertEquals(0, pager.getCurrentItem());
        assertTrue(screen.isShowing());
    }

    @Test public void aVideoSaysItShowsPicturesOnly() {
        pages(page(video("1")), page(picture("2")));
        PinPageViewer.open(screenView, pager);
        assertNull(ShadowDialog.getLatestDialog());
        assertEquals("Full screen shows pictures only, not videos.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void withNoPinToShowItSaysSo() {
        pages(page(null));
        PinPageViewer.open(screenView, pager);
        assertEquals("Couldn't open this pin.", ShadowToast.getTextOfLatestToast());
        assertTrue(counted("full screen found no pin on its page"));

        pages.pages.set(0, new OtherPage());
        ShadowToast.reset();
        PinPageViewer.open(screenView, pager);
        assertEquals("Couldn't open this pin.", ShadowToast.getTextOfLatestToast());

        screenView.setTag(TAG_ID, new OtherPage());
        ShadowToast.reset();
        PinPageViewer.open(screenView, pager);
        assertEquals("Couldn't open this pin.", ShadowToast.getTextOfLatestToast());
        assertTrue(counted("full screen found no pin pages"));
        assertNull(ShadowDialog.getLatestDialog());
    }

    @Test public void theScreenIsFoundOverThePagerWhenItsOwnViewIsNotHandedOver() {
        pages(page(picture("1")));
        PinPageViewer.open(null, pager);
        assertEquals("1", shownId(screen()));
    }

    /** The page's own picture is what the viewer starts on: the largest one in the pin's shape. */
    @Test public void itStartsOnTheLargestPictureInThePinsShape() {
        PinPage front = page(picture("1"));
        pages(front, page(picture("2")));
        FrameLayout pageView = new FrameLayout(activity);
        pageView.setTag(TAG_ID, front);
        FrameLayout neighbor = new FrameLayout(activity);
        neighbor.setTag(TAG_ID, pages.pages.get(1));
        pager.addView(pageView);
        pager.addView(neighbor);
        screenView.layout(0, 0, 400, 800);
        pager.layout(0, 0, 400, 800);
        laid(pageView, 400, 800);
        laid(neighbor, 400, 800);
        image(pageView, 200, 150, 200, 150);
        image(pageView, 300, 300, 400, 400);
        ImageView own = image(pageView, 160, 120, 400, 300);
        image(neighbor, 80, 60, 400, 300);

        Bitmap start = new PinPageViewer.Page(pages, pager).preview(front.getPin());
        assertNotNull(start);
        assertEquals("the pin's own picture, not the square one or the avatar's size", 160, start.getWidth());
        assertEquals(120, start.getHeight());

        own.setVisibility(View.INVISIBLE);
        Bitmap smaller = new PinPageViewer.Page(pages, pager).preview(front.getPin());
        assertNotNull(smaller);
        assertEquals("a hidden picture isn't on the page", 200, smaller.getWidth());

        pageView.removeAllViews();
        assertNull(new PinPageViewer.Page(pages, pager).preview(front.getPin()));
    }

    private static void laid(View view, int width, int height) {
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, width, height);
    }

    private ImageView image(ViewGroup into, int width, int height, int shownWidth, int shownHeight) {
        ImageView view = new ImageView(activity);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        // The screen's own density, so a picture's size is its pixels.
        bitmap.setDensity(activity.getResources().getDisplayMetrics().densityDpi);
        view.setImageDrawable(new BitmapDrawable(activity.getResources(), bitmap));
        into.addView(view, new FrameLayout.LayoutParams(shownWidth, shownHeight));
        laid(view, shownWidth, shownHeight);
        return view;
    }
}
