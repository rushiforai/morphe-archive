/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowDownloadManager;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * A carousel pin's slides: what Pinterest's models carry for them, which one the closeup shows, and
 * how a download names each. Every test uses pin ids of its own, since the closeup's record of the
 * slide on screen is kept for the process.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CarouselSlidesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private Activity activity;
    private FrameLayout screen;

    static final String FIRST = "https://i.pinimg.com/originals/aa/first.jpg",
            SECOND = "https://v1.pinimg.com/videos/mc/720p/second.mp4",
            THIRD = "https://i.pinimg.com/originals/cc/third.png";

    public static final class CarouselPin {
        @PinMediaTest.Json("id") String id = "300001";
        @PinMediaTest.Json("images") Map<String, PinMediaTest.Image> images = new HashMap<>();
        @PinMediaTest.Json("videos") PinMediaTest.Video videos;
        @PinMediaTest.Json("carousel_data") Carousel carousel = new Carousel();
    }

    public static final class Carousel {
        @PinMediaTest.Json("id") String id = "77";
        @PinMediaTest.Json("carousel_slots") List<Slot> slots = new ArrayList<>();
        @PinMediaTest.Json("index") Integer index = 0;
    }

    public static final class Slot {
        @PinMediaTest.Json("id") String id;
        @PinMediaTest.Json("images") Map<String, PinMediaTest.Image> images;
        @PinMediaTest.Json("videos") PinMediaTest.Video videos;
    }

    private static Map<String, Object> picture(String url) {
        return Map.of("url", url, "width", 1000, "height", 1500);
    }

    /**
     * A carousel the way Pinterest's models carry one: the cover in images, and in carousel_data four
     * slots, one of them with nothing to show, which Pinterest's closeup leaves out.
     */
    static Map<String, Object> carousel(String id) {
        List<Object> slots = new ArrayList<>();
        slots.add(Map.of("id", "1", "images", Map.of("orig", picture(FIRST))));
        slots.add(Map.of("id", "2", "title", "nothing to show"));
        slots.add(Map.of("id", "3", "videos", Map.of("video_list", Map.of("V_720P", Map.of(
                "url", SECOND, "width", 720, "height", 1280)))));
        slots.add(Map.of("id", "4", "images", Map.of("orig", picture(THIRD))));
        Map<String, Object> pin = new HashMap<>();
        pin.put("id", id);
        pin.put("images", Map.of("orig", picture(FIRST)));
        pin.put("carousel_data", Map.of("id", "77", "index", 0, "carousel_slots", slots));
        return pin;
    }

    @Before public void prepare() {
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        screen = new FrameLayout(activity);
        activity.setContentView(screen);
        Utils.setActivity(activity);
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS));
        Settings.DOWNLOAD_PINS.save(true);
    }

    @After public void reset() throws Exception {
        settle();
        Settings.DOWNLOAD_PINS.save(false);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Utils.setActivity(null);
    }

    /** A closeup module on screen, as Pinterest's closeup carousel module is while its pin shows. */
    private View module() {
        View module = new View(activity);
        screen.addView(module);
        assertTrue("the stand-in module is on screen", module.isAttachedToWindow());
        return module;
    }

    private static void settle() throws Exception {
        Method await = Utils.class.getDeclaredMethod("awaitBackgroundTasksForTests");
        await.setAccessible(true);
        for (int i = 0; i < 5; i++) {
            await.invoke(null);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    /** Each queued request's file name and address, by file name, so worker order doesn't matter. */
    private Map<String, String> requests() {
        ShadowDownloadManager downloads = Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE));
        Map<String, String> named = new TreeMap<>();
        for (long id = 0; id < downloads.getRequestCount(); id++) {
            ShadowDownloadManager.ShadowRequest request = Shadow.extract(downloads.getRequest(id));
            named.put(request.getDestination().getLastPathSegment(), request.getUri().toString());
        }
        return named;
    }

    private static String only(Map<String, String> named, String pattern) {
        List<String> found = new ArrayList<>();
        for (String name : named.keySet()) if (name.matches(pattern)) found.add(name);
        assertEquals("one file named " + pattern + " in " + named.keySet(), 1, found.size());
        return named.get(found.get(0));
    }

    @Test public void aCarouselResolvesToItsCoverCarryingEverySlideInPinterestsOrder() {
        PinMedia.Resolution media = PinMedia.resolve(carousel("300101"));
        assertEquals("the cover stays what the pin resolves to", FIRST, media.source.url);
        assertEquals(0, media.slide);
        assertEquals("the slot with nothing to show isn't a slide", 3, media.parts.size());
        String[] urls = {FIRST, SECOND, THIRD};
        for (int n = 0; n < urls.length; n++) {
            PinMedia.Resolution slide = media.parts.get(n);
            assertEquals(urls[n], slide.source.url);
            assertEquals("a slide keeps its pin's id", "300101", slide.id);
            assertEquals(n + 1, slide.slide);
            assertEquals(3, slide.slides);
            assertTrue(slide.parts.isEmpty());
        }
        assertEquals("a video slot is a video slide", PinMedia.Kind.VIDEO, PinMedia.kind(media.parts.get(1)));
        assertSame("a resolved slide resolves to itself", media.parts.get(2), PinMedia.resolve(media.parts.get(2)));
        List<PinMedia.Resolution> every = PinMedia.every(carousel("300101"));
        assertEquals(3, every.size());
        assertEquals(THIRD, every.get(2).source.url);
    }

    @Test public void typedModelsGiveTheWidestSizeEachSlotSupplies() {
        CarouselPin pin = new CarouselPin();
        pin.id = "300201";
        pin.images.put("736x", new PinMediaTest.Image("https://i.pinimg.com/736x/aa/bb/cc/cover.jpg", 736, 1104));
        Slot first = new Slot();
        first.images = Map.of("345x", new PinMediaTest.Image("https://i.pinimg.com/345x/aa/bb/cc/one.jpg", 345, 517),
                "750x", new PinMediaTest.Image("https://i.pinimg.com/750x/aa/bb/cc/one.jpg", 750, 1125));
        Slot second = new Slot();
        second.images = Map.of("750x", new PinMediaTest.Image("https://i.pinimg.com/750x/dd/ee/ff/two.webp", 750, 1000));
        pin.carousel.slots.add(first);
        pin.carousel.slots.add(second);
        PinMedia.Resolution media = PinMedia.resolve(pin);
        assertEquals("https://i.pinimg.com/736x/aa/bb/cc/cover.jpg", media.source.url);
        assertEquals(2, media.parts.size());
        assertEquals("https://i.pinimg.com/750x/aa/bb/cc/one.jpg", media.parts.get(0).source.url);
        assertEquals("750x", media.parts.get(0).size);
        assertTrue("a slide's display size stands in, so a download looks for its original", PinMedia.standIn(media.parts.get(0)));
        assertEquals(Integer.valueOf(750), media.parts.get(0).width);
        assertEquals("image/webp", media.parts.get(1).source.mime);
        assertEquals(2, media.parts.get(1).slide);
    }

    @Test public void singleImageVideoAndOneSlideCarouselsKeepTheirOneMedia() {
        Map<String, Object> image = Map.of("id", "300301", "images", Map.of("orig", picture(FIRST)));
        assertTrue(PinMedia.resolve(image).parts.isEmpty());
        assertEquals(1, PinMedia.every(image).size());
        assertEquals(FIRST, PinMedia.onScreen(image).source.url);
        // Pinterest's closeup shows a carousel of one as a single pin too.
        Map<String, Object> one = new HashMap<>(image);
        one.put("carousel_data", Map.of("carousel_slots", List.of(Map.of("images", Map.of("orig", picture(THIRD))))));
        assertTrue(PinMedia.resolve(one).parts.isEmpty());
        assertEquals(FIRST, PinMedia.every(one).get(0).source.url);
        Map<String, Object> video = Map.of("id", "300302", "videos", Map.of("video_list", Map.of("V_720P", Map.of(
                "url", SECOND, "width", 720, "height", 1280))));
        assertTrue(PinMedia.resolve(video).parts.isEmpty());
        assertEquals(SECOND, PinMedia.every(video).get(0).source.url);
        assertEquals(0, PinMedia.every(video).get(0).slide);
        assertTrue("a board isn't a pin", PinMedia.every(Map.of("id", "300303")).isEmpty());
    }

    @Test public void theSlideOnScreenIsTheOneAnAttachedCloseupShowedLast() {
        Map<String, Object> pin = carousel("300401");
        View module = module();
        assertEquals("nothing shown yet means the cover", 0, PinMedia.onScreen(pin).slide);
        CarouselSlides.shown(module, pin, 2);
        assertEquals(3, PinMedia.onScreen(pin).slide);
        assertEquals(THIRD, PinMedia.onScreen(pin).source.url);
        CarouselSlides.shown(module, pin, 0);
        assertEquals(1, PinMedia.onScreen(pin).slide);
        assertEquals("another pin keeps its cover", 0, PinMedia.onScreen(carousel("300402")).slide);
        CarouselSlides.shown(module, pin, 7);
        assertEquals("a place past the last slide means the cover", 0, PinMedia.onScreen(pin).slide);
        CarouselSlides.shown(module, pin, 1);
        assertEquals(SECOND, PinMedia.onScreen(pin).source.url);
        ((ViewGroup) module.getParent()).removeView(module);
        assertEquals("a closeup that's gone no longer says what's on screen", 0, PinMedia.onScreen(pin).slide);
    }

    @Test public void nothingIsRecordedWhileDownloadPinsIsOffPausedOrHandedSomethingElse() {
        Map<String, Object> pin = carousel("300501");
        View module = module();
        Settings.DOWNLOAD_PINS.save(false);
        CarouselSlides.shown(module, pin, 2);
        Settings.DOWNLOAD_PINS.save(true);
        assertEquals(0, PinMedia.onScreen(pin).slide);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        CarouselSlides.shown(module, pin, 2);
        PauseForTests.resume();
        assertEquals(0, PinMedia.onScreen(pin).slide);
        CarouselSlides.shown(null, pin, 2);
        CarouselSlides.shown(module, null, 2);
        CarouselSlides.shown(module, Map.of("id", "300501"), 2);
        CarouselSlides.shown(module, pin, -1);
        assertEquals(0, PinMedia.onScreen(pin).slide);
    }

    /** The closeup's Download pin, its long-press download and Save and download all go through start. */
    @Test public void theCloseupsDownloadSavesTheSlideOnScreenNumbered() throws Exception {
        Map<String, Object> pin = carousel("300601");
        CarouselSlides.shown(module(), pin, 1);
        assertTrue(PinDownloads.start(pin, activity));
        settle();
        Map<String, String> named = requests();
        assertEquals(named.toString(), 1, named.size());
        assertEquals(SECOND, only(named, "Pinterest_300601_slide2_[0-9]+\\.mp4"));
    }

    @Test public void aBatchSavesEverySlideNumberedAndHearsOneResultPerPin() throws Exception {
        List<PinDownloads.Result> results = new ArrayList<>();
        assertTrue(PinDownloads.startEvery(carousel("300701"), activity, results::add));
        settle();
        Map<String, String> named = requests();
        assertEquals(named.toString(), 3, named.size());
        assertEquals(FIRST, only(named, "Pinterest_300701_slide1_[0-9]+\\.jpg"));
        assertEquals(SECOND, only(named, "Pinterest_300701_slide2_[0-9]+\\.mp4"));
        assertEquals(THIRD, only(named, "Pinterest_300701_slide3_[0-9]+\\.png"));
        assertEquals(List.of(PinDownloads.Result.QUEUED), results);
        // Download board keeps a pin as its resolved media, which carries the same slides.
        assertTrue(PinDownloads.startEvery(PinMedia.resolve(carousel("300702")), activity, results::add));
        settle();
        named = requests();
        assertEquals(named.toString(), 6, named.size());
        assertEquals(THIRD, only(named, "Pinterest_300702_slide3_[0-9]+\\.png"));
        assertEquals(List.of(PinDownloads.Result.QUEUED, PinDownloads.Result.QUEUED), results);
        // A pin that isn't a carousel is saved once, named as before.
        assertTrue(PinDownloads.startEvery(Map.of("id", "300703", "images", Map.of("orig", picture(FIRST))), activity, results::add));
        settle();
        assertEquals(FIRST, only(requests(), "Pinterest_300703_[0-9]+\\.jpg"));
        assertEquals(3, results.size());
    }

    @Test public void aPausedBatchSkipsTheWholeCarouselOnce() throws Exception {
        List<PinDownloads.Result> results = new ArrayList<>();
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(PinDownloads.startEvery(carousel("300801"), activity, results::add));
        PauseForTests.resume();
        settle();
        assertTrue(requests().isEmpty());
        assertEquals(List.of(PinDownloads.Result.SKIPPED), results);
    }

    @Test public void aPinsSlidesAddUpToOneResult() {
        PinDownloads.Result q = PinDownloads.Result.QUEUED, u = PinDownloads.Result.QUEUED_UNTRACKED,
                s = PinDownloads.Result.SKIPPED, n = PinDownloads.Result.UNSUPPORTED, f = PinDownloads.Result.FAILED;
        assertEquals("a slide that came is a pin that came", q, PinDownloads.combined(new PinDownloads.Result[]{f, q, n}));
        assertEquals("history missing for any slide says so", u, PinDownloads.combined(new PinDownloads.Result[]{q, u}));
        assertEquals(f, PinDownloads.combined(new PinDownloads.Result[]{s, f, n}));
        assertEquals(n, PinDownloads.combined(new PinDownloads.Result[]{s, n}));
        assertEquals(s, PinDownloads.combined(new PinDownloads.Result[]{s, s}));
    }

    @Test public void slideNumbersArePaddedSoAFolderSortsThemAndHistoryKnowsTheName() {
        PinMedia.Source jpg = new PinMedia.Source(FIRST, "image/jpeg", ".jpg");
        assertTrue(PinDownloads.fileName("42", 3, 12, jpg).matches("Pinterest_42_slide03_[0-9]+\\.jpg"));
        assertTrue(PinDownloads.fileName("42", 12, 12, jpg).matches("Pinterest_42_slide12_[0-9]+\\.jpg"));
        assertTrue(PinDownloads.fileName("42", 3, 9, jpg).matches("Pinterest_42_slide3_[0-9]+\\.jpg"));
        assertTrue(PinDownloads.fileName("42", 0, 0, jpg).matches("Pinterest_42_[0-9]+\\.jpg"));
        // A stalled request is queued again under the name it had, so the slide keeps its number.
        assertTrue(DownloadLedger.FILE_NAME.matcher(PinDownloads.fileName("42", 3, 12, jpg)).matches());
        assertTrue(DownloadLedger.FILE_NAME.matcher(PinDownloads.fileName("42", 0, 0, jpg)).matches());
        assertFalse(DownloadLedger.FILE_NAME.matcher("Pinterest_42_slide_1.jpg").matches());
    }
}
